# diff_性能优化 — useful-all

本仓性能差异落点（仅网页项目与后端服务）：
- 网页项目（`frontend/hub/`、`frontend/pages/*`）：动画合成属性对应 CSS `transform`/`opacity`，禁改宽高触发回流；占位隐藏用 `visibility` 不用 `display:none` 撑塌；间隙任务走 `requestIdleCallback`（如 `frontend/hub/hub.js`）；SW 缓存（如 `frontend/pages/pan-cloud/sw.js`、`skill-board/sw.js`）按版本清理，缓存有上限回收不串账号。
- 后端服务（`backend/*.js.back` Cloudflare Worker 与 `backend/wechat-bridge/`）：边缘代理、路由与 KV 缓存改动不降响应速度与命中率。
