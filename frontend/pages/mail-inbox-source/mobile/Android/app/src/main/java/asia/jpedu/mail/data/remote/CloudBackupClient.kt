package asia.jpedu.mail.data.remote

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class CloudBackupEntry(val key: String, val size: Int, val timestampMs: Long)
data class CloudBackupPayload(val key: String, val data: String)

class CloudBackupClient(
    private val baseUrlProvider: () -> String = { DEFAULT_BASE_URL },
    private val authToken: String = DEFAULT_TOKEN,
    private val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS).readTimeout(20, TimeUnit.SECONDS).writeTimeout(20, TimeUnit.SECONDS).build()
) {
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()
    private fun rootUrl(): String = baseUrlProvider().trim().trimEnd('/').ifBlank { DEFAULT_BASE_URL }

    suspend fun backup(id: String, jsonData: String): Result<String> = safeIo {
        val body = JSONObject().put("id", sanitizeAccountId(id)).put("data", jsonData).toString()
        val req = reqBuilder("${rootUrl()}/api/backup").post(body.toRequestBody(jsonMedia)).build()
        execJson(req).optString("key").ifBlank { error("服务端未返回备份键") }
    }

    suspend fun list(id: String): Result<List<CloudBackupEntry>> = safeIo {
        val enc = URLEncoder.encode(sanitizeAccountId(id), "UTF-8")
        val arr = execJson(reqBuilder("${rootUrl()}/api/list?id=$enc").get().build(), allow404 = true)
            .optJSONArray("items") ?: return@safeIo emptyList()
        buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val k = o.optString("key").takeIf { it.isNotBlank() } ?: continue
                add(CloudBackupEntry(k, o.optInt("size", 0), k.substringAfterLast('_', "").toLongOrNull() ?: 0L))
            }
        }.sortedByDescending { it.timestampMs }
    }

    suspend fun fetchByKey(key: String): Result<CloudBackupPayload> = safeIo {
        val enc = URLEncoder.encode(key, "UTF-8")
        val obj = execJson(reqBuilder("${rootUrl()}/api/backup?key=$enc").get().build())
        val data = obj.optString("data").also { require(it.isNotBlank()) { "云端备份内容为空" } }
        CloudBackupPayload(obj.optString("key").ifBlank { key }, data)
    }

    suspend fun deleteByKey(key: String): Result<Unit> = safeIo {
        val enc = URLEncoder.encode(key, "UTF-8")
        execJson(reqBuilder("${rootUrl()}/api/backup?key=$enc").delete().build())
    }

    private suspend inline fun <T> safeIo(crossinline block: () -> T): Result<T> = withContext(Dispatchers.IO) {
        try { Result.success(block()) }
        catch (e: CancellationException) { throw e }
        catch (t: Throwable) { Result.failure(t) }
    }

    private fun reqBuilder(url: String) = Request.Builder().url(url).header("Authorization", "Bearer $authToken")

    private fun execJson(req: Request, allow404: Boolean = false): JSONObject {
        http.newCall(req).execute().use { r ->
            if (allow404 && r.code == 404) return JSONObject().put("ok", true)
            val parsed = runCatching { JSONObject(r.body?.string().orEmpty()) }.getOrNull()
            if (!r.isSuccessful) {
                val msg = when (r.code) {
                    401, 403 -> "云端鉴权失败，请检查备份密钥"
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
        private const val DEFAULT_TOKEN = "bf87f24c5b2c6c29ce68baac9f63bc2992935a91b72ee2dc"

        fun sanitizeAccountId(raw: String): String =
            raw.trim().filter { it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9' || it == '-' || it == '.' || it == '@' }
                .take(128).ifBlank { "default@jmail" }

        fun validateBaseUrl(raw: String): Result<String> {
            val trimmed = raw.trim().trimEnd('/')
            if (trimmed.isEmpty()) return Result.failure(IllegalArgumentException("云端链接不能为空"))
            if (trimmed.any { it.isWhitespace() }) return Result.failure(IllegalArgumentException("链接不能包含空格"))
            val parsed = trimmed.toHttpUrlOrNull()
                ?: return Result.failure(IllegalArgumentException("请输入有效的 http:// 或 https:// 链接"))
            if ((parsed.scheme != "https" && parsed.scheme != "http") || parsed.host.isBlank() || (!parsed.host.contains('.') && parsed.host != "localhost")) {
                return Result.failure(IllegalArgumentException("请输入有效的完整域名链接"))
            }
            if (parsed.query != null || parsed.fragment != null) {
                return Result.failure(IllegalArgumentException("链接不要包含查询参数或锚点"))
            }
            return Result.success(trimmed)
        }
    }
}
