package asia.jpedu.mail.data.remote

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class CloudBackupEntry(val key: String, val size: Int, val timestampMs: Long)
data class CloudBackupPayload(val key: String, val data: String)
data class CloudBackupToken(val token: String, val sub: String, val expiresAtMs: Long)

class CloudBackupClient(
    private val baseUrlProvider: () -> String = { DEFAULT_BASE_URL },
    private val authTokenProvider: () -> String = { "" },
    private val onUnauthorizedRefresh: (() -> String?)? = null,
    private val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS).readTimeout(20, TimeUnit.SECONDS).writeTimeout(20, TimeUnit.SECONDS).build()
) {
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()
    private fun rootUrl(): String {
        val raw = baseUrlProvider().trim()
        return if (raw.isEmpty()) DEFAULT_BASE_URL else validateBaseUrl(raw).getOrElse { error(it.message ?: "仅支持 https:// 安全链接") }
    }

    private fun post(id: String, f: String, v: String) = execJson(reqBuilder("/api/backup").post(JSONObject().put("id", sanitizeAccountId(id)).put(f, v).put("app", APP).toString().toRequestBody(jsonMedia)).build())
    suspend fun backup(id: String, jsonData: String): Result<String> = safeIo { post(id, "data", jsonData).optString("key").ifBlank { error("服务端未返回备份键") } }
    suspend fun setDefault(id: String, key: String): Result<Unit> = safeIo { post(id, "key", key) }

    suspend fun list(id: String): Result<Pair<List<CloudBackupEntry>, String?>> = safeIo {
        val j = execJson(reqBuilder("/api/list?id=${URLEncoder.encode(sanitizeAccountId(id), "UTF-8")}&app=$APP").get().build(), true)
        val a = j.optJSONArray("items")
        buildList(a?.length() ?: 0) {
            for (i in 0 until (a?.length() ?: 0)) {
                val o = a?.optJSONObject(i) ?: continue
                val k = o.optString("key").takeIf { it.isNotBlank() } ?: continue
                add(CloudBackupEntry(k, o.optInt("size", 0), k.substringAfterLast('_', "").toLongOrNull() ?: 0L))
            }
        }.let { l -> l.sortedByDescending { it.timestampMs } to l.getOrNull(j.optInt("d", -1))?.key }
    }

    private fun keyPath(key: String) = "/api/backup?key=${URLEncoder.encode(key, "UTF-8")}&app=$APP"
    suspend fun fetchByKey(key: String): Result<CloudBackupPayload> = safeIo {
        val obj = execJson(reqBuilder(keyPath(key)).get().build())
        val data = obj.optString("data").also { require(it.isNotBlank()) { "云端备份内容为空" } }
        CloudBackupPayload(obj.optString("key").ifBlank { key }, data)
    }

    suspend fun deleteByKey(key: String): Result<Unit> = safeIo {
        execJson(reqBuilder(keyPath(key)).delete().build())
    }

    private suspend inline fun <T> safeIo(crossinline block: () -> T): Result<T> = withContext(Dispatchers.IO) {
        try { Result.success(block()) }
        catch (e: CancellationException) { throw e }
        catch (e: IOException) { Result.failure(ApiClientFactory.mapNetworkError(e)) }
        catch (t: Throwable) { Result.failure(t) }
    }

    fun exchangeTokenSync(authHeader: String?, adminAuth: String?, customAuth: String?): Result<CloudBackupToken> =
        try {
            val root = rootUrl()
            val rb = Request.Builder().url("$root/api/auth/token").post("{}".toRequestBody(jsonMedia))
            authHeader?.trim()?.takeIf { it.isNotEmpty() }?.let { rb.header("Authorization", it) }
            adminAuth?.trim()?.takeIf { it.isNotEmpty() }?.let { rb.header("x-admin-auth", it) }
            customAuth?.trim()?.takeIf { it.isNotEmpty() }?.let { rb.header("x-custom-auth", it) }
            val j = execJson(rb.build(), allow404 = false, allowRetryAuth = false)
            val tok = j.optString("token").trim().also { require(it.isNotEmpty()) { "服务端未返回备份凭据" } }
            val sub = j.optString("sub").trim()
            val expMs = j.optLong("expires_at", 0L)
            Result.success(CloudBackupToken(tok, sub, expMs))
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Result.failure(ApiClientFactory.mapNetworkError(e))
        } catch (t: Throwable) {
            Result.failure(t)
        }

    suspend fun exchangeToken(authHeader: String?, adminAuth: String?, customAuth: String?): Result<CloudBackupToken> =
        withContext(Dispatchers.IO) { exchangeTokenSync(authHeader, adminAuth, customAuth) }

    private fun reqBuilder(path: String): Request.Builder {
        val root = rootUrl()
        val token = authTokenProvider().trim().ifEmpty { onUnauthorizedRefresh?.invoke()?.trim().orEmpty() }
        require(token.isNotEmpty()) { "云端备份凭据未就绪，请重新同步凭据或检查登录状态" }
        return Request.Builder().url("$root$path").header("Authorization", "Bearer $token")
    }

    private fun execJson(req: Request, allow404: Boolean = false, allowRetryAuth: Boolean = true): JSONObject {
        http.newCall(req).execute().use { r ->
            if (allow404 && r.code == 404) return JSONObject().put("ok", true)
            if (r.code == 401 && allowRetryAuth && onUnauthorizedRefresh != null) {
                val refreshed = onUnauthorizedRefresh.invoke()?.trim().orEmpty()
                if (refreshed.isNotEmpty()) {
                    val retryReq = req.newBuilder().header("Authorization", "Bearer $refreshed").build()
                    return execJson(retryReq, allow404 = allow404, allowRetryAuth = false)
                }
            }
            val parsed = runCatching { JSONObject(r.body?.string().orEmpty()) }.getOrNull()
            if (!r.isSuccessful) {
                val msg = when (r.code) {
                    401 -> "云端凭据已过期或未授权，请重新同步凭据"
                    403 -> "无权访问其他账号的云端备份"
                    404 -> "该账号在云端暂无备份"
                    405 -> "服务端暂未开放删除备份接口(HTTP 405)"
                    413 -> "配置数据超过云端大小限制"
                    else -> parsed?.optString("error")?.takeIf { it.isNotBlank() } ?: "云端异常(HTTP ${r.code})"
                }
                error(msg)
            }
            val j = parsed ?: error("云端返回格式无效")
            if (!j.optBoolean("ok", false)) error(j.optString("error").ifBlank { "云端请求失败" })
            return j
        }
    }

    companion object {
        const val DEFAULT_BASE_URL = "https://api.mail.jpedu.asia/kv-backup"
        private const val APP = "jmail"

        fun sanitizeAccountId(raw: String): String =
            raw.trim().filter { it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9' || it == '-' || it == '.' || it == '@' }
                .take(128).ifBlank { "default@jmail" }

        fun validateBaseUrl(raw: String): Result<String> {
            val trimmed = raw.trim().trimEnd('/')
            if (trimmed.isEmpty()) return Result.failure(IllegalArgumentException("云端链接不能为空"))
            if (trimmed.any { it.isWhitespace() }) return Result.failure(IllegalArgumentException("链接不能包含空格"))
            val parsed = trimmed.toHttpUrlOrNull()
                ?: return Result.failure(IllegalArgumentException("请输入有效的 https:// 链接"))
            if (parsed.scheme != "https") return Result.failure(IllegalArgumentException("仅支持 https:// 安全链接"))
            if (parsed.host.isBlank() || !parsed.host.contains('.')) {
                return Result.failure(IllegalArgumentException("请输入有效的完整域名链接"))
            }
            if (parsed.query != null || parsed.fragment != null) {
                return Result.failure(IllegalArgumentException("链接不要包含查询参数或锚点"))
            }
            return Result.success(parsed.toString().trimEnd('/'))
        }

        fun maskBaseUrl(raw: String): String {
            val u = raw.trim().toHttpUrlOrNull() ?: return "***"
            val port = if (u.port != HttpUrl.defaultPort(u.scheme)) ":${u.port}" else ""
            return "${u.scheme}://${u.host}$port${if (u.encodedPath.length > 1) "/***" else ""}"
        }
    }
}
