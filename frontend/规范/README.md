# frontend 前端项目规范路由

> 所属：`frontend/`（`project 项目`）；`frontend/pages/` 为**存放层（禁建 `规范/`）**；`frontend/shared/` 为公共组件层。
> 向上锚点（O(1)）：[`../../规范/README.md`](../../规范/README.md) · [`../../AGENTS.md`](../../AGENTS.md) · [`../README.md`](../README.md)。
> 停手：下钻≤1支1层；上冒≤1层；横向`hop<=1`；总跳`<=3`；`path+SHA8`去重；`>5KB`切片。

| 索引词汇 | 文件全名 | 类别 | 技术栈 | 适用范围 | 必读/按需 | 方向 | 目标路径与停手 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| AI味、视觉审计 | [`AI味审计清单.md`](AI味审计清单.md) | project 项目 | Web CSS | 视觉自查(>5KB切片) | 验收必读 | 向下 | `frontend/规范/AI味审计清单.md`（即停） |
| 触底加载、分页 | [`列表触底加载.md`](列表触底加载.md) | project 项目 | Web JS | 长列表滚动 | 涉列表按需 | 向下 | `frontend/规范/列表触底加载.md`（即停） |
| 加载顺序、引入 | [`加载顺序.md`](加载顺序.md) | project 项目 | Web | 首屏资源加载 | 改入口必读 | 向下 | `frontend/规范/加载顺序.md`（即停） |
| 动效、过渡曲线 | [`动效.md`](动效.md) | project 项目 | Web CSS | 交互动效 | 改动画按需 | 向下 | `frontend/规范/动效.md`（即停） |
| 新增项目、建站 | [`新增项目规范.md`](新增项目规范.md) | project 项目 | Web | `pages/`新增子站 | 新增必读 | 向下 | `frontend/规范/新增项目规范.md`（即停） |
| 栅格、响应式 | [`栅格.md`](栅格.md) | project 项目 | Web CSS | 布局断点 | 改布局按需 | 向下 | `frontend/规范/栅格.md`（即停） |
| 深色底色、暗色 | [`深色底色.md`](深色底色.md) | project 项目 | Web CSS | 深色背景阶梯 | 改深色按需 | 向下 | `frontend/规范/深色底色.md`（即停） |
| 现有项目、子站 | [`现有项目.md`](现有项目.md) | project 项目 | Web | 现存子站台账 | 查子站按需 | 向下 | `frontend/规范/现有项目.md`（即停） |
| 视觉、排版、字阶 | [`视觉与排版.md`](视觉与排版.md) | project 项目 | Web CSS | 全站排版(>5KB切片) | 改排版必读 | 向下 | `frontend/规范/视觉与排版.md`（切片即停） |
| 来源保留、原片备份 | [`资源的来源备份.md`](资源的来源备份.md) | project 项目 | 跨栈 | tech/media/blog | 涉来源必读 | 向下 | `frontend/规范/资源的来源备份.md`（即停） |
| 搜索框、光标、视觉中心 | [`搜索框统一风格.md`](搜索框统一风格.md) | project 项目 | Web/Android | 全部搜索框统一风格 | 改搜索必读 | 向下 | `frontend/规范/搜索框统一风格.md`（即停） |
| 跨子域名偏好 | [`跨子域名共享偏好.md`](跨子域名共享偏好.md) | project 项目 | Web JS | `*.jpedu.asia` | 涉跨子域按需 | 向下 | `frontend/规范/跨子域名共享偏好.md`（即停） |
| tech专属、来源排版 | [`tech-notes/规范/README.md`](../pages/tech-notes/规范/README.md) | project 项目 | Web | `tech-notes`子站 | 改tech按需 | 横向 | `frontend/pages/tech-notes/规范/README.md`（`hop<=1`） |
| 全仓通用规范 | [`规范/README.md`](../../规范/README.md) | 通用 | 跨栈 | 上冒仓根总路由 | 未命中上冒 | 向上 | `规范/README.md`（上冒≤1层） |
