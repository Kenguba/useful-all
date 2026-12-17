#!/usr/bin/env python3
"""AI账号商铺 · 看板每轮 JSON 原件备份（纯代码，零依赖）

board.json 落盘后被 refresh.py / stock_check.py 调用：往 data/history/
留一份本轮 JSON 原件（board-<北京时间戳>.json），只保留最近
HISTORY_KEEP 份，旧的自动清理（防无限堆积）。

本模块的备份逻辑原在 board_pb.py 内（与 board.pb 产出同行）；Protocol
Buffers 传输评估结案后 pb 产出整套撤除，备份是 ken 定版规矩、单独拆到
本模块保留（结案记录见仓根 文档/Protocol Buffers 选用说明.md）。
"""
import json, os
from datetime import datetime, timezone, timedelta

BJ = timezone(timedelta(hours=8))
HISTORY_KEEP = 24  # 每轮备份保留上限（单份约 300 KB，上限约 7 MB）

def backup_board(board, data_dir):
    """把本轮 board 以 JSON 原件存进 data/history/，并清理到最近 HISTORY_KEEP 份；返回备份路径。"""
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
