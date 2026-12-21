#!/usr/bin/env python3
"""Protocol Buffers 编解码（手写 varint，零依赖）— AI账号商铺

ken 2026-12-21 定版：看板与全量池都上 Protocol Buffers 二进制格式。
字段编号与原始 key 名以 proto/ai-shop.proto 为唯一配置表，前后端共用：
本文件是 Python 侧（刷新管线编码、全量池读回），前端解码在
frontend/shared/ai.js 的 PB-START..PB-END 段，两边编号必须一致。

内存形态不变：价格史仍是三元数组 [时刻, 价, 来源]（92 进制分段地基），
看板仍是与 board.json 逐项等价的 dict；本文件只做落盘/读回的格式转换。
"""
import json, struct

# 平台枚举（proto Platform）：商品键去平台前缀改存枚举，编号永不改义
_PLATFORMS = {'16688': 1, 'wzyp': 2, 'catfk': 3, 'aicdks': 4, 'huabf': 5}
_PLATFORM_CODES = {v: k for k, v in _PLATFORMS.items()}

_B92 = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz-_!#$%&'()*+,./:;<=>?@[]^`{|}~"
_B92_IDX = {c: i for i, c in enumerate(_B92)}


def _enc92(n):
    out = ''
    while True:
        out = _B92[n % 92] + out
        n //= 92
        if not n:
            return out


def _dec92(s):
    v = 0
    for c in s:
        v = v * 92 + _B92_IDX[c]
    return v


# ---- Protocol Buffers 基础原语（varint / tag / 长度分隔 / packed） ----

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


def _tag(field, wire):
    return _varint((field << 3) | wire)


def _f_varint(field, n):
    return _tag(field, 0) + _varint(n)


def _f_bytes(field, payload):
    return _tag(field, 2) + _varint(len(payload)) + payload


def _f_str(field, s):
    return _f_bytes(field, s.encode('utf-8'))


def _f_packed(field, values):
    return _f_bytes(field, b''.join(_varint(v) for v in values))


def _f_double(field, x):
    return _tag(field, 1) + struct.pack('<d', x)


def _read_varint(buf, pos):
    result = 0
    shift = 0
    while True:
        b = buf[pos]
        pos += 1
        result |= (b & 0x7F) << shift
        if not b & 0x80:
            return result, pos
        shift += 7


def _fields(buf):
    """逐字段产出 (编号, wire 类型, 值)：wire0=varint 整数，wire2=bytes，
    wire1=double；未知编号由调用方跳过（版本兼容）。"""
    pos = 0
    end = len(buf)
    while pos < end:
        tag, pos = _read_varint(buf, pos)
        field, wire = tag >> 3, tag & 7
        if wire == 0:
            value, pos = _read_varint(buf, pos)
        elif wire == 2:
            size, pos = _read_varint(buf, pos)
            value = buf[pos:pos + size]
            pos += size
        elif wire == 1:
            value = struct.unpack_from('<d', buf, pos)[0]
            pos += 8
        elif wire == 5:
            value = buf[pos:pos + 4]
            pos += 4
        else:
            raise ValueError(f'bad wire type {wire}')
        yield field, wire, value


def _packed_values(payload):
    values = []
    pos = 0
    while pos < len(payload):
        value, pos = _read_varint(payload, pos)
        values.append(value)
    return values


def _packed_doubles(payload):
    return list(struct.unpack(f'<{len(payload) // 8}d', payload))


# ---- 价格值编码：整数分 (分<<1)，非整数分逃逸 ----

def _price_value(price, escapes):
    cents = price * 100
    rounded = round(cents)
    if price >= 0 and abs(cents - rounded) < 1e-6:
        return rounded << 1
    escapes.append(float(price))
    return ((len(escapes) - 1) << 1) | 1


def _price_from_value(value, escapes):
    if value & 1:
        return escapes[value >> 1]
    return (value >> 1) / 100


# ---- PriceRecord：商品键 + packed 时刻/价/来源 ----

def encode_record(key, rec):
    """(商品键, 三元数组) -> PriceRecord bytes。rec 须为 92 进制分段地基
    格式（refresh.py _encode_points 产出）；旧差分数字格式先迁移再编码。"""
    code, sep, rest = key.partition(':')
    platform = _PLATFORMS.get(code) if sep else None
    if platform:
        out = _f_str(1, rest)
    else:
        platform = 0
        out = _f_str(1, key)
    times, prices, sources, escapes = [], [], [], []
    for i in range(0, len(rec), 3):
        slot = rec[i]
        if not isinstance(slot, str):
            raise ValueError(f'record not migrated to segment format: {key}')
        if len(slot) > 2:  # 地基点：完整 epoch 分钟
            times.append((_dec92(slot) << 1) | 1)
        else:  # 段内点：距地基 5 分钟单位偏移，余数在来源槽
            times.append(_dec92(slot) << 1)
        prices.append(_price_value(rec[i + 1], escapes))
        sources.append(int(rec[i + 2]))
    out += _f_packed(2, times)
    out += _f_packed(3, prices)
    out += _f_packed(4, sources)
    if platform:
        out += _f_varint(5, platform)
    if escapes:
        out += _f_bytes(6, b''.join(struct.pack('<d', x) for x in escapes))
    return out


def decode_record(buf):
    """PriceRecord bytes -> (商品键, 三元数组)，与 JSON 版逐点等价。"""
    key, platform = '', 0
    times, prices, sources, escapes = [], [], [], []
    for field, wire, value in _fields(buf):
        if field == 1:
            key = value.decode('utf-8')
        elif field == 2:
            times = _packed_values(value)
        elif field == 3:
            prices = _packed_values(value)
        elif field == 4:
            sources = _packed_values(value)
        elif field == 5:
            platform = value
        elif field == 6:
            escapes = _packed_doubles(value)
    if platform in _PLATFORM_CODES:
        key = _PLATFORM_CODES[platform] + ':' + key
    rec = []
    for t, p, s in zip(times, prices, sources):
        rec += [_enc92(t >> 1), _price_from_value(p, escapes), s]
    return key, rec


def encode_price_log(items):
    """全量池分片 {商品键: 三元数组} -> PriceLog bytes（v=5）。"""
    out = b''.join(_f_bytes(1, encode_record(k, v)) for k, v in items.items())
    return out + _f_varint(2, 5)


def decode_price_log(buf):
    items = {}
    for field, wire, value in _fields(buf):
        if field == 1:
            key, rec = decode_record(value)
            items[key] = rec
    return items


def encode_prices(prices):
    """看板价格史段 {商品键: 三元数组} -> Prices bytes（data/prices.bin）。"""
    return b''.join(_f_bytes(1, encode_record(k, v)) for k, v in prices.items())


def decode_prices(buf):
    return decode_price_log(buf)


# ---- Board：与 board.json 逐项等价的 dict <-> Board bytes ----
# 已知键按 proto 编号编码；未知键进 extra_json 原样带回，不丢字段。
# optional 字段即使为 0/空串也写 tag，保住「键在不在」与 null 的区别。

def _enc_price_fields(obj, price_field, raw_field):
    price = obj['price']
    cents = price * 100
    rounded = round(cents)
    if price >= 0 and abs(cents - rounded) < 1e-6:
        return _f_varint(price_field, rounded << 1)
    return _f_double(raw_field, float(price))


def _enc_stock_fields(obj, stock_field, null_field):
    if 'stock' not in obj:
        return b''
    if obj['stock'] is None:
        return _f_varint(null_field, 1)
    stock = int(obj['stock'])
    return _f_varint(stock_field, (stock << 1) ^ (stock >> 63))  # sint64 zigzag


def _enc_extra(obj, known):
    extra = {k: v for k, v in obj.items() if k not in known}
    return _f_str(15, json.dumps(extra, ensure_ascii=False)) if extra else b''


_SOURCE_KNOWN = {'price', 'shop', 'platform', 'stock', 'url'}
_ITEM_KNOWN = {'price', 'shop', 'platform', 'stock', 'title', 'url', 'kind',
               'same_source', 'sources', 'pc', 'minq'}
_GROUP_KNOWN = {'id', 'name', 'items'}
_BOARD_KNOWN = {'updated_at', 'source', 'groups', 'prices', 'stock_checked_at'}


def _encode_source(src):
    out = b''
    if 'price' in src:
        out += _enc_price_fields(src, 1, 7)
    if 'shop' in src:
        out += _f_str(2, src['shop'])
    if 'platform' in src:
        out += _f_str(3, src['platform'])
    out += _enc_stock_fields(src, 4, 6)
    if 'url' in src:
        out += _f_str(5, src['url'])
    return out + _enc_extra(src, _SOURCE_KNOWN)


def _encode_item(item):
    out = b''
    if 'price' in item:
        out += _enc_price_fields(item, 1, 13)
    if 'shop' in item:
        out += _f_str(2, item['shop'])
    if 'platform' in item:
        out += _f_str(3, item['platform'])
    out += _enc_stock_fields(item, 4, 12)
    if 'title' in item:
        out += _f_str(5, item['title'])
    if 'url' in item:
        out += _f_str(6, item['url'])
    if 'kind' in item:
        out += _f_str(7, item['kind'])
    if 'same_source' in item:
        out += _f_varint(8, int(item['same_source']))
    for src in item.get('sources') or []:
        out += _f_bytes(9, _encode_source(src))
    if 'pc' in item:
        out += _f_str(10, item['pc'])
    if 'minq' in item:
        out += _f_varint(11, int(item['minq']))
    return out + _enc_extra(item, _ITEM_KNOWN)


def _encode_group(group):
    out = b''
    if 'id' in group:
        out += _f_str(1, group['id'])
    if 'name' in group:
        out += _f_str(2, group['name'])
    for item in group.get('items') or []:
        out += _f_bytes(3, _encode_item(item))
    return out + _enc_extra(group, _GROUP_KNOWN)


def encode_board(board):
    out = b''
    if 'updated_at' in board:
        out += _f_str(1, board['updated_at'])
    if 'source' in board:
        out += _f_str(2, board['source'])
    for group in board.get('groups') or []:
        out += _f_bytes(3, _encode_group(group))
    for key, rec in (board.get('prices') or {}).items():
        out += _f_bytes(4, encode_record(key, rec))
    if 'stock_checked_at' in board:
        out += _f_str(5, board['stock_checked_at'])
    return out + _enc_extra(board, _BOARD_KNOWN)


def _dec_price_stock(obj, field, value, price_field, raw_field, stock_field, null_field):
    if field == price_field:
        obj['price'] = (value >> 1) / 100
    elif field == raw_field:
        obj['price'] = value
    elif field == stock_field:
        obj['stock'] = (value >> 1) ^ -(value & 1)
    elif field == null_field:
        obj['stock'] = None


def _decode_source(buf):
    src = {}
    for field, wire, value in _fields(buf):
        _dec_price_stock(src, field, value, 1, 7, 4, 6)
        if field == 2:
            src['shop'] = value.decode('utf-8')
        elif field == 3:
            src['platform'] = value.decode('utf-8')
        elif field == 5:
            src['url'] = value.decode('utf-8')
        elif field == 15:
            src.update(json.loads(value.decode('utf-8')))
    return src


def _decode_item(buf):
    item = {}
    for field, wire, value in _fields(buf):
        _dec_price_stock(item, field, value, 1, 13, 4, 12)
        if field == 2:
            item['shop'] = value.decode('utf-8')
        elif field == 3:
            item['platform'] = value.decode('utf-8')
        elif field == 5:
            item['title'] = value.decode('utf-8')
        elif field == 6:
            item['url'] = value.decode('utf-8')
        elif field == 7:
            item['kind'] = value.decode('utf-8')
        elif field == 8:
            item['same_source'] = value
        elif field == 9:
            item.setdefault('sources', []).append(_decode_source(value))
        elif field == 10:
            item['pc'] = value.decode('utf-8')
        elif field == 11:
            item['minq'] = value
        elif field == 15:
            item.update(json.loads(value.decode('utf-8')))
    return item


def _decode_group(buf):
    group = {}
    for field, wire, value in _fields(buf):
        if field == 1:
            group['id'] = value.decode('utf-8')
        elif field == 2:
            group['name'] = value.decode('utf-8')
        elif field == 3:
            group.setdefault('items', []).append(_decode_item(value))
        elif field == 15:
            group.update(json.loads(value.decode('utf-8')))
    group.setdefault('items', [])
    return group


def decode_board(buf):
    board = {}
    for field, wire, value in _fields(buf):
        if field == 1:
            board['updated_at'] = value.decode('utf-8')
        elif field == 2:
            board['source'] = value.decode('utf-8')
        elif field == 3:
            board.setdefault('groups', []).append(_decode_group(value))
        elif field == 4:
            key, rec = decode_record(value)
            board.setdefault('prices', {})[key] = rec
        elif field == 5:
            board['stock_checked_at'] = value.decode('utf-8')
        elif field == 15:
            board.update(json.loads(value.decode('utf-8')))
    return board
