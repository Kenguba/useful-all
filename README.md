# useful-all 仓库导航（七仓规范唯一主源仓）

> 入口：先读根 [`AGENTS.md`](AGENTS.md)（P0/P1 红线），再按本页分组导航按需加载；本页只做导航不塞规范正文。
> 个人站点与规范主源：`kenguba.github.io/useful-all/`（网址即目录名，改名慎重）。

## 一、模块与按需分流（选唯一入口）

| 入口 | 触发条件 / 关键词 | 配套 `stack_` / `diff_` | 明确禁读 |
| --- | --- | --- | --- |
| [`frontend/README.md`](frontend/README.md) | 前端页面、UI、交互、新增/现有项目 | `frontend/规范/`（含 `新增项目规范.md`/`现有项目.md`） | 仅改数据禁读视觉规范 |
| [`backend/README.md`](backend/README.md) | Worker、微信桥、子域名、邮箱部署 | `backend/docs/`（`子域名.md`/`邮箱部署与重建.md`） | 纯前端禁读 |
| [`脚本/README.md`](脚本/README.md) | 服务器部署、Tunnel、校验脚本 `check_specs.py` | — | 非运维禁读 |

## 二、通用规范与主源索引（必读成对 / 按需禁读）

| 入口 | 触发条件 / 关键词 | 配套 `stack_` / `diff_` | 明确禁读 |
| --- | --- | --- | --- |
| [`规范/安全删除代码量/README.md`](规范/安全删除代码量/README.md) | 删代码/资源/减量 | `stack_前端`/`后端`/`安卓` | 非删除禁读 |
| [`规范/统一风格style/README.md`](规范/统一风格style/README.md) | 令牌、颜色、间距、输入框 | `diff_差异化风格.md` + `diff_多语言风格.md` | 非 UI 禁读 |
| [`规范/性能优化/README.md`](规范/性能优化/README.md) | 动画、重排、缓存 | `stack_界面.md` + `diff_性能优化.md` | 纯文档禁读 |
| [`规范/设计模型/README.md`](规范/设计模型/README.md) | 策略/插件/组件抽取 | `diff_设计模型.md` | 一次性小改禁读 |
| [`规范/网盘同步/README.md`](规范/网盘同步/README.md) | 同步/网盘/限流/待同步 | `diff`：无 | 非同步禁读 |
| [`规范/通用前端/README.md`](规范/通用前端/README.md) | Jmail 安卓端（Web 网页暂不套） | 同名 `diff_`（`diff_踩坑清单`：无） | Web 网页禁读 |
| [`规范/协作与效率/README.md`](规范/协作与效率/README.md) | 派子 Agent / 多 Agent 效率评估 | `diff`：无 | 单 Agent 禁读 |
| [`文档/README.md`](文档/README.md) | 通用/科普（5b 全文保留）及选型参考 | 未命中禁读 | 未命中禁读 |

## 本仓空壳 `diff_` 归档登记（批 1 · 明示 `diff：无`）

> 以下 8 份 `规范/` 下 `diff_` 文件经核验无实质本仓差异，已归档至 `文档/删除归档/` 并在原位留指针；未列出或日后新增实质条目的主题仍按「正本 + `diff_` 成对读取」执行：
- **diff：无（已归档）**：`协作与效率/diff_协作与效率.md`、`子域名/diff_子域名.md`、`新增项目规范/diff_新增项目规范.md`、`无伤安全减量/diff_无伤安全减量.md`、`现有项目/diff_现有项目.md`、`通用前端/diff_踩坑清单.md`、`邮箱部署与重建/diff_邮箱部署与重建.md`

- **网页邮箱部署与重建**（单仓运维，批 3 归位）：[`backend/docs/邮箱部署与重建.md`](backend/docs/邮箱部署与重建.md)
