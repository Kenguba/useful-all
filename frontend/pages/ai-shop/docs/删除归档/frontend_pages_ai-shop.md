# 删除归档：frontend/pages/ai-shop

本文件是源目录 `frontend/pages/ai-shop` 的删除归档：该目录下源文件被移除的代码集中存放在此，不直接删除。归档不参与运行、不计入生产代码量；恢复时按每条的原位置锚点原位放回。
「删除字节」口径：所存原文自身字节数（UTF-8，不含行尾换行）。

## index.html

### [D1] 重复的 ai.boot.js 脚本标签 ×2

- 原位置锚点：frontend/pages/ai-shop/index.html 第 166–167 行（[data-mod] 根 `</div>` 之后、standalone shell adapter `<script>` 之前；2026-12-06 瘦身基线）
- 删除原因：与 `<head>` 第 12 行的 ai.boot.js 脚本标签逐字重复，共多出两份。ai.boot.js 是纯幂等偏好应用（读 localStorage／Cookie A 后给 `<html>` 写 data 属性与 CSS 变量、设 meta theme-color），head 一份已在首绘前执行，尾部两份重复执行不改变任何状态；hub 模式下模块管线另行 fetch+eval boot.js，亦不经这两行。属 ai 站进站成本瘦身（2026-12-06）一并清理
- 删除字节：164 B（82 B × 2 行）
- 原文：

```html
<script src="https://jpedu.asia/frontend/shared/ai.boot.js?v=20261206m2"></script>
<script src="https://jpedu.asia/frontend/shared/ai.boot.js?v=20261206m2"></script>
```

## 文档搬家

### [D2] Protocol Buffers 选用说明.md 移出至仓根 文档/

- 原位置锚点：frontend/pages/ai-shop/docs/Protocol Buffers 选用说明.md（全文，4,078 B）
- 删除原因：文档归位——移至仓根目录 `文档/` 下统一存放，ai-shop/docs 不再留此文档；属纯搬家、非内容废弃，原文不在此重复存放
- 现位置：文档/Protocol Buffers 选用说明.md（完整副本，另加前置「说明」一节，其余八节逐字一致）

## scripts

### [D3] Protocol Buffers 传输产出整套撤除（board.proto、board_pb.py、两处调用块、README 条目一行）

- 原位置锚点：
  - frontend/pages/ai-shop/scripts/board.proto（全文）
  - frontend/pages/ai-shop/scripts/board_pb.py（全文）
  - frontend/pages/ai-shop/scripts/refresh.py board.json 落盘后的 5 行调用块（瘦身后基线约第 1664–1668 行）
  - frontend/pages/ai-shop/scripts/stock_check.py board.json 落盘后的 5 行调用块（基线约第 278–282 行）
  - frontend/pages/ai-shop/README.md 第 8 行 board.pb 条目（一行）
- 删除原因：Protocol Buffers 传输评估结案——实测同一份 board.json 以 JSON＋Brotli 下发更小，PB 只在不压缩时占优（数据与结论见仓根 `文档/Protocol Buffers 选用说明.md`）；前端拉取从未切换、站点一直读 board.json，故 proto／pb 编解码模块与两处调用块整套撤除，管线回到只产 board.json。data/board.pb 本体已先行被管线刷新提交（46b0eb76）移除。其中每轮 JSON 原件备份是 ken 定版规矩、不在删除之列：备份逻辑（原 board_pb.py 的 `_backup_history`）已原样拆到 `scripts/board_backup.py` 保留，两处调用块改调 `board_backup.backup_board`，README 的 history 条目保留
- 删除字节：board.proto 3572 B；board_pb.py 11159 B；调用块 refresh.py 270 B、stock_check.py 269 B；README 条目 280 B
- 原文（board.proto）：

```proto
// AI账号商铺 · 看板数据 board.pb 的 Protocol Buffers 结构定义（v1）
//
// 本文件是 board.pb 的唯一结构正本：Python 管线（scripts/board_pb.py 编码）
// 与前端 ai.js（内嵌精简解码器）都以它为准。board.json 仍照常产出（管线内部、
// Worker 与回退路径继续读 JSON），board.pb 只做前端传输。
//
// 版本管理口径：
// - 字段编号一经发布永不复用、永不改号；删字段时编号与字段名一并 retired 备注在此，
//   不许拿给新字段。
// - 新字段只许往后加新编号；新字段必须 optional 或带安全默认值，旧解码器忽略未知字段。
// - 改动本文件必须同步改 board_pb.py 编码器与 ai.js 解码器，三处一版一同上线。
// - prices 的 PriceSeries 三个平行 packed 数组与 board.json 的三元交错差分数组
//   [首时刻, 首价, 首来源, 间隔, 价, 来源, ...] 逐点等价：t[0] 为绝对分钟、
//   其后为间隔；p 为价；s 为来源码（1=脚本抓 2=浏览器抓 3=人工补充）。
// - 价格一律不用 double：现行数据价格最多 2 位小数，double 每值固定 8 B 且
//   gzip 后反而比 JSON 文本大；价格字段统一用 ×1000 放大整数 varint 编码
//   （price_scaled = round(price × 1000)，解码除以 1000），留到 3 位小数。
//   编码器遇到 >3 位小数的价格直接报错中止产出 pb（回退 JSON），不许静默截断；
//   真出现 4 位小数价格时先把本节放大倍数升到 ×10000 并三处同步改。
// - stock 用 optional 表达三态：字段出现=现售库存数（0 为售罄），不出现=JSON 的 null（失效/未知）。

syntax = "proto3";

package aishop;

message Board {
  string updated_at = 1;        // 价格数据版本（北京时间 'YYYY-MM-DD HH:MM'）
  string source = 2;            // 数据来源说明
  repeated Group groups = 3;    // 看板分组（现行 10 组）
  repeated PriceSeries prices = 4;  // 变价记录段（原 board.json 顶层 prices 对象，键为条目键）
  string stock_checked_at = 5;  // 最近一次库存核对时间
}

message Group {
  string id = 1;
  string name = 2;
  repeated Item items = 3;
}

message Item {
  int64 price = 1;              // ×1000 放大整数（见头部价格编码口径）
  string shop = 2;
  string platform = 3;
  optional int32 stock = 4;     // 不出现 = null
  string title = 5;
  string url = 6;               // 商品详情页链接（唯一键）
  string kind = 7;              // 品类标签，可为空串
  int32 same_source = 8;        // 同标题铺货合并数
  repeated Source sources = 9;  // 同标题其他来源（超过 1 个才出现）
  optional string pc = 10;      // 最近一次变价日期 'YYYY-MM-DD'
  optional int32 minq = 11;     // 起购量（>1 才出现）
  optional int32 b = 12;        // 引流标记（0=低价引流待审；1 为人工拉黑、不会进看板）
}

message Source {
  int64 price = 1;              // ×1000 放大整数（同 Item.price）
  string shop = 2;
  string platform = 3;
  optional int32 stock = 4;     // 不出现 = null
  string url = 5;
}

message PriceSeries {
  string key = 1;               // 平台短码:商品ID 或整链接（同 board.json prices 的键）
  repeated sint64 t = 2 [packed = true];  // 首点绝对分钟 + 其后间隔（均 >= 0）
  repeated int64 p = 3 [packed = true];   // 逐点价格，×1000 放大整数（同 Item.price）
  repeated uint32 s = 4 [packed = true];  // 逐点来源码 1/2/3
}
```

- 原文（board_pb.py）：

```python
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
```

- 原文（refresh.py 调用块）：

```python
    try:
        import board_pb
        board_pb.write_board_sidecars(board, DATA)  # board.pb（前端传输，校验后落盘）+ history 每轮备份；失败不影响主产出
    except Exception as e:
        print(f'board sidecars skipped: {e}', file=sys.stderr)
```

- 原文（stock_check.py 调用块）：

```python
    try:
        import board_pb
        board_pb.write_board_sidecars(base, DATA)  # board.pb（前端传输，校验后落盘）+ history 每轮备份；失败不影响主产出
    except Exception as e:
        print(f'board sidecars skipped: {e}', file=sys.stderr)
```

- 原文（README 条目）：

```markdown
- `data/board.pb` — 看板的 Protocol Buffers 传输版（结构正本 `scripts/board.proto`，`scripts/board_pb.py` 编码并回读深等价校验通过才落盘）；前端优先读它、拉不到/解坏回退 board.json；board.json 仍是管线内部与 Worker 的数据源
```

## frontend/shared/ai.js

### [D4] 烘焙进 ai.js 的看板快照（window.INLINE_BOARD 赋值）

- 原位置锚点：frontend/shared/ai.js 第 7–8 行（删除前基线 f04c1392：第 7 行 `window.INLINE_BOARD={...}` 赋值、第 8 行其终止符 `;`，位于文件头注释与语言预读行之后、应用逻辑本体之前）
- 删除原因：2026-12-06 单份合并（b10b823a）把当时（2026-12-06 11:54）的看板快照烘焙进共用 ai.js，此后无任何管线更新它、只会越来越旧。standalone 里 ai.js 后于页面内联看板执行，这行赋值把页面自带的新鲜 INLINE_BOARD 覆写成旧快照，先显旧数据再靠 board.json 拉取纠正；hub 里片段脚本被剥、它成唯一看板来源，同样先显旧快照。删除后 standalone 走页面自带 INLINE_BOARD（管线每轮随 index.html 刷新）即时渲染新鲜看板，hub 回退加载态等 board.json 到达再渲染（ken 2026-12-07 确认接受「没了就没了」）。消费块（删后第 764 行起 `if(window.INLINE_BOARD){...}`）是 INLINE_BOARD 的通用消费点、standalone 新鲜看板靠它即时渲染，非快照专属代码，不在删除之列
- 删除字节：278,517 B（赋值行 278,516 B＋`;` 行 1 B，不含行尾换行；ai.js 文件总长 364,854 → 86,335 B）
- 原文：体量过大不在此整段复制；删除前全文见提交 f04c1392 的 frontend/shared/ai.js 第 7–8 行（`git show f04c1392:frontend/shared/ai.js`），恢复时按锚点原位放回。快照数据本身（updated_at 2026-12-06 11:54）与当轮页面内联看板同源、历轮 board.json 均在 data/ 与服务端备份留档，删除不丢数据

## frontend/shared/ai.css

### [D5] 首屏遗留样式段清查删除（30 条无消费方规则）

- 原位置锚点：frontend/shared/ai.css（删除前基线 66509bf3，各规则行号：@keyframes ai-videoHoloLeft/Right/Center/Btn 第 82/89/96/102 行；.brand-tag 111、.brand-bar 119、.empty-state 557、.offer-col-right 878、.stock-badge 887/893/897、.site-offer-link 900/914、.site-list-shop 918/932、.shop-dir-name 937、.shop-dir-code 945、.site-online-link 957、.same-source-modal-backdrop 964、.same-source-modal 976、.modal-title 988、.modal-close-btn 994、.modal-sub 1005、.modal-seller-item 1010/1022、.modal-seller-price 1025、.modal-seller-info 1031、.modal-seller-shop 1035、.modal-seller-meta 1040、.bait-row.bye 1207；选择器均带 [data-mod="ai"] 前缀，除 keyframes 与 .bait-row.bye 外通式如上）
- 删除原因：2026-12-07 首屏遗留数据清查逐项核消费方：上述类名/动画名在 ai 页面标记、ai.js、ai.boot.js、hub ai module.js 中全量检索零命中（旧同源卖家弹窗 modal-* 体系已被 src/pc 浮层取代、site-list-shop/shop-dir-*/brand-* 为旧版式残段、ai-videoHolo* 四个 keyframes 无任何 animation 属性引用、.bait-row.bye 的 bye 类从无代码添加）；属已被新机制取代的废弃样式，进站必载 ai.css 时全程垫场。删除走安全边界：仅删确证无消费方的规则，同文件其余规则段外零改动
- 删除字节：6,581 B（30 条规则，ai.css 50,921 → 44,340 B）
- 配套：ai.css 版本戳 20261207m3 → 20261207m5（frontend/pages/ai-shop/index.html 第 14 行 link、frontend/hub/hub.js ai 模块 cssV），使删除对带缓存客户端即时生效
- 原文：

```css
@keyframes ai-videoHoloLeft{
      0%   { background-color: #B2E2B4; transform: translate(-8px, -4px) scale(1.04); }
      25%  { background-color: #8FDBB8; transform: translate(16px, -12px) scale(1.1); }
      50%  { background-color: #92C6F2; transform: translate(8px, 6px) scale(1.06); }
      75%  { background-color: #B9CFF8; transform: translate(-12px, -6px) scale(1.02); }
      100% { background-color: #B2E2B4; transform: translate(-8px, -4px) scale(1.04); }
    }
@keyframes ai-videoHoloRight{
      0%   { background-color: #98DBC5; transform: translate(10px, 6px) scale(1.05); }
      25%  { background-color: #9CC8F7; transform: translate(-16px, -8px) scale(1.1); }
      50%  { background-color: #A7D0F7; transform: translate(-8px, 8px) scale(1.04); }
      75%  { background-color: #BDE7D5; transform: translate(14px, -6px) scale(1.08); }
      100% { background-color: #98DBC5; transform: translate(10px, 6px) scale(1.05); }
    }
@keyframes ai-videoHoloCenter{
      0%   { background-color: #9EDDC5; transform: translateY(0px) scale(1.02); }
      33%  { background-color: #9FCAF5; transform: translateY(-14px) scale(1.12); }
      66%  { background-color: #CFE7FB; transform: translateY(6px) scale(0.98); }
      100% { background-color: #9EDDC5; transform: translateY(0px) scale(1.02); }
    }
@keyframes ai-videoHoloBtn{
      0%   { background-position: 0% 50%; }
      50%  { background-position: 100% 50%; }
      100% { background-position: 0% 50%; }
    }
[data-mod="ai"] .brand-tag{
      display: inline-flex;
      align-items: center;
      font-size: 12px;
      font-weight: 800;
      letter-spacing: 1.6px;
      color: var(--text-secondary);
    }
[data-mod="ai"] .brand-bar{
      width: 4px;
      height: 15px;
      background-color: var(--theme-accent);
      border-radius: 3px;
      margin-right: 8px;
      transition: background-color 0.45s ease;
    }
[data-mod="ai"] .empty-state{
      grid-column: 1 / -1;
      text-align: center;
      padding: 42px 20px;
      color: var(--text-secondary);
      font-size: 14px;
    }
[data-mod="ai"] .offer-col-right{
      flex-shrink: 0;
      display: flex;
      flex-direction: column;
      align-items: flex-end;
      gap: 6px;
      text-align: right;
      min-width: 62px;
    }
[data-mod="ai"] .stock-badge{
      font-size: 11px;
      font-weight: 600;
      color: var(--text-muted);
      white-space: nowrap;
    }
[data-mod="ai"] .stock-badge.low-stock{
      color: #DC2626;
      font-weight: 800;
    }
[data-mod="ai"][data-dark="true"] .stock-badge.low-stock{
      color: #F87171;
    }
[data-mod="ai"] .site-offer-link{
      display: inline-flex;
      justify-content: center;
      align-items: center;
      padding: 5px 8.5px;
      border-radius: 9px;
      background: var(--theme-tag-bg);
      color: var(--theme-tag-text);
      text-decoration: none;
      font-size: 10.5px;
      font-weight: 800;
      transition: transform 0.22s ease, filter 0.22s ease;
      white-space: nowrap;
    }
[data-mod="ai"][data-dark="true"] .site-offer-link{
      background: rgba(147, 197, 253, 0.12);
      color: var(--orb-color-2);
    }
[data-mod="ai"] .site-list-shop{
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 12px;
      padding: 14px 16px;
      background: var(--card-bg);
      border: 1px solid var(--card-border);
      border-radius: 18px;
      box-shadow: 0 4px 15px rgba(15, 23, 42, 0.03);
      text-decoration: none;
      color: inherit;
      transition: transform 0.25s cubic-bezier(0.2, 0.8, 0.2, 1), box-shadow 0.25s ease, border-color 0.25s ease;
    }
[data-mod="ai"] .site-list-shop:hover{
      transform: translateY(-2px);
      border-color: var(--orb-color-2);
      box-shadow: 0 10px 22px -10px var(--search-glow);
    }
[data-mod="ai"] .shop-dir-name{
      font-size: 14px;
      font-weight: 800;
      color: var(--text-primary);
      display: flex;
      align-items: center;
      gap: 5px;
    }
[data-mod="ai"] .shop-dir-code{
      margin-top: 4px;
      font-size: 11.5px;
      color: var(--text-muted);
      font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
    }
[data-mod="ai"] .site-online-link{
      color: var(--theme-accent);
      font-weight: 800;
      text-decoration: none;
      border-bottom: 1px solid currentColor;
      padding-bottom: 1px;
    }
[data-mod="ai"] .same-source-modal-backdrop{
      position: fixed;
      inset: 0;
      background: rgba(15, 23, 42, 0.42);
      backdrop-filter: blur(4px);
      -webkit-backdrop-filter: blur(4px);
      z-index: 200;
      display: none;
      align-items: center;
      justify-content: center;
      padding: 18px;
    }
[data-mod="ai"] .same-source-modal{
      width: 100%;
      max-width: 460px;
      background: var(--card-bg);
      border: 1px solid var(--card-border);
      border-radius: 22px;
      padding: 18px;
      box-shadow: 0 24px 48px -12px rgba(15, 23, 42, 0.28);
      max-height: 80vh;
      display: flex;
      flex-direction: column;
    }
[data-mod="ai"] .modal-title{
      font-size: 15px;
      font-weight: 800;
      color: var(--text-primary);
      line-height: 1.4;
    }
[data-mod="ai"] .modal-close-btn{
      border: none;
      background: var(--page-bg);
      color: var(--text-secondary);
      width: 28px;
      height: 28px;
      border-radius: 50%;
      font-size: 14px;
      cursor: pointer;
      flex-shrink: 0;
    }
[data-mod="ai"] .modal-sub{
      font-size: 11.5px;
      color: var(--text-secondary);
      margin-bottom: 12px;
    }
[data-mod="ai"] .modal-seller-item{
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 10px;
      padding: 10px 12px;
      border-radius: 14px;
      background: var(--page-bg);
      border: 1px solid var(--card-border);
      text-decoration: none;
      color: inherit;
    }
[data-mod="ai"] .modal-seller-item:hover{
      border-color: var(--theme-accent);
    }
[data-mod="ai"] .modal-seller-price{
      font-size: 15px;
      font-weight: 800;
      color: var(--theme-accent);
      min-width: 56px;
    }
[data-mod="ai"] .modal-seller-info{
      flex: 1;
      min-width: 0;
    }
[data-mod="ai"] .modal-seller-shop{
      font-size: 13px;
      font-weight: 700;
      color: var(--text-primary);
    }
[data-mod="ai"] .modal-seller-meta{
      font-size: 11px;
      color: var(--text-muted);
      margin-top: 2px;
    }
[data-mod="ai"] .bait-row.bye{ transition: height .28s ease, opacity .28s ease; opacity: 0; }
```
