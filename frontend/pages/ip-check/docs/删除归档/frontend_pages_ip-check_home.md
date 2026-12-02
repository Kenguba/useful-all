# 删除归档：frontend/pages/ip-check/home

本文件是源目录 `frontend/pages/ip-check/home` 的删除归档：该目录下源文件被移除的代码集中存放在此，不直接删除。归档不参与运行、不计入生产代码量；恢复时按每条的原位置锚点原位放回。
「删除字节」口径：所存原文自身字节数（UTF-8，不含行尾换行）。

## ipc-home-report.css

### [D1] 规则 .rpt-scale-wrap.capturing

- 原位置锚点：frontend/pages/ip-check/home/ipc-home-report.css 第 7 行（b11c95d 基线）
- 删除原因：选择器在全站 HTML/JS 中零命中的死规则（D1-1 逐规则核查，capturing 类从未被添加）
- 删除字节：118 B
- 原文：

```css
    .rpt-scale-wrap.capturing { position: fixed; left: -99999px; top: 0; height: auto !important; overflow: visible; }
```

### [D1] 规则 .rpt-scale-wrap.capturing .rpt-board

- 原位置锚点：frontend/pages/ip-check/home/ipc-home-report.css 第 8 行（b11c95d 基线）
- 删除原因：同上，死规则
- 删除字节：72 B
- 原文：

```css
    .rpt-scale-wrap.capturing .rpt-board { transform: none !important; }
```

### [D1] 规则 .rpt-trust-top

- 原位置锚点：frontend/pages/ip-check/home/ipc-home-report.css 第 39 行（b11c95d 基线）
- 删除原因：选择器在全站 HTML/JS 中零命中的死规则（D1-1 逐规则核查）
- 删除字节：94 B
- 原文：

```css
    .rpt-trust-top { display: flex; align-items: center; justify-content: center; gap: 12px; }
```

## ipc-home-report.js

### [D1] 函数 closeReportSilent

- 原位置锚点：frontend/pages/ip-check/home/ipc-home-report.js 第 267 行（b11c95d 基线）
- 删除原因：全站零调用的死函数（D1-2 AST 全量解析 + 全文词界检索确认）
- 删除字节：101 B
- 原文：

```js
function closeReportSilent(){rptShot.active=false;C.spaState().rpt=false;spaSaveY();rptVisual(false)}
```

## ipc-home-report.js

### [E1] 长调用改短函数

- 原位置锚点：全文件调用点（7f6f4b49 基线）；短函数定义在 shared/ipc-common.js，本文件经路由在其后加载
- 删除原因：按无伤安全减量 JS 命名条，长调用出现 2 次以上起短名
- 日期／版本／状态：2026-12-03／v26／已归档
- 净减字节：102 B
- 原文（替换对照）：

```text
document.createElement( → ce(（3 处）
目标.addEventListener( → ae(目标,（3 处，含 $(...) 目标 2 处）
```

## ipc-home-split.js

### [E1] getElementById 改 $

- 原位置锚点：全文件 4 处 document.getElementById(（7f6f4b49 基线）
- 删除原因：共享层已有 window.$=id=>document.getElementById(id)，改用现成短名，不另设新名
- 日期／版本／状态：2026-12-03／v26／已归档
- 净减字节：88 B
- 原文（替换对照）：

```text
document.getElementById( → $(（4 处）
```
