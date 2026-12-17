# 删除归档：frontend/pages/ip-check

本文件是源目录 `frontend/pages/ip-check` 的删除归档：该目录下源文件被移除的代码集中存放在此，不直接删除。归档不参与运行、不计入生产代码量；恢复时按每条的原位置锚点原位放回。
「删除字节」口径：所存原文自身字节数（UTF-8，不含行尾换行）。

## index.html

### [D1] favicon 内联 data-URI 行

- 原位置锚点：frontend/pages/ip-check/index.html 第 9 行 `<head>` 内（b11c95d 基线）；全站 19 页每页各一份、逐字相同，此处只存一份
- 删除原因：19 页逐字重复的内联图标行；D1-3 外置为 shared/favicon.svg、各页改短链接后移除内联行
- 删除字节：232 B
- 原文：

```html
<link rel="icon" href="data:image/svg+xml,<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 32 32'><path d='M26.5 5.5C17.5 5.5 8.5 10.2 6.2 21.8C5.9 23.3 6.8 25.1 8.2 25.8C19.8 23.5 26.5 14.5 26.5 5.5Z' fill='%23229A4E'/></svg>">
```

### [D1] 函数 openSnapshotModal

- 原位置锚点：frontend/pages/ip-check/index.html 第 1554 行（b11c95d 基线）
- 删除原因：全站零调用的死函数（D1-2 AST 全量解析 + 全文词界检索确认，快照弹窗改走 spaPush/modalVisual 直调）
- 删除字节：69 B
- 原文：

```js
function openSnapshotModal(){spaPush({modal:true});modalVisual(true)}
```

### [D1] 函数 closeSnapshotModal

- 原位置锚点：frontend/pages/ip-check/index.html 第 1555 行（b11c95d 基线）
- 删除原因：全站零调用的死函数（D1-2 同上）
- 删除字节：162 B
- 原文：

```js
function closeSnapshotModal(){
  if(history.state&&history.state.spa&&history.state.spa.modal){history.back();return}
  spaState.modal=false;modalVisual(false);
}
```

### [D1] 函数 flagEmoji

- 原位置锚点：frontend/pages/ip-check/index.html 第 1700 行（b11c95d 基线）
- 删除原因：全站零调用的死函数（D1-2 同上，国旗统一走共享 flagImg）
- 删除字节：143 B
- 原文：

```js
function flagEmoji(cc){if(!cc||cc.length!==2)return"🌐";return String.fromCodePoint(...[...cc.toUpperCase()].map(c=>127397+c.charCodeAt(0)))}
```

### [D1] 函数 ipToNum

- 原位置锚点：frontend/pages/ip-check/index.html 第 1714 行（b11c95d 基线）
- 删除原因：全站零调用的死函数（D1-2 同上，数字地址走 ipToBig）
- 删除字节：102 B
- 原文：

```js
function ipToNum(ip){if(!isIPv4(ip))return null;return ip.split(".").reduce((a,o)=>a*256+Number(o),0)}
```

### [D3] 状态声明三行（let curThemeIdx / darkMode / curLang）

- 原位置锚点：frontend/pages/ip-check/index.html 第 1391–1393 行（a6fe550 基线）
- 删除原因：主题双状态根治：首页 IIFE 局部状态与共享层 window 绑定是两套正本，D3-1 统一为共享层 window 单一正本、首页 init 改为覆写同一绑定后，此局部声明移除
- 删除字节：57 B
- 原文：

```js
let curThemeIdx=11;
let darkMode=false;
let curLang="zh";
```

### [D3] 函数 writeA

- 原位置锚点：frontend/pages/ip-check/index.html 第 1399 行（a6fe550 基线）
- 删除原因：与共享层 writeA 逐字等价（引号归一后全等）；状态统一后首页私有份冗余，D3-1 移除
- 删除字节：302 B
- 原文：

```js
function writeA(){try{var h=location.hostname,s='A='+(curLang==="en"?'1':'0')+(darkMode?'0':'1')+(curThemeIdx+1)+';path=/;max-age=31536000;SameSite=Lax';if(h==='jpedu.asia'||h.slice(-11)==='.jpedu.asia')s+=';domain=jpedu.asia';if(location.protocol==='https:')s+=';Secure';document.cookie=s;}catch(e){}}
```

### [D3] 函数 applyTheme

- 原位置锚点：frontend/pages/ip-check/index.html 第 1402–1420 行（a6fe550 基线）
- 删除原因：与共享层 applyTheme 的差异仅 data-holo 处理，该处理已并入共享版（+92 B）；状态统一后首页私有份冗余，D3-1 移除
- 删除字节：946 B
- 原文：

```js
function applyTheme(index){
  curThemeIdx=index;
  const t=allThemes[index];if(!t)return;
  const root=document.documentElement;
  root.style.setProperty("--orb-color-1",t.orb1);
  root.style.setProperty("--orb-color-2",t.orb2);
  root.style.setProperty("--refresh-btn-bg",t.refreshBg);
  root.style.setProperty("--send-circle-bg",t.sendCircleBg);
  root.style.setProperty("--theme-accent",t.accent);
  root.style.setProperty("--theme-tag-bg",t.tagBg);
  root.style.setProperty("--theme-tag-text",t.tagText);
  root.style.setProperty("--search-glow",t.glow);
  if(t.isHolo)root.setAttribute("data-holo","true");else root.removeAttribute("data-holo");
  if(!darkMode)root.style.setProperty("--page-bg",t.pageBg);
  const mt=document.querySelector('meta[name="theme-color"]');if(mt)mt.setAttribute("content",darkMode?"#090D16":t.pageBg);
  try{localStorage.setItem("ip-theme-idx",String(index))}catch(e){}
  writeA();
  updateSwatchActiveState();
}
```

### [D3] 函数 updateSwatchActiveState

- 原位置锚点：frontend/pages/ip-check/index.html 第 1429–1431 行（a6fe550 基线）
- 删除原因：共享 applyTheme 已内联同一 swatch 选中态切换逻辑；删首页私有 applyTheme 后此函数零调用，D3-1 移除
- 删除字节：181 B
- 原文：

```js
function updateSwatchActiveState(){
  document.querySelectorAll(".swatch-item").forEach(el=>el.classList.toggle("active",Number(el.getAttribute("data-theme-idx"))===curThemeIdx));
}
```

### [D3] 函数 scoreOf

- 原位置锚点：frontend/pages/ip-check/index.html 第 1700–1710 行（a6fe550 基线）
- 删除原因：与共享层 scoreOf 同口径、仅 why 载荷格式不同（首页为中文字符串数组）；共享版加 s 字符串视图字段后首页改用共享版，私有份冗余，D3-2 移除
- 删除字节：677 B
- 原文：

```js
function scoreOf(d,cls,bl){
  let s=cls.type==="hosting"?42:cls.type==="business"?22:6;const why=[];
  why.push("类型基线 "+(cls.type==="hosting"?"机房 42":cls.type==="business"?"商宽 22":"住宅 6"));
  if(bl&&bl.checked>0){if(bl.hits>0){s+=bl.hits*28;why.push("DNS 黑名单命中 "+bl.hits+" 个 +"+(bl.hits*28))}else why.push("DNS 黑名单 0 命中 +0")}
  if(d.whoisCountry&&d.cc&&d.whoisCountry!==d.cc){s+=12;why.push("注册地 "+d.whoisCountry+" 与定位 "+d.cc+" 不一致 +12")}
  if(!d.host){s+=6;why.push("无反向解析 +6")}
  if(cls.vpn){s+=25;why.push("组织名含 VPN/代理特征 +25")}
  s=Math.max(2,Math.min(97,s));
  return{score:s,why:why};
}
```

### [D3] 函数 showToast

- 原位置锚点：frontend/pages/ip-check/index.html 第 1522 行（a6fe550 基线）
- 删除原因：与共享层 showToast 函数体相同、仅目标元素不同（本页为 toastBanner）；共享版参数化 showToast(msg,id) 后，首页改以 toast 别名定参调用，私有份冗余，D3-3 移除
- 删除字节：178 B
- 原文：

```js
function showToast(msg){const t=$("toastBanner");if(!t)return;t.textContent=msg;t.classList.add("show");clearTimeout(t._tm);t._tm=setTimeout(()=>t.classList.remove("show"),1900)}
```

## index.html（内联样式）

### [E2] 选择器组改 :is() 分组

- 原位置锚点：#ipCard.loading 规则组与深色 .sq-btn／.detect-btn 规则组（7f6f4b49 基线）
- 删除原因：按无伤安全减量 CSS 分组条，公共前缀只写一次；两组括号内权重相等，权重不变
- 日期／版本／状态：2026-12-03／v26／已归档
- 净减字节：42 B（含 JS 改写外的样式部分 41 B 与零头）
- 原文：

```css
#ipCard.loading .main-ip-row,#ipCard.loading .asn-row,#ipCard.loading .layer2-card
[data-dark="true"] .sq-btn:hover, [data-dark="true"] .detect-btn:hover
```

### [E3] .decimal-ip-bar 三规则恢复（非删除，恢复记录）
- 锚点：index.html 样式区 .risk-scale-ticks span 规则之后
- 日期／版本／状态：2026-12-03／v27／已恢复
- 原因：2026-12-02 首页拆分重构（71618f9）误删 .decimal-ip-bar／.decimal-label／.decimal-value 三规则而 HTML 保留，数字地址行失去全部样式裸排在卡外；按 71618f9 父提交原文恢复（变量名 --text-primary 与原文一致，现主题仍定义该变量）
- 恢复的原文即删除归档应记的原文，同 [D1] 体例，此处不重复抄录，原文见 71618f9 的 diff 删除段

### [E3] .risk-scale-ticks 改按数值定位（非删除）
- 锚点：index.html 样式区 .risk-scale-ticks 规则；HTML 主卡 .risk-scale-ticks 内 7 个 span
- 日期／版本／状态：2026-12-03／v27／已修改（原文如下，可按原文回滚）
- 原因：原 display:flex + justify-content:space-between 把 0/15/25/40/50/70/100 均匀平分，与指针按真实百分比定位对不上（25 标签落在 33% 处、70 落在 83% 处）；改容器 position:relative、span 绝对定位 translateX(-50%)，HTML span 各加 style="left:<值>%"（首尾另带 transform 修正）
- 原文（CSS）：.risk-scale-ticks{display:flex;justify-content:space-between}（其余声明不变，见规则本体）
- 原文（HTML）：7 个 span 无 style 属性，文本依次 0/15/25/40/50/70/100

### [E4] 删除拆分后失效的 CSS 规则 13 条 + 组规则摘除 .modal-title
- 锚点：index.html 样式区各规则原位置（地图组在 .map-pin 相关节、modal 组在弹窗节、ratio 组在人机比节、snap 组在快照节、.proto-unfound 在协议节）
- 日期／版本／状态：2026-12-03／v27／已归档
- 原因：2026-12-02 拆页后对应模块（地图／人机比／旧弹窗／旧快照／协议未找到态）已移出首页，全仓（HTML／JS／CSS）零引用，属拆分遗留死规则；合计 −2,042 B（另组规则摘除 −14 B）
- 原文：
    .map-grid-bg{position:absolute;inset:0;background-image:linear-gradient(to right, rgba(148,163,184,0.14) 1px, transparent 1px),linear-gradient(to bottom, rgba(148,163,184,0.14) 1px, transparent 1px);background-size:24px 24px;pointer-events:none}
    .map-pin-center{position:relative;z-index:2;margin:auto;display:flex;flex-direction:column;align-items:center;gap:6px}
    .map-pulse-dot{width:16px;height:16px;border-radius:50%;background-color:var(--ta);box-shadow:0 0 0 8px var(--search-glow)}
    .modal-action-btn{width:100%;height:40px;border-radius:999px;border:none;background:var(--ta);color:#FFFFFF;font-size:14px;font-weight:700;cursor:pointer}
    .modal-close-btn{border:none;background:var(--cs);color:var(--ts);width:28px;height:28px;border-radius:50%;font-size:14px;cursor:pointer}
    .modal-head{display:flex;justify-content:space-between;align-items:center;margin-bottom:12px}
    .proto-unfound{color:var(--tm);font-size:15px;font-weight:500}
    .ratio-bar{height:8px;border-radius:99px;background:#F59E0B33;overflow:hidden;background:linear-gradient(90deg,rgba(245,158,11,.25),rgba(245,158,11,.25))}
    .ratio-human{height:100%;background:linear-gradient(90deg,#34B36A,#57B83E);border-radius:99px;transition:width .5s}
    .ratio-lbls{display:flex;justify-content:space-between;font-size:12px;color:var(--ts);margin-top:5px}
    .ratio-wrap{margin-top:12px}
    .snap-hint{text-align:center;color:var(--ts);font-size:13px;margin:2px 0 10px}
    .snapshot-preview-box{background:var(--page-bg);border:var(--bd);border-radius:16px;padding:14px;margin-bottom:14px;font-size:13px;line-height:1.6;color:var(--tp)}
    组规则原文：.field-label, .ip-tag-label, .risk-title, .modal-title{...}（仅摘除 .modal-title 一名，其余不变）

## [E5] 首页 NAV_ITEMS 六个子页条目删除、ip/claude/gpt 去 sub 标记（2026-12-03／v33／已归档）
- 位置锚点：index.html 的 NAV_ITEMS 数组开头（原 geo…env 六条目连排在最前、其后 ip/claude/gpt 带 sub:1）
- 删除原因：与 shared 同批——首页九个板块恢复，菜单方块改为页内定位（# 锚点条目），六个子页不再作首页菜单项；ip/claude/gpt 回归普通列表项（仅去 sub:1 标记，条目本体保留在原位）
- 恢复方法：把下方原文六条目按原序放回 NAV_ITEMS 数组最前，并给 ip/claude/gpt 三条目加回 ,sub:1，同时移除九个 # 锚点方块条目
- 原文：
  {icon:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="width:17px;height:17px"><path d="M12 21.2S5 15.9 5 10a7 7 0 1 1 14 0c0 5.9-7 11.2-7 11.2z"/><circle cx="12" cy="10" r="2.6"/></svg>',zh:"IP 定位信息",en:"IP Geolocation",dzh:"多源共识定位与 ASN",den:"Multi-source geolocation & ASN",href:"geo/",sub:1},
  {icon:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="width:17px;height:17px"><path d="M12 3l7 2.8v5.4c0 4.4-2.9 7.4-7 9.3-4.1-1.9-7-4.9-7-9.3V5.8z"/><path d="M9.3 11.8l2 2 3.6-4.1"/></svg>',zh:"IP 风险检测",en:"IP Risk Score",dzh:"纯净度、黑名单与风险信号",den:"Purity, DNSBL & risk signals",href:"risk/",sub:1},
  {icon:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="width:17px;height:17px"><circle cx="12" cy="12" r="8.5"/><circle cx="12" cy="12" r="4.8"/><circle cx="12" cy="12" r="1.3" fill="currentColor" stroke="none"/></svg>',zh:"适用场景",en:"Scenarios",dzh:"四大场景星级评定",den:"Star ratings for 4 scenarios",href:"scenarios/",sub:1},
  {icon:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="width:17px;height:17px"><rect x="4" y="8.5" width="16" height="10.5" rx="2.5"/><path d="M12 8.5V5"/><circle cx="12" cy="3.8" r="1.2"/><circle cx="9" cy="13.5" r="0.7" fill="currentColor" stroke="none"/><circle cx="15" cy="13.5" r="0.7" fill="currentColor" stroke="none"/><path d="M9.5 16.5h5"/></svg>',zh:"AI 厂商支持",en:"AI Vendor Support",dzh:"四大模型可用性判定",den:"Availability of 4 AI vendors",href:"ai/",sub:1},
  {icon:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="width:17px;height:17px"><path d="M9 4.5L3.5 6.3v13.2L9 17.7l6 1.8 5.5-1.8V4.5L15 6.3 9 4.5z"/><path d="M9 4.5v13.2"/><path d="M15 6.3v13.2"/></svg>',zh:"IP 出口地图",en:"IP Exit Map",dzh:"出口城市与经纬度",den:"Exit city & coordinates",href:"map/",sub:1},
  {icon:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="width:17px;height:17px"><path d="M6.2 5.6A8 8 0 0 1 20 12c0 2.5-.4 4.7-1.2 6.7"/><path d="M4.5 9.5A8 8 0 0 0 4 12c0 3.2.8 6 2.3 8.4"/><path d="M8.6 8.2A5.2 5.2 0 0 1 17 12c0 3-.5 5.6-1.5 8"/><path d="M9 12a3.2 3.2 0 0 1 6.4.6c.2 3-.2 5.7-1.1 8.1"/><path d="M12.2 15.2c.1 2.3-.2 4.4-.9 6.3"/></svg>',zh:"本机环境",en:"Local Environment",dzh:"指纹与 WebRTC 泄露检测",den:"Fingerprint & WebRTC leak test",href:"env/",sub:1},

## [E6] 首页分流出口汇总板块迁出（2026-12-03／v36／已归档）
- 位置锚点：index.html 的 </article>（主卡）之后、</main> 之前（splitCard 板块）；splitFallback 函数与分流桩 IIFE 在分流注释段（详情桩之后）
- 删除原因：ken 定——首页只保留之前的九个板块，批量逐站探测的多余板块挪到独立页 split/（分流测试）；渲染逻辑随板块迁到 split/index.html 内联脚本，样式迁入 shared/ipc-common.css
- 恢复方法：把下方板块原文放回主卡之后，splitFallback 与分流桩放回原位，CHUNK_CSS 改回 {report:1,split:1}，并恢复 home/ipc-home-split.js 与 .css（原文在 home 归档 [E6]）
- 原文：
【splitCard 板块】
      <section class="ippure-card" id="splitCard">
        <div class="layer2-card">
          <div class="env-sec-title">
            <span>分流出口汇总</span>
            <button type="button" class="detect-btn" id="btnSplitRun">重新检测</button>
          </div>
          <div class="split-sum" id="splitSummary">正在逐站检测各自的出口 IP 与连通延迟</div>
          <table class="split-table"><tbody id="splitBody"></tbody></table>
          <div class="split-sum" style="padding-top:8px">出口 IP 经目标站的 Cloudflare trace 接口回显，是访问该站时真正使用的出口；未提供 trace 的站点只测连通延迟，出口标未测到</div>
        </div>
      </section>

【splitFallback 函数】
function splitFallback(){
  const sm=$("splitSummary");if(!sm||sm.querySelector(".split-retry"))return;
  const zh=curLang==="zh";
  sm.innerHTML=(zh?"分流汇总模块加载失败。":"Split module failed to load. ")+"<button type='button' class='split-retry' style='padding:2px 14px;border-radius:999px;border:var(--dv);background:var(--cb);color:var(--tp);cursor:pointer;font-size:12.5px'>"+(zh?"重试":"Retry")+"</button>";
  sm.querySelector(".split-retry").addEventListener("click",()=>{loadChunk("split").then(a=>a.run()).catch(()=>{})});
}

【分流桩 IIFE】
/* ---------- 分流出口汇总（懒加载块 home/ipc-home-split.js）：滚近触发 / 空闲预取 / 按钮重测 ---------- */
function splitFallback(){
  const sm=$("splitSummary");if(!sm||sm.querySelector(".split-retry"))return;
  const zh=curLang==="zh";
  sm.innerHTML=(zh?"分流汇总模块加载失败。":"Split module failed to load. ")+"<button type='button' class='split-retry' style='padding:2px 14px;border-radius:999px;border:var(--dv);background:var(--cb);color:var(--tp);cursor:pointer;font-size:12.5px'>"+(zh?"重试":"Retry")+"</button>";
  sm.querySelector(".split-retry").addEventListener("click",()=>{loadChunk("split").then(a=>a.run()).catch(()=>{})});
}
(function(){
  var card=$("splitCard");
  if(card&&window.IPC&&IPC.lazyStart)IPC.lazyStart(card,function(){loadChunk("split").then(function(a){a.kick()}).catch(function(){splitFallback()})});
  else loadChunk("split").then(function(a){a.kick()}).catch(function(){});
  if(window.IPC&&IPC.idle)IPC.idle(function(){loadChunk("split").catch(function(){})});
  var btn=$("btnSplitRun");
  if(btn)btn.addEventListener("click",function(){loadChunk("split").then(function(a){a.run()}).catch(function(){splitFallback()})});
})();


## [E7] 分流测试并入网络连通：菜单／路由／样式移除（2026-12-03／v38／已归档）
- 位置锚点：shared/ipc-common.js 的 NAV_MODULES（link 条目之后）、index.html 的 NAV_ITEMS（link 条目之后）、shared/ipc-router.js 的 SPA_KEYS、shared/ipc-common.css 的分流样式段
- 删除原因：ken 定分流并入网络连通页，split 菜单项、SPA 键与分流表样式（.split-sum/.split-table/.split-lat）随之移除；.split-ip/.split-loc 两条被网络连通页的出口行复用、保留
- 恢复方法：按下文原文把条目与规则放回各锚点，split 页原文见 frontend_pages_ip-check_split.md [E7]
- 原文：
NAV_MODULES: {key:"split",path:"split/",zh:"分流测试",en:"Split Test",dzh:"逐站出口 IP 与分流判定",den:"Per-site exit IP & routing",icon:ipcIcon('<path d="M5 12.5a10 10 0 0 1 14 0"/><path d="M8.5 16a5.5 5.5 0 0 1 7 0"/><circle cx="12" cy="19.4" r="1.1" fill="currentColor" stroke="none"/>')},
SPA_KEYS: split:1
NAV_ITEMS: {icon:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="width:17px;height:17px"><path d="M5 12.5a10 10 0 0 1 14 0"/><path d="M8.5 16a5.5 5.5 0 0 1 7 0"/><circle cx="12" cy="19.4" r="1.1" fill="currentColor" stroke="none"/></svg>',zh:"分流测试",en:"Split Test",dzh:"逐站出口 IP 与分流判定",den:"Per-site exit IP & routing",href:"split/"},
CSS: .split-sum{font-size:13px;color:var(--ts);line-height:1.6;padding:2px 0 8px}
CSS: .split-table{width:100%;border-collapse:collapse}
CSS: .split-table td{padding:8px 4px;font-size:13.5px;border-bottom:var(--dv);vertical-align:middle}
CSS: .split-table tr:last-child td{border-bottom:none}
CSS: .split-lat{color:var(--ts);font-variant-numeric:tabular-nums;white-space:nowrap;text-align:right}

### [E8] 连通页汇总说明句（2026-12-03，v42）
- 位置锚点：link/index.html renderSummary 末尾（exitLine 之后）
- 原因：ken 定汇总只留两行（计数行＋分流出口行），说明句删除
- 状态：已删除（可恢复）
- 原文：L("超时通常意味着该站点被当前网络屏蔽或线路不通；国内站直连快、国际站走代理的差异正好验证分流是否符合预期","Timeouts usually mean blocked or unrouted on this network")

### [E9] 连通页汇总文字版渲染（2026-12-03，v44）
- 位置锚点：link/index.html grade() 之后（原 exitLine 与 renderSummary 两函数）
- 原因：汇总改为可视化组件（便当格＋出口组＋点阵），文字版渲染整体被组件取代
- 状态：已删除（可恢复）
- 原文：
function exitLine(f){const ex=f.exits||{};const ips=Object.keys(ex);if(!ips.length)return L("分流出口：未测到（trace 不可读）","Split exits: none measured (trace unreadable)");return L("分流出口（trace 回显）：检出 ","Split exits (via trace): ")+ips.length+L(" 个不同出口"," distinct")+" — "+ips.map(ip=>escHtml(ip)+"（"+ex[ip].map(escHtml).join("、")+"）").join(" · ")}function renderSummary(){const f=window.__lkFinal;if(!f)return;$("sumBox").innerHTML=L("共 ","Total ")+LINK_SITES.length+L(" 个站点 · 可达 "," sites · reachable ")+f.ok+L(" · 延迟中位数 "," · median latency ")+(f.med!==null?f.med+"ms":"—")+"<br>"+exitLine(f)}
