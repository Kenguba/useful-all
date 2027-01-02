/* tech 站脚本：文章索引（DOCS 只有元数据）+ 视图/路由 + 主题接线；文章正文在 articles/<slug>.js 按需加载。
   新增一篇：加 articles 文件 + 本索引加一行，字段格式见 frontend/规范/视觉与排版.md「tech 文章拆分结构」 */
var DOCS = [
 {
  "id": "package-managers",
  "title": "一口气看懂 12 个包管理器：每家都在修上一家的坑",
  "shortTitle": "12 个包管理器",
  "category": "开发工具",
  "status": "已完成",
  "date": "2026-12-28",
  "tags": [
   "包管理器",
   "依赖管理",
   "锁文件",
   "npm",
   "Yarn",
   "pnpm",
   "Bun",
   "Maven",
   "Gradle",
   "Composer",
   "pip",
   "Conda",
   "uv",
   "Go Modules",
   "Cargo"
  ],
  "desc": "npm、Yarn、pnpm、Bun、Maven、Gradle、Composer、pip、Conda、uv、Go Modules、Cargo 十二家一次看全：每家解决什么问题、留下什么坑、下一家怎么补",
  "cover": {
   "bg": "linear-gradient(150deg,#134e4a 0%,#04211e 70%)",
   "ink": "#CCFBF1"
  },
  "chips": [
   "包管理器",
   "依赖管理",
   "大白讲技术"
  ],
  "file": "articles/package-managers.js"
 },
 {
  "id": "collision-detection",
  "title": "游戏中的碰撞检测算法：从 SAT 到 GJK",
  "shortTitle": "碰撞检测：从 SAT 到 GJK",
  "category": "算法",
  "status": "已完成",
  "date": "2026-12-10",
  "tags": [
   "碰撞检测",
   "SAT",
   "GJK",
   "AABB",
   "OBB",
   "闵可夫斯基差",
   "游戏开发"
  ],
  "desc": "计算机看不见刀刃与魔法，只看得见坐标：从 AABB 粗筛、圆形包围体、OBB 加 SAT 投影，到 GJK 用闵可夫斯基差把碰撞变成原点包含问题",
  "cover": {
   "bg": "linear-gradient(150deg,#7c2d12 0%,#2a0e02 70%)",
   "ink": "#FFE9C4"
  },
  "chips": [
   "SAT",
   "GJK"
  ],
  "file": "articles/collision-detection.js"
 },
 {
  "id": "cloudflare-cdn",
  "title": "Cloudflare CDN 配置：一份能直接套用的推荐配置",
  "shortTitle": "Cloudflare CDN 配置",
  "category": "网络调试",
  "status": "已完成",
  "date": "2026-12-09",
  "tags": [
   "Cloudflare",
   "CDN",
   "缓存",
   "Cache Rules",
   "SSL",
   "WAF"
  ],
  "desc": "一份照抄就能用的 CF 配置：DNS 橙云、SSL Full (Strict)、3 条 Cache Rules、速度与 WAF；再讲透一次请求从浏览器到源站再回来的全程与验证法",
  "cover": {
   "bg": "linear-gradient(150deg,#b45309 0%,#451a03 70%)",
   "ink": "#EBEBF5"
  },
  "chips": [
   "Cloudflare",
   "CDN"
  ],
  "file": "articles/cloudflare-cdn.js"
 },
 {
  "id": "script-link-loading",
  "title": "script 与 link 的加载方式：预加载、延迟、按需与懒加载",
  "shortTitle": "script 与 link 的加载方式",
  "category": "前端加载",
  "status": "已完成",
  "date": "2026-11-19",
  "tags": [
   "script",
   "link",
   "preload",
   "prefetch",
   "defer",
   "async",
   "懒加载",
   "按需加载"
  ],
  "desc": "把资源加载的时机一次分清：什么往前提、什么往后推、什么等触发；含 script 五种写法、link 预加载家族与 Network 面板分辨法",
  "cover": {
   "bg": "linear-gradient(150deg,#1d3a5f 0%,#0d1b2e 70%)",
   "ink": "#EBEBF5"
  },
  "chips": [
   "script",
   "link",
   "head"
  ],
  "file": "articles/script-link-loading.js"
 },
 {
  "id": "js-request-network",
  "title": "JS 请求类型与 Network 分辨",
  "shortTitle": "JS 请求类型与 Network 分辨",
  "category": "网络调试",
  "status": "整理中",
  "date": "2026-11-18",
  "tags": [
   "Network",
   "请求类型",
   "fetch",
   "XHR",
   "Initiator"
  ],
  "desc": "在 Network 面板里分辨 import、fetch、XHR 等请求类型；就是 jpcard 文档里那篇的大纲，全文整理中",
  "cover": {
   "bg": "linear-gradient(150deg,#3d2c5f 0%,#191029 70%)",
   "ink": "#EBEBF5"
  },
  "chips": [
   "Network",
   "jpcard/doc"
  ],
  "file": "articles/js-request-network.js"
 },
 {
  "id": "cache-service-worker",
  "title": "缓存与 Service Worker",
  "shortTitle": "缓存与 Service Worker",
  "category": "网络调试",
  "status": "待写",
  "date": "—",
  "tags": [
   "缓存",
   "Service Worker",
   "Cache-Control",
   "离线"
  ],
  "desc": "HTTP 缓存头、浏览器缓存分层与 Service Worker 的拦截与更新策略；目前只有大纲",
  "cover": {
   "bg": "linear-gradient(150deg,#14532d 0%,#0a2417 70%)",
   "ink": "#EBEBF5"
  },
  "chips": [
   "Cache",
   "SW"
  ],
  "file": "articles/cache-service-worker.js"
 },
 {
  "id": "deploy-release",
  "title": "部署与发布口径",
  "shortTitle": "部署与发布口径",
  "category": "部署发布",
  "status": "已完成",
  "date": "2026-11-19",
  "tags": [
   "部署",
   "发布",
   "H5",
   "App",
   "Release"
  ],
  "desc": "部署与发布是两件事：H5 只有部署、发布就是部署；只有打包生产包发 Release 才叫发布",
  "cover": {
   "bg": "linear-gradient(150deg,#7c2d12 0%,#33150a 70%)",
   "ink": "#EBEBF5"
  },
  "chips": [
   "jpcard",
   "口径定版"
  ],
  "file": "articles/deploy-release.js"
 },
 {
  "id": "postgresql",
  "title": "数据库的六边形战士 PostgreSQL",
  "shortTitle": "六边形战士 PostgreSQL",
  "category": "数据库",
  "status": "已完成",
  "date": "2026-12-05",
  "tags": [
   "PostgreSQL",
   "PG",
   "MySQL",
   "数据库",
   "MVCC",
   "JSONB",
   "pgvector",
   "选型"
  ],
  "desc": "从出身与开源、内核与查询、扩展架构、自身短板四面对比 MySQL：为什么说 PG 是关系型数据库里的六边形战士，又有哪些场景不该选它",
  "cover": {
   "bg": "linear-gradient(150deg,#336791 0%,#16283c 70%)",
   "ink": "#EBEBF5"
  },
  "chips": [
   "PostgreSQL",
   "MySQL",
   "大白讲技术"
  ],
  "file": "articles/postgresql.js"
 },
 {
  "id": "tcp-connections",
  "title": "服务器最多撑多少 TCP 连接？65535 是错的",
  "shortTitle": "服务器最多撑多少 TCP 连接",
  "category": "网络调试",
  "status": "已完成",
  "date": "2026-12-06",
  "tags": [
   "TCP",
   "连接数",
   "65535",
   "文件描述符",
   "epoll",
   "conntrack",
   "OOM Killer",
   "Linux 网络"
  ],
  "desc": "65535 是端口号的个数、拦的是客户端；服务器这边依次是文件描述符、连接跟踪账本与内存三堵墙——8G 机器实测撑到 70 万个空闲连接",
  "cover": {
   "bg": "linear-gradient(150deg,#0f4c5c 0%,#08222b 70%)",
   "ink": "#EBEBF5"
  },
  "chips": [
   "TCP",
   "四元组",
   "跟着小康学编程"
  ],
  "file": "articles/tcp-connections.js"
 },
 {
  "id": "linux-distros",
  "title": "常见的 Linux 发行版",
  "shortTitle": "常见的 Linux 发行版",
  "category": "系统",
  "status": "已完成",
  "date": "2026-12-06",
  "tags": [
   "Linux",
   "发行版",
   "Debian",
   "Ubuntu",
   "RHEL",
   "CentOS",
   "Arch",
   "openSUSE"
  ],
  "desc": "电脑上的发行版有几百个，大多归得进 Debian 系与红帽系两大家族；这一篇一口气认全 11 个最常见的发行版与各自的位置",
  "cover": {
   "bg": "linear-gradient(150deg,#b45309 0%,#2a1503 70%)",
   "ink": "#EBEBF5"
  },
  "chips": [
   "Linux 发行版",
   "Debian 系",
   "红帽系",
   "大白讲技术"
  ],
  "file": "articles/linux-distros.js"
 },
 {
  "id": "gateway-request-path",
  "title": "一个请求，为什么要过这么多网关？Nginx、Kong、Ingress、Istio 分工拆解",
  "shortTitle": "一个请求要过几道网关",
  "category": "网络调试",
  "status": "已完成",
  "date": "2026-12-06",
  "tags": [
   "Nginx",
   "Kong",
   "APISIX",
   "Ingress",
   "Gateway API",
   "Envoy",
   "Istio",
   "服务网格"
  ],
  "desc": "一个请求从用户点下到后端服务，路上要过 Nginx、Ingress、API 网关与服务网格四道门；这一篇用看懂多少、听谁的、守哪道门三个问题，把每道门的职责与选型拆开",
  "cover": {
   "bg": "linear-gradient(150deg,#409CFF 0%,#0b1e3a 70%)",
   "ink": "#EBEBF5"
  },
  "chips": [
   "网关分工",
   "Nginx",
   "Kong / APISIX",
   "Ingress",
   "Gateway API",
   "Istio",
   "小事儿"
  ],
  "file": "articles/gateway-request-path.js"
 },
 {
  "id": "frontend-design-details",
  "title": "网站设计师必懂的 9 个细节：前端设计术语速查",
  "shortTitle": "9 个前端设计细节",
  "category": "前端术语",
  "status": "已完成",
  "date": "2026-12-06",
  "tags": [
   "嵌套圆角",
   "透明描边",
   "色彩渐变",
   "图标线宽",
   "边缘渐隐",
   "模糊切换",
   "深色层次",
   "正片叠底",
   "动态视口高度"
  ],
  "desc": "嵌套圆角、透明描边、正片叠底、动态视口高度等 9 个常被忽略的网站设计细节，按视频顺序逐个拆开：是什么、错在哪、前端怎么写",
  "cover": {
   "bg": "linear-gradient(150deg,#FF9F0A 0%,#3a1c0b 70%)",
   "ink": "#EBEBF5"
  },
  "chips": [
   "前端术语",
   "CSS 细节",
   "嵌套圆角",
   "透明描边",
   "正片叠底",
   "动态视口",
   "Leo边减边设计"
  ],
  "file": "articles/frontend-design-details.js"
 },
 {
  "id": "spring-settle-physics",
  "title": "阻尼谐振子：面板停稳的弹簧算法",
  "shortTitle": "阻尼谐振子弹簧落位",
  "category": "算法",
  "status": "已完成",
  "date": "2026-12-08",
  "tags": [
   "阻尼谐振子",
   "二阶系统",
   "弹簧",
   "阻尼",
   "落位动画",
   "抽屉",
   "手势",
   "spring",
   "damping"
  ],
  "desc": "抽屉松手后那一下停稳，背后只有三条公式在循环：算加速度、更新速度、更新位置；内含可直接上手玩的手机实验台",
  "cover": {
   "bg": "linear-gradient(150deg,#3a2b12 0%,#171106 70%)",
   "ink": "#FFE9C4"
  },
  "chips": [
   "弹簧",
   "阻尼 ζ",
   "弹力 ω"
  ],
  "file": "articles/spring-settle-physics.js"
 },
 {
  "id": "docker-vs-podman",
  "title": "Docker 与 Podman 对照全表",
  "shortTitle": "Docker 与 Podman 对照",
  "category": "部署发布",
  "status": "已完成",
  "date": "2026-12-17",
  "tags": [
   "Docker",
   "Podman",
   "容器",
   "云原生",
   "OCI",
   "rootless",
   "containerd",
   "选型"
  ],
  "desc": "一个旧、一个新，命令几乎逐字一样，镜像完全互通；真正的差别只有一个——中间有没有 root 常驻的 dockerd。架构、命令、特点逐项对照，再给六条选型",
  "cover": {
   "bg": "linear-gradient(150deg,#0b3a5c 0%,#0a1626 70%)",
   "ink": "#EBEBF5"
  },
  "chips": [
   "Docker",
   "Podman",
   "OCI"
  ],
  "file": "articles/docker-vs-podman.js"
 },
 {
  "id": "yolo-object-detection",
  "title": "YOLO 目标检测：一顾而知全貌，从超速罚单讲到工业流水线",
  "shortTitle": "YOLO：一顾而知全貌",
  "category": "算法",
  "status": "已完成",
  "date": "2026-12-21",
  "tags": [
   "YOLO",
   "目标检测",
   "深度学习",
   "卷积",
   "交并比",
   "反向传播",
   "YOLO26",
   "边缘部署"
  ],
  "desc": "路上那么多车，系统怎么偏偏找到超速的你？从目标检测是什么、卷积怎么找特征、交并比怎么量框准不准，到反向传播怎么调几百万个参数，再到工业流水线为什么离不开轻量化 YOLO",
  "cover": {
   "bg": "linear-gradient(150deg,#854d0e 0%,#1a1202 70%)",
   "ink": "#FFE9A8"
  },
  "chips": [
   "目标检测",
   "You Only Look Once",
   "卷积",
   "交并比 IoU",
   "反向传播",
   "YOLO26n",
   "法猫learning"
  ],
  "file": "articles/yolo-object-detection.js"
 },
 {
  "id": "message-queue-architecture",
  "title": "消息队列三巨头：RabbitMQ、Kafka、RocketMQ 底层架构与选型核查",
  "shortTitle": "消息队列三巨头",
  "category": "中间件",
  "status": "已完成",
  "date": "2026-12-21",
  "tags": [
   "消息队列",
   "RabbitMQ",
   "Kafka",
   "RocketMQ",
   "中间件",
   "选型",
   "outbox",
   "大白讲技术"
  ],
  "desc": "三者干同一类活，底层却完全不同：RabbitMQ 重路由逐条确认、Kafka 砍路由换分区日志高吞吐、RocketMQ 单 CommitLog 加事务与定时消息；附主流 11 家对照与 24 条说法逐条核查",
  "cover": {
   "bg": "linear-gradient(150deg,#7c2d12 0%,#1c0a02 70%)",
   "ink": "#FFE9A8"
  },
  "chips": [
   "RabbitMQ",
   "Kafka",
   "RocketMQ",
   "消息队列",
   "选型核查",
   "大白讲技术"
  ],
  "file": "articles/message-queue-architecture.js?v=20270102f"
 },
 {
  "id": "taobao-seven-generations",
  "title": "淘宝技术这十年：从单机到微服务的七代架构",
  "shortTitle": "淘宝七代架构：单机到微服务",
  "category": "系统架构",
  "status": "已完成",
  "date": "2026-12-22",
  "tags": [
   "淘宝",
   "微服务",
   "架构演进",
   "单机",
   "缓存",
   "应用集群",
   "数据库扩容",
   "负载均衡",
   "应用拆分",
   "老方聊架构"
  ],
  "desc": "2003 年整个网站跑在一台服务器上，今天一秒扛几十万笔请求：单机、分机加缓存、应用集群、数据库扩容、入口机房、应用拆分、微服务，七代每一代解决什么问题、比上一代多了什么",
  "cover": {
   "bg": "linear-gradient(150deg,#7c2d12 0%,#2a0e02 70%)",
   "ink": "#FFE9C4"
  },
  "chips": [
   "七代架构",
   "微服务",
   "老方聊架构"
  ],
  "file": "articles/taobao-seven-generations.js"
 },
 {
  "id": "media-download",
  "title": "媒体资源下载：成功链与失败链",
  "shortTitle": "媒体资源下载",
  "category": "网络调试",
  "status": "已完成",
  "date": "2026-12-23",
  "tags": [
   "媒体资源",
   "feed接口",
   "下载",
   "嗅探",
   "play_addr",
   "yt-dlp",
   "403",
   "转写",
   "faster-whisper",
   "ffmpeg"
  ],
  "desc": "给一条媒体链接在本机下载、转写、核对字幕：两条成功链，分享页嗅探播放地址直下和feed接口直下；yt-dlp 与云浏览器两条路都撞墙，失败链一并记下别重试",
  "cover": {
   "bg": "linear-gradient(150deg,#1d3a5f 0%,#0d1b2e 70%)",
   "ink": "#EBEBF5"
  },
  "chips": [
   "嗅探直下",
   "feed接口",
   "转写核对"
  ],
  "file": "articles/media-download.js"
 }
];

/* ================= 视图层 ================= */
var state = { cat: "全部", q: "" };
/* ---------- 中英双语：界面文案走 L10N 与 applyLang，文档数据（DOCS）不译；语言存 Cookie A 语言位 ---------- */
var LANG = "zh";
try { var __am = document.cookie.match(/(?:^|;\s*)A=(\d+)(?:;|$)/); if (__am && __am[1].charAt(0) === "1") LANG = "en"; } catch (e) {}
document.body.insertAdjacentHTML("beforeend", "<div class='ipc-backdrop'></div>");document.querySelector(".topbar-in").insertAdjacentHTML("beforeend", ((window.SiteCommon && SiteCommon.themePanelHTML) ? SiteCommon.themePanelHTML(LANG) : "<div class='theme-popover-panel' id='themePopover'><div class='panel-header'><span class='panel-title' id='ptTitle'>12色弥散主题</span><span class='panel-hint' id='ptHint'>长按滑动或点击选择</span></div><div class='theme-swatch-grid' id='themeSwatchGrid'></div></div>"));
var L10N_ZH = { back: "返回书架", all: "全部", count: function(n){ return "共 " + n + " 篇"; }, shown: function(n){ return "已展示全部 " + n + " 篇"; } };
var L10N_EN = { back: "Back to shelf", all: "All", count: function(n){ return n + (n === 1 ? " doc" : " docs"); }, shown: function(n){ return "All " + n + " shown"; } };
var L10N = L10N_ZH;
var EN0 = { title: "Tech Dev Notes", brand: "Tech Dev Docs", bA: "Tech Dev Docs — home", nA: "Main navigation", home: "Home", all: "All Docs",
  tbA: "Switch display mode; long-press to pick a theme", tbT: "Tap to cycle modes; long-press to slide through the 12 themes",
  pT: "12-Color Aura Themes", pH: "Long-press, slide or tap to select",
  h1: "Notes I keep on<br /><span class=\"accent\">tech development</span> and how things work",
  hp: "Pitfalls hit, mechanisms figured out, and calls settled while building — all kept here; one topic per note, searchable by title when you need it",
  chip: "Updated regularly", search: "Search titles, keywords, or tags",
  empty: "No matching docs; try another keyword or switch back to All",
  howto: "<b>Adding a note</b>: create <code>articles/&lt;slug&gt;.js</code> with the article data and add one entry to <code>DOCS</code> index in <code>tech.js</code>; shelf, filters, search, and reading view render automatically",
  f1: "Tech Dev Docs · Personal tech notes", f2: "Data and view stay separate; change the data, not the view", fA: "Filter by category" };
var ZH0 = null;
var LANG_MAP = [["brandTx","brand",0],["navHome","home",0],["navAll","all",0],["ptTitle","pT",0],["ptHint","pH",0],["chipUpd","chip",0],["emptyNote","empty",0],["fB1","f1",0],["fB2","f1",0],["fN1","f2",0],["heroP","hp",0],["heroH1","h1",1],["howtoBox","howto",1]];
var LANG_ATTRS = [["searchInput","search","placeholder"],["themeBtn","tbA","aria-label"],["themeBtn","tbT","title"],["filterbar","fA","aria-label"]];
function applyLang(){
  var en = LANG === "en", g = function(id){ return document.getElementById(id); }, i, el;
  if (!ZH0) { ZH0 = { title: document.title, bA: g("brandTx").parentElement.getAttribute("aria-label"), nA: document.querySelector(".topnav").getAttribute("aria-label") };
    LANG_MAP.forEach(function(m){ ZH0[m[1]] = m[2] ? g(m[0]).innerHTML : g(m[0]).textContent; });
    LANG_ATTRS.forEach(function(m){ ZH0[m[1]] = g(m[0]).getAttribute(m[2]); }); }
  var S = en ? EN0 : ZH0;
  document.title = S.title;
  LANG_MAP.forEach(function(m){ el = g(m[0]); if (m[2]) el.innerHTML = S[m[1]]; else el.textContent = S[m[1]]; });
  LANG_ATTRS.forEach(function(m){ g(m[0]).setAttribute(m[2], S[m[1]]); });
  g("brandTx").parentElement.setAttribute("aria-label", S.bA);
  document.querySelector(".topnav").setAttribute("aria-label", S.nA);
  g("langBtn").innerHTML = window.SiteCommon ? SiteCommon.langCapsuleInner(LANG) : (en ? "English" : "中文");
  document.documentElement.lang = en ? "en" : "zh-CN";
  L10N = en ? L10N_EN : L10N_ZH;
  renderHome();
  if (currentDoc) renderDoc(currentDoc);
  if (window.__renderSwatches) window.__renderSwatches();
}

var CIRCLED = ["①","②","③","④","⑤","⑥","⑦","⑧","⑨","⑩","⑪","⑫"];

function esc(s){ return s.replace(/&/g,"&amp;").replace(/</g,"&lt;"); }

/* ---------- 轻量语法高亮：先分词、逐段转义再包 span，尖括号不会被当真标签 ---------- */
function highlightJS(code){
  var re = /(\/\/[^\n]*|\/\*[\s\S]*?\*\/)|('(?:\\.|[^'\\\n])*'|"(?:\\.|[^"\\\n])*"|`(?:\\.|[^`\\])*`)|\b(var|let|const|function|return|if|else|for|while|do|new|await|async|import|from|export|default|typeof|instanceof|in|of|break|continue|switch|case|try|catch|finally|throw|class|extends|delete|void|yield)\b|\b(true|false|null|undefined|this)\b|(\b\d+(?:\.\d+)?\b)|([A-Za-z_$][\w$]*)(?=\s*\()|([A-Za-z_$][\w$]*)(?=\s*:)/g;
  var out = "", last = 0, m;
  while ((m = re.exec(code)) !== null){
    out += esc(code.slice(last, m.index));
    var cls = m[1] ? "tk-com" : m[2] ? "tk-str" : m[3] ? "tk-kw" : m[4] ? "tk-kw" : m[5] ? "tk-num" : m[6] ? "tk-fn" : "tk-attr";
    out += '<span class="' + cls + '">' + esc(m[0]) + "</span>";
    last = m.index + m[0].length;
  }
  return out + esc(code.slice(last));
}
function highlightCSS(code){
  var re = /(\/\*[\s\S]*?\*\/)|('(?:\\.|[^'\\\n])*'|"(?:\\.|[^"\\\n])*")|(@[\w-]+)|([a-zA-Z-]+)(\s*:)|(\b\d+(?:\.\d+)?(?:px|em|rem|%|ms|s|vh|vw)?\b)|([A-Za-z_-][\w-]*)(?=\s*\()/g;
  var out = "", last = 0, m;
  while ((m = re.exec(code)) !== null){
    out += esc(code.slice(last, m.index));
    if (m[1]) out += '<span class="tk-com">' + esc(m[0]) + "</span>";
    else if (m[2]) out += '<span class="tk-str">' + esc(m[0]) + "</span>";
    else if (m[3]) out += '<span class="tk-kw">' + esc(m[0]) + "</span>";
    else if (m[4]) out += '<span class="tk-attr">' + esc(m[4]) + "</span>" + esc(m[5] || "");
    else if (m[6]) out += '<span class="tk-num">' + esc(m[0]) + "</span>";
    else out += '<span class="tk-fn">' + esc(m[0]) + "</span>";
    last = m.index + m[0].length;
  }
  return out + esc(code.slice(last));
}
function highlightHTML(code){
  var out = "", i = 0, n = code.length, mode = null;
  while (i < n){
    if (code.substr(i, 4) === "<!--"){
      var endC = code.indexOf("-->", i + 4);
      if (endC < 0) endC = n - 3;
      out += '<span class="tk-com">' + esc(code.slice(i, endC + 3)) + "</span>";
      i = endC + 3;
    } else if (code[i] === "<" && /[\/!a-zA-Z]/.test(code[i + 1] || "")){
      var j = i + 1, closing = false;
      var tagHtml = '<span class="tk-punc">&lt;</span>';
      if (code[j] === "/"){ closing = true; tagHtml += '<span class="tk-punc">/</span>'; j++; }
      var nameStart = j;
      while (j < n && /[\w-]/.test(code[j])) j++;
      var tagName = code.slice(nameStart, j);
      tagHtml += '<span class="tk-tag">' + esc(tagName) + "</span>";
      while (j < n && code[j] !== ">"){
        if (code[j] === "/" && code[j + 1] === ">"){ tagHtml += '<span class="tk-punc">/</span>'; j++; break; }
        if (/\s/.test(code[j])){ tagHtml += esc(code[j]); j++; continue; }
        var aStart = j;
        while (j < n && /[\w-]/.test(code[j])) j++;
        if (j === aStart){ tagHtml += esc(code[j]); j++; continue; }
        tagHtml += '<span class="tk-attr">' + esc(code.slice(aStart, j)) + "</span>";
        var k = j;
        while (k < n && /\s/.test(code[k])) k++;
        if (code[k] === "="){
          tagHtml += esc(code.slice(j, k)) + '<span class="tk-punc">=</span>';
          k++;
          var vStart = k;
          while (vStart < n && /\s/.test(code[vStart])) vStart++;
          tagHtml += esc(code.slice(k, vStart));
          var q = code[vStart];
          if (q === '"' || q === "'"){
            var vEnd = code.indexOf(q, vStart + 1);
            if (vEnd < 0) vEnd = n - 1;
            tagHtml += '<span class="tk-str">' + esc(code.slice(vStart, vEnd + 1)) + "</span>";
            j = vEnd + 1;
          } else {
            var uEnd = vStart;
            while (uEnd < n && !/[\s>]/.test(code[uEnd])) uEnd++;
            tagHtml += '<span class="tk-str">' + esc(code.slice(vStart, uEnd)) + "</span>";
            j = uEnd;
          }
        }
      }
      if (j < n && code[j] === ">"){ tagHtml += '<span class="tk-punc">&gt;</span>'; j++; }
      out += tagHtml;
      var ln = tagName.toLowerCase();
      if (!closing && ln === "script") mode = "js";
      else if (!closing && ln === "style") mode = "css";
      else if (closing && (ln === "script" || ln === "style")) mode = null;
      i = j;
    } else {
      var next = code.indexOf("<", i);
      if (next < 0) next = n;
      if (next === i) next = i + 1;
      var text = code.slice(i, next);
      out += mode === "js" ? highlightJS(text) : mode === "css" ? highlightCSS(text) : esc(text);
      i = next;
    }
  }
  return out;
}
function highlightCode(code, lang){
  lang = (lang || "").toLowerCase();
  if (!lang) lang = /^\s*</.test(code) ? "html" : "js";
  if (lang.indexOf("html") >= 0) return highlightHTML(code);
  if (lang.indexOf("css") >= 0) return highlightCSS(code);
  return highlightJS(code);
}

function categories(){
  var seen = [], out = ["全部"];
  DOCS.forEach(function(d){ if (seen.indexOf(d.category) < 0){ seen.push(d.category); out.push(d.category); } });
  return out;
}
function filtered(){
  return DOCS.filter(function(d){
    var okCat = state.cat === "全部" || d.category === state.cat;
    if (!okCat) return false;
    if (!state.q) return true;
    var hay = (d.title + " " + d.desc + " " + d.category + " " + d.tags.join(" ")).toLowerCase();
    return hay.indexOf(state.q.toLowerCase()) >= 0;
  });
}

function renderFilters(){
  var bar = document.getElementById("filterbar");
  bar.innerHTML = categories().map(function(c){
    return '<button class="fbtn' + (c === state.cat ? " on" : "") + '" data-cat="' + c + '">' + (c === "全部" ? L10N.all : c) + "</button>";
  }).join("");
  bar.querySelectorAll(".fbtn").forEach(function(b){
    b.addEventListener("click", function(){ state.cat = b.getAttribute("data-cat"); renderHome(); });
  });
}

function renderShelf(){
  var list = filtered();
  var shelf = document.getElementById("shelf");
  document.getElementById("countBadge").textContent = L10N.count(DOCS.length);
  document.getElementById("emptyNote").hidden = list.length > 0;
  document.getElementById("endNote").textContent = list.length ? L10N.shown(list.length) : "";
  shelf.innerHTML = list.map(function(d){
    return '<a class="book" href="#/doc/' + d.id + '" aria-label="' + esc(d.title) + '">' +
      '<span class="book-cover" style="background:' + d.cover.bg + ';color:' + d.cover.ink + '">' +
        '<span class="book-cat">' + d.category + '</span>' +
        '<span class="book-title">' + d.shortTitle + '</span>' +
        '<span class="book-sub">' + d.desc + '</span>' +
        '<span class="book-foot"><span class="status">' + d.status + '</span><span class="book-date">' + d.date + '</span></span>' +
      '</span>' +
      '<span class="book-meta"><span class="m-title">' + d.title + '</span><span class="m-desc">' + d.desc + '</span></span>' +
    "</a>";
  }).join("");
}
function renderHome(){ renderFilters(); renderShelf(); }

/* ---------- 阅读页渲染 ---------- */
/* 来源链接排版（全站定版：frontend/规范/视觉与排版.md「文章文末来源链接块」；本站细则：frontend/pages/tech-notes/规范/来源链接排版.md）：独自一行一块，左侧平台 logo 图标不写文字标签，按域名识别，块间与文字段到第一块均 8px（tech.css section.blk a.src-link） */
var SRC_ICONS = { douyin: "<svg width='22' height='22' viewBox='0 0 24 24' aria-label='抖音'><rect width='24' height='24' rx='6' fill='#000'/><g fill='#25F4EE' transform='translate(-.9,.7)'><circle cx='9' cy='15.5' r='3.1'/><rect x='11.3' y='4.5' width='2' height='11'/><path d='M13.3 4.5q5 .8 4.7 5-1.9-2.7-4.7-2.7z'/></g><g fill='#FE2C55' transform='translate(.9,-.7)'><circle cx='9' cy='15.5' r='3.1'/><rect x='11.3' y='4.5' width='2' height='11'/><path d='M13.3 4.5q5 .8 4.7 5-1.9-2.7-4.7-2.7z'/></g><g fill='#fff'><circle cx='9' cy='15.5' r='3.1'/><rect x='11.3' y='4.5' width='2' height='11'/><path d='M13.3 4.5q5 .8 4.7 5-1.9-2.7-4.7-2.7z'/></g></svg>", bilibili: "<svg width='22' height='22' viewBox='0 0 24 24' aria-label='B站'><rect width='24' height='24' rx='6' fill='#FB7299'/><path d='M7 5.5 10.5 9M17 5.5 13.5 9' stroke='#fff' stroke-width='1.7' stroke-linecap='round'/><rect x='4' y='9' width='16' height='10.5' rx='2.5' fill='none' stroke='#fff' stroke-width='1.7'/><circle cx='9' cy='13.8' r='1.15' fill='#fff'/><circle cx='15' cy='13.8' r='1.15' fill='#fff'/><path d='M9.5 16.8q2.5 1.4 5 0' fill='none' stroke='#fff' stroke-width='1.5' stroke-linecap='round'/></svg>", youtube: "<svg width='22' height='22' viewBox='0 0 24 24' aria-label='YouTube'><rect width='24' height='24' rx='6' fill='#FF0000'/><path d='M10 8.2v7.6L16.4 12z' fill='#fff'/></svg>", github: "<svg width='22' height='22' viewBox='0 0 24 24' aria-label='GitHub'><rect width='24' height='24' rx='6' fill='#111'/><path fill='#fff' d='M7.2 18.4v-4.1c-1.5-.8-2.3-2.2-1.7-4.2L4.7 6.4l3 1.5a7.4 7.4 0 0 1 8.6 0l3-1.5-.8 3.7c.6 2-.2 3.4-1.7 4.2v4.1h-2.6v-3.5H9.8v3.5z'/></svg>", x: "<svg width='22' height='22' viewBox='0 0 24 24' aria-label='X'><rect width='24' height='24' rx='6' fill='#000'/><path d='M6.5 5.5l11 13M17.5 5.5l-11 13' stroke='#fff' stroke-width='2.4' stroke-linecap='round'/></svg>", other: "<svg width='22' height='22' viewBox='0 0 24 24' aria-label='外部链接'><rect width='24' height='24' rx='6' fill='#6B7280'/><path d='M9.5 14.5l5-5M10.5 7h6.5v6.5' fill='none' stroke='#fff' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'/></svg>" };
function srcIcon(url){ if(/douyin\.com/.test(url)) return SRC_ICONS.douyin; if(/bilibili\.com/.test(url)) return SRC_ICONS.bilibili; if(/youtube\.com|youtu\.be/.test(url)) return SRC_ICONS.youtube; if(/github\.com/.test(url)) return SRC_ICONS.github; if(/\/\/(www\.)?(x|twitter)\.com/.test(url)) return SRC_ICONS.x; return SRC_ICONS.other; }
function srcLinks(html){
  return html.replace(/(?:<br>\s*)?(?:抖音|B\s*站|YouTube|GitHub)?\s*<a href="(https:\/\/(?:[\w-]+\.)?(?:douyin\.com|bilibili\.com|youtube\.com|youtu\.be|github\.com|x\.com|twitter\.com)[^"]*)">([^<]*)<\/a>/g, function(m, url, text){
    return '<a class="src-link" href="' + url + '">' + srcIcon(url) + "<span>" + text + "</span></a>";
  });
}
function blockHTML(b){
  if (b.t === "p") return "<p>" + srcLinks(b.html) + "</p>";
  if (b.t === "ul") return "<ul>" + b.items.map(function(i){ return "<li>" + i + "</li>"; }).join("") + "</ul>";
  if (b.t === "code") return '<div class="codecard"><div class="cc-head"><span class="dot" style="background:#FF5F57"></span><span class="dot" style="background:#FEBC2E"></span><span class="dot" style="background:#28C840"></span><span>' + b.lang + '</span></div><pre>' + highlightCode(b.code, b.lang) + "</pre></div>";
  if (b.t === "table"){
    var h = b.head.map(function(x){ return "<th>" + x + "</th>"; }).join("");
    var r = b.rows.map(function(row){ return "<tr>" + row.map(function(c){ return "<td>" + c + "</td>"; }).join("") + "</tr>"; }).join("");
    return '<div class="tablecard"><table><thead><tr>' + h + "</tr></thead><tbody>" + r + "</tbody></table></div>";
  }
  if (b.t === "cards"){
    return '<div class="concept-grid">' + b.items.map(function(c){
      return '<div class="concept"><div class="c-name">' + c.name + '</div><div class="c-en">' + c.en + '</div><p>' + c.desc + "</p></div>";
    }).join("") + "</div>";
  }
  if (b.t === "staircase"){
    return '<div class="svgcard" role="img" aria-label="阶梯时间轴：预加载、延迟加载、按需加载、懒加载依次往后"><svg viewBox="0 0 800 228" xmlns="http://www.w3.org/2000/svg">' +
      '<rect x="6" y="6" width="272" height="38" rx="9" fill="rgba(64,156,255,.18)" stroke="#409CFF" stroke-width="1.5"/><text x="20" y="30" font-size="14" font-weight="700" fill="#9ecbff">预加载：提前、并行地下载</text>' +
      '<rect x="168" y="52" width="330" height="38" rx="9" fill="rgba(255,107,157,.14)" stroke="#ff6b9d" stroke-width="1.5"/><text x="182" y="76" font-size="14" font-weight="700" fill="#ffb3c9">延迟加载：先下载/不阻塞，等解析完或空闲再执行</text>' +
      '<rect x="356" y="98" width="292" height="38" rx="9" fill="rgba(48,209,88,.14)" stroke="#30D158" stroke-width="1.5"/><text x="370" y="122" font-size="14" font-weight="700" fill="#8be9a8">按需加载：进入哪个功能才加载哪个</text>' +
      '<rect x="512" y="144" width="282" height="38" rx="9" fill="rgba(255,159,10,.16)" stroke="#FF9F0A" stroke-width="1.5"/><text x="526" y="168" font-size="14" font-weight="700" fill="#ffcf7a">懒加载：真用到/看到那一刻才加载</text>' +
      '<line x1="10" y1="198" x2="790" y2="198" stroke="rgba(235,235,245,.45)" stroke-width="2"/>' +
      '<line x1="70" y1="190" x2="70" y2="198" stroke="rgba(235,235,245,.6)" stroke-width="2"/><line x1="300" y1="190" x2="300" y2="198" stroke="rgba(235,235,245,.6)" stroke-width="2"/><line x1="540" y1="190" x2="540" y2="198" stroke="rgba(235,235,245,.6)" stroke-width="2"/><line x1="730" y1="190" x2="730" y2="198" stroke="rgba(235,235,245,.6)" stroke-width="2"/>' +
      '<text x="70" y="220" font-size="13" fill="rgba(235,235,245,.65)" text-anchor="middle">HTML 解析</text><text x="300" y="220" font-size="13" fill="rgba(235,235,245,.65)" text-anchor="middle">首屏可交互</text><text x="540" y="220" font-size="13" fill="rgba(235,235,245,.65)" text-anchor="middle">浏览器空闲</text><text x="730" y="220" font-size="13" fill="rgba(235,235,245,.65)" text-anchor="middle">用户点击/滚到</text>' +
      '</svg></div>';
  }
  if (b.t === "concept4"){
    var svgPre = '<svg class="c4-svg" viewBox="0 0 260 54" xmlns="http://www.w3.org/2000/svg" aria-hidden="true"><rect x="4" y="6" width="150" height="12" rx="6" fill="#409CFF"/><rect x="4" y="24" width="110" height="12" rx="6" fill="#7dd3fc"/><rect x="150" y="40" width="90" height="10" rx="5" fill="rgba(64,156,255,.35)"/><text x="162" y="16" font-size="10" fill="#9ecbff">并行先下</text><text x="246" y="49" font-size="10" fill="rgba(235,235,245,.6)">空闲囤下页</text></svg>';
    var svgOnd = '<svg class="c4-svg" viewBox="0 0 260 54" xmlns="http://www.w3.org/2000/svg" aria-hidden="true"><rect x="4" y="20" width="62" height="14" rx="7" fill="#30D158"/><path d="M66 27 H110 M110 27 L150 12 M110 27 H152 M110 27 L150 42" stroke="#30D158" stroke-width="2" fill="none"/><rect x="152" y="5" width="72" height="13" rx="6" fill="rgba(48,209,88,.3)"/><rect x="154" y="21" width="88" height="13" rx="6" fill="#30D158"/><rect x="152" y="37" width="60" height="13" rx="6" fill="rgba(48,209,88,.18)"/><text x="10" y="31" font-size="10" fill="#062b12" font-weight="700">入口</text></svg>';
    var svgLazy = '<svg class="c4-svg" viewBox="0 0 260 54" xmlns="http://www.w3.org/2000/svg" aria-hidden="true"><rect x="4" y="4" width="252" height="30" rx="6" fill="none" stroke="rgba(235,235,245,.4)" stroke-dasharray="5 4"/><text x="10" y="22" font-size="10" fill="rgba(235,235,245,.6)">视口</text><rect x="176" y="14" width="66" height="13" rx="6" fill="#FF9F0A"/><path d="M130 48 V34" stroke="#FF9F0A" stroke-width="2"/><path d="M124 40 L130 33 L136 40" stroke="#FF9F0A" stroke-width="2" fill="none"/><text x="10" y="49" font-size="10" fill="#ffcf7a">滚到 / 点到才加载</text></svg>';
    var svgDefer = '<svg class="c4-svg" viewBox="0 0 260 54" xmlns="http://www.w3.org/2000/svg" aria-hidden="true"><rect x="4" y="8" width="252" height="12" rx="6" fill="#5b7aa6"/><rect x="60" y="26" width="80" height="10" rx="5" fill="#7dd3fc"/><rect x="216" y="26" width="40" height="16" rx="5" fill="#ff8fab"/><text x="10" y="50" font-size="10" fill="rgba(235,235,245,.6)">解析不中断</text><text x="222" y="50" font-size="10" fill="#ffb3c9">末尾执行</text></svg>';
    return '<div class="concept4">' +
      '<div class="c4 blue"><div class="c4-head"><span class="c4-dot" style="background:#409CFF"></span>预加载 Preload / Prefetch</div>' + svgPre + '<p>意思：“马上/以后会用到，先下着，好”。只下、不执行</p><ul><li><code>preload</code> / <code>modulepreload</code>：当前页马上要用，高优先级</li><li><code>prefetch</code>（预取）：下一页可能用，低优先级、空闲时</li></ul><div class="ex">项目里：pages/app.html 21–28 的 8 条 <code>modulepreload</code></div></div>' +
      '<div class="c4 green"><div class="c4-head"><span class="c4-dot" style="background:#30D158"></span>按需加载 On-demand</div>' + svgOnd + '<p>意思：按功能/路由拆包，进入哪个页面或需要哪个能力才加载那部分代码，核心手段是 <code>import()</code></p><div class="ex">项目里：AppController.js:29 <code>import(entry.module)</code> ——去 Recite 只拉 recite/index.js、不拉 concise；home.js:155 选了日语才 <code>import(\'locales/ja.js\')</code></div></div>' +
      '<div class="c4 orange"><div class="c4-head"><span class="c4-dot" style="background:#FF9F0A"></span>懒加载 Lazy load</div>' + svgLazy + '<p>意思：按需加载的“更极致”版本——不是进入页面时，而是用户真的点了 / 元素真的滚进视口时才加载</p><div class="ex">项目里：utils/lazy-feature.js 通用懒加载包装，首次调用才 import 并去重并发；配色编辑器、动作池编辑器、音频播放器（AudioPlayer/lazy.js）</div></div>' +
      '<div class="c4 pink"><div class="c4-head"><span class="c4-dot" style="background:#ff6b9d"></span>延迟加载 Defer</div>' + svgDefer + '<p>意思：资源可以照常下载，但执行/推迟发起，不挡首屏</p><ul><li><code>&lt;script defer&gt;</code>：native-back-button.js、app-viewport.js、algorithm/converter 页脚本（HTML 解析完才执行）</li><li><code>&lt;script async&gt;</code>：html2canvas（下载完立刻执行，不保证顺序）</li><li>app.html:20 CSS <code>media="not all"</code> 推迟转正</li></ul></div>' +
      '</div>';
  }
  if (b.t === "judgeTable"){
    function jb(cls,label){ return '<span class="type-badge '+cls+'">'+label+'</span>'; }
    var rows = [
      ['<code class="inl">&lt;script src&gt;</code> / <code class="inl">&lt;script type="module"&gt;</code>', jb("tb-script","script"), '某个 html 文件（Parser）'],
      ['静态 <code class="inl">import x from \'./a.js\'</code>', jb("tb-script","script"), '导入它的那个 .js 文件'],
      ['动态 <code class="inl">import(\'./a.js\')</code>', jb("tb-script","script"), '调用 import() 的那个 .js'],
      ['<code class="inl">&lt;link rel="modulepreload"&gt;</code>', jb("tb-script","script"), 'html（优先级 High，较早出现）'],
      ['<code class="inl">fetch(url)</code>', jb("tb-fetch","fetch"), '调用 fetch 的 .js'],
      ['<code class="inl">new XMLHttpRequest()</code>', jb("tb-xhr","xhr"), '调用 xhr 的脚本'],
      ['Service Worker 里的 <code class="inl">fetch</code>', '原类型 + ⚙ 齿轮标记', 'sw.js']
    ];
    var rr = rows.map(function(r){ return '<tr><td>'+r[0]+'</td><td>'+r[1]+'</td><td>'+r[2]+'</td></tr>'; }).join("");
    return '<div class="tablecard"><table><thead><tr><th>代码写法</th><th>Network 里的 Type</th><th>Initiator 一般显示</th></tr></thead><tbody>'+rr+'</tbody></table></div>';
  }
  if (b.t === "mnemonic"){
    return '<div class="mnemonic"><b>口诀：</b>import 出来的永远是 script，fetch 出来的永远是 fetch——跟文件后缀无关，所以用 <code>fetch()</code> 去取一个 .js 文件，它会显示为 fetch（项目里就有一个，见下节橙色行）</div>';
  }
  if (b.t === "devtools"){
    var drows = [
      ['recite','document','Other','SPA Shell（pages/app.html）',''],
      ['AppController.js','script','recite（modulepreload）','预加载',''],
      ['bootstrap.js','script','recite（Parser）','&lt;script type=module&gt;',''],
      ['navigation.js','script','AppController.js','静态 import',''],
      ['view-scope.js','script','AppController.js:5','动态 import()',''],
      ['index.js（recite）','script','AppController.js:29','动态 import(entry.module)',''],
      ['index.html（recite）','fetch','AppController.js:30','fetch 页面模板',''],
      ['word-data-client.js','script','VocabularyModel.js:8','按需 import()',''],
      ['manifest / hot（/api/word-data/）','fetch','word-data-client.js','词库 API',''],
      ['chunk…（/api/word-data/）','fetch','word-data-worker.js','Worker 里发起',''],
      ['index.js（concise）','fetch','AppController.js:61','⚠ 是 JS、但用 fetch 预取','hl']
    ];
    var body = drows.map(function(r){
      var badge = r[1]==='script' ? '<span class="type-badge tb-script">script</span>' : r[1]==='fetch' ? '<span class="type-badge tb-fetch">fetch</span>' : '<span class="type-badge tb-doc">'+r[1]+'</span>';
      return '<tr class="'+r[4]+'"><td class="mono">'+r[0]+'</td><td>'+badge+'</td><td class="mono">'+r[2]+'</td><td>'+r[3]+'</td></tr>';
    }).join("");
    return '<div class="devtools"><div class="dt-tabs"><span>Elements</span><span>Console</span><span class="on">Network</span><span>Application</span></div><div class="dt-filters"><span class="on">All</span><span>Fetch/XHR</span><span>Doc</span><span>CSS</span><span>JS</span><span>Img</span><span>Media</span><span>Wasm</span></div><div class="dt-scroll"><table class="dt-table"><thead><tr><th>Name</th><th>Type</th><th>Initiator</th><th>说明</th></tr></thead><tbody>'+body+'</tbody></table></div></div>';
  }
  if (b.t === "timeline2"){
    // SVG 对比条形图：viewBox 800×218，行标签 0–118，条区 128–790（宽 662）
    function R(x,y,w,fill){ return '<rect x="'+x+'" y="'+y+'" width="'+w+'" height="22" rx="5" fill="'+fill+'"/>'; }
    function X(p){ return Math.round(128 + 662 * p / 100); }
    function W(p){ return Math.round(662 * p / 100); }
    var svg = '<svg viewBox="0 0 800 282" xmlns="http://www.w3.org/2000/svg">' +
      '<text x="0" y="18" font-size="16" font-weight="800" fill="#EBEBF5">四者在 defer / async / module 脚本上的区别</text>' +
      '<rect x="330" y="8" width="12" height="12" rx="3" fill="#5b7aa6"/><text x="348" y="19" font-size="12" fill="rgba(235,235,245,.65)">HTML 解析</text>' +
      '<rect x="440" y="8" width="12" height="12" rx="3" fill="#7dd3fc"/><text x="458" y="19" font-size="12" fill="rgba(235,235,245,.65)">下载</text>' +
      '<rect x="512" y="8" width="12" height="12" rx="3" fill="#30D158"/><text x="530" y="19" font-size="12" fill="rgba(235,235,245,.65)">下载 import 依赖</text>' +
      '<rect x="668" y="8" width="12" height="12" rx="3" fill="#ff8fab"/><text x="686" y="19" font-size="12" fill="rgba(235,235,245,.65)">执行</text>' +
      '<text x="0" y="56" font-size="13" fill="#EBEBF5" font-family="monospace">普通 &lt;script&gt;</text>' +
      R(X(0),42,W(34),"#5b7aa6") + R(X(34),42,W(16),"#7dd3fc") + R(X(50),42,W(13),"#ff8fab") + R(X(63),42,W(37),"#5b7aa6") +
      '<text x="0" y="94" font-size="13" fill="#EBEBF5" font-family="monospace">defer</text>' +
      R(X(0),80,W(100),"#5b7aa6") + R(X(88),80,W(12),"#ff8fab") + R(X(32),106,W(14),"#7dd3fc") +
      '<text x="0" y="156" font-size="13" fill="#EBEBF5" font-family="monospace">async</text>' +
      R(X(0),142,W(100),"#5b7aa6") + R(X(46),142,W(13),"#ff8fab") + R(X(32),168,W(14),"#7dd3fc") +
      '<text x="0" y="218" font-size="13" fill="#EBEBF5" font-family="monospace">type="module"</text>' +
      R(X(0),204,W(100),"#5b7aa6") + R(X(88),204,W(12),"#ff8fab") + R(X(34),230,W(14),"#7dd3fc") + R(X(48),230,W(18),"#30D158") +
      '<text x="'+(X(48)+2)+'" y="268" font-size="11" fill="#30D158">下载 import 依赖</text>' +
      '</svg>';
    return '<div class="svgcard" role="img" aria-label="普通、defer、async、module 四种脚本的解析、下载与执行对比条形图">' + svg + '</div>' +
      '<p class="tl2-note">module 脚本默认是 defer 行为；它的静态 import 依赖要先下载完才能执行，链越深越慢——所以项目用 modulepreload 把依赖提前并行拉下来</p>';
  }
  if (b.t === "gantt"){
    // SVG 甘特图：viewBox 800×392，标签区 0–196，图区 204–792（宽 588）
    var C = { doc:"#e9a8e9", pre:"#7dd3fc", on:"#30D158", delay:"#ff8fab", prefetch:"#409CFF", click:"#FF9F0A" };
    function GX(p){ return Math.round(204 + 588 * p / 100); }
    function GW(p){ return Math.max(8, Math.round(588 * p / 100)); }
    var rows = [
      ['app.html (document)', C.doc, 2, 9, ''],
      ['modulepreload ×8', C.pre, 8, 20, '预加载'],
      ['bootstrap.js', C.pre, 12, 10, ''],
      ['import() view-scope.js', C.on, 26, 12, ''],
      ['import() recite/index.js', C.on, 30, 26, '按需'],
      ['fetch recite/index.html', C.on, 30, 18, ''],
      ['import() word-data-client', C.on, 36, 14, ''],
      ['fetch /api/word-data', C.on, 44, 28, ''],
      ['注册 sw.js', C.delay, 52, 12, '延迟'],
      ['fetch concise/index.js', C.prefetch, 80, 14, 'inside:预取（条件满足时）'],
      ['import() AudioPlayer', C.click, 88, 10, 'left:点播放 →'],
      ['import() 配色编辑器', C.click, 88, 10, 'left:点设置 →']
    ];
    var s = '<svg viewBox="0 0 800 392" xmlns="http://www.w3.org/2000/svg">';
    s += '<text x="0" y="18" font-size="15" font-weight="800" fill="#EBEBF5">一次打开 /pages/recite 的加载时间线（四种策略同时出现）</text>';
    var x1 = GX(58), x2 = GX(78);
    s += '<line x1="'+x1+'" y1="30" x2="'+x1+'" y2="352" stroke="#30D158" stroke-width="2" stroke-dasharray="5 5"/><text x="'+(x1+7)+'" y="42" font-size="12" font-weight="700" fill="#30D158">首屏可交互</text>';
    s += '<line x1="'+x2+'" y1="30" x2="'+x2+'" y2="352" stroke="#FFD60A" stroke-width="2" stroke-dasharray="5 5"/><text x="'+(x2+7)+'" y="42" font-size="12" font-weight="700" fill="#FFD60A">空闲</text>';
    rows.forEach(function(r, i){
      var y = 52 + i * 26;
      s += '<text x="196" y="'+(y+13)+'" font-size="11.5" fill="#d7d7de" text-anchor="end" font-family="monospace">' + r[0] + '</text>';
      s += '<rect x="'+GX(r[2])+'" y="'+y+'" width="'+GW(r[3])+'" height="16" rx="5" fill="'+r[1]+'"/>';
      if (r[4].indexOf('inside:') === 0) s += '<text x="'+(GX(r[2])+6)+'" y="'+(y+13)+'" font-size="11" fill="#fff">' + r[4].slice(7) + '</text>';
      else if (r[4].indexOf('left:') === 0) s += '<text x="'+(GX(r[2])-7)+'" y="'+(y+13)+'" font-size="11.5" fill="#ffcf7a" text-anchor="end">' + r[4].slice(5) + '</text>';
      else if (r[4]) s += '<text x="'+(GX(r[2])+GW(r[3])+7)+'" y="'+(y+13)+'" font-size="11.5" fill="rgba(235,235,245,.7)">' + r[4] + '</text>';
    });
    var lx = 0;
    [['预加载',C.pre],['按需',C.on],['延迟',C.delay],['预取',C.prefetch],['点击触发（懒加载）',C.click]].forEach(function(L){
      s += '<rect x="'+lx+'" y="366" width="12" height="12" rx="3" fill="'+L[1]+'"/><text x="'+(lx+18)+'" y="377" font-size="12" fill="rgba(235,235,245,.65)">'+L[0]+'</text>';
      lx += 18 + L[0].length * 13 + 26;
    });
    s += '</svg>';
    return '<div class="svgcard" role="img" aria-label="打开 recite 一次的加载甘特图，四种策略同时出现">' + s + '</div>';
  }
  if (b.t === "phoneLab") return '<div class="phoneframe"><div class="pf-cam"></div><iframe src="spring-settle.html" title="弹簧落位实验台" loading="lazy"></iframe></div><p class="pf-cap">弹簧落位实验台 · 在框内滑动查看，点「开始」播放一轮</p>';
  if (b.t === "callout") return '<div class="callout' + (b.blue ? " blue" : "") + '">' + b.html + "</div>";
  if (b.t === "timeline"){
    function seg(cls, w, label){ return '<span class="tl-seg ' + cls + '" style="width:' + w + '%">' + label + "</span>"; }
    return '<div class="timeline">' +
      '<div class="tl-row"><span class="tl-name">普通</span><span class="tl-track">' + seg("seg-parse",18,"解析") + seg("seg-dl",30,"下载") + seg("seg-exec",16,"执行") + seg("seg-parse",36,"继续解析") + "</span></div>" +
      '<div class="tl-row"><span class="tl-name">async·解析</span><span class="tl-track">' + seg("seg-parse",28,"解析") + seg("seg-exec",17,"插队执行") + seg("seg-parse",55,"继续解析") + "</span></div>" +
      '<div class="tl-row"><span class="tl-name">async·下载</span><span class="tl-track">' + seg("seg-dl",44,"并行下载") + "</span></div>" +
      '<div class="tl-row"><span class="tl-name">defer·解析</span><span class="tl-track">' + seg("seg-parse",62,"解析全程不中断") + seg("seg-exec",16,"按序执行") + seg("seg-wait",22,"") + "</span></div>" +
      '<div class="tl-row"><span class="tl-name">defer·下载</span><span class="tl-track">' + seg("seg-dl",44,"并行下载") + "</span></div>" +
      '<div class="tl-legend"><span><i style="background:#8E8E93"></i>HTML 解析</span><span><i style="background:#409CFF"></i>下载</span><span><i style="background:#FF9F0A"></i>执行</span></div>' +
    "</div>";
  }
  return "";
}

var currentDoc = null;
var __articleLoading = {};
function renderDoc(id){
  var meta = null;
  DOCS.forEach(function(x){ if (x.id === id) meta = x; });
  if (!meta){ location.hash = "#/"; return; }
  var d = (window.__TECH_ARTICLES || {})[id];
  if (!d){
    if (!__articleLoading[id]){
      __articleLoading[id] = true;
      var sc = document.createElement("script");
      sc.src = meta.file;
      sc.onload = function(){ delete __articleLoading[id]; if ((location.hash || "").indexOf("#/doc/" + id) === 0) renderDoc(id); };
      sc.onerror = function(){ delete __articleLoading[id]; location.hash = "#/"; };
      document.head.appendChild(sc);
    }
    return;
  }
  currentDoc = id;
  var root = document.getElementById("docRoot");
  var statusCls = d.status === "已完成" ? " done" : "";
  var toc = d.sections.map(function(s, i){
    return '<a href="#/doc/' + d.id + '" data-sec="' + i + '">' + (CIRCLED[i] || (i + 1)) + " " + s.title.split("：")[0].split("，")[0] + "</a>";
  }).join("");
  var body = d.sections.map(function(s, i){
    return '<section class="blk" id="sec-' + i + '"><h2>' + (CIRCLED[i] || (i + 1)) + " " + s.title + "</h2>" +
      s.blocks.map(blockHTML).join("") + "</section>";
  }).join("");
  root.innerHTML =
    '<div class="doc-head">' +
      '<button class="backlink" id="backBtn"><svg width="16" height="16" viewBox="0 0 24 24" fill="none" aria-hidden="true"><path d="M15 5l-7 7 7 7" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/></svg>' + L10N.back + '</button>' +
      "<h1>" + d.title + "</h1>" +
      '<div class="doc-sub"><span class="doc-status' + statusCls + '">' + d.status + '</span><span>' + d.category + '</span><span class="sep">·</span><span>' + d.date + "</span>" +
      d.chips.map(function(c){ return '<span class="chip">' + c + "</span>"; }).join("") + "</div>" +
      '<nav class="toc">' + toc + "</nav>" +
    "</div>" + body + (d.backup ? '<a href="' + d.backup + '" style="display:none" aria-hidden="true"></a>' : "") +
    '<div class="doc-foot-nav"><button id="backBtn2">' + L10N.back + '</button></div>';
  document.getElementById("backBtn").addEventListener("click", goHome);
  document.getElementById("backBtn2").addEventListener("click", goHome);
  root.querySelectorAll("a[data-pop]").forEach(function(a){
    a.addEventListener("click", function(ev){
      ev.preventDefault();
      var pop = d.popups && d.popups[a.getAttribute("data-pop")];
      if (!pop) return;
      var old = document.getElementById("popMask"); if (old) old.remove();
      var mask = document.createElement("div"); mask.id = "popMask"; mask.className = "pop-mask";
      mask.innerHTML = '<div class="pop-card" role="dialog" aria-modal="true"><button class="pop-x" aria-label="关闭">×</button><h3>' + pop.title + '</h3><div class="pop-body">' + pop.html + '</div>' + (pop.url ? '<a class="pop-link" href="' + pop.url + '" target="_blank" rel="noopener">官网</a>' : '') + '</div>';
      document.body.appendChild(mask);
      history.pushState({ pop: 1 }, "");
      var closed = false;
      function onPop(){ close(true); }
      function close(fromBack){
        if (closed) return; closed = true;
        window.removeEventListener("popstate", onPop);
        mask.remove();
        if (!fromBack) history.back();
      }
      window.addEventListener("popstate", onPop);
      mask.addEventListener("click", function(e){ if (e.target === mask) close(false); });
      mask.querySelector(".pop-x").addEventListener("click", function(){ close(false); });
    });
  });
  root.querySelectorAll(".toc a, a[data-sec]").forEach(function(a){
    a.addEventListener("click", function(ev){
      ev.preventDefault();
      var el = document.getElementById("sec-" + a.getAttribute("data-sec"));
      if (el) el.scrollIntoView({ behavior: "smooth", block: "start" });
    });
  });
  window.scrollTo(0, 0);
}
function goHome(){ location.hash = "#/"; }

/* ---------- 路由 ---------- */
function route(){
  var h = location.hash || "#/";
  var m = h.match(/^#\/doc\/(.+)$/);
  var home = document.getElementById("viewHome");
  var doc = document.getElementById("viewDoc");
  document.getElementById("navHome").classList.toggle("on", !m);
  document.getElementById("navAll").classList.toggle("on", false);
  if (m){
    home.hidden = true; doc.hidden = false;
    var targetId = decodeURIComponent(m[1]);
    if (targetId !== currentDoc) renderDoc(targetId);
  } else {
    currentDoc = null;
    doc.hidden = true; home.hidden = false;
    renderHome();
  }
}
document.getElementById("navAll").addEventListener("click", function(ev){
  ev.preventDefault();
  state.cat = "全部"; state.q = "";
  document.getElementById("searchInput").value = "";
  location.hash = "#/"; route();
});
document.getElementById("searchInput").addEventListener("input", function(e){
  state.q = e.target.value.trim(); renderShelf();
});
window.addEventListener("hashchange", route);
route();
document.getElementById("langBtn").addEventListener("click", function(){
  LANG = LANG === "en" ? "zh" : "en";
  if (window.__saveP) window.__saveP();
  applyLang();
});
applyLang();

/* 主题三态接线：委托公共件 SiteCommon；三态 light/dark/black 对应 Cookie A 日夜位 1/0/2，图标走正本 modeIcon 单枚换芯；浅色取主题 pageBg＋#FFFFFF 卡＋#1C1917 字＋达标语义色，深色用 DARK，纯黑用苹果阶梯表面套（卡 #1C1C1E/子面 #2C2C2E/边框 #38383A）；默认主题 09、无 A 默认纯黑；语言由视图脚本接线、saveP 写 A 时带语言位 */
if(window.SiteCommon){var SC=window.SiteCommon,MODE="black",THEME_IDX=8;
var GB=function(id){return document.getElementById(id)};
function saveP(){SC.writeA({mode:MODE,themeIdx:THEME_IDX,lang:LANG})}
function syncTc(){var m=document.getElementById("tcMeta");if(m)m.setAttribute("content",MODE==="black"?"#000000":MODE==="dark"?"#090D16":SC.THEMES[THEME_IDX].pageBg)}
function applyT(sv){var t=SC.THEMES[THEME_IDX],r=document.documentElement.style;r.setProperty("--th-accent",t.accent);r.setProperty("--th-tag",t.tagBg);if(MODE==="light")r.setProperty("--bg",t.pageBg);else r.removeProperty("--bg");document.querySelectorAll(".swatch-item").forEach(function(el){el.classList.toggle("active",Number(el.getAttribute("data-theme-idx"))===THEME_IDX)});syncTc();if(sv)saveP()}
function applyM(sv){var root=document.documentElement;root.setAttribute("data-mode",MODE);if(SC.modeIcon)GB("themeBtn").innerHTML=SC.modeIcon(MODE);root.style.colorScheme=MODE==="light"?"light":"dark";applyT(false);if(sv)saveP()}
function renderS(){GB("themeSwatchGrid").innerHTML=SC.swatchHTML(LANG,THEME_IDX);document.querySelectorAll(".swatch-item").forEach(function(el){el.addEventListener("click",function(){THEME_IDX=Number(el.getAttribute("data-theme-idx"));applyT(true);stack.requestClose()})})}
var stack=SC.createStack();stack.enableHistory();
(function(){var a=SC.readA();if(a){MODE=a.m==="2"?"black":a.m==="0"?"dark":"light";THEME_IDX=a.t-1}})();
applyM(false);renderS();window.__renderSwatches=renderS;window.__saveP=saveP;
/* 长按禁原生菜单：控件上的 contextmenu 一律拦下；正文文字与输入框放行（用户主动复制场景） */
document.addEventListener("contextmenu",function(e){if(e.target.closest("input,textarea,[contenteditable]"))return;if(e.target.closest("a,button,[role='button'],.chip,.theme-popover-panel"))e.preventDefault()});
SC.pressDrag({el:GB("themeBtn"),itemSelector:".swatch-item",onTap:function(){if(stack.isOpen(GB("themePopover")))stack.requestClose();else{MODE=MODE==="light"?"dark":MODE==="dark"?"black":"light";applyM(true)}},onOpen:function(){stack.open(GB("themePopover"))},onSlide:function(item){if(item){THEME_IDX=Number(item.getAttribute("data-theme-idx"));applyT(true)}},onSelect:function(){stack.requestClose()}});
}
