# tech 本站规范路由

> 所属目录：`frontend/pages/tech-notes/`（`project 项目`，位于存放层 `frontend/pages/` 下）。
> 向上锚点（O(1) 跳过存放层 `pages/`）：[`../../../../规范/README.md`](../../../../规范/README.md)（仓根规范总路由）· [`../../../规范/README.md`](../../../规范/README.md)（前端规范路由）· [`../../../../AGENTS.md`](../../../../AGENTS.md)（P0/P1 红线）。
> 停手与省 token 规则：下钻最多 1 支 1 层；上冒最多 1 层；横向 `hop<=1`；总跳 `<=3`；按 `path+blob SHA8` 去重；`>5KB` 切片禁整读。

## 为谁服务

- 服务对象：tech 站（tech.jpedu.asia）全部文章，以及新增、改版、整理、迁移文章和改本站渲染样式的人与人工智能。
- 技术栈：静态 HTML、CSS、JavaScript；页面外壳 `../index.html`、共用样式 `../tech.css`、共用脚本与文章索引 `../tech.js`、文章数据 `../articles/<slug>.js`。
- 适用范围：只管 `frontend/pages/tech-notes/` 本站专属细则；不管 media、blog 和其它站，不跨仓同步，不套仓根通用规范的 `stack_`、`diff_` 同步件；通用规矩只向上指向正本，不在本目录重复抄。

## 8 列索引路由

| 索引词汇 | 文件全名 | 类别 | 技术栈 | 适用范围 | 必读/按需 | 方向 | 目标路径与停手 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 来源链接、文末链接、出处、平台 logo 图标、链接间距 | [`来源链接排版.md`](来源链接排版.md) | project 项目 | 静态 HTML/CSS/JS | tech 全部文章（横向仅看 `../tech.js` 与 `../tech.css`） | 必读 | 向下 | `frontend/pages/tech-notes/规范/来源链接排版.md`（读完即停） |
| 来源保留、原片备份、backup 字段、外部视频交付 | [`frontend/规范/资源的来源备份.md`](../../../规范/资源的来源备份.md) | project 项目 | 与技术栈无关 | tech、media、blog 三站 | 涉来源必读 | 向上 | `frontend/规范/资源的来源备份.md`（上冒≤1层） |
| 技术商标图标、沉浸式原色图标、介绍标识、不侵权、MySQL海豚 | [`frontend/规范/资源的来源备份.md`](../../../规范/资源的来源备份.md) | project 项目 | 与技术栈无关 | tech、media、blog 三站 | 放图标必读 | 向上 | `frontend/规范/资源的来源备份.md`第四条（上冒≤1层） |
| 前端通用底线、视觉排版、间距刻度、胶囊导航 | [`frontend/规范/README.md`](../../../规范/README.md) | project 项目 | 前端网页 | frontend 全部页面（含 `视觉与排版.md`） | 改前端按需 | 向上 | `frontend/规范/README.md`（上冒≤1层） |
| 全仓通用规范、删代码、性能、统一风格 | [`规范/README.md`](../../../../规范/README.md) | 通用 | 跨技术栈 | 仓根通用规范总入口（跳过 `pages/` 存放层） | 未命中上冒 | 向上 | `规范/README.md`（O(1) 直达） |

## 维护

- 本目录每新增、改名或删除一份规范文件，同批更新本页 8 列路由；新建任何 `project 项目` 规范目录时，同批创建 `README.md` 并写明向上锚点。
- 上层正本改了只改上层，本页只改指针；本站数值或落点改了只改同目录正文，并同批核对代码落点。
