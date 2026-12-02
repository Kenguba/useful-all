/* 首页分流出口汇总块（Batch C 懒加载）：36 站点出口 IP / colo / 连通延迟逐站检测与汇总行渲染。
   由主脚本桩在「卡片滚近视口 / 页面空闲预取 / 点重新检测」时加载；api.kick 首启一次（自动），api.run 手动重测。
   探针走共享全局 fetchText / srcIpWho / escapeHtml，本块不另开探针路径；在途回写以当前视图 signal 守卫（fin 与原版同口径）。 */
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
    var body=document.getElementById("splitBody");if(!body){running=false;return}
    body.innerHTML=SPLIT_SITES.map(function(s,i){
      return "<tr><td style='width:34%'><b>"+s.n+"</b><div class='split-loc'>"+s.h+"</div></td><td id='sxIp"+i+"'>检测中</td><td class='split-lat' id='sxLat"+i+"'></td></tr>";
    }).join("");
    var done=0,okN=0,lats=[];
    function fin(){if(vsig&&vsig.aborted)return;done++;if(done===SPLIT_SITES.length){running=false;lats.sort(function(a,b){return a-b});var med=lats.length?lats[Math.floor(lats.length/2)]:null;var sm=document.getElementById("splitSummary");if(sm)sm.textContent="网络连通摘要："+SPLIT_SITES.length+" 个站点 · 可达 "+okN+" · 延迟中位数 "+(med!==null?med+"ms":"—")+" · 分流出口以 trace 回显为准";}}
    SPLIT_SITES.forEach(function(s,i){
      var ipCell=document.getElementById("sxIp"+i),latCell=document.getElementById("sxLat"+i);
      var latP=latOf(s.h).then(function(ms){if(ms!==null){okN++;lats.push(ms);if(latCell)latCell.textContent=ms+"ms"}else if(latCell)latCell.textContent="超时";return ms});
      if(s.trace){
        fetchText("https://"+s.h+"/cdn-cgi/trace",6000).then(function(txt){
          var m=txt.match(/^ip=(.+)$/m);
          if(!m)throw new Error("noip");
          var ip=m[1].trim();var colo=(txt.match(/^colo=(.+)$/m)||[])[1]||"";
          return locText(ip).then(function(loc){
            if(ipCell)ipCell.innerHTML="<span class='split-ip'>"+escapeHtml(ip)+"</span>"+(loc||colo?"<div class='split-loc'>"+escapeHtml(loc)+(colo?" · colo "+escapeHtml(colo):"")+"</div>":"");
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
