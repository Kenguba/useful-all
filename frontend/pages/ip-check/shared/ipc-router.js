"use strict";
/* ---------- SPA 路由（已迁移：claude / gpt / ip 试点 + geo / risk / scenarios / ai / env / map 批次 A + link / dns / webrtc / cloudflare / ping / status / whois / news / card 批次 B）：每页仍是完整独立的 HTML 文档，本文件只在已迁移页加载；
   拦截站内链接 → fetch 目标页 → 只替换 [data-view] 容器并顺序执行其内联脚本，不整页刷新，浏览器原生加载条不再出现。
   视图契约（迁移一页时照此办理）：
   ① 正文（页头 + main）包在 <div data-view="key"> 里；页脚与 toast 留在容器外；页的内联脚本照全站惯例放 body 末尾，路由换页时按文档顺序收集执行（head 内脚本不收集，共享 src 脚本与壳里已有的去重跳过）；
   ② 视图脚本必须可重复执行：顶层不留 const / let 声明（需声明就用 IIFE 包裹整段）；
   ③ 视图脚本第一步照旧调用 ipcChrome(key)，与整页加载走同一条路径——路由不代劳重建 chrome；
   ④ 卸载清理用 IPC.onUnmount(fn) 注册（换页时依次执行并清空）；在途异步回写用 IPC.viewSignal() 守卫：signal.aborted 为真即停手。
   历史分工（与弹窗栈的约定，全站只有这一套）：栈的 {ipcStack} 条目归栈管，视图的 {ipcView:key} 条目归本文件管；
   导航开始时若栈有待消费条目（history.state.ipcStack），先 stack.dismiss() 只关面板不清历史，换页成功后 replaceState 把该条目回收为新视图条目；
   于是后退顺序恒为「先关面板、再换视图」，不留空条目。popstate 时按 location 路径定视图（栈条目的 URL 恒等于其所属视图，关面板那次后退到这里必然同 key、无操作）。
   未迁移页（不在 SPA_KEYS、或目标文档没有 [data-view]）一律不拦截 / 回退整页跳转，行为与从前一致。 ---------- */
(function(){
  if(!window.IPC||!IPC.stack)return;
  const SPA_KEYS={claude:1,gpt:1,ip:1,geo:1,risk:1,scenarios:1,ai:1,env:1,map:1,link:1,dns:1,webrtc:1,cloudflare:1,ping:1,status:1,whois:1,news:1,card:1};
  const rootUrl=new URL(IPC_BASE,location.href);
  const v0=document.querySelector("[data-view]");
  if(!v0)return;
  let curKey=v0.getAttribute("data-view");
  try{history.replaceState({ipcView:curKey},"")}catch(e){}
  if("scrollRestoration" in history)history.scrollRestoration="manual";

  /* 卸载注册表 + 每视图一个 AbortController：换页时先跑清理回调，再 abort 旧 signal 并换新 */
  let unmounts=[],ctl=new AbortController();
  IPC.onUnmount=fn=>{if(typeof fn==="function")unmounts.push(fn)};
  IPC.viewSignal=()=>ctl.signal;
  function runUnmount(){
    const fns=unmounts;unmounts=[];
    fns.forEach(f=>{try{f()}catch(e){}});
    ctl.abort();ctl=new AbortController();
  }

  /* 模拟进度条（全站一份，样式随路由注入）：导航开始先等 120ms，未完成才显示（预取命中时不闪）；
     填充用 --ease-out 长过渡渐近爬向 88%，永不自行走完；换页完成快速补满 100% 再淡出，收尾比填充快；出错立即隐藏并回退整页跳转 */
  const prog=(function(){
    let el=null,fill=null,showTm=null,shown=false,gen=0;
    function ensure(){
      if(el)return;
      const st=document.createElement("style");
      st.textContent=".ipc-progress{position:fixed;top:0;left:0;right:0;height:2.5px;z-index:200;pointer-events:none;opacity:0;transition:opacity .15s var(--ease-out)}"
        +".ipc-progress.on{opacity:1}"
        +".ipc-progress i{display:block;height:100%;width:0;background:var(--theme-accent);border-radius:0 2px 2px 0}"
        +".ipc-progress i.fill{transition:width 6s cubic-bezier(.22,.9,.28,1)}"
        +".ipc-progress i.done{transition:width .18s var(--ease-out)}";
      document.head.appendChild(st);
      el=document.createElement("div");el.className="ipc-progress";el.setAttribute("aria-hidden","true");
      fill=document.createElement("i");el.appendChild(fill);document.body.appendChild(el);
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
  async function navigate(url,fromPop){
    const key=keyOf(url);
    if(!key||!SPA_KEYS[key]){location.href=url;return}
    const seq=++navSeq;
    if(fetchCtl)fetchCtl.abort();
    const stackEntry=!!(history.state&&history.state.ipcStack); /* 须在 dismiss 前读：dismiss 不动 history.state，但换页后即回收 */
    if(IPC.stack.top())IPC.stack.dismiss();
    prog.start();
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
    runUnmount();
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
    document.querySelector("[data-view]").replaceWith(imported);
    if(doc.title)document.title=doc.title;
    curKey=key;
    for(const sc of scripts){
      if(sc.src){
        const abs=new URL(sc.src,url).href;
        if([].some.call(document.scripts,s=>s.src===abs))continue; /* 共享脚本已在壳里，不重复加载 */
        await new Promise(res=>{
          const el=document.createElement("script");
          el.src=abs;el.onload=el.onerror=()=>res();
          document.body.appendChild(el);
        });
      }else{
        const el=document.createElement("script");
        el.textContent=sc.text;
        imported.appendChild(el); /* 插入即同步执行，与整页加载同序 */
      }
    }
    window.scrollTo(0,0);
    prog.finish();
  }

  /* 捕获阶段拦截：抢在面板自身的冒泡点击处理（stack.close）之前，栈条目才不会被它先行 history.back() 消费掉 */
  document.addEventListener("click",e=>{
    if(e.defaultPrevented||e.button!==0||e.metaKey||e.ctrlKey||e.shiftKey||e.altKey)return;
    const a=e.target&&e.target.closest?e.target.closest("a[href]"):null;
    if(!a||a.target==="_blank"||a.hasAttribute("download"))return;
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

  window.addEventListener("popstate",()=>{
    const key=keyOf(location.href);
    if(!key||key===curKey)return; /* 关面板的那次后退：栈已先处理，路径仍属当前视图，无操作 */
    if(!SPA_KEYS[key]){location.assign(location.href);return} /* 退到未迁移页的历史条目：整页加载过去 */
    navigate(location.href,true);
  });

  IPC.router={navigate:navigate};
})();
