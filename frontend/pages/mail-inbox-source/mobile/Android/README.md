# Jmail (Android)

`jpedu.asia` 专属安卓原生邮箱客户端（Kotlin + Jetpack Compose + Material 3），模仿 Google Gmail App 界面语言，直连现有 `cloudflare_temp_email v1.14.0` 后端（`https://mail-api.jpedu.asia`）。

- **应用名称**：Jmail
- **包名（applicationId）**：`com.jpedu.mail`
- **最低系统版本**：Android 8.0 (API 26)
- **目标系统版本**：Android 15 (API 35)

## 第一版（v1.0.0）功能

- **双模式登录**：管理员密码（`x-admin-auth`）为主，同时保留单邮箱地址凭据（`Authorization: Bearer <jwt>`，自动处理 `/api/settings` 的 `new_address_token` 续期）。
- **邮箱列表（管理模式）**：列表式展示地址、邮件数、更新时间、来源 IP，支持按地址关键字搜索、新建邮箱（`POST /admin/new_address`）、查看地址凭据（`GET /admin/show_password/:id`）、复制地址、删除邮箱（`DELETE /admin/delete_address/:id`）。
- **全局与单邮箱邮件列表**：支持下拉刷新、分页加载、本地 MIME（RFC822 `raw`）解析与已加载列表关键字筛选。
- **邮件详情**：支持网页视图（沙盒 WebView 安全渲染、支持缩放与外链跳转）、纯文本、原始报文切换，展开完整邮件头，导出/分享附件，删除单封邮件（`DELETE /admin/mails/:id`），以及单邮箱模式下的已读/未读状态同步。
- **写信界面**：完整 Gmail 风格写信编辑页与本机草稿自动保存；因后端 Resend 发信尚未配置，点击发送时给出明确提示，代码层已预留 `POST /api/send_mail` 接口。

## 构建 APK

### 方式一：GitHub Actions 自动出包（推荐）

将本目录（`frontend/pages/mail-inbox-source/mobile/Android/`）以及仓库根目录下的 `.github/workflows/build-android-apk.yml` 推送到 `useful-budget` 仓库后，GitHub Actions 会自动编译并在 Actions Artifacts 中产出：

- `Jmail-debug.apk`（开箱即可安装体验，无需预先配置 Keystore Secrets）
- `Jmail-release.apk`（若在仓库 Secrets 中配置了 `ANDROID_KEYSTORE_BASE64`、`ANDROID_KEYSTORE_PASSWORD`、`ANDROID_KEY_ALIAS`、`ANDROID_KEY_PASSWORD`，自动签名输出正式版 Release APK）

### 方式二：本地构建

安装 JDK 17 与 Android SDK（API 35）后，在 `frontend/pages/mail-inbox-source/mobile/Android/` 目录下运行：

```bash
gradle assembleDebug
# 或
gradle assembleRelease
```

产物位于 `frontend/pages/mail-inbox-source/mobile/Android/app/build/outputs/apk/`。

- 云端备份条目左滑删除加撤回走通用组件 JmailSwipeActionRow/DeferredDeleteController，后端 DELETE /api/backup?key= 已上线（2026-12-12）

## 本仓模式代码落点（完整路径）

- 统一风格：`frontend/shareStyle/`、`frontend/pages/mail-inbox-source/mobile/Android/app/src/main/java/asia/jpedu/mail/patterns/style/Theme.kt`
- 方向锁与跟随抽屉：`frontend/pages/mail-inbox-source/mobile/Android/app/src/main/java/asia/jpedu/mail/patterns/gesture/DirectionalDrag.kt`、`DrawerSpec.kt`、`FollowDrawer.kt`
- 插件化预返回：`frontend/pages/mail-inbox-source/mobile/Android/app/src/main/java/asia/jpedu/mail/patterns/back/PredictiveBackPlugin.kt`
- 通用组件：`frontend/pages/mail-inbox-source/mobile/Android/app/src/main/java/asia/jpedu/mail/patterns/components/MyTopAppBar.kt`、`DeferredDeleteController.kt`、`PullToRefreshContainer.kt`
- 导入导出与增量备忘录（含本仓业务适配，原地保留）：`frontend/pages/mail-inbox-source/mobile/Android/app/src/main/java/asia/jpedu/mail/data/persistence/`
