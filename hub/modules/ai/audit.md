# 自举审查清单 — ai（frontend/ai-shop/index.html，424KB）

由 build-module.py 自动生成。口径：机械搬运不改业务逻辑，本清单列出搬运后语义可能变化的每一处，接入/验收时逐项过。

## 脚本块与自举段
- 块#0：行 10，head 区，2KB，内联
- 块#1：行 1925，body 区，292KB，内联
- 块#2：行 1926，body 区，56KB，内联
- 块#3：行 2608，body 区，8KB，内联
- **head 自举段 1 个**：独立页里在 body 解析前执行（主题预绘防闪烁等）。总汇模式下改为挂载时执行，且经 document 代理把 documentElement/body 定向到模块根，属性与 CSS 变量落到模块根而非外壳 html；防闪烁语义在总汇内不成立（进入时才执行），主题结果一致、时机不同

## window/document 级监听（mount 登记、unmount 回收）
- window.addEventListener('resize')（拼接源码行 250）— 经包装登记，unmount 时摘除、重挂载时恢复
- window.addEventListener('popstate')（拼接源码行 313）— 经包装登记，unmount 时摘除、重挂载时恢复
- window.addEventListener('popstate')（拼接源码行 320）— 经包装登记，unmount 时摘除、重挂载时恢复
- window.addEventListener('popstate')（拼接源码行 411）— 经包装登记，unmount 时摘除、重挂载时恢复
- document.addEventListener('click')（拼接源码行 413）— 经包装登记，unmount 时摘除、重挂载时恢复
- document.addEventListener('keydown')（拼接源码行 414）— 经包装登记，unmount 时摘除、重挂载时恢复
- document.addEventListener('click')（拼接源码行 416）— 经包装登记，unmount 时摘除、重挂载时恢复
- document.addEventListener('keydown')（拼接源码行 421）— 经包装登记，unmount 时摘除、重挂载时恢复
- document.addEventListener('click')（拼接源码行 586）— 经包装登记，unmount 时摘除、重挂载时恢复
- window.addEventListener('hashchange')（拼接源码行 600）— 经包装登记，unmount 时摘除、重挂载时恢复
- window.addEventListener('touchstart')（拼接源码行 605）— 经包装登记，unmount 时摘除、重挂载时恢复
- window.addEventListener('wheel')（拼接源码行 606）— 经包装登记，unmount 时摘除、重挂载时恢复
- window.addEventListener('keydown')（拼接源码行 607）— 经包装登记，unmount 时摘除、重挂载时恢复
- window.addEventListener('scroll')（拼接源码行 610）— 经包装登记，unmount 时摘除、重挂载时恢复
- window.addEventListener('pageshow')（拼接源码行 617）— 经包装登记，unmount 时摘除、重挂载时恢复
- window.addEventListener('resize')（拼接源码行 660）— 经包装登记，unmount 时摘除、重挂载时恢复
- 另有元素级监听 19 处：绑在模块 DOM 元素上，模块不卸载故不回收，与独立页一致
- setInterval/setTimeout are NOT suspended on unmount (modules are never unloaded; intervals keep running against hidden DOM — see audit.md)

## 危险点
- document.write：无
- eval：无
- new Function：无
- location 导航（总汇内会整页跳走，逐处人工确认触发条件）：无
- history 写入（与外壳路由共用同一 history，逐处确认）：
  - 拼接行 99：` history.scrollRestoration='manual'; history.replaceState({leaderNavSession,y:window.scrollY},'',location.href); }catch(e){} fu`
  - 拼接行 104：`eaderNavSession||st.y===y)return; try{history.replaceState({...st,y},'',location.href);}catch(e){} } /* 历史只记录滚动位置；最后点击的卡片只由用户点击改`
  - 拼接行 192：` saveLeaderPosition(); try{ history.pushState({leaderNavSession,y:window.scrollY},'','#grp-'+gid); }catch(e){} `
  - 拼接行 282：`activeElement; srcPrevSR=null; try{ history.pushState({museSrcPopup:1},''); srcHist=true; }catch(e){ srcHist=false; } window`
  - 拼接行 380：`ner=btn||document.activeElement; try{ history.pushState({musePcPopup:1},''); pcHist=true; }catch(e){ pcHist=false; } window.__`
  - 拼接行 588：`losest('a[data-anchor]'); if(a){ try{ history.pushState(null,'','#'+a.dataset.anchor); }catch(err){} } }); function jumpToHash()`
- window.* 赋值（经 window 代理落到真实 window，全局可见）：INLINE_BOARD, __applyTabTheme, __srcSettleUntil
- ServiceWorker（总汇内经 navigator 代理屏蔽，见下）：无
- setInterval（unmount 不停，残留运行）：无

## 相对路径基准修正点
- fetch 调用 10 处（字面相对地址：['data/board.json', 'data/board.json?t=', 'data/maps.json', 'data/maps.json?t=', 'data/shops.json', 'data/shops.json?t=']）— all fetch() calls in module scope pass the generated __fetch shadow: relative URLs resolve against /frontend/ai-shop/
- XHR：0 处
- ui.html 内无相对资源引用

## 内联事件处理器桥（inline on* → window）
- 无内联 on* 处理器，不需要桥

## 其他
- localStorage 键（沿用原键、与独立页同源同值）：aishop.theme.v1
- 与管线注入名（document/window/navigator/fetch 等）无顶层声明冲突

## 十二套同步（2026-12-05 手工同步，非生成器重跑）

- 本模块包已按「十二套」口径与单站现行代码对齐：三态（浅/深/黑，黑态苹果阶梯）、SiteCommon.pressDrag 手势、Cookie A 经 SiteCommon 读/写、长按抑制（CSS 控件层 + contextmenu 委托拦截）、禁截断、色雾中性化、英文不溢出。
- 维护规则：单站后续再改十二套相关项时，必须按同一手法把增量手工同步进本模块包（module.js / module.css / ui.html），两边同口径；`~/workspace/hub-spa-build/build-module.py` 是旧版生成器（作用域写法与现行模块不一致），禁止直接重跑重生成。

## 单份化（2026-12-06，ken 定版）

- ui.html 标记副本已退役：总汇运行时直接抓单站本体 index.html、提取 [data-mod] 片段（剥 script，与原 build-module.py 生成口径一致），标记全仓只存单站目录一份。
- 本目录只剩装载壳：module.js（管线：代理/桥/挂载）＋ module.css（薄适配层，只留 hub 专属规则；shared 样式由 hub.js 并排 link 加载、到位才装标记）；应用代码与样式只在 frontend/shared/ 一份，单站与总汇共用。
- 维护规则变更：标记/结构改动只改单站 index.html，不再手工同步 ui.html；本清单上文关于 ui.html 的记载为退役前历史。

## 轻量对版 / 按需数据 / 片段取数（2026-12-07 手工同步，非生成器重跑）

- 进站对版改走 data/board-ver.json（只含 updated_at，管线随 board.json 同轮派生）：与内嵌看板同版时不再整份拉 board.json；总汇无内嵌看板（board 为空）时仍走原路径拉全量
- shops.json 改按需（ken 2026-12-07 放行）：进站不拉，首次切店铺页签或首次搜索时才由 loadShops 拉取，拉到前页签显示骨架；standalone 与总汇共用同一份 ai.js 同一行为，hub.js 的 lazyShops 开关已置 true 记录此决定
- 变价弹窗：board 不带 prices 段时按需拉 data/prices.json（prices 段的管线派生，按看板版本缓存），不可用时退回拉 board.json 取段
- 总汇取标记改走管线派生的 fragment.html（[data-mod] 片段、已去内嵌看板脚本），不再抓整页 index.html；[data-mod] 约定不变，hub.js 以 MODULES.ai.uiUrl 指向它
- fetch 字面相对地址随之新增 data/board-ver.json、data/prices.json 两处（仍经 __fetch 影子解析，基准不变）

## 闪蓝修复减量重构（2026-12-08）

- 若日后重跑 build-module.py 重生成 module.js，只需给每个 module.js 补回那一个 preboot 短导出（设 __root＋在代理语境里 eval 的钩子，自带各自 boot 的 URL）；抓取、执行衔接与失败兜底的共享实现 sharedPreboot 在 hub.js 只此一份，不受重生成影响。
