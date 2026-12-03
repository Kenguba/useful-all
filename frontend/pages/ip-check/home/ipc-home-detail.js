/* 首页详情板块（Batch C 懒加载）：两天前首页的详情板块恢复到首页——位置与主机详情 / 风险与属性详情 /
   WHOIS / 路由历史 / 出口地图 / BGP 拓扑 / 适用场景 / 本机环境，与 geo / risk / scenarios / map / env
   五页同一套共享口径与数据层（IPCData），禁止另开口径；由主脚本桩在「板块滚近视口 / 空闲预取 /
   带 # 定位直达」时加载，api.kick 首启一次。在途回写以当前视图 signal 守卫。 */
(function(){
"use strict";
const C=window.IPC&&window.IPC.homeCtx;if(!C)return;
if(window.IPC.home_detail&&window.IPC.home_detail.view===C.vsig)return;
const vsig=C.vsig;
const $=C.$;
function fmtNow(){const d=new Date();const z=n=>String(n).padStart(2,"0");return d.getFullYear()+"-"+z(d.getMonth()+1)+"-"+z(d.getDate())+" "+z(d.getHours())+":"+z(d.getMinutes())}
function emp(id,zh,en){const el=$(id);if(el)el.innerHTML="<div class='emp-note'>"+L(zh,en)+"</div>"}

/* ---------- 定位详情（与 geo 页同源）：hostBox / asnBox / whoisBox / histBox / bgpBox ---------- */
async function paintGeo(ip,g){
  const rows=g.rows,main=g.main;
  const cons=ipcConsensus(rows);
  const[net,ptr]=await settled([
    IPCData.get("ripe","network-info|"+ip+"|7000").then(e=>e.value).catch(()=>null),
    IPCData.get("ptr",ip).then(e=>e.value).catch(()=>"")
  ]);
  if(vsig&&vsig.aborted)return;
  const asn=(net&&net.asns&&net.asns[0])?("AS"+net.asns[0]):(main.asn||"");
  const prefix=(net&&net.prefix)||main.network||"";
  const[ov2,wh2,geo2]=await settled([
    asn?IPCData.get("ripe","as-overview|"+asn).then(e=>e.value).catch(()=>null):Promise.resolve(null),
    IPCData.get("ripe","whois|"+ip).then(e=>e.value).catch(()=>null),
    IPCData.get("ripe","geoloc|"+ip).then(e=>e.value).catch(()=>null)
  ]);
  if(vsig&&vsig.aborted)return;
  const holder=(ov2&&ov2.holder)||"";
  $("hostBox").innerHTML=[
    kvRow(L("主机名","Hostname"),escHtml(ptr||L("无反向解析","No reverse DNS"))),
    kvRow(L("探测时间","Detect time"),fmtNow()),
    kvRow(L("时区 / 邮编","Timezone / Postal"),escHtml((cons.tz||"—")+(cons.postal?" • "+cons.postal:""))),
    kvRow(L("网段规模","Subnet"),escHtml(prefix?(prefix+" • "+ipcPrefixSize(prefix)):"—")),
    kvRow(L("域名 / 网络名","Domain / Netname"),escHtml(main.domain||"—")),
    kvRow(L("IP 段","IP range"),escHtml(ipcRange(prefix,ip)))
  ].join("");
  $("asnBox").innerHTML=[
    kvRow("ASN",escHtml(asn||"—")),
    kvRow(L("ASN 持有者","ASN holder"),escHtml(holder||main.asnName||"—")),
    kvRow(L("运营商","ISP"),escHtml(main.isp||main.asnName||"—")),
    kvRow(L("出口 IP","Exit IP"),"<span class='mono'>"+escHtml(ip)+"</span>")
  ].join("");
  /* WHOIS / 企业 */
  let wmap={};
  if(wh2&&wh2.records&&wh2.records[0])wh2.records[0].forEach(r=>{wmap[r.key]=r.value});
  const company=wmap.org||wmap["org-name"]||wmap.descr||holder||main.isp||"";
  let whoisHtml=[
    kvRow(L("企业","Company"),escHtml(company||"—")),
    kvRow(L("网络名","Netname"),escHtml(wmap.netname||"—")),
    kvRow(L("注册国家","Registry country"),escHtml(wmap.country||"—")),
    kvRow(L("注册网段","Inetnum"),escHtml(wmap.inetnum||prefix||"—"))
  ].join("");
  const histC=[{ttl:"WHOIS",org:(wmap.netname||"")+(wmap.descr?" · "+wmap.descr:""),cidr:wmap.inetnum||prefix,extra:L("注册机构记录（RIPEstat WHOIS 实时）","Registry record (RIPEstat WHOIS, live)")}];
  whoisHtml+=histC.map(ipcHistItem).join("");
  $("whoisBox").innerHTML=whoisHtml;
  IPCData.get("ripe","prefix-overview|"+(prefix||ip)).then(e=>e.value).catch(()=>null).then(po=>{
    if(vsig&&vsig.aborted)return;
    const desc=(po&&po.block&&po.block.desc)||"";
    if(desc)$("whoisBox").innerHTML+=ipcHistItem({org:(wmap.country||"—")+" · "+desc,cidr:wmap.inetnum||prefix,extra:L("IANA / 区域注册局分配块（实时）","IANA / RIR allocation block (live)")});
  });
  /* 路由历史 + 地理库历史 */
  const routing=await IPCData.get("ripe","routing-history|"+ip+"|12000").then(e=>e.value).catch(()=>null);
  if(vsig&&vsig.aborted)return;
  let histHtml="";
  if(routing&&routing.by_origin){
    const items=[];
    routing.by_origin.forEach(o=>{(o.prefixes||[]).forEach(p=>{
      const tls=p.timelines||[];if(!tls.length)return;
      items.push({ttl:"AS"+o.origin,org:holder,cidr:p.prefix,first:ipcFmtDT(tls[0].starttime),last:ipcFmtDT(tls[tls.length-1].endtime),mine:o.origin===String(asn).replace("AS","")});
    })});
    items.sort((a,b)=>(b.mine-a.mine)||(a.first<b.first?-1:1));
    histHtml+=items.slice(0,3).map(ipcHistItem).join("");
  }
  const geoLocs=geo2&&geo2.located_resources&&geo2.located_resources[0]&&geo2.located_resources[0].locations;
  if(geoLocs&&geoLocs.length){
    histHtml+=geoLocs.slice(0,3).map(l=>ipcHistItem({org:[l.country,l.city].filter(Boolean).join(" "),cc:l.country||"",place:[l.country,l.city].filter(Boolean).join(", "),cidr:(l.resources&&l.resources[0])||prefix,extra:L("经纬度 ","Lat/Lon ")+(l.latitude!=null?Number(l.latitude).toFixed(4):"—")+", "+(l.longitude!=null?Number(l.longitude).toFixed(4):"—")+" · "+L("覆盖 ","Coverage ")+(l.covered_percentage!=null?l.covered_percentage+"%":"—")})).join("");
  }
  $("histBox").innerHTML=histHtml||"<div class='emp-note'>"+L("暂无历史记录","No history records")+"</div>";
  /* BGP 邻居 */
  if(asn){
    const neigh=await IPCData.get("ripe","asn-neighbours|"+asn+"|12000").then(e=>e.value).catch(()=>null);
    if(vsig&&vsig.aborted)return;
    if(neigh&&Array.isArray(neigh.neighbours)){
      const all=neigh.neighbours.map(n=>({asn:n.asn,power:n.power,side:n.type==="right"?"right":"left"}));
      all.sort((a,b)=>b.power-a.power);
      const top=all.slice(0,10);
      const overs=await settled(top.map(n=>IPCData.get("ripe","as-overview|AS"+n.asn+"|4000").then(e=>e.value).catch(()=>null)));
      if(vsig&&vsig.aborted)return;
      top.forEach((n,i)=>{n.holder=(overs[i]&&overs[i].holder)||"";n.idc=HOST_KW.some(k=>(n.holder||"").toLowerCase().includes(k))?1:0});
      $("bgpBox").innerHTML="<div class='bgp-scroll'>"+ipcBgpSvg({asn:asn,asnHolder:holder,prefix:prefix,ip:ip,neighbours:top})+"</div>"+
        top.map(n=>"<div class='nb-row'>"+(n.idc?"<span class='chip warn'>IDC</span>":"<span class='chip'>"+(n.side==="left"?L("上游","Up"):L("下游","Down"))+"</span>")+"<span class='nm'>AS"+n.asn+" "+escHtml(n.holder||"")+"</span><span class='dm'>"+L("权重 ","Power ")+n.power+"</span></div>").join("");
    }else $("bgpBox").innerHTML="<div class='emp-note'>"+L("邻居数据未返回","No neighbour data")+"</div>";
  }else $("bgpBox").innerHTML="<div class='emp-note'>"+L("邻居数据未返回","No neighbour data")+"</div>";
}

/* ---------- 风险与属性详情（与 risk 页同源）：sigBox ---------- */
async function paintRisk(ip,g){
  const main=g?g.main:null;
  const[net,ov,wh,ptr,sig]=await settled([
    IPCData.get("ripe","network-info|"+ip+"|7000").then(e=>e.value).catch(()=>null),
    IPCData.get("ripe","as-overview|"+ip+"|7000").then(e=>e.value).catch(()=>null),
    IPCData.get("ripe","whois|"+ip+"|9000").then(e=>e.value).catch(()=>null),
    IPCData.get("ptr",ip).then(e=>e.value).catch(()=>""),
    IPCData.get("security",ip).then(e=>e.value).catch(()=>null)
  ]);
  if(vsig&&vsig.aborted)return;
  let wmap={};
  if(wh&&wh.records&&wh.records[0])wh.records[0].forEach(r=>{wmap[r.key]=r.value});
  const d={cc:main?main.cc:"",asnName:main?main.asnName:"",isp:main?main.isp:"",host:ptr||"",netname:(net&&net.prefix)||"",asnHolder:(ov&&ov.holder)||"",whoisCountry:wmap.country||""};
  const cls=classify(d);
  const native=d.whoisCountry&&d.cc?(d.whoisCountry===d.cc):null;
  $("sigBox").innerHTML=[
    kvRow("VPN",sig?boolChip(sig.vpn,L("未检测到","Not detected"),L("检测到","Detected")):"<span class='chip'>"+L("未测到","N/A")+"</span>"),
    kvRow(L("代理 Proxy","Proxy"),sig?boolChip(sig.proxy,L("未检测到","Not detected"),L("检测到","Detected")):"<span class='chip'>"+L("未测到","N/A")+"</span>"),
    kvRow("Tor",sig?boolChip(sig.tor,L("未检测到","Not detected"),L("检测到","Detected")):"<span class='chip'>"+L("未测到","N/A")+"</span>"),
    kvRow(L("机房 / 数据中心","Datacenter"),sig?boolChip(sig.datacenter,L("未检测到","Not detected"),L("检测到","Detected")):(cls.hosting?"<span class='chip warn'>"+L("检测到","Detected")+"</span>":"<span class='chip'>"+L("未测到","N/A")+"</span>")),
    kvRow(L("滥用记录","Abuse record"),sig?boolChip(sig.abuser,L("未检测到","Not detected"),L("检测到","Detected")):"<span class='chip'>"+L("未测到","N/A")+"</span>"),
    kvRow(L("反向解析","Reverse DNS"),escHtml(ptr||L("无","None"))),
    kvRow(L("注册地与定位","Registry vs location"),native==null?"—":(native?"<span class='chip ok'>"+L("一致 ","Match ")+escHtml(d.whoisCountry)+"</span>":"<span class='chip warn'>"+escHtml(d.whoisCountry||"?")+" ≠ "+escHtml(d.cc||"?")+"</span>")),
    kvRow(L("原生 IP","Native IP"),native==null?"—":(native?"<span class='chip ok'>"+L("原生","Native")+"</span>":"<span class='chip warn'>"+L("非原生（广播）","Non-native (broadcast)")+"</span>")),
    kvRow(L("网段","Prefix"),escHtml((net&&net.prefix)||"—"))
  ].join("");
}

/* ---------- 适用场景（与 scenarios 页同源）：gridBox / baseBox ---------- */
async function paintScenes(ip,g){
  const main=g?g.main:null;
  const[ov,wh,ptr]=await settled([
    ripe("as-overview",ip,7000).catch(()=>null),
    ripe("whois",ip,9000).catch(()=>null),
    ptrOf(ip).catch(()=>"")
  ]);
  if(vsig&&vsig.aborted)return;
  let wmap={};
  if(wh&&wh.records&&wh.records[0])wh.records[0].forEach(r=>{wmap[r.key]=r.value});
  const d={cc:main?main.cc:"",asnName:main?main.asnName:"",isp:main?main.isp:"",host:ptr||"",netname:"",asnHolder:(ov&&ov.holder)||"",whoisCountry:wmap.country||""};
  const cls=classify(d);
  const sc=ipcScenes(cls,d.cc);
  const typeTxt=typeTxtOf(cls);
  $("gridBox").innerHTML="<div class='sc-grid'>"+sc.map(s=>"<div class='sc-cell'><div class='sc-cell-name'>"+escHtml(s[0])+"</div><div class='sc-stars'>"+ipcStarsHtml(s[1])+"</div><div class='sc-verdict'><span class='chip "+ipcSuitCls(s[1])+"'>"+ipcSuitTxt(s[1])+"</span></div></div>").join("")+"</div>";
  const llmOk=Object.keys(window.IPC_LLM_LISTS).filter(n=>(window.IPC_LLM_LISTS[n]||[]).includes((d.cc||"").toUpperCase())).length;
  $("baseBox").innerHTML=[
    kvRow(L("出口 IP","Exit IP"),"<span class='mono'>"+escHtml(ip)+"</span>"),
    kvRow(L("IP 类型","IP type"),"<span class='chip'>"+typeTxt+"</span>"),
    kvRow(L("定位国家","Located country"),flagImg(d.cc)+escHtml(main?([main.country,main.city].filter(Boolean).join(" · ")||"—"):"—")),
    kvRow(L("AI 厂商支持","AI vendor support"),llmOk+" / 4"),
    kvRow(L("VPN / 代理特征","VPN / proxy traits"),cls.vpn?"<span class='chip warn'>"+L("检测到（场景评级各降一级）","Detected (each scene −1 star)")+"</span>":"<span class='chip ok'>"+L("未检测到","Not detected")+"</span>")
  ].join("")+
  "<div class='ipc-note'>"+L("评定口径与主页一致：住宅 IP 基线最高、机房最低；出口在中国大陆时 TikTok 与社媒运营直接降为一星","Same rules as the homepage: residential baselines highest, hosting lowest; mainland-China exits drop TikTok and social to one star")+"</div>";
}

/* ---------- 出口地图（与 map 页同源）：mapBox / sumBox ---------- */
function paintMap(ip,g){
  const cons=ipcConsensus(g.rows);
  const place=[cons.country,cons.region,cons.city].filter(Boolean).join(", ");
  $("sumBox").innerHTML=[
    kvRow(L("出口 IP","Exit IP"),"<span class='mono'>"+escHtml(ip)+"</span>"),
    kvRow(L("国家 / 地区","Country / region"),flagImg(cons.cc)+escHtml([cons.country,cons.region].filter(Boolean).join(" · ")||"—")),
    kvRow(L("城市","City"),escHtml(cons.city||"—")),
    kvRow(L("经纬度","Coordinates"),(cons.lat!=null&&cons.lon!=null)?(Number(cons.lat).toFixed(4)+", "+Number(cons.lon).toFixed(4)):"—"),
    kvRow(L("时区","Time zone"),escHtml(cons.tz||"—")),
    kvRow(L("共识来源","Consensus sources"),cons.agree+" / "+cons.total)
  ].join("");
  if(cons.lat!=null&&cons.lon!=null){
    const la=Number(cons.lat),lo=Number(cons.lon);
    $("coordChip").textContent=la.toFixed(4)+", "+lo.toFixed(4);
    $("mapBox").innerHTML="<iframe id='mapFrame' class='ipc-map-frame' title='IP 位置地图' loading='lazy'></iframe><div class='kv-row' style='margin-top:8px'><span class='kv-k'>"+flagImg(cons.cc)+escHtml(place||"—")+"</span><span class='kv-v'></span></div>";
    const ms="https://www.openstreetmap.org/export/embed.html?bbox="+(lo-0.09)+"%2C"+(la-0.05)+"%2C"+(lo+0.09)+"%2C"+(la+0.05)+"&layer=mapnik&marker="+la+","+lo;
    IPC.lazyStart($("mapFrame"),()=>{if(vsig&&vsig.aborted)return;const f=$("mapFrame");if(f&&!f.src)f.src=ms});
  }else{
    $("coordChip").textContent="—";
    $("mapBox").innerHTML="<div class='emp-note'>"+L("未测到经纬度，地图无法定位","No coordinates measured")+"</div>";
  }
}

/* ---------- 本机环境（与 env 页同源）：fpBox / rtcBox ---------- */
async function runRtc(){
  $("rtcBox").innerHTML=skelFor($("rtcBox"));
  const exitIp=await ownExitIp().catch(()=>"");
  const r=await webrtcProbe();
  if(vsig&&vsig.aborted)return;
  if(!r.supported){$("rtcBox").innerHTML="<div class='emp-note'>"+L("当前浏览器不支持 WebRTC","WebRTC not supported")+"</div>";return}
  const leak=r.srflx.length&&exitIp&&!r.srflx.includes(exitIp);
  const cand=r.all.map(c=>escHtml(c.addr)+(c.mdns?L("（本地 · mDNS 掩码）"," (local · mDNS masked)"):c.typ==="srflx"?L("（公网 · STUN 映射）"," (public · STUN)"):c.typ==="host"?L("（本地）"," (local)"):c.typ==="relay"?L("（TURN 中继）"," (TURN relay)"):"")).join("<br>");
  $("rtcBox").innerHTML=
    kvRow(L("状态","Status"),r.srflx.length?(leak?"<span class='chip warn'>"+L("UDP 出口与本机出口不一致","UDP exit differs from exit IP")+"</span>":"<span class='chip ok'>"+L("未检测到异常出口","No unexpected exit")+"</span>"):"<span class='chip ok'>"+L("未采集到公网候选","No public candidate")+"</span>")+
    kvRow(L("本机出口 IP","My exit IP"),exitIp?escHtml(exitIp):"—")+
    kvRow(L("公网候选 (srflx)","Public candidates"),r.srflx.length?escHtml(r.srflx.join(", ")):"—")+
    kvRow("mDNS "+L("掩码","masking"),r.mdns?L("开启","On"):L("未开启","Off"))+
    kvRow("TURN "+L("中继","relay"),r.relay.length?escHtml(r.relay.join(", ")):L("未检测到","Not detected"))+
    (r.all.length?"<div class='kv-row'><span class='kv-k'>"+L("全部候选","All candidates")+"</span><span class='kv-v' style='font-weight:500;font-size:12.5px;line-height:1.7'>"+cand+"</span></div>":"");
}
function paintEnv(){
  const fp=fingerprint();
  $("fpBox").innerHTML=[
    kvRow(L("浏览器","Browser"),"<span style='font-weight:500;font-size:12.5px'>"+escHtml(fp.ua||"—")+"</span>"),
    kvRow(L("语言","Language"),escHtml(fp.lang||"—")),
    kvRow(L("时区","Time zone"),escHtml(fp.tz||"—")),
    kvRow(L("屏幕","Screen"),escHtml(fp.screen)),
    kvRow(L("平台","Platform"),escHtml(fp.platform||"—")),
    kvRow(L("触屏","Touch"),escHtml(fp.touch)),
    kvRow(L("网络类型","Network"),escHtml(fp.conn||"—")),
    kvRow("Do Not Track",escHtml(fp.dnt)),
    kvRow("WebGL",escHtml(fp.webgl||"—")),
    kvRow("Canvas "+L("指纹","fingerprint"),escHtml(fp.canvas||"—"))
  ].join("");
  const rb=$("rerun");if(rb)rb.addEventListener("click",runRtc);
  runRtc();
}

/* ---------- 入口 ---------- */
let started=false;
async function kick(){
  if(started)return;started=true;
  paintEnv();
  const ip=await IPCData.get("own-exit").then(e=>e.value).catch(()=>"");
  if(vsig&&vsig.aborted)return;
  if(!ip){
    emp("hostBox","未测到本机出口 IP","Exit IP not measured");emp("sigBox","未测到本机出口 IP","Exit IP not measured");
    emp("whoisBox","未测到本机出口 IP","Exit IP not measured");emp("histBox","未测到本机出口 IP","Exit IP not measured");
    emp("bgpBox","未测到本机出口 IP","Exit IP not measured");emp("gridBox","未测到本机出口 IP","Exit IP not measured");
    emp("mapBox","未测到本机出口 IP","Exit IP not measured");
    const cc=$("coordChip");if(cc)cc.textContent="—";
    return;
  }
  const g=await IPCData.get("geo",ip).then(e=>e.value).catch(()=>null);
  if(vsig&&vsig.aborted)return;
  if(!g){
    emp("hostBox","定位数据源未返回","No geolocation data");emp("sigBox","定位数据源未返回","No geolocation data");
    emp("whoisBox","定位数据源未返回","No geolocation data");emp("histBox","定位数据源未返回","No geolocation data");
    emp("bgpBox","定位数据源未返回","No geolocation data");emp("gridBox","定位数据源未返回","No geolocation data");
    emp("mapBox","定位数据源未返回","No geolocation data");
    return;
  }
  paintMap(ip,g);
  paintGeo(ip,g).catch(()=>{});
  paintRisk(ip,g).catch(()=>{});
  paintScenes(ip,g).catch(()=>{});
}
function run(){started=false;kick()}
window.IPC.home_detail={view:vsig,api:{kick:kick,run:run}};
})();
