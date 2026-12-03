"use strict";
/* ---------- SPA 路由（已迁移：claude / gpt / ip 试点 + geo / risk / scenarios / ai / env / map 批次 A + link / dns / webrtc / cloudflare / ping / status / whois / news / card 批次 B + 主页 home 收尾，全站 19 页）：每页仍是完整独立的 HTML 文档，本文件只在已迁移页加载；
   拦截站内链接 → fetch 目标页 → 只替换 [data-view] 容器并顺序执行其内联脚本，不整页刷新，浏览器原生加载条不再出现。
   视图契约（迁移一页时照此办理）：
   ① 正文（页头 + main）包在 <div data-view="key"> 里；页脚与 toast 留在容器外；页的内联脚本照全站惯例放 body 末尾，路由换页时按文档顺序收集执行（head 内脚本不收集，共享 src 脚本与壳里已有的去重跳过）；
   ② 视图脚本必须可重复执行：顶层不留 const / let 声明（需声明就用 IIFE 包裹整段）；
   ③ 视图脚本第一步照旧调用 ipcChrome(key)，与整页加载走同一条路径——路由不代劳重建 chrome（主页 chrome 在其视图内自带，不调 ipcChrome）；
   ④ 卸载清理用 IPC.onUnmount(fn) 注册（换页时依次执行并清空）；在途异步回写用 IPC.viewSignal() 守卫：signal.aborted 为真即停手；
   ⑤ 视图自有 head <style> 随视图走：进站给本页样式打当前视图标记，换页摘旧 adopt 新（只有主页有整页级 head 样式，子页恒无操作）；
   ⑥ 纯页内锚点（同路径同查询、只差 # 片段）不拦截，放行页面自己的点击处理（主页品牌 #ipCard、href="#" 的 IP 文本）。
   历史分工（与弹窗栈的约定，全站只有这一套）：栈的 {ipcStack} 条目归栈管，视图的 {ipcView:key} 条目归本文件管；
   导航开始时若栈有待消费条目（history.state.ipcStack），先 stack.dismiss() 只关面板不清历史，换页成功后 replaceState 把该条目回收为新视图条目；
   于是后退顺序恒为「先关面板、再换视图」，不留空条目。popstate 时按 location 路径定视图（栈条目的 URL 恒等于其所属视图，关面板那次后退到这里必然同 key、无操作）。
   未迁移页（不在 SPA_KEYS、或目标文档没有 [data-view]）一律不拦截 / 回退整页跳转，行为与从前一致。
   ⑦ 视图缓存（A 方案）：离开的视图连 DOM 与结果留存（上限 6 个，淘汰最旧）；切回时整块恢复、上次结果秒显，
   恢复不重跑脚本；页面可用 IPC.onRevisit(fn) 登记重测钩子，恢复后约 180ms 由路由调用（错峰，不抢首帧）；
   视图的 AbortController 随条目同寿命，被淘汰时才 abort，故页面捕获的 viewSignal 在缓存期内一直有效。 ---------- */
(function(){
  if(!window.IPC||!IPC.stack)return;
  const SPA_KEYS={home:1,claude:1,gpt:1,ip:1,geo:1,risk:1,scenarios:1,ai:1,env:1,map:1,link:1,dns:1,webrtc:1,cloudflare:1,ping:1,status:1,whois:1,news:1,card:1};
  const rootUrl=new URL(IPC_BASE,location.href);
  const v0=dq("[data-view]");
  if(!v0)return;
  let curKey=v0.getAttribute("data-view");
  try{history.replaceState({ipcView:curKey},"")}catch(e){}
  if("scrollRestoration" in history)history.scrollRestoration="manual";
  /* 已加载脚本清单在进站时定格、跨导航沿用（动态加载的随加随记）：pushState / popstate 一改文档基址，
     相对 src 的 .src 解析就随之变（主页 "shared/…" 在子页路径下会变成 /whois/shared/…），
     换页时现读现比必然误判未加载、重跑共享脚本（const IPC_BASE 撞名全盘报错）；子页 "../shared/…" 对基址不敏感，老路径从未踩中 */
  const loadedScripts=new Set([].map.call(document.scripts,s=>s.src));

  /* 视图自有 head <style> 随视图走（契约 ⑤）：进站先给本页样式打上当前视图的标记；
     换页时摘掉旧视图的、从目标文档 adopt 新视图的（已在场则跳过） */
  document.head.querySelectorAll("style").forEach(st=>st.setAttribute("data-ipc-vs",curKey));
  function adoptStyles(doc,key){
    document.head.querySelectorAll("style[data-ipc-vs]").forEach(st=>{if(st.getAttribute("data-ipc-vs")!==key)st.remove()});
    if(document.head.querySelector("style[data-ipc-vs='"+key+"']"))return;
    doc.head.querySelectorAll("style").forEach(st=>{
      const c=ce("style");c.textContent=st.textContent;c.setAttribute("data-ipc-vs",key);document.head.appendChild(c);
    });
  }

  /* 卸载注册表 + 每视图一个 AbortController：换页时先跑清理回调，再 abort 旧 signal 并换新 */
  let unmounts=[],ctl=new AbortController();
  IPC.onUnmount=fn=>{if(typeof fn==="function")unmounts.push(fn)};
  IPC.viewSignal=()=>ctl.signal;
  function runUnmount(){
    const fns=unmounts;unmounts=[];
    fns.forEach(f=>{try{f()}catch(e){}});
    ctl.abort();ctl=new AbortController();
  }

  /* 视图缓存：留存离开的视图（DOM、滚动、标题、样式、语言重渲染函数、控制器），切回整块恢复 */
  const cache=new Map(),revisitHooks={};
  IPC.onRevisit=fn=>{if(typeof fn==="function")(revisitHooks[curKey]=revisitHooks[curKey]||[]).push(fn)};
  let pillEl=null,pillTm=null;
  function pillShow(txt){
    if(!pillEl){
      const st=ce("style");
      st.textContent=".ipc-pill{position:fixed;top:12px;left:50%;transform:translateX(-50%) translateY(-6px);z-index:190;background:var(--cb);color:var(--tp);border:var(--bd);box-shadow:0 8px 24px rgba(15,23,42,.13);border-radius:999px;padding:7px 15px;font-size:12.5px;font-weight:600;opacity:0;pointer-events:none;transition:opacity .25s var(--ease-out),transform .25s var(--ease-out);white-space:nowrap}"
        +".ipc-pill.on{opacity:1;transform:translateX(-50%) translateY(0)}";
      document.head.appendChild(st);
      pillEl=ce("div");pillEl.className="ipc-pill";document.body.appendChild(pillEl);
    }
    pillEl.textContent=txt;pillEl.classList.add("on");
    clearTimeout(pillTm);pillTm=setTimeout(()=>pillEl.classList.remove("on"),2600);
  }
  function fmtT(ts){const d=new Date(ts);return ("0"+d.getHours()).slice(-2)+":"+("0"+d.getMinutes()).slice(-2)}
  function stashCurrent(){
    const node=dq("[data-view]");if(!node)return;
    const entry={node:node,scroll:window.scrollY,title:document.title,at:Date.now(),ctl:ctl,langFn:window.ipcLangRerender||null,styles:[]};
    document.head.querySelectorAll("style[data-ipc-vs='"+curKey+"']").forEach(st=>{st.remove();entry.styles.push(st)});
    const fns=unmounts;unmounts=[];
    fns.forEach(f=>{try{f()}catch(e){}});
    cache.set(curKey,entry);
    while(cache.size>6){
      const k0=cache.keys().next().value;
      if(k0===curKey)break;
      const e0=cache.get(k0);cache.delete(k0);
      if(e0&&e0.ctl)e0.ctl.abort();
    }
  }

  /* 模拟进度条（全站一份，样式随路由注入）：导航开始先等 120ms，未完成才显示（预取命中时不闪）；
     填充用 --ease-out 长过渡渐近爬向 88%，永不自行走完；换页完成快速补满 100% 再淡出，收尾比填充快；出错立即隐藏并回退整页跳转 */
  const prog=(function(){
    let el=null,fill=null,showTm=null,shown=false,gen=0;
    function ensure(){
      if(el)return;
      const st=ce("style");
      st.textContent=".ipc-progress{position:fixed;top:0;left:0;right:0;height:2.5px;z-index:200;pointer-events:none;opacity:0;transition:opacity .15s var(--ease-out)}"
        +".ipc-progress.on{opacity:1}"
        +".ipc-progress i{display:block;height:100%;width:0;background:var(--ta);border-radius:0 2px 2px 0}"
        +".ipc-progress i.fill{transition:width 6s cubic-bezier(.22,.9,.28,1)}"
        +".ipc-progress i.done{transition:width .18s var(--ease-out)}";
      document.head.appendChild(st);
      el=ce("div");el.className="ipc-progress";el.setAttribute("aria-hidden","true");
      fill=ce("i");el.appendChild(fill);document.body.appendChild(el);
    }
    function start(){
      ensure();gen++;clearTimeout(showTm);
      if(shown)return; /* 连续导航：保留当前进度，不重启动画 */
      fill.className="";fill.style.width="0";
      const g=gen;
      showTm=setTimeout(()=>{
        if(g!==gen)return;
        shown=true;el.classList.add("on");
        void fill.offsetWidth; /* 先落 0 宽再启过渡，填充从静止起步 */
        fill.className="fill";fill.style.width="88%";
      },120);
    }
    function finish(){
      clearTimeout(showTm);
      if(!shown)return;
      const g=gen;
      fill.className="done";fill.style.width="100%";
      setTimeout(()=>{if(g!==gen)return;el.classList.remove("on");
        setTimeout(()=>{if(g!==gen)return;shown=false;fill.className="";fill.style.width="0"},160);
      },200);
    }
    function fail(){
      clearTimeout(showTm);gen++;
      if(!shown)return;
      shown=false;el.classList.remove("on");fill.className="";fill.style.width="0";
    }
    return{start:start,finish:finish,fail:fail};
  })();

  function keyOf(url){
    let u;try{u=new URL(url,location.href)}catch(e){return null}
    if(u.origin!==location.origin)return null;
    if(u.pathname.indexOf(rootUrl.pathname)!==0)return null;
    return u.pathname.slice(rootUrl.pathname.length).split("/")[0]||"home";
  }

  let navSeq=0,fetchCtl=null;
  function restoreHit(key,url,fromPop,stackEntry){
    const hit=cache.get(key);
    stashCurrent();
    ctl=hit.ctl;
    hit.styles.forEach(st=>document.head.appendChild(st));
    if(!fromPop){
      try{
        if(stackEntry)history.replaceState({ipcView:key},"",url);
        else history.pushState({ipcView:key},"",url);
      }catch(e){}
    }
    dq("[data-view]").replaceWith(hit.node);
    if(hit.title)document.title=hit.title;
    window.ipcLangRerender=hit.langFn;
    curKey=key;
    window.scrollTo(0,hit.scroll||0);
    prog.finish();
    const hk=revisitHooks[key];
    pillShow((typeof L==="function"?L("上次结果 · ","Cached · "):"") + fmtT(hit.at) + (hk&&hk.length?(typeof L==="function"?L(" · 重新检测中"," · re-testing"):""):""));
    if(hk&&hk.length)setTimeout(()=>{hk.forEach(f=>{try{f()}catch(e){}})},180);
  }
  async function navigate(url,fromPop){
    url=new URL(url,location.href).href; /* 入口归一为绝对地址：页面可传相对路径（如主页 asnHead 的 "geo/"），后续 fetch / 历史 / 脚本解析都以此为准 */
    const key=keyOf(url);
    if(!key||!SPA_KEYS[key]){location.href=url;return}
    const seq=++navSeq;
    if(fetchCtl)fetchCtl.abort();
    const stackEntry=!!(history.state&&history.state.ipcStack); /* 须在 dismiss 前读：dismiss 不动 history.state，但换页后即回收 */
    if(IPC.stack.top())IPC.stack.dismiss();
    prog.start();
    if(key!==curKey&&cache.has(key)){restoreHit(key,url,fromPop,stackEntry);return}
    let doc,newView;
    try{
      fetchCtl=new AbortController();
      const r=await fetch(url,{signal:fetchCtl.signal});
      if(!r.ok)throw new Error("http "+r.status);
      doc=new DOMParser().parseFromString(await r.text(),"text/html");
      newView=doc.querySelector("[data-view]");
      if(!newView)throw new Error("no view");
    }catch(e){
      if(seq!==navSeq)return; /* 已被更新的导航接管，静默退出 */
      prog.fail();
      location.href=url; /* 回退整页跳转，与未迁移时一致 */
      return;
    }
    if(seq!==navSeq)return;
    stashCurrent();
    ctl=new AbortController();
    adoptStyles(doc,key);
    if(!fromPop){
      /* 先改历史再执行视图脚本：脚本读 location.search（如 ip 页 ?ip=）须已是目标 URL；栈条目在场时回收它而不是新推一条 */
      try{
        if(stackEntry)history.replaceState({ipcView:key},"",url);
        else history.pushState({ipcView:key},"",url);
      }catch(e){}
    }
    const scripts=[];
    doc.body.querySelectorAll("script").forEach(s=>{scripts.push({src:s.getAttribute("src"),text:s.textContent});s.remove()});
    const imported=document.importNode(newView,true);
    dq("[data-view]").replaceWith(imported);
    if(doc.title)document.title=doc.title;
    curKey=key;
    for(const sc of scripts){
      if(sc.src){
        const abs=new URL(sc.src,url).href;
        if(loadedScripts.has(abs))continue; /* 共享脚本已在壳里，不重复加载（比对用进站定格的清单，见上） */
        loadedScripts.add(abs);
        await new Promise(res=>{
          const el=ce("script");
          el.src=abs;el.onload=el.onerror=()=>res();
          document.body.appendChild(el);
        });
      }else{
        const el=ce("script");
        el.textContent=sc.text;
        imported.appendChild(el); /* 插入即同步执行，与整页加载同序 */
      }
    }
    window.scrollTo(0,0);
    prog.finish();
  }

  /* 捕获阶段拦截：抢在面板自身的冒泡点击处理（stack.close）之前，栈条目才不会被它先行 history.back() 消费掉 */
  ae(document,"click",e=>{
    if(e.defaultPrevented||e.button!==0||e.metaKey||e.ctrlKey||e.shiftKey||e.altKey)return;
    const a=e.target&&e.target.closest?e.target.closest("a[href]"):null;
    if(!a||a.target==="_blank"||a.hasAttribute("download"))return;
    const au=new URL(a.href),here0=new URL(location.href);
    if(au.pathname===here0.pathname&&au.search===here0.search&&(au.hash||(a.getAttribute("href")||"").indexOf("#")>=0))return; /* 纯页内锚点（契约 ⑥）：不是导航 */
    const key=keyOf(a.href);
    if(!key||!SPA_KEYS[key])return; /* 未迁移页不拦截，走整页跳转 */
    e.preventDefault();e.stopPropagation();
    const u=new URL(a.href),here=new URL(location.href);
    if(key===curKey&&u.pathname===here.pathname&&u.search===here.search){
      if(IPC.stack.top())IPC.stack.dismiss(); /* 点当前页的菜单项：只关面板 */
      return;
    }
    navigate(a.href,false);
  },true);

  ae(window,"popstate",()=>{
    const key=keyOf(location.href);
    if(!key||key===curKey)return; /* 关面板的那次后退：栈已先处理，路径仍属当前视图，无操作 */
    if(!SPA_KEYS[key]){location.assign(location.href);return} /* 退到未迁移页的历史条目：整页加载过去 */
    navigate(location.href,true);
  });

  IPC.router={navigate:navigate};
})();
