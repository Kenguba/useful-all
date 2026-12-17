/* shared source: 2fa early prefs (head boot). Loaded by BOTH the standalone
 * page (frontend/pages/2fa-auth/index.html) and the hub module — one copy. */
/* early prefs: Cookie A > local, applied before first paint to avoid flash */
(function(){try{
  var m=document.cookie.match(/(?:^|;\s*)A=(\d{3,4})(?:;|$)/), a=null;
  if(m){var v=m[1],t=parseInt(v.slice(2),10); if((v.charAt(1)==='0'||v.charAt(1)==='1'||v.charAt(1)==='2')&&t>=1&&t<=12) a={l:v.charAt(0),m:v.charAt(1),t:t};}
  var lt=null; try{var s=localStorage.getItem('2fa-aura-theme'); if(s!==null){var n=parseInt(s,10); if(n>=0&&n<=11) lt=n;} var lb=localStorage.getItem('2fa-aura-black'); if(!a&&lb==='1'){document.documentElement.setAttribute('data-dark','true'); document.documentElement.setAttribute('data-mode','black'); var mt2=document.querySelector('meta[name="theme-color"]'); if(mt2)mt2.setAttribute('content','#000000');}}catch(e){}
  var idx=a?a.t-1:(lt!==null?lt:11);
  document.documentElement.setAttribute('data-theme-idx', idx);
  if(a){document.documentElement.setAttribute('data-lang-init', a.l==='1'?'en':'zh'); if(a.m==='0'||a.m==='2'){document.documentElement.setAttribute('data-dark','true'); var mt=document.querySelector('meta[name="theme-color"]'); if(mt)mt.setAttribute('content',a.m==='2'?'#000000':'#090D16'); document.documentElement.setAttribute('data-mode',a.m==='2'?'black':(a.m==='0'?'dark':'light'));}}
}catch(e){}})();
