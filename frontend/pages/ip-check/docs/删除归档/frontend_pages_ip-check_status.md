# 删除归档 · frontend/pages/ip-check/status/

来源目录现行路径：frontend/pages/ip-check/status/
本文件只收该目录的删除留底，格式与恢复办法见仓内《无伤安全减量》。

### [E1] 状态页旧键值行 rowHtml（2026-12-03，v50）
- 位置锚点：status/index.html 内联脚本（hostOf 之前、paint 之前）
- 原因：ken 定状态页改用连通页同款行版式（左图标／中三行／右两行／等高对齐），旧 kv 行（无图标、名与类别同行、行高不齐）整体替换
- 状态：已删除（可恢复）
```js
function rowHtml(s,r){
  if(!r)return "<div class='kv-row'><span class='kv-k'>"+escHtml(s.n)+"<span style='color:var(--tm);font-size:12px'> · "+escHtml(s.c)+"</span></span><span class='kv-v'><span class='chip'>状态未知</span></span></div>";
  const m=IND[r.ind]||IND.none;
  const inc=r.incidents&&r.incidents.length?"<div class='news-m'>"+escHtml(r.incidents[0].name)+"</div>":"";
  return "<div class='kv-row'><span class='kv-k'><a href='"+s.page+"' target='_blank' rel='noopener'>"+escHtml(s.n)+"</a><span style='color:var(--tm);font-size:12px'> · "+escHtml(s.c)+"</span>"+inc+"</span><span class='kv-v'><span class='chip "+m.cls+"'>"+m.txt+"</span></span></div>";
}
```
