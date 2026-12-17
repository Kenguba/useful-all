# 删除归档 · frontend/pages/ip-check/split/

> 本文件对应源目录 frontend/pages/ip-check/split/ 的当前路径；源目录改名或移动时本文件随之改名，内容不变。

## [E7] split/index.html 整页并入网络连通页（2026-12-03／v38／已归档）
- 位置锚点：frontend/pages/ip-check/split/index.html（整文件）
- 删除原因：ken 定——分流测试与网络连通大量相同（名单重合 25 站、都测延迟），分流并入「全球」网络连通页：link 页补入分流独有 11 站、6 个 trace 站的出口 IP 显示与分流汇总；split/ 只留跳转桩指向 ../link/
- 恢复方法：把下方原文整页放回 split/index.html，并恢复菜单 split 条目（主归档 [E7]）、路由 SPA_KEYS 的 split:1 与 .split-* 样式（主归档 [E7]）
- 原文：
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
<title>分流测试 - 逐站出口 IP 与连通延迟 | IPPure</title>
<meta name="description" content="逐站探测访问 36 个站点时真正使用的出口 IP、colo 与连通延迟，判断分流是否按预期生效">
<meta name="theme-color" content="#EEF6FA">
<link rel="icon" href="../shared/favicon.svg">
<link rel="preload" href="../shared/ipc-common.css?v=37" as="style">
<link rel="preload" href="../shared/ipc-common.js?v=37" as="script">
<link rel="stylesheet" href="../shared/ipc-common.css?v=37">
</head>
<body>
<div class="app-wrap">
  <div data-view="split">
  <header class="hero-hd">
    <div id="ipcHead"></div>
    <div class="pg-head">
      <div class="pg-title">分流测试</div>
      <div class="page-sub">逐站探测访问不同站点时真正使用的出口 IP 与连通延迟，判断分流是否按预期生效</div>
    </div>
  </header>
  <main>
    <section class="ipc-card rv" style="--d:0s"><div class="ipc-hd"><span class="ipc-title">分流出口汇总</span><button class="btn-pill" type="button" id="btnSplitRun">重新检测</button></div><div class="split-sum" id="splitSummary">正在逐站检测各自的出口 IP 与连通延迟</div><table class="split-table"><tbody id="splitBody"></tbody></table><div class="split-sum" style="padding-top:8px">出口 IP 经目标站的 Cloudflare trace 接口回显，是访问该站时真正使用的出口；未提供 trace 的站点只测连通延迟，出口标未测到</div></section>
  </main>
  </div>
</div>
<div class="toast-bar" id="ipcToast"></div>
<script src="../shared/ipc-common.js?v=37"></script>
<script src="../shared/ipc-router.js?v=37"></script>
<script>
ipcChrome("split");reveal();
(function(){ /* IIFE：顶层 var 不进全局，SPA 换页重复执行不撞名（与原首页分流块同逻辑，整块自首页迁来） */
"use strict";
const vsig=ipcVsig(); /* SPA 换页后本视图已卸载：在途探测的迟到回写一律停手 */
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
  var rb=$("btnSplitRun");if(rb)rb.addEventListener("click",runSplit);
  runSplit();
})();
</script>
</body>
</html>

