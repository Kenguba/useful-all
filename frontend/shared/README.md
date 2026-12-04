# frontend/shared — 跨站公共件

- `site-common.js` 是全站唯一的主题与偏好公共件正本：12 套主题表（带 `orb3` 第三光斑扩展位）、深色共用值、Cookie A 读写、pressDrag 长按拖选（定版阈值 320ms）、面板栈（共享 backdrop）、语言胶囊与主题色板 HTML
- 为什么不跨目录直接引用：各站经 site-router Worker 按子域名转发，路径被强制落回本站目录（`frontend/pages/<本站>/`），相对跨目录引用实测回 404；改用绝对地址又必须在仓里写真实域名或 Pages 域名，与仓规（完整域名不进仓、各项目自带全套文件互不依赖）冲突
- 各站引用方式（批 1 换芯按此办）：把正本逐字复制进本站目录（有 `shared/` 的放 `shared/site-common.js`，没有的放本站根目录），页面用相对路径在本站原有公共脚本之前加载；副本只作部署副本、永不单独改，改公共件只改正本再逐字同步各副本，同步后逐字节比对一致才算完成
- 长按控件三件套（2026-12-04 ken 定，长期全站）：所有长按按钮/控件必须抑制原生复制/选择面板与长按放大——pressDrag 已含 contextmenu 防默认，控件样式须带 `-webkit-touch-callout: none` 与 `user-select: none`（原位加进控件现成规则）；只有用户主动要复制的内容区才放行
- 已落副本：`frontend/pages/ip-check/shared/site-common.js`（批 0，ip-check 主页与 18 个子页共用）
- 配套 CSS 不在本目录：面板与 backdrop 的样式目前以 ip-check 的 `shared/ipc-common.css` 中 `.ipc-` 前缀段为正本，批 1 各站换芯时连同 JS 一并按本站类名口径落位，不新造第二套数值
