#!/usr/bin/env python3
"""AI账号商铺 · 看板派生产物（纯代码，零依赖）

board.json 落盘后被 refresh.py / stock_check.py 调用，一次产出三件由
board 与 index.html 派生的小文件（三件都可由本体随时重建，本体不变）：

- data/board-ver.json：只含 updated_at；页面进站轻量对版用，同版就不再
  整份拉 board.json（ken 2026-12-07）
- data/prices.json：board 的 prices 价格史段单独成文；内嵌看板不带该段，
  变价弹窗打开时按需拉这一份，不再整份拉 board.json
- fragment.html：index.html 的 [data-mod] 标记片段（去掉内嵌看板脚本块），
  供总汇 hub 抓取装配；此前 hub 抓整页 276KB 只为约 11KB 标记，内嵌看板
  数据传过去又被剥掉从不消费
"""
import json, os, re


def _fragment(page):
    start = page.index('<div data-mod="ai"')
    end = page.index('<script>\n/* standalone shell adapter')
    frag = page[start:end]
    frag = re.sub(r'<!--INLINE-BOARD-START-->.*?<!--INLINE-BOARD-END-->', '', frag, flags=re.S)
    frag = re.sub(r'\n{3,}', '\n\n', frag)
    return frag.rstrip() + '\n'


def write_sidecars(board, base_dir, data_dir):
    """由本轮 board 与（已同步内嵌块的）index.html 派生三件小文件；返回写出路径列表。"""
    out = []
    ver_path = os.path.join(data_dir, 'board-ver.json')
    with open(ver_path, 'w', encoding='utf-8') as f:
        json.dump({'updated_at': board.get('updated_at')}, f, ensure_ascii=False, separators=(',', ':'))
    out.append(ver_path)
    prices_path = os.path.join(data_dir, 'prices.json')
    with open(prices_path, 'w', encoding='utf-8') as f:
        json.dump(board.get('prices') or {}, f, ensure_ascii=False, separators=(',', ':'))
    out.append(prices_path)
    with open(os.path.join(base_dir, 'index.html'), encoding='utf-8') as f:
        page = f.read()
    frag_path = os.path.join(base_dir, 'fragment.html')
    with open(frag_path, 'w', encoding='utf-8') as f:
        f.write(_fragment(page))
    out.append(frag_path)
    return out
