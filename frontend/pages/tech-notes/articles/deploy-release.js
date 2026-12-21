/* tech 文章数据：一篇一文件，字段格式见 frontend/规范/视觉与排版.md「tech 文章拆分结构」 */
window.__TECH_ARTICLES=window.__TECH_ARTICLES||{};
window.__TECH_ARTICLES["deploy-release"]={
  id: "deploy-release",
  title: "部署与发布口径",
  shortTitle: "部署与发布口径",
  category: "部署发布",
  status: "已完成",
  date: "2026-11-19",
  tags: ["部署", "发布", "H5", "App", "Release"],
  desc: "部署与发布是两件事：H5 只有部署、发布就是部署；只有打包生产包发 Release 才叫发布",
  cover: { bg: "linear-gradient(150deg,#7c2d12 0%,#33150a 70%)", ink: "#EBEBF5" },
  chips: ["jpcard", "口径定版"],
  sections: [
    { title: "一句话口径", blocks: [
      { t: "p", html: "<b>H5 只有部署，没有发布</b>；对 H5 来说发布就是部署——代码推上去、线上生效，事情就完了" },
      { t: "ul", items: [
        "<b>H5</b>：只部署；不打包 zip、不建 GitHub Release",
        "<b>混合 App 与 mobile App</b>：打包生产包、发 GitHub Release，这才叫发布",
        "汇报时用词照此区分：H5 的动作说「已部署」，App 的动作说「已发布」"
      ]}
    ]},
    { title: "为什么这么分", blocks: [
      { t: "p", html: "H5 的产物就是网页文件本身，部署到服务器或 Pages 即面向用户，没有独立安装包可发；App 则有可分发的安装包与版本号，需要 Release 承载下载与版本记录，两条线混着说迟早汇报错位" }
    ]}
  ]
};
