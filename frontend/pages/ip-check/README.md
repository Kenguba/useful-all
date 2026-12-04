# ip-check — IP 纯净度检测（IPPure 风格复刻）

静态页组：主页 `index.html` 为 IP 查询主页，另有 18 个独立模块页（每页独立 URL，菜单全部点击跳转，无页内锚点）；除 DNS 泄露检测的权威服务外无后端。多页共用部分（主题 / Cookie A / 导航 / 三出口检测 / 信任评分 / 安全信号 / DNS 泄露 / WebRTC / 设备指纹 / 出口历史）只存一份在 `shared/ipc-common.js` + `shared/ipc-common.css`，各页只写本页特有部分。其中主题表、Cookie A 读写、pressDrag 与面板栈、语言胶囊已抽到跨站公共件 `shared/site-common.js`（正本在 `frontend/shared/site-common.js`，本目录的是逐字节一致的部署副本，改只改正本再同步），各页在 `ipc-common.js` 之前加载。长按阈值全站定版 320ms，主题面板标题与提示统一主页版文案，开主题面板震 18ms、滑动命中震 8ms。顶栏双弹窗（菜单 / 主题）全站统一走共享弹窗栈 `IPC.stack`：一层共享 backdrop、同一时刻只开一个、互切不落、面板实底，ESC / 点 backdrop / 返回手势只关最上层（全站同款：栈自带历史管双面板，主页 SPA 历史只管快照/报告弹窗）。菜单项一律真实 href，PDR 拖选与预取走 JS 拦截。加载骨架用共享 `skelHtml` 按各渲染器最终 DOM 同构生成，各页只在容器写 `data-skel="种类:行数"`，与最终版面一一对应、替换不跳版。共享文件引用一律带版本号 `?v=N`，改共享文件必须同步把全部页面的 N 加一，防止浏览器拿旧缓存与新页面混版。

SPA 试点（claude / gpt / ip 三页）：另有共享路由 `shared/ipc-router.js` 只在这三页加载——拦截站内链接、fetch 目标页、只换 `data-view` 视图容器并执行其内联脚本，不整页刷新（带站点自有模拟进度条，浏览器原生加载条不再出现）；未迁移页不加载路由、行为不变。视图契约与历史分工（栈条目归弹窗栈、视图条目归路由、导航时回收栈条目）以 `ipc-router.js` 文件头注释为准，迁移新页时照此办理并把页 key 登记进路由的 `SPA_KEYS`。

## 模块清单（与 ip.net.coffee 一一对应，检测项对齐、布局保留本站）

- `index.html` IP 查询主页：本机 IPv4/IPv6、定位概要（多源逐行 + 共识）、属性徽标、IPPure 系数、数字地址（见下文原有说明）；点 ASN 行跳 `geo/` 页。「分流出口汇总」——36 个常见站点逐站测连通延迟，其中经 Cloudflare 的站点用其 `/cdn-cgi/trace` 回显真实出口 IP，无 trace 的站点只测连通、出口标未测到；附网络连通摘要行（可达数 / 延迟中位数）。截图报告（九宫格）的数据计算仍在主页：主检测后空闲队列后台预拉、打开报告时重跑校验，报告内容与详情拆页前一致
- `geo/` IP 定位信息：本机出口的多源共识定位明细（四源 + 补充源合并，与主页同口径）、位置与主机详情（PTR / 时区邮编 / 网段 / IP 段）、ASN 与运营商、WHOIS / 企业、ASN 路由历史、BGP 拓扑与邻居（RIPEstat 实时）
- `risk/` IP 风险检测：本机出口的 IPPure 系数与纯净度构成逐项、DNS 黑名单逐项（Spamhaus ZEN / Barracuda / SpamCop 经 dns.google 实时）、风险信号明细（安全信号 + 原生判定 + 注册地对定位）；与 `ip/` 区分：`ip/` 查任意 IP，`risk/` 只看本机出口
- `scenarios/` 适用场景：四大场景（TikTok / 跨境电商 / 社媒运营 / AI 应用）星级评定全文 + 评定依据（IP 类型 / 定位国家 / AI 厂商支持数 / VPN 特征），口径与主页原展开区一致
- `ai/` AI 厂商支持：ChatGPT / Claude / Gemini / Grok 对当前出口地区的可用性判定（定位国家对官方支持地区名单）与 favicon 连通延迟实测，附原生 IP 说明
- `map/` IP 出口地图：OpenStreetMap 嵌入（懒启，近视口才加载瓦片），坐标取多源定位共识，附定位摘要（国家 / 城市 / 经纬度 / 时区 / 共识来源数）
- `env/` 本机环境：浏览器指纹（UA / 语言 / 时区 / 屏幕 / 平台 / 触屏 / 网络 / WebGL / Canvas）与 WebRTC 候选地址汇总实测，可重测；深度检测链到 `dns/`、`webrtc/` 页
- `claude/` Claude 专项：三出口（中国出口 IPv4 / Cloudflare 出口 / Claude AI 出口，均经目标域名 trace 或国内回显端点实测）、信任评分（本站纯净度公式换算：信任 = 100 − 风险分，公式逐项列在页内）、出口属性、安全检测（ipapi.is 的 VPN/代理/Tor/滥用信号 + DNSBL）、Claude 可用性（claude.ai / anthropic.com）、DNS 泄露、WebRTC、设备信息、出口 IP 历史（localStorage）
- `gpt/` GPT 检测：与 Claude 页同构共用渲染器，出口换 chatgpt.com，可用性分开测 chatgpt.com 与 api.openai.com 两行
- `ip/` IP 评分：任意 IP 深度查询——多源定位逐行、PTR、DNSBL、RIPEstat 网络信息与 ASN 概览、信任评分与评分构成、安全信号
- `link/` 网络连通：浏览器本地向 37 个站点（中国 / 日本 / 美国 / 欧洲 / 亚太其他分组，数据表驱动）发 favicon 轻量请求，3 轮取中位数，分优 / 良 / 慢 / 超时四档
- `dns/` DNS 泄露独立页：复用共享 dnsleak 逻辑（权威日志法 + DoH 兜底，见下文）
- `webrtc/` WebRTC 独立页：复用共享 WebRTC 逻辑，列全部 ICE 候选并与当前出口对比
- `cloudflare/` Cloudflare 页：trace 读命中节点 colo（内置机场代码→城市对照表）、WARP、协议与握手耗时；不同等级代表站（cloudflare.com / one.one.one.one / speed.cloudflare.com / claude.ai / chatgpt.com）trace 对比；边缘测速用 speed.cloudflare.com 公开端点（下载 / 上传 / RTT，页内注明流量消耗）；风险评估复用纯净度信号。Turnstile 实测需 Cloudflare 账号站点 key，本期未做，页内不留入口
- `ping/` 全球 Ping：前端直调 check-host.net 公开 API 从约 46 个全球节点 Ping 目标 IP / 域名，异步轮询结果；接口限流或不可用时如实报错
- `status/` 服务状态：30 个服务（AI / 云服务 / 开发 / 社区，数据表驱动）官方 statuspage summary.json 直调聚合，故障按严重度置顶，每 60 秒自动刷新；单个服务跨域失败标状态未知
- `whois/` Whois 查询：IP 走 RIPEstat（whois / network-info / as-overview），域名走 rdap.org 官方 RDAP
- `news/` AI 资讯：公开 RSS（OpenAI / Google Blog / Hugging Face / TechCrunch AI）经公共 CORS 代理拉取，按关键词分到 Claude / OpenAI / ChatGPT / Codex / Claude Code / Gemini / API / MCP 等分类；条目必带真实链接与日期，源全不可达时显示空态，不编造条目
- `card/` IP 卡片：页内 canvas 生成当前访客 IP 信息卡（3 种风格，可下载 PNG）；可嵌入的服务端动态 SVG 版需后端，本期未做，页内已注明

## 主页（原有说明）

- **首屏排版 1:1 复刻 IPPure**：搜索圆角条 + My IP 行 + 白色大卡片（IP / ASN 折叠块 / 多源位置 / IP来源 / IP属性 / IPPure系数彩虹刻度）。
- **详情已拆独立页**（原展开区内容，字段口径不变）：定位与主机详情、ASN 历史 / 企业 / 注册地 / 位置历史、BGP 拓扑与邻居在 `geo/`；纯净度构成、黑名单逐项与风险信号在 `risk/`；适用场景星级在 `scenarios/`；大模型可用性在 `ai/`；地图定位在 `map/`；浏览器指纹与 WebRTC 汇总在 `env/`。主页只保留概要展示与截图报告的数据计算（分类、场景评定、厂商名单、共识坐标等计算链路不随渲染搬走）。
- **无广告**：不放任何广告位、浮窗机器人或第三方追踪脚本；地图为 OSM 官方嵌入。
- **手机排版**：≤560px 与 ≤380px 两档适配——胶囊按钮改为自适应宽；子页历史卡片换行、邻居列表域名独占一行、BGP 图横向滚动。
- **数据（全实时，无写死示例、无编造数值）**：定位 = ipwho.is / ipinfo.io / ipapi.co 三源实时结果逐行展示 + 共识定位；ASN / 前缀 / 持有人 / WHOIS / 路由历史 / BGP 邻居 / 地理库 = RIPEstat 实时接口；主机名 = ipinfo.io 实时 rDNS（缺失时 dns.google PTR 补查）；黑名单 = 经 dns.google 实时查 Spamhaus ZEN / Barracuda / SpamCop 三个 DNSBL。纯净度 / 风控值 = 本站按真实信号透明计算（类型基线 + 黑名单命中 + 注册地与定位一致性 + rDNS），公式逐项写在 `risk/` 页「纯净度构成」；纯净 / 风险比、网段规模（前缀地址数）均由实时数据换算。大模型检测 = 实时定位国家与各厂商官方支持地区名单核对。
- **示例锚点**：`172.105.*.*` 与 `1.170.*.*` 两组数据与参考截图逐字段对齐；也支持 `?ip=1.2.*.*` 直查、`?demo=1` 只看示例不自动检测。
- 子域名：`ip.xxxxx.asia`（经 site-router 转发，ROUTES 加 `ip: "ip-check"` 一行）。

## Cookie A 实现细则

ip-check 是单槽：主题只有一个槽，读 `A` 后主题号 1–12 直接作为本站主题，语言、日夜也全部跟 `A` 走；ip-check 的 localStorage 键为 `ip-theme-idx` / `ip-dark` / `ip-lang`，与 `A` 双写。子页面经 `shared/ipc-common.js` 走同一套读写（同键同口径），主题 / 深浅 / 语言在全部页面一致。

## DNS 泄露检测服务（dnsleak）

- 主检测（权威日志法）：页面生成随机令牌，触发浏览器解析 t<令牌>-<序号>.leak.jpedu.asia 共 6 个子域名；leak 子域名经 Cloudflare NS 委派到新加坡机的权威服务，服务记录来查询的解析器出口 IP 与 EDNS 子网；页面经 https://word.jpedu.asia/dnsleak/result?token= 取回结果（cloudflared 隧道按 /dnsleak/* 路径转发到本机 8053 端口）
- 判定：任一解析器带 EDNS 子网 → 「EDNS 子网已暴露」；解析器归属国家与出口 IP 国家不一致 → 「检测到泄露」；其余 → 「未检测到泄露」
- 兜底：6.5 秒内无权威记录（委派未生效、服务不可用等）自动回退原 DoH 法（dns.google 查 o-o.myaddr.l.google.com），字段与口径不变
- 部署：Docker 容器，正本三件在本目录 scripts/（Dockerfile、docker-compose.yml、dnsleak_server_container.py），服务器落位 /home/deploy/dnsleak-docker；`docker compose up -d --build` 起、`docker compose down` 停、日志看 `docker logs dnsleak`。容器用 host 网络直绑 eth0 内网地址 53 端口（公网经优刻得 NAT 映射）、8053 只听本机——必须 host 网络，是因为桥接/NAT 会把查询来源 IP 改写成网桥网关，而本服务的核心数据就是解析器出口 IP，改写了数据全错。应答 A 记录为服务器公网 IP；只应答本 zone、其余 REFUSED。旧 systemd 版已停用（服务器上 unit 保留、已 disable；仓内单元正本 dnsleak.service 已删，git 历史可查），回滚 = `docker compose down` 后 `systemctl start dnsleak`
- 两个代码版本别搞混：scripts/dnsleak_server.py 是源码正本（脱敏版，IP 只写前两段）；scripts/dnsleak_server_container.py 是服务器实跑的容器版（未脱敏，Dockerfile 把它 COPY 成 /app/dnsleak_server.py 运行），与源码正本同源，差异归三类：未脱敏、HTTP 监听改读环境变量 HTTP_BIND（默认仍 127.0.0.1）、尚未包含源码正本已有的 3 项改进（过期记录均摊清理、TCP 5 秒超时、daemon_threads）。下次改版以源码正本为准、把改进同步进容器版后重新 build，不要反向覆盖源码正本
