"use strict";
window.dq=s=>document.querySelector(s);window.dqa=s=>document.querySelectorAll(s);window.ce=(t,...a)=>document.createElement(t,...a);window.ae=(t,...a)=>t.addEventListener(...a);
/* ---------- 通用助手（全站唯一实现）：滚动锁 + PDR 按压拖选 + 加载工具（预取 / 懒启 / 空闲 / 一次性），主页与子页共用，禁止在别处重写 ---------- */
window.IPC=(function(){
  let lockCount=0,lockY=0;
  function lockScroll(){
    if(lockCount++>0)return;
    lockY=window.scrollY||0;
    document.documentElement.classList.add("ipc-lock");
    if(document.body)document.body.classList.add("ipc-lock");
  }
  function unlockScroll(){
    if(lockCount===0)return;
    if(--lockCount>0)return;
    document.documentElement.classList.remove("ipc-lock");
    if(document.body)document.body.classList.remove("ipc-lock");
    if(window.scrollY!==lockY)window.scrollTo(0,lockY);
  }
  /* PDR：短按走 onTap（指针抬起）/ onClick（真实 click，内部吞掉长按那次）；长按到时 onOpen；滑动命中经 itemSelector+closest（或 hitItem）解析并切换 highlightClass，高亮变化时回调 onSlide；松手命中走 onSelect、未命中走 onMiss；cancelOnLeave 时未达长按前滑出按钮即取消本次按压 */
  function pressDrag(o){
    const btn=o.el;if(!btn)return;
    const threshold=o.threshold||320,hlClass=o.highlightClass||"sliding-hover";
    let timer=null,down=false,long=false,cancelled=false,cur=null,suppress=false;
    function setHover(item){
      if(o.itemSelector)dqa(o.itemSelector).forEach(x=>x.classList.toggle(hlClass,x===item));
      if(item!==cur){cur=item;if(o.onSlide)o.onSlide(item)}
    }
    function hit(e){
      if(o.hitItem)return o.hitItem(e);
      const el=document.elementFromPoint(e.clientX,e.clientY);
      return el&&o.itemSelector?el.closest(o.itemSelector):null;
    }
    ae(btn,"pointerdown",e=>{
      if(e.button&&e.button!==0)return;
      down=true;long=false;cancelled=false;cur=null;btn.classList.add("pressing");
      try{btn.setPointerCapture(e.pointerId)}catch(_){}
      clearTimeout(timer);
      timer=setTimeout(()=>{if(!down||cancelled)return;long=true;if(o.onOpen)o.onOpen()},threshold);
    });
    ae(btn,"pointermove",e=>{
      if(!down)return;
      if(!long){
        if(o.cancelOnLeave){const el=document.elementFromPoint(e.clientX,e.clientY);if(el!==btn&&!btn.contains(el)){cancelled=true;clearTimeout(timer)}}
        return;
      }
      setHover(hit(e));
    });
    function finish(e){
      if(!down)return;
      down=false;clearTimeout(timer);btn.classList.remove("pressing");
      if(cancelled){setHover(null);return}
      if(!long){if(o.onTap)o.onTap(e);return}
      if(e.type==="pointerup")suppress=true;
      const item=cur;setHover(null);
      if(item){if(o.onSelect)o.onSelect(item)}else if(o.onMiss)o.onMiss();
    }
    ae(btn,"pointerup",finish);
    ae(btn,"pointercancel",finish);
    if(o.onClick)ae(btn,"click",e=>{if(suppress){suppress=false;return}o.onClick(e)});
    ae(btn,"contextmenu",e=>e.preventDefault());
  }
  /* 加载工具：prefetch 悬停/按下预取（去重、跳过本页）；speculation 为 Speculation Rules 渐进增强（与手动预取共用浏览器预取缓存）；lazyStart 近视口启动；idle 空闲队列；loadOnce 一次性执行 */
  const pfSet=new Set();
  function prefetch(url){
    if(!url)return;
    let key;try{key=new URL(url,location.href).href.split("#")[0]}catch(e){return}
    if(key===location.href.split("#")[0]||pfSet.has(key))return;
    pfSet.add(key);
    try{const l=ce("link");l.rel="prefetch";l.href=key;document.head.appendChild(l)}catch(e){}
  }
  function bindPre(scope,sel){
    if(!scope)return;
    scope.querySelectorAll(sel||"a[href]").forEach(a=>{
      const go=()=>prefetch(a.href);
      ae(a,"pointerdown",go);ae(a,"mouseenter",go);ae(a,"touchstart",go,{passive:true});
    });
  }
  let specDone=false;
  function speculation(urls){
    if(specDone||!urls||!urls.length)return;
    if(!window.HTMLScriptElement||!HTMLScriptElement.supports||!HTMLScriptElement.supports("speculationrules"))return;
    const list=[],seen=new Set();
    urls.forEach(u=>{try{const h=new URL(u,location.href).href.split("#")[0];if(h!==location.href.split("#")[0]&&!seen.has(h)){seen.add(h);list.push(h)}}catch(e){}});
    if(!list.length)return;
    specDone=true;
    try{const s=ce("script");s.type="application/speculationrules+json";s.textContent=JSON.stringify({prefetch:[{source:"list",urls:list,eagerness:"moderate"}]});document.head.appendChild(s)}catch(e){}
  }
  function lazyStart(el,fn,margin){
    if(!el||typeof fn!=="function")return;
    if(!("IntersectionObserver" in window)){fn(el);return}
    const io=new IntersectionObserver(es=>{for(const en of es){if(en.isIntersecting){io.disconnect();fn(el);break}}},{rootMargin:(margin||600)+"px"});
    io.observe(el);
  }
  function idle(fn){
    if(typeof fn!=="function")return;
    if(window.requestIdleCallback)requestIdleCallback(()=>fn(),{timeout:2500});
    else setTimeout(fn,350);
  }
  const onceMap={};
  function loadOnce(key,fn){
    if(key in onceMap)return onceMap[key];
    let v=null;try{v=typeof fn==="function"?fn():fn}catch(e){}
    onceMap[key]=v;return v;
  }
  /* 弹窗栈（全站唯一实现）：一层共享 backdrop、同一时刻只开一个面板；开新先关旧、切换全程 backdrop 不落不闪；面板关闭走 closing 快速淡出；滚动锁只在栈由空↔非空时各动一次。关闭入口分工：backdrop 点击 / ESC 走 requestClose；enableHistory 后栈自己 pushState，返回手势经 popstate 关最上层、程序关最后一个面板时顺带消费该历史条目；全站（含主页）同款，主页的 SPA 历史只管它自己的快照/报告弹窗条目，与栈条目互不接管；SPA 路由在场时走 dismiss：只关面板、不消费历史，栈条目由路由 replaceState 回收为视图条目（见 ipc-router.js） */
  const stack=(function(){
    let bd=null,openEl=null,locked=false,histOn=false,histPushed=false;
    function ensureBd(){
      if(bd&&document.contains(bd))return bd;
      bd=dq(".ipc-backdrop");
      if(!bd){bd=ce("div");bd.className="ipc-backdrop";document.body.appendChild(bd)}
      if(!bd._ipcBound){bd._ipcBound=true;
        ["touchmove","wheel"].forEach(ev=>ae(bd,ev,e=>e.preventDefault(),{passive:false}));
        ae(bd,"click",()=>requestClose());
      }
      return bd;
    }
    function visClose(el){
      el.classList.add("closing");el.classList.remove("open");
      el.querySelectorAll(".sliding-hover").forEach(x=>x.classList.remove("sliding-hover"));
      setTimeout(()=>el.classList.remove("closing"),180);
    }
    function show(el){
      if(!el||openEl===el)return;
      if(openEl)visClose(openEl);
      openEl=el;ensureBd().classList.add("open");
      el.classList.remove("closing");el.classList.add("open");
      const sk="ipcPScroll:"+(/theme/i.test(el.id||"")?"theme":"nav");
      if(!el._ipcSB){el._ipcSB=true;ae(el,"scroll",()=>{try{sessionStorage.setItem(sk,String(el.scrollTop))}catch(e){}},{passive:true})}
      try{const v=sessionStorage.getItem(sk);if(v!==null)el.scrollTop=parseInt(v,10)||0}catch(e){}
      if(!locked){locked=true;lockScroll()}
    }
    function hide(el){
      if(!el||openEl!==el)return;
      visClose(el);openEl=null;
      if(bd)bd.classList.remove("open");
      if(locked){locked=false;unlockScroll()}
      if(histPushed){histPushed=false;try{history.back()}catch(e){}}
    }
    function open(el){
      if(!el||openEl===el)return;
      const wasEmpty=!openEl;
      show(el);
      if(wasEmpty&&histOn&&!histPushed){histPushed=true;try{history.pushState({ipcStack:1},"")}catch(e){histPushed=false}}
    }
    function requestClose(){
      if(!openEl)return;
      if(histPushed){try{history.back()}catch(e){hide(openEl)}}
      else hide(openEl);
    }
    function dismiss(){
      if(!openEl)return;
      histPushed=false; /* 先清标记，hide() 便不会 history.back()：待消费的栈条目留给路由回收，本函数只负责把面板关掉 */
      hide(openEl);
    }
    ae(document,"keydown",e=>{if(e.key==="Escape")requestClose()});
    ae(window,"popstate",()=>{if(histPushed){histPushed=false;if(openEl)hide(openEl)}});
    return{
      open:open,close:hide,requestClose:requestClose,dismiss:dismiss,
      toggle:el=>{if(openEl===el)requestClose();else open(el)},
      set:(el,on)=>{if(on)show(el);else hide(el)},
      isOpen:el=>openEl===el,top:()=>openEl,
      enableHistory:()=>{histOn=true}
    };
  })();
  /* 数据域名预连接：本文件先于各页内联脚本执行，插入早于首次 fetch；按页只给各自实际调用的数据源（D 为域名表，map 值为下标，0 表示前五全量） */
  (function preconnect(){
    const D=["https://ipwho.is","https://ipinfo.io","https://ipapi.co","https://stat.ripe.net","https://dns.google","https://api.globalping.io"];
    const seg=(location.pathname.match(/\/(claude|gpt|ip|dns|webrtc|cloudflare|ping|status|whois|news|card|geo|risk|scenarios|ai|map|env)\//)||[])[1];
    const map={claude:0,gpt:0,ip:0,home:0,geo:0,risk:0,scenarios:[0,1,2],ai:[0,1,2],map:[0,1,2],env:[],dns:[0,4],cloudflare:[0,1,2,4],whois:[0,1,2,3],card:[0,1,2,4],ping:[5],webrtc:[],status:[],news:[]};
    const sel=map[seg||"home"];
    (sel===0||sel===undefined?D.slice(0,5):sel.map(i=>D[i])).forEach(h=>{try{const l=ce("link");l.rel="preconnect";l.href=h;l.crossOrigin="anonymous";document.head.appendChild(l)}catch(e){}});
  })();
  return{lockScroll:lockScroll,unlockScroll:unlockScroll,pressDrag:pressDrag,stack:stack,prefetch:prefetch,bindPre:bindPre,speculation:speculation,lazyStart:lazyStart,idle:idle,loadOnce:loadOnce};
})();
/* ip-check 子页面共享逻辑：主题/Cookie A、导航、数据源、出口探测、DNS/WebRTC、指纹
   与主页 index.html 同源实现，各子页只写本页特有部分，禁止复制本文件内容到页面里 */
window.$=id=>document.getElementById(id);
const IPC_BASE="../";
window.curLang="zh";window.darkMode=false;window.curThemeIdx=11;
try{
  if(localStorage.getItem("ip-dark")==="1")darkMode=true;
  if(localStorage.getItem("ip-lang")==="en")curLang="en";
  const ti=parseInt(localStorage.getItem("ip-theme-idx"),10);if(ti>=0&&ti<=11)curThemeIdx=ti;
}catch(e){}
window.allThemes = [
      {
        name: "01 · 冰川晴空",
        nameEn: "01 · Glacier Sky",
        orb1: "#BCE0FD",
        orb2: "#93C5FD",
        refreshBg: "#60A5FA",
        sendCircleBg: "#9CCAF9",
        accent: "#1989AC",
        tagBg: "#EBF5FF",
        tagText: "#1D4ED8",
        pageBg: "#EEF6FA",
        glow: "rgba(147, 197, 253, 0.49)"
      },
      {
        name: "02 · 薄荷微风",
        nameEn: "02 · Mint Breeze",
        orb1: "#A7F3D0",
        orb2: "#6EE7B7",
        refreshBg: "#34D399",
        sendCircleBg: "#86EFAC",
        accent: "#059669",
        tagBg: "#ECFDF5",
        tagText: "#047857",
        pageBg: "#F2FBF7",
        glow: "rgba(110, 231, 183, 0.47)"
      },
      {
        name: "03 · 极光青蓝",
        nameEn: "03 · Aurora Cyan",
        orb1: "#A5F3FC",
        orb2: "#818CF8",
        refreshBg: "#6366F1",
        sendCircleBg: "#A5B4FC",
        accent: "#4F46E5",
        tagBg: "#EEF2FF",
        tagText: "#4338CA",
        pageBg: "#F4F6FC",
        glow: "rgba(129, 140, 248, 0.45)"
      },
      {
        name: "04 · 抹茶森屿",
        nameEn: "04 · Matcha Isle",
        orb1: "#D9F99D",
        orb2: "#86EFAC",
        refreshBg: "#4ADE80",
        sendCircleBg: "#BEF264",
        accent: "#16A34A",
        tagBg: "#F0FDF4",
        tagText: "#15803D",
        pageBg: "#F6FAF5",
        glow: "rgba(134, 239, 172, 0.47)"
      },
      {
        name: "05 · 碧海晴空",
        nameEn: "05 · Azure Lagoon",
        orb1: "#99F6E4",
        orb2: "#7DD3FC",
        refreshBg: "#2DD4BF",
        sendCircleBg: "#67E8F9",
        accent: "#0D9488",
        tagBg: "#F0FDFA",
        tagText: "#0F766E",
        pageBg: "#F2F9FA",
        glow: "rgba(125, 211, 252, 0.47)"
      },
      {
        name: "06 · 深海星雾",
        nameEn: "06 · Mist Slate",
        orb1: "#CBD5E1",
        orb2: "#93C5FD",
        refreshBg: "#64748B",
        sendCircleBg: "#CBD5E1",
        accent: "#334155",
        tagBg: "#F1F5F9",
        tagText: "#1E293B",
        pageBg: "#F5F7FA",
        glow: "rgba(148, 163, 184, 0.43)"
      },
      {
        name: "07 · 星云幻紫",
        nameEn: "07 · Nebula Violet",
        orb1: "#E9D5FF",
        orb2: "#C4B5FD",
        refreshBg: "#8B5CF6",
        sendCircleBg: "#A396F8",
        accent: "#6D28D9",
        tagBg: "#F3E8FF",
        tagText: "#6D28D9",
        pageBg: "#F8F5FD",
        glow: "rgba(167, 139, 250, 0.49)"
      },
      {
        name: "08 · 蜜桃乌龙",
        nameEn: "08 · Peach Oolong",
        orb1: "#FBCFE8",
        orb2: "#FDA4AF",
        refreshBg: "#F472B6",
        sendCircleBg: "#F9A8D4",
        accent: "#DB2777",
        tagBg: "#FDF2F8",
        tagText: "#BE185D",
        pageBg: "#FDF6F9",
        glow: "rgba(244, 114, 182, 0.45)"
      },
      {
        name: "09 · 晨曦微光",
        nameEn: "09 · Dawn Amber",
        orb1: "#FDE68A",
        orb2: "#FDBA74",
        refreshBg: "#FB923C",
        sendCircleBg: "#FCD34D",
        accent: "#EA580C",
        tagBg: "#FFF7ED",
        tagText: "#C2410C",
        pageBg: "#FCF9F4",
        glow: "rgba(251, 146, 60, 0.46)"
      },
      {
        name: "10 · 落日粉紫",
        nameEn: "10 · Sunset Glow",
        orb1: "#F5D0FE",
        orb2: "#FECDD3",
        refreshBg: "#C084FC",
        sendCircleBg: "#F0ABFC",
        accent: "#9333EA",
        tagBg: "#FAF5FF",
        tagText: "#7E22CE",
        pageBg: "#FAF6FC",
        glow: "rgba(192, 132, 252, 0.46)"
      },
      {
        name: "11 · 香槟流金",
        nameEn: "11 · Champagne Gold",
        orb1: "#FEF08A",
        orb2: "#FDE047",
        refreshBg: "#EAB308",
        sendCircleBg: "#FDE047",
        accent: "#CA8A04",
        tagBg: "#FEFCE8",
        tagText: "#A16207",
        pageBg: "#FAF9F2",
        glow: "rgba(234, 179, 8, 0.43)"
      },
      {
        name: "12 · 幻彩全息",
        nameEn: "12 · Gemini Holo",
        isHolo: true,
        orb1: "#8FDBB8",
        orb2: "#9CC8F7",
        refreshBg: "#4FA8F6",
        sendCircleBg: "#9EE0C5",
        accent: "#1989AC",
        tagBg: "#E6F4EA",
        tagText: "#137333",
        pageBg: "#F2F8FA",
        glow: "rgba(143, 219, 184, 0.54)"
      }
    ];
function readA(){try{var m=document.cookie.match(/(?:^|;\s*)A=(\d{3,4})(?:;|$)/);if(!m)return null;var v=m[1],t=parseInt(v.slice(2),10);if(v.charAt(1)!=="0"&&v.charAt(1)!=="1")return null;if(!(t>=1&&t<=12))return null;return{l:v.charAt(0),m:v.charAt(1),t:t};}catch(e){return null}}
function writeA(){try{var h=location.hostname,s="A="+(curLang==="en"?"1":"0")+(darkMode?"0":"1")+(curThemeIdx+1)+";path=/;max-age=31536000;SameSite=Lax";if(h==="jpedu.asia"||h.slice(-11)===".jpedu.asia")s+=";domain=jpedu.asia";if(location.protocol==="https:")s+=";Secure";document.cookie=s;}catch(e){}}
(function(){var a=readA();if(a){curThemeIdx=a.t-1;darkMode=a.m==="0";curLang=a.l==="1"?"en":"zh";try{localStorage.setItem("ip-theme-idx",String(curThemeIdx));localStorage.setItem("ip-dark",darkMode?"1":"0");localStorage.setItem("ip-lang",curLang);}catch(e){}}})();
function L(zh,en){return curLang==="en"?en:zh}
function applyTheme(index){
  curThemeIdx=index;const t=allThemes[index];if(!t)return;
  const root=document.documentElement;
  root.style.setProperty("--orb-color-1",t.orb1);root.style.setProperty("--orb-color-2",t.orb2);
  root.style.setProperty("--refresh-btn-bg",t.refreshBg);root.style.setProperty("--send-circle-bg",t.sendCircleBg);
  root.style.setProperty("--theme-accent",t.accent);root.style.setProperty("--theme-tag-bg",t.tagBg);
  root.style.setProperty("--theme-tag-text",t.tagText);root.style.setProperty("--search-glow",t.glow);
  if(t.isHolo)root.setAttribute("data-holo","true");else root.removeAttribute("data-holo");
  if(!darkMode)root.style.setProperty("--page-bg",t.pageBg);
  const mt=dq('meta[name="theme-color"]');if(mt)mt.setAttribute("content",darkMode?"#090D16":t.pageBg);
  try{localStorage.setItem("ip-theme-idx",String(index))}catch(e){}
  writeA();
  dqa(".swatch-item").forEach(el=>el.classList.toggle("active",Number(el.getAttribute("data-theme-idx"))===index));
}
function applyDark(){
  const root=document.documentElement,icon=$("sunMoonIcon");
  if(darkMode){root.setAttribute("data-dark","true");root.style.setProperty("--page-bg","#090D16");if(icon)icon.innerHTML="<path d='M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z'></path>"}
  else{root.removeAttribute("data-dark");const t=allThemes[curThemeIdx];if(t)root.style.setProperty("--page-bg",t.pageBg);if(icon)icon.innerHTML="<circle cx='12' cy='12' r='4'></circle><line x1='12' y1='2' x2='12' y2='4.5'></line><line x1='12' y1='19.5' x2='12' y2='22'></line><line x1='4.93' y1='4.93' x2='6.7' y2='6.7'></line><line x1='17.3' y1='17.3' x2='19.07' y2='19.07'></line><line x1='2' y1='12' x2='4.5' y2='12'></line><line x1='19.5' y1='12' x2='22' y2='12'></line><line x1='4.93' y1='19.07' x2='6.7' y2='17.3'></line><line x1='17.3' y1='6.7' x2='19.07' y2='4.93'></line>"}
}
function showToast(msg,id){const t=$(id||"ipcToast");if(!t)return;t.textContent=msg;t.classList.add("show");clearTimeout(t._tm);t._tm=setTimeout(()=>t.classList.remove("show"),1900)}
function escHtml(s){return String(s==null?"":s).replace(/[&<>"]/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;"}[c]))}
function flagImg(cc){if(!cc||!/^[A-Za-z]{2}$/.test(cc))return"";const c=cc.toLowerCase();return "<img class='flag-img' src='https://flagcdn.com/w80/"+c+".png' srcset='https://flagcdn.com/w160/"+c+".png 2x' alt='' loading='lazy' onerror='this.style.display=\"none\"'>"}
function isIPv4(ip){return /^\d{1,3}(\.\d{1,3}){3}$/.test(ip||"")}
function validIp(ip){if(!ip)return false;if(isIPv4(ip))return ip.split(".").every(o=>Number(o)<=255);return /^[0-9a-fA-F:]+$/.test(ip)&&ip.includes(":")}

/* ---------- 顶部导航（19 个模块，独立页面跳转） ---------- */
const IPC_ICON='<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><P/></svg>';
function ipcIcon(p){return IPC_ICON.replace("<P/>",p)}
const NAV_MODULES=[
  {key:"home",path:"",zh:"IP 查询",en:"IP Lookup",dzh:"本机出口、分流与连通摘要",den:"Exit IP, split routes & reachability",icon:ipcIcon('<circle cx="11" cy="11" r="7"/><path d="M21 21l-4.3-4.3"/>')},
  {key:"tip",top:1,zh:"IP 信息",en:"IP Info",dzh:"本机出口与属性总览",den:"Exit IP overview",icon:ipcIcon('<circle cx="11" cy="11" r="7"/><path d="M21 21l-4.3-4.3"/>')},
  {key:"tloc",hash:"blkLoc",zh:"位置详情",en:"Location Details",dzh:"主机、ASN 与运营商",den:"Host, ASN & ISP",icon:ipcIcon('<path d="M12 21.2S5 15.9 5 10a7 7 0 1 1 14 0c0 5.9-7 11.2-7 11.2z"/><circle cx="12" cy="10" r="2.6"/>')},
  {key:"trisk",hash:"blkRisk",zh:"风险详情",en:"Risk Details",dzh:"风险信号逐项明细",den:"Risk signals in detail",icon:ipcIcon('<path d="M12 3l7 2.8v5.4c0 4.4-2.9 7.4-7 9.3-4.1-1.9-7-4.9-7-9.3V5.8z"/><path d="M9.3 11.8l2 2 3.6-4.1"/>')},
  {key:"twhois",hash:"blkWhois",zh:"WHOIS",en:"WHOIS",dzh:"企业与注册信息",den:"Company & registry",icon:ipcIcon('<circle cx="11" cy="11" r="7"/><path d="M21 21l-4.3-4.3"/><path d="M8.5 11h5M11 8.5v5"/>')},
  {key:"thist",hash:"blkHist",zh:"路由历史",en:"Route History",dzh:"ASN 路由与地理库历史",den:"ASN routing & geo history",icon:ipcIcon('<path d="M4 12h4l2.5-6 3.5 12 2.5-6H20"/>')},
  {key:"tmap",hash:"blkMap",zh:"出口地图",en:"Exit Map",dzh:"出口城市与经纬度",den:"Exit city & coordinates",icon:ipcIcon('<path d="M9 4.5L3.5 6.3v13.2L9 17.7l6 1.8 5.5-1.8V4.5L15 6.3 9 4.5z"/><path d="M9 4.5v13.2"/><path d="M15 6.3v13.2"/>')},
  {key:"tbgp",hash:"blkBgp",zh:"BGP 拓扑",en:"BGP Topology",dzh:"邻居与拓扑图",den:"Neighbours & topology",icon:ipcIcon('<path d="M7 18.5h9.5a4.3 4.3 0 0 0 .8-8.5A6 6 0 0 0 5.6 11 3.8 3.8 0 0 0 7 18.5z"/>')},
  {key:"tscenes",hash:"blkScenes",zh:"适用场景",en:"Scenarios",dzh:"四大场景星级评定",den:"Star ratings for 4 scenarios",icon:ipcIcon('<circle cx="12" cy="12" r="8.5"/><circle cx="12" cy="12" r="4.8"/><circle cx="12" cy="12" r="1.3" fill="currentColor" stroke="none"/>')},
  {key:"tenv",hash:"blkEnv",zh:"本机环境",en:"Local Env",dzh:"指纹与 WebRTC 泄露",den:"Fingerprint & WebRTC leak",icon:ipcIcon('<path d="M6.2 5.6A8 8 0 0 1 20 12c0 2.5-.4 4.7-1.2 6.7"/><path d="M4.5 9.5A8 8 0 0 0 4 12c0 3.2.8 6 2.3 8.4"/><path d="M8.6 8.2A5.2 5.2 0 0 1 17 12c0 3-.5 5.6-1.5 8"/><path d="M9 12a3.2 3.2 0 0 1 6.4.6c.2 3-.2 5.7-1.1 8.1"/><path d="M12.2 15.2c.1 2.3-.2 4.4-.9 6.3"/>')},
  {key:"ip",path:"ip/",zh:"IP 评分",en:"IP Score",dzh:"任意 IP 深度查询与风险评分",den:"Deep lookup & risk score for any IP",icon:ipcIcon('<path d="M12 3l7 2.8v5.4c0 4.4-2.9 7.4-7 9.3-4.1-1.9-7-4.9-7-9.3V5.8z"/><path d="M9.3 11.8l2 2 3.6-4.1"/>')},
  {key:"claude",path:"claude/",zh:"Claude 检测",en:"Claude Check",dzh:"Claude 出口、信任评分与可用性",den:"Claude exit, trust score & availability",icon:ipcIcon('<path d="M12 3l1.9 5.6L19.5 10l-5.6 1.9L12 17.5l-1.9-5.6L4.5 10l5.6-1.4z"/>')},
  {key:"gpt",path:"gpt/",zh:"GPT 检测",en:"GPT Check",dzh:"ChatGPT / Codex 出口与可用性",den:"ChatGPT / Codex exit & availability",icon:ipcIcon('<rect x="4" y="8.5" width="16" height="10.5" rx="2.5"/><path d="M12 8.5V5"/><circle cx="12" cy="3.8" r="1.2"/>')},
  {key:"link",path:"link/",zh:"网络连通",en:"Connectivity",dzh:"全球 40+ 站点本地延迟实测",den:"Local latency to 40+ global sites",icon:ipcIcon('<path d="M5 12.5a10 10 0 0 1 14 0"/><path d="M8.5 16a5.5 5.5 0 0 1 7 0"/><circle cx="12" cy="19.4" r="1.1" fill="currentColor" stroke="none"/>')},
  {key:"split",path:"split/",zh:"分流测试",en:"Split Test",dzh:"逐站出口 IP 与分流判定",den:"Per-site exit IP & routing",icon:ipcIcon('<path d="M5 12.5a10 10 0 0 1 14 0"/><path d="M8.5 16a5.5 5.5 0 0 1 7 0"/><circle cx="12" cy="19.4" r="1.1" fill="currentColor" stroke="none"/>')},
  {key:"dns",path:"dns/",zh:"DNS 泄露",en:"DNS Leak",dzh:"权威日志法 + DoH 兜底判定",den:"Authoritative log method with DoH fallback",icon:ipcIcon('<circle cx="12" cy="12" r="8.5"/><path d="M3.5 12h17"/><path d="M12 3.5a13.5 13.5 0 0 1 0 17a13.5 13.5 0 0 1 0-17z"/>')},
  {key:"webrtc",path:"webrtc/",zh:"WebRTC",en:"WebRTC",dzh:"UDP 出口与 ICE 候选实测",den:"UDP exit & ICE candidates",icon:ipcIcon('<path d="M6.2 5.6A8 8 0 0 1 20 12c0 2.5-.4 4.7-1.2 6.7"/><path d="M4.5 9.5A8 8 0 0 0 4 12c0 3.2.8 6 2.3 8.4"/><circle cx="12" cy="12" r="1.4" fill="currentColor" stroke="none"/>')},
  {key:"cloudflare",path:"cloudflare/",zh:"Cloudflare",en:"Cloudflare",dzh:"命中节点、WARP、协议与边缘测速",den:"Colo, WARP, protocol & edge speed",icon:ipcIcon('<path d="M7 18.5h9.5a4.3 4.3 0 0 0 .8-8.5A6 6 0 0 0 5.6 11 3.8 3.8 0 0 0 7 18.5z"/>')},
  {key:"ping",path:"ping/",zh:"全球 Ping",en:"Global Ping",dzh:"全球多节点 Ping 目标 IP / 域名",den:"Ping a target from global nodes",icon:ipcIcon('<circle cx="12" cy="12" r="1.6" fill="currentColor" stroke="none"/><path d="M12 12L19 5"/><path d="M15.5 3.5a9 9 0 1 1-7 0"/><path d="M18 6.5a5.5 5.5 0 1 1-4.5-2.7"/>')},
  {key:"status",path:"status/",zh:"服务状态",en:"Service Status",dzh:"30 个主流服务官方状态聚合",den:"Official status of 30 services",icon:ipcIcon('<path d="M4 12h4l2.5-6 3.5 12 2.5-6H20"/>')},
  {key:"whois",path:"whois/",zh:"Whois 查询",en:"Whois",dzh:"任意 IP / 域名注册信息",den:"Registration info for IP / domain",icon:ipcIcon('<circle cx="11" cy="11" r="7"/><path d="M21 21l-4.3-4.3"/><path d="M8.5 11h5M11 8.5v5"/>')},
  {key:"news",path:"news/",zh:"AI 资讯",en:"AI News",dzh:"Claude / OpenAI 等动态汇总",den:"Claude / OpenAI news feed",icon:ipcIcon('<path d="M5 4h14v16H5z"/><path d="M8.5 8.5h7M8.5 12h7M8.5 15.5h4.5"/>')},
  {key:"card",path:"card/",zh:"IP 卡片",en:"IP Card",dzh:"生成当前出口 IP 信息卡图片",den:"Generate an IP info card image",icon:ipcIcon('<rect x="3" y="5.5" width="18" height="13" rx="2.5"/><circle cx="8.5" cy="11" r="1.8"/><path d="M5.5 16.5c.8-1.6 4.8-1.6 5.6 0M14.5 9.5h4M14.5 13h4"/>')}
];
function ipcChrome(activeKey){
  const head=$("ipcHead");if(!head)return;
  const sw=allThemes.map((t,i)=>"<div class='swatch-item"+(i===curThemeIdx?" active":"")+"' data-theme-idx='"+i+"'><span class='swatch-orb' style='background:linear-gradient(135deg,"+t.orb1+" 0%,"+t.orb2+" 65%,"+t.refreshBg+" 100%)'></span><span class='swatch-label'>"+escHtml(curLang==="en"?t.nameEn:t.name)+"</span></div>").join("");
  const nav=NAV_MODULES.map((m,i)=>(((m.hash||m.top)&&!(NAV_MODULES[i-1]&&(NAV_MODULES[i-1].hash||NAV_MODULES[i-1].top)))?"<div class='nav-subs'>":"")+(m.key==="home"?"":"<a class='nav-item"+((m.hash||m.top)?" sub":"")+(m.key===activeKey?" cur":"")+"' href='"+(m.top?IPC_BASE:(m.hash?(IPC_BASE+"#"+m.hash):(IPC_BASE+m.path)))+"'><span class='nav-menu-icon'>"+m.icon+"</span><span><span class='nav-menu-title'>"+(curLang==="en"?m.en:m.zh)+"</span><div class='nav-menu-desc'>"+(curLang==="en"?m.den:m.dzh)+"</div></span></a>")+(((m.hash||m.top)&&!(NAV_MODULES[i+1]&&(NAV_MODULES[i+1].hash||NAV_MODULES[i+1].top)))?"</div>":"")).join("");
  head.innerHTML=
  "<div class='top-nav-bar'><a href='"+IPC_BASE+"' class='ippure-brand'><span class='leaf-wrap' aria-hidden='true'><svg width='28' height='28' viewBox='0 0 32 32' fill='none'><path d='M26.5 5.5C17.5 5.5 8.5 10.2 6.2 21.8C5.9 23.3 6.8 25.1 8.2 25.8C19.8 23.5 26.5 14.5 26.5 5.5Z' fill='url(#leafGradI)'/><path d='M7.5 24.5C12.8 18.2 18.5 13.2 24.8 7.2' stroke='#E8F8EE' stroke-width='2.1' stroke-linecap='round'/><defs><linearGradient id='leafGradI' x1='6' y1='26' x2='27' y2='5' gradientUnits='userSpaceOnUse'><stop stop-color='#229A4E'/><stop offset='1' stop-color='#5FD068'/></linearGradient></defs></svg></span><span class='brand-text'>IPPure</span></a>"+
  "<div class='top-widgets'>"+
  "<button class='lang-btn' id='langBtn' type='button'><svg viewBox='0 0 24 24'><circle cx='12' cy='12' r='10'></circle><line x1='2' y1='12' x2='22' y2='12'></line><path d='M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z'></path></svg><span id='langText'>"+(curLang==="en"?"English":"中文")+"</span></button>"+
  "<button class='mode-btn' id='darkBtn' type='button' aria-label='theme'><svg id='sunMoonIcon' viewBox='0 0 24 24'></svg></button>"+
  "<button class='menu-btn' id='ipcMenuBtn' type='button' aria-label='menu'><svg width='19' height='19' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2.1' stroke-linecap='round'><line x1='4' y1='7' x2='20' y2='7'></line><line x1='4' y1='12' x2='16' y2='12'></line><line x1='4' y1='17' x2='20' y2='17'></line></svg></button>"+
  "<div class='ipc-panel' id='ipcThemePanel'><div class='panel-hd'><span class='panel-title'>"+L("12 色主题","12 Themes")+"</span><span class='panel-hint'>"+L("点击选择","Tap to select")+"</span></div><div class='swatch-grid'>"+sw+"</div></div>"+
  "<div class='ipc-panel' id='ipcNavPanel'><div class='panel-hd'><span class='panel-title'>"+L("IPPure 检测模块","IPPure Modules")+"</span><span class='panel-hint'>"+L("点击直达对应页面","Tap to open a module")+"</span></div><div class='nav-menu-list'>"+nav+"</div></div>"+
  "</div></div>";
  /* 面板统一走共享弹窗栈：backdrop、滚动锁、ESC、返回手势都在栈里，页面不再自管开关 */
  IPC.stack.enableHistory();
  const navP=$("ipcNavPanel"),thP=$("ipcThemePanel");
  IPC.pressDrag({el:$("ipcMenuBtn"),threshold:420,itemSelector:".nav-item",
    onOpen:()=>{if(!IPC.stack.isOpen(navP))IPC.stack.open(navP)},
    onSelect:item=>item.click(),
    onClick:()=>IPC.stack.toggle(navP)});
  ae(navP,"click",e=>{if(e.target.closest(".nav-item")){const t=IPC.stack.top();if(t)IPC.stack.close(t)}});
  const db=$("darkBtn");
  IPC.pressDrag({el:db,threshold:420,cancelOnLeave:true,itemSelector:".swatch-item",
    onOpen:()=>IPC.stack.open(thP),
    onSlide:item=>{if(item){applyTheme(Number(item.getAttribute("data-theme-idx")));if(navigator.vibrate)navigator.vibrate(8)}},
    onSelect:()=>{IPC.stack.close(thP);showToast(L("主题已切换","Theme changed"))},
    onTap:()=>{if(IPC.stack.isOpen(thP)){IPC.stack.requestClose();return}darkMode=!darkMode;db.classList.add("rotating");setTimeout(()=>db.classList.remove("rotating"),450);applyDark();applyTheme(curThemeIdx);try{localStorage.setItem("ip-dark",darkMode?"1":"0")}catch(e){}writeA();showToast(darkMode?L("已开启深色模式（长按可选 12 色主题）","Dark mode on (long-press for themes)"):L("已切换浅色模式","Light mode on"))}});
  dqa(".swatch-item").forEach(el=>ae(el,"click",()=>{applyTheme(Number(el.getAttribute("data-theme-idx")));IPC.stack.close(thP);showToast(L("主题已切换","Theme changed"))}));
  ipcSkeletons();
  ae($("langBtn"),"click",()=>{
    const topEl=IPC.stack.top();
    const kind=topEl?(/theme/i.test(topEl.id||"")?"theme":"nav"):null;
    curLang=curLang==="en"?"zh":"en";
    try{localStorage.setItem("ip-lang",curLang)}catch(e){}
    writeA();
    ipcChrome(activeKey);
    if(kind){const p=$(kind==="theme"?"ipcThemePanel":"ipcNavPanel");if(p)IPC.stack.open(p)}
    if(typeof window.ipcLangRerender==="function"){try{window.ipcLangRerender()}catch(e){}}
  });
  IPC.bindPre(head,".nav-item");
  IPC.loadOnce("navSpec",()=>IPC.speculation(NAV_MODULES.filter(m=>m.path).map(m=>IPC_BASE+m.path)));
  applyDark();applyTheme(curThemeIdx);
}
function reveal(){
  const els=dqa(".rv");
  if(!("IntersectionObserver" in window)||matchMedia("(prefers-reduced-motion: reduce)").matches){els.forEach(e=>e.classList.add("in"));return}
  const io=new IntersectionObserver(es=>es.forEach(en=>{if(en.isIntersecting){en.target.classList.add("in");io.unobserve(en.target)}}),{threshold:.06});
  els.forEach(e=>io.observe(e));
}

/* ---------- 数据层（与主页同源：三源定位、RIPEstat、DNSBL、透明评分） ---------- */
async function fetchJ(url,ms){
  const ctl=new AbortController();const t=setTimeout(()=>ctl.abort(),ms||7000);
  try{const r=await fetch(url,{signal:ctl.signal});if(!r.ok)throw new Error("http "+r.status);return await r.json()}
  finally{clearTimeout(t)}
}
async function fetchT(url,ms){
  const ctl=new AbortController();const t=setTimeout(()=>ctl.abort(),ms||5000);
  try{const r=await fetch(url,{signal:ctl.signal});if(!r.ok)throw new Error("http "+r.status);return await r.text()}
  finally{clearTimeout(t)}
}
window.settled=ps=>Promise.allSettled(ps).then(rs=>rs.map(r=>r.status==="fulfilled"?r.value:null));
async function srcIpWho(ip){
  const j=await fetchJ("https://ipwho.is/"+(ip||""));
  if(!j||j.success===false)throw new Error("ipwho");
  const c=j.connection||{};
  return{src:"ipwho.is",ip:j.ip,country:j.country||"",cc:j.country_code||"",region:j.region||"",city:j.city||"",lat:j.latitude,lon:j.longitude,postal:j.postal||"",tz:(j.timezone&&j.timezone.id)||"",asn:c.asn?("AS"+c.asn):"",asnName:c.org||c.isp||"",domain:c.domain||"",isp:c.isp||c.org||""};
}
async function srcIpInfo(ip){
  const j=await fetchJ("https://ipinfo.io/"+(ip?ip+"/":"")+"json");
  if(!j||!j.ip)throw new Error("ipinfo");
  const m=(j.org||"").match(/^(AS\d+)\s*(.*)$/);const loc=(j.loc||"").split(",");
  return{src:"ipinfo.io",ip:j.ip,country:"",cc:j.country||"",region:j.region||"",city:j.city||"",lat:loc[0]?Number(loc[0]):undefined,lon:loc[1]?Number(loc[1]):undefined,postal:j.postal||"",tz:j.timezone||"",asn:m?m[1]:"",asnName:m?m[2]:"",domain:"",isp:j.org||"",host:j.hostname||""};
}
async function srcIpApi(ip){
  const j=await fetchJ("https://ipapi.co/"+(ip?ip+"/":"")+"json/");
  if(!j||j.error||!j.ip)throw new Error("ipapi");
  const m=(j.org||"").match(/^(AS\d+)\s*(.*)$/);
  return{src:"ipapi.co",ip:j.ip,country:j.country_name||"",cc:j.country_code||"",region:j.region||"",city:j.city||"",lat:j.latitude,lon:j.longitude,postal:j.postal||"",tz:j.timezone||"",asn:m?m[1]:"",asnName:m?m[2]:(j.org||""),domain:"",isp:j.org||"",network:j.network||""};
}
async function srcGeoJs(ip){
  const j=await fetchJ(ip?("https://get.geojs.io/v1/ip/geo/"+encodeURIComponent(ip)+".json"):"https://get.geojs.io/v1/ip/geo.json");
  if(!j||!j.ip)throw new Error("geojs");
  return{src:"GeoJS",ip:j.ip,country:j.country||"",cc:j.country_code||"",region:j.region||"",city:j.city||"",lat:j.latitude!=null?Number(j.latitude):undefined,lon:j.longitude!=null?Number(j.longitude):undefined,postal:"",tz:j.timezone||"",asn:j.asn?("AS"+j.asn):"",asnName:j.organization_name||"",domain:"",isp:j.organization||j.organization_name||""};
}
/* 多源定位：返回 {ip, rows:[每源一行], main:共识主行} */
async function geoMulti(ip){
  const rs=await settled([srcIpWho(ip),srcIpInfo(ip),srcIpApi(ip),srcGeoJs(ip)]);
  const rows=rs.filter(Boolean);
  if(!rows.length)return null;
  const main=rows.find(r=>r.country)||rows[0];
  rows.forEach(r=>{if(!r.country&&main.country)r.country=main.country});
  return{ip:rows[0].ip,rows:rows,main:main};
}
async function ripe(path,ip,ms){
  const j=await fetchJ("https://stat.ripe.net/data/"+path+"/data.json?resource="+encodeURIComponent(ip),ms||8000);
  return j&&j.data?j.data:null;
}
async function dnsbl(ip){
  if(!isIPv4(ip))return{hits:0,checked:0,names:[]};
  const rev=ip.split(".").reverse().join(".");
  const lists=["zen.spamhaus.org","b.barracudacentral.org","bl.spamcop.net"];
  const rs=await settled(lists.map(l=>fetchJ("https://dns.google/resolve?name="+encodeURIComponent(rev+"."+l)+"&type=A",5000)));
  let hits=0,checked=0;const names=[];
  rs.forEach((j,i)=>{
    if(!j)return;
    const ans=(j.Answer||[]).map(a=>a.data);
    if(ans.some(a=>/^127\.255\./.test(a)))return;
    checked++;
    if(ans.some(a=>/^127\.0\.0\./.test(a))){hits++;names.push(lists[i])}
  });
  return{hits:hits,checked:checked,names:names};
}
window.HOST_KW=["linode","akamai","amazon","aws","google","microsoft","azure","digitalocean","vultr","oracle","ovh","hetzner","aliyun","alibaba","tencent","cloudflare","datacenter","data center","data-center","hosting","server","cloud","choopa","contabo","zenlayer","leaseweb","colocation","vps","dedicated"];
window.VPN_KW=["vpn","proxy","tor","anonymous","nord","expressvpn","surfshark","mullvad"];
function classify(d){
  const txt=((d.asnHolder||"")+" "+(d.asnName||"")+" "+(d.isp||"")+" "+(d.netname||"")+" "+(d.host||"")).toLowerCase();
  const hosting=HOST_KW.some(k=>txt.includes(k));
  const vpn=VPN_KW.some(k=>txt.includes(k));
  const dynamic=/dynamic|dhcp|pool|dial|broadband|residential|home|fiber|fibre|adsl|cable/.test(txt);
  let type="business";
  if(hosting)type="hosting";else if(dynamic)type="residential";else if(/telecom|telco|communications|broadband|mobile|cellular/.test(txt))type="residential";
  return{type:type,vpn:vpn,dynamic:dynamic,hosting:hosting};
}
/* 风险分（越低越干净）：why 逐项 {k,v} 双语键值 + s 主页字符串视图（与主页原口径逐字同文） */
function scoreOf(d,cls,bl){
  let s=cls.type==="hosting"?42:cls.type==="business"?22:6;const why=[];
  why.push({k:L("类型基线","Type baseline"),v:cls.type==="hosting"?L("机房 42","Hosting 42"):cls.type==="business"?L("商宽 22","Business 22"):L("住宅 6","Residential 6"),s:"类型基线 "+(cls.type==="hosting"?"机房 42":cls.type==="business"?"商宽 22":"住宅 6")});
  if(bl&&bl.checked>0){if(bl.hits>0){s+=bl.hits*28;why.push({k:L("DNS 黑名单","DNS blocklists"),v:L("命中 "+bl.hits+" 个 +"+(bl.hits*28),"+"+(bl.hits*28)+" ("+bl.hits+" hits)"),s:"DNS 黑名单命中 "+bl.hits+" 个 +"+(bl.hits*28)})}else why.push({k:L("DNS 黑名单","DNS blocklists"),v:L("0 命中 +0","0 hits +0"),s:"DNS 黑名单 0 命中 +0"})}
  if(d.whoisCountry&&d.cc&&d.whoisCountry!==d.cc){s+=12;why.push({k:L("注册地与定位不一致","Registry / location mismatch"),v:"+12",s:"注册地 "+d.whoisCountry+" 与定位 "+d.cc+" 不一致 +12"})}
  if(!d.host){s+=6;why.push({k:L("无反向解析","No reverse DNS"),v:"+6",s:"无反向解析 +6"})}
  if(cls.vpn){s+=25;why.push({k:L("组织名含 VPN / 代理特征","VPN / proxy keywords in org"),v:"+25",s:"组织名含 VPN/代理特征 +25"})}
  s=Math.max(2,Math.min(97,s));
  return{score:s,why:why};
}
/* 信任评分 = 100 − 风险分，与主页纯净度同一组真实信号换算 */
function trustOf(risk){return 100-risk}
function trustLabel(t){
  return t>=90?L("极度纯净","Extremely clean"):t>=75?L("信誉良好","Good reputation"):t>=60?L("轻微风险","Slight risk"):t>=40?L("风险较高","Elevated risk"):L("高危","High risk");
}
function trustChipCls(t){return t>=75?"ok":t>=50?"warn":"bad"}
/* ipapi.is 免费情报：VPN / 代理 / Tor / 机房 / 滥用信号，失败返回 null */
async function securitySignals(ip){
  try{
    const j=await fetchJ("https://api.ipapi.is/?ip="+encodeURIComponent(ip),8000);
    if(!j||!j.ip)return null;
    return{
      vpn:!!j.is_vpn,proxy:!!j.is_proxy,tor:!!j.is_tor,datacenter:!!j.is_datacenter,
      abuser:!!j.is_abuser,bogon:!!j.is_bogon,
      companyType:(j.company&&j.company.type)||"",asnType:(j.asn&&j.asn.type)||""
    };
  }catch(e){return null}
}
/* PTR 反查 */
async function ptrOf(ip){
  try{
    const j=await fetchJ("https://dns.google/resolve?name="+encodeURIComponent(ip.split(".").reverse().join(".")+".in-addr.arpa")+"&type=PTR",5000);
    const a=(j.Answer||[]).find(x=>x.type===12);
    return a?String(a.data).replace(/\.$/,""):"";
  }catch(e){return""}
}

/* ---------- 出口探测 ---------- */
async function probeV4(){
  const eps=["https://ipv4.icanhazip.com","https://v4.ident.me","https://api4.ipify.org?format=json"];
  for(let round=0;round<2;round++){
    for(const u of eps){
      try{
        const r=await fetchT(u,2500);let ip=(r||"").trim();
        if(ip.startsWith("{")){try{ip=JSON.parse(ip).ip||""}catch(e){ip=""}}
        if(isIPv4(ip))return ip;
      }catch(e){}
    }
    if(round<1)await new Promise(r=>setTimeout(r,600));
  }
  return "";
}
async function probeV6(){
  const eps=["https://ipv6.icanhazip.com","https://v6.ident.me","https://api6.ipify.org?format=json"];
  for(const u of eps){
    try{
      const r=await fetchT(u,2500);let ip=(r||"").trim();
      if(ip.startsWith("{")){try{ip=JSON.parse(ip).ip||""}catch(e){ip=""}}
      if(ip.includes(":")&&validIp(ip))return ip;
    }catch(e){}
  }
  return "";
}
/* Cloudflare trace：任一 CF 站点的 /cdn-cgi/trace 回显该站点路径上的出口 */
async function traceExit(host,ms){
  const t0=performance.now();
  const txt=await fetchT("https://"+host+"/cdn-cgi/trace",ms||6000);
  const msVal=Math.max(1,Math.round(performance.now()-t0));
  const o={};
  txt.split("\n").forEach(line=>{const i=line.indexOf("=");if(i>0)o[line.slice(0,i)]=line.slice(i+1)});
  if(!o.ip)throw new Error("trace");
  return{ip:o.ip,colo:o.colo||"",loc:o.loc||"",warp:o.warp||"",http:o.http||"",tls:o.tls||"",ms:msVal,host:host};
}
/* 中国出口 IPv4：依次尝试国内平台回显端点，读不到返回空（页面标未测到） */
async function chinaExitV4(){
  const tries=[
    async()=>{const j=await fetchJ("https://api.bilibili.com/x/web-interface/zone",5000);const ip=j&&j.data&&j.data.ip;if(isIPv4(ip))return ip;throw new Error("bili")},
    async()=>{const t=await fetchT("https://myip.ipip.net",5000);const m=t.match(/(\d{1,3}(?:\.\d{1,3}){3})/);if(m)return m[1];throw new Error("ipip")},
    async()=>{const t=await fetchT("https://ddns.oray.com/checkip",5000);const m=t.match(/(\d{1,3}(?:\.\d{1,3}){3})/);if(m)return m[1];throw new Error("oray")},
    async()=>{const t=await fetchT("https://ip.3322.net",5000);const m=t.trim().match(/^(\d{1,3}(?:\.\d{1,3}){3})$/);if(m)return m[1];throw new Error("3322")}
  ];
  for(const f of tries){try{return await f()}catch(e){}}
  return "";
}
/* favicon 延迟（no-cors）：rounds 轮取中位数，不可达返回 null */
async function latencyOf(url,rounds,timeout){
  const vals=[];
  for(let i=0;i<(rounds||2);i++){
    const t0=performance.now();
    const ctl=new AbortController();const tm=setTimeout(()=>ctl.abort(),timeout||6000);
    try{await fetch(url,{mode:"no-cors",cache:"no-store",signal:ctl.signal});clearTimeout(tm);vals.push(Math.max(1,Math.round(performance.now()-t0)))}
    catch(e){clearTimeout(tm)}
  }
  if(!vals.length)return null;
  vals.sort((a,b)=>a-b);
  return vals[Math.floor(vals.length/2)];
}
/* ---------- DNS 泄露（权威日志法主检测 + DoH 兜底，与主页同口径） ---------- */
window.DNSLEAK_API="https://word.jpedu.asia/dnsleak/result?token=";
window.DNSLEAK_ZONE="leak.jpedu.asia";
function dnsleakToken(){const a=new Uint8Array(12);crypto.getRandomValues(a);return Array.from(a,b=>b.toString(16).padStart(2,"0")).join("")}
function dnsleakTrigger(token){
  for(let i=0;i<6;i++){
    const h="t"+token+"-"+i+"."+DNSLEAK_ZONE;
    try{const l=ce("link");l.rel="dns-prefetch";l.href="//"+h;document.head.appendChild(l);setTimeout(()=>{try{l.remove()}catch(e){}},20000)}catch(e){}
    fetch("https://"+h+"/ping",{mode:"no-cors",cache:"no-store"}).catch(()=>{});
  }
}
async function dnsLeakProbe(exitIp){
  const tk = dnsleakToken(); dnsleakTrigger(tk);
  const t0=performance.now();let found=null;
  while(performance.now()-t0<6500){
    await new Promise(r=>setTimeout(r,800));
    try{
      const j=await fetchJ(DNSLEAK_API+encodeURIComponent(tk),2500);
      if(j&&j.count>0){found=j;if(performance.now()-t0>2800)break}
    }catch(e){}
  }
  if(found&&found.queries&&found.queries.length){
    const ips=[];let ecs="";
    found.queries.forEach(q=>{if(!ips.includes(q.ip))ips.push(q.ip);if(!ecs&&q.ecs)ecs=q.ecs});
    const resolvers=[];
    for(const ip of ips.slice(0,3)){
      let place="",cc="";
      try{const g=await srcIpWho(ip).catch(()=>null);if(g){place=[g.country,g.city].filter(Boolean).join(" ");cc=g.cc||""}}catch(e){}
      resolvers.push({ip:ip,place:place,cc:cc});
    }
    let leak=false;
    try{
      if(exitIp&&!ips.includes(exitIp)){
        const eg=await srcIpWho(exitIp).catch(()=>null);
        if(eg&&eg.cc){for(const ip of ips){const g=await srcIpWho(ip).catch(()=>null);if(g&&g.cc&&g.cc!==eg.cc){leak=true;break}}}
      }
    }catch(e){}
    return{method:"auth",status:ecs?"exposed":(leak?"leak":"safe"),resolvers:resolvers,ecs:ecs};
  }
  try{
    const j=await fetchJ("https://dns.google/resolve?name=o-o.myaddr.l.google.com&type=TXT",6000);
    const txt=((j&&j.Answer)||[]).filter(a=>a.type===16).map(a=>String(a.data).replace(/"/g,"")).join(" ");
    if(!txt)throw new Error("empty");
    const ecs=(txt.match(/edns-client-subnet\s+([0-9a-fA-F:.\/]+)/)||[])[1]||"";
    const rip=(txt.match(/(\d{1,3}(?:\.\d{1,3}){3})/)||[])[1]||"";
    let place="",cc="";
    if(rip){try{const g=await srcIpWho(rip).catch(()=>null);if(g){place=[g.country,g.city].filter(Boolean).join(" ");cc=g.cc||""}}catch(e){}}
    return{method:"doh",status:ecs?"exposed":"safe",resolvers:rip?[{ip:rip,place:place,cc:cc}]:[],ecs:ecs};
  }catch(e){
    return{method:"doh",status:"unknown",resolvers:[],ecs:""};
  }
}
function dnsStatusMeta(r){
  if(!r)return{cls:"",txt:L("未测到","Not measured")};
  if(r.status==="exposed")return{cls:"warn",txt:L("EDNS 子网已暴露","EDNS subnet exposed")};
  if(r.status==="leak")return{cls:"warn",txt:L("检测到泄露","Leak detected")};
  if(r.status==="safe")return{cls:"ok",txt:L("未检测到泄露","No leak detected")};
  return{cls:"",txt:L("未测到","Not measured")};
}
/* ---------- WebRTC（返回结构化候选） ---------- */
function webrtcProbe(timeout){
  return new Promise(resolve=>{
    const found=[];let done=false;let pc=null;
    const finish=()=>{
      if(done)return;done=true;
      if(pc){try{pc.close()}catch(_){}pc=null}
      const srflx=[...new Set(found.filter(c=>c.typ==="srflx").map(c=>c.addr))];
      const relay=[...new Set(found.filter(c=>c.typ==="relay").map(c=>c.addr))];
      const host=[...new Set(found.filter(c=>c.typ==="host").map(c=>c.addr))];
      resolve({all:found,srflx:srflx,relay:relay,host:host,mdns:found.some(c=>c.mdns),supported:true});
    };
    try{
      pc=new RTCPeerConnection({iceServers:[{urls:["stun:stun.l.google.com:19302","stun:stun1.l.google.com:19302","stun:stun.cloudflare.com:3478","stun:stun.nextcloud.com:443"]}]});
      pc.createDataChannel("x");
      pc.onicecandidate=e=>{
        if(!e.candidate){finish();return}
        const parts=(e.candidate.candidate||"").split(" ");
        const addr=parts[4],typ=parts[7]||"";
        if(addr)found.push({addr:addr,typ:typ,mdns:addr.includes(".local")});
      };
      pc.onicegatheringstatechange=()=>{if(pc&&pc.iceGatheringState==="complete")finish()};
      pc.createOffer().then(o=>pc&&pc.setLocalDescription(o)).catch(finish);
      setTimeout(finish,timeout||5000);
    }catch(e){resolve({all:[],srflx:[],relay:[],host:[],mdns:false,supported:false})}
  });
}
/* ---------- 设备指纹 ---------- */
function fingerprint(){
  const o={};
  o.ua=navigator.userAgent||"";
  o.lang=(navigator.languages&&navigator.languages.join(", "))||navigator.language||"";
  try{o.tz=Intl.DateTimeFormat().resolvedOptions().timeZone||""}catch(e){o.tz=""}
  o.screen=(screen.width+" × "+screen.height+" · "+(window.devicePixelRatio||1)+"x");
  o.platform=(navigator.userAgentData&&navigator.userAgentData.platform)||navigator.platform||"";
  o.touch=("ontouchstart" in window)||navigator.maxTouchPoints>0?(navigator.maxTouchPoints+" "+L("点触控","touch points")):L("无","None");
  o.conn=(navigator.connection&&navigator.connection.effectiveType)||"";
  o.dnt=(navigator.doNotTrack==="1")?L("开启","On"):L("未开启","Off");
  o.webgl="";o.canvas="";
  try{
    const cv=ce("canvas");
    const gl=cv.getContext("webgl")||cv.getContext("experimental-webgl");
    if(gl){const ext=gl.getExtension("WEBGL_debug_renderer_info");o.webgl=ext?String(gl.getParameter(ext.UNMASKED_RENDERER_WEBGL)):String(gl.getParameter(gl.RENDERER))}
  }catch(e){}
  try{
    const cv=ce("canvas");cv.width=220;cv.height=40;
    const cx=cv.getContext("2d");cx.font="15px Arial";cx.fillStyle="#2a7";cx.fillText("IPPure·指纹·fp",8,24);cx.fillStyle="rgba(200,60,60,.6)";cx.fillRect(120,6,60,18);
    const s=cv.toDataURL();let h=0;for(let i=0;i<s.length;i++){h=((h<<5)-h+s.charCodeAt(i))|0}
    o.canvas="0x"+(h>>>0).toString(16).toUpperCase();
  }catch(e){}
  return o;
}
/* ---------- 出口 IP 历史（仅本地 localStorage） ---------- */
function exitHistory(key){
  const K="ipc-hist-"+key;
  function load(){try{return JSON.parse(localStorage.getItem(K)||"[]")}catch(e){return[]}}
  function push(ip,cc,loc){
    if(!ip)return;
    let a=load().filter(x=>x.ip!==ip);
    a.unshift({ip:ip,cc:cc||"",loc:loc||"",ts:Date.now()});
    a=a.slice(0,20);
    try{localStorage.setItem(K,JSON.stringify(a))}catch(e){}
  }
  function clear(){try{localStorage.removeItem(K)}catch(e){}}
  return{load:load,push:push,clear:clear};
}
function kvRow(k,vHtml){return "<div class='kv-row'><span class='kv-k'>"+escHtml(k)+"</span><span class='kv-v'>"+vHtml+"</span></div>"}
function skl(){return "<span class='skl'></span>"}
/* 结构骨架（全站唯一实现）：按各渲染器的最终 DOM 同构生成——kv 行数、信任分块、历史条目、新闻行、场景格、表格行都与真实内容一一对应，数据到达逐块替换不跳版。页面只在容器上写 data-skel="种类:行数"，ipcChrome 时统一填充；重测重置用 skelFor(容器) 取回同一规格 */
function skelKv(n){let h="";for(let i=0;i<n;i++)h+="<div class='kv-row'><span class='skl skl-k'></span><span class='skl skl-v'></span></div>";return h}
function skelHist(n){let h="";for(let i=0;i<n;i++)h+="<div class='hist-item'><div class='hist-top'><span class='skl skl-k'></span><span class='skl skl-v'></span></div><div class='hist-meta'><span class='skl skl-line'></span></div></div>";return h}
function skelHtml(spec){
  const m=String(spec||"").split(":"),kind=m[0],n=parseInt(m[1],10)||0;
  if(kind==="kv")return skelKv(n);
  if(kind==="kvnote")return skelKv(n)+"<div class='ipc-note'><span class='skl skl-line'></span></div>";
  if(kind==="trust")return "<div class='trust-wrap'><div style='display:flex;align-items:flex-end;gap:12px'><span class='skl skl-num'></span><span class='skl skl-chip'></span></div><div class='skl skl-track'></div></div>"+skelKv(n);
  if(kind==="hist")return skelHist(n||3);
  if(kind==="whois")return skelKv(4)+skelHist(1);
  if(kind==="bgp"){let h="<div class='skl skl-bgp'></div>";for(let i=0;i<4;i++)h+="<div class='nb-row'><span class='skl skl-chip'></span><span class='skl skl-line'></span></div>";return h}
  if(kind==="lines"){let h="";for(let i=0;i<(n||5);i++)h+="<div class='skl-row'><span class='skl skl-line'></span></div>";return h}
  if(kind==="news"){let h="";for(let i=0;i<(n||6);i++)h+="<div class='news-item'><div class='skl skl-line'></div><div class='skl skl-line short'></div></div>";return h}
  if(kind==="grid"){let h="<div class='sc-grid'>";for(let i=0;i<4;i++)h+="<div class='sc-cell'><div class='skl skl-line'></div><div class='skl skl-line'></div><span class='skl skl-chip'></span></div>";return h+"</div>"}
  if(kind==="map")return "<div class='skl skl-map'></div>"+skelKv(1);
  if(kind==="table"){const c="<span class='skl skl-k'></span>";let h="<table class='ipc-table'><tr><th>"+c+"</th><th>"+c+"</th><th>"+c+"</th><th>"+c+"</th><th>"+c+"</th></tr>";for(let i=0;i<(n||8);i++)h+="<tr><td><span class='skl skl-v'></span></td><td>"+c+"</td><td>"+c+"</td><td>"+c+"</td><td>"+c+"</td></tr>";return h+"</table>"}
  return "";
}
function skelFor(el){return el?skelHtml(el.getAttribute("data-skel")):""}
function ipcSkeletons(root){
  (root||document).querySelectorAll("[data-skel]").forEach(el=>{if(!el.innerHTML.trim())el.innerHTML=skelHtml(el.getAttribute("data-skel"))});
}
function boolChip(v,okTxt,warnTxt){
  if(v===null||v===undefined)return "<span class='chip'>"+L("未测到","N/A")+"</span>";
  return v?"<span class='chip warn'>"+escHtml(warnTxt)+"</span>":"<span class='chip ok'>"+escHtml(okTxt)+"</span>";
}

/* ---------- AI 厂商专项页（Claude / GPT 共用渲染器） ---------- */
const IPC_SUPPORT={
  Claude:["US","AU","JP","SG","GB","DE","FR","CA","KR","NL","TH","VN","PH","ID","IN","BR","MX","ES","IT","SE","NO","DK","FI","PL","NZ","IE","CH","AT","BE","PT","CZ","IL","AE"],
  ChatGPT:["US","AU","TW","JP","SG","GB","DE","FR","CA","KR","NL","MY","TH","VN","PH","ID","IN","BR","MX","ES","IT","SE","NO","DK","FI","PL","NZ","IE","CH","AT","BE","PT","CZ","IL","AE"]
};
function exitBlock(label,sub){
  return "<div class='kv-row' style='display:block'><div style='display:flex;justify-content:space-between;align-items:center;gap:10px'><span class='kv-k'>"+escHtml(label)+"</span><span class='chip' data-role='st'>"+L("检测中","Testing")+"</span></div><div class='big-ip' style='margin-top:7px' data-role='ip'>"+skl()+"</div><div class='news-m' data-role='loc'>"+escHtml(sub||"")+"</div></div>";
}
/* 当前视图卸载信号（SPA 换页后在途回写停手用）：各页统一经此取，不再各写长表达式 */
function ipcVsig(){return (window.IPC&&IPC.viewSignal)?IPC.viewSignal():null}
/* IP 类型双语文案：住宅 / 机房 / 商宽，全站唯一实现 */
function typeTxtOf(cls){return cls.type==="residential"?L("住宅 IP","Residential"):cls.type==="hosting"?L("机房 IP","Hosting / datacenter"):L("商宽 IP","Business")}
async function initVendorPage(cfg){
  ipcChrome(cfg.key);
  const viewSig=ipcVsig();
  const alive=()=>!viewSig||!viewSig.aborted; /* SPA 换页后本视图已卸载，迟到的异步回写一律停手（整页加载时 signal 永不 abort，行为不变）；setExit 走捕获的元素引用、写的是已脱离文档的旧节点，无需守卫 */
  const hist=exitHistory(cfg.key);
  /* 设备信息立即填充 */
  const fp=fingerprint();
  $("devBox").innerHTML=[
    kvRow(L("时区","Time zone"),escHtml(fp.tz||"—")),
    kvRow(L("语言","Language"),escHtml(fp.lang||"—")),
    kvRow(L("操作系统 / 浏览器","OS / Browser"),"<span style='font-weight:500;font-size:12.5px'>"+escHtml(fp.ua||"—")+"</span>"),
    kvRow(L("屏幕","Screen"),escHtml(fp.screen)),
    kvRow(L("触屏","Touch"),escHtml(fp.touch)),
    kvRow(L("网络类型","Network"),escHtml(fp.conn||"—")),
    kvRow("Do Not Track",escHtml(fp.dnt)),
    kvRow("WebGL",escHtml(fp.webgl||"—")),
    kvRow("Canvas "+L("指纹","fingerprint"),escHtml(fp.canvas||"—"))
  ].join("");
  reveal();
  $("exitsBox").innerHTML=
    exitBlock(L("中国出口 IPv4","China exit IPv4"),L("经国内平台端点回显","Via a China-hosted echo endpoint"))+
    exitBlock("Cloudflare "+L("出口 IP","exit IP"),L("经 cloudflare.com 的 trace 回显","Via cloudflare.com trace"))+
    exitBlock(cfg.exitLabel,L("经 ","Via ")+cfg.exitHost+L(" 的 Cloudflare 边缘 trace 回显"," trace on its Cloudflare edge"));
  const blocks=$("exitsBox").querySelectorAll(".kv-row");
  function setExit(i,ip,locTxt,ok){
    if(!blocks[i])return;
    blocks[i].querySelector("[data-role='ip']").innerHTML=ip?escHtml(ip):L("未测到","Not measured");
    blocks[i].querySelector("[data-role='loc']").textContent=locTxt||"";
    const st=blocks[i].querySelector("[data-role='st']");
    st.textContent=ok?(locTxt?"":"")||L("已测到","Measured"):L("未测到","N/A");
    st.className="chip "+(ok?"ok":"");
  }
  async function locOf(ip){
    if(!ip)return null;
    const g=await IPCData.get("geo",ip).then(e=>e.value).catch(()=>null);
    return g?g.main:null;
  }
  const cnP=IPCData.get("exit-cn").then(e=>e.value).then(async ip=>{
    if(!ip){setExit(0,"",L("国内回显端点不可读，无法确认中国出口","China echo endpoints unreadable"),false);return ""}
    const m=await locOf(ip);
    setExit(0,ip,m?([m.country,m.region,m.city].filter(Boolean).join(" · ")):"",true);
    return ip;
  });
  const cfP=IPCData.get("trace","www.cloudflare.com").then(e=>e.value).then(async t=>{
    const m=await locOf(t.ip);
    setExit(1,t.ip,m?([m.country,m.city].filter(Boolean).join(" · ")+" · colo "+t.colo):("colo "+t.colo),true);
    return t;
  }).catch(()=>{setExit(1,"",L("trace 端点不可达","Trace endpoint unreachable"),false);return null});
  const vP=IPCData.get("trace",cfg.exitHost).then(e=>e.value).then(async t=>{
    const m=await locOf(t.ip);
    setExit(2,t.ip,m?([m.country,m.city].filter(Boolean).join(" · ")):("colo "+t.colo),true);
    return t;
  }).catch(()=>{setExit(2,"",L("trace 端点不可达","Trace endpoint unreachable"),false);return null});
  const vTrace=await vP;await cfP;await cnP;
  if(!alive())return;
  const exitIp=vTrace?vTrace.ip:"";
  /* 属性 + 信任评分 + 安全检测（以厂商出口 IP 为对象） */
  if(exitIp){
    const g=await IPCData.get("geo",exitIp).then(e=>e.value).catch(()=>null);
    const main=g?g.main:null;
    const ptr=await IPCData.get("ptr",exitIp).then(e=>e.value).catch(()=> "");
    const bl=await IPCData.get("dnsbl",exitIp).then(e=>e.value).catch(()=>({hits:0,checked:0,names:[]}));
    const d={cc:main?main.cc:"",asnName:main?main.asnName:"",isp:main?main.isp:"",host:ptr,whoisCountry:""};
    try{const ni=await IPCData.get("ripe","network-info|"+exitIp).then(e=>e.value).catch(()=>null);if(ni&&ni.prefix)d.netname=ni.prefix}catch(e){}
    const cls=classify(d);
    const sc=scoreOf(d,cls,bl);
    const trust=trustOf(sc.score);
    const typeTxt=typeTxtOf(cls);
    $("attrBox").innerHTML=[
      kvRow(L("地区","Region"),main?escHtml([main.country,main.region].filter(Boolean).join(" · ")||"—"):"—"),
      kvRow(L("城市","City"),main?escHtml(main.city||"—"):"—"),
      kvRow(L("IP 属性","IP type"),"<span class='chip "+(cls.type==="residential"?"ok":cls.type==="hosting"?"warn":"")+"'>"+typeTxt+"</span>"),
      kvRow("ASN",main?escHtml(main.asn||"—"):"—"),
      kvRow(L("运营商","ISP"),main?escHtml(main.asnName||main.isp||"—"):"—"),
      kvRow(L("反向解析","Reverse DNS"),escHtml(ptr||L("无","None")))
    ].join("");
    const supList=IPC_SUPPORT[cfg.supportName]||[];
    const supOk=main&&main.cc?supList.includes(main.cc.toUpperCase()):null;
    $("trustBox").innerHTML=
      "<div class='trust-wrap'><div style='display:flex;align-items:flex-end;gap:12px'><span class='trust-num'>"+trust+"</span><span class='chip "+trustChipCls(trust)+"'>"+trustLabel(trust)+"</span></div>"+
      "<div class='scale-track'><div class='scale-marker' id='trustMarker' style='left:2%'></div></div><div class='scale-lbls'><span>0 "+L("高危","High risk")+"</span><span>25</span><span>50</span><span>75</span><span>100 "+L("可信","Trusted")+"</span></div>"+
      "<div class='kv-row'><span class='kv-k'>"+cfg.supportName+" "+L("支持地区","supported region")+"</span><span class='kv-v'>"+(supOk===null?"—":supOk?"<span class='chip ok'>"+L("正常","Supported")+"</span>":"<span class='chip bad'>"+L("不在支持地区","Unsupported region")+"</span>")+"</span></div>"+
      sc.why.map(w=>"<div class='kv-row'><span class='kv-k'>"+escHtml(w.k)+"</span><span class='kv-v'>"+escHtml(w.v)+"</span></div>").join("")+
      "</div><div class='ipc-note'>"+L("信任评分 = 100 − 本站风险分；风险分由类型基线、DNS 黑名单、注册地一致性、反向解析与 VPN 特征按上方逐项加总，与主页纯净度同一口径","Trust score = 100 − local risk score, summed item by item above from the same signals as the homepage purity score")+"</div>";
    requestAnimationFrame(()=>requestAnimationFrame(()=>{const mk=$("trustMarker");if(mk)mk.style.left=Math.max(1,Math.min(99,trust))+"%"}));
    const sig=await IPCData.get("security",exitIp).then(e=>e.value);
    if(!alive())return;
    $("secBox").innerHTML=[
      kvRow("VPN",sig?boolChip(sig.vpn,L("未检测到","Not detected"),L("检测到","Detected")):"<span class='chip'>"+L("未测到","N/A")+"</span>"),
      kvRow(L("代理 Proxy","Proxy"),sig?boolChip(sig.proxy,L("未检测到","Not detected"),L("检测到","Detected")):"<span class='chip'>"+L("未测到","N/A")+"</span>"),
      kvRow("Tor",sig?boolChip(sig.tor,L("未检测到","Not detected"),L("检测到","Detected")):"<span class='chip'>"+L("未测到","N/A")+"</span>"),
      kvRow(L("机房 / 数据中心","Datacenter"),sig?boolChip(sig.datacenter,L("未检测到","Not detected"),L("检测到","Detected")):(cls.hosting?"<span class='chip warn'>"+L("检测到","Detected")+"</span>":"<span class='chip'>"+L("未测到","N/A")+"</span>")),
      kvRow(L("滥用记录","Abuse record"),(bl&&bl.checked)?(bl.hits?"<span class='chip warn'>"+L("黑名单命中 ","Blocklist hits ")+bl.hits+" · "+escHtml(bl.names.join(", "))+"</span>":"<span class='chip ok'>"+L("未检测到","Not detected")+"</span>"):(sig?boolChip(sig.abuser,L("未检测到","Not detected"),L("检测到","Detected")):"<span class='chip'>"+L("未测到","N/A")+"</span>"))
    ].join("");
    hist.push(exitIp,main?main.cc:"",main?[main.country,main.city].filter(Boolean).join(" "):"");
  }else{
    $("attrBox").innerHTML="<div class='emp-note'>"+L("厂商出口 IP 未测到，属性与评分无法生成","Vendor exit IP not measured")+"</div>";
    $("trustBox").innerHTML="<div class='emp-note'>"+L("厂商出口 IP 未测到","Vendor exit IP not measured")+"</div>";
    $("secBox").innerHTML="<div class='emp-note'>"+L("厂商出口 IP 未测到","Vendor exit IP not measured")+"</div>";
  }
  /* 可用性 */
  const availRows=await Promise.all(cfg.avail.map(async a=>{
    if(a.trace){
      try{const t=await IPCData.get("trace",a.host).then(e=>e.value);return{name:a.name,ms:t.ms,extra:t.ip+" · colo "+t.colo,ok:true}}
      catch(e){const ms=await latencyOf("https://"+a.host+"/favicon.ico",2);return{name:a.name,ms:ms,extra:"",ok:ms!==null}}
    }
    const ms=await latencyOf("https://"+a.host+"/favicon.ico",2);
    return{name:a.name,ms:ms,extra:a.host===cfg.exitHost&&vTrace?(vTrace.ip+" · colo "+vTrace.colo):"",ok:ms!==null};
  }));
  if(!alive())return;
  $("availBox").innerHTML=availRows.map(r=>"<div class='kv-row'><span class='kv-k'>"+escHtml(r.name)+(r.extra?"<div class='news-m'>"+escHtml(r.extra)+"</div>":"")+"</span><span class='kv-v'>"+(r.ok?"<span class='chip "+(r.ms<=250?"ok":r.ms<=600?"warn":"bad")+"'>"+(r.ms<=250?L("正常","OK"):r.ms<=600?L("良好","Fair"):L("较慢","Slow"))+"</span> <span class='mono'>"+r.ms+"ms</span>":"<span class='chip bad'>"+L("不可达","Unreachable")+"</span>")+"</span></div>").join("")+
  "<div class='kv-row'><span class='kv-k'>"+cfg.supportName+" "+L("服务状态","service status")+"</span><span class='kv-v'><a href='"+IPC_BASE+"status/' style='color:var(--ta);font-weight:700'>"+L("去服务状态页看官方状态","See official status page")+"</a></span></div>";
  /* DNS 泄露 */
  IPCData.get("dns-leak",exitIp).then(e=>{const r=e.value;
    if(!alive())return;
    const meta=dnsStatusMeta(r);
    $("dnsBox").innerHTML=
      kvRow(L("状态","Status"),"<span class='chip "+meta.cls+"'>"+meta.txt+"</span>")+
      kvRow(L("检测方法","Method"),r.method==="auth"?L("权威日志法","Authoritative log"):L("DoH 兜底","DoH fallback"))+
      (r.resolvers.length?r.resolvers.map(x=>kvRow(L("DNS 出口","DNS exit"),flagImg(x.cc)+escHtml(x.ip)+(x.place?" · "+escHtml(x.place):""))).join(""):kvRow(L("DNS 出口","DNS exit"),"—"))+
      kvRow("EDNS "+L("子网","subnet"),r.ecs?escHtml(r.ecs):L("未暴露","Not exposed"));
  });
  /* WebRTC */
  IPCData.get("webrtc").then(e=>{const r=e.value;
    if(!alive())return;
    if(!r.supported){$("rtcBox").innerHTML="<div class='emp-note'>"+L("当前浏览器不支持 WebRTC","WebRTC not supported")+"</div>";return}
    const leak=r.srflx.length&&exitIp&&!r.srflx.includes(exitIp);
    $("rtcBox").innerHTML=
      kvRow(L("状态","Status"),r.srflx.length?(leak?"<span class='chip warn'>"+L("UDP 出口与厂商出口不一致","UDP exit differs from vendor exit")+"</span>":"<span class='chip ok'>"+L("未检测到异常出口","No unexpected exit")+"</span>"):"<span class='chip ok'>"+L("未采集到公网候选","No public candidate")+"</span>")+
      kvRow(L("UDP 出口 IP","UDP exit IP"),r.srflx.length?escHtml(r.srflx.join(", ")):"—")+
      kvRow("mDNS "+L("掩码","masking"),r.mdns?L("开启","On"):L("未开启","Off"))+
      kvRow("TURN "+L("中继","relay"),r.relay.length?escHtml(r.relay.join(", ")):L("未检测到","Not detected"));
  });
  /* 历史 */
  function paintHist(){
    const a=hist.load();
    $("histBox").innerHTML=a.length?a.map(x=>"<div class='kv-row'><span class='kv-k'>"+flagImg(x.cc)+escHtml(x.ip)+"</span><span class='kv-v' style='font-weight:500;color:var(--ts)'>"+escHtml(x.loc||"")+" · "+new Date(x.ts).toLocaleString()+"</span></div>").join(""):"<div class='emp-note'>"+L("暂无记录；历史仅保存在本机浏览器","No records yet; history stays in this browser")+"</div>";
  }
  paintHist();
  const cb=$("histClear");if(cb)ae(cb,"click",()=>{hist.clear();paintHist()});
}

/* ---------- 本机出口详情（geo / risk / scenarios / ai / map 五页共用，与主页同源口径，禁止各页复制） ---------- */
window.IPC_LLM_LISTS={
  "ChatGPT":["US","AU","TW","JP","SG","GB","DE","FR","CA","KR","NL","MY","TH","VN","PH","ID","IN","BR","MX","ES","IT","SE","NO","DK","FI","PL","NZ","IE","CH","AT","BE","PT","CZ","IL","AE"],
  "Claude":["US","AU","JP","SG","GB","DE","FR","CA","KR","NL","TH","VN","PH","ID","IN","BR","MX","ES","IT","SE","NO","DK","FI","PL","NZ","IE","CH","AT","BE","PT","CZ","IL","AE"],
  "Gemini":["US","AU","TW","JP","SG","GB","DE","FR","CA","KR","NL","MY","TH","VN","PH","ID","IN","BR","MX","ES","IT","SE","NO","DK","FI","PL","NZ","IE","CH","AT","BE","PT","CZ","IL","AE"],
  "Grok":["US","AU","TW","JP","SG","GB","DE","FR","CA","KR","NL","MY","TH","VN","PH","ID","IN","BR","MX","ES","IT","SE","NO","DK","FI","PL","NZ","IE","CH","AT","BE","PT","CZ","IL","AE"]
};
window.IPC_VENDORS=[
  {name:"ChatGPT",by:"OpenAI",host:"chatgpt.com"},
  {name:"Claude",by:"Anthropic",host:"claude.ai"},
  {name:"Gemini",by:"Google",host:"gemini.google.com"},
  {name:"Grok",by:"xAI",host:"grok.com"}
];
/* 本机出口 IPv4（探不到时退回多源定位的 IP） */
async function ownExitIp(){
  try{const v4=await probeV4();if(v4)return v4}catch(e){}
  const g=await geoMulti().catch(()=>null);
  return g?g.ip:"";
}
/* 多源共识：多数国家为准，经纬度取均值（与主页 consensusLoc 同口径） */
function ipcConsensus(rows){
  const ok=(rows||[]).filter(Boolean);
  const cnt={};ok.forEach(s=>{if(s.cc)cnt[s.cc]=(cnt[s.cc]||0)+1});
  const cc=Object.keys(cnt).sort((a,b)=>cnt[b]-cnt[a])[0]||"";
  const inCc=ok.filter(s=>s.cc===cc);
  const pick=k=>{for(const s of inCc){if(s[k])return s[k]}return""};
  const lats=ok.filter(s=>s.lat!=null).map(s=>Number(s.lat)),lons=ok.filter(s=>s.lon!=null).map(s=>Number(s.lon));
  const avg=a=>a.length?a.reduce((x,y)=>x+y,0)/a.length:undefined;
  return{cc:cc,country:pick("country")||cc,region:pick("region"),city:pick("city"),lat:avg(lats),lon:avg(lons),postal:pick("postal"),tz:pick("tz"),agree:cnt[cc]||0,total:ok.length};
}
function ipcIpToNum(ip){if(!isIPv4(ip))return null;return ip.split(".").reduce((a,o)=>a*256+Number(o),0)}
function ipcRange(cidr,ip){
  if(cidr&&cidr.includes("/")){const[base,prefix]=cidr.split("/");const p=Number(prefix);
    if(isIPv4(base)&&p>=0&&p<=32){const mask=p===0?0:(0xFFFFFFFF<<(32-p))>>>0;const start=(ipcIpToNum(base)&mask)>>>0;const end=(start|(~mask>>>0))>>>0;const n=x=>[x>>>24,(x>>>16)&255,(x>>>8)&255,x&255].join(".");return n(start)+" - "+n(end)}}
  if(isIPv4(ip)){const o=ip.split(".");return o[0]+"."+o[1]+"."+o[2]+".0 - "+o[0]+"."+o[1]+"."+o[2]+".255"}
  return"—";
}
function ipcPrefixSize(cidr){
  if(!cidr||!cidr.includes("/"))return"";
  const p=Number(cidr.split("/")[1]);if(isNaN(p))return"";
  const bits=cidr.includes(":")?128:32;if(p<0||p>bits)return"";
  const exp=bits-p;
  if(exp>24)return "2^"+exp+L(" 个地址"," addresses");
  return Math.pow(2,exp).toLocaleString("en-US")+L(" 个地址"," addresses");
}
function ipcFmtDT(s){if(!s)return"";return String(s).replace("T"," ").slice(0,16)}
/* DNSBL 逐项：与 dnsbl 同三个名单，逐个给出命中 / 未命中 / 未测到 */
async function ipcDnsblDetail(ip){
  const lists=["zen.spamhaus.org","b.barracudacentral.org","bl.spamcop.net"];
  if(!isIPv4(ip))return lists.map(n=>({name:n,status:"na"}));
  const rev=ip.split(".").reverse().join(".");
  const rs=await settled(lists.map(l=>fetchJ("https://dns.google/resolve?name="+encodeURIComponent(rev+"."+l)+"&type=A",5000)));
  return lists.map((n,i)=>{
    const j=rs[i];
    if(!j)return{name:n,status:"na"};
    const ans=(j.Answer||[]).map(a=>a.data);
    if(ans.some(a=>/^127\.255\./.test(a)))return{name:n,status:"na"};
    return{name:n,status:ans.some(a=>/^127\.0\.0\./.test(a))?"hit":"clean"};
  });
}
/* 四大场景星级（与主页 applyType 同口径） */
function ipcScenes(cls,cc){
  const t=cls?cls.type:"business";
  const C=(cc||"").toUpperCase();
  const llmOk=Object.keys(window.IPC_LLM_LISTS).filter(n=>(window.IPC_LLM_LISTS[n]||[]).includes(C)).length;
  let tk,ec,sm;
  if(t==="residential"){tk=5;ec=5;sm=5}
  else if(t==="business"){tk=4;ec=5;sm=4}
  else{tk=2;ec=3;sm=2}
  const ai=llmOk>=4?(t==="hosting"?4:5):llmOk>=2?3:llmOk===1?2:1;
  if(C==="CN"||C==="HK")tk=1;
  if(C==="CN"){sm=1;if(ec>3)ec=3}
  let sc=[["TikTok",tk],[L("跨境电商","E-commerce"),ec],[L("社媒运营","Social media"),sm],[L("AI 应用","AI apps"),ai]];
  if(cls&&cls.vpn)sc=sc.map(s=>[s[0],Math.max(1,s[1]-1)]);
  return sc;
}
function ipcStarsHtml(n){let h="";for(let i=1;i<=5;i++)h+="<span class='"+(i<=n?"sc-star-on":"sc-star-off")+"'>★</span>";return h}
function ipcSuitTxt(n){
  const zh=["非常适合","适合","一般","不太适合","不适合"],en=["Excellent","Good","Fair","Poor","Bad"];
  return (curLang==="en"?en:zh)[n>=5?0:n===4?1:n===3?2:n===2?3:4];
}
function ipcSuitCls(n){return n>=4?"ok":n===3?"warn":"bad"}
/* 历史条目（路由历史 / WHOIS 历史共用，与主页 histItem 同构） */
function ipcHistItem(h){
  const meta=[];
  if(h.place)meta.push("<span>"+flagImg(h.cc||"")+" "+escHtml(h.place)+"</span>");
  if(h.first)meta.push("<span>"+L("首次出现","First seen")+"：<b>"+escHtml(h.first)+"</b></span>");
  if(h.last)meta.push("<span>"+L("最近活跃","Last seen")+"：<b>"+escHtml(h.last)+"</b></span>");
  if(h.extra)meta.push("<span>"+escHtml(h.extra)+"</span>");
  return "<div class='hist-item'><div class='hist-top'><span class='dot-on'></span>"+(h.ttl?"<span class='ttl'>"+escHtml(h.ttl)+"</span>":"")+"<span class='org'>"+escHtml(h.org||"")+"</span><span class='cidr'>"+escHtml(h.cidr||"")+"</span></div>"+(meta.length?"<div class='hist-meta'>"+meta.join("")+"</div>":"")+"</div>";
}
/* BGP 拓扑 SVG（与主页同构：Origins → 上游 → Peers 汇总） */
function ipcBgpSvg(o){
  const ups=(o.neighbours||[]).filter(n=>n.side==="left").slice(0,3);
  const downCount=(o.neighbours||[]).filter(n=>n.side==="right").length;
  const upBoxes=ups.map((n,i)=>{
    const y=20+i*56;
    return "<rect x='208' y='"+y+"' width='140' height='42' rx='8' fill='#f4f9fc' stroke='#b9d2e0'/><text x='278' y='"+(y+26)+"' text-anchor='middle' font-size='11.5' fill='#23272e'>"+escHtml(("AS"+n.asn+" "+(n.holder||"")).slice(0,24))+"</text><path d='M136 100 L208 "+(y+21)+"' stroke='#9db6c4' marker-end='url(#ipcAr)'/><path d='M348 "+(y+21)+" L408 92' stroke='#9db6c4' marker-end='url(#ipcAr)'/>";
  }).join("");
  return "<svg viewBox='0 0 560 200' role='img' aria-label='BGP'>"+
  "<defs><marker id='ipcAr' viewBox='0 0 10 10' refX='9' refY='5' markerWidth='6' markerHeight='6' orient='auto-start-reverse'><path d='M0 0L10 5L0 10z' fill='#9db6c4'/></marker></defs>"+
  "<rect x='8' y='66' width='128' height='66' rx='8' fill='#e9f9e4' stroke='#57b83e'/><text x='72' y='90' text-anchor='middle' font-size='12' fill='#2c7a1f' font-weight='700'>Origins</text><text x='72' y='108' text-anchor='middle' font-size='12' fill='#23272e' font-weight='600'>"+escHtml((o.asn||"AS—")+" "+((o.asnHolder||"").split(" ").slice(0,2).join(" ")))+"</text><text x='72' y='124' text-anchor='middle' font-size='10.5' fill='#6d7680'>"+escHtml(o.prefix||o.ip||"")+"</text>"+
  upBoxes+
  "<rect x='408' y='52' width='140' height='84' rx='8' fill='#eef4fb' stroke='#8fb8d8'/><text x='478' y='78' text-anchor='middle' font-size='12.5' fill='#1f5f8b' font-weight='700'>"+L("对等 / 下游","Peers")+"</text><text x='478' y='100' text-anchor='middle' font-size='11.5' fill='#3a3f47'>"+L("上游 ","Up ")+(o.neighbours||[]).filter(n=>n.side==="left").length+" · "+L("下游 ","Down ")+downCount+"</text><text x='478' y='118' text-anchor='middle' font-size='11' fill='#6d7680'>RIPEstat "+L("实时","live")+"</text>"+
  "</svg>";
}
