/* tech 文章数据：一篇一文件，字段格式见 frontend/规范/视觉与排版.md「tech 文章拆分结构」 */
window.__TECH_ARTICLES=window.__TECH_ARTICLES||{};
window.__TECH_ARTICLES["script-link-loading"]={
  id: "script-link-loading",
  title: "script 与 link 的加载方式：预加载、延迟、按需与懒加载",
  shortTitle: "script 与 link 的加载方式",
  category: "前端加载",
  status: "已完成",
  date: "2026-11-19",
  tags: ["script", "link", "preload", "prefetch", "defer", "async", "懒加载", "按需加载"],
  desc: "把资源加载的时机一次分清：什么往前提、什么往后推、什么等触发；含 script 五种写法、link 预加载家族与 Network 面板分辨法",
  cover: { bg: "linear-gradient(150deg,#1d3a5f 0%,#0d1b2e 70%)", ink: "#EBEBF5" },
  chips: ["script", "link", "head"],
  sections: [
    { title: "先分清四件事：往前提还是往后推", blocks: [
      { t: "p", html: "所有加载优化本质上只做一件事——<b>调整资源被发现、被下载、被执行的时机</b>；先按方向分成两组：往前提的是预加载与预取，往后推的是延迟加载与懒加载，按需加载则不排队、等触发" },
      { t: "staircase" },
      { t: "concept4" },
      { t: "table", head: ["方式", "时机", "优先级", "给谁用", "写在哪"], rows: [
        ["<b>preload</b>", "本页解析早期", "高", "本页关键资源：首屏字体、首屏图、关键脚本", "link 标签写在 head"],
        ["<b>prefetch</b>", "浏览器空闲时", "最低", "下一页大概率用到的资源", "link 标签写在 head"],
        ["<b>defer / async</b>", "下载并行；执行推迟", "中", "非首屏必需的脚本", "script 标签属性"],
        ["<b>loading=lazy</b>", "快进入视口时", "低", "视口外的图片与 iframe", "img / iframe 属性"],
        ["<b>动态 import()</b>", "触发条件成立时", "触发时才定", "重功能模块、点开才用的库", "JS 代码里手动调用"]
      ]},
      { t: "callout", html: "<b>一句话记法</b>：预加载与预取是把时机往前提，延迟与懒加载是往后推，按需加载是等信号；先判断方向，再选具体写法" }
    ]},
    { title: "script 的五种加载：普通、async、defer、module、内联", blocks: [
      { t: "p", html: "脚本的麻烦在于它同时占三件事——<b>下载、执行、挡解析</b>；五种写法的区别，就是这三件事的排布不同" },
      { t: "timeline2" },
      { t: "ul", items: [
        "<b>普通脚本</b>：解析到标签就停下，下载完、执行完才继续解析；放在 head 会白屏，惯例放 body 末尾",
        "<b>async</b>：与解析并行下载，下完立刻插队执行；多个 async 之间<b>不保证顺序</b>，只适合互不依赖的独立脚本，如统计、广告",
        "<b>defer</b>：与解析并行下载，等整页解析完再<b>按书写顺序</b>依次执行；业务脚本的默认选择",
        "<b>type=module</b>：自带 defer 语义，执行前先按 import 把整棵依赖图拉齐；作用域独立，默认严格模式",
        "<b>内联脚本</b>：没有下载环节，async 与 defer 都<b>不生效</b>；解析到哪执行到哪，想推迟只能靠事件或手动封装"
      ]},
      { t: "code", lang: "html", code: "<!-- 普通：阻塞解析 -->\n<script src=\"app.js\"><\/script>\n\n<!-- async：下完即执行，不保证顺序 -->\n<script async src=\"analytics.js\"><\/script>\n\n<!-- defer：解析完按顺序执行，业务脚本默认 -->\n<script defer src=\"main.js\"><\/script>\n\n<!-- module：自带 defer，先拉依赖图 -->\n<script type=\"module\" src=\"entry.js\"><\/script>" }
    ]},
    { title: "link 预加载家族：preload、prefetch、preconnect、modulepreload", blocks: [
      { t: "p", html: "link 的 rel 家族只管<b>提前准备</b>，不负责执行；准备的东西分四种：文件本身、下一页的文件、连接通道、模块依赖图" },
      { t: "ul", items: [
        "<b>preload</b>：给本页加急，明确告诉浏览器这个资源马上要用；<code class=\"inl\">as</code> 必须写对类型，浏览器按它定优先级与请求头",
        "<b>prefetch</b>：空闲时低优先级囤下一页的资源；当前页一点不抢，跳过去时直接命中",
        "<b>preconnect</b>：只建连不拿货，提前走完 DNS、TCP、TLS 三步握手；跨域接口与字体域名常用",
        "<b>dns-prefetch</b>：preconnect 的轻量版，只提前解析 DNS；便宜但只省第一步",
        "<b>modulepreload</b>：顺着 import 把整棵模块依赖图一次拉齐，避免瀑布式逐层发现",
        "<b>prerender</b>：更激进，连下一页都提前渲染好；跳转瞬间呈现，代价也最大，按场景慎用"
      ]},
      { t: "code", lang: "html", code: "<!-- 本页加急：as 必须写对 -->\n<link rel=\"preload\" href=\"font.woff2\" as=\"font\" type=\"font/woff2\" crossorigin>\n<link rel=\"preload\" href=\"hero.jpg\" as=\"image\" fetchpriority=\"high\">\n\n<!-- 囤下页：空闲低优先级 -->\n<link rel=\"prefetch\" href=\"next-page.js\" as=\"script\">\n\n<!-- 只建连不拿货 -->\n<link rel=\"preconnect\" href=\"https://api.example.com\" crossorigin>\n<link rel=\"dns-prefetch\" href=\"https://cdn.example.com\">\n\n<!-- 模块依赖图一次拉齐 -->\n<link rel=\"modulepreload\" href=\"chunk-a.js\">" },
      { t: "callout", html: "<b>字体 preload 必须带 crossorigin</b>：字体请求天生走跨域模式，不带这个属性浏览器会把字体下载两遍；另外 preload 的资源若约 3 秒内没被用上，控制台会发出警告——加急了又不用，等于白抢带宽" },
      { t: "table", head: ["排名（从小到大）", "方式", "实际拿走的东西"], rows: [
        ["<b>1</b>", "<b>dns-prefetch</b>", "只问一句域名对应哪个 IP；不建连、不拿文件"],
        ["<b>2</b>", "<b>preconnect</b>", "把 DNS、TCP、TLS 三步握手做完；仍然不拿任何文件"],
        ["<b>3</b>", "<b>preload / prefetch</b>", "一个具体文件，大小就是文件本身；区别只在时机与优先级"],
        ["<b>4</b>", "<b>modulepreload</b>", "顺着 import 拉一棵依赖树，是一组文件"],
        ["<b>5</b>", "<b>prerender</b>", "下一页的全部资源拿齐并整个渲染好，等于提前开好一整页"]
      ]}
    ]},
    { title: "懒加载：快进视口才加载", blocks: [
      { t: "p", html: "懒加载的判断标准只有一个——<b>用户快要看见了才加载</b>；原生支持最好用，剩下的交给 IntersectionObserver 当哨兵" },
      { t: "ul", items: [
        "<b>img / iframe</b> 直接写 <code class=\"inl\">loading=\"lazy\"</code>；浏览器按距离视口的远近自动决定何时发请求",
        "配 <code class=\"inl\">decoding=\"async\"</code> 让图片解码不占主线程；再写死 <code class=\"inl\">width / height</code> 或宽高比占位，图没到之前版式不跳动",
        "<b>首屏图禁用 lazy</b>：首屏大图反而要 <code class=\"inl\">fetchpriority=\"high\"</code> 往前提，写了 lazy 等于亲手拖慢首屏",
        "非图片内容（卡片、评论区、重组件）用 <b>IntersectionObserver</b> 观察哨兵元素，进入预设范围就触发加载"
      ]},
      { t: "code", lang: "html + js", code: "<!-- 原生懒加载 -->\n<img src=\"photo.jpg\" loading=\"lazy\" decoding=\"async\" width=\"800\" height=\"600\" alt=\"\">\n<iframe src=\"map.html\" loading=\"lazy\"><\/iframe>\n\n<!-- 首屏图：不懒加载，反而加急 -->\n<img src=\"hero.jpg\" fetchpriority=\"high\" alt=\"\">" },
      { t: "code", lang: "js", code: "// 哨兵模式：提前 300px 触发，只触发一次\nvar io = new IntersectionObserver(function (entries) {\n  entries.forEach(function (e) {\n    if (e.isIntersecting) {\n      loadMore();           // 加载下一批\n      io.unobserve(e.target);\n    }\n  });\n}, { rootMargin: '300px' });\nio.observe(document.querySelector('#sentinel'));" },
      { t: "callout", blue: true, html: "<b>rootMargin 就是提前量</b>：设 300px 表示离视口还有 300px 时就开工，用户滚到时内容刚好就位；列表触底加载用的正是这个哨兵模式——底部放一个空元素，哨兵一露头就拉下一页" }
    ]},
    { title: "按需加载：行为或条件触发才加载", blocks: [
      { t: "p", html: "按需加载不看位置看<b>信号</b>；信号没来，资源就不存在——首屏包里不该塞一个用户可能永远点不开的功能" },
      { t: "table", head: ["触发条件", "典型场景", "常用写法"], rows: [
        ["<b>点击</b>", "点按钮才用的重库，如导出、生成图片", "事件里动态 import()"],
        ["<b>路由 / 页签切换</b>", "进了某个页面才需要的代码", "路由懒加载、分包"],
        ["<b>滚到某区块</b>", "页面下半段的重组件", "IntersectionObserver 触发 import()"],
        ["<b>浏览器空闲</b>", "不紧急的统计、预热", "requestIdleCallback 里加载"],
        ["<b>悬停预取</b>", "鼠标悬停链接时大概率会点", "hover 时先 prefetch 目标资源"]
      ]},
      { t: "code", lang: "js", code: "// 点「生成图片」才加载 html2canvas，没点就不下载\nbtn.addEventListener('click', async function () {\n  var { default: html2canvas } = await import('html2canvas');\n  var canvas = await html2canvas(node);\n  // ...生成并下载图片\n});\n\n// 手动建 script 标签：动态插入的脚本默认是 async 行为\nfunction loadScript(src) {\n  return new Promise(function (res, rej) {\n    var s = document.createElement('script');\n    s.src = src; s.onload = res; s.onerror = rej;\n    document.head.appendChild(s);\n  });\n}" },
      { t: "callout", html: "<b>注意动态脚本的顺序</b>：手动 createElement 插入的脚本默认按下完先执行的 async 行为跑；多个之间有依赖时，要把 <code class=\"inl\">s.async = false</code> 显式关掉才会按插入顺序执行" }
    ]},
    { title: "样式与字体：别让 CSS 与字体挡住首屏", blocks: [
      { t: "ul", items: [
        "<b>stylesheet 是渲染阻塞</b>：CSS 没下完，浏览器不敢画页面；外链样式表放 head 是惯例，但大文件会拖慢首屏",
        "<b>关键 CSS 内联</b>：首屏用到的那一小撮样式直接写进 HTML 的 style 标签，其余样式再异步补上",
        "<b>preload 转正写法</b>：先以 preload 把 CSS 当文件下载，下载完成时把它切换成 stylesheet 生效，实现样式异步加载",
        "<b>字体</b>：首屏字体用 preload 加急；配 <code class=\"inl\">font-display: swap</code>，字体没到先用系统字体顶着，到货再换，避免文字长时间隐形"
      ]},
      { t: "code", lang: "html + css", code: "<!-- CSS 异步转正：下完才切换为 stylesheet -->\n<link rel=\"preload\" href=\"app.css\" as=\"style\" onload=\"this.onload=null;this.rel='stylesheet'\">\n<noscript><link rel=\"stylesheet\" href=\"app.css\"><\/noscript>\n\n<!-- 字体：先出字，到货再换 -->\n<style>\n@font-face {\n  font-family: 'MyFont';\n  src: url('font.woff2') format('woff2');\n  font-display: swap;\n}\n<\/style>" }
    ]},
    { title: "怎么选：一张决策表", blocks: [
      { t: "table", head: ["资源", "选什么", "别选什么"], rows: [
        ["<b>业务主脚本</b>", "defer 或 type=module", "async（顺序不可控）"],
        ["<b>独立第三方脚本</b>", "async", "defer（会拖住业务顺序队列）"],
        ["<b>首屏字体</b>", "preload + font-display: swap", "裸 @font-face 等发现"],
        ["<b>首屏大图</b>", "fetchpriority=high，可配 preload", "loading=lazy"],
        ["<b>长列表图片</b>", "loading=lazy + 宽高占位", "一次性全量加载"],
        ["<b>重功能（如生成图片）</b>", "点击触发动态 import()", "打进首屏主包"],
        ["<b>下一步页面</b>", "prefetch 空闲囤货", "preload（会跟本页抢带宽）"],
        ["<b>跨域接口 / 字体域名</b>", "preconnect 提前建连", "等请求发出才握手"]
      ]},
      { t: "callout", blue: true, html: "<b>判断顺序</b>：先问这个资源本页用不用——不用就 prefetch 囤给下页或干脆按需；再问首屏用不用——首屏要用且发现得晚，才轮到 preload 加急；其余的，能 defer 就 defer、能 lazy 就 lazy" }
    ]},
    { title: "常见的坑：八个高频翻车点", blocks: [
      { t: "ul", items: [
        "<b>preload 了不用</b>：加急下载完没人用，纯浪费带宽，控制台还会警告",
        "<b>as / crossorigin 写错</b>：as 写错类型会被下两遍或优先级错乱；字体不带 crossorigin 必然下两遍",
        "<b>async 互相依赖</b>：两个 async 脚本有先后依赖时，下完顺序随机，迟早翻车",
        "<b>给内联脚本加 defer</b>：内联脚本没有下载过程，defer 与 async 都不生效",
        "<b>以为 preload 会执行</b>：preload 只下载不执行，脚本仍需 script 标签正式引入",
        "<b>把 prefetch 当缓存保险</b>：prefetch 只是低优先级囤货，浏览器可以丢弃，不保证跳转时还在",
        "<b>懒加载没占位</b>：图片没写宽高，加载瞬间版式跳动，点着点着按钮就跑了",
        "<b>什么都往前提</b>：全员高优先级等于没有优先级，真正的关键资源反而被堵住"
      ]}
    ]},
    { title: "在 Network 面板怎么分辨", blocks: [
      { t: "p", html: "判断方法只看两列：<b>Type（类型）</b>和 <b>Initiator（发起者）</b>；写法对不对，不用猜，对照下表一看便知" },
      { t: "judgeTable" },
      { t: "mnemonic" },
      { t: "ul", items: [
        "<b>Priority 列</b>：preload 的资源显示 High 或 Highest，prefetch 显示 Lowest，懒加载的图在触发前根本不在列表里",
        "<b>Initiator 列</b>：能看出是谁把请求带起来的——是解析器、是 preload 链接，还是某段 JS 动态发出的",
        "<b>瀑布图位置</b>：请求条出现得越靠前说明发现得越早；defer 的脚本执行点压在解析完成之后",
        "<b>重复请求</b>：同一文件出现两条，多半是 as 或 crossorigin 写错导致下两遍，回代码里对那一行",
        "<b>懒加载验证</b>：停在页面顶部刷新，长列表的图不该出现；慢慢往下滚，图片逐条冒出来，就是懒加载在按预期工作",
        "<b>按需验证</b>：不点按钮时重库不在列表里；点下按钮的那一刻请求才发出，就是按需加载生效"
      ]},
      { t: "callout", html: "<b>排查顺序</b>：先看有没有（不该来的来了没有、该来的来了没有），再看顺序与优先级，最后看有没有重复；三步走完，加载问题基本定位" }
    ]},
    { title: "以一次打开 recite 为例：Network 与加载时间线", blocks: [
      { t: "p", html: "示意图：打开 <code class=\"inl\">/pages/recite</code> 后 Network 面板大致会看到这样（只列代表行）" },
      { t: "devtools" },
      { t: "p", html: "同一一次打开，四种策略会同时出现——预加载抢在最前面、按需跟着路由走、延迟把执行推到解析之后、预取与懒加载等到空闲或点击才动" },
      { t: "gantt" }
    ]}
  ]
};
