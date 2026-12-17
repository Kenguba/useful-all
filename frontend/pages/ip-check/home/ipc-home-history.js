/* 首页查询历史写入块（Batch C 懒加载）：历史栏的读与渲染留在主脚本（首屏可见），本块只管写入路径——
   去重 / 置顶 / 截断 5 条 / localStorage 落盘，经 IPC.homeCtx 的 histGet/histSet 与主脚本共用同一份列表，
   写完由 histSet 触发主脚本 renderHistory 重渲染。主脚本 pushHistory 桩把待写条目排进 histPending，本块加载后 drain 清空；
   加载失败时条目留在队列里，下次写入或下次进站再试，历史栏既有内容不受影响。 */
(function(){
"use strict";
const C=window.IPC&&window.IPC.homeCtx;if(!C)return;
if(window.IPC.home_history&&window.IPC.home_history.view===C.vsig)return;
function applyPush(ip,cc){
  let list=C.histGet().slice();
  const prev=list.find(e=>e.ip===ip);
  list=list.filter(e=>e.ip!==ip);
  list.unshift({ip:ip,cc:cc||(prev?prev.cc:null)});
  if(list.length>5)list.length=5;
  try{localStorage.setItem(C.HKEY,JSON.stringify(list))}catch(e){}
  C.histSet(list);
}
window.IPC.home_history={view:C.vsig,api:{drain:function(){const q=C.histPending;while(q.length){const it=q.shift();if(it.ip)applyPush(it.ip,it.cc)}}}};
})();
