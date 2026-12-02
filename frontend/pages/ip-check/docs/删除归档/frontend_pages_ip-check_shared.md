# 删除归档：frontend/pages/ip-check/shared

本文件是源目录 `frontend/pages/ip-check/shared` 的删除归档：该目录下源文件被移除的代码集中存放在此，不直接删除。归档不参与运行、不计入生产代码量；恢复时按每条的原位置锚点原位放回。
「删除字节」口径：所存原文自身字节数（UTF-8，不含行尾换行）。

## ipc-common.css

### [D1] 规则 .fade-swap

- 原位置锚点：frontend/pages/ip-check/shared/ipc-common.css 第 152 行（b11c95d 基线）
- 删除原因：选择器在全站 HTML/JS 中零命中的死规则（D1-1 逐规则核查）
- 删除字节：40 B
- 原文：

```css
.fade-swap{transition:opacity .18s ease}
```

## ipc-common.js

### [E1] 长调用改短函数（dq / dqa / ce / ae）

- 原位置锚点：定义加在文件首行 "use strict"; 之后；调用点遍布全文件（7f6f4b49 基线）
- 删除原因：按无伤安全减量 JS 命名条，长调用出现 2 次以上起短名；原长写形式被短函数调用取代
- 日期／版本／状态：2026-12-03／v26／已归档
- 净减字节：417 B（本文件，含定义行新增）
- 原文（替换对照，逆向替换即恢复）：

```text
新增定义：window.dq=s=>document.querySelector(s);window.dqa=s=>document.querySelectorAll(s);window.ce=(t,...a)=>document.createElement(t,...a);window.ae=(t,...a)=>t.addEventListener(...a);
document.querySelectorAll( → dqa(（5 处）
document.querySelector( → dq(（3 处）
document.createElement( → ce(（8 处）
目标.addEventListener( → ae(目标,（19 处，含 $(...) 目标 1 处）
```

## ipc-router.js

### [E1] 长调用改短函数

- 原位置锚点：全文件调用点（7f6f4b49 基线）；短函数定义在 shared/ipc-common.js，本文件在其后加载
- 删除原因：同 ipc-common.js [E1]
- 日期／版本／状态：2026-12-03／v26／已归档
- 净减字节：188 B
- 原文（替换对照）：

```text
document.querySelector( → dq(（2 处）
document.createElement( → ce(（6 处）
目标.addEventListener( → ae(目标,（2 处）
```

## ipc-data.js

### [E1] 长调用改短函数

- 原位置锚点：signal.addEventListener("abort",...) 一处（7f6f4b49 基线）
- 删除原因：同 ipc-common.js [E1]（本文件与同批文件合计出现 2 次以上，统一改短）
- 日期／版本／状态：2026-12-03／v26／已归档
- 净减字节：14 B
- 原文（替换对照）：

```text
signal.addEventListener( → ae(signal,（1 处）
```

## ipc-common.css

### [E2] 选择器组改 :is() 分组

- 原位置锚点：.nav-item 深色规则组与 .ipc-table 规则组（7f6f4b49 基线）
- 删除原因：按无伤安全减量 CSS 分组条，公共前缀只写一次；两组括号内权重相等，权重不变
- 日期／版本／状态：2026-12-03／v26／已归档
- 净减字节：20 B
- 原文：

```css
[data-dark="true"] .nav-item:active,[data-dark="true"] .nav-item.sliding-hover
.ipc-table td,.ipc-table th
```

### [E3] .kv-k / .kv-v flex 修正（长值溢出修复，非删除）
- 锚点：.kv-row 规则组内，.kv-k 在 .kv-v 之前
- 日期／版本／状态：2026-12-03／v27／已修改（原文如下，可按原文回滚）
- 原因：.kv-v flex:none 永不收缩、.kv-k min-width:0 可被挤没，长值（UA、WebGL 串）冲出卡片并把标签挤成竖排；改 .kv-k flex:none 保标签、.kv-v flex:0 1 auto + min-width:0 可收缩配合 overflow-wrap:anywhere 换行；两处字节互抵，净 0 B
- 原文：
    .kv-k{font-size:14px;color:var(--ts);flex:1 1 auto;min-width:0}
    .kv-v{font-size:14.5px;font-weight:600;text-align:right;flex:none;overflow-wrap:anywhere}
