#!/usr/bin/env python3
"""AI账号商铺 · 看板派生产物（纯代码，零依赖）

board.json 落盘后被 refresh.py / stock_check.py 调用，一次产出三件由
board 与 index.html 派生的小文件（三件都可由本体随时重建，本体不变）：

- data/board-ver.json：只含 updated_at；页面进站轻量对版用，同版就不再
  整份拉 board.json（ken 2026-12-07）
- data/prices.json：board 的 prices 价格史段单独成文；内嵌看板不带该段，
  变价弹窗打开时按需拉这一份，不再整份拉 board.json
- data/prices.bin：prices 段的 Protocol Buffers 二进制版（schema 见
  proto/ai-shop.proto），前端优先拉 .bin 手写解码失败退回 JSON；
  看板本体数组化 JSON(78KB)小于 proto 版(97KB)走数组化映射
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
    import proto_codec
    prices_bin_path = os.path.join(data_dir, 'prices.bin')
    with open(prices_bin_path, 'wb') as f:
        f.write(proto_codec.encode_prices(board.get('prices') or {}))
    out.append(prices_bin_path)
    with open(os.path.join(base_dir, 'index.html'), encoding='utf-8') as f:
        page = f.read()
    frag_path = os.path.join(base_dir, 'fragment.html')
    with open(frag_path, 'w', encoding='utf-8') as f:
        f.write(_fragment(page))
    out.append(frag_path)
    return out

# 传输优化（2026-12-22）：board/shops 数组化落盘，读回逐字还原原对象。
# item=[price,shopIdx,platIdx,stock,title,urlKey,kind,same,pc,minq,sources]
# source=[price,shopIdx,platIdx,stock,urlKey]（首条 leader 重复不存，还原时补回）
# shop=[platIdx,name,code,url?]（url 可由平台前缀+code 还原时省略）
_GOODS=[('16688','https://www.16688.com.cn/goods/'),('16688','https://16688.com.cn/goods/'),
        ('wzyp','https://wzyp.cn/item/'),('catfk','https://catfk.com/item/'),
        ('aicdks','https://aicdks.com/product/'),('huabf','https://sms.huabfoo.store/#')]
_SHOP_PFX={'16688':'https://www.16688.com.cn/shop/','云猫寄售':'https://catfk.com/shop/',
           '自建站':'https://','链动小铺':'https://wzyp.cn/shop/'}
def _ukey(u):
    for c,p in _GOODS:
        if u.startswith(p): return c+':'+u[len(p):]
    return u
def _uurl(k):
    c,sep,r=str(k).partition(':')
    if sep:
        for cc,p in _GOODS:
            if cc==c: return p+r
    return k
def _int(p): return int(p) if isinstance(p,float) and p.is_integer() else p
def pack_board(b):
    if b.get('v')==2: return b
    shops,plats=[],[]
    def idx(lst,v):
        if v not in lst: lst.append(v)
        return lst.index(v)
    groups=[]
    for g in b.get('groups',[]):
        items=[]
        for it in g.get('items',[]):
            _src=it.get('sources') or []
            src=[[ _int(s['price']),idx(shops,s['shop']),idx(plats,s['platform']),s['stock'],_ukey(s['url'])]
                 for s in _src[1:]]
            if src and _src[0]['stock']!=it['stock']: src[0]=src[0]+[_src[0]['stock']]
            row=[_int(it['price']),idx(shops,it['shop']),idx(plats,it['platform']),it['stock'],
                 it['title'],_ukey(it['url']),it.get('kind',''),it.get('same_source',1),
                 it.get('pc',''),it.get('minq',0),src]
            while row and row[-1] in ('',0,[]): row.pop()
            items.append(row)
        groups.append({'id':g['id'],'name':g['name'],'items':items})
    out={k:v for k,v in b.items() if k!='groups'}
    out.update(v=2,shops=shops,plats=plats,groups=groups)
    return out
def unpack_board(b):
    if not b or b.get('v')!=2: return b
    shops,plats=b.get('shops') or [],b.get('plats') or []
    groups=[]
    for g in b.get('groups',[]):
        items=[]
        for r in g.get('items',[]):
            r=list(r)+[None]*11
            it={'price':r[0],'shop':shops[r[1]],'platform':plats[r[2]],'stock':r[3],
                'title':r[4],'url':_uurl(r[5]),'kind':r[6] or '','same_source':r[7] or 1}
            if r[9]: it['minq']=r[9]
            src=r[10] or []
            if src:
                lead={'price':r[0],'shop':it['shop'],'platform':it['platform'],'stock':src[0][5] if len(src[0])>5 else r[3],'url':it['url']}
                it['sources']=[lead]+[{'price':s[0],'shop':shops[s[1]],'platform':plats[s[2]],
                                        'stock':s[3],'url':_uurl(s[4])} for s in src]
            if r[8]: it['pc']=r[8]
            items.append(it)
        groups.append({'id':g['id'],'name':g['name'],'items':items})
    out={k:v for k,v in b.items() if k not in ('groups','shops','plats','v')}
    out['groups']=groups
    return out
def pack_shops(s):
    plats=[]
    rows=[]
    for x in s.get('shops',[]):
        if x['platform'] not in plats: plats.append(x['platform'])
        row=[plats.index(x['platform']),x['name'],x['code']]
        if x['url']!=_SHOP_PFX.get(x['platform'],'')+x['code']: row.append(x['url'])
        rows.append(row)
    return {'updated_at':s.get('updated_at'),'total':s.get('total'),'v':2,
            'plats':[[p,_SHOP_PFX.get(p,'')] for p in plats],'shops':rows}
