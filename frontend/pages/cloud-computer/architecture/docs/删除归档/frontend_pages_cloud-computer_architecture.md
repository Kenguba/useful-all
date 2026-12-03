# 删除归档：frontend/pages/cloud-computer/architecture

本文件是源目录 `frontend/pages/cloud-computer/architecture` 的删除归档：该目录下源文件被移除的代码集中存放在此，不直接删除。归档不参与运行、不计入生产代码量；恢复时按每条的原位置锚点原位放回。
「删除字节」口径：所存原文自身字节数（UTF-8，不含行尾换行）。

## index.html

### [v29] CSS 规则 .grid.cols-3（宽屏 3 列）

- 日期：2026-12-04；版本：v29；状态：已归档
- 原位置锚点：`<style>` 内，前邻 `.grid{display:grid;grid-template-columns:repeat(2,1fr);gap:12px}`，后邻 `.card{background:var(--surface);...}`
- 删除原因：死规则——全文件（静态 HTML、JS className/classList 赋值、克隆源 DOM）无任何元素带 cols-3 类，该规则永不匹配；按《无伤安全减量》只删已证实无引用者
- 删除字节：49 B
- 原文：

```css
.grid.cols-3{grid-template-columns:repeat(3,1fr)}
```

### [v29] CSS 规则 .grid.cols-3（@media max-width:900px 内）

- 日期：2026-12-04；版本：v29；状态：已归档
- 原位置锚点：`@media (max-width:900px)` 块内，前邻 `.repo-row{grid-template-columns:1fr}`，后邻 `.sub-grid{grid-template-columns:repeat(2,1fr)}`
- 删除原因：同上，cols-3 类全文件零使用，该断点规则永不匹配
- 删除字节：49 B
- 原文：

```css
.grid.cols-3{grid-template-columns:repeat(2,1fr)}
```

### [v29] CSS 选择器片段 ,.grid.cols-3（@media max-width:620px 内）

- 日期：2026-12-04；版本：v29；状态：已归档
- 原位置锚点：`@media (max-width:620px)` 块内规则 `.grid,.grid.cols-3{grid-template-columns:1fr}` 的选择器后半段，前邻 `.conn{padding-left:0}`，后邻 `.relay-grid{grid-template-columns:1fr}`；删后该规则为 `.grid{grid-template-columns:1fr}`，.grid 行为不变
- 删除原因：同上，合并选择器中的死分支，删之不影响 .grid 本身
- 删除字节：13 B
- 原文：

```css
,.grid.cols-3
```

### [v29] CSS 规则 #splitPreviewInner .pv-note

- 日期：2026-12-04；版本：v29；状态：已归档
- 原位置锚点：`<style>` 内，前邻 `#splitPreviewInner .pv-topo .conn{padding-left:0}`，后邻 `#splitPreviewInner .node p{font-size:14px;line-height:1.6}`
- 删除原因：死规则——pv-note 类全文件唯一产生处是同批删除的死函数 spNote（见下条），无静态元素、无其他 JS 赋值，该规则永不匹配
- 删除字节：195 B
- 原文：

```css
#splitPreviewInner .pv-note{font-size:12.5px;color:var(--accent);background:var(--accent-soft);border:1px dashed var(--accent);border-radius:10px;padding:8px 12px;margin:0 0 12px;font-weight:600}
```

### [v29] JS 函数 stZoomAt

- 日期：2026-12-04；版本：v29；状态：已归档
- 原位置锚点：分节手势脚本内，前邻单行函数 `function stReset(st){...}`，后邻 `function stLayout(st){`
- 删除原因：死代码——全文件词界检索仅定义处 1 次、零调用（分节缩放走各自引擎与 __createPinchEngine，不经此函数）
- 删除字节：212 B
- 原文：

```js
function stZoomAt(st,fx,fy,ns){
ns=Math.max(1,Math.min(4,ns));
if(ns===st.s)return;
var r=st.s;st.tx=fx-(ns/r)*(fx-st.tx);st.ty=fy-(ns/r)*(fy-st.ty);st.s=ns;
if(st.s<=1.02){st.s=1;st.tx=0;st.ty=0;}
stApply(st);
}
```

### [v29] JS 函数 spNote

- 日期：2026-12-04；版本：v29；状态：已归档
- 原位置锚点：分屏预览脚本内，前邻函数以 `return w;}` 收尾（pv-topo 包装函数），后邻 `function spBand(cls){...}`
- 删除原因：死代码——全文件词界检索仅定义处 1 次、零调用；其产生的 .pv-note 元素从未被创建，对应 CSS 规则同批归档（见上）
- 删除字节：109 B
- 原文：

```js
function spNote(text){
var n=document.createElement('p');n.className='pv-note';n.textContent=text;return n;
}
```
