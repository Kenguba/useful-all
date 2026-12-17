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

## [E6] ipc-home-split.js 与 ipc-home-split.css 整文件迁出（2026-12-03／v36／已归档）
- 位置锚点：home/ipc-home-split.js（首页懒加载块，由 loadChunk("split") 加载）、home/ipc-home-split.css（CHUNK_CSS 登记）
- 删除原因：分流块迁往独立页 split/，逻辑改为该页内联脚本（原文逻辑逐字迁入）、样式迁入 shared/ipc-common.css；首页不再加载此块
- 恢复方法：两文件按下方原文原样放回 home/，并按主归档 [E6] 恢复首页板块与桩
- 原文（ipc-home-split.js）：
/* 首页分流出口汇总块（Batch C 懒加载）：36 站点出口 IP / colo / 连通延迟逐站检测与汇总行渲染。
   由主脚本桩在「卡片滚近视口 / 页面空闲预取 / 点重新检测」时加载；api.kick 首启一次（自动），api.run 手动重测。
   探针走共享全局 fetchT / srcIpWho / escHtml，本块不另开探针路径；在途回写以当前视图 signal 守卫（fin 与原版同口径）。 */
(function(){
"use strict";
const C=window.IPC&&window.IPC.homeCtx;if(!C)return;
if(window.IPC.home_split&&window.IPC.home_split.view===C.vsig)return;
const vsig=C.vsig;
  var SPLIT_SITES=[
    {n:"Cloudflare",h:"www.cloudflare.com",trace:1},{n:"Claude",h:"claude.ai",trace:1},{n:"ChatGPT",h:"chatgpt.com",trace:1},
    {n:"OpenAI API",h:"api.openai.com",trace:1},{n:"1.1.1.1",h:"one.one.one.one",trace:1},{n:"CF 测速",h:"speed.cloudflare.com",trace:1},
    {n:"Google",h:"www.google.com"},{n:"YouTube",h:"www.youtube.com"},{n:"GitHub",h:"github.com"},{n:"X",h:"x.com"},
    {n:"Reddit",h:"www.reddit.com"},{n:"维基百科",h:"www.wikipedia.org"},{n:"苹果",h:"www.apple.com"},{n:"微软",h:"www.microsoft.com"},
    {n:"亚马逊",h:"www.amazon.com"},{n:"Netflix",h:"www.netflix.com"},{n:"Spotify",h:"open.spotify.com"},{n:"Telegram",h:"telegram.org"},
    {n:"BBC",h:"www.bbc.com"},{n:"Twitch",h:"www.twitch.tv"},{n:"Discord",h:"discord.com"},{n:"Steam",h:"store.steampowered.com"},
    {n:"Binance",h:"www.binance.com"},{n:"Coinbase",h:"www.coinbase.com"},{n:"百度",h:"www.baidu.com"},{n:"哔哩哔哩",h:"www.bilibili.com"},
    {n:"淘宝",h:"www.taobao.com"},{n:"京东",h:"www.jd.com"},{n:"知乎",h:"www.zhihu.com"},{n:"微博",h:"weibo.com"},
    {n:"Yahoo 日本",h:"www.yahoo.co.jp"},{n:"乐天",h:"www.rakuten.co.jp"},{n:"三星",h:"www.samsung.com"},{n:"新加坡国立大学",h:"www.nus.edu.sg"},
    {n:"纽约时报",h:"www.nytimes.com"},{n:"GitLab",h:"gitlab.com"}
  ];
  var geoCache={};
  function latOf(host){
    var t0=performance.now();
    var ctl=new AbortController();var tm=setTimeout(function(){ctl.abort()},6000);
    return fetch("https://"+host+"/favicon.ico",{mode:"no-cors",cache:"no-store",signal:ctl.signal})
      .then(function(){clearTimeout(tm);return Math.max(1,Math.round(performance.now()-t0))})
      .catch(function(){clearTimeout(tm);return null});
  }
  function locText(ip){
    if(geoCache[ip])return geoCache[ip];
    geoCache[ip]=srcIpWho(ip).then(function(g){return [g.country,g.city].filter(Boolean).join(" ")}).catch(function(){return ""});
    return geoCache[ip];
  }
  var running=false;
  function runSplit(){
    if(running)return;running=true;
    var body=$("splitBody");if(!body){running=false;return}
    body.innerHTML=SPLIT_SITES.map(function(s,i){
      return "<tr><td style='width:34%'><b>"+s.n+"</b><div class='split-loc'>"+s.h+"</div></td><td id='sxIp"+i+"'>检测中</td><td class='split-lat' id='sxLat"+i+"'></td></tr>";
    }).join("");
    var done=0,okN=0,lats=[];
    function fin(){if(vsig&&vsig.aborted)return;done++;if(done===SPLIT_SITES.length){running=false;lats.sort(function(a,b){return a-b});var med=lats.length?lats[Math.floor(lats.length/2)]:null;var sm=$("splitSummary");if(sm)sm.textContent="网络连通摘要："+SPLIT_SITES.length+" 个站点 · 可达 "+okN+" · 延迟中位数 "+(med!==null?med+"ms":"—")+" · 分流出口以 trace 回显为准";}}
    SPLIT_SITES.forEach(function(s,i){
      var ipCell=$("sxIp"+i),latCell=$("sxLat"+i);
      var latP=latOf(s.h).then(function(ms){if(ms!==null){okN++;lats.push(ms);if(latCell)latCell.textContent=ms+"ms"}else if(latCell)latCell.textContent="超时";return ms});
      if(s.trace){
        fetchT("https://"+s.h+"/cdn-cgi/trace",6000).then(function(txt){
          var m=txt.match(/^ip=(.+)$/m);
          if(!m)throw new Error("noip");
          var ip=m[1].trim();var colo=(txt.match(/^colo=(.+)$/m)||[])[1]||"";
          return locText(ip).then(function(loc){
            if(ipCell)ipCell.innerHTML="<span class='split-ip'>"+escHtml(ip)+"</span>"+(loc||colo?"<div class='split-loc'>"+escHtml(loc)+(colo?" · colo "+escHtml(colo):"")+"</div>":"");
          });
        }).catch(function(){if(ipCell)ipCell.innerHTML="<span class='split-loc'>未测到（trace 不可读）</span>"})
        .then(function(){return latP}).then(fin,fin);
      }else{
        if(ipCell)ipCell.innerHTML="<span class='split-loc'>未测到（仅测连通）</span>";
        latP.then(fin,fin);
      }
    });
  }
  var autoKicked=false;
  function kick(){if(autoKicked)return;autoKicked=true;runSplit()}
  function run(){autoKicked=true;runSplit()}
  window.IPC.home_split={view:C.vsig,api:{kick:kick,run:run}};
})();

- 原文（ipc-home-split.css）：
/* 首页分流出口汇总样式（Batch C 懒加载）：随 home/ipc-home-split.js 一同加载，表格渲染前必已就绪 */
      .split-sum{font-size:13px;color:var(--ts);line-height:1.6;padding:2px 0 8px}
      .split-table{width:100%;border-collapse:collapse}
      .split-table td{padding:8px 4px;font-size:13.5px;border-bottom:var(--dv);vertical-align:middle}
      .split-table tr:last-child td{border-bottom:none}
      .split-ip{font-weight:700;font-variant-numeric:tabular-nums;word-break:break-all}
      .split-loc{color:var(--tm);font-size:12px}
      .split-lat{color:var(--ts);font-variant-numeric:tabular-nums;white-space:nowrap;text-align:right}

