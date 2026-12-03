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

## [E5] NAV_MODULES 六个子页条目删除、ip/claude/gpt 去 sub 标记（2026-12-03／v33／已归档）
- 位置锚点：shared/ipc-common.js 的 NAV_MODULES 数组内、home 条目之后（原 geo…env 六条目连排、其后 ip/claude/gpt 带 sub:1）
- 删除原因：首页恢复两天前的九个板块后，菜单方块改为定位首页板块（hash 条目），六个子页不再作菜单项；ip/claude/gpt 回归普通列表项（仅去 sub:1 标记，条目本体保留在原位）
- 恢复方法：把下方原文六条目按原序放回 home 条目之后，并给 ip/claude/gpt 三条目加回 ,sub:1，同时把方块条目（hash）与构建器 hash 分支回退为 sub 分支
- 原文：
  {key:"geo",sub:1,path:"geo/",zh:"IP 定位信息",en:"IP Geolocation",dzh:"多源共识定位与 ASN",den:"Multi-source geolocation & ASN",icon:ipcIcon('<path d="M12 21.2S5 15.9 5 10a7 7 0 1 1 14 0c0 5.9-7 11.2-7 11.2z"/><circle cx="12" cy="10" r="2.6"/>')},
  {key:"risk",sub:1,path:"risk/",zh:"IP 风险检测",en:"IP Risk Score",dzh:"纯净度、黑名单与风险信号",den:"Purity, DNSBL & risk signals",icon:ipcIcon('<path d="M12 3l7 2.8v5.4c0 4.4-2.9 7.4-7 9.3-4.1-1.9-7-4.9-7-9.3V5.8z"/><path d="M9.3 11.8l2 2 3.6-4.1"/>')},
  {key:"scenarios",sub:1,path:"scenarios/",zh:"适用场景",en:"Scenarios",dzh:"四大场景星级评定",den:"Star ratings for 4 scenarios",icon:ipcIcon('<circle cx="12" cy="12" r="8.5"/><circle cx="12" cy="12" r="4.8"/><circle cx="12" cy="12" r="1.3" fill="currentColor" stroke="none"/>')},
  {key:"ai",sub:1,path:"ai/",zh:"AI 厂商支持",en:"AI Vendor Support",dzh:"四大模型可用性判定",den:"Availability of 4 AI vendors",icon:ipcIcon('<rect x="4" y="8.5" width="16" height="10.5" rx="2.5"/><path d="M12 8.5V5"/><circle cx="12" cy="3.8" r="1.2"/><circle cx="9" cy="13.5" r="0.7" fill="currentColor" stroke="none"/><circle cx="15" cy="13.5" r="0.7" fill="currentColor" stroke="none"/><path d="M9.5 16.5h5"/>')},
  {key:"map",sub:1,path:"map/",zh:"IP 出口地图",en:"IP Exit Map",dzh:"出口城市与经纬度",den:"Exit city & coordinates",icon:ipcIcon('<path d="M9 4.5L3.5 6.3v13.2L9 17.7l6 1.8 5.5-1.8V4.5L15 6.3 9 4.5z"/><path d="M9 4.5v13.2"/><path d="M15 6.3v13.2"/>')},
  {key:"env",sub:1,path:"env/",zh:"本机环境",en:"Local Environment",dzh:"指纹与 WebRTC 泄露检测",den:"Fingerprint & WebRTC leak test",icon:ipcIcon('<path d="M6.2 5.6A8 8 0 0 1 20 12c0 2.5-.4 4.7-1.2 6.7"/><path d="M4.5 9.5A8 8 0 0 0 4 12c0 3.2.8 6 2.3 8.4"/><path d="M8.6 8.2A5.2 5.2 0 0 1 17 12c0 3-.5 5.6-1.5 8"/><path d="M9 12a3.2 3.2 0 0 1 6.4.6c.2 3-.2 5.7-1.1 8.1"/><path d="M12.2 15.2c.1 2.3-.2 4.4-.9 6.3"/>')},

### [E8] 连通页行结构重做时移除（2026-12-03，v42）
- 位置锚点：shared/ipc-common.css 中 .split-lat 之后
- 原因：连通页行改为左图标／中三行／右两行结构，出口行样式由 .lk-l3 b 接管；两规则再无引用
- 状态：已删除（可恢复）
```css
.split-ip{font-weight:700;font-variant-numeric:tabular-nums;word-break:break-all}
.split-loc{color:var(--tm);font-size:12px}
```

### [E10] IPC.lazyStart 近视口启动助手（2026-12-03，v46）
- 位置锚点：shared/ipc-common.js IPC 工具组（idle 之前）
- 原因：ken 定检测类内容不许懒加载，全站调用点（主页地图、地图页、主页详情块门）已全改立即执行，助手无人调用
- 状态：已删除（可恢复）
```js
function lazyStart(el,fn,margin){
    if(!el||typeof fn!=="function")return;
    if(!("IntersectionObserver" in window)){fn(el);return}
    const io=new IntersectionObserver(es=>{for(const en of es){if(en.isIntersecting){io.disconnect();fn(el);break}}},{rootMargin:(margin||600)+"px"});
    io.observe(el);
  }
```
