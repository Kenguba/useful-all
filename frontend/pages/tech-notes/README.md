# 技术开发文档（tech）

个人技术笔记站：https://tech.jpedu.asia/

- 类别：仅子域名 `tech.xxxxx.asia`，不进总汇——不加总汇短路径、不上首页卡片（与 blog / media 同类）；子域名经 site-router 转发，留档改动见 `backend/site-router.js.back`
- 形态：纯静态单文件站，hash 路由 `#/`（首页书架）与 `#/doc/<id>`（阅读页）；文档数据集中在 `index.html` 内的 `DOCS` 数组，加一篇只往数组加一条，首页书架、筛选、搜索与阅读页自动渲染，不改视图结构
- 主题与三态（2026-12-05 批 1 接入）：走全站公共件 site-common（绝对地址引用 `https://jpedu.asia/shared/site-common.js` 加本站 `site-common.js` 副本回退加守卫，12 色主题面板、三态与长按 320ms 滑动选都委托公共件，本站只留样式与状态接线；持久化走跨站 Cookie A 三段位；语言位批 2 已接：顶栏语言胶囊中英切换、界面文案走字典切换、文档数据（DOCS）不译）；三态 light / dark / black 对应 Cookie A 日夜位 1 / 0 / 2，单击循环，图标太阳 / 半实心圆 / 全实心月亮按 data-mode 三值以 0.45s 缓入缓出交叉过渡；默认主题 09 晨曦微光，无 Cookie A 时默认纯黑
- 三态色板：浅色 pageBg 取所选主题的 pageBg、卡片 #FFFFFF、文字 #1C1917、语义色达标版（蓝 #0066CC / 绿 #1F9D4D / 红 #D70015）；深色用公共件母版 DARK（页 #090D16 / 卡 #151F32 / 子卡 #1B273D / 字 #F8FAFC）；纯黑保留本站原有纯黑系（页 #000000、卡 #0A0A0C / #121214 / #1C1C1E，data-mode="black" 独立标记关罩层）；品牌橙 #FF9F0A 只作点缀，不让位主题 accent
- 标志：本站专属 logo 为内联 SVG（文档页加 `</>` 代码符，橙色只点在代码符上），`favicon.svg` 与顶栏同图；此前顶栏用的是通用书本图标、favicon 是空占位，本批一并补齐
- `index.html` — 页面本体：视图、路由、文档数据与主题三态接线都在这一个文件里
- `site-common.js` — 全站公共件的本站回退副本（与 `frontend/shared/site-common.js` 正本逐字节一致，只改正本再同步，不单独改副本）
- `favicon.svg` — 站点图标，与顶栏 logo 同图

## 部署留名

豆包 → GitHub 直推（2026-12-05 批 1：tech 接公共件 site-common，12 色面板加三态加 Cookie A，废除此前「不走 Cookie A、无浅色套、无切换」的旧口径；本站此前无 README，本文件随本批新建）
豆包 → GitHub 直推（2026-12-05 批 2：tech 补中英切换，顶栏语言胶囊加界面文案字典，语言位写 A 走本站 saveP 全量口径防串位）
豆包 → GitHub 直推（2026-12-06：新增《一个请求，为什么要过这么多网关？》整理文，含 9 张架构图与面试卡）
豆包 → GitHub 直推（2026-12-06：新增《网站设计师必懂的 9 个细节：前端设计术语速查》整理文，9 个术语逐个拆解加 CSS 落地写法）
豆包 → GitHub 直推（2026-12-07 修订：9 个细节各补一张前后对比示意图）
豆包 → GitHub 直推（2026-12-09：新增《Cloudflare CDN 配置：一份能直接套用的推荐配置》整理文，含推荐配置总表、3 条 Cache Rules、7 步操作流程、请求全程 9 步拆解与 curl 验证法）
豆包 → GitHub 直推（2026-12-10：新增《游戏中的碰撞检测算法：从 SAT 到 GJK》整理文，AABB／圆形包围体／OBB＋SAT／GJK 四种碰撞检测拆解、术语卡与抖音加 B 站双出处）
