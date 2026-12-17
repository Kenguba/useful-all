# 自举审查清单 — phone（frontend/cloud-phone/index.html，117KB）

由 build-module.py 自动生成。口径：机械搬运不改业务逻辑，本清单列出搬运后语义可能变化的每一处，接入/验收时逐项过。

## 脚本块与自举段
- 块#0：行 8，head 区，2KB，内联
- 块#1：行 1908，body 区，61KB，内联
- **head 自举段 1 个**：独立页里在 body 解析前执行（主题预绘防闪烁等）。总汇模式下改为挂载时执行，且经 document 代理把 documentElement/body 定向到模块根，属性与 CSS 变量落到模块根而非外壳 html；防闪烁语义在总汇内不成立（进入时才执行），主题结果一致、时机不同

## window/document 级监听（mount 登记、unmount 回收）
- 无（元素级监听 5 处随 DOM 存续，不登记）
- setInterval/setTimeout are NOT suspended on unmount (modules are never unloaded; intervals keep running against hidden DOM — see audit.md)

## 危险点
- document.write：无
- eval：无
- new Function：无
- location 导航（总汇内会整页跳走，逐处人工确认触发条件）：无
- history 写入（与外壳路由共用同一 history，逐处确认）：无
- ServiceWorker（总汇内经 navigator 代理屏蔽，见下）：无
- setInterval（unmount 不停，残留运行）：无

## 相对路径基准修正点
- fetch 调用 0 处（字面相对地址：无）— all fetch() calls in module scope pass the generated __fetch shadow: relative URLs resolve against /frontend/cloud-phone/
- XHR：0 处
- ui.html 内无相对资源引用

## 内联事件处理器桥（inline on* → window）
- 静态/动态标记中 on* 调用了这些全局函数，进站挂载时由桥暴露到 window、unmount 时还原：clearSearch, closeBrandModal, closeThemePanel, handleRefresh, handleScenarioCardClick, handleSearchInput, openBrandModal, resetCategoryFilter, selectCategory, selectThemeFromPanel, switchTab, toggleCheckStep, toggleLanguage, toggleModFilter, toggleOfficialFilter, toggleSiteGroup, triggerSearchFocus
- 其中在源码中有顶层声明：clearSearch, closeBrandModal, closeThemePanel, handleRefresh, handleScenarioCardClick, handleSearchInput, openBrandModal, resetCategoryFilter, selectCategory, selectThemeFromPanel, switchTab, toggleCheckStep, toggleLanguage, toggleModFilter, toggleOfficialFilter, toggleSiteGroup, triggerSearchFocus

## 其他
- localStorage 键（沿用原键、与独立页同源同值）：phone-dark, phone-lang, phone-theme-idx
- 与管线注入名（document/window/navigator/fetch 等）无顶层声明冲突

## 十二套同步（2026-12-05 手工同步，非生成器重跑）

- 本模块包已按「十二套」口径与单站现行代码对齐：三态（浅/深/黑，黑态苹果阶梯）、SiteCommon.pressDrag 手势、Cookie A 经 SiteCommon 读/写、长按抑制（CSS 控件层 + contextmenu 委托拦截）、禁截断、色雾中性化、英文不溢出。
- 维护规则：单站后续再改十二套相关项时，必须按同一手法把增量手工同步进本模块包（module.js / module.css / ui.html），两边同口径；`~/workspace/hub-spa-build/build-module.py` 是旧版生成器（作用域写法与现行模块不一致），禁止直接重跑重生成。

## 单份化（2026-12-06，ken 定版）

- ui.html 标记副本已退役：总汇运行时直接抓单站本体 index.html、提取 [data-mod] 片段（剥 script，与原 build-module.py 生成口径一致），标记全仓只存单站目录一份。
- 本目录只剩装载壳：module.js（管线：代理/桥/挂载）＋ module.css（薄适配层，只留 hub 专属规则；shared 样式由 hub.js 并排 link 加载、到位才装标记）；应用代码与样式只在 frontend/shared/ 一份，单站与总汇共用。
- 维护规则变更：标记/结构改动只改单站 index.html，不再手工同步 ui.html；本清单上文关于 ui.html 的记载为退役前历史。
