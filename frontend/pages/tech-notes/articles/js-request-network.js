/* tech 文章数据：一篇一文件，字段格式见 frontend/规范/视觉与排版.md「tech 文章拆分结构」 */
window.__TECH_ARTICLES=window.__TECH_ARTICLES||{};
window.__TECH_ARTICLES["js-request-network"]={
  id: "js-request-network",
  title: "JS 请求类型与 Network 分辨",
  shortTitle: "JS 请求类型与 Network 分辨",
  category: "网络调试",
  status: "整理中",
  date: "2026-11-18",
  tags: ["Network", "请求类型", "fetch", "XHR", "Initiator"],
  desc: "在 Network 面板里分辨 import、fetch、XHR 等请求类型；就是 jpcard 文档里那篇的大纲，全文整理中",
  cover: { bg: "linear-gradient(150deg,#3d2c5f 0%,#191029 70%)", ink: "#EBEBF5" },
  chips: ["Network", "jpcard/doc"],
  sections: [
    { title: "大纲（全文整理中）", blocks: [
      { t: "p", html: "这篇源自 jpcard 仓库文档 <b>js-loading-guide</b> 的姊妹篇；目前只有大纲，条目理顺后再补全文" },
      { t: "ul", items: [
        "在 Network 面板里怎么分辨 import 拉的模块、fetch 请求与 XHR",
        "项目里的请求清单：每一类请求分别由哪段代码发起",
        "Type 列与 Initiator 列的对照读法",
        "瀑布图里看请求的先后与阻塞关系"
      ]}
    ]}
  ]
};
