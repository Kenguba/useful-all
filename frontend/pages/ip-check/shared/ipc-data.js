"use strict";
/* ---------- 共享数据服务（全站一份）：注册表 + 缓存 + SWR + 在途合并 ----------
   数据获取一律复用 ipc-common.js 的现有探针（probeV4 / geoMulti / traceExit / dnsLeakProbe …），
   本文件只做缓存与调度，禁止在此重写任何探针逻辑。
   - define(id,{fetch,ttlMs,scope}) 注册数据集；fetch(param) 返回 Promise；scope 为字符串或 fn(param)->字符串
   - 缓存键 = scope + ":" + id + ":" + param，数据按出口口径分键（default / cloudflare / claude / gpt），不混存
   - get(id,param)：新鲜命中直接返回 {value,measuredAt,stale:false}；过期先返回旧值 {stale:true} 并后台静默刷新，
     刷新完成经 subscribe 通知；未命中才真测；同键并发共用一个在途请求
   - subscribe(id,param,cb[,signal])：值被（重新）测得时回调 cb(entry)；返回取消函数；
     传入视图的 viewSignal 时信号中止自动取消订阅，配合 IPC.onUnmount 用亦可，绝不向已卸载视图回写
   - invalidate(id?,param?)：不带参清全部；带 id 清该数据集（可再带 param 只清一条）
   - peek(id,param)：只读现有条目（不触发测量），无则 undefined */
window.IPCData=(function(){
  const defs={},cache={};
  function scopeOf(def,param){return typeof def.scope==="function"?def.scope(param):(def.scope||"default")}
  function keyOf(id,param){
    const def=defs[id];if(!def)return null;
    return scopeOf(def,param)+":"+id+":"+(param==null?"":String(param));
  }
  function notify(key,entry){
    const e=cache[key];if(!e)return;
    e.subs.forEach(cb=>{try{cb({value:entry.value,measuredAt:entry.measuredAt,stale:false})}catch(_){}});
  }
  function refresh(key,def,param){
    const e=cache[key];
    if(e&&e.promise)return e.promise;
    const ent=e||(cache[key]={value:undefined,measuredAt:0,promise:null,subs:new Set()});
    let p;
    try{p=Promise.resolve(def.fetch(param))}catch(err){p=Promise.reject(err)}
    ent.promise=p.then(v=>{
      if(cache[key]!==ent)return v; /* 期间被 invalidate 换掉：结果作废，不回写不通知 */
      ent.value=v;ent.measuredAt=Date.now();ent.promise=null;
      notify(key,ent);
      return v;
    },err=>{
      if(cache[key]===ent)ent.promise=null;
      throw err;
    });
    return ent.promise;
  }
  function define(id,def){if(id&&def&&typeof def.fetch==="function")defs[id]=def}
  function get(id,param){
    const def=defs[id];if(!def)return Promise.reject(new Error("IPCData: unknown dataset "+id));
    const key=keyOf(id,param),e=cache[key],now=Date.now();
    if(e&&e.measuredAt){
      if(now-e.measuredAt<(def.ttlMs||60000))return Promise.resolve({value:e.value,measuredAt:e.measuredAt,stale:false});
      refresh(key,def,param).catch(()=>{}); /* SWR：旧值先行，后台刷新后经订阅通知 */
      return Promise.resolve({value:e.value,measuredAt:e.measuredAt,stale:true});
    }
    return refresh(key,def,param).then(v=>{const e2=cache[key];return{value:v,measuredAt:(e2&&e2.value===v)?e2.measuredAt:Date.now(),stale:false}});
  }
  function peek(id,param){
    const key=keyOf(id,param);if(!key)return undefined;
    const e=cache[key];
    return e&&e.measuredAt?{value:e.value,measuredAt:e.measuredAt}:undefined;
  }
  function subscribe(id,param,cb,signal){
    if(typeof param==="function"){signal=cb;cb=param;param=undefined}
    const key=keyOf(id,param);
    if(!key||typeof cb!=="function")return function(){};
    const ent=cache[key]||(cache[key]={value:undefined,measuredAt:0,promise:null,subs:new Set()});
    if(signal&&signal.aborted)return function(){};
    ent.subs.add(cb);
    const off=function(){ent.subs.delete(cb)};
    if(signal)signal.addEventListener("abort",off,{once:true});
    return off;
  }
  function invalidate(id,param){
    if(!id){Object.keys(cache).forEach(k=>delete cache[k]);return}
    const key=keyOf(id,param);
    if(param!=null){if(key)delete cache[key];return}
    const suf=":"+id+":";
    Object.keys(cache).forEach(k=>{if(k.indexOf(suf)>0||k.endsWith(suf))delete cache[k]});
  }
  /* ---------- 核心数据集（探针全部来自 ipc-common.js） ---------- */
  define("exit-v4",{ttlMs:60000,scope:"default",fetch:()=>probeV4()});
  define("exit-v6",{ttlMs:60000,scope:"default",fetch:()=>probeV6()});
  define("exit-cn",{ttlMs:120000,scope:"default",fetch:()=>chinaExitV4()});
  define("own-exit",{ttlMs:60000,scope:"default",fetch:()=>ipcOwnExitIp()});
  define("trace",{ttlMs:60000,scope:function(host){return host==="claude.ai"?"claude":host==="chatgpt.com"?"gpt":(host&&host.indexOf("cloudflare")>=0)?"cloudflare":"default"},fetch:host=>traceExit(host)});
  define("geo",{ttlMs:300000,scope:"default",fetch:ip=>geoMulti(ip||undefined)});
  define("dnsbl",{ttlMs:300000,scope:"default",fetch:ip=>dnsbl(ip)});
  define("dnsbl-detail",{ttlMs:300000,scope:"default",fetch:ip=>ipcDnsblDetail(ip)});
  define("security",{ttlMs:300000,scope:"default",fetch:ip=>securitySignals(ip)});
  define("ptr",{ttlMs:300000,scope:"default",fetch:ip=>ptrOf(ip)});
  define("ripe",{ttlMs:300000,scope:"default",fetch:q=>{const a=String(q||"").split("|");return ripe(a[0],a[1],a[2]?Number(a[2]):undefined)}});
  define("dns-leak",{ttlMs:180000,scope:"default",fetch:ip=>dnsLeakProbe(ip||"")});
  define("webrtc",{ttlMs:120000,scope:"default",fetch:()=>webrtcProbe()});
  return{define:define,get:get,peek:peek,subscribe:subscribe,invalidate:invalidate};
})();
