/* tech 文章数据：一篇一文件，字段格式见 frontend/规范/视觉与排版.md「tech 文章拆分结构」 */
window.__TECH_ARTICLES=window.__TECH_ARTICLES||{};
window.__TECH_ARTICLES["cloudflare-cdn"]={
  id: "cloudflare-cdn",
  title: "Cloudflare CDN 配置：一份能直接套用的推荐配置",
  shortTitle: "Cloudflare CDN 配置",
  category: "网络调试",
  status: "已完成",
  date: "2026-12-09",
  tags: ["Cloudflare", "CDN", "缓存", "Cache Rules", "SSL", "WAF"],
  desc: "一份照抄就能用的 CF 配置：DNS 橙云、SSL Full (Strict)、3 条 Cache Rules、速度与 WAF；再讲透一次请求从浏览器到源站再回来的全程与验证法",
  cover: { bg: "linear-gradient(150deg,#b45309 0%,#451a03 70%)", ink: "#EBEBF5" },
  chips: ["Cloudflare", "CDN"],
  sections: [
    { title: "先说清：接了 CF 之后，请求不再直达源站", blocks: [
      { t: "p", html: "域名接入 Cloudflare 并开橙云后，用户访问的是 <b>CF 的边缘节点</b>，不是你的源站；边缘节点手里有缓存就直接回，没有才回源站取一次，取回来顺手存一份，下一个用户就不用再跑源站" },
      { t: "cards", items: [
        { name: "边缘缓存", en: "Edge Cache", desc: "静态文件存在离用户最近的节点，命中时源站完全不参与，延迟与源站带宽一起省下来" },
        { name: "回源", en: "Origin Pull", desc: "边缘没有缓存、缓存过期或请求不可缓存时，CF 才去源站取；回源次数越少，CDN 用得越对" },
        { name: "橙云与灰云", en: "Proxied / DNS only", desc: "橙云才走 CDN 与 WAF；灰云只是普通 DNS 解析直连源站，缓存、安全与隐藏源站 IP 全部不生效" },
        { name: "缓存状态头", en: "cf-cache-status", desc: "每个响应都带这个头，告诉你这一次到底是命中、回源还是绕过缓存；调 CDN 全靠看它" }
      ]},
      { t: "callout", html: "<b>先记住判断标准</b>：配得对不对，不看后台开关开了多少，只看两件事——静态资源的 cf-cache-status 能变 HIT、源站流量与延迟真的降下来" }
    ]},
    { title: "一份推荐配置：照着填就行", blocks: [
      { t: "table", head: ["项目", "推荐值", "为什么"], rows: [
        ["<b>DNS 记录</b>", "A / AAAA / CNAME 一律开橙云（Proxied）", "不开橙云等于没接 CDN，只剩解析"],
        ["<b>SSL 模式</b>", "Full (Strict)", "CF 到源站也走 HTTPS 且校验证书；选 Flexible 会假加密并容易重定向循环"],
        ["<b>Always Use HTTPS</b>", "开", "HTTP 一律 301 跳 HTTPS，省得源站再配一遍"],
        ["<b>Minimum TLS</b>", "TLS 1.2", "挡掉老旧协议，兼容性基本无损"],
        ["<b>HTTP/3 与 0-RTT</b>", "开", "弱网与移动端建连更快，代价可忽略"],
        ["<b>Brotli</b>", "开", "文本压缩比 gzip 更好，浏览器支持已普及"],
        ["<b>Early Hints</b>", "开", "提前告诉浏览器先下关键资源，首屏更快"],
        ["<b>Automatic HTTPS Rewrites</b>", "开", "自动改掉页面里的 http 资源引用，防混合内容警告"],
        ["<b>WAF</b>", "开启托管规则集（Managed Rules）", "免费档也有基础防护，先开着，别裸奔"],
        ["<b>源站证书</b>", "用 CF Origin CA 证书，有效期 15 年", "免费签发、CF 信任，配 Full (Strict) 正好一对"]
      ]},
      { t: "callout", blue: true, html: "<b>这份配置的取舍</b>：静态资源尽量长缓存、HTML 短缓存、API 与后台不缓存；既吃到 CDN 的速度，又不至于改了页面用户还看旧版" }
    ]},
    { title: "Cache Rules：只配 3 条就够", blocks: [
      { t: "p", html: "新版后台用 <b>Cache Rules</b> 统一管缓存（旧 Page Rules 已停用新购）；顺序自上而下、先命中先执行，所以不缓存的规则要放最前面" },
      { t: "table", head: ["顺序", "匹配范围", "动作", "边缘 TTL"], rows: [
        ["<b>1</b>", "路径含 /api/ 或 /admin/，或带登录 Cookie", "Bypass Cache（不缓存）", "—"],
        ["<b>2</b>", "静态后缀：css / js / png / jpg / webp / svg / ico / woff2 等", "Eligible for cache", "30 天，并开启 Respect strong ETags"],
        ["<b>3</b>", "其余全部（主要是 HTML 页面）", "Eligible for cache", "2 小时；源站给了 Cache-Control 时优先听源站的"]
      ]},
      { t: "code", lang: "text", code: "规则 1 的匹配表达式（Custom filter expression）示例：\n(http.request.uri.path contains \"/api/\") or\n(http.request.uri.path contains \"/admin/\") or\n(http.request.cookies contains \"session\")\n\n静态后缀表达式示例：\nhttp.request.uri.path.extension in {\"css\" \"js\" \"png\" \"jpg\" \"jpeg\" \"webp\" \"svg\" \"ico\" \"woff\" \"woff2\" \"ttf\" \"gif\" \"avif\" \"mp4\"}" },
      { t: "ul", items: [
        "<b>带版本号的文件名最省心</b>：如 app.v12.js，改版即换名，边缘长缓存也不怕发旧文件",
        "<b>HTML 别设长 TTL</b>：页面是入口，入口旧了，里面引用的新文件也加载不到",
        "<b>查询串默认参与缓存键</b>：同一路径不同 ? 参数各存一份；营销参数把缓存打散时，再到 Caching 设置里收紧"
      ]}
    ]},
    { title: "7 步操作流程：在后台点完这一圈", blocks: [
      { t: "ul", items: [
        "<b>第 1 步 · 接入域名</b>：CF 后台 Add a site 输入域名，按提示去注册商把 Nameserver 改成 CF 给的两个；等状态变 Active，急不得，快则几分钟慢则一天",
        "<b>第 2 步 · 对 DNS</b>：接入时 CF 会自动扫一遍现有解析，逐条核对别漏了 MX 与 TXT；网站记录（@ 与 www）确认开橙云，邮件记录保持灰云",
        "<b>第 3 步 · 装源站证书</b>：SSL/TLS → Origin Server 里 Create Certificate 生成 Origin CA 证书，装到源站并把源站 HTTPS 跑通，再回来把加密模式切 Full (Strict)",
        "<b>第 4 步 · 开基础开关</b>：按上一节总表把 Always Use HTTPS、HTTP/3、Brotli、Early Hints 逐个打开",
        "<b>第 5 步 · 配 Cache Rules</b>：Caching → Cache Rules 按顺序建那 3 条，不缓存的放最前，存完看一眼规则顺序有没有被打乱",
        "<b>第 6 步 · 开 WAF</b>：Security → WAF 打开托管规则集；再给 /admin/ 这类敏感路径加一条只允许自己 IP 的规则更稳",
        "<b>第 7 步 · 验证</b>：用下一节的 curl 连测两次，静态文件第二次变 HIT 才算配完；没变就顺着状态头逐项回查"
      ]}
    ]},
    { title: "具体请求流程：一次访问到底走了哪几站", blocks: [
      { t: "table", head: ["步", "发生什么", "关键点"], rows: [
        ["<b>1</b>", "浏览器解析域名，拿到的是 CF Anycast 的 IP，不是源站 IP", "Anycast 就近把用户送到最近的边缘节点，源站地址就此藏住"],
        ["<b>2</b>", "请求先到边缘节点过 TLS 与 WAF / 自定义规则", "恶意请求在这一步就被拦下，到不了源站"],
        ["<b>3</b>", "边缘查自己的缓存：有且没过期 → 直接返回，状态 HIT", "最快的一条路，源站零参与"],
        ["<b>4</b>", "没缓存（MISS）或已过期（EXPIRED）→ 回源站取", "过期时也可能先回旧的再后台刷新，视规则而定"],
        ["<b>5</b>", "回源请求带上 CF-Connecting-IP 等头", "源站日志里要记真实用户 IP 就读这个头，别只记到 CF 的 IP"],
        ["<b>6</b>", "源站返回后，CF 按 Cache Rules 与源站 Cache-Control 决定存不存、存多久", "源站明确写了 no-store / private 的，CF 不会硬存"],
        ["<b>7</b>", "响应回到用户，头里带 cf-cache-status 与 cf-ray", "cf-ray 是这次请求的身份证，报错排查时报它最管用"],
        ["<b>8</b>", "第二个用户再来：重复第 2、3 步，HIT 直接返回", "这就是 CDN 省钱的地方——源站只干了第一次的活"],
        ["<b>9</b>", "动态请求与 API：不查缓存或查了也不用，状态 DYNAMIC / BYPASS，每次都回源", "动态内容要的就是实时，回源才是对的，别硬塞缓存"]
      ]},
      { t: "callout", html: "<b>一句话串起来</b>：DNS 把人领到最近的边缘，WAF 先安检，缓存里有货直接给、没货才回源站进货，进货时决定要不要上架，上架后后面的人都走快速通道" }
    ]},
    { title: "验证：curl 连测两次，看状态从 MISS 变 HIT", blocks: [
      { t: "code", lang: "bash", code: "# 同一个静态文件连测两次，只看关键头\ncurl -sI https://example.com/app.css | grep -iE \"cf-cache-status|cf-ray|cache-control\"\ncurl -sI https://example.com/app.css | grep -iE \"cf-cache-status|cf-ray|cache-control\"\n\n# 第一次多半是 MISS（刚回源取回并存下）\n# 第二次应变 HIT；一直 MISS 就是缓存规则没生效" },
      { t: "table", head: ["cf-cache-status", "含义", "正常吗"], rows: [
        ["<b>HIT</b>", "边缘缓存直接返回", "静态资源的目标状态"],
        ["<b>MISS</b>", "边缘没有，回源取了", "第一次访问正常；反复 MISS 不正常"],
        ["<b>EXPIRED</b>", "缓存过期，回源重新取", "TTL 到期后的第一次属正常"],
        ["<b>DYNAMIC</b>", "按规则这类内容不缓存，每次回源", "HTML 与 API 常见，属预期"],
        ["<b>BYPASS</b>", "被规则明确绕过缓存", "只应出现在你自己设的绕过范围里"],
        ["<b>STALE</b>", "回源出问题，先把旧缓存顶上", "偶发可接受；频发要查源站健康"],
        ["<b>REVALIDATED</b>", "向源站确认过，旧缓存还能接着用", "正常，省了一次完整回源"]
      ]},
      { t: "ul", items: [
        "<b>cf-ray 读法</b>：形如 8f3a…-SIN，后缀是处理这次请求的边缘节点机场代码；用户说慢时先看后缀，确认人是不是被送去了远的节点",
        "<b>改了文件用户还看旧版</b>：Caching → Purge Cache 里按 URL 精准清，别动不动全站清除，全清之后所有人一起回源，源站容易被打满",
        "<b>验收清单</b>：静态文件第二次 HIT ✓ / HTML 是 DYNAMIC 或短 TTL ✓ / API 是 BYPASS 或 DYNAMIC ✓ / HTTPS 无重定向循环 ✓ / 手机与桌面各开一次无混合内容警告 ✓"
      ]}
    ]},
    { title: "避坑：按翻车频率排", blocks: [
      { t: "ul", items: [
        "<b>SSL 选 Flexible 还开了源站强制 HTTPS</b>：两边互相跳，来回重定向直到浏览器报错；记住源站有证书就 Full (Strict)，没证书先装 Origin CA 再切",
        "<b>DNS 忘了开橙云</b>：后台全配好了却一点没生效，先去 DNS 页看那朵云是不是橙色",
        "<b>把带登录态的页面也缓存了</b>：可能把甲的页面发给乙；含 Cookie 与 /admin/、/api/ 的一律先 Bypass，这条规则永远放第一",
        "<b>源站 IP 暴露</b>：灰云子域名、邮件记录与证书申请都可能漏出源站 IP；接了 CF 后最好在源站防火墙只放行 CF 的 IP 段",
        "<b>TTL 设得比改版周期还长又不换文件名</b>：发了新版用户全在看旧文件；要么文件名带版本号，要么改版后记得 Purge"
      ]},
      { t: "callout", blue: true, html: "<b>收尾标准</b>：这篇的配置照抄完，再用 curl 验到 HIT，这次接入才算结束；只把开关打开就走，等于没配" }
    ]}
  ]
};
