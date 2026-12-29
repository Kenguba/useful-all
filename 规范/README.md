# useful-all 规范总路由（七仓主源）

> 向上锚点：[`../AGENTS.md`](../AGENTS.md) · [`../README.md`](../README.md)。
> 停手：下钻≤1支1层；上冒≤1层；横向`hop<=1`；总跳`<=3`；`path+SHA8`去重；`>5KB`切片。

| 索引词汇 | 文件全名 | 类别 | 技术栈 | 适用范围 | 必读/按需 | 方向 | 目标路径与停手 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 多Agent、子Agent | [`协作与效率/README.md`](协作与效率/README.md) | 通用 | 跨栈 | 七仓同步(`diff`无) | 多Agent必读 | 向下 | `规范/协作与效率/README.md`（单Agent禁读） |
| 删代码、减量 | [`安全删除代码量/README.md`](安全删除代码量/README.md) | 通用 | 跨栈 | +`stack_前端/后端/安卓` | 删改必读 | 向下 | `规范/安全删除代码量/README.md`（非删禁读） |
| 全仓审查优化、进行性能优化、执行性能优化 | [`全仓审查优化/README.md`](全仓审查优化/README.md) | 通用 | 跨栈 | +`stack_前端/后端/安卓`（`diff`：无） | 触发句必读 | 向下 | `规范/全仓审查优化/README.md`（单点小改禁读） |
| 性能、动画、缓存 | [`性能优化/README.md`](性能优化/README.md) | 通用 | 跨栈 | +`stack_界面`+`diff_` | 改性能必读 | 向下 | `规范/性能优化/README.md`（读完即停） |
| 风格令牌、颜色、输入框 | [`统一风格style/README.md`](统一风格style/README.md) | 通用 | UI | +4子表+`diff_` | 改UI必读 | 向下 | `规范/统一风格style/README.md`（非UI禁读） |
| 网盘同步、限流 | [`网盘同步/README.md`](网盘同步/README.md) | 通用 | 跨栈 | 七仓同步(`diff`无) | 同步必读 | 向下 | `规范/网盘同步/README.md`（非同步禁读） |
| 设计模式、策略、组件、不用审批、自己定设计、冗余代码、重写父类、过度防御、工厂、状态机 | [`设计模型/README.md`](设计模型/README.md) | 通用 | 跨栈 | +`diff_设计模型.md`+stack两份 | 新增/重构按需 | 向下 | `规范/设计模型/README.md`（小改禁读） |
| 移动端前端、Jmail、UI-UX | [`通用前端/README.md`](通用前端/README.md) | stack | 移动端 | +4正本及同名`diff_` | Jmail必读 | 向下 | `规范/通用前端/README.md`（Web暂不套） |
| Web前端项目规范 | [`frontend/规范/README.md`](../frontend/规范/README.md) | project 项目 | Web | `frontend/`11份专题 | 改网页按需 | 横向 | `frontend/规范/README.md`（`hop<=1`） |
