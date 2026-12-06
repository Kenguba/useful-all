#!/usr/bin/env python3
"""AI账号商铺 · 看板 board.pb 编解码 + 每轮备份（纯代码，零依赖）

结构正本：同目录 board.proto（v1）。board.json 照常产出（管线内部、Worker、
前端回退都读它）；本模块在 board.json 落盘后被 refresh.py / stock_check.py
调用，做两件事：
1. board.pb：把同一份 board 编成 Protocol Buffers 供前端传输；落盘前先回读
   解码、与源数据逐字段深等价比对，通过才写；失败则删掉旧 board.pb，
   让前端自动回退 board.json，绝不让坏 pb / 旧 pb 上线。
2. 每轮备份：data/history/board-<北京时间戳>.json 留一份本轮 JSON 原件，
   只保留最近 HISTORY_KEEP 份，旧的自动清理（防无限堆积）。

本模块任何失败只打 stderr、不抛异常，不拖垮 board.json 主产出。
单独自测：python3 scripts/board_pb.py data/board.json（编码+回读校验+报大小）
"""
import json, os, sys
from datetime import datetime, timezone, timedelta

BJ = timezone(timedelta(hours=8))
HISTORY_KEEP = 24  # 每轮备份保留上限（单份约 300 KB，上限约 7 MB）

# ---------------- wire 编码 ----------------

def _varint(n):
    out = bytearray()
    while True:
        b = n & 0x7F
        n >>= 7
        if n:
            out.append(b | 0x80)
        else:
            out.append(b)
            return bytes(out)

def _tag(field, wt):
    return _varint((field << 3) | wt)

def _ld(field, payload):
    return _tag(field, 2) + _varint(len(payload)) + payload

def _str(field, s):
    return _ld(field, s.encode('utf-8')) if s else b''

def _int(field, v):
    return _tag(field, 0) + _varint(int(v)) if int(v) != 0 else b''

PRICE_SCALE = 1000  # 价格放大倍数（board.proto 价格编码口径：现行价格 <=2 位小数，留到 3 位）

def _price(field, v):
    """价格 -> ×1000 放大整数 varint；>3 位小数报错（防静默截断，见 board.proto）。"""
    n = float(v) * PRICE_SCALE
    r = round(n)
    if abs(n - r) > 1e-6:
        raise ValueError(f'price {v} has >3 decimals; raise PRICE_SCALE in board.proto/board_pb.py first')
    return _int(field, r)

def _zz(n):  # sint64 zigzag
    return (n << 1) ^ (n >> 63)

_ITEM_KEYS = {'price', 'shop', 'platform', 'stock', 'title', 'url', 'kind',
              'same_source', 'sources', 'pc', 'minq', 'b'}
_SRC_KEYS = {'price', 'shop', 'platform', 'stock', 'url'}
_GROUP_KEYS = {'id', 'name', 'items'}
_BOARD_KEYS = {'updated_at', 'source', 'groups', 'prices', 'stock_checked_at'}

def _check(d, keys, what):
    extra = set(d) - keys
    if extra:
        raise ValueError(f'{what} has unknown keys {sorted(extra)} (schema drift: extend board.proto first)')

def _enc_source(s):
    _check(s, _SRC_KEYS, 'source')
    out = _price(1, s['price']) + _str(2, s.get('shop', '')) + _str(3, s.get('platform', ''))
    if s.get('stock') is not None:
        out += _tag(4, 0) + _varint(int(s['stock']))
    return out + _str(5, s.get('url', ''))

def _enc_item(it):
    _check(it, _ITEM_KEYS, 'item')
    out = _price(1, it['price']) + _str(2, it.get('shop', '')) + _str(3, it.get('platform', ''))
    if it.get('stock') is not None:
        out += _tag(4, 0) + _varint(int(it['stock']))
    out += _str(5, it.get('title', '')) + _str(6, it.get('url', '')) \
        + _str(7, it.get('kind', '')) + _int(8, it.get('same_source', 0))
    for s in it.get('sources') or []:
        out += _ld(9, _enc_source(s))
    if it.get('pc'):
        out += _str(10, it['pc'])
    if it.get('minq'):
        out += _int(11, it['minq'])
    if it.get('b') is not None:
        out += _tag(12, 0) + _varint(int(it['b']))
    return out

def _enc_series(key, arr):
    if len(arr) % 3:
        raise ValueError(f'prices[{key}] length {len(arr)} not multiple of 3')
    ts = bytearray(); ps = bytearray(); ss = bytearray()
    for i in range(0, len(arr), 3):
        ts += _varint(_zz(int(arr[i])))
        n = float(arr[i + 1]) * PRICE_SCALE
        rn = round(n)
        if abs(n - rn) > 1e-6:
            raise ValueError(f'prices[{key}] price {arr[i + 1]} has >3 decimals; raise PRICE_SCALE first')
        ps += _varint(rn)
        ss += _varint(int(arr[i + 2]))
    return _str(1, key) + _ld(2, bytes(ts)) + _ld(3, bytes(ps)) + _ld(4, bytes(ss))

def encode_board(board):
    _check(board, _BOARD_KEYS, 'board')
    out = _str(1, board.get('updated_at', '')) + _str(2, board.get('source', ''))
    for g in board.get('groups') or []:
        _check(g, _GROUP_KEYS, 'group')
        gb = _str(1, g.get('id', '')) + _str(2, g.get('name', ''))
        for it in g.get('items') or []:
            gb += _ld(3, _enc_item(it))
        out += _ld(3, gb)
    for k, arr in (board.get('prices') or {}).items():
        out += _ld(4, _enc_series(k, arr))
    return out + _str(5, board.get('stock_checked_at', ''))

# ---------------- wire 解码（落盘前回读校验用） ----------------

class _R:
    def __init__(self, buf):
        self.b = buf; self.i = 0; self.n = len(buf)
    def varint(self):
        r = 0; sh = 0
        while True:
            x = self.b[self.i]; self.i += 1
            r |= (x & 0x7F) << sh
            if not x & 0x80:
                return r
            sh += 7
    def take(self, k):
        v = self.b[self.i:self.i + k]; self.i += k
        return v
    def ld(self):
        return self.take(self.varint())
    def s(self):
        return self.ld().decode('utf-8')
    def price(self):
        return self.varint() / PRICE_SCALE
    def skip(self, wt):
        if wt == 0: self.varint()
        elif wt == 1: self.take(8)
        elif wt == 2: self.ld()
        elif wt == 5: self.take(4)
        else: raise ValueError(f'bad wire type {wt}')
    def fields(self):
        while self.i < self.n:
            tag = self.varint()
            yield tag >> 3, tag & 7

def _unzz(z):
    return (z >> 1) ^ -(z & 1)

def _dec_source(buf):
    s = {'price': 0.0, 'shop': '', 'platform': '', 'stock': None, 'url': ''}
    r = _R(buf)
    for f, wt in r.fields():
        if f == 1: s['price'] = r.price()
        elif f == 2: s['shop'] = r.s()
        elif f == 3: s['platform'] = r.s()
        elif f == 4: s['stock'] = r.varint()
        elif f == 5: s['url'] = r.s()
        else: r.skip(wt)
    return s

def _dec_item(buf):
    it = {'price': 0.0, 'shop': '', 'platform': '', 'stock': None, 'title': '',
          'url': '', 'kind': '', 'same_source': 0}
    r = _R(buf)
    for f, wt in r.fields():
        if f == 1: it['price'] = r.price()
        elif f == 2: it['shop'] = r.s()
        elif f == 3: it['platform'] = r.s()
        elif f == 4: it['stock'] = r.varint()
        elif f == 5: it['title'] = r.s()
        elif f == 6: it['url'] = r.s()
        elif f == 7: it['kind'] = r.s()
        elif f == 8: it['same_source'] = r.varint()
        elif f == 9: it.setdefault('sources', []).append(_dec_source(r.ld()))
        elif f == 10: it['pc'] = r.s()
        elif f == 11: it['minq'] = r.varint()
        elif f == 12: it['b'] = r.varint()
        else: r.skip(wt)
    return it

def _dec_series(buf):
    key = ''; ts = []; ps = []; ss = []
    r = _R(buf)
    for f, wt in r.fields():
        if f == 1:
            key = r.s()
        elif f in (2, 3, 4):
            sub = _R(r.ld())
            if f == 2:
                while sub.i < sub.n: ts.append(_unzz(sub.varint()))
            elif f == 3:
                while sub.i < sub.n: ps.append(sub.price())
            else:
                while sub.i < sub.n: ss.append(sub.varint())
        else:
            r.skip(wt)
    arr = []
    for i in range(len(ps)):
        arr += [ts[i], ps[i], ss[i]]
    return key, arr

def decode_board(buf):
    board = {'updated_at': '', 'source': '', 'groups': [], 'prices': {},
             'stock_checked_at': ''}
    r = _R(buf)
    for f, wt in r.fields():
        if f == 1:
            board['updated_at'] = r.s()
        elif f == 2:
            board['source'] = r.s()
        elif f == 3:
            g = {'id': '', 'name': '', 'items': []}
            gr = _R(r.ld())
            for gf, gwt in gr.fields():
                if gf == 1: g['id'] = gr.s()
                elif gf == 2: g['name'] = gr.s()
                elif gf == 3: g['items'].append(_dec_item(gr.ld()))
                else: gr.skip(gwt)
            board['groups'].append(g)
        elif f == 4:
            k, arr = _dec_series(r.ld())
            board['prices'][k] = arr
        elif f == 5:
            board['stock_checked_at'] = r.s()
        else:
            r.skip(wt)
    return board

def _deep_eq(a, b):
    if isinstance(a, dict) and isinstance(b, dict):
        return a.keys() == b.keys() and all(_deep_eq(a[k], b[k]) for k in a)
    if isinstance(a, list) and isinstance(b, list):
        return len(a) == len(b) and all(_deep_eq(x, y) for x, y in zip(a, b))
    if isinstance(a, (int, float)) and isinstance(b, (int, float)) \
            and not isinstance(a, bool) and not isinstance(b, bool):
        return float(a) == float(b)
    return a == b

# ---------------- 落盘：board.pb + 每轮 JSON 备份 ----------------

def _backup_history(board, data_dir):
    hdir = os.path.join(data_dir, 'history')
    os.makedirs(hdir, exist_ok=True)
    stamp = datetime.now(BJ).strftime('%Y%m%d-%H%M%S')
    name = f'board-{stamp}.json'
    path = os.path.join(hdir, name)
    n = 2
    while os.path.exists(path):
        path = os.path.join(hdir, f'board-{stamp}-{n}.json')
        n += 1
    with open(path, 'w', encoding='utf-8') as f:
        json.dump(board, f, ensure_ascii=False, separators=(',', ':'))
    names = sorted(x for x in os.listdir(hdir)
                   if x.startswith('board-') and x.endswith('.json'))
    for old in names[:-HISTORY_KEEP] if len(names) > HISTORY_KEEP else []:
        try:
            os.unlink(os.path.join(hdir, old))
        except OSError:
            pass
    return path

def write_board_sidecars(board, data_dir):
    """board.json 落盘后调用：产 board.pb（回读深等价校验通过才落盘，失败删旧 pb）
    + history 每轮 JSON 备份（保留最近 HISTORY_KEEP 份）。失败只报 stderr、不抛。"""
    try:
        raw = encode_board(board)
        if not _deep_eq(decode_board(raw), board):
            raise ValueError('round-trip deep-equal failed')
        with open(os.path.join(data_dir, 'board.pb'), 'wb') as f:
            f.write(raw)
        print(f'board.pb: {len(raw)} bytes (validated)', file=sys.stderr)
    except Exception as e:
        print(f'board.pb skipped: {e}', file=sys.stderr)
        try:
            os.unlink(os.path.join(data_dir, 'board.pb'))
        except OSError:
            pass
    try:
        p = _backup_history(board, data_dir)
        print(f'board backup: {os.path.basename(p)}', file=sys.stderr)
    except Exception as e:
        print(f'board backup skipped: {e}', file=sys.stderr)

if __name__ == '__main__':
    with open(sys.argv[1], encoding='utf-8') as f:
        _b = json.load(f)
    _raw = encode_board(_b)
    print(f'json {os.path.getsize(sys.argv[1])} -> pb {len(_raw)}; '
          f'round-trip deep-equal: {_deep_eq(decode_board(_raw), _b)}')
