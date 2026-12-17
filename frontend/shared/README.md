# frontend/shared — 跨站公共件

- `site-common.js` 是全站唯一的主题与偏好公共件正本：12 套主题表（带 `orb3` 第三光斑扩展位）、深色共用值、Cookie A 读写、pressDrag 长按拖选（定版阈值 320ms）、面板栈（共享 backdrop）、语言胶囊、主题色板 HTML、主题按钮图标（modeIcon）与主题面板 HTML 生成（themePanelHTML）
- 正本分发（现行）：正本经 `https://jpedu.asia/shared/site-common.js` 由 site-router Worker 路由回源供各站加载（远端优先）；相对跨目录引用不可用（各站经 Worker 按子域名转发，路径被强制落回本站目录 `frontend/pages/<本站>/`），所以各站页面先引远端正本、再跟一行兜底行，远端失败即回落本站本地副本
- 各站引用方式：页面先加载远端正本，紧跟 `window.SiteCommon||document.write(本地副本)` 兜底行；本地副本与正本逐字节一致、只作兜底、永不单独改，改公共件只改正本再逐字同步全部副本，同步后逐字节比对一致才算完成
- 长按控件三件套（2026-12-04 ken 定，长期全站）：所有长按按钮/控件必须抑制原生复制/选择面板与长按放大——pressDrag 已含 contextmenu 防默认，控件样式须带 `-webkit-touch-callout: none` 与 `user-select: none`（原位加进控件现成规则）；只有用户主动要复制的内容区才放行
- 已落副本（与正本同字节，共 15 份）：frontend/pages 下 2fa-auth、ai-shop、blog-notes、media-notes、media-notes/motion、phone-cloud、skill-board、tech-notes、ui-design、wechat-bridge 各站根目录，ip-check/shared、pan-cloud/assets、pc-cloud 与 pc-cloud/architecture，及 frontend/hub/site-common.js
- 配套 CSS 不在本目录：面板与 backdrop 的样式目前以 ip-check 的 `shared/ipc-common.css` 中 `.ipc-` 前缀段为正本，批 1 各站换芯时连同 JS 一并按本站类名口径落位，不新造第二套数值；另：/shared/ 路由只供 site-common.js 一个文件，CSS 实测回 404，不走 CSS 通道，部件 CSS 仍各站自有
