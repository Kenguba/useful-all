/* tech 文章数据：一篇一文件，字段格式见 frontend/规范/视觉与排版.md「tech 文章拆分结构」 */
window.__TECH_ARTICLES=window.__TECH_ARTICLES||{};
window.__TECH_ARTICLES["cache-service-worker"]={
  id: "cache-service-worker",
  title: "缓存与 Service Worker",
  shortTitle: "缓存与 Service Worker",
  category: "网络调试",
  status: "待写",
  date: "—",
  tags: ["缓存", "Service Worker", "Cache-Control", "离线"],
  desc: "HTTP 缓存头、浏览器缓存分层与 Service Worker 的拦截与更新策略；目前只有大纲",
  cover: { bg: "linear-gradient(150deg,#14532d 0%,#0a2417 70%)", ink: "#EBEBF5" },
  chips: ["Cache", "SW"],
  sections: [
    { title: "大纲（待写）", blocks: [
      { t: "p", html: "这篇还没动笔，先把要回答的问题列在这里，写的时候逐条填" },
      { t: "ul", items: [
        "强缓存与协商缓存：Cache-Control、ETag、Last-Modified 各管哪一段",
        "Service Worker 的生命周期：注册、安装、激活与更新",
        "常见缓存策略：Cache First、Network First、Stale While Revalidate 怎么选",
        "发版后用户还拿着旧文件，怎么破"
      ]}
    ]}
  ]
};
