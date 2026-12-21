# useful-all 仓库导航（七仓规范唯一主源仓）

> 入口：先读根 [`AGENTS.md`](AGENTS.md)（P0/P1 通用红线），再按本页 8 列路由按需加载；本页只做导航不塞规范正文。
> **本仓 P0 红线**：七仓唯一 `source-of-truth` 主源仓，改通用正本须同步其余 6 仓并校验 SHA-256；个人站点 `kenguba.github.io/useful-all/` 网址即目录名、改名慎重；新加坡生产机禁计划外用途；谁部署谁签名。

## 一、目录三分法与 8 列路由

| 索引词汇 | 文件全名 | 类别 | 技术栈 | 适用范围 | 必读/按需 | 方向 | 目标路径与停手 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 全仓规范、通用规范、stack、diff | [`规范/README.md`](规范/README.md) | 通用 | 跨技术栈 | 七仓主源规范总入口 | 按需 | 向下 | `规范/README.md`（下钻≤1支1层） |
| 前端、页面、UI、新增/现有项目 | [`frontend/规范/README.md`](frontend/规范/README.md) | project 项目 | Web HTML/CSS/JS | `frontend/` 顶层前端项目 | 改前端必读 | 向下 | `frontend/规范/README.md`（配套 `frontend/README.md`） |
| tech-notes、来源链接排版、文章 | [`frontend/pages/tech-notes/规范/README.md`](frontend/pages/tech-notes/规范/README.md) | project 项目 | 静态 HTML/CSS/JS | `tech-notes` 子站专属规范 | 改 tech 必读 | 向下 | `frontend/pages/tech-notes/规范/README.md`（读完即停） |
| card-renderer、英语aaa | [`frontend/pages/card-renderer/规范/README.md`](frontend/pages/card-renderer/规范/README.md) | project 项目 | Web/标注 | `card-renderer` | 改图必读 | 向下 | 即停 |
| 其余15子站、wechat-bridge | `frontend/README.md`、`backend/README.md` | project 项目 | Web / Node / Worker | 见下表（特有规范：无，直走根规范） | 按需 | 向下 | `frontend/README.md` / `backend/README.md`（禁建空 `规范/`） |
| Worker、微信桥、子域名、邮箱部署 | [`backend/README.md`](backend/README.md) | project 项目 | Cloudflare Worker/Node | 后端服务与 `backend/docs/` | 改后端必读 | 向下 | `backend/README.md`（纯前端禁读） |
| 部署、Tunnel、`check_specs.py` | [`脚本/README.md`](脚本/README.md) | project 项目 | Python / Shell | 运维与七仓规范校验脚本 | 运维按需 | 向下 | `脚本/README.md`（非运维禁读） |
| 通用文档、科普、选型参考 | [`文档/README.md`](文档/README.md) | 通用 | 跨技术栈 | 七仓全文保留科普文档 | 按需 | 向下 | `文档/README.md`（未命中禁读） |

## 二、存放层与无特有规范子项目清单

- **存放层（禁建 `规范/`，上冒 O(1) 跳过）**：`frontend/pages/`（仅作页面容器）。
- **`project 项目`（特有规范：无，直走根规范与 `frontend/规范/README.md`，禁建空 `规范/`）**：`frontend/pages/` 下 15 个子站（`2fa-auth`、`ai-shop`、`anki-api-consumer`、`blog-notes`、`ip-check`、`jmail-exchange`、`mail-inbox`、`mail-inbox-source`、`media-notes`、`pan-cloud`、`pc-cloud`、`phone-cloud`、`skill-board`、`ui-design`、`wechat-bridge`）及 `backend/wechat-bridge/`。
- **已归档空壳 `diff_`（明示 `diff：无`）**：`规范/协作与效率/diff_协作与效率.md`、`规范/通用前端/diff_踩坑清单.md`（批 1 归档至 `文档/删除归档/`，原位留指针）；批 3 迁出的 5 个空壳指针目录（`子域名`/`新增项目规范`/`无伤安全减量`/`现有项目`/`邮箱部署与重建`）已按零引用核验清理，正本分别位于 `frontend/规范/` 与 `backend/docs/`。
