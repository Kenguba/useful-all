# xyzt-kv-backup — Jmail 云端设置备份 KV 服务（留档副本）

> 生产运行目录：新加坡机 `/srv/deploy/xyzt-kv-backup`（本目录为脱敏源码留档；`.env` 与 `data/` 仅存服务器，严禁入仓）。公开文档域名按惯例打码为 `xxxxx.asia`。

## 架构与存储

- 语言与存储：C++17 + LevelDB（LSM 树有序键值）+ OpenSSL 3（TLS 上游内省 + HMAC-SHA256 短期令牌），无 `libcurl` 依赖。
- 端口与隔离：仅监听 `127.0.0.1:4421`，按 `app` 分目录（`BASE_DIR/<app>`，默认 `jmail`），内层设置 JSON 走服务端四档压缩编码（通用/结构/去重/原文回退），客户端无感。
- 静态共享 `KV_TOKEN` 已**直接退役**；任何携带旧静态令牌或无令牌的业务请求一律返回 `401`。

## 鉴权与多租户隔离（A1 + B1）

1. **换取短期令牌（`POST /api/auth/token`）**：
   - 邮箱用户携带 `Authorization: Bearer <addressJwt>`（可选 `x-custom-auth`），服务端向环境变量固定的 `MAIL_API_BASE` 发起 `GET /api/settings` 核验并取规范化邮箱地址作为 `sub`。
   - 管理员携带 `x-admin-auth: <adminPassword>`（可选 `x-custom-auth`），服务端向 `MAIL_API_BASE` 发起 `GET /admin/address?limit=1` 核验，签发 `sub = admin@<mail_host>`。
   - 核验通过结果按 `SHA-256(mode|cred|customAuth)` 做 60s 线程安全内存 TTL 缓存，单次上游超时默认 4s；上游 401/403 返回 `401`，超时或 5xx/配置缺失 fail-closed 返回 `503`。
   - 签发 24h 短期 HMAC-SHA256 令牌（`base64url(payload).base64url(sig)`，`scope = "kv-backup"`），响应返回 `{"ok":true,"token":"...","sub":"...","expires_at":<ms>,"ttl_seconds":86400}`。
2. **热路径本地校验与跨号防串（O(1)）**：
   - 所有 `/api/backup`、`/api/list`、`/api/export`、`/api/import` 请求使用 `CRYPTO_memcmp` 常量时间验签并校验 `scope`、`exp` 与 `sub`（拒绝 `default@jmail`）。
   - 严格租户隔离：按 `id` 访问须满足 `id == token.sub`，按 `key` 访问或删除须满足 `key` 以 `token.sub + "_"` 开头，越权跨号访问统一返回 `403`。

## 接口一览

| 接口 | 鉴权 | 说明 |
| --- | --- | --- |
| `GET /health` | 免鉴权（精确路由） | 健康检查（返回 `replicaGen`、`dictHealthy`、`dictReadOnly`） |
| `POST /api/auth/token` | 邮箱 JWT 或管理员密码 | 上游内省验身份并签发 24h 短期备份令牌 |
| `POST /api/backup` | 短期令牌 + `id == sub` | 新建备份（`id`+`data`）或设默认备份（`id`+`key`） |
| `GET /api/backup?id=` / `?key=` | 短期令牌 + 租户匹配 | 拉取最新或指定一份备份 |
| `DELETE /api/backup?key=` | 短期令牌 + `key` 前缀匹配 | 删除指定备份（自动物化后续去重链） |
| `GET /api/list?id=` | 短期令牌 + `id == sub` | 列出该账号全部备份键、字节数与默认项索引 |
| `GET /api/export?id=` | 短期令牌 + `id == sub` | 导出该账号全部备份 |
| `POST /api/import` | 短期令牌 + `id == sub` | 批量导入该账号备份（每条 `key` 须以 `id_` 为前缀） |

错误响应统一为 `{"ok":false,"error":"..."}`：`401` 未鉴权/令牌过期、`403` 跨账号越权、`404` 无备份、`503` 上游不可用或字典异常。

## 部署步骤

1. 在服务端部署目录复制 `.env.example` 为 `.env`，生成并填入至少 32 字节的 `BACKUP_SIGNING_KEY`（如 `openssl rand -hex 32`）与真实 `MAIL_API_BASE`（删除旧 `KV_TOKEN`）。
2. 执行 `bash deploy.sh` 完成镜像构建、容器启动、`/health` 检查与未鉴权 `401` 冒烟校验。
