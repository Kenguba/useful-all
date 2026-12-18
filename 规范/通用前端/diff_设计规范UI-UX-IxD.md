# diff_设计规范UI-UX-IxD — useful-all

本仓差异(由原本仓差异台账按条目分配,单仓独立维护不参与跨仓覆盖同步):

| `CF-UI-01` | `shareStyle` 令牌代码化与策略风格包 | `已实现` | `Theme.kt`（`JmailStylePack` / `JmailTokens`）；`frontend/shareStyle/差异化风格.md` | 本仓 `shareStyle` 路径在 `frontend/shareStyle/readme.md` |
| `CF-UI-02` | 弹窗圆角动态取设备屏幕圆角 | `已实现` | `DeviceCorner.radiusDp`（上限 `36dp`，回退 `rdDlg=28dp`） | — |
| `CF-UX-01` | 全应用滚动时不显示滚动条 | `已实现` | Compose 默认无常驻滚动条 | — |
| `CF-UX-02` | 触控热区下限与底部安全留白 | `已实现` | `ht44=44dp`、滑块 `48dp` + 可调抽屉起手热区 | — |
| `CF-IXD-01` | 长按抑制、非线性缓动、删除先撤回 | `已实现` | `SmoothStepEasing` / 弹簧 + `JmailSnackbarHost` | — |
| `CF-IXD-02` | iOS 与 Android 平台差异 | `部分实现` | 当前仅 Android 端落地，iOS 端尚未建工程 | 后续建 iOS 端时按正本 `[iOS]` 栏实施 |
| `x-useful-sharestyle-path` | `CF-UI-01` | 本仓 `shareStyle` 位于 `frontend/shareStyle/readme.md`（非仓根） | 仓库根目录承载多端多模块，前端共享风格集中在 `frontend/` |
