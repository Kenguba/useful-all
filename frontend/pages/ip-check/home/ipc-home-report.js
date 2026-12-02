/* 首页报告弹窗块（Batch C 懒加载）：报告卡构建 / 厂商·DNS·WebRTC 探针 / 原生画板截图与下载。
   由主脚本在「主检测完成」「指针悬停 / 按下快照钮」时预取加载，点开即开；上下文经 IPC.homeCtx 注入（主脚本闭包引用），
   探针走共享全局与 IPCData 既有口径，本块不另开探针路径。按当前视图 signal 登记，切走再切回会重新执行登记。 */
(function(){
"use strict";
const C=window.IPC&&window.IPC.homeCtx;if(!C)return;
if(window.IPC.home_report&&window.IPC.home_report.view===C.vsig)return;
const $=C.$,TD=C.TD,DYN=C.DYN,state=C.state,myIpState=C.myIpState,LLM_LISTS=C.LLM_LISTS,vsig=C.vsig,toast=C.toast,scoreLabel=C.scoreLabel,attrName=C.attrName,fmtTime=C.fmtTime,starMask=C.starMask,rptVisual=C.rptVisual,closeReportModal=C.closeReportModal,spaPush=C.spaPush,spaSaveY=C.spaSaveY;
let currentLang=C.lang;
const VENDORS=window.IPC_VENDORS;
const RPT_EYE_ON='<svg viewBox="0 0 24 24" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" style="width:17px;height:17px;stroke:#9aa1a9;fill:none"><path d="M1 12s4-7.5 11-7.5S23 12 23 12s-4 7.5-11 7.5S1 12 1 12z"/><circle cx="12" cy="12" r="3"/></svg>';
const RPT_EYE_OFF='<svg viewBox="0 0 24 24" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" style="width:17px;height:17px;stroke:#9aa1a9;fill:none"><path d="M17.94 17.94A10.6 10.6 0 0 1 12 19.5c-7 0-11-7.5-11-7.5a17.6 17.6 0 0 1 4.06-4.44M9.9 4.24A9.5 9.5 0 0 1 12 4.5c7 0 11 7.5 11 7.5a17.7 17.7 0 0 1-2.16 3.19M14.12 14.12A3 3 0 1 1 9.88 9.88"/><path d="M1 1l22 22"/></svg>';
let rptVis={v4:true,v6:true,ip:true};
let rptIps={v4:"",v6:"",ip:""};
const rptKv=(label,val)=>"<div class='rpt-kv-row'><span class='rpt-kv-label'>"+label+"</span><span class='rpt-kv-val'>"+val+"</span></div>";
const rptBdg=(txt,cls)=>"<span class='rpt-badge "+cls+"'>"+txt+"</span>";
const rptSkl=w=>"<span class='geo-skl rpt-skl-line' style='width:"+w+"px'></span>";
function rptIpCard(key,label,ip,cc,loc){
  const vis=rptVis[key];
  return "<article class='rpt-card'><div class='rpt-ip-top'><span class='rpt-ip-label'>"+label+"</span><button type='button' class='rpt-eye rpt-nocap' data-eye='"+key+"'>"+(vis?RPT_EYE_ON:RPT_EYE_OFF)+"</button></div><div class='rpt-ip-main'>"+(cc?"<span class='flag-badge'>"+flagImg(cc)+"</span>":"")+"<span class='rpt-ip-val"+(vis?"":" masked")+"' data-ipval='"+key+"'>"+(vis?escapeHtml(ip):starMask(ip))+"</span></div>"+(loc?"<div class='rpt-ip-loc'>"+escapeHtml(loc)+"</div>":"")+"</article>";
}
function rptIpNone(label){
  return "<article class='rpt-card'><div class='rpt-ip-top'><span class='rpt-ip-label'>"+label+"</span></div><div class='rpt-ip-main'><span class='rpt-ip-none'>"+TD("rptNotDetected")+"</span></div></article>";
}
function fillTrustHtml(d){
  if(d.score==null)return "<span class='geo-skl rpt-skl-block' style='width:120px'></span><span class='geo-skl rpt-skl-block' style='width:180px'></span>";
  const s=d.score,trust=100-s,idx=s<=10?0:s<=25?1:s<=40?2:s<=60?3:s<=80?4:5;
  const col=idx<=1?"#16A34A":idx===2?"#D97706":"#DC2626";
  const glow=idx<=1?"rgba(22,163,74,.38)":idx===2?"rgba(217,119,6,.38)":"rgba(220,38,38,.38)";
  return "<div class='rpt-trust-num'>"+trust+"</div><div class='rpt-trust-desc' style='color:"+col+"'>"+scoreLabel(s)+"</div><div class='rpt-trust-sub'>"+DYN.rptTrustSub[currentLang][idx]+"</div>"
    +"<div class='rpt-spectrum'><div class='rpt-spectrum-track'></div><div class='rpt-spectrum-ptr' style='left:"+Math.min(97,Math.max(3,trust))+"%;border-color:"+col+";box-shadow:0 0 0 2px #fff,0 2px 8px "+glow+",0 1px 3px rgba(0,0,0,.15)'></div></div><div class='rpt-spectrum-labels'><span>0 "+(currentLang==="zh"?"高危":"High risk")+"</span><span>25</span><span>50</span><span>75</span><span>100 "+(currentLang==="zh"?"可信":"Trusted")+"</span></div>";
}
function attrValHtml(d){
  return d.tagsFinal?escapeHtml(attrName(d))+(d.native==null?"":" · "+(d.native?TD("nativeIp"):TD("broadcastIp"))):rptSkl(90);
}
function updateReportDynamic(d){
  if(!$("reportModalBackdrop").classList.contains("open"))return;
  const tb=$("rptTrustBody");if(tb)tb.innerHTML=fillTrustHtml(d);
  const av=$("rptAttrVal");if(av)av.innerHTML=attrValHtml(d);
  fitReportScale();
  scheduleReportImage();
}
function fitReportScale(){
  const wrap=$("reportScaleWrap"),board=$("reportRoot");
  if(!wrap||!board||!board.innerHTML)return;
  const w=wrap.clientWidth||1000;
  const s=Math.min(1,w/1000);
  board.style.transform="scale("+s+")";
  wrap.style.height=(board.offsetHeight*s)+"px";
}
function buildReport(){
  const d=state.data;if(!d)return;
  rptShot.active=false;
  rptIps={v4:myIpState.v4||"",v6:myIpState.v6||"",ip:d.ip||""};
  rptVis={v4:myIpState.vis4!==false,v6:myIpState.vis6!==false,ip:state.ipVisible!==false};
  const place=[d.country,d.region,d.city].filter(Boolean).join(", ");
  const selfCc=ip=>ip&&ip===d.ip?d.cc:"";
  const selfLoc=ip=>ip&&ip===d.ip?place:"";
  const supN=VENDORS.filter(v=>(LLM_LISTS[v.name]||[]).includes(d.cc)).length;
  const supCls=supN===4?"ok":supN===0?"bad":"warn";
  const supTxt=supN===4?TD("rptRegionAll"):supN===0?TD("rptRegionNone"):TD("rptRegionPart")+" · "+supN+"/4";
  const orgTxt=((d.asnHolder||"")+" "+(d.asnName||"")+" "+(d.isp||"")+" "+(d.netname||"")+" "+(d.host||"")).toLowerCase();
  const hitV=/vpn|nord|expressvpn|surfshark|mullvad/.test(orgTxt),hitP=/proxy/.test(orgTxt),hitT=/\btor\b|torproject/.test(orgTxt);
  const det=hit=>hit?rptBdg(TD("rptDetected"),"warn"):rptBdg(TD("rptNotDetected"),"ok");
  const bl=d.bl;
  const abuse=bl&&bl.checked>0?(bl.hits>0?rptBdg(TD("rptAbuseHit")+" "+bl.hits,"bad"):rptBdg(TD("rptAbuseNone"),"ok")):rptBdg(TD("rptNotTested"),"gray");
  let h="";
  h+="<div class='rpt-board-head'><div><div class='rpt-title'>"+TD("rptTitle")+"</div><div class='rpt-sub'>"+TD("rptSub")+"</div></div><div class='rpt-head-btns rpt-nocap'><button type='button' class='rpt-confirm rpt-nocap' id='rptConfirmBtn'>"+TD("rptConfirm")+"</button><button type='button' class='rpt-close rpt-nocap' id='rptCloseBtn'>✕</button></div></div>";
  h+="<div class='rpt-grid'>";
  h+=rptIps.v4?rptIpCard("v4",TD("rptLocal4"),rptIps.v4,selfCc(rptIps.v4),selfLoc(rptIps.v4)):rptIpNone(TD("rptLocal4"));
  h+=rptIps.v6?rptIpCard("v6",TD("rptLocal6"),rptIps.v6,selfCc(rptIps.v6),selfLoc(rptIps.v6)):rptIpNone(TD("rptLocal6"));
  h+=rptIpCard("ip",TD("rptTarget"),rptIps.ip,d.cc,place);
  h+="<div class='rpt-card'><div class='rpt-card-title'>"+TD("rptTrust")+" <span class='rpt-muted'>TRUST SCORE</span></div><div id='rptTrustBody'>"+fillTrustHtml(d)+"</div>"
    +"<div class='rpt-divider'></div>"+rptKv(TD("rptRegion"),rptBdg(supTxt,supCls))+"</div>";
  h+="<div class='rpt-card'><div class='rpt-card-title'>"+TD("rptAttrT")+"</div>"
    +rptKv(TD("rptCountry"),(d.cc?"<span class='flag-badge'>"+flagImg(d.cc)+"</span>":"")+escapeHtml(d.country||"—"))
    +rptKv(TD("rptCity"),escapeHtml(d.city||d.region||"—"))
    +"<div class='rpt-kv-row'><span class='rpt-kv-label'>"+TD("rptIpAttr")+"</span><span class='rpt-kv-val' id='rptAttrVal'>"+attrValHtml(d)+"</span></div>"
    +rptKv("ASN",escapeHtml(d.asn||"—"))
    +rptKv(TD("rptCarrier"),escapeHtml(d.asnHolder||d.isp||"—"))+"</div>";
  h+="<div class='rpt-card'><div class='rpt-card-title'>"+TD("rptSecT")+"</div>"
    +rptKv("VPN",det(hitV))+rptKv(TD("rptProxy"),det(hitP))+rptKv("Tor",det(hitT))+rptKv(TD("rptCrawler"),rptBdg(TD("rptNotTested"),"gray"))+rptKv(TD("rptAbuse"),abuse)+"</div>";
  h+="<div class='rpt-card'><div class='rpt-card-title'>"+TD("rptAvailT")+"</div>";
  VENDORS.forEach((v,i)=>{
    const ok=(LLM_LISTS[v.name]||[]).includes(d.cc);
    h+="<div class='rpt-vendor'><span class='vendor-ic vi-"+v.name.toLowerCase()+"'>"+v.icon+"</span><span class='rpt-vendor-name'>"+v.name+"<span class='rpt-vendor-by'>"+v.by+"</span></span><span class='rpt-vendor-right'><span class='rpt-lat' id='rptLat"+i+"'>"+((rptData.vendors&&rptData.vendors[i]!=null)?escapeHtml(rptData.vendors[i]):rptSkl(40))+"</span>"+rptBdg(ok?TD("rptOk"):TD("rptNo"),ok?"ok":"bad")+"</span></div>";
  });
  h+=rptKv(TD("rptSummary"),rptBdg(supN+"/4 "+(currentLang==="zh"?"家可用":"available"),supCls))+"</div>";
  h+="<div class='rpt-card'><div class='rpt-card-title'>"+TD("rptDnsT")+"</div>"
    +rptKv(TD("rptDnsStatus"),"<span id='rptDnsStatus'>"+(rptData.dns?rptData.dns.status:rptSkl(80))+"</span>")
    +rptKv(TD("rptDnsProto"),"<span id='rptDnsProto'>"+(rptData.dns?rptData.dns.proto:rptSkl(110))+"</span>")
    +rptKv(TD("rptDnsUp"),"<span id='rptDnsUp'>"+(rptData.dns?rptData.dns.up:rptSkl(90))+"</span>")
    +rptKv(TD("rptDnsEdns"),"<span id='rptDnsEdns'>"+(rptData.dns?rptData.dns.edns:rptSkl(70))+"</span>")+"</div>";
  h+="<div class='rpt-card'><div class='rpt-card-title'>"+TD("rptRtcT")+"</div>"
    +rptKv(TD("rptRtcStatus"),"<span id='rptRtcStatus'>"+(rptData.rtc?rptData.rtc.status:rptSkl(80))+"</span>")
    +rptKv(TD("rptRtcStun"),"<span id='rptRtcStun'>"+(rptData.rtc?rptData.rtc.stun:rptSkl(90))+"</span>")
    +rptKv(TD("rptRtcMdns"),"<span id='rptRtcMdns'>"+(rptData.rtc?rptData.rtc.mdns:rptSkl(100))+"</span>")
    +rptKv(TD("rptRtcTurn"),"<span id='rptRtcTurn'>"+(rptData.rtc?rptData.rtc.turn:rptSkl(70))+"</span>")+"</div>";
  h+="</div>";
  h+="<div class='rpt-foot'>IPPure · ip.jpedu.asia · "+fmtTime(new Date())+"</div>";
  $("reportRoot").innerHTML=h;
  $("rptConfirmBtn").addEventListener("click",captureReport);
  $("rptCloseBtn").addEventListener("click",closeReportModal);
  startReportProbes(true);
  requestAnimationFrame(fitReportScale);
}
const rptData={ip:"",vendors:null,dns:null,rtc:null};
const rptRun={vendors:0,dns:0,rtc:0,rtcActive:false};
function rptRefit(){if($("reportModalBackdrop").classList.contains("open"))fitReportScale();scheduleReportImage()}
function paintRptVendors(){
  if(!rptData.vendors)return;
  VENDORS.forEach((v,i)=>{const el=$("rptLat"+i);if(el&&rptData.vendors[i]!=null)el.textContent=rptData.vendors[i]});
}
function paintRptDns(){
  const c=rptData.dns;if(!c)return;
  const set=(id,html)=>{const e=$(id);if(e)e.innerHTML=html};
  set("rptDnsStatus",c.status);set("rptDnsProto",c.proto);set("rptDnsUp",c.up);set("rptDnsEdns",c.edns);
}
function paintRptRtc(){
  const c=rptData.rtc;if(!c)return;
  const set=(id,html)=>{const e=$(id);if(e)e.innerHTML=html};
  set("rptRtcStatus",c.status);set("rptRtcStun",c.stun);set("rptRtcMdns",c.mdns);set("rptRtcTurn",c.turn);
}
function probeVendors(){
  const seq=++rptRun.vendors;
  const hosts={ChatGPT:"chatgpt.com",Claude:"claude.ai",Gemini:"gemini.google.com",Grok:"grok.com"};
  VENDORS.forEach((v,i)=>{
    const t0=performance.now();
    const ctl=new AbortController();const tm=setTimeout(()=>ctl.abort(),6000);
    fetch("https://"+hosts[v.name]+"/favicon.ico",{mode:"no-cors",cache:"no-store",signal:ctl.signal})
      .then(()=>{clearTimeout(tm);return Math.max(1,Math.round(performance.now()-t0))+"ms"})
      .catch(()=>{clearTimeout(tm);return TD("rptLatFail")})
      .then(val=>{
        if(seq!==rptRun.vendors||(vsig&&vsig.aborted))return;
        if(!rptData.vendors)rptData.vendors=[null,null,null,null];
        rptData.vendors[i]=val;
        paintRptVendors();rptRefit();
      });
  });
}
/* DNS 泄露主检测（权威日志法）：页面生成随机令牌，触发浏览器解析 leak 子域名，
   新加坡机上的权威服务记录来查询的解析器出口 IP 与 EDNS 子网；无记录时回退 DoH 法 */
const DNSLEAK_API="https://word.jpedu.asia/dnsleak/result?token=";
const DNSLEAK_ZONE="leak.jpedu.asia";
async function probeDnsAuth(ms){
  const token=dnsleakToken();
  dnsleakTrigger(token);
  const t0=performance.now();let found=null;
  while(performance.now()-t0<ms){
    await new Promise(r=>setTimeout(r,800));
    try{
      const j=await fetchJSON(DNSLEAK_API+encodeURIComponent(token),2500);
      if(j&&j.count>0){found=j;if(performance.now()-t0>2800)break}
    }catch(e){}
  }
  return found;
}
async function probeDns(){
  const seq=++rptRun.dns;
  let auth=null;
  try{auth=await probeDnsAuth(6500)}catch(e){}
  if(seq!==rptRun.dns)return;
  if(auth&&auth.queries&&auth.queries.length){
    const ips=[];let ecs="";
    auth.queries.forEach(q=>{if(!ips.includes(q.ip))ips.push(q.ip);if(!ecs&&q.ecs)ecs=q.ecs});
    const ups=[];
    for(const ip of ips.slice(0,3)){
      let place="";
      try{const g=await srcIpWho(ip).catch(()=>null);if(g)place=" · "+[g.country,g.city].filter(Boolean).join(" ")}catch(e){}
      ups.push(escapeHtml(ip+place));
    }
    if(seq!==rptRun.dns)return;
    let leak=false;
    try{
      const exitIp=(state.data&&state.data.ip)||myIpState.v4||"";
      if(exitIp&&!ips.includes(exitIp)){
        const eg=await srcIpWho(exitIp).catch(()=>null);
        if(eg&&eg.cc){
          for(const ip of ips){
            const g=await srcIpWho(ip).catch(()=>null);
            if(g&&g.cc&&g.cc!==eg.cc){leak=true;break}
          }
        }
      }
    }catch(e){}
    if(seq!==rptRun.dns)return;
    const status=ecs?rptBdg(TD("rptDnsExposed"),"warn"):(leak?rptBdg(TD("rptDnsLeak"),"warn"):rptBdg(TD("rptDnsNoLeak"),"ok"));
    rptData.dns={status:status,proto:TD("rptDnsAuthProto"),up:ups.join("、"),edns:ecs?escapeHtml(ecs):TD("rptEdnsNone")};
    paintRptDns();rptRefit();return;
  }
  probeDnsLegacy(seq);
}
async function probeDnsLegacy(seq){
  try{
    const j=await fetchJSON("https://dns.google/resolve?name=o-o.myaddr.l.google.com&type=TXT",6000);
    const txt=((j&&j.Answer)||[]).filter(a=>a.type===16).map(a=>String(a.data).replace(/"/g,"")).join(" ");
    if(!txt)throw new Error("empty");
    const ecs=(txt.match(/edns-client-subnet\s+([0-9a-fA-F:.\/]+)/)||[])[1]||"";
    const rip=(txt.match(/(\d{1,3}(?:\.\d{1,3}){3})/)||[])[1]||"";
    let up=TD("rptUnknown");
    if(rip){
      let place="";
      try{const g=await srcIpWho(rip).catch(()=>null);if(g)place=" · "+[g.country,g.city].filter(Boolean).join(" ")}catch(e){}
      up=escapeHtml(rip+place);
    }
    if(seq!==rptRun.dns)return;
    rptData.dns=ecs
      ?{status:rptBdg(TD("rptDnsExposed"),"warn"),proto:"DoH (DNS over HTTPS)",up:up,edns:escapeHtml(ecs)}
      :{status:rptBdg(TD("rptDnsSafe"),"ok"),proto:"DoH (DNS over HTTPS)",up:up,edns:TD("rptEdnsNone")};
    paintRptDns();rptRefit();
  }catch(e){
    if(seq!==rptRun.dns||rptData.dns)return;
    const u=TD("rptUnknown");
    rptData.dns={status:u,proto:u,up:u,edns:u};
    paintRptDns();rptRefit();
  }
}
function probeRtcFill(){
  if(rptRun.rtcActive)return;
  rptRun.rtcActive=true;
  const seq=++rptRun.rtc;
  const found=[];let done=false;let pc=null;
  const finish=()=>{
    if(done)return;done=true;rptRun.rtcActive=false;
    if(pc){try{pc.close()}catch(_){}pc=null}rptRun.pc=null;
    if(seq!==rptRun.rtc)return;
    const srflx=found.filter(c=>c.typ==="srflx").map(c=>c.addr);
    const relay=found.filter(c=>c.typ==="relay");
    const mdns=found.some(c=>c.mdns);
    const hostRaw=found.some(c=>c.typ==="host"&&!c.mdns);
    rptData.rtc={
      status:found.length?rptBdg(TD("rptRtcFound")+" · "+found.length,"warn"):rptBdg(TD("rptRtcNoneF"),"ok"),
      stun:srflx.length?escapeHtml(srflx.join(", ")):TD("rptNone"),
      mdns:mdns?TD("rptMdnsOn"):hostRaw?TD("rptMdnsOff"):TD("rptNone"),
      turn:relay.length?rptBdg(TD("rptTurnFound"),"warn"):TD("rptNone")
    };
    paintRptRtc();rptRefit();
  };
  try{
    pc=new RTCPeerConnection({iceServers:[{urls:["stun:stun.l.google.com:19302","stun:stun1.l.google.com:19302","stun:stun.cloudflare.com:3478","stun:stun.nextcloud.com:443"]}]});
    rptRun.pc=pc;
    pc.createDataChannel("x");
    pc.onicecandidate=e=>{
      if(!e.candidate){finish();return}
      const parts=(e.candidate.candidate||"").split(" ");
      const addr=parts[4],typ=parts[7]||"";
      if(addr)found.push({addr:addr,typ:typ,mdns:addr.includes(".local")});
    };
    pc.onicegatheringstatechange=()=>{if(pc&&pc.iceGatheringState==="complete")finish()};
    pc.createOffer().then(o=>pc&&pc.setLocalDescription(o)).catch(finish);
    setTimeout(finish,4500);
  }catch(e){finish()}
}
function startReportProbes(verify){
  if(verify||!rptData.vendors)probeVendors();
  if(verify||!rptData.dns)probeDns();
  probeRtcFill();
}
function reportPrefetch(d){
  if(!d||!d.ip)return;
  if(rptData.ip!==d.ip){
    rptData.ip=d.ip;rptData.vendors=null;rptData.dns=null;rptData.rtc=null;
    rptRun.vendors++;rptRun.dns++;rptRun.rtc++;
  }
  startReportProbes(false);
}
function closeReportSilent(){rptShot.active=false;C.spaState().rpt=false;spaSaveY();rptVisual(false)}
/* 原生迷你渲染：浏览器负责排版（克隆体已在文档中完成布局），这里只把每个盒子的
   背景/渐变/边框/阴影/文字/图片/SVG 按最终几何位置画到 canvas 上，替代 html2canvas */
function rrPath(ctx,x,y,w,h,radii){
  const r=radii;
  ctx.beginPath();
  ctx.moveTo(x+r[0],y);
  ctx.lineTo(x+w-r[1],y);ctx.arcTo(x+w,y,x+w,y+r[1],r[1]);
  ctx.lineTo(x+w,y+h-r[2]);ctx.arcTo(x+w,y+h,x+w-r[2],y+h,r[2]);
  ctx.lineTo(x+r[3],y+h);ctx.arcTo(x,y+h,x,y+h-r[3],r[3]);
  ctx.lineTo(x,y+r[0]);ctx.arcTo(x,y,x+r[0],y,r[0]);
  ctx.closePath();
}
function parseRadii(cs,w,h){
  const parts=(cs.borderRadius||"0px").split(" ").map(v=>{
    if(v.endsWith("%"))return parseFloat(v)/100*Math.min(w,h);
    return parseFloat(v)||0;
  });
  let r;
  if(parts.length===1)r=[parts[0],parts[0],parts[0],parts[0]];
  else if(parts.length===2)r=[parts[0],parts[1],parts[0],parts[1]];
  else if(parts.length===3)r=[parts[0],parts[1],parts[2],parts[1]];
  else r=parts.slice(0,4);
  // CSS 角重叠规则：相邻圆角之和超过边长时等比缩小，否则 arcTo 会画出溢出盒子的怪路径
  let f=1;
  const sums=[[r[0]+r[1],w],[r[1]+r[2],h],[r[2]+r[3],w],[r[3]+r[0],h]];
  for(const [s,len] of sums){if(s>0&&len>0)f=Math.min(f,len/s)}
  if(f<1)r=r.map(v=>v*f);
  return r;
}
function loadPaintImg(src,cors){
  return new Promise(res=>{
    const im=new Image();
    if(cors)im.crossOrigin="anonymous";
    im.onload=()=>res(im);
    im.onerror=()=>res(null);
    im.src=src;
  });
}
async function svgPaintImage(sv){
  try{
    const cl=sv.cloneNode(true);
    const r=sv.getBoundingClientRect();
    // 百分比宽高的 SVG 作图片时没有固有尺寸，显式给像素尺寸让 viewBox 正确映射
    cl.setAttribute("width",Math.max(1,Math.round(r.width*3)));
    cl.setAttribute("height",Math.max(1,Math.round(r.height*3)));
    const xml=new XMLSerializer().serializeToString(cl);
    const url=URL.createObjectURL(new Blob([xml],{type:"image/svg+xml;charset=utf-8"}));
    const im=await loadPaintImg(url,false);
    URL.revokeObjectURL(url);
    return im;
  }catch(e){return null}
}
async function paintBoardNative(board,scale){
  const W=board.offsetWidth,H=board.offsetHeight;
  const cv=document.createElement("canvas");
  cv.width=Math.round(W*scale);cv.height=Math.round(H*scale);
  const ctx=cv.getContext("2d");
  ctx.scale(scale,scale);
  ctx.fillStyle=getComputedStyle(document.documentElement).getPropertyValue("--page-bg").trim()||"#EEF6FA";
  ctx.fillRect(0,0,W,H);
  const jobs=[];
  board.querySelectorAll("img").forEach(im=>{
    const src=im.currentSrc||im.src;
    if(src)jobs.push(loadPaintImg(src,true).then(p=>{im.__pimg=p}));
  });
  board.querySelectorAll("svg").forEach(sv=>{
    jobs.push(svgPaintImage(sv).then(p=>{sv.__pimg=p}));
  });
  await Promise.all(jobs);
  const bRect=board.getBoundingClientRect();
  const rel=r=>({x:r.left-bRect.left,y:r.top-bRect.top,w:r.width,h:r.height});
  function shadowPass(cs,x,y,w,h,radii){
    const sh=cs.boxShadow;
    if(!sh||sh==="none")return;
    const list=[];let depth=0,cur="";
    for(const ch of sh){if(ch==="(")depth++;if(ch===")")depth--;if(ch===","&&depth===0){list.push(cur);cur=""}else cur+=ch}
    if(cur)list.push(cur);
    for(let i=list.length-1;i>=0;i--){
      const m=list[i].trim().match(/^(rgba?\([^)]*\)|#[0-9a-fA-F]+)\s+(-?[\d.]+)px\s+(-?[\d.]+)px\s+([\d.]+)px/);
      if(!m)continue;
      ctx.save();
      ctx.shadowColor=m[1];
      ctx.shadowOffsetX=parseFloat(m[2]);ctx.shadowOffsetY=parseFloat(m[3]);
      ctx.shadowBlur=parseFloat(m[4]);
      ctx.fillStyle=m[1];
      rrPath(ctx,x,y,w,h,radii);ctx.fill();
      ctx.restore();
    }
  }
  function paintBox(el,cs,rect){
    const {x,y,w,h}=rect;if(w<=0||h<=0)return;
    const radii=parseRadii(cs,w,h);
    shadowPass(cs,x,y,w,h,radii);
    const bgc=cs.backgroundColor;
    if(bgc&&bgc!=="rgba(0, 0, 0, 0)"&&bgc!=="transparent"){
      ctx.fillStyle=bgc;rrPath(ctx,x,y,w,h,radii);ctx.fill();
    }
    const bgi=cs.backgroundImage;
    if(bgi&&bgi.indexOf("linear-gradient")===0){
      const inner=bgi.slice(bgi.indexOf("(")+1,bgi.lastIndexOf(")"));
      const parts=[];let depth=0,cur="";
      for(const ch of inner){if(ch==="(")depth++;if(ch===")")depth--;if(ch===","&&depth===0){parts.push(cur.trim());cur=""}else cur+=ch}
      if(cur)parts.push(cur.trim());
      let angle=180;let startIdx=0;
      if(/deg$/.test(parts[0])){angle=parseFloat(parts[0]);startIdx=1}
      else if(parts[0].indexOf("to ")===0){angle={["to right"]:90,["to bottom"]:180,["to left"]:270,["to top"]:0}[parts[0]]||180;startIdx=1}
      let x0,y0,x1,y1;
      if(angle===90){x0=x;y0=y;x1=x+w;y1=y}
      else if(angle===270){x0=x+w;y0=y;x1=x;y1=y}
      else if(angle===0){x0=x;y0=y+h;x1=x;y1=y}
      else{x0=x;y0=y;x1=x;y1=y+h}
      const g=ctx.createLinearGradient(x0,y0,x1,y1);
      const stops=parts.slice(startIdx);
      stops.forEach((st,i)=>{
        const mm=st.match(/^(rgba?\([^)]*\)|#[0-9a-fA-F]+)\s*([\d.]+%)?$/);
        if(!mm)return;
        const pos=mm[2]?parseFloat(mm[2])/100:(stops.length===1?0:i/(stops.length-1));
        try{g.addColorStop(Math.min(1,Math.max(0,pos)),mm[1])}catch(e){}
      });
      ctx.fillStyle=g;rrPath(ctx,x,y,w,h,radii);ctx.fill();
    }
    const bw=[parseFloat(cs.borderTopWidth)||0,parseFloat(cs.borderRightWidth)||0,parseFloat(cs.borderBottomWidth)||0,parseFloat(cs.borderLeftWidth)||0];
    const bc=[cs.borderTopColor,cs.borderRightColor,cs.borderBottomColor,cs.borderLeftColor];
    const solid=cs.borderTopStyle==="solid"||cs.borderTopStyle==="none";
    if(solid&&bw[0]>0&&bw[0]===bw[1]&&bw[1]===bw[2]&&bw[2]===bw[3]&&bc[0]===bc[1]&&bc[1]===bc[2]&&bc[2]===bc[3]){
      ctx.strokeStyle=bc[0];ctx.lineWidth=bw[0];
      rrPath(ctx,x+bw[0]/2,y+bw[0]/2,w-bw[0],h-bw[0],radii.map(r=>Math.max(0,r-bw[0]/2)));
      ctx.stroke();
    }else{
      if(bw[0]>0&&cs.borderTopStyle==="solid"){ctx.fillStyle=bc[0];ctx.fillRect(x,y,w,bw[0]);}
      if(bw[2]>0&&cs.borderBottomStyle==="solid"){ctx.fillStyle=bc[2];ctx.fillRect(x,y+h-bw[2],w,bw[2]);}
      if(bw[3]>0&&cs.borderLeftStyle==="solid"){ctx.fillStyle=bc[3];ctx.fillRect(x,y,bw[3],h);}
      if(bw[1]>0&&cs.borderRightStyle==="solid"){ctx.fillStyle=bc[1];ctx.fillRect(x+w-bw[1],y,bw[1],h);}
    }
  }
  function paintTextNode(node,parentEl){
    const text=node.nodeValue;
    if(!text||!text.trim())return;
    const cs=getComputedStyle(parentEl);
    ctx.fillStyle=cs.color;
    ctx.font=cs.fontWeight+" "+cs.fontSize+" "+cs.fontFamily;
    try{ctx.letterSpacing=cs.letterSpacing==="normal"?"0px":cs.letterSpacing}catch(e){}
    ctx.textBaseline="alphabetic";
    const range=document.createRange();
    let pos=0;
    while(pos<text.length){
      range.setStart(node,pos);range.setEnd(node,text.length);
      const full=range.getClientRects();
      if(full.length===1){
        const r0=rel(full[0]),frag=text.slice(pos);
        const m=ctx.measureText(frag);
        const asc=m.fontBoundingBoxAscent||parseFloat(cs.fontSize)*0.8;
        ctx.fillText(frag,r0.x,r0.y+asc);
        break;
      }
      range.setStart(node,pos);range.setEnd(node,pos+1);
      const first=range.getClientRects();
      if(!first.length){pos++;continue}
      const top0=first[first.length-1].top;
      let lo=pos+1,hi=text.length,end=pos+1;
      while(lo<=hi){
        const mid=(lo+hi)>>1;
        range.setStart(node,pos);range.setEnd(node,mid);
        const rs=range.getClientRects();
        if(rs.length&&rs[rs.length-1].top===top0){end=mid;lo=mid+1}else{hi=mid-1}
      }
      range.setStart(node,pos);range.setEnd(node,end);
      const lr=range.getClientRects();
      if(lr.length){
        const r0=rel(lr[0]),frag=text.slice(pos,end);
        const m=ctx.measureText(frag);
        const asc=m.fontBoundingBoxAscent||parseFloat(cs.fontSize)*0.8;
        ctx.fillText(frag,r0.x,r0.y+asc);
      }
      pos=end;
    }
    try{ctx.letterSpacing="0px"}catch(e){}
  }
  function paintLeafEllipsis(el,cs,rect){
    const text=el.textContent||"";
    ctx.fillStyle=cs.color;
    ctx.font=cs.fontWeight+" "+cs.fontSize+" "+cs.fontFamily;
    try{ctx.letterSpacing=cs.letterSpacing==="normal"?"0px":cs.letterSpacing}catch(e){}
    let t=text;
    const maxW=rect.w;
    if(ctx.measureText(t).width>maxW){
      let lo=0,hi=text.length,best=0;
      while(lo<=hi){
        const mid=(lo+hi)>>1;
        if(ctx.measureText(text.slice(0,mid)+"…").width<=maxW){best=mid;lo=mid+1}else{hi=mid-1}
      }
      t=text.slice(0,best)+"…";
    }
    const m=ctx.measureText(t);
    const asc=m.fontBoundingBoxAscent||parseFloat(cs.fontSize)*0.8;
    ctx.textBaseline="alphabetic";
    ctx.fillText(t,rect.x,rect.y+asc);
    try{ctx.letterSpacing="0px"}catch(e){}
  }
  function walk(el){
    const cs=getComputedStyle(el);
    if(cs.display==="none"||cs.visibility==="hidden")return;
    const rect=rel(el.getBoundingClientRect());
    const tag=el.tagName.toLowerCase();
    if(tag==="img"){
      if(el.__pimg){ctx.save();rrPath(ctx,rect.x,rect.y,rect.w,rect.h,parseRadii(cs,rect.w,rect.h));ctx.clip();ctx.drawImage(el.__pimg,rect.x,rect.y,rect.w,rect.h);ctx.restore()}
      return;
    }
    if(tag==="svg"){
      if(el.__pimg)ctx.drawImage(el.__pimg,rect.x,rect.y,rect.w,rect.h);
      return;
    }
    paintBox(el,cs,rect);
    const clipIt=cs.overflow==="hidden"||cs.overflowX==="hidden"||cs.overflowY==="hidden";
    if(clipIt){ctx.save();rrPath(ctx,rect.x,rect.y,rect.w,rect.h,parseRadii(cs,rect.w,rect.h));ctx.clip()}
    if(cs.textOverflow==="ellipsis"&&cs.whiteSpace==="nowrap"&&el.children.length===0&&el.scrollWidth>el.clientWidth+1){
      paintLeafEllipsis(el,cs,rect);
    }else{
      for(const node of el.childNodes){
        if(node.nodeType===3)paintTextNode(node,el);
        else if(node.nodeType===1)walk(node);
      }
    }
    if(clipIt)ctx.restore();
  }
  walk(board);
  return cv;
}
const rptShot={active:false,busy:false,queued:false};
let rptShotTimer=null;
async function renderReportImage(quiet){
  if(rptShot.busy){rptShot.queued=true;return null}
  const root=$("reportRoot");if(!root)return null;
  rptShot.busy=true;
  let data=null;
  try{
    const liveWrap=$("reportScaleWrap");
    const clWrap=liveWrap.cloneNode(true);
    clWrap.querySelectorAll(".rpt-shot-img,.rpt-nocap").forEach(n=>n.remove());
    const clBoard=clWrap.querySelector(".rpt-board");
    clBoard.style.transform="none";
    clWrap.style.cssText="position:fixed;left:-99999px;top:0;width:"+liveWrap.clientWidth+"px;height:auto;overflow:visible";
    document.body.appendChild(clWrap);
    try{
      const cv=await paintBoardNative(clBoard,2);
      data=cv.toDataURL("image/png");
    }finally{clWrap.remove()}
    let img=root.querySelector(".rpt-shot-img");
    if(!img){img=document.createElement("img");img.className="rpt-shot-img";img.alt="IP snapshot";root.appendChild(img)}
    img.src=data;
  }catch(e){
    if(!root.querySelector(".rpt-shot-img"))rptShot.active=false;
    if(!quiet)toast(TD("snapFail"));
  }
  rptShot.busy=false;
  if(rptShot.queued){rptShot.queued=false;if(rptShot.active)renderReportImage(true)}
  return data;
}
function scheduleReportImage(){
  if(!rptShot.active)return;
  clearTimeout(rptShotTimer);
  rptShotTimer=setTimeout(()=>renderReportImage(true),1200);
}
async function captureReport(){
  const btn=$("rptConfirmBtn");
  if(!btn||btn.dataset.busy)return;
  btn.dataset.busy="1";
  rptShot.active=true;
  toast(TD("rptGenerating"));
  const data=await renderReportImage(false);
  if(data){
    const a=document.createElement("a");
    a.href=data;a.download="ip-report.png";
    document.body.appendChild(a);a.click();a.remove();
  }
  delete btn.dataset.busy;
}
function openReport(){
  if(!state.data){toast(TD("rptWait"));return}
  if(rptData.ip!==state.data.ip)reportPrefetch(state.data);
  spaPush({rpt:true});rptVisual(true);buildReport();
}
function rptTeardown(){rptRun.vendors++;rptRun.dns++;rptRun.rtc++;if(rptRun.pc){try{rptRun.pc.close()}catch(e){}rptRun.pc=null}rptShot.active=false;clearTimeout(rptShotTimer)}
const api={
  open:function(){currentLang=C.lang;openReport()},
  prefetch:function(d){currentLang=C.lang;reportPrefetch(d)},
  updateDynamic:function(d){currentLang=C.lang;updateReportDynamic(d)},
  fitScale:function(){fitReportScale()},
  teardown:rptTeardown,
  shotOff:function(){rptShot.active=false},
  onRootClick:async function(e){
  const eye=e.target.closest("[data-eye]");
  if(eye){
    const key=eye.getAttribute("data-eye");
    rptVis[key]=!rptVis[key];
    const val=$("reportRoot").querySelector("[data-ipval='"+key+"']");
    if(val){val.textContent=rptVis[key]?rptIps[key]:starMask(rptIps[key]);val.classList.toggle("masked",!rptVis[key])}
    eye.innerHTML=rptVis[key]?RPT_EYE_ON:RPT_EYE_OFF;
    scheduleReportImage();
    return;
  }
  const valEl=e.target.closest("[data-ipval]");
  if(valEl){
    const ip=rptIps[valEl.getAttribute("data-ipval")];
    if(ip){try{await navigator.clipboard.writeText(ip);toast(TD("copied")+ip)}catch(err){toast(TD("copyFail"))}}
  }
  }
};
const rootEl=$("reportRoot");
if(rootEl&&!rootEl.__rptDelegated){rootEl.__rptDelegated=1;rootEl.addEventListener("click",function(e){const h=window.IPC.home_report;if(h&&h.api)h.api.onRootClick(e)})}
window.IPC.home_report={view:C.vsig,api:api};
})();
