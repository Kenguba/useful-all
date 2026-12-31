/* shared source: ai application logic. Loaded by BOTH the standalone
 * page (frontend/pages/ai-shop/index.html) and the hub module
 * (frontend/hub/modules/ai) — one copy; hub integration hooks live in the
 * module plumbing, not here. */
(function(){try{var a=window.SiteCommon.readA();if(a&&a.l==='1'){document.getElementById('langText').textContent='English';document.title='AI SHOP · Price comparison & shop directory';document.getElementById('metaUpd').textContent='Updated';document.getElementById('metaItems').textContent='items';}}catch(e){}})();
;

const $=s=>document.querySelector(s);
const esc=s=>String(s??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const nmW=s=>{s=String(s??'');var i=s.indexOf(' — ');return i<0?esc(s):esc(s.slice(0,i+3))+'<span style="white-space:nowrap">'+esc(s.slice(i+3))+'</span>';};
const fmtN=p=>(Number.isInteger(p)?String(p):p.toFixed(2).replace(/0$/,''));
const fmtP=p=>'¥'+fmtN(p);

/* 传输优化数组化还原（2026-12-22）：board/shops v2 数组 -> 原对象，下游零改 */
const _GP={'16688':'https://www.16688.com.cn/goods/','wzyp':'https://wzyp.cn/item/','catfk':'https://catfk.com/item/','aicdks':'https://aicdks.com/product/','huabf':'https://sms.huabfoo.store/#'};
const _uu=k=>{const i=String(k).indexOf(':');const p=i>0&&_GP[String(k).slice(0,i)];return p?p+String(k).slice(i+1):k;};
function expandBoard(b){ if(!b||b.v!==2) return b; const S=b.shops||[],P=b.plats||[];
 b.groups=(b.groups||[]).map(g=>({id:g.id,name:g.name,items:(g.items||[]).map(r=>{const it={price:r[0],shop:S[r[1]],platform:P[r[2]],stock:r[3],title:r[4],url:_uu(r[5]),kind:r[6]||'',same_source:r[7]||1};
  if(r[9])it.minq=r[9]; const src=r[10]||[];
  if(src.length)it.sources=[{price:r[0],shop:it.shop,platform:it.platform,stock:src[0].length>5?src[0][5]:r[3],url:it.url}].concat(src.map(s=>({price:s[0],shop:S[s[1]],platform:P[s[2]],stock:s[3],url:_uu(s[4])})));
  if(r[8])it.pc=r[8]; return it;})}));
 delete b.shops; delete b.plats; delete b.v; return b; }
function expandShops(s){ if(!s||s.v!==2) return s; const P=s.plats||[];
 s.shops=(s.shops||[]).map(r=>({platform:P[r[0]][0],name:r[1],url:r.length>3?r[3]:(P[r[0]][1]+r[2]),code:r[2]}));
 delete s.plats; delete s.v; return s; }

let board=null, shops=null, shopFilter='全部', shopShown=300, shopListTotal=0, shopLoading=false;
let shopsFailed=false, shopsRetry=0, shopsLoading=false;
const SKEL_PC='<div class="pc-row" aria-hidden="true"><span class="skblock" style="width:84px;height:13px"></span><span class="skblock" style="width:48px;height:14px"></span><span class="skblock" style="width:58px;height:13px;margin-left:auto"></span></div><div class="pc-row" aria-hidden="true"><span class="skblock" style="width:84px;height:13px"></span><span class="skblock" style="width:48px;height:14px"></span><span class="skblock" style="width:58px;height:13px;margin-left:auto"></span></div><div class="pc-row" aria-hidden="true"><span class="skblock" style="width:84px;height:13px"></span><span class="skblock" style="width:48px;height:14px"></span><span class="skblock" style="width:58px;height:13px;margin-left:auto"></span></div><div class="pc-row" aria-hidden="true"><span class="skblock" style="width:84px;height:13px"></span><span class="skblock" style="width:48px;height:14px"></span><span class="skblock" style="width:58px;height:13px;margin-left:auto"></span></div><div class="pc-row" aria-hidden="true"><span class="skblock" style="width:84px;height:13px"></span><span class="skblock" style="width:48px;height:14px"></span><span class="skblock" style="width:58px;height:13px;margin-left:auto"></span></div>';
const SKEL_SHOPS='<div class="shop" aria-hidden="true"><div class="nm"><span class="skblock" style="width:150px;height:20px"></span></div><div class="pf"><span class="skblock" style="width:96px;height:15px"></span></div></div><div class="shop" aria-hidden="true"><div class="nm"><span class="skblock" style="width:190px;height:20px"></span></div><div class="pf"><span class="skblock" style="width:96px;height:15px"></span></div></div><div class="shop" aria-hidden="true"><div class="nm"><span class="skblock" style="width:120px;height:20px"></span></div><div class="pf"><span class="skblock" style="width:96px;height:15px"></span></div></div><div class="shop" aria-hidden="true"><div class="nm"><span class="skblock" style="width:210px;height:20px"></span></div><div class="pf"><span class="skblock" style="width:96px;height:15px"></span></div></div><div class="shop" aria-hidden="true"><div class="nm"><span class="skblock" style="width:140px;height:20px"></span></div><div class="pf"><span class="skblock" style="width:96px;height:15px"></span></div></div><div class="shop" aria-hidden="true"><div class="nm"><span class="skblock" style="width:175px;height:20px"></span></div><div class="pf"><span class="skblock" style="width:96px;height:15px"></span></div></div><div class="shop" aria-hidden="true"><div class="nm"><span class="skblock" style="width:110px;height:20px"></span></div><div class="pf"><span class="skblock" style="width:96px;height:15px"></span></div></div><div class="shop" aria-hidden="true"><div class="nm"><span class="skblock" style="width:200px;height:20px"></span></div><div class="pf"><span class="skblock" style="width:96px;height:15px"></span></div></div><div class="shop" aria-hidden="true"><div class="nm"><span class="skblock" style="width:160px;height:20px"></span></div><div class="pf"><span class="skblock" style="width:96px;height:15px"></span></div></div><div class="shop" aria-hidden="true"><div class="nm"><span class="skblock" style="width:125px;height:20px"></span></div><div class="pf"><span class="skblock" style="width:96px;height:15px"></span></div></div><div class="shop" aria-hidden="true"><div class="nm"><span class="skblock" style="width:185px;height:20px"></span></div><div class="pf"><span class="skblock" style="width:96px;height:15px"></span></div></div><div class="shop" aria-hidden="true"><div class="nm"><span class="skblock" style="width:145px;height:20px"></span></div><div class="pf"><span class="skblock" style="width:96px;height:15px"></span></div></div>';
const SKEL_CHIPS='<span class="platform-filter-chip" aria-hidden="true"><span class="skblock" style="width:66px;height:16px"></span></span><span class="platform-filter-chip" aria-hidden="true"><span class="skblock" style="width:104px;height:16px"></span></span><span class="platform-filter-chip" aria-hidden="true"><span class="skblock" style="width:78px;height:16px"></span></span><span class="platform-filter-chip" aria-hidden="true"><span class="skblock" style="width:58px;height:16px"></span></span>';
const SKEL_META='<span class="skblock" style="display:block;width:88%;height:15px"></span><span class="skblock" style="display:block;width:62%;height:15px;margin-top:6px"></span>';

function stockTxt(it){
  if(it.stock===null||it.stock===undefined||it.stock<0) return '有货';
  if(it.stock===0) return '库存 0';
  if(it.stock<=2) return '<span class="stk-urgent">只剩 '+it.stock+' 个</span>';
  if(it.stock===3) return '<span class="stk-low">库存 3</span>';
  return '库存 '+it.stock;
}
function norm(s){return String(s??'').toLowerCase().replace(/[^\p{L}\p{N}]/gu,'');}
function subseq(needle,hay){let i=0; for(const ch of hay){if(ch===needle[i]) i++; if(i===needle.length) return true;} return i===needle.length;}
function fuzzy(q){
  const texts=Array.prototype.slice.call(arguments,1).join(' ');
  const hay=norm(texts);
  const nq=norm(q);
  if(!nq) return true;
  if(hay.includes(nq)) return true;
  return q.toLowerCase().split(/\s+/).filter(Boolean).every(tok=>{const nt=norm(tok); return !nt||hay.includes(nt)||(nt.length>=3&&subseq(nt,hay));});
}
/* 链接粗匹配（ken 2026-11-05，2026-11-10 改走平台映射反向索引）：搜索框直接粘贴店铺/商品链接时，
   先按 maps 的 goods/shop 前缀反向匹配（revLookup，与变价弹窗 pcKeyOf 共用同一套，不许两套）提代码：
   店铺链接→店铺码、商品链接→商品 ID（多 goods 前缀平台取剩余段尾节），目录按店铺代码对、
   看板按商品链接对（含同源来源里的链接）；映射未加载或非平台链接时退回原有尾段提取 */
function linkCodeOf(q){
  q=String(q||'');
  const r=revLookup(q);
  if(r&&r.rest){
    let seg=r.rest;
    if(r.kind==='goods'&&pcPlat&&pcPlat[r.code]&&(pcPlat[r.code].goods||[]).length>1) seg=seg.split('/').pop();
    if(seg) return String(seg).toLowerCase();
  }
  const m=q.match(/shop\/([A-Za-z0-9_-]{3,})/i)||q.match(/goods\/(G\d+)/i)||q.match(/item\/([A-Za-z0-9_-]+)/i)||q.match(/product\/(\d+)/i);
  if(m) return m[1].toLowerCase();
  if(/:\/\//.test(q)||/\.(cn|com|xyz|top|shop|net)\//.test(q)){
    const seg=(q.split(/[?#]/)[0].split('/').filter(Boolean).pop()||'');
    if(/^[A-Za-z0-9_-]{4,}$/.test(seg)) return seg.toLowerCase();
  }
  return '';
}
function itemLinkHit(it,code){
  if(!code) return false;
  if(String(it.url||'').toLowerCase().indexOf(code)>=0) return true;
  const ss=it.sources||[];
  for(let i=0;i<ss.length;i++){ if(String(ss[i].url||'').toLowerCase().indexOf(code)>=0) return true; }
  return false;
}
function kindCls(k){
  if(k.includes('免绑卡')) return 'tag-teal';
  if(/质保|保首登|未接/.test(k)) return 'tag-green';
  if(/需绑卡|人机号|无质保|已接/.test(k)) return 'tag-amber';
  if(k.includes('代充')) return 'tag-purple';
  if(/成品号|Pro|Max/.test(k)) return 'tag-blue';
  return 'tag-gray';
}
const SWIPE_FAV_ICON='<svg viewBox="0 0 24 24" aria-hidden="true"><path d="m12 3 2.8 5.7 6.3.9-4.55 4.45 1.08 6.25L12 17.35l-5.63 2.95 1.08-6.25L2.9 9.6l6.3-.9L12 3Z"/></svg>';
const SWIPE_DEL_ICON='<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 7h16M9 7V4h6v3m3 0-.8 13H6.8L6 7M10 11v5m4-5v5"/></svg>';
const SWIPE_BAIT_ICON='<svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="9"/><line x1="6" y1="6" x2="18" y2="18"/></svg>';
function swipeBaitActions(){ try{ if(!localStorage.getItem('aishop.reviewkey')) return ''; }catch(e){ return ''; } return '<div class="swipe-actions-r"><button type="button" class="sw-bait" data-act="baitq" aria-label="引流">'+SWIPE_BAIT_ICON+'<span>引流</span></button></div>'; }
let selCats=new Set(), selFav=false;
let drag=null, pendingSwipeRender=false;
const FKEY='aishop.favs.v1', HKEY='aishop.hidden.v1';
function loadJSON(k,d){ try{ const v=JSON.parse(localStorage.getItem(k)); return v==null?d:v; }catch(e){ return d; } }
let favs=loadJSON(FKEY,[]); if(!Array.isArray(favs)) favs=[];
let favSet=new Set(favs.map(f=>f.url));
let hiddenSet=new Set(loadJSON(HKEY,[])); if(!hiddenSet||typeof hiddenSet.has!=='function') hiddenSet=new Set();
function saveFavs(){ try{ localStorage.setItem(FKEY,JSON.stringify(favs)); }catch(e){} }
function saveHidden(){ try{ localStorage.setItem(HKEY,JSON.stringify([...hiddenSet])); }catch(e){} }
const allSel=()=>!selFav&&selCats.size===0;
function itemShown(g,it){ if(hiddenSet.has(it.url)) return false; if(it.stock===null) return false; if(allSel()) return true; if(selCats.has(GCAT(g.id))) return true; if(selFav&&favSet.has(it.url)) return true; return false; }
function paintChips(){ document.querySelectorAll('#categoryBar .cat-chip').forEach(x=>{ const c=x.dataset.cat; if(c==='__bait'){ if(window.paintBaitChip)window.paintBaitChip(); return; } x.classList.toggle('active', c==='all'?allSel()&&!window.selBait:c==='__fav'?selFav:selCats.has(c)); if(c==='__fav') x.innerHTML='收藏 (<span class="chip-count">'+String(favs.length).padStart(2,'0')+'</span>)';x.classList.remove('chip-skel'); }); }
function findItem(url){ if(typeof board==='undefined'||!board||!board.groups) return null; for(const g of board.groups){ const it=g.items.find(x=>x.url===url); if(it) return {g,it}; } return null; }
function toggleFav(url,wrap){
  if(favSet.has(url)){ favs=favs.filter(f=>f.url!==url); favSet.delete(url); }
  else{ const f=findItem(url); favs.push(f?{url:f.it.url,title:f.it.title,price:f.it.price,shop:f.it.shop,platform:f.it.platform,kind:f.it.kind||'',minq:f.it.minq||0,stock:(f.it.stock==null?null:f.it.stock)}:{url:url,title:url,price:0,shop:'',platform:''}); favSet.add(url); }
  saveFavs(); paintChips();
  if(selFav||!wrap){ renderBoard(); return; }
  const on=favSet.has(url);
  const fb=wrap.querySelector('.sw-fav');
  if(fb){ fb.setAttribute('aria-label',on?'取消收藏':'收藏'); const sp=fb.querySelector('span'); if(sp)sp.textContent=on?'取消收藏':'收藏'; }
  const line=wrap.querySelector('.offer-badges-line');
  if(line){ const pill=line.querySelector('.tag-fav');
    if(on&&!pill){ const s=document.createElement('span'); s.className='attr-pill-tag tag-fav'; s.textContent='★ 已收藏'; line.insertBefore(s,line.firstChild); }
    if(!on&&pill) pill.remove();
  }
}
const userOpen=new Set();
let seenLeader=null;
let pinnedLeaderGroup=null;
let leaderNavCommit=0;
/* Allow the confirmed click's highlight to paint before creating a history entry.
   Touch press alone never selects a card. */
function afterLeaderPaint(fn){
  requestAnimationFrame(()=>requestAnimationFrame(fn));
}
/* 仅在本次页面生命周期内有效：刷新后不恢复旧标记 */
const leaderNavSession=Math.random().toString(36).slice(2);
try{
  history.scrollRestoration='manual';
  history.replaceState({leaderNavSession,y:window.scrollY},'',location.href);
}catch(e){}
function saveLeaderPosition(){
  const st=history.state, y=window.scrollY;
  if(!st||st.leaderNavSession!==leaderNavSession||st.y===y)return;
  try{history.replaceState({...st,y},'',location.href);}catch(e){}
}
/* 历史只记录滚动位置；最后点击的卡片只由用户点击改变，不在 popstate 恢复 */
function paintLeader(gid){
  document.querySelectorAll('.leader').forEach(x=>x.classList.toggle('seen',x.dataset.gid===gid));
}
function markLeader(gid){
  seenLeader=gid;
  paintLeader(gid);
}
/* A clicked card must expand to its final size before any scrolling begins. */
function revealGroupForJump(grp){
  grp.classList.add('jump-open','open');
  userOpen.add(grp.id);
  const tr=grp.querySelector('[data-gtoggle]');
  if(tr)tr.setAttribute('aria-expanded','true');
}
const GCAT=id=>id.indexOf('gpt-')===0?'GPT':id.indexOf('ag-')===0?'Antigravity':id.indexOf('codex-')===0?'Codex':id.indexOf('grok-')===0?'Grok':id.indexOf('muse')===0?'Muse':id.indexOf('vcc')===0?'VCC':'Claude';
const _OPENAI_SVG='<svg viewBox="0 0 36 36" fill="none" aria-hidden="true"><g transform="translate(7.5, 7.5) scale(0.875)"><path fill="currentColor" fill-rule="evenodd" d="M9.205 8.658v-2.26c0-.19.072-.333.238-.428l4.543-2.616c.619-.357 1.356-.523 2.117-.523 2.854 0 4.662 2.212 4.662 4.566 0 .167 0 .357-.024.547l-4.71-2.759a.797.797 0 00-.856 0l-5.97 3.473zm10.609 8.8V12.06c0-.333-.143-.57-.429-.737l-5.97-3.473 1.95-1.118a.433.433 0 01.476 0l4.543 2.617c1.309.76 2.189 2.378 2.189 3.948 0 1.808-1.07 3.473-2.76 4.163zM7.802 12.703l-1.95-1.142c-.167-.095-.239-.238-.239-.428V5.899c0-2.545 1.95-4.472 4.591-4.472 1 0 1.927.333 2.712.928L8.23 5.067c-.285.166-.428.404-.428.737v6.898zM12 15.128l-2.795-1.57v-3.33L12 8.658l2.795 1.57v3.33L12 15.128zm1.796 7.23c-1 0-1.927-.332-2.712-.927l4.686-2.712c.285-.166.428-.404.428-.737v-6.898l1.974 1.142c.167.095.238.238.238.428v5.233c0 2.545-1.974 4.472-4.614 4.472zm-5.637-5.303l-4.544-2.617c-1.308-.761-2.188-2.378-2.188-3.948A4.482 4.482 0 014.21 6.327v5.423c0 .333.143.571.428.738l5.947 3.449-1.95 1.118a.432.432 0 01-.476 0zm-.262 3.9c-2.688 0-4.662-2.021-4.662-4.519 0-.19.024-.38.047-.57l4.686 2.71c.286.167.571.167.856 0l5.97-3.448v2.26c0 .19-.07.333-.237.428l-4.543 2.616c-.619.357-1.356.523-2.117.523zm5.899 2.83a5.947 5.947 0 005.827-4.756C22.287 18.339 24 15.84 24 13.296c0-1.665-.713-3.282-1.998-4.448.119-.5.19-.999.19-1.498 0-3.401-2.759-5.947-5.946-5.947-.642 0-1.26.095-1.88.31A5.962 5.962 0 0010.205 0a5.947 5.947 0 00-5.827 4.757C1.713 5.447 0 7.945 0 10.49c0 1.666.713 3.283 1.998 4.448-.119.5-.19 1-.19 1.499 0 3.401 2.759 5.946 5.946 5.946.642 0 1.26-.095 1.88-.309a5.96 5.96 0 004.162 1.713z"></path></g></svg>';
const _GEM_SVG='<svg class="ic-gem" viewBox="0 0 36 36" fill="none" aria-hidden="true"><g transform="translate(8.5, 8.5) scale(0.7917)"><path fill="currentColor" d="M11.04 19.32Q12 21.51 12 24q0-2.49.93-4.68.96-2.19 2.58-3.81t3.81-2.55Q21.51 12 24 12q-2.49 0-4.68-.93a12.3 12.3 0 0 1-3.81-2.58 12.3 12.3 0 0 1-2.58-3.81Q12 2.49 12 0q0 2.49-.96 4.68-.93 2.19-2.55 3.81a12.3 12.3 0 0 1-3.81 2.58Q2.49 12 0 12q2.49 0 4.68.96 2.19.93 3.81 2.55t2.55 3.81"></path></g></svg>';
const GICON={'vcc':'<svg viewBox="0 0 36 36" fill="none" aria-hidden="true"><g transform="translate(7.5, 7.5) scale(0.875)"><path fill="currentColor" fill-rule="evenodd" d="M4 3h16a2 2 0 012 2v14a2 2 0 01-2 2H4a2 2 0 01-2-2V5a2 2 0 012-2zm0 2v14h16V5H4z"/><path fill="currentColor" d="M2 8h20v3H2z"/><path fill="currentColor" d="M5 14h5v3H5z"/></g></svg>','muse':'<svg viewBox="0 0 36 36" fill="none" aria-hidden="true"><g transform="translate(7.5, 7.5) scale(0.875)"><path fill="currentColor" d="M12 1.5l2.1 8.4 8.4 2.1-8.4 2.1L12 22.5l-2.1-8.4L1.5 12l8.4-2.1L12 1.5z"/></g></svg>','gpt-unbound':_OPENAI_SVG,'gpt-bound':_OPENAI_SVG,'gpt-weekly':_OPENAI_SVG,'ag-cheapest':_GEM_SVG,'ag-verified':_GEM_SVG,'codex-sms':_OPENAI_SVG,'grok-heavy':'<svg class="ic-grok" viewBox="0 0 36 36" fill="none" aria-hidden="true"><g transform="translate(8, 8) scale(0.8333)"><path fill="currentColor" fill-rule="evenodd" d="M9.27 15.29l7.978-5.897c.391-.29.95-.177 1.137.272.98 2.369.542 5.215-1.41 7.169-1.951 1.954-4.667 2.382-7.149 1.406l-2.711 1.257c3.889 2.661 8.611 2.003 11.562-.953 2.341-2.344 3.066-5.539 2.388-8.42l.006.007c-.983-4.232.242-5.924 2.75-9.383.06-.082.12-.164.179-.248l-3.301 3.305v-.01L9.267 15.292M7.623 16.723c-2.792-2.67-2.31-6.801.071-9.184 1.761-1.763 4.647-2.483 7.166-1.425l2.705-1.25a7.808 7.808 0 00-1.829-1A8.975 8.975 0 005.984 5.83c-2.533 2.536-3.33 6.436-1.962 9.764 1.022 2.487-.653 4.246-2.34 6.022-.599.63-1.199 1.259-1.682 1.925l7.62-6.815"></path></g></svg>','claude':'<svg viewBox="0 0 36 36" fill="none" aria-hidden="true"><g transform="translate(8, 8) scale(0.8333)"><path fill="currentColor" d="m4.7144 15.9555 4.7174-2.6471.079-.2307-.079-.1275h-.2307l-.7893-.0486-2.6956-.0729-2.3375-.0971-2.2646-.1214-.5707-.1215-.5343-.7042.0546-.3522.4797-.3218.686.0608 1.5179.1032 2.2767.1578 1.6514.0972 2.4468.255h.3886l.0546-.1579-.1336-.0971-.1032-.0972L6.973 9.8356l-2.55-1.6879-1.3356-.9714-.7225-.4918-.3643-.4614-.1578-1.0078.6557-.7225.8803.0607.2246.0607.8925.686 1.9064 1.4754 2.4893 1.8336.3643.3035.1457-.1032.0182-.0728-.164-.2733-1.3539-2.4467-1.445-2.4893-.6435-1.032-.17-.6194c-.0607-.255-.1032-.4674-.1032-.7285L6.287.1335 6.6997 0l.9957.1336.419.3642.6192 1.4147 1.0018 2.2282 1.5543 3.0296.4553.8985.2429.8318.091.255h.1579v-.1457l.1275-1.706.2368-2.0947.2307-2.6957.0789-.7589.3764-.9107.7468-.4918.5828.2793.4797.686-.0668.4433-.2853 1.8517-.5586 2.9021-.3643 1.9429h.2125l.2429-.2429.9835-1.3053 1.6514-2.0643.7286-.8196.85-.9046.5464-.4311h1.0321l.759 1.1293-.34 1.1657-1.0625 1.3478-.8804 1.1414-1.2628 1.7-.7893 1.36.0729.1093.1882-.0183 2.8535-.607 1.5421-.2794 1.8396-.3157.8318.3886.091.3946-.3278.8075-1.967.4857-2.3072.4614-3.4364.8136-.0425.0304.0486.0607 1.5482.1457.6618.0364h1.621l3.0175.2247.7892.522.4736.6376-.079.4857-1.2142.6193-1.6393-.3886-3.825-.9107-1.3113-.3279h-.1822v.1093l1.0929 1.0686 2.0035 1.8092 2.5075 2.3314.1275.5768-.3218.4554-.34-.0486-2.2039-1.6575-.85-.7468-1.9246-1.621h-.1275v.17l.4432.6496 2.3436 3.5214.1214 1.0807-.17.3521-.6071.2125-.6679-.1214-1.3721-1.9246L14.38 17.959l-1.1414-1.9428-.1397.079-.674 7.2552-.3156.3703-.7286.2793-.6071-.4614-.3218-.7468.3218-1.4753.3886-1.9246.3157-1.53.2853-1.9004.17-.6314-.0121-.0425-.1397.0182-1.4328 1.9672-2.1796 2.9446-1.7243 1.8456-.4128.164-.7164-.3704.0667-.6618.4008-.5889 2.386-3.0357 1.4389-1.882.929-1.0868-.0062-.1579h-.0546l-6.3385 4.1164-1.1293.1457-.4857-.4554.0608-.7467.2307-.2429 1.9064-1.3114Z"></path></g></svg>'};
function renderBoard(){if(drag){pendingSwipeRender=true;return;}
  if(window.selBait&&window.renderBaitView&&!$('#q').value.trim()&&$('#viewShops').classList.contains('hide')){ window.renderBaitView(); return; }
  const keepOpenW=document.querySelector('#groups .swipe[data-open="1"]'); const keepOpenUrl=keepOpenW?keepOpenW.dataset.surl:null;
  const q=$('#q').value.trim(); const lk=linkCodeOf(q);
  const searching=!!q;
  const inShops=!$('#viewShops').classList.contains('hide');
  const vis=(searching||inShops)?'none':'';
  $('#leaders').style.display=vis;
  $('#categoryBar').style.display=vis;
  $('#featuredHint').style.display=vis;
  const sm=(q&&shops)?shops.shops.filter(s=>fuzzy(q,s.name,s.platform,s.code)||(lk&&String(s.code||'').toLowerCase().indexOf(lk)>=0)):[];
  $('#shopMatches').innerHTML=!q?'':!shops?(shopsFailed?'<div class="site-list-group open"><div class="match-head"><div class="site-list-name">店铺目录加载失败</div></div><p class="sub" style="padding:0 15px 10px">目录数据没拉下来，检查网络后刷新页面再搜</p></div>':'<div class="site-list-group open"><div class="match-head"><div class="site-list-name">店铺目录加载中…</div></div><p class="sub" style="padding:0 15px 10px">目录数据加载完会自动刷新这里的结果</p></div>'):'<div class="site-list-group open"><div class="match-head"><div class="site-list-name">店铺目录匹配 '+sm.length+' 家</div></div><div class="match-note">报价单只收录每组最低 30 条，不在其中的店只在这里和店铺目录出现</div>'+
    (sm.length?sm.slice(0,20).map(s=>'<div class="real-offer-row"><div class="offer-col-mid"><div class="offer-item-title">'+(s.url?'<a href="'+esc(s.url)+'" target="_blank" rel="noopener">'+esc(s.name)+' ↗</a>':esc(s.name))+'</div><div class="offer-shop-line"><span class="offer-shop-title">'+esc(s.platform)+(s.code?' · '+esc(s.code):'')+'</span></div></div></div>').join(''):'<p class="sub" style="padding:0 15px 10px">目录 '+(shops&&shops.shops?shops.shops.length:'')+' 家里也没有匹配，去「店铺目录」换个关键词再试</p>')+
    (sm.length>20?'<p class="sub" style="padding:0 15px">只显示前 20 家</p>':'')+'<p><button class="more" id="gotoShops">在店铺目录查看全部 '+sm.length+' 家匹配 →</button></p></div>';
  $('#leaders').innerHTML=board.groups.map(g=>{
    const it=g.items.find(x=>itemShown(g,x));
    if(!it) return '';
    return '<div class="product-card leader'+(seenLeader===g.id?' seen':'')+'" data-gid="'+esc(g.id)+'"><div class="card-top"><div class="product-name">'+esc(g.name)+'</div>'+(it&&it.kind?'<span class="product-tag">'+esc(it.kind)+'</span>':'')+'</div><div class="card-bottom">'+(it?'<span class="product-price"><span class="currency">¥</span>'+fmtN(it.price)+'</span><span class="shop-name s">'+esc(it.shop)+'</span>':'<span class="product-price">—</span>')+'</div></div>';
  }).join('');
  fitLeaderShops();
  let favExtraHtml='';
  if(selFav&&!searching){
    const onBoard=new Set(); board.groups.forEach(g=>g.items.forEach(it=>onBoard.add(it.url)));
    const ex=favs.filter(f=>!onBoard.has(f.url)&&!hiddenSet.has(f.url));
    if(ex.length){
      const erows=ex.map(f=>{
        const it={url:f.url,title:f.title,price:f.price,shop:f.shop,platform:f.platform,kind:f.kind||'',minq:f.minq||0,stock:(f.stock==null?null:f.stock)};
        const tagrow='<span class="attr-pill-tag tag-fav">★ 已收藏</span>'+(it.kind?'<span class="attr-pill-tag '+kindCls(it.kind)+'">'+esc(it.kind)+'</span>':'')+(it.minq?'<span class="attr-pill-tag tag-amber">'+it.minq+' 个起购</span>':'');
        return '<div class="swipe" data-surl="'+esc(it.url)+'"><div class="swipe-actions"><button type="button" class="sw-fav" data-act="fav" aria-label="取消收藏">'+SWIPE_FAV_ICON+'<span>取消收藏</span></button><button type="button" class="sw-del" data-act="del" aria-label="删除">'+SWIPE_DEL_ICON+'<span>删除</span></button></div>'+swipeBaitActions()+'<div class="real-offer-row"><div class="offer-col-left"><span class="offer-price-val">'+fmtP(it.price)+'</span><span class="platform-source-badge">'+esc(it.platform)+'</span></div><div class="offer-col-mid"><div class="offer-item-title"><a href="'+esc(it.url)+'" target="_blank" rel="noopener">'+esc(it.title)+'</a></div><div class="offer-badges-line">'+tagrow+'</div><div class="shoprow"><span class="shopname">'+esc(it.shop)+'</span><span class="stk">'+stockTxt(it)+'</span></div></div></div></div>';
      }).join('');
      favExtraHtml='<div class="site-list-group open" id="grp-favs"><button class="site-list-trigger" type="button" data-gtoggle aria-expanded="true"><span class="site-list-brand-icon">★</span><span class="site-list-main"><span class="site-list-name">收藏</span><span class="site-list-detail" style="display:block">已收藏 '+ex.length+' 条（已下榜，价格为收藏时快照）</span></span><span class="site-list-arrow"><svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><polyline points="6 9 12 15 18 9"></polyline></svg></span></button><div class="site-list-collapsible"><div class="site-list-inner"><div class="site-list-offers">'+erows+'</div></div></div></div>';
    }
  }
  let shownGroups=0, shownItems=0;
  $('#groups').innerHTML=favExtraHtml+board.groups.map((g,gi)=>{
    let shown=0; let firstShown=null;
    const rows=g.items.map((it,ii)=>{
        if(hiddenSet.has(it.url)) return '';
        if(q&&!fuzzy(q,it.title,it.shop,it.platform)&&!itemLinkHit(it,lk)) return '';
        if(!q&&!itemShown(g,it)) return '';
        shown++; if(!firstShown) firstShown=it;
        const tagrow=(favSet.has(it.url)?'<span class="attr-pill-tag tag-fav">★ 已收藏</span>':'')+(it.stock===0?'<span class="attr-pill-tag tag-sold">已售罄</span>':'')+(it.kind?'<span class="attr-pill-tag '+kindCls(it.kind)+'">'+esc(it.kind)+'</span>':'')+(it.minq?'<span class="attr-pill-tag tag-amber">'+it.minq+' 个起购</span>':'')+(it.same_source>1?'<button type="button" class="same-source-btn" data-src="'+gi+':'+ii+'" aria-haspopup="dialog">同源商铺 '+it.same_source+' 家 ›</button>':'')+(it.pc?'<button type="button" class="attr-pill-tag tag-pc" data-pc="'+gi+':'+ii+'">价格变动 ›</button>':'');
        return '<div class="swipe" data-surl="'+esc(it.url)+'"><div class="swipe-actions"><button type="button" class="sw-fav" data-act="fav" aria-label="'+(favSet.has(it.url)?'取消收藏':'收藏')+'">'+SWIPE_FAV_ICON+'<span>'+(favSet.has(it.url)?'取消收藏':'收藏')+'</span></button><button type="button" class="sw-del" data-act="del" aria-label="删除">'+SWIPE_DEL_ICON+'<span>删除</span></button></div>'+swipeBaitActions()+'<div class="real-offer-row" id="it-'+esc(g.id)+'-'+ii+'"><div class="offer-col-left"><span class="offer-price-val">'+fmtP(it.price)+'</span><span class="platform-source-badge">'+esc(it.platform)+'</span></div><div class="offer-col-mid"><div class="offer-item-title"><a data-anchor="it-'+esc(g.id)+'-'+ii+'" href="'+esc(it.url)+'" target="_blank" rel="noopener">'+esc(it.title)+'</a></div>'+(tagrow?'<div class="offer-badges-line">'+tagrow+'</div>':'')+'<div class="shoprow"><span class="shopname">'+esc(it.shop)+'</span><span class="stk">'+stockTxt(it)+'</span></div></div></div></div>';
      }).join('');
    if(!shown) return '';
    shownGroups++; shownItems+=shown;
    const first=firstShown; const open=searching||userOpen.has('grp-'+g.id);
    return '<div class="site-list-group'+(open?' open':'')+'" id="grp-'+esc(g.id)+'"><button class="site-list-trigger" type="button" data-gtoggle aria-expanded="'+open+'"><span class="site-list-brand-icon">'+(GICON[g.id]||'✦')+'</span><span class="site-list-main"><span class="site-list-name">'+nmW(g.name)+'</span><span class="site-list-detail" style="display:block">有货最低 '+shown+' 条'+(shown<30?'<span style="white-space:nowrap">（不足 30 条，如实显示）</span>':'')+'</span></span>'+(first?'<span class="site-list-minimum"><small>有货最低</small><strong>'+fmtP(first.price)+'</strong></span>':'')+'<span class="site-list-arrow"><svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><polyline points="6 9 12 15 18 9"></polyline></svg></span></button><div class="site-list-collapsible"><div class="site-list-inner"><div class="site-list-offers">'+rows+'</div></div></div></div>';
  }).join('')||'<p class="sub">'+(q?'没有匹配的报价。报价单只收录每组最低 30 条，找某家店请切到「店铺目录」搜。':'没有匹配的报价。')+'</p>';
  const lt=$('#listTitle'); if(lt) lt.textContent=searching?'搜索结果':'10 大分组 · 真实报价明细';
  const lc=$('#listCount'); if(lc&&$('#viewShops').classList.contains('hide')&&!window.selBait) lc.textContent=shownGroups+' 组 · '+shownItems+' 条报价';
  if(keepOpenUrl) window.dispatchEvent(new CustomEvent('aishop:openrestore',{detail:keepOpenUrl}));
  /* The API can rerender the group list after a click; re-anchor only while the
     visitor has not started a new manual gesture or history navigation. */
  if(pinnedLeaderGroup){
    const pinned=document.getElementById(pinnedLeaderGroup);
    if(pinned){
      revealGroupForJump(pinned);
      pinned.scrollIntoView({behavior:'instant',block:'start'});
    }else pinnedLeaderGroup=null;
  }
  document.querySelectorAll('.leader').forEach(el=>{
    // 仅在 click 确认后选中；触摸按住或滑过卡片时不显示顶部标记线。
    el.addEventListener('click',()=>{
      const gid=el.dataset.gid;
      const t=document.getElementById('grp-'+gid);
      if(!t) return;
      markLeader(gid);
      const nav=++leaderNavCommit;
      afterLeaderPaint(()=>{
        if(nav!==leaderNavCommit)return;
        const target=document.getElementById('grp-'+gid);
        if(!target)return;
        saveLeaderPosition();
        try{ history.pushState({leaderNavSession,y:window.scrollY},'','#grp-'+gid); }catch(e){}
        pinnedLeaderGroup=target.id;
        revealGroupForJump(target);
        target.scrollIntoView({behavior:'smooth',block:'start'});
      });
    });
  });
  document.querySelectorAll('[data-gtoggle]').forEach(btn=>{
    btn.addEventListener('click',()=>{
      const grp=btn.closest('.site-list-group');
      grp.classList.remove('jump-open');
      if(pinnedLeaderGroup===grp.id)pinnedLeaderGroup=null;
      const open=grp.classList.toggle('open');
      if(open)userOpen.add(grp.id); else userOpen.delete(grp.id);
      btn.setAttribute('aria-expanded',String(open));
    });
  });
  const go=$('#gotoShops');
  if(go) go.onclick=()=>{ shopShown=300; switchTab(true); renderShops(); };
}
function shopRowHtml(s){
  return '<div class="shop"><div class="nm">'+(s.url?'<a href="'+esc(s.url)+'" target="_blank" rel="noopener">'+esc(s.name)+' ↗</a>':esc(s.name))+'</div>'+(s.url?'':'<span class="only">仅店名</span>')+'<div class="pf">'+esc(s.platform)+(s.code?' · '+esc(s.code):'')+'</div></div>';
}
let _lastShopKey='';
function renderShops(appendFrom){
  if(!shops){$('#shopList').innerHTML=SKEL_SHOPS;const _c=$('#chips');if(_c&&!_c.children.length)_c.innerHTML=SKEL_CHIPS;const _mt=$('#shopMeta');if(_mt&&!_mt.textContent.trim())_mt.innerHTML=SKEL_META;_lastShopKey='';return;}
  const q=$('#q').value.trim().toLowerCase(); const lk=linkCodeOf(q);
  const key=shopFilter+'|'+q+'|'+(shops.updated_at||'');
  const list=shops.shops.filter(s=>(shopFilter==='全部'||s.platform===shopFilter)&&(!q||fuzzy(q,s.name,s.platform,s.code)||(lk&&String(s.code||'').toLowerCase().indexOf(lk)>=0)));
  $('#shopMeta').textContent='共 '+list.length+' 家（目录快照 '+shops.updated_at+' · 同店多平台/多代码分别列）';
  shopListTotal=list.length;
  const el=$('#shopList');
  if(appendFrom>0&&key===_lastShopKey&&el.children.length>=appendFrom){
    el.insertAdjacentHTML('beforeend', list.slice(appendFrom,shopShown).map(shopRowHtml).join(''));
  }else{
    _lastShopKey=key;
    el.innerHTML=list.slice(0,shopShown).map(shopRowHtml).join('');
  }
}
function switchTab(shopsView){
  window.selBait=false; if(window.baitExit)window.baitExit();
  $('#q').placeholder=shopsView?(window.__lang==='en'?'Search shop names, e.g. 985ai':'搜店名，如 985ai'):(window.__lang==='en'?'Search products or shops, e.g. xai supermarket':'搜商品或店名，如 xai 超市');
  const tabs=$('#geminiTabs');
  tabs.setAttribute('data-active',shopsView?'shop':'quote');
  $('#tabBoard').classList.toggle('active',!shopsView);
  $('#tabShops').classList.toggle('active',shopsView);
  $('#viewBoard').classList.toggle('hide',shopsView);
  $('#viewShops').classList.toggle('hide',!shopsView);
  const vis=shopsView||$('#q').value.trim()?'none':'';
  $('#categoryBar').style.display=vis;
  $('#leaders').style.display=vis;
  $('#featuredHint').style.display=vis;
  document.querySelector('.site-list-topline').style.display=shopsView?'none':'';
  $('#listSub').style.display=shopsView?'none':'';
  if(!shopsView){
    if($('#q').value.trim()) renderBoard();
    else if(board) $('#listCount').textContent=board.groups.length+' 组 · '+board.groups.reduce((a,g)=>a+g.items.length,0)+' 条报价';
  }
  if(window.__applyTabTheme)window.__applyTabTheme(shopsView);
  if(shopsView){ loadShops(); renderShops(); }
  if(!shopsView)fitLeaderShops();
}
/* 总览卡店名：先自动缩小字号尽量显全（11→9px，0.5 步进），缩到最小仍放不下才加渐隐 */
function fitLeaderShops(){
  const els=[...document.querySelectorAll('.product-card .shop-name')];
  const resets=[];
  for(const el of els){ el.classList.remove('fade'); el.style.fontSize=''; }
  for(const el of els){
    const cw=el.clientWidth, sw=el.scrollWidth;
    if(cw>0&&sw>cw){
      const est=Math.max(9,Math.min(11,Math.floor((11.5*cw/sw)*2)/2));
      resets.push({el,est});
    }
  }
  for(const r of resets) r.el.style.fontSize=r.est+'px';
  for(const r of resets){
    if(r.el.clientWidth>0&&r.el.scrollWidth>r.el.clientWidth){
      if(r.est>9){
        const next=Math.max(9,r.est-0.5);
        r.el.style.fontSize=next+'px';
        if(r.el.scrollWidth>r.el.clientWidth) r.el.classList.add('fade');
      }else r.el.classList.add('fade');
    }
  }
}
let leaderRsz;
window.addEventListener('resize',()=>{ clearTimeout(leaderRsz); leaderRsz=setTimeout(fitLeaderShops,150); });
/* 同源店铺弹窗：单一状态源 + 打开/关闭生命周期（遮罩/Esc/焦点还原/inert/减少动态），样式与交互语言对齐 daymark 弹窗规范 */
const srcOverlay=$('#srcOverlay'), srcSheet=$('#srcSheet'), pageWrap=document.querySelector('.app-container');
const reducedMotion=matchMedia('(prefers-reduced-motion: reduce)').matches;
let srcIsOpen=false, srcOpener=null, srcCloseTimer=0, srcHist=false, srcScrollY=0, srcLocked=false, srcPrevSR=null;
let srcPendingRender=false, srcAnchorTop=null;
function lockScroll(){
  if(srcLocked) return;
  srcLocked=true;
  /* 只锁根元素滚动：页面滚动位置物理上不变，关闭时无需还原、不存在落点偏差 */
  document.documentElement.style.overflow='hidden';
}
function unlockScroll(){
  if(!srcLocked) return;
  srcLocked=false;
  document.documentElement.style.overflow='';
}
function openSrc(gi,ii,btn){
  const g=board&&board.groups[gi]; const it=g&&g.items[ii]; if(!it) return;
  const list=(it.sources&&it.sources.length)?it.sources:[{price:it.price,shop:it.shop,platform:it.platform,stock:it.stock,url:it.url}];
  $('#srcTitle').textContent=it.title;
  $('#srcPill').textContent='共 '+it.same_source+' 家';
  $('#srcList').innerHTML=list.map((s,i)=>'<a class="src-row" style="--i:'+Math.min(i,12)+'" data-anchor="it-'+esc(g.id)+'-'+ii+'" href="'+esc(s.url)+'" target="_blank" rel="noopener"><span class="sp">'+fmtP(s.price)+'</span><span class="sm2"><span class="sn">'+esc(s.shop)+(i===0?'<span class="lowtag">最低价</span>':'')+'</span><span class="si">'+esc(s.platform||'')+' · '+stockTxt(s)+'</span></span><span class="go">›</span></a>').join('');
  const extra=it.same_source-list.length;
  const note=$('#srcNote');
  note.textContent=extra>0?('已列出 '+list.length+' 家有独立商品链接的；其余 '+extra+' 家是聚合站的同源商铺计数，没有单独链接。'):'';
  note.style.display=extra>0?'':'none';
  clearTimeout(srcCloseTimer);
  srcIsOpen=true;
  srcAnchorTop=btn?btn.getBoundingClientRect().top:null;
  srcOpener=btn||document.activeElement;
  srcPrevSR=null;
  try{ history.pushState({museSrcPopup:1},''); srcHist=true; }catch(e){ srcHist=false; }
  window.__srcSettleUntil=Date.now()+1500;
  srcOverlay.hidden=false;
  srcOverlay.setAttribute('aria-hidden','false');
  if('inert' in pageWrap) pageWrap.inert=true;
  lockScroll();
  srcSheet.scrollTop=0;
  void srcOverlay.offsetHeight;
  requestAnimationFrame(()=>{ if(srcOverlay.hidden) return; srcOverlay.classList.add('open'); const c=srcSheet.querySelector('.btn-close'); if(c) c.focus({preventScroll:true}); });
}
function closeSrc(fromPop){
  if(!srcIsOpen) return;
  if(!fromPop&&srcHist){ srcHist=false; try{ history.back(); }catch(e){} setTimeout(()=>{ if(srcIsOpen) closeSrc(true); },350); return; }
  srcIsOpen=false;
  window.__srcSettleUntil=Date.now()+1500;
  srcOverlay.classList.remove('open');
  srcOverlay.setAttribute('aria-hidden','true');
  if('inert' in pageWrap) pageWrap.inert=false;
  const back=srcOpener; srcOpener=null;
  const backKey=back&&back.dataset?back.dataset.src:null;
  if(back&&back.isConnected) back.focus({preventScroll:true});
  clearTimeout(srcCloseTimer);
  /* 背景保持冻结，直到面板完全落下才在同一帧里解锁+还原位置+隐藏，避免返回时背景抢先重排闪一帧 */
  srcCloseTimer=setTimeout(()=>{
    if(srcIsOpen) return;
    srcOverlay.hidden=true;
    if(srcPendingRender){ srcPendingRender=false; try{ renderBoard(); }catch(e){} }
    unlockScroll();
    window.__srcSettleUntil=Date.now()+1200;
  }, reducedMotion?0:580);
}
window.addEventListener('popstate',e=>{
  leaderNavCommit++;
  pinnedLeaderGroup=null;
  const st=e.state;
  if(!st||st.leaderNavSession!==leaderNavSession)return;
  if(!srcIsOpen&&!pcIsOpen)window.scrollTo({top:st.y||0,behavior:'instant'});
});
window.addEventListener('popstate',()=>{ if(srcIsOpen){ srcHist=false; closeSrc(true); } });
/* 变价历史弹窗：数据来自 board.json 的 prices 段（看板条目的变价记录，三元交错差分编码：时刻/间隔、价、来源码，页面端解码还原；全量 price-log.json 只做后台维护，前端不拉） */
let pcLogCache=null, pcLogVer='', pcIsOpen=false, pcHist=false, pcOpener=null, pcCloseTimer=null, pcLockedFlag=false;
const pcOverlay=$('#pcOverlay'), pcSheet=$('#pcSheet');
let pcPlat=null; /* 平台映射：短码->{name,goods[],shop}（data/maps.json 的 platforms，只含 4 家聚合平台） */
let mapsData=null, mapsPromise=null;
/* 平台映射反向索引（与 refresh.py PlatformMap 同语义）：任给整链接（商品/店铺入口都算），
   按 goods/shop 前缀最长匹配得 {code, kind, rest}；pcKeyOf 与粘贴链接搜索 linkCodeOf 共用这一套，不许两套 */
function revLookup(raw){
  const u=String(raw||'').split('?')[0].replace(/^(https?:\/\/)www\./,'$1');
  if(!pcPlat||!u) return null;
  let best=null;
  for(const code in pcPlat){ const ent=pcPlat[code]; if(!ent) continue;
    const gs=ent.goods||[];
    for(let i=0;i<gs.length;i++){ const p=gs[i]; if(p&&u.indexOf(p)===0&&(!best||p.length>best.len)){
      let rest;
      if(gs.length>1){ const m=u.match(/^https?:\/\/[^/]+\/(.*)$/); rest=m?m[1]:u.slice(p.length); }
      else rest=u.slice(p.length);
      best={code:code,kind:'goods',len:p.length,rest:rest};
    } }
    const sp=ent.shop;
    if(sp&&u.indexOf(sp)===0&&(!best||sp.length>best.len)) best={code:code,kind:'shop',len:sp.length,rest:u.slice(sp.length)};
  }
  return best;
}
function pcKeyOf(it){
  const r=revLookup(it&&it.url);
  if(r&&r.kind==='goods') return r.code+':'+r.rest;
  /* 非平台（个人店铺/自建站）不做键变换：归一后的整链接本身即键 */
  return String(it&&it.url||'').split('?')[0].replace(/^(https?:\/\/)www\./,'$1');
}
const PC_B92="0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz-_!#$%&'()*+,./:;<=>?@[]^`{|}~";
function pcDec92(s){ let v=0; for(let i=0;i<s.length;i++) v=v*92+PC_B92.indexOf(s[i]); return v; }
function decodePc(rec){ const pts=[]; if(typeof rec[0]==='number'){ let ts=rec[0]; pts.push({ts:ts,price:rec[1],src:rec[2]}); for(let i=3;i+2<rec.length;i+=3){ ts+=rec[i]; pts.push({ts:ts,price:rec[i+1],src:rec[i+2]}); } return pts; }
  let base=0; for(let i=0;i+2<rec.length;i+=3){ const v=rec[i+2]-1, src=Math.floor(v/5)+1, rem=v%5;
    if(rec[i].length>2){ base=pcDec92(rec[i]); pts.push({ts:base,price:rec[i+1],src:src}); }
    else pts.push({ts:base+pcDec92(rec[i])*5+rem,price:rec[i+1],src:src}); } return pts; }
function fmtPcT(ts,wy){ const d=new Date(ts*60000); const p=n=>String(n).padStart(2,'0'); return (wy?d.getFullYear()+'-':'')+p(d.getMonth()+1)+'-'+p(d.getDate())+' '+p(d.getHours())+':'+p(d.getMinutes()); }
/*PB-START Protocol Buffers 手写解码（ken 2026-12-21 定版：看板与全量池都上
   Protocol Buffers，不引 protobufjs）。字段编号与原始 key 名以
   frontend/pages/ai-shop/proto/ai-shop.proto 为唯一配置表，与 Python 侧
   scripts/proto_codec.py 共用；解码结果与 board.json / prices.json 逐项等价，
   prices 段还原为原三元数组，下游 decodePc 不变。.bin 拉不到或解码失败时
   退回 JSON（备份/回滚通道）。*/
const PB_PLAT={1:'16688',2:'wzyp',3:'catfk',4:'aicdks',5:'huabf'}; /* 平台枚举，编号永不改义 */
function pbFields(buf){
  const out=[]; let pos=0;
  const varint=()=>{ let r=0n,s=0n; while(true){ const b=buf[pos++]; r|=BigInt(b&127)<<s; if(!(b&128)) return r; s+=7n; } };
  while(pos<buf.length){
    const tag=Number(varint()), field=tag>>3, wire=tag&7; let value;
    if(wire===0) value=varint();
    else if(wire===2){ const n=Number(varint()); value=buf.subarray(pos,pos+n); pos+=n; }
    else if(wire===1){ value=new DataView(buf.buffer,buf.byteOffset+pos,8).getFloat64(0,true); pos+=8; }
    else if(wire===5){ value=buf.subarray(pos,pos+4); pos+=4; }
    else throw new Error('pb wire '+wire);
    out.push([field,value]);
  }
  return out;
}
function pbPacked(buf){ const out=[]; let pos=0; while(pos<buf.length){ let r=0n,s=0n; while(true){ const b=buf[pos++]; r|=BigInt(b&127)<<s; if(!(b&128)) break; s+=7n; } out.push(r); } return out; }
function pbStr(buf){ return new TextDecoder().decode(buf); }
function pcEnc92(n){ let s=''; do{ s=PC_B92[n%92]+s; n=Math.floor(n/92); }while(n); return s; }
function pbRecord(buf){
  let key='',platform=0,times=[],prices=[],sources=[],escapes=[];
  for(const [f,v] of pbFields(buf)){
    if(f===1) key=pbStr(v);
    else if(f===2) times=pbPacked(v);
    else if(f===3) prices=pbPacked(v);
    else if(f===4) sources=pbPacked(v);
    else if(f===5) platform=Number(v);
    else if(f===6){ const dv=new DataView(v.buffer,v.byteOffset,v.length); for(let i=0;i+8<=v.length;i+=8) escapes.push(dv.getFloat64(i,true)); }
  }
  if(PB_PLAT[platform]) key=PB_PLAT[platform]+':'+key;
  const rec=[];
  for(let i=0;i<times.length;i++){
    const p=prices[i];
    rec.push(pcEnc92(Number(times[i]>>1n)), (p&1n)?escapes[Number(p>>1n)]:Number(p>>1n)/100, Number(sources[i]));
  }
  return [key,rec];
}
function pbPrices(buf){ const out={}; for(const [f,v] of pbFields(buf)) if(f===1){ const [k,rec]=pbRecord(v); out[k]=rec; } return out; }
function pbPriceStock(obj,f,v,pf,rf,sf,nf){
  if(f===pf) obj.price=Number(v>>1n)/100;
  else if(f===rf) obj.price=v;
  else if(f===sf) obj.stock=Number((v>>1n)^(-(v&1n)));
  else if(f===nf) obj.stock=null;
}
function pbSource(buf){
  const o={};
  for(const [f,v] of pbFields(buf)){
    pbPriceStock(o,f,v,1,7,4,6);
    if(f===2) o.shop=pbStr(v); else if(f===3) o.platform=pbStr(v);
    else if(f===5) o.url=pbStr(v); else if(f===15) Object.assign(o,JSON.parse(pbStr(v)));
  }
  return o;
}
function pbItem(buf){
  const o={};
  for(const [f,v] of pbFields(buf)){
    pbPriceStock(o,f,v,1,13,4,12);
    if(f===2) o.shop=pbStr(v); else if(f===3) o.platform=pbStr(v);
    else if(f===5) o.title=pbStr(v); else if(f===6) o.url=pbStr(v);
    else if(f===7) o.kind=pbStr(v); else if(f===8) o.same_source=Number(v);
    else if(f===9) (o.sources=o.sources||[]).push(pbSource(v));
    else if(f===10) o.pc=pbStr(v); else if(f===11) o.minq=Number(v);
    else if(f===15) Object.assign(o,JSON.parse(pbStr(v)));
  }
  return o;
}
function pbBoard(buf){
  const o={};
  for(const [f,v] of pbFields(buf)){
    if(f===1) o.updated_at=pbStr(v);
    else if(f===2) o.source=pbStr(v);
    else if(f===3){ const g={items:[]};
      for(const [gf,gv] of pbFields(v)){
        if(gf===1) g.id=pbStr(gv); else if(gf===2) g.name=pbStr(gv);
        else if(gf===3) g.items.push(pbItem(gv));
        else if(gf===15) Object.assign(g,JSON.parse(pbStr(gv)));
      }
      (o.groups=o.groups||[]).push(g);
    }
    else if(f===4){ const [k,rec]=pbRecord(v); (o.prices=o.prices||{})[k]=rec; }
    else if(f===5) o.stock_checked_at=pbStr(v);
    else if(f===15) Object.assign(o,JSON.parse(pbStr(v)));
  }
  return o;
}
function fetchBoard(){ /* 看板数组化JSON(78KB)小于proto版(97KB)，看板走数组化映射解码 */
  return fetch('data/board.json?t='+Date.now(),{cache:'no-store'}).then(r=>r.json());
}
/*PB-END*/
/* maps.json 全页只拉一次；platforms 在设备本地存一份：弹窗与粘贴链接搜索先秒用存货，后台校准完成再替换 */
const MAPS_LS_KEY='aishop.maps.v4';
function pcStored(){ try{ const s=JSON.parse(localStorage.getItem(MAPS_LS_KEY)||'null'); if(s&&s.platforms){ pcPlat=s.platforms; return s.platforms; } }catch(e){} return null; }
function loadMaps(){
  if(mapsData) return Promise.resolve(mapsData);
  if(!pcPlat) pcStored();
  if(!mapsPromise){
    mapsPromise=fetch('data/maps.json').then(r=>r.json()).then(j=>{
      mapsData=j||{};
      if(mapsData.platforms){ pcPlat=mapsData.platforms; try{ localStorage.setItem(MAPS_LS_KEY, JSON.stringify({platforms:pcPlat})); }catch(e){} }
      return mapsData;
    }).catch(()=>{ mapsData={platforms:pcPlat||{}}; return mapsData; });
  }
  return mapsPromise;
}
/* 变价记录随看板走：board 全局带 prices 段就直接读（总汇的全量看板即此路），按看板
   版本缓存、重复打开不重拉；内嵌看板不带 prices 段时，弹窗打开时才按需拉管线派生的
   data/prices.json（只含该段），派生文件不可用时退回拉 board.json 取段（ken 2026-12-07） */
function loadPcLog(){
  const ver=board?board.updated_at:'';
  if(pcLogCache&&pcLogVer===ver) return Promise.resolve(pcLogCache);
  return loadMaps().then(()=>{
    if(board&&board.prices){ pcLogCache=board.prices; pcLogVer=ver; return pcLogCache; }
    return fetch('data/prices.bin?t='+Date.now()).then(r=>{ if(!r.ok) throw new Error('prices.bin '+r.status); return r.arrayBuffer(); }).then(b=>pbPrices(new Uint8Array(b))).catch(()=>fetch('data/prices.json?t='+Date.now()).then(r=>{ if(!r.ok) throw new Error('prices '+r.status); return r.json(); })).then(p=>{
      pcLogCache=p||{}; pcLogVer=ver; return pcLogCache;
    }).catch(()=>fetchBoard().then(b=>{
      pcLogCache=(b&&b.prices)||{}; pcLogVer=ver; return pcLogCache;
    }).catch(()=>{ pcLogCache={}; pcLogVer=ver; return pcLogCache; }));
  });
}
function renderPcChart(pts){
  if(pts.length<2) return '';
  const W=320,H=118,PL=8,PR=8,PT=16,PB=18;
  const t0=pts[0].ts, t1=pts[pts.length-1].ts, span=Math.max(1,t1-t0);
  let mn=Math.min.apply(null,pts.map(p=>p.price)), mx=Math.max.apply(null,pts.map(p=>p.price));
  if(mx-mn<1e-9){ mx+=1; mn-=1; }
  const X=t=>PL+(W-PL-PR)*((t-t0)/span), Y=v=>PT+(H-PT-PB)*(1-(v-mn)/(mx-mn));
  const line=pts.map(p=>X(p.ts).toFixed(1)+','+Y(p.price).toFixed(1)).join(' ');
  const dots=pts.map((p,i)=>'<circle cx="'+X(p.ts).toFixed(1)+'" cy="'+Y(p.price).toFixed(1)+'" r="'+(i===pts.length-1?3.6:2.4)+'" fill="var(--theme-accent)"/>').join('');
  return '<svg viewBox="0 0 '+W+' '+H+'" width="100%" role="img" aria-label="价格走势折线图">'
    +'<text x="'+PL+'" y="10" font-size="9" fill="var(--text-muted)">最高 ¥'+fmtN(mx)+'</text>'
    +'<text x="'+(W-PR)+'" y="'+(H-15)+'" font-size="9" fill="var(--text-muted)" text-anchor="end">最低 ¥'+fmtN(mn)+'</text>'
    +'<text x="'+PL+'" y="'+(H-3)+'" font-size="9" fill="var(--text-muted)">'+fmtPcT(t0)+'</text>'
    +'<text x="'+(W-PR)+'" y="'+(H-3)+'" font-size="9" fill="var(--text-muted)" text-anchor="end">'+fmtPcT(t1)+'</text>'
    +'<polyline points="'+line+'" fill="none" stroke="var(--theme-accent)" stroke-width="2" stroke-linejoin="round" stroke-linecap="round"/>'+dots+'</svg>';
}
const PC_SRC_LBL={'1':'脚本','2':'浏览器','3':'人工'}; /* 价格点来源：1=脚本抓 2=浏览器抓（现核）3=人工补充 */
function renderPcBody(it,pts){
  const ch=$('#pcChart');
  ch.innerHTML=renderPcChart(pts);
  ch.style.display=pts.length>1?'':'none';
  const rows=[];
  for(let i=pts.length-1;i>=0;i--){
    const p=pts[i];
    let right;
    if(i===0) right='<span class="pc-first">首次记录</span>';
    else { const d=p.price-pts[i-1].price; right='<span class="pc-delta '+(d>0?'up':'dn')+'">'+(d>0?'↑':'↓')+' ¥'+fmtN(Math.abs(d))+'</span>'; }
    const sl=PC_SRC_LBL[String(p.src)];
    rows.push('<div class="pc-row"><span class="pc-when">'+fmtPcT(p.ts,true)+'</span><span class="pc-price">¥'+fmtN(p.price)+'</span>'+(sl?'<span class="pc-src">'+sl+'</span>':'')+right+'</div>');
  }
  $('#pcList').innerHTML=rows.join('');
}
function openPc(gi,ii,btn){
  const g=board&&board.groups[gi]; const it=g&&g.items[ii]; if(!it) return;
  $('#pcTitle').textContent=it.title;
  $('#pcSub').textContent=it.shop+' · 当前 ¥'+fmtN(it.price);
  $('#pcPill').textContent='价格变动';
  $('#pcChart').style.display='none'; $('#pcChart').innerHTML='';
  $('#pcList').innerHTML=SKEL_PC;
  clearTimeout(pcCloseTimer);
  pcIsOpen=true; pcOpener=btn||document.activeElement;
  try{ history.pushState({musePcPopup:1},''); pcHist=true; }catch(e){ pcHist=false; }
  window.__srcSettleUntil=Date.now()+1500;
  pcOverlay.hidden=false; pcOverlay.setAttribute('aria-hidden','false');
  if('inert' in pageWrap) pageWrap.inert=true;
  pcLockedFlag=true; document.documentElement.style.overflow='hidden';
  requestAnimationFrame(()=>{ if(pcOverlay.hidden) return; pcOverlay.classList.add('open'); const c=pcSheet.querySelector('.btn-close'); if(c) c.focus({preventScroll:true}); });
  loadPcLog().then(items=>{
    if(!pcIsOpen) return;
    const key=pcKeyOf(it);
    const rec=items[key];
    if(!rec||rec.length<2){ $('#pcList').innerHTML='<p class="pc-empty">这条还没有变价记录</p>'; return; }
    renderPcBody(it, decodePc(rec));
  });
}
function closePc(fromPop){
  if(!pcIsOpen) return;
  if(!fromPop&&pcHist){ pcHist=false; try{ history.back(); }catch(e){} setTimeout(()=>{ if(pcIsOpen) closePc(true); },350); return; }
  pcIsOpen=false;
  window.__srcSettleUntil=Date.now()+1500;
  pcOverlay.classList.remove('open'); pcOverlay.setAttribute('aria-hidden','true');
  if('inert' in pageWrap) pageWrap.inert=false;
  const back=pcOpener; pcOpener=null;
  if(back&&back.isConnected) back.focus({preventScroll:true});
  clearTimeout(pcCloseTimer);
  pcCloseTimer=setTimeout(()=>{
    if(pcIsOpen) return;
    pcOverlay.hidden=true;
    if(srcPendingRender){ srcPendingRender=false; try{ renderBoard(); }catch(e){} }
    if(pcLockedFlag){ pcLockedFlag=false; document.documentElement.style.overflow=''; }
    window.__srcSettleUntil=Date.now()+1200;
  },400);
}
window.addEventListener('popstate',()=>{ if(pcIsOpen){ pcHist=false; closePc(true); } });
pcOverlay.addEventListener('click',e=>{ if(e.target.closest('[data-pc-close]')) closePc(); });
document.addEventListener('click',e=>{ const b=e.target.closest('[data-pc]'); if(b&&board){ const p=b.dataset.pc.split(':'); openPc(Number(p[0]),Number(p[1]),b); } });
document.addEventListener('keydown',e=>{ if(pcIsOpen&&e.key==='Escape'){ e.preventDefault(); closePc(); } });

document.addEventListener('click',e=>{
  const b=e.target.closest('[data-src]');
  if(b&&board){ const p=b.dataset.src.split(':'); openSrc(Number(p[0]),Number(p[1]),b); }
});
srcOverlay.addEventListener('click',e=>{ if(e.target.closest('[data-close]')) closeSrc(); });
document.addEventListener('keydown',e=>{
  if(!srcIsOpen) return;
  if(e.key==='Escape'){ e.preventDefault(); closeSrc(); return; }
  if(e.key!=='Tab') return;
  const f=[...srcSheet.querySelectorAll('a[href],button:not([disabled])')].filter(n=>n.getClientRects().length);
  if(!f.length){ e.preventDefault(); return; }
  const first=f[0], last=f[f.length-1];
  if(e.shiftKey&&document.activeElement===first){ e.preventDefault(); last.focus(); }
  else if(!e.shiftKey&&document.activeElement===last){ e.preventDefault(); first.focus(); }
});
$('#tabBoard').onclick=()=>switchTab(false);
$('#tabShops').onclick=()=>switchTab(true);
let qTimer=0;
$('#q').oninput=(immediate)=>{ $('#clearBtn').classList.toggle('visible',$('#q').value.length>0); if($('#q').value.trim()&&!shops) loadShops(); const run=()=>{ if($('#viewShops').classList.contains('hide')) renderBoard(); else { shopShown=300; renderShops(); } }; if(immediate===true){ clearTimeout(qTimer); run(); } else { clearTimeout(qTimer); qTimer=setTimeout(run,160); } };
$('#q').onkeydown=e=>{ if(e.key==='Enter'){ e.preventDefault(); $('#q').oninput(true); } };
$('#q').onchange=()=>{ $('#q').oninput(true); };
document.querySelectorAll('#categoryBar .cat-chip').forEach(ch=>{ ch.onclick=()=>{ const c=ch.dataset.cat; if(c!=='__bait'&&window.selBait){ window.selBait=false; if(window.baitExit)window.baitExit(); } if(c==='all'){ selCats.clear(); selFav=false; } else if(c==='__fav'){ selFav=!selFav; } else if(c==='__bait'){ window.selBait=!window.selBait; if(window.selBait){ selCats.clear(); selFav=false; } else if(window.baitExit){ window.baitExit(); } } else if(selCats.has(c)){ selCats.delete(c); } else { selCats.add(c); } paintChips(); renderBoard(); }; });
paintChips();
$('#clearBtn').onclick=()=>{ $('#q').value=''; $('#q').oninput(true); $('#q').focus(); };
$('#sendBtn').onclick=()=>{ if(!$('#q').value.trim()){ $('#q').focus(); } else if($('#viewShops').classList.contains('hide')){ renderBoard(); } else { shopShown=300; renderShops(); } };
$('#plusBtn').onclick=()=>{
  selCats.clear(); selFav=false; paintChips();
  if(shopFilter!=='全部'){ shopFilter='全部'; shopShown=300; document.querySelectorAll('#chips button').forEach(x=>x.classList.toggle('active',x.dataset.p==='全部')); if(!$('#viewShops').classList.contains('hide'))renderShops(); }
  if($('#q').value){ $('#q').value=''; $('#q').oninput(true); }
  else if($('#viewShops').classList.contains('hide')){ renderBoard(); }
};
/* 长按整行外框才可左右滑：右滑开收藏/删除，左滑开引流。标签行固定不滑。 */
(function(){
  const box=$('#groups'); if(!box) return;
  const WIDTH=144, WIDTH_R=76;
  const SNAP='transform .22s cubic-bezier(.22, 1, .36, 1)';
  let openRow=null, suppressedRow=null, suppressUntil=0;
  const clamp=(v,wrap)=>Math.max(wrap.querySelector('.swipe-actions-r')?-WIDTH_R:0,Math.min(WIDTH,v));
  const position=(row,x)=>{ row.style.transform='translate3d('+x+'px,0,0)'; };
  function snap(row,open){
    if(!row||!row.isConnected) return;
    row.style.transition=SNAP;
    position(row,open?WIDTH:0);
    row.parentElement.dataset.open=open?'1':'';
    if(open)openRow=row;
    else if(openRow===row) openRow=null;
  }
  function snapR(row,open){
    if(!row||!row.isConnected) return;
    row.style.transition=SNAP;
    position(row,open?-WIDTH_R:0);
    row.parentElement.dataset.open=open?'r':'';
    if(open)openRow=row;
    else if(openRow===row)openRow=null;
  }
  function closeRow(row){ if(!row||!row.parentElement) return; if(row.parentElement.dataset.open==='r')snapR(row,false); else snap(row,false); }
  function closeOther(keep){
    let other=openRow&&openRow.isConnected?openRow:box.querySelector('.swipe[data-open="1"] .real-offer-row, .swipe[data-open="r"] .real-offer-row');
    if(other&&other!==keep) closeRow(other);
    if(openRow&&!openRow.isConnected)openRow=null;
  }
  window.addEventListener('aishop:openrestore',e=>{
    const w=[...box.querySelectorAll('.swipe')].find(x=>x.dataset.surl===e.detail);
    if(!w) return;
    const row=w.querySelector('.real-offer-row');
    if(!row) return;
    row.style.transition='none';
    position(row,WIDTH);
    w.dataset.open='1';
    openRow=row;
  });
  box.addEventListener('pointerdown',()=>{ suppressedRow=null; },true);
  box.addEventListener('pointerdown',e=>{
    if(e.isPrimary===false||e.button!==0) return;
    const row=e.target.closest('.swipe .real-offer-row')||(e.target.closest('.swipe-actions,.swipe-actions-r')?e.target.closest('.swipe').querySelector('.real-offer-row'):null);
    if(!row||!box.contains(row)) return;
    if(drag) return;
    closeOther(row);
    const isOpen=row.parentElement.dataset.open==='1';
    const isOpenR=row.parentElement.dataset.open==='r';
    drag={id:e.pointerId,row,wrap:row.parentElement,x:e.clientX,y:e.clientY,badges:e.target.closest('.offer-badges-line'),lastX:e.clientX,
      base:isOpen?WIDTH:(isOpenR?-WIDTH_R:0),value:isOpen?WIDTH:(isOpenR?-WIDTH_R:0),wasOpen:isOpen,wasOpenR:isOpenR,axis:null};
  });
  box.addEventListener('pointermove',e=>{
    const g=drag;
    if(!g||e.pointerId!==g.id||!g.row.isConnected) return;
    const dx=e.clientX-g.x,dy=e.clientY-g.y;
    if(g.badges&&g.axis!=='y'){
      const step=e.clientX-g.lastX; g.lastX=e.clientX;
      if(g.axis===null&&Math.abs(dy)>=10&&Math.abs(dy)>=Math.abs(dx)){g.axis='y';return;}
      if(g.axis===null&&Math.abs(dx)<10) return;
      let rem=step; const b=g.badges,max=b.scrollWidth-b.clientWidth;
      if(step<0&&b.scrollLeft<max){const c=Math.min(-step,max-b.scrollLeft);b.scrollLeft+=c;rem=step+c;}
      else if(step>0&&b.scrollLeft>0){const c=Math.min(step,b.scrollLeft);b.scrollLeft-=c;rem=step-c;}
      if(rem===0){g.edgeSince=0;}
      else if(g.axis==='x'){ if(e.cancelable)e.preventDefault();
        g.value=clamp(g.value+rem,g.wrap); position(g.row,g.value); }
      else{ const dir=rem<0?-1:1,now=performance.now();
        if(g.edgeDir!==dir||!g.edgeSince||now-g.edgeLast>120){g.edgeDir=dir;g.edgeSince=now;}
        g.edgeLast=now;
        if(now-g.edgeSince>=150){g.axis='x';g.row.style.transition='none';g.wrap.classList.add('is-dragging');try{g.row.setPointerCapture(g.id);}catch(_){}} }
      return;
    }
    if(g.axis===null){
      if(Math.abs(dy)>=10&&Math.abs(dy)>=Math.abs(dx)){g.axis='y';return;}
      if(Math.abs(dx)<10||Math.abs(dx)<=Math.abs(dy)*1.5) return;
      g.axis='x';g.wrap.classList.add('is-dragging');
      g.row.style.transition='none';
      try{g.row.setPointerCapture(g.id);}catch(_){}
    }
    if(g.axis!=='x') return;
    if(e.cancelable)e.preventDefault();
    g.value=clamp(g.base+dx,g.wrap);
    position(g.row,g.value);
  });
  function finish(e,cancelled){
    const g=drag;
    if(g&&g.lpT){clearTimeout(g.lpT);g.lpT=null;}
    if(!g||e.pointerId!==g.id)return;
    drag=null;
    if(pendingSwipeRender){
      pendingSwipeRender=false; renderBoard();
      const w=[...box.querySelectorAll('.swipe')].find(w=>w.dataset.surl===g.wrap.dataset.surl);
      if(w){g.wrap=w;g.row=w.querySelector('.real-offer-row');}
    }
    if(g.axis==='x'){
      const dx=e.clientX-g.x;
      let shouldOpen=g.wasOpen, shouldOpenR=!!g.wasOpenR;
      if(!cancelled&&g.badges){ if(g.value>=16)shouldOpen=true; else if(g.value<=-16)shouldOpenR=!!g.wrap.querySelector('.swipe-actions-r'); else {shouldOpen=false;shouldOpenR=false;} }
      else if(!cancelled){
        if(g.wasOpenR){ if(dx>=16)shouldOpenR=false; }
        else if(g.wasOpen){ if(dx<=-16)shouldOpen=false; }
        else if(dx>=16)shouldOpen=true;
        else if(dx<=-16)shouldOpenR=!!g.wrap.querySelector('.swipe-actions-r');
      }
      if(shouldOpen)snap(g.row,true);
      else if(shouldOpenR)snapR(g.row,true);
      else if(g.wasOpenR)snapR(g.row,false);
      else snap(g.row,false);
      if(shouldOpen||shouldOpenR)closeOther(g.row);
      suppressedRow=g.row;
      suppressUntil=performance.now()+350;
    }
    g.wrap.classList.remove('is-dragging');
    try{if(g.row.hasPointerCapture(g.id))g.row.releasePointerCapture(g.id);}catch(_){}
  }
  box.addEventListener('pointerup',e=>finish(e,false));
  box.addEventListener('pointercancel',e=>finish(e,true));
  box.addEventListener('lostpointercapture',e=>{if(drag&&e.target===drag.row)finish(e,true);});
  box.addEventListener('click',e=>{
    const btn=e.target.closest('.swipe-actions button, .swipe-actions-r button');
    if(btn){
      e.preventDefault();e.stopImmediatePropagation();
      const wrap=btn.closest('.swipe'), url=wrap&&wrap.dataset.surl;
      if(!url)return;
      pinnedLeaderGroup=null;
      if(btn.dataset.act==='del'){
        hiddenSet.add(url);saveHidden();wrap.remove();showToast('已从当前列表隐藏');requestAnimationFrame(()=>renderBoard());
      }else if(btn.dataset.act==='fav'){
        const removing=favSet.has(url);toggleFav(url,wrap);
        showToast(removing?'已取消收藏':'已收藏');
      }else if(btn.dataset.act==='baitq'){
        if(window.queueBaitFromBoard)window.queueBaitFromBoard(url,wrap);
        else showToast('引流待审还没加载好，稍后再试');
      }
      openRow=null; suppressedRow=null;
      return;
    }
    const row=e.target.closest('.swipe .real-offer-row')||(e.target.closest('.swipe-actions,.swipe-actions-r')?e.target.closest('.swipe').querySelector('.real-offer-row'):null);
    if(!row)return;
    if((row===suppressedRow&&performance.now()<suppressUntil)||row.parentElement.dataset.open){
      e.preventDefault();e.stopImmediatePropagation();
      if(row.parentElement.dataset.open&&(row!==suppressedRow||performance.now()>=suppressUntil))closeRow(row);
      suppressedRow=null;
    }
  },true);
})(); 
// 触底加载：哨兵进入视口附近时自动加载下一批，带加载特效
new IntersectionObserver(es=>{
  if(!es[0].isIntersecting||shopLoading||!shops) return;
  if($('#viewShops').classList.contains('hide')) return;
  if(shopShown>=shopListTotal) return;
  shopLoading=true;
  const prev=shopShown;
  shopShown+=300;
  requestAnimationFrame(()=>{ renderShops(prev); shopLoading=false; });
},{rootMargin:'300px'}).observe($('#shopSentinel'));
// 锚点路由：点商品离开前先把 #it-<组>-<序号>（或 #grp-<组>）写入地址并留一条历史，
// 从商品页返回时按锚点滚回那一条并高亮；带锚点的链接也可直接分享定位。
document.addEventListener('click',e=>{
  const a=e.target.closest('a[data-anchor]');
  if(a){ try{ history.pushState(null,'','#'+a.dataset.anchor); }catch(err){} }
});
function jumpToHash(){
  if(srcIsOpen||srcLocked||pcIsOpen||pcLockedFlag||Date.now()<(window.__srcSettleUntil||0)) return;
  const id=(location.hash||'').slice(1);
  if(!id) return;
  const el=document.getElementById(id);
  if(!el) return;
  const grp=el.closest('.site-list-group');
  if(grp){revealGroupForJump(grp);pinnedLeaderGroup=grp.id;}
  el.scrollIntoView({behavior:'instant',block:'start'});
}
window.addEventListener('hashchange',()=>{
  if(history.state&&history.state.leaderNavSession===leaderNavSession)return;
  jumpToHash();
});
/* Stop following the selected group as soon as the visitor scrolls manually. */
window.addEventListener('touchstart',()=>{pinnedLeaderGroup=null;},{passive:true});
window.addEventListener('wheel',()=>{pinnedLeaderGroup=null;},{passive:true});
window.addEventListener('keydown',e=>{
  if(['ArrowUp','ArrowDown','PageUp','PageDown','Home','End',' '].includes(e.key))pinnedLeaderGroup=null;
});
window.addEventListener('scroll',()=>{
  if(srcIsOpen||srcLocked||pcIsOpen||pcLockedFlag)return;
  saveLeaderPosition();
  if(window.scrollY<=0&&location.hash){
    try{ history.replaceState(history.state,'',location.pathname+location.search); }catch(e){}
  }
},{passive:true});
window.addEventListener('pageshow',e=>{if(!e.persisted)setTimeout(jumpToHash,60)});
const REFRESH_API='https://ai.jpedu.asia/api/refresh-board';
const STOCK_API='https://ai.jpedu.asia/api/stock-check';
let stockVerifiedFor=null;
async function verifyStocks(){
  if(!board||stockVerifiedFor===board.updated_at) return;
  const ver=board.updated_at; stockVerifiedFor=ver;
  try{
    const all=await Promise.all(board.groups.map(async (g,gi)=>{
      const r=await fetch(STOCK_API+'?group='+encodeURIComponent(g.id)+(gi===0?'&esc=1':'')).then(x=>x.json()).catch(()=>null);
      return (r&&r.ok)?r.results:null;
    }));
    let changed=false;
    board.groups.forEach((g,gi)=>{
      const res=all[gi]; if(!res) return;
      const kept=[];
      g.items.forEach(it=>{
        const v=Object.prototype.hasOwnProperty.call(res,it.url)?res[it.url]:undefined;
        if(typeof v==='number'&&v<=0){ changed=true; return; } // 找不到(-1)/没库存(0)：去除
        if(typeof v==='number'&&it.stock!==v){
          it.stock=v; changed=true;
          (it.sources||[]).forEach(s=>{if(s.url===it.url) s.stock=v;});
        }
        kept.push(it);
      });
      g.items=kept;
    });
    if(changed&&board&&board.updated_at===ver){ if(srcIsOpen||srcLocked||pcIsOpen||pcLockedFlag){ srcPendingRender=true; } else renderBoard(); }
  }catch(e){}
}
function showToast(msg){const t=$('#toast');t.textContent=msg;t.classList.add('show');clearTimeout(t._h);t._h=setTimeout(()=>t.classList.remove('show'),1800)}
async function reloadData(){const [b,s,mp]=await Promise.all([fetchBoard(),(shops?fetch('data/shops.json?t='+Date.now(),{cache:'no-store'}).then(r=>r.json()):Promise.resolve(null)),fetch('data/maps.json?t='+Date.now(),{cache:'no-store'}).then(r=>r.json()).catch(()=>null)]);board=expandBoard(b);if(s)shops=expandShops(s);if(mp&&mp.platforms){mapsData=mp;pcPlat=mp.platforms;try{localStorage.setItem(MAPS_LS_KEY,JSON.stringify({platforms:pcPlat}));}catch(e){}}fillMeta(b);renderBoard();renderShops();verifyStocks();}
$('#refreshBtn').onclick=async()=>{const btn=$('#refreshBtn');const oldMeta=board?board.updated_at:null;btn.disabled=true;btn.classList.add('loading');try{const r=await fetch(REFRESH_API,{method:'POST'});const j=await r.json().catch(()=>({}));if(j&&j.mode==='cooldown'){await reloadData();showToast(j.source==='auto'?'系统刚自动刷新过，数据更新中':'5 分钟内已刷新过，已加载最新快照');}else if(j&&j.ok){showToast('正在刷新，稍等片刻');let done=false;for(let i=0;i<20;i++){await new Promise(res=>setTimeout(res,8000));try{const nb=await fetchBoard();if(nb.updated_at&&nb.updated_at!==oldMeta){await reloadData();showToast('已刷新到最新数据');done=true;break;}}catch(e){}}if(!done)showToast('刷新超时，请稍后再点一次');}else{showToast('刷新服务暂不可用');}}catch(e){showToast('刷新服务暂不可用');}btn.disabled=false;btn.classList.remove('loading');};
function fitStatusRow(){
  const row=document.querySelector('.status-row'),btn=$('#refreshBtn');
  if(!row||!btn) return;
  btn.style.fontSize=''; btn.style.padding='';
  const cs=getComputedStyle(btn), f0=parseFloat(cs.fontSize)||13;
  const cw=row.clientWidth, sw=row.scrollWidth;
  if(sw>cw+0.5){
    const pt=parseFloat(cs.paddingTop)||8, pl=parseFloat(cs.paddingLeft)||15;
    const over=sw-cw, bw=btn.offsetWidth||80;
    let fs=Math.max(10,Math.floor((f0*Math.max(0.75,(bw-over)/bw))*2)/2);
    btn.style.fontSize=fs+'px'; btn.style.padding=(pt*fs/f0)+'px '+(pl*fs/f0)+'px';
    if(row.scrollWidth>row.clientWidth+0.5&&fs>10){
      fs=10; btn.style.fontSize='10px'; btn.style.padding=(pt*10/f0)+'px '+(pl*10/f0)+'px';
    }
  }
  row.classList.add('ready');
}
let statusRsz;
window.addEventListener('resize',()=>{ clearTimeout(statusRsz); statusRsz=setTimeout(fitStatusRow,150); });
function fillMeta(b){const mt=$('#metaTime'),mc=$('#metaCount');mt.textContent=b.updated_at.replace(/^\d{4}-/,'');mt.className='';mc.textContent=b.groups.reduce((a,g)=>a+g.items.length,0);mc.className='';const lc=$('#listCount');if(lc&&$('#viewShops').classList.contains('hide')&&!$('#q').value.trim()&&allSel()&&!window.selBait)lc.textContent=b.groups.length+' 组 · '+mc.textContent+' 条报价';requestAnimationFrame(fitStatusRow);}
if(window.INLINE_BOARD){
  board=expandBoard(window.INLINE_BOARD);
  fillMeta(board);
  renderBoard();
  setTimeout(jumpToHash,60);
}else{
  $('#refreshBtn').classList.add('loading');
}
/* 进站对版先走 board-ver.json 小文件（只含 updated_at，管线随 board.json 同轮派生）：
   与内嵌看板同版就不整份拉 board.json；版本不一致、总汇无内嵌看板或小文件不可用时
   才走原路径拉全量看板（ken 2026-12-07） */
fetch('data/board-ver.json',{cache:'no-store'}).then(r=>r.json()).catch(()=>null).then(v=>{
  if(board&&v&&v.updated_at===board.updated_at){ $('#refreshBtn').classList.remove('loading'); verifyStocks(); return; }
  fetchBoard().then(b=>{
    $('#refreshBtn').classList.remove('loading');
    if(!board||b.updated_at!==board.updated_at){board=expandBoard(b);fillMeta(board);renderBoard();}
    verifyStocks();
  }).catch(e=>{$('#refreshBtn').classList.remove('loading');if(board){verifyStocks();return;}const mt=$('#metaTime'),mc=$('#metaCount');mt.textContent='—';mt.className='';mc.textContent='—';mc.className='';const sr=document.querySelector('.status-row');if(sr)sr.classList.add('ready');$('#leaders').innerHTML='';$('#groups').innerHTML='<p class="sub">数据加载失败，请稍后刷新。</p>';});
});
function loadShops(){ if(shops||shopsLoading) return; shopsLoading=true; fetch('data/shops.json').then(r=>r.json()).then(s=>{
  shops=expandShops(s); s=shops; shopsLoading=false;
  const counts=new Map();
  for(const item of s.shops) counts.set(item.platform,(counts.get(item.platform)||0)+1);
  const plats=['全部',...[...counts.keys()].sort((a,b)=>counts.get(b)-counts.get(a))];
  $('#chips').innerHTML=plats.map(p=>'<button type="button" class="platform-filter-chip'+(p==='全部'?' active':'')+'" data-p="'+esc(p)+'">'+esc(p)+' ('+(p==='全部'?s.shops.length:counts.get(p))+')</button>').join('');
  document.querySelectorAll('#chips button').forEach(btn=>btn.onclick=()=>{shopFilter=btn.dataset.p;shopShown=300;document.querySelectorAll('#chips button').forEach(x=>x.classList.toggle('active',x===btn));renderShops();});
  if(!$('#viewShops').classList.contains('hide')) renderShops();
  if(board&&$('#q').value.trim()) renderBoard();
}).catch(e=>{ shopsLoading=false; if(shopsRetry<2){ shopsRetry++; setTimeout(loadShops,1500); } else { shopsFailed=true; if($('#q').value.trim()) renderBoard(); } }); }
/* 店铺目录按需加载（ken 2026-12-07 放行）：进站不拉 shops.json，首次切到店铺页签
   或首次搜索时才由 loadShops 拉取，拉到前页签显示骨架（renderShops 的 !shops 分支） */
if('requestIdleCallback' in window) requestIdleCallback(()=>{ loadMaps(); },{timeout:1500});
else setTimeout(()=>{ loadMaps(); },120);

;


/* ===== 12色弥散主题 + 日夜模式（按新稿：报价单 6 色 / 店铺目录 6 色，页签联动） ===== */
const THEMES12=window.SiteCommon.THEMES;
const SUN_PATHS='<circle cx="12" cy="12" r="4"></circle><line x1="12" y1="2" x2="12" y2="4.5"></line><line x1="12" y1="19.5" x2="12" y2="22"></line><line x1="4.93" y1="4.93" x2="6.7" y2="6.7"></line><line x1="17.3" y1="17.3" x2="19.07" y2="19.07"></line><line x1="2" y1="12" x2="4.5" y2="12"></line><line x1="19.5" y1="12" x2="22" y2="12"></line><line x1="4.93" y1="19.07" x2="6.7" y2="17.3"></line><line x1="17.3" y1="6.7" x2="19.07" y2="4.93"></line>';
const HALF_PATHS='<circle cx="12" cy="12" r="9"></circle><path d="M12 3a9 9 0 0 1 0 18z" fill="currentColor" stroke="none"></path>';
const MOON_PATHS='<path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z" fill="currentColor" stroke="none"></path>';
let themeState={t:0,d:false,b:false};
let LANG='zh';
try{const saved=JSON.parse(localStorage.getItem('aishop.theme.v1')||'null');if(saved){if(Number.isInteger(saved.t)&&saved.t>=0&&saved.t<12)themeState.t=saved.t;else if(Number.isInteger(saved.q)&&saved.q>=0&&saved.q<6)themeState.t=saved.q;if(typeof saved.d==='boolean')themeState.d=saved.d;if(typeof saved.b==='boolean')themeState.b=saved.b;}}catch(e){}
let curThemeGlobal=0;
function writeSharedA(){ window.SiteCommon.writeA({lang: LANG, mode: themeState.b?'black':(themeState.d?'dark':'light'), themeIdx: curThemeGlobal}); }
(function(){var a=window.SiteCommon.readA();if(a){themeState.d=a.m==='0'||a.m==='2';themeState.b=a.m==='2';themeState.t=a.t-1;LANG=a.l==='1'?'en':'zh';}curThemeGlobal=themeState.t;if(!a){try{if(localStorage.getItem('aishop.theme.v1'))writeSharedA();}catch(e){}}})();
function saveThemeState(){try{localStorage.setItem('aishop.theme.v1',JSON.stringify(themeState));}catch(e){}}
function applyTheme(idx){
  const t=THEMES12[idx]; if(!t) return;
  curThemeGlobal=idx;
  themeState.t=idx;
  const root=document.documentElement;
  root.style.setProperty('--orb-color-1',t.orb1);
  root.style.setProperty('--orb-color-2',t.orb2);
  root.style.setProperty('--refresh-btn-bg',t.refreshBg);
  root.style.setProperty('--send-circle-bg',t.sendCircleBg);
  root.style.setProperty('--theme-accent',t.accent);
  root.style.setProperty('--theme-tag-bg',t.tagBg);
  root.style.setProperty('--theme-tag-text',t.tagText);
  root.style.setProperty('--search-glow',t.glow);
  if(t.isHolo)root.setAttribute('data-holo','true'); else root.removeAttribute('data-holo');
  if(themeState.b)root.style.removeProperty('--page-bg'); else if(themeState.d)root.style.removeProperty('--page-bg'); else root.style.setProperty('--page-bg',t.pageBg);
  const mtc=document.querySelector('meta[name="theme-color"]');if(mtc)mtc.setAttribute('content',themeState.b?'#000000':(themeState.d?'#090D16':t.pageBg));
  document.querySelectorAll('.theme-swatch-item').forEach(el=>{el.classList.toggle('active',Number(el.getAttribute('data-theme-idx'))===idx);});
  saveThemeState();
}
/* 三态 mode：light / dark / black（对应 Cookie A 日夜位 1 / 0 / 2），图标按 mode 三值切换：light 太阳、dark 半实心圆、black 全实心月亮；界面不显示状态名 */
function modeOf(){return themeState.b?'black':(themeState.d?'dark':'light');}
const ICON_PATHS={light:SUN_PATHS,dark:HALF_PATHS,black:MOON_PATHS};
let iconMode=null,iconTimer=null;
function swapModeIcon(mode){
  const ic=document.getElementById('sunMoonIcon'); if(!ic)return;
  if(iconMode===null){ic.innerHTML=ICON_PATHS[mode];iconMode=mode;return;}
  if(iconMode===mode)return; iconMode=mode;
  ic.classList.add('icon-out');
  clearTimeout(iconTimer);
  iconTimer=setTimeout(()=>{ic.innerHTML=ICON_PATHS[mode];ic.classList.remove('icon-out');},210);
}
function setDark(on){
  themeState.d=on; if(!on)themeState.b=false;
  const root=document.documentElement;
  if(on)root.setAttribute('data-dark','true'); else root.removeAttribute('data-dark');
  root.setAttribute('data-mode',modeOf());
  swapModeIcon(modeOf());
  applyTheme(curThemeGlobal);
}
function cycleMode(){
  if(!themeState.d){themeState.b=false;setDark(true);}
  else if(!themeState.b){themeState.b=true;setDark(true);}
  else setDark(false);
}
function renderSwatches(){
  const grid=document.getElementById('themeSwatchGrid');
  if(!grid) return;
  grid.innerHTML=THEMES12.map((t,idx)=>'<div class="theme-swatch-item'+(idx===curThemeGlobal?' active':'')+'" data-theme-idx="'+idx+'"><span class="swatch-orb-preview'+(t.isHolo?' holo-animated':'')+'" style="background: linear-gradient(135deg, '+t.orb1+' 0%, '+t.orb2+' 65%, '+t.refreshBg+' 100%);"></span><span class="swatch-label">'+(LANG==='en'&&t.nameEn?t.nameEn:t.name)+'</span></div>').join('');
  grid.querySelectorAll('.theme-swatch-item').forEach(el=>{
    el.addEventListener('click',()=>{applyTheme(Number(el.getAttribute('data-theme-idx')));writeSharedA();closeThemePanel();});
  });
}
function openThemePanel(){
  document.getElementById('themePopover').classList.add('open');
  document.getElementById('themeBackdrop').classList.add('open');
  if(navigator.vibrate)try{navigator.vibrate(18);}catch(e){}
}
function closeThemePanel(){
  document.getElementById('themePopover').classList.remove('open');
  document.getElementById('themeBackdrop').classList.remove('open');
  document.querySelectorAll('.theme-swatch-item').forEach(el=>el.classList.remove('sliding-hover'));
}
window.__applyTabTheme=function(){}; /* 全站单槽：切页签不换主题 */

/* ===== 中英双语（1.5 补：语言胶囊 + 字典；商品标题/店名/分组名是数据，不译） ===== */
const I18N_EN={
"12色弥散主题":"12 Diffuse Themes","长按滑动或点击选择":"Long-press, slide or tap to pick",
"10 分组 · 有货最低价 · 详情页直达":"10 groups · lowest in-stock prices · direct links",
"刷新数据":"Refresh data","报价单":"Price board","店铺目录":"Shop directory","全部 (10组)":"All (10 groups)",
"收藏":"Saved","引流":"Bait review","引流待审 · 人工终审":"Bait review · manual check",
"顶部 10 大分组最低价速览 · 点击卡片定位下方真实报价明细":"Top 10 groups at a glance · tap a card to jump to its quotes",
"查看分组明细 ↓":"View group details ↓","10 大分组 · 真实报价明细":"10 groups · live quote details",
"按有货价格从低到高 · 含发卡平台标签、属性胶囊与同源商铺":"Sorted by in-stock price, low to high · platform tags, attribute chips and same-source shops included",
"加载中…":"Loading…","数据来自公开聚合比价源 · 每小时自动刷新 · 库存经详情页现核":"Data from public price aggregators · refreshed hourly · stock verified on product pages",
"同源商铺 · 按价格从低到高 · 点任意一家直达它的商品页":"Same-source shops · sorted by price · tap any shop to open its product page",
"关闭":"Close","已刷新":"Refreshed","有货":"In stock","库存 0":"Out of stock","全部":"All","删除":"Delete","价格变动":"Price changes","价格走势折线图":"Price history chart"
};
function applyLang(){
  window.__lang=LANG;
  document.documentElement.lang=LANG==='en'?'en':'zh-CN';
  document.title=LANG==='en'?'AI SHOP · Price comparison & shop directory':'AI SHOP · AI 账号比价与店铺目录';
  const lt=document.getElementById('langText'); if(lt) lt.textContent=LANG==='en'?'English':'中文'; const mu=document.getElementById('metaUpd'); if(mu) mu.textContent=LANG==='en'?'Updated':'更新'; const mi=document.getElementById('metaItems'); if(mi) mi.textContent=LANG==='en'?'items':'条';
  document.querySelectorAll('body *').forEach(el=>{
    if(el.children.length) return;
    const k=(el.textContent||'').trim();
    if(!k) return;
    if(LANG==='en'&&I18N_EN[k]) el.textContent=I18N_EN[k];
    else if(LANG!=='en'){ for(const zh in I18N_EN){ if(I18N_EN[zh]===k){ el.textContent=zh; break; } } }
  });
  const q=document.getElementById('q'); if(q) q.placeholder=LANG==='en'?'Search products or shops, e.g. xai supermarket':'搜商品或店名，如 xai 超市';
  const sq=document.getElementById('shopQ'); if(sq) sq.placeholder=LANG==='en'?'Search shop names, e.g. 985ai':'搜店名，如 985ai';
}
(function initLang(){
  const lb=document.getElementById('langBtn'); if(!lb) return;
  lb.addEventListener('click',()=>{ LANG=LANG==='en'?'zh':'en'; writeSharedA(); renderSwatches(); applyLang(); });
})();
(function initTheme(){
  renderSwatches();
  setDark(themeState.d);
  applyLang();
  document.getElementById('themeBackdrop').addEventListener('click',closeThemePanel);
  const btn=document.getElementById('darkModeBtn');
  window.SiteCommon.pressDrag({el:btn,itemSelector:".theme-swatch-item",
    onTap:()=>{const pop=document.getElementById('themePopover'); if(pop.classList.contains('open'))closeThemePanel(); else{btn.classList.add('rotating');setTimeout(()=>btn.classList.remove('rotating'),520);cycleMode();writeSharedA();}},
    onOpen:()=>{openThemePanel()},
    onSlide:item=>{if(item){applyTheme(Number(item.getAttribute('data-theme-idx'))); if(navigator.vibrate)try{navigator.vibrate(8)}catch(_){}}},
    onSelect:()=>{writeSharedA();closeThemePanel()}
  });})();


;

/* 引流人工终审（ken 2026-11-18 定版，滑动照 Gmail 归档）：筛选条末尾「引流」页签，
   待审数据来自 data/bait.json（条目 b=0 低价引流待审）。无按钮，两方向都是过阈值提交：
   右滑 = 拉黑（b=1，该链接永不进排序），左滑 = 恢复正常（回看板、不带 b）。卡片跟手、
   身后露动作底，松手飞出、该行收起补位，底部出撤销条；结论先攒本地，撤销条消失才
   POST 到 ai.jpedu.asia/api/review 落库，撤销即取消发送；refresh.py 每轮读回合并。
   主看板条目另有左滑引流（2026-11-19）：口令已存才露右侧引流按钮，点后以 a=queue 加进本待审清单。
   审核口令只第一次填、存本机 localStorage（aishop.reviewkey）。 */
window.selBait = false; try{ window.baitCount = parseInt(localStorage.getItem('aishop.baitcount')||'0',10)||0; }catch(e){ window.baitCount = 0; } if(window.paintBaitChip) window.paintBaitChip();
(function(){
  var API = 'https://ai.jpedu.asia/api/review';
  var KKEY = 'aishop.reviewkey';
  var BAR_MS = 5000;
  var baitData = null, baitLoading = false, bDrag = null, bSuppressUntil = 0;
  var hiddenUrls = new Set();
  var localQueued = [];
  var batch = [], barTimer = 0;
  var BAIT_ICON = '<svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="9"/><line x1="6" y1="6" x2="18" y2="18"/></svg>';
  var PASS_ICON = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 12a9 9 0 1 0 3-6.7"/><polyline points="3 4 3 9 8 9"/></svg>';
  function key(){ try { return (localStorage.getItem(KKEY) || '').replace(/[^\x21-\x7E]/g, ''); } catch(e){ return ''; } }
  function setKey(v){ try { if(v) localStorage.setItem(KKEY, v); else localStorage.removeItem(KKEY); } catch(e){} }
  function gname(g){
    if(g === 'blocked') return '已定点拉黑';
    if(typeof board !== 'undefined' && board && board.groups) for(var i = 0; i < board.groups.length; i++) if(board.groups[i].id === g) return board.groups[i].name;
    return g;
  }
  function visibleItems(){ return (baitData || []).filter(function(it){ return !hiddenUrls.has(it.url); }); }
  function pendingItems(){ return visibleItems().filter(function(it){ return it.s !== 'banned'; }); }
  function updateCount(){
    window.baitCount = pendingItems().length; window.baitLoaded = true; try{ localStorage.setItem('aishop.baitcount', String(window.baitCount)); }catch(e){}
    window.paintBaitChip();
    if(window.selBait){ var lc = document.getElementById('listCount'); if(lc) lc.textContent = '待审 ' + window.baitCount + ' 条'; }
  }
  window.paintBaitChip = function(){
    document.querySelectorAll('#categoryBar .cat-chip').forEach(function(x){
      if(x.dataset.cat === '__bait'){ x.classList.toggle('active', !!window.selBait); x.innerHTML = '引流 (<span class="chip-count">' + String(window.baitCount||0).padStart(2,'0') + '</span>)'; if(window.baitLoaded) x.classList.remove('chip-skel'); }
    });
  };
  window.baitExit = function(){
    var lt = document.getElementById('listTitle'); if(lt) lt.textContent = '10 大分组 · 真实报价明细';
    var ls = document.getElementById('listSub'); if(ls) ls.textContent = '按有货价格从低到高 · 含发卡平台标签、属性胶囊与同源商铺';
  };
  function keyBarHtml(){
    return '<div class="bait-keybar" id="baitKeyBar"><span>审核口令</span><input type="text" id="baitKeyInput" placeholder="填一次，本机记住" inputmode="text" autocomplete="off" autocapitalize="none" style="-webkit-text-security:disc"><button type="button" id="baitKeySave">保存</button></div>';
  }
  function bindKeyBar(){
    var b = document.getElementById('baitKeySave');
    if(b) b.onclick = function(){
      var v = (document.getElementById('baitKeyInput').value || '').trim();
      if(!v){ showToast('口令不能为空'); return; }
      setKey(v);
      var bar = document.getElementById('baitKeyBar'); if(bar) bar.remove();
      showToast('口令已保存，现在可以滑动审核');
    };
  }
  window.renderBaitView = function(){
    var box = document.getElementById('groups'); if(!box) return;
    document.getElementById('leaders').style.display = 'none';
    document.getElementById('featuredHint').style.display = 'none';
    document.getElementById('listTitle').textContent = '引流待审 · 人工终审';
    document.getElementById('listSub').textContent = '右滑 = 拉黑，永不进排序；左滑 = 恢复正常，回看板；提交后数秒内可撤销';
    window.paintBaitChip();
    if(baitData){ drawBait(box); return; }
    box.innerHTML = '<p class="sub">待审清单加载中…</p>';
    loadBait(true);
  };
  var baitRevErr = false;
  function loadBait(redraw){
    if(baitLoading) return; baitLoading = true;
    Promise.all([fetch('data/bait.json?t=' + Date.now(), {cache: 'no-store'}).then(function(r){ return r.json(); }), fetch('https://ai.jpedu.asia/api/reviews', {cache: 'no-store'}).then(function(r){ return r.ok ? r.json() : null; }).catch(function(){ return null; })]).then(function(res){
      baitRevErr = res[1] === null;
      var j = res[0], verdicts = res[1] || {};
      baitLoading = false;
      baitData = ((j && j.items) || []).filter(function(x){ var v = verdicts[x.url]; if(v && v.a === 'pass') return false; if(v && v.a === 'bait'){ x.s = 'banned'; x.b = '1'; } return true; });
      localQueued.forEach(function(q){
        if(baitData.some(function(x){ return x.url === q.url; })) return;
        var bi = baitData.findIndex(function(x){ return x.s === 'banned'; });
        if(bi < 0) baitData.push(q); else baitData.splice(bi, 0, q);
      });
      updateCount();
      if(redraw && window.selBait) drawBait(document.getElementById('groups'));
    }).catch(function(){
      baitLoading = false;
      if(redraw && window.selBait) document.getElementById('groups').innerHTML = '<p class="sub">待审清单没拉下来，检查网络后重新点一次「引流」页签</p>';
    });
  }
  function drawBait(box){
    var items = visibleItems();
    document.getElementById('listCount').textContent = '待审 ' + pendingItems().length + ' 条';
    var head = (key() ? '' : keyBarHtml()) + (baitRevErr ? '<p class="sub">终审服务暂不可用(502)，当前仅显示本地待审</p>' : '');
    if(!items.length){
      box.innerHTML = head + '<div class="site-list-group open"><div style="padding:15px"><div class="site-list-name">暂无待审条目</div><p class="sub" style="margin-top:6px">拦下的低价与定点拉黑复审都会出现在这里</p></div></div>';
      bindKeyBar(); return;
    }
    var seenBanned = false;
    var rows = items.map(function(it){
      if(it.s === 'banned'){
        var div = seenBanned ? '' : '<div class="bait-divider">已拉黑 · 左滑可恢复正常</div>';
        seenBanned = true;
        var btags = '<span class="attr-pill-tag tag-sold">已拉黑</span>'
          + (it.minq ? '<span class="attr-pill-tag tag-amber">' + it.minq + ' 个起购</span>' : '');
        return div + '<div class="bait-row banned" data-banned="1" data-burl="' + esc(it.url) + '">'
        + '<div class="bait-bg"><span class="bic bic-r">' + PASS_ICON + '</span></div>'
        + '<div class="bait-card"><div class="real-offer-row"><div class="offer-col-left"><span class="offer-price-val">' + fmtP(it.price) + '</span><span class="platform-source-badge">' + esc(it.platform) + '</span></div><div class="offer-col-mid"><div class="offer-item-title"><a href="' + esc(it.url) + '" target="_blank" rel="noopener">' + esc(it.title) + '</a></div><div class="offer-badges-line">' + btags + '</div><div class="shoprow"><span class="shopname">' + esc(it.shop) + '</span><span class="stk">' + stockTxt(it) + '</span></div></div></div></div>'
        + '</div>';
      }
      var tags = '<span class="attr-pill-tag ' + (it.s === 'blocked' ? 'tag-sold' : 'tag-amber') + '">' + (it.s === 'blocked' ? '机审拉黑 · 待复审' : '低价引流 · 待审') + '</span>'
        + '<span class="attr-pill-tag tag-gray">' + esc(gname(it.g)) + '</span>'
        + (it.minq ? '<span class="attr-pill-tag tag-amber">' + it.minq + ' 个起购</span>' : '');
      return '<div class="bait-row" data-burl="' + esc(it.url) + '">'
        + '<div class="bait-bg"><span class="bic bic-l">' + BAIT_ICON + '</span>'
        + '<span class="bic bic-r">' + PASS_ICON + '</span></div>'
        + '<div class="bait-card"><div class="real-offer-row"><div class="offer-col-left"><span class="offer-price-val">' + fmtP(it.price) + '</span><span class="platform-source-badge">' + esc(it.platform) + '</span></div><div class="offer-col-mid"><div class="offer-item-title"><a href="' + esc(it.url) + '" target="_blank" rel="noopener">' + esc(it.title) + '</a></div><div class="offer-badges-line">' + tags + '</div><div class="shoprow"><span class="shopname">' + esc(it.shop) + '</span><span class="stk">' + stockTxt(it) + '</span></div></div></div></div>'
        + '</div>';
    }).join('');
    box.innerHTML = head + '<div class="site-list-group open"><div class="site-list-offers">' + rows + '</div></div>';
    bindKeyBar();
  }
  function snapBait(row){
    var card = row.querySelector('.bait-card'); if(!card) return;
    var bg = row.querySelector('.bait-bg');
    if(bg){ bg.style.transition = 'width .38s cubic-bezier(.25, 1.35, .35, 1)'; bg.style.width = '0px'; }
    card.style.transition = 'transform .38s cubic-bezier(.25, 1.35, .35, 1)';
    card.style.transform = 'translate3d(0,0,0)';
    row.classList.remove('armed');
    delete row.dataset.dir;
  }
  /* ---------- 撤销条与攒批落库 ---------- */
  var undoEl = null, undoTxt = null;
  function ensureUndoBar(){
    if(undoEl) return;
    undoEl = document.createElement('div');
    undoEl.id = 'baitUndo';
    undoEl.innerHTML = '<span id="baitUndoTxt"></span><button type="button" id="baitUndoBtn">撤销</button>';
    document.body.appendChild(undoEl);
    undoTxt = undoEl.querySelector('#baitUndoTxt');
    undoEl.querySelector('#baitUndoBtn').addEventListener('click', undoBatch);
  }
  function actLabel(act){ return act === 'bait' ? '已拉黑' : '已恢复正常'; }
  function showUndoBar(act){
    ensureUndoBar();
    undoTxt.textContent = actLabel(act) + (batch.length > 1 ? ' · 共 ' + batch.length + ' 条' : '');
    undoEl.classList.add('show');
    clearTimeout(barTimer);
    barTimer = setTimeout(flushBatch, BAR_MS);
  }
  function hideUndoBar(){ if(undoEl) undoEl.classList.remove('show'); clearTimeout(barTimer); }
  function undoBatch(){
    var entries = batch; batch = [];
    hideUndoBar();
    entries.forEach(function(en){ hiddenUrls.delete(en.it.url); sendVerdict({it: en.it, act: 'clear'}); });
    updateCount();
    if(window.selBait) drawBait(document.getElementById('groups'));
    showToast('已撤销，结论未提交');
  }
  function flushBatch(){
    var entries = batch; batch = [];
    hideUndoBar();
    /* already sent immediately */
  }
  function sendVerdict(en){
    var it = en.it, act = en.act, k = key();
    fetch(API, {method: 'POST', headers: {'Content-Type': 'application/json', 'X-Review-Key': k}, body: JSON.stringify({u: it.url, a: act})})
    .then(function(r){ return r.json().then(function(j){ return {s: r.status, j: j}; }); })
    .then(function(res){
      if(res.s === 401){ setKey(''); restoreItem(it); if(window.selBait) window.renderBaitView(); showToast('口令不对，重新填一次'); return; }
      if(!res.j || !res.j.ok) throw new Error('HTTP '+res.s);
      baitData = baitData.filter(function(x){ return x.url !== it.url; });
      if(act === 'bait'){ it.s = 'banned'; it.b = '1'; baitData.push(it); }
      hiddenUrls.delete(it.url);
      updateCount();
      if(window.selBait) drawBait(document.getElementById('groups'));
    })
    .catch(function(e){ restoreItem(it); showToast('提交失败（'+(e&&e.message||e)+'），已恢复到待审'); });
  }
  function restoreItem(it){
    hiddenUrls.delete(it.url);
    updateCount();
    if(window.selBait) drawBait(document.getElementById('groups'));
  }
  /* 主看板左滑「引流」（ken 2026-11-19 定）：口令已存才渲染该按钮；点后这条加进
     引流待审（a=queue，refresh 合并为 b=0、不进看板），本机先隐藏，提交失败恢复 */
  window.queueBaitFromBoard = function(url, wrap){
    if(!key()){ showToast('先在引流页签填一次审核口令'); return; }
    var f = (typeof findItem === 'function') ? findItem(url) : null;
    if(!f){ showToast('没找到这条，刷新后再试'); return; }
    var it = f.it;
    var entry = {g: f.g.id, price: it.price, shop: it.shop, platform: it.platform, stock: (it.stock == null ? null : it.stock), title: it.title, url: it.url, s: 'pending', b: '0'};
    if(it.minq) entry.minq = it.minq;
    if(!localQueued.some(function(x){ return x.url === url; })) localQueued.push(entry);
    if(baitData && !baitData.some(function(x){ return x.url === url; })){
      var bi = baitData.findIndex(function(x){ return x.s === 'banned'; });
      if(bi < 0) baitData.push(entry); else baitData.splice(bi, 0, entry);
      updateCount();
    } else if(!baitData){ window.baitCount = (window.baitCount || 0) + 1; window.paintBaitChip(); }
    hiddenSet.add(url); saveHidden();
    if(wrap) wrap.remove();
    showToast('已加进引流待审');
    requestAnimationFrame(function(){ renderBoard(); });
    fetch(API, {method: 'POST', headers: {'Content-Type': 'application/json', 'X-Review-Key': key()}, body: JSON.stringify({u: url, a: 'queue'})})
    .then(function(r){ return r.json().then(function(j){ return {s: r.status, j: j}; }); })
    .then(function(res){
      if(res.s === 401){ setKey(''); throw new Error('key'); }
      if(!res.j || !res.j.ok) throw new Error('HTTP '+res.s);
    })
    .catch(function(){
      localQueued = localQueued.filter(function(x){ return x.url !== url; });
      if(baitData) baitData = baitData.filter(function(x){ return x.url !== url; });
      hiddenSet.delete(url); saveHidden();
      if(baitData) updateCount();
      if(!window.selBait) renderBoard();
      showToast('提交失败，已恢复到看板');
    });
  };
  /* ---------- 提交：飞出 + 收起补位 ---------- */
  function commit(row, act, dir){
    var url = row.dataset.burl;
    var it = null;
    (baitData || []).forEach(function(x){ if(x.url === url) it = x; });
    if(!it || hiddenUrls.has(url)) return;
    if(!key()){ snapBait(row); showToast('先填一次审核口令'); var inp = document.getElementById('baitKeyInput'); if(inp) inp.focus(); return; }
    hiddenUrls.add(url);
    batch.push({it: it, act: act}); sendVerdict({it: it, act: act});
    updateCount();
    showUndoBar(act);
    var card = row.querySelector('.bait-card');
    var bg = row.querySelector('.bait-bg');
    if(bg){
      bg.style.transition = 'width .25s ease';
      bg.style.left = '0px'; bg.style.right = '0px'; bg.style.width = 'auto';
      bg.querySelectorAll('.bic').forEach(function(s){ s.style.display = 'none'; });
    }
    var W = row.offsetWidth || 360;
    card.style.transition = 'transform .28s cubic-bezier(.35,.65,.25,1)';
    card.style.transform = 'translate3d(' + (dir > 0 ? (W + 60) : -(W + 60)) + 'px,0,0)';
    setTimeout(function(){
      if(!row.isConnected) return;
      var bg2 = row.querySelector('.bait-bg');
      setTimeout(function(){
        if(!row.isConnected) return;
        var H = row.offsetHeight;
        row.style.height = H + 'px';
        row.style.overflow = 'hidden';
        if(bg2){ bg2.style.transition = 'opacity .25s ease'; bg2.style.opacity = '0'; }
        requestAnimationFrame(function(){
          row.style.transition = 'height .3s ease, opacity .3s ease';
          row.style.height = '0px';
          row.style.opacity = '0';
        });
        setTimeout(function(){ if(row.isConnected) row.remove(); }, 320);
      }, 0);
    }, 140);
  }
  /* ---------- 手势：横向明显大于纵向才接管 ---------- */
  var box = document.getElementById('groups');
  if(box){
    box.addEventListener('pointerdown', function(e){
      if(!window.selBait || e.isPrimary === false || e.button !== 0) return;
      var card = e.target.closest('.bait-card');
      if(!card) return;
      var row = card.closest('.bait-row');
      bDrag = {id: e.pointerId, row: row, card: card, x: e.clientX, y: e.clientY, dx: 0, axis: null};
    }, true);
    box.addEventListener('pointermove', function(e){
      var g = bDrag;
      if(!g || e.pointerId !== g.id || !g.row.isConnected) return;
      var dx = e.clientX - g.x, dy = e.clientY - g.y;
      if(g.axis === null){
        if(Math.abs(dy) >= 10 && Math.abs(dy) >= Math.abs(dx)){ g.axis = 'y'; return; }
        if(Math.abs(dx) < 10 || Math.abs(dx) <= Math.abs(dy) * 1.5) return;
        g.axis = 'x';
        g.card.style.transition = 'none';
        try { g.card.setPointerCapture(g.id); } catch(_){}
      }
      if(g.axis !== 'x') return;
      if(e.cancelable) e.preventDefault();
      var W = g.row.offsetWidth || 360;
      g.dx = Math.max(-(W + 60), Math.min(W + 60, dx));
      if(!g.lock && Math.abs(g.dx) > 40) g.lock = g.dx > 0 ? 1 : -1;
      if(g.lock && Math.abs(dx) < 8) g.lock = 0;
      if(g.lock > 0) g.dx = Math.max(0, g.dx); else if(g.lock < 0) g.dx = Math.min(0, g.dx);
      if(g.row.dataset.banned === '1' && g.dx > 0) g.dx = 0;
      g.card.style.transform = 'translate3d(' + g.dx + 'px,0,0)';
      g.row.classList.toggle('armed', Math.abs(g.dx) > 40);
      var bgx = g.row.querySelector('.bait-bg');
      if(bgx){
        bgx.style.transition = 'none';
        if(g.dx > 0){
          g.row.dataset.dir = 'r';
          bgx.style.left = '0px'; bgx.style.right = 'auto';
          bgx.style.width = Math.max(0, g.dx - 8) + 'px';
        } else if(g.dx < 0){
          g.row.dataset.dir = 'l';
          bgx.style.right = '0px'; bgx.style.left = 'auto';
          bgx.style.width = Math.max(0, -g.dx - 8) + 'px';
        } else {
          bgx.style.width = '0px';
        }
      }
    }, true);
    function bFinish(e, cancelled){
      var g = bDrag;
      if(!g || e.pointerId !== g.id) return;
      bDrag = null;
      if(g.axis === 'x'){
        bSuppressUntil = performance.now() + 350;
        var W = g.row.offsetWidth || 360;
        if(!cancelled && g.dx >= W * 0.4){
          commit(g.row, 'bait', 1);
        } else if(!cancelled && g.dx <= -W * 0.4){
          commit(g.row, 'pass', -1);
        } else {
          snapBait(g.row);
        }
      }
      try { if(g.card.hasPointerCapture(g.id)) g.card.releasePointerCapture(g.id); } catch(_){}
    }
    box.addEventListener('pointerup', function(e){ bFinish(e, false); }, true);
    box.addEventListener('pointercancel', function(e){ bFinish(e, true); }, true);
    box.addEventListener('click', function(e){
      if(!window.selBait) return;
      if(performance.now() < bSuppressUntil){ e.preventDefault(); e.stopImmediatePropagation(); }
    }, true);
  }
  if('requestIdleCallback' in window) requestIdleCallback(()=>loadBait(false),{timeout:2500});
  else setTimeout(()=>loadBait(false),400);
})();

;

/* 长按禁原生菜单（ken 定版）：控件 contextmenu 全局委托拦截，输入区放行 */
document.addEventListener("contextmenu",function(e){if(e.target.closest("input,textarea,[contenteditable]"))return;if(e.target.closest("button,a,[role='button']"))e.preventDefault()});

