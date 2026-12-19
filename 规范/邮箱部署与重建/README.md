# jpedu.asia 网页邮箱 · 部署与重建手册

本文件为脱敏版（账号与数据库 id 只写前段）；含完整 id 的全文版只存本机工作区 ~/workspace/cf-mail-deploy/RUNBOOK.md，不进仓库。

系统：cloudflare_temp_email v1.14.0（开源，github.com/dreamhunter2333/cloudflare_temp_email）
首次部署：2026-12-04（Muse 经 Cloudflare API＋面板完成，收信实测通过）
用途：主账号被封、换 CF 账号、换机时，照本手册从零重建，一步不缺。

## 一、系统构成（现行）

- 前端：mail.jpedu.asia —— 静态文件在 GitHub 仓 Kenguba/useful-all 的 frontend/pages/mail-inbox/，GitHub Pages 托管，site-router 按子域名分发
- 接口：mail-api.jpedu.asia —— zone 路由 mail-api.jpedu.asia/* 指向 Worker
- 后端 Worker：jpedu-temp-email（handlers: fetch / email / scheduled），compatibility_date 2025-06-01，开启 nodejs_compat
- 数据库 D1：jpedu-temp-email-db，uuid（已省略）
- KV：jpedu-temp-email-kv，id（已省略）
- 所在账号：主账号，account id（已省略）
- workers.dev 子域：主账号的 workers.dev 子域（完整地址见本机全文版手册）

## 二、Worker 绑定清单（重建时照抄）

- DB → 上面的 D1
- KV → 上面的 KV
- DOMAINS = ["jpedu.asia"]
- DEFAULT_DOMAINS = ["jpedu.asia"]
- JWT_SECRET = 随机长串（重建时新生成即可，旧值不需要；换了它所有邮箱凭据失效，属正常）
- ADMIN_PASSWORDS = ["<管理员密码>"]（密码在 用户 本人手上，不写进任何文档；丢失时经 API 改本绑定重置）
- ENABLE_USER_CREATE_EMAIL = true
- ENABLE_USER_DELETE_EMAIL = true

## 三、代码来源

- Worker：官方 v1.14.0 release 的 worker.js，本机存在 ~/workspace/cf-mail-deploy/worker.js（1.4 MB 捆绑包）
- 前端：源码在仓内 `frontend/pages/mail-inbox-source/web/`（邮箱源码文件夹 `frontend/pages/mail-inbox-source/` 下，手机端在 `frontend/pages/mail-inbox-source/mobile/`）；本地工作副本在 ~/workspace/mail-ui-work/src-v1.14.0/frontend
  - 构建：pnpm install --frozen-lockfile 后 pnpm build:pages
  - 关键：源码 index.html 的 #app-config 必须写 {"API_BASE": "https://mail-api.jpedu.asia", "DEFAULT_LANG": "zh"}（第 2 轮起已写进源码，产物自带）
  - UI 改版记录与问题清单：~/workspace/mail-ui-work/AUDIT.md

## 四、重建顺序（新 CF 账号照此走）

1. 域名 jpedu.asia 的 zone 先在新账号建好（NS 在注册商处改指新账号的 NS）
2. 建 D1（名 jpedu-temp-email-db）、建 KV（名 jpedu-temp-email-kv），记下新 id
3. 上传 Worker 代码（API PUT workers/scripts/jpedu-temp-email，multipart：metadata＋worker.js），按第二节绑好 DB/KV/变量（id 换成第 2 步的新 id）
4. 初始化数据库：POST https://jpedu-temp-email.<账号子域>.workers.dev/admin/db_initialize（带 x-admin-auth 头＝管理员密码），再 POST /admin/db_migration
5. zone 路由加一条：mail-api.jpedu.asia/* → jpedu-temp-email（注意：现行 API 令牌只有账户级权限，zone 路由/DNS/Email Routing 这类 zone 级操作接口会 403，要走 CF 面板或给令牌加 zone 权限）
6. Email Routing：为 jpedu.asia 启用，补齐记录——MX @ 三条 route1/route2/route3.mx.cloudflare.net（优先级 9/46/57）、TXT cf2024-1._domainkey（DKIM，值由面板生成）、TXT @ SPF「v=spf1 include:_spf.mx.cloudflare.net ~all」；全域（catch-all）规则设为 Send to Worker → jpedu-temp-email 并启用
7. site-router 的 ROUTES 加一行 "mail": "frontend/pages/mail-inbox" 并重新部署（留档在仓 backend/site-router.js.back，与线上保持一致）
8. 前端源码（frontend/pages/mail-inbox-source/web/）提交到 main 后，GitHub Actions（build-mail-inbox）自动打包、守卫校验、把成品同步到 frontend/pages/mail-inbox/ 并派发 Pages 部署；不许手工改成品目录（favicon.ico、logo.png 两二进制由流水线打包前从成品目录回填）
9. 等 Pages 生效后按第五节清单验收

## 五、验收清单

- https://mail.jpedu.asia/ 返回 200，标题「jpedu 邮箱」
- https://mail.jpedu.asia/admin 返回 200（靠 site-router 的 mail 深层路径回退规则：上游 404 时回首页壳）
- POST /api/new_address 能建新地址并返回凭据
- 从外部邮箱（如 Muse Mail）发信到新地址，几秒内在后台/收件箱能读到（收信链：Email Routing → Worker email handler → D1）
- 管理员接口 GET /admin/address（x-admin-auth 头）能列出地址

## 六、数据备份（防封号丢信）

- 邮件正账全在 D1。真要防账号出事，定期导出：wrangler d1 export jpedu-temp-email-db 或经 API 导出 SQL，存本地/网盘。重建时把 SQL 导回新 D1 即可恢复地址与历史邮件（注意：JWT_SECRET 换新后，旧邮箱凭据仍可由管理员后台查看，地址本身不丢）
- KV 只有零碎配置，不备也不影响重建

## 七、已知未办

- 发信未接：原计划走 Resend，未注册未配置。网页里发信暂不可用，收信不受影响。要办：注册 Resend → 在 Worker 侧配发信参数 → 实测
- 管理员密码不在本手册（在 用户 手上）；本手册含账号/D1/KV 的 id，只存本机工作区，不进公开仓库

> 本仓差异状态：**diff：无**（原空壳 `diff_` 已归档至 `文档/删除归档/`，原位留指针）。
