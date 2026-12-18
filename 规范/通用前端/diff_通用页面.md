# diff_通用页面 — useful-all

本仓差异(由原本仓差异台账按条目分配,单仓独立维护不参与跨仓覆盖同步):

| `CF-PAGE-01` | 通用页面：侧边栏模式页 | `部分实现` | `DrawerModeSettingsScreen.kt` | 阶段二待微对齐：补预览区顶部标题「动态交互预览」、底部保存提示改为 1 空格、底部 CTA 圆角由 `sRd24` 对齐为原版锁定 `20dp` |
| `CF-PAGE-02` | 通用页面：滑动分界线与手感页 | `已实现` | `SwipeLineSettingsScreen.kt`（全局 30% + 7 页覆盖 + 灵敏度 50 + $\zeta=0.88/\omega=7.1$ 试拖） | 三仓参考样板 |
| `x-sl-pages` | `CF-PAGE-02` | 单页独立分界线覆盖清单为 Jmail 7 个邮箱路由页 | 业务页面结构专属 |
| `x-experience-route` | `CF-PAGE-01` | 点击「立即体验当前方式」返回 Jmail 主收件箱并自动展开侧边栏 | 业务路由专属 |
| `x-storage-adapter` | `CF-PAGE-01` / `CF-PAGE-02` | 底层通过 `JmSettingsStore`（封装 `KeyValueStore`）持久化 | Compose 架构与统一设置导入导出适配 |
| `x-ui-toolkit` | `CF-PAGE-01` / `CF-PAGE-02` | 采用 Jetpack Compose 实现 | Jmail 安卓端技术栈 |
