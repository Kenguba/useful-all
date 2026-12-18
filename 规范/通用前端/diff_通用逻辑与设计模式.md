# diff_通用逻辑与设计模式 — useful-all

本仓差异(由原本仓差异台账按条目分配,单仓独立维护不参与跨仓覆盖同步):

| 条目 ID | 能力项 | 实现状态 | 代码落点（均在 `frontend/pages/mail-inbox-source/mobile/Android/` 下） | 备注 / 待对齐说明 |
| `CF-LOG-01` | 分层返回与插件化预返回 | `已实现` | 中央 `BackHandler` + `folderLayerStack` + `PredictiveBackPlugin.kt`（`PEEK_REMAIN_PX=32f`） | — |
| `CF-LOG-02` | 三区存储隔离与页面缓存 | `已实现` | `KeyValueStore` + `settings.bundle` / `cache.*`（7 天 TTL）+ `PageCacheRepository` + `MergeStrategy` | — |
| `CF-LOG-03` | 设置导入导出（四入口）+ 自适应增量备忘录 | `已实现` | `ExportableSettings` + `AdaptiveDeltaMemento`（20 步环形栈、`<30%` 增量）+ `FORBIDDEN_KEYS` | — |
| `CF-PAT-01` | 四项通用设计模式与六大原则检查点 | `已实现` | 策略模式 / 备忘录 / DIP / 插件化开关均已落地 | — |
| `x-` 槽位 / 标识 | 归属条目 | 本仓具体差异 | 理由 |
| `x-useful-web-deferred` | 全局边界 | `useful-all` 仓内 mail 网页与其他 Web 页面暂不套用本规范 | 阶段一仅约束 Mobile 端，Web 后续渐进调整 |
