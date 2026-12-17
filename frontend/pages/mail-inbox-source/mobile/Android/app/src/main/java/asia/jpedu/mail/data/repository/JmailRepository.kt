package asia.jpedu.mail.data.repository

import asia.jpedu.mail.data.local.LocalSentMail
import asia.jpedu.mail.data.local.SavedAccount
import asia.jpedu.mail.data.local.SessionData
import asia.jpedu.mail.data.local.SessionStore
import asia.jpedu.mail.data.model.AddressItemDto
import asia.jpedu.mail.data.model.AddressSenderDto
import asia.jpedu.mail.data.model.AddressSenderUpdateRequest
import asia.jpedu.mail.data.model.AddressSettingsResponse
import asia.jpedu.mail.data.model.AdminAccountSettingsForm
import asia.jpedu.mail.data.model.AdminBindUserAddressRequest
import asia.jpedu.mail.data.model.AdminCreateUserRequest
import asia.jpedu.mail.data.model.AdminIpBlacklistForm
import asia.jpedu.mail.data.model.AdminResetUserPasswordRequest
import asia.jpedu.mail.data.model.AdminUserBoundAddressDto
import asia.jpedu.mail.data.model.AdminUsersPageResponse
import asia.jpedu.mail.data.model.AdminStatisticsResponse
import asia.jpedu.mail.data.model.AdminStorageInfo
import asia.jpedu.mail.data.model.AdminUserSettingsForm
import asia.jpedu.mail.data.model.AppPreferences
import asia.jpedu.mail.data.model.AuthMode
import asia.jpedu.mail.data.model.LocalDraft
import asia.jpedu.mail.data.model.MailStateRequest
import asia.jpedu.mail.data.model.NewAddressPublicRequest
import asia.jpedu.mail.data.model.NewAddressRequest
import asia.jpedu.mail.data.model.NewAddressResponse
import asia.jpedu.mail.data.model.OpenSettingsResponse
import asia.jpedu.mail.data.model.ParsedMail
import asia.jpedu.mail.data.model.ReadStatusRequest
import asia.jpedu.mail.data.model.SendMailRequest
import asia.jpedu.mail.data.model.SendboxItemDto
import asia.jpedu.mail.data.model.SentMailItem
import asia.jpedu.mail.data.model.UserAuthRequest
import asia.jpedu.mail.data.model.UserOpenSettingsResponse
import asia.jpedu.mail.data.parser.MimeMailParser
import asia.jpedu.mail.data.remote.ApiClientFactory
import asia.jpedu.mail.data.remote.JmailApiService
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import retrofit2.Response
import java.io.File

private val HTML_TAG_REGEX = Regex("<[^>]+>")
private val WHITESPACE_REGEX = Regex("""\s+""")

class JmailRepository(private val sessionStore: SessionStore) {

    @Volatile
    private var cachedSession: SessionData = sessionStore.loadSession()

    @Volatile
    private var api: JmailApiService = ApiClientFactory.create { cachedSession }

    fun getSession(): SessionData = cachedSession

    private fun rebuildClient(newSession: SessionData) {
        val normalized = newSession.copy(baseUrl = SessionStore.normalizeBaseUrl(newSession.baseUrl))
        cachedSession = normalized
        sessionStore.saveSession(normalized)
        api = ApiClientFactory.create { cachedSession }
    }

    suspend fun loginAdmin(baseUrl: String, adminPassword: String, customAuth: String): Result<OpenSettingsResponse?> =
        withContext(Dispatchers.IO) {
            val candidate = SessionData(
                authMode = AuthMode.ADMIN,
                baseUrl = SessionStore.normalizeBaseUrl(baseUrl),
                adminPassword = adminPassword.trim(),
                addressJwt = "",
                customAuth = customAuth.trim(),
                currentAddress = ""
            )
            val tempApi = ApiClientFactory.create { candidate }
            runCatching {
                val res = tempApi.getAdminAddresses(limit = 1, offset = 0)
                if (!res.isSuccessful) {
                    throw IllegalStateException(if (res.code() == 401) "管理员密码错误" else parseError(res, "管理员认证失败（HTTP ${res.code()}）"))
                }
                rebuildClient(candidate)
                val settings = runCatching { api.getOpenSettings().body() }.getOrNull()
                settings
            }
        }

    suspend fun loginAddressJwt(baseUrl: String, jwt: String, customAuth: String): Result<String> =
        withContext(Dispatchers.IO) {
            val candidate = SessionData(
                authMode = AuthMode.ADDRESS_JWT,
                baseUrl = SessionStore.normalizeBaseUrl(baseUrl),
                adminPassword = "",
                addressJwt = jwt.trim(),
                customAuth = customAuth.trim(),
                currentAddress = ""
            )
            val tempApi = ApiClientFactory.create { candidate }
            runCatching {
                val res = tempApi.getAddressSettings()
                if (!res.isSuccessful) {
                    throw IllegalStateException(if (res.code() == 401) "邮箱凭据无效或已过期" else parseError(res, "邮箱凭据无效或已过期（HTTP ${res.code()}）"))
                }
                val body = res.body()
                val refreshedJwt = body?.newAddressToken?.takeIf { it.isNotBlank() } ?: candidate.addressJwt
                val address = body?.address.orEmpty()
                rebuildClient(candidate.copy(addressJwt = refreshedJwt, currentAddress = address))
                address
            }
        }

    suspend fun createPublicAddressAndLogin(
        baseUrl: String,
        name: String,
        domain: String,
        customAuth: String
    ): Result<String> = withContext(Dispatchers.IO) {
        val normUrl = SessionStore.normalizeBaseUrl(baseUrl)
        val tempSession = SessionData(
            authMode = AuthMode.ADDRESS_JWT,
            baseUrl = normUrl,
            customAuth = customAuth.trim()
        )
        val tempApi = ApiClientFactory.create { tempSession }
        runCatching {
            val res = tempApi.createPublicAddress(
                NewAddressPublicRequest(name = name.trim(), domain = domain.trim())
            )
            if (!res.isSuccessful) {
                throw IllegalStateException(parseError(res, "自助新建邮箱失败（HTTP ${res.code()}）"))
            }
            val body = res.body() ?: throw IllegalStateException("服务器未返回邮箱凭据")
            val jwt = body.jwt?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("服务器未返回有效 JWT")
            val addr = body.address?.takeIf { it.isNotBlank() } ?: "${name.trim()}@${domain.trim()}"
            rebuildClient(
                SessionData(
                    authMode = AuthMode.ADDRESS_JWT,
                    baseUrl = normUrl,
                    adminPassword = "",
                    addressJwt = jwt,
                    customAuth = customAuth.trim(),
                    currentAddress = addr
                )
            )
            addr
        }
    }

    private fun userApi(baseUrl: String, customAuth: String): JmailApiService {
        val tempSession = SessionData(
            authMode = AuthMode.USER,
            baseUrl = SessionStore.normalizeBaseUrl(baseUrl),
            customAuth = customAuth.trim()
        )
        return ApiClientFactory.create { tempSession }
    }

    suspend fun fetchUserOpenSettings(baseUrl: String, customAuth: String = ""): Result<UserOpenSettingsResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                val res = userApi(baseUrl, customAuth).getUserOpenSettings()
                if (!res.isSuccessful || res.body() == null) {
                    throw IllegalStateException(parseError(res, "获取用户注册配置失败（HTTP ${res.code()}）"))
                }
                res.body()!!
            }
        }

    suspend fun registerUser(baseUrl: String, email: String, password: String, customAuth: String = ""): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val res = userApi(baseUrl, customAuth).registerUser(UserAuthRequest(email.trim(), password))
                if (!res.isSuccessful) {
                    throw IllegalStateException(parseError(res, "注册失败（HTTP ${res.code()}）"))
                }
            }
        }

    suspend fun loginUserAndFetchBoundAddresses(
        baseUrl: String,
        email: String,
        password: String,
        customAuth: String = ""
    ): Result<Pair<String, List<AdminUserBoundAddressDto>>> = withContext(Dispatchers.IO) {
        runCatching {
            val tempApi = userApi(baseUrl, customAuth)
            val loginRes = tempApi.loginUser(UserAuthRequest(email.trim(), password))
            if (!loginRes.isSuccessful) {
                throw IllegalStateException(parseError(loginRes, "用户登录失败（HTTP ${loginRes.code()}）"))
            }
            val userJwt = loginRes.body()?.jwt?.trim().orEmpty()
            if (userJwt.isBlank()) throw IllegalStateException("服务器未返回用户凭据")
            val addrRes = tempApi.getUserBoundAddresses("Bearer $userJwt")
            if (!addrRes.isSuccessful) {
                throw IllegalStateException(parseError(addrRes, "获取绑定地址失败（HTTP ${addrRes.code()}）"))
            }
            userJwt to (addrRes.body()?.results ?: emptyList())
        }
    }

    suspend fun fetchBoundAddressJwt(
        baseUrl: String,
        userJwt: String,
        addressId: Long,
        customAuth: String = ""
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val res = userApi(baseUrl, customAuth).getUserBoundAddressJwt(addressId, "Bearer ${userJwt.trim()}")
            if (!res.isSuccessful) {
                throw IllegalStateException(parseError(res, "获取邮箱凭据失败（HTTP ${res.code()}）"))
            }
            res.body()?.jwt?.trim()?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("服务器未返回有效邮箱凭据")
        }
    }

    suspend fun fetchPublicOpenSettings(baseUrl: String, customAuth: String = ""): Result<OpenSettingsResponse> =
        withContext(Dispatchers.IO) {
            val normUrl = SessionStore.normalizeBaseUrl(baseUrl)
            val tempSession = SessionData(baseUrl = normUrl, customAuth = customAuth.trim())
            val tempApi = ApiClientFactory.create { tempSession }
            runCatching {
                val res = tempApi.getOpenSettings()
                if (!res.isSuccessful || res.body() == null) {
                    throw IllegalStateException(parseError(res, "获取站点配置失败"))
                }
                res.body()!!
            }
        }

    fun logout() {
        sessionStore.clearCredentials()
        cachedSession = sessionStore.loadSession()
    }

    suspend fun fetchOpenSettings(): Result<OpenSettingsResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val res = api.getOpenSettings()
            if (!res.isSuccessful || res.body() == null) {
                throw IllegalStateException(parseError(res, "获取站点配置失败"))
            }
            res.body()!!
        }
    }

    suspend fun refreshAddressSettingsIfNeeded(): Result<AddressSettingsResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val res = api.getAddressSettings()
            if (!res.isSuccessful || res.body() == null) {
                throw IllegalStateException(parseError(res, "读取邮箱设置失败"))
            }
            val body = res.body()!!
            val updatedToken = body.newAddressToken?.takeIf { it.isNotBlank() }
            val updatedAddr = body.address?.takeIf { it.isNotBlank() }
            if (updatedToken != null || updatedAddr != null) {
                val next = cachedSession.copy(
                    addressJwt = updatedToken ?: cachedSession.addressJwt,
                    currentAddress = updatedAddr ?: cachedSession.currentAddress
                )
                cachedSession = next
                sessionStore.saveSession(next)
                if (SessionStore.hasCanonicalAccountKey(next)) sessionStore.upsertSavedAccount(next)
            }
            body
        }
    }

    suspend fun deleteCurrentAddress(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val res = api.deleteCurrentAddress()
            if (!res.isSuccessful) {
                throw IllegalStateException(parseError(res, "注销当前邮箱失败"))
            }
        }
    }

    suspend fun requestSendMailAccess(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val res = api.requestSendMailAccess()
            if (!res.isSuccessful) {
                throw IllegalStateException(parseError(res, "申请发信权限失败"))
            }
        }
    }

    suspend fun fetchAddresses(limit: Int = 20, offset: Int = 0, query: String? = null): Result<Pair<List<AddressItemDto>, Int>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val res = api.getAdminAddresses(
                    limit = limit,
                    offset = offset,
                    query = query?.trim()?.takeIf { it.isNotBlank() }
                )
                if (!res.isSuccessful || res.body() == null) {
                    throw IllegalStateException(parseError(res, "加载邮箱列表失败"))
                }
                val body = res.body()!!
                Pair(body.results, body.count)
            }
        }

    suspend fun createAddress(name: String, domain: String, enablePrefix: Boolean): Result<NewAddressResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                val res = api.createAdminAddress(
                    NewAddressRequest(
                        enablePrefix = enablePrefix,
                        name = name.trim(),
                        domain = domain.trim()
                    )
                )
                if (!res.isSuccessful || res.body() == null) {
                    throw IllegalStateException(parseError(res, "新建邮箱失败"))
                }
                res.body()!!
            }
        }

    suspend fun deleteAddress(addressId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val res = api.deleteAdminAddress(addressId)
            if (!res.isSuccessful) {
                throw IllegalStateException(parseError(res, "删除邮箱失败"))
            }
        }
    }

    suspend fun clearInbox(addressId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val res = api.clearAdminInbox(addressId)
            if (!res.isSuccessful) {
                throw IllegalStateException(parseError(res, "清空收件箱失败"))
            }
        }
    }

    suspend fun clearSentItems(addressId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val res = api.clearAdminSentItems(addressId)
            if (!res.isSuccessful) {
                throw IllegalStateException(parseError(res, "清空发件箱失败"))
            }
        }
    }

    suspend fun fetchAddressCredential(addressId: Long): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val res = api.getAddressCredential(addressId)
            val jwt = res.body()?.jwt
            if (!res.isSuccessful || jwt.isNullOrBlank()) {
                throw IllegalStateException(parseError(res, "获取邮箱凭据失败"))
            }
            jwt
        }
    }

    suspend fun fetchAllAddressSenders(
        pageSize: Int = 50,
        maxPages: Int = 100
    ): Result<List<AddressSenderDto>> = withContext(Dispatchers.IO) {
        try {
            val step = pageSize.coerceIn(1, 100)
            val seen = LinkedHashMap<String, AddressSenderDto>()
            var offset = 0
            var total = 0
            repeat(maxPages.coerceAtLeast(1)) {
                val res = api.getAdminAddressSenders(limit = step, offset = offset, address = null)
                if (!res.isSuccessful || res.body() == null) {
                    throw IllegalStateException(parseError(res, "加载发信余额列表失败"))
                }
                val body = res.body()!!
                if (body.count > total) total = body.count
                val page = body.results
                if (page.isEmpty()) return@withContext Result.success(seen.values.toList())
                val before = seen.size
                for (item in page) {
                    val key = item.address.trim().lowercase()
                    if (key.isNotEmpty()) seen[key] = item
                }
                if (seen.size == before) return@withContext Result.success(seen.values.toList())
                offset += page.size
                if (total > 0) {
                    if (offset >= total) return@withContext Result.success(seen.values.toList())
                } else if (page.size < step) {
                    return@withContext Result.success(seen.values.toList())
                }
            }
            Result.success(seen.values.toList())
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun fetchAddressSender(address: String): Result<AddressSenderDto?> {
        val target = address.trim()
        if (target.isEmpty()) return Result.success(null)
        return fetchAllAddressSenders().map { list ->
            list.firstOrNull { it.address.trim().equals(target, ignoreCase = true) }
        }
    }

    suspend fun updateAddressSender(id: Long, address: String, balance: Int, enabled: Boolean): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val res = api.updateAdminAddressSender(
                    AddressSenderUpdateRequest(
                        address = address.trim(),
                        balance = balance.coerceAtLeast(0),
                        enabled = if (enabled) 1 else 0, address_id = id
                    )
                )
                if (!res.isSuccessful) {
                    throw IllegalStateException(parseError(res, "更新发信权限与额度失败"))
                }
            }
        }

    suspend fun fetchAdminStatistics(): Result<AdminStatisticsResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val res = api.getAdminStatistics()
            if (!res.isSuccessful || res.body() == null) {
                throw IllegalStateException(parseError(res, "加载全站统计失败"))
            }
            res.body()!!
        }
    }
    suspend fun fetchAdminStorageInfo(): Result<AdminStorageInfo?> = withContext(Dispatchers.IO) {
        try { coroutineScope {
            val db = async { api.getAdminDbVersion() }
            val pl = async { try { api.getAdminStoragePlan() } catch (e: CancellationException) { throw e } catch (_: Throwable) { null } }
            val r = db.await()
            if (!r.isSuccessful) throw IllegalStateException(parseError(r, "存储查询失败"))
            val u = r.body()?.get("database_size")?.takeIf { it.isJsonPrimitive }?.asString?.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 }?.toLong() ?: return@coroutineScope Result.success(null)
            val p = pl.await()?.takeIf { it.isSuccessful }?.body()?.get("value")?.takeIf { it.isJsonPrimitive }?.asString?.trim()?.lowercase(java.util.Locale.ROOT)
            val l = when (p) { "free" -> 524288000L; "paid" -> 10737418240L; else -> null }
            Result.success(AdminStorageInfo(u, l, if (l != null) p else null))
        } } catch (e: CancellationException) { throw e } catch (e: Throwable) { Result.failure(e) }
    }

    suspend fun fetchMails(
        limit: Int = 20,
        offset: Int = 0,
        addressFilter: String? = null,
        state: String? = null
    ): Result<Pair<List<ParsedMail>, Int>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val res = when (cachedSession.authMode) {
                    AuthMode.ADMIN -> api.getAdminMails(
                        limit = limit,
                        offset = offset,
                        address = addressFilter?.trim()?.takeIf { it.isNotBlank() },
                        state = state
                    )
                    AuthMode.ADDRESS_JWT, AuthMode.USER -> api.getAddressMails(limit = limit, offset = offset, state = state)
                }
                if (!res.isSuccessful || res.body() == null) {
                    throw IllegalStateException(parseError(res, "加载邮件失败"))
                }
                val body = res.body()!!
                val parsed = body.results.map { MimeMailParser.parse(it) }
                Pair(parsed, body.count)
            }
        }

    suspend fun fetchUnknownMails(limit: Int = 20, offset: Int = 0): Result<Pair<List<ParsedMail>, Int>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val res = api.getAdminUnknownMails(limit = limit, offset = offset)
                if (!res.isSuccessful || res.body() == null) {
                    throw IllegalStateException(parseError(res, "加载未知邮件失败"))
                }
                val body = res.body()!!
                val parsed = body.results.map { MimeMailParser.parse(it) }
                Pair(parsed, body.count)
            }
        }

    suspend fun fetchSingleMail(mailId: Long): Result<ParsedMail> = withContext(Dispatchers.IO) {
        runCatching {
            val res = when (cachedSession.authMode) {
                AuthMode.ADMIN -> api.getAdminMailDetail(mailId)
                AuthMode.ADDRESS_JWT, AuthMode.USER -> api.getAddressMailDetail(mailId)
            }
            if (!res.isSuccessful || res.body() == null) {
                throw IllegalStateException(parseError(res, "重载邮件详情失败"))
            }
            MimeMailParser.parse(res.body()!!)
        }
    }

    suspend fun deleteMail(mailId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val res = when (cachedSession.authMode) {
                AuthMode.ADMIN -> api.deleteAdminMail(mailId)
                AuthMode.ADDRESS_JWT, AuthMode.USER -> api.deleteAddressMail(mailId)
            }
            if (!res.isSuccessful) {
                throw IllegalStateException(parseError(res, "删除邮件失败"))
            }
        }
    }

    suspend fun updateMailReadStatus(mailId: Long, isUnread: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val res = api.updateMailReadStatus(mailId, ReadStatusRequest(isUnread = isUnread))
            if (!res.isSuccessful) {
                throw IllegalStateException(parseError(res, "更新已读状态失败"))
            }
        }
    }

    suspend fun updateMailState(mailId: Long, state: Int): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val res = api.updateMailState(mailId, MailStateRequest(state = state))
            if (!res.isSuccessful) {
                throw IllegalStateException(parseError(res, "更新邮件状态失败"))
            }
        }
    }

    suspend fun fetchSendbox(
        limit: Int = 20,
        offset: Int = 0,
        addressFilter: String? = null
    ): Result<Pair<List<SentMailItem>, Int>> = withContext(Dispatchers.IO) {
        runCatching {
            val res = when (cachedSession.authMode) {
                AuthMode.ADMIN -> api.getAdminSendbox(
                    limit = limit,
                    offset = offset,
                    address = addressFilter?.trim()?.takeIf { it.isNotBlank() }
                )
                AuthMode.ADDRESS_JWT, AuthMode.USER -> api.getAddressSendbox(limit = limit, offset = offset)
            }
            if (!res.isSuccessful || res.body() == null) {
                throw IllegalStateException(parseError(res, "加载已发邮件失败"))
            }
            val body = res.body()!!
            val items = body.results.map { parseSendboxItem(it) }
            Pair(items, body.count)
        }
    }

    suspend fun deleteSendboxItem(id: Long): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val res = when (cachedSession.authMode) {
                AuthMode.ADMIN -> api.deleteAdminSendboxItem(id)
                AuthMode.ADDRESS_JWT, AuthMode.USER -> api.deleteAddressSendboxItem(id)
            }
            if (!res.isSuccessful) {
                throw IllegalStateException(parseError(res, "删除发件记录失败"))
            }
        }
    }

    suspend fun sendMailReserved(
        request: SendMailRequest,
        fromAddress: String = "",
        addressId: Long? = null
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val authHeader: String? = if (cachedSession.authMode == AuthMode.ADMIN) {
                val targetId = addressId ?: run {
                    val trimmed = fromAddress.trim()
                    if (trimmed.isBlank()) {
                        throw IllegalStateException("请先填写或选择发件邮箱")
                    }
                    val addrRes = api.getAdminAddresses(limit = 50, offset = 0, query = trimmed)
                    if (!addrRes.isSuccessful || addrRes.body() == null) {
                        throw IllegalStateException(parseError(addrRes, "查询发件邮箱失败"))
                    }
                    addrRes.body()!!.results.firstOrNull {
                        it.name.equals(trimmed, ignoreCase = true)
                    }?.id ?: throw IllegalStateException("未找到发件邮箱：$trimmed")
                }
                val jwt = fetchAddressCredential(targetId).getOrElse { throw it }
                "Bearer $jwt"
            } else {
                null
            }
            val res = api.sendMail(request, authorization = authHeader)
            if (!res.isSuccessful) {
                throw IllegalStateException(parseError(res, "发送失败（HTTP ${res.code()}）"))
            }
        }
    }

    private fun parseSendboxItem(dto: SendboxItemDto): SentMailItem {
        val raw = dto.raw.orEmpty().trim()
        val (shortDate, fullDate) = MimeMailParser.formatDatePair(dto.createdAt.orEmpty())
        val fromAddr = dto.address.orEmpty()
        if (raw.startsWith("{")) {
            val parsedJson = runCatching { JsonParser.parseString(raw).asJsonObject }.getOrNull()
            if (parsedJson != null) {
                val fromName = parsedJson.get("from_name")?.takeIf { !it.isJsonNull }?.asString.orEmpty()
                val toName = parsedJson.get("to_name")?.takeIf { !it.isJsonNull }?.asString.orEmpty()
                val toMail = parsedJson.get("to_mail")?.takeIf { !it.isJsonNull }?.asString.orEmpty()
                val subject = parsedJson.get("subject")?.takeIf { !it.isJsonNull }?.asString
                    .orEmpty().ifBlank { "(无主题)" }
                val content = parsedJson.get("content")?.takeIf { !it.isJsonNull }?.asString.orEmpty()
                val isHtml = parsedJson.get("is_html")?.takeIf { !it.isJsonNull }?.asBoolean ?: false
                val head = content.take(4096)
                val snippetSource = if (isHtml) head.replace(HTML_TAG_REGEX, " ") else head
                val snippet = snippetSource.replace(WHITESPACE_REGEX, " ").trim().take(140)
                return SentMailItem(
                    id = dto.id,
                    fromAddress = fromAddr,
                    fromName = fromName,
                    toAddress = toMail,
                    toName = toName,
                    subject = subject,
                    snippet = snippet,
                    body = content,
                    isHtml = isHtml,
                    dateDisplay = shortDate,
                    fullDateDisplay = fullDate,
                    createdAtRaw = dto.createdAt.orEmpty(),
                    rawContent = raw,
                    isLocalOnly = false
                )
            }
        }
        val snippet = raw.take(1024).replace(WHITESPACE_REGEX, " ").trim().take(140)
        return SentMailItem(
            id = dto.id,
            fromAddress = fromAddr,
            toAddress = "",
            subject = "(已发邮件 #${dto.id})",
            snippet = snippet,
            body = raw,
            isHtml = false,
            dateDisplay = shortDate,
            fullDateDisplay = fullDate,
            createdAtRaw = dto.createdAt.orEmpty(),
            rawContent = raw,
            isLocalOnly = false
        )
    }

    fun clearAttachmentCache(cacheDir: File): Pair<Int, Long> {
        val dir = File(cacheDir, "attachments")
        if (!dir.exists()) return Pair(0, 0L)
        var count = 0
        var bytes = 0L
        dir.listFiles()?.forEach { file ->
            if (file.isFile) {
                bytes += file.length()
                if (file.delete()) count++
            }
        }
        return Pair(count, bytes)
    }

    fun loadDraft(): LocalDraft = sessionStore.loadDraft()
    fun saveDraft(draft: LocalDraft) = sessionStore.saveDraft(draft)
    fun clearDraft() = sessionStore.clearDraft()
    fun loadPreferences(): AppPreferences = sessionStore.loadPreferences()
    fun savePreferences(preferences: AppPreferences) = sessionStore.savePreferences(preferences)
    fun loadStarredIds(): Set<Long> = sessionStore.loadStarredIds()
    fun saveStarredIds(ids: Set<Long>) = sessionStore.saveStarredIds(ids)
    fun loadSentMails(): List<LocalSentMail> = sessionStore.loadSentMails()
    fun addSentMail(item: LocalSentMail): List<LocalSentMail> = sessionStore.addSentMail(item)
    fun loadSavedAccounts(): List<SavedAccount> = sessionStore.loadSavedAccounts()
    fun upsertCurrentAccount(onEvicted: ((List<SavedAccount>) -> Unit)? = null): List<SavedAccount> = sessionStore.upsertSavedAccount(cachedSession, onEvicted)
    fun removeSavedAccount(accountId: String): List<SavedAccount> = sessionStore.removeSavedAccount(accountId)
    fun switchToAccount(account: SavedAccount) = rebuildClient(account.toSession())

    suspend fun fetchAdminUserSettings() = fetchAdminJson("注册设置", true, api::getAdminUserSettings) { o ->
        AdminUserSettingsForm(
            o.b("enable"), o.b("enableMailVerify"), o.s("verifyMailSender"), o.b("enableMailAllowList"),
            o.sl("mailAllowList"), o.i("maxAddressCount", 5), o.b("enableEmailCheckRegex"), o.s("emailCheckRegex")
        )
    }

    suspend fun saveAdminUserSettings(raw: String, f: AdminUserSettingsForm) = postAdminJson("注册设置", raw, true, { p ->
        p.addProperty("enable", f.enable); p.addProperty("enableMailVerify", f.enableMailVerify)
        p.addProperty("verifyMailSender", f.verifyMailSender.trim()); p.addProperty("enableMailAllowList", f.enableMailAllowList)
        p.add("mailAllowList", arr(f.mailAllowList)); p.addProperty("maxAddressCount", f.maxAddressCount)
        p.addProperty("enableEmailCheckRegex", f.enableEmailCheckRegex); p.addProperty("emailCheckRegex", f.emailCheckRegex.trim())
    }, api::updateAdminUserSettings)

    suspend fun fetchAdminAccountSettings() = fetchAdminJson("账号设置", false, api::getAdminAccountSettings) { o ->
        val cr = o.get("addressCreationSettings")?.takeIf { it.isJsonObject }?.asJsonObject
        AdminAccountSettingsForm(
            o.sl("blockList"), o.sl("sendBlockList"), o.sl("verifiedAddressList"),
            o.sl("fromBlockList"), o.sl("noLimitSendAddressList"),
            cr?.b("enableSubdomainMatch") ?: false, o.keySet().filterNot { it in ACCOUNT_KEYS }
        )
    }

    suspend fun fetchAdminIpBlacklistSettings() = fetchAdminJson("IP 黑名单", false, api::getAdminIpBlacklistSettings) { o ->
        AdminIpBlacklistForm(
            enabled = o.b("enabled"),
            blacklist = o.sl("blacklist"),
            asnBlacklist = o.sl("asnBlacklist"),
            fingerprintBlacklist = o.sl("fingerprintBlacklist"),
            enableWhitelist = o.b("enableWhitelist"),
            whitelist = o.sl("whitelist"),
            enableDailyLimit = o.b("enableDailyLimit"),
            dailyRequestLimit = o.i("dailyRequestLimit", 1000).coerceIn(1, 1_000_000)
        )
    }

    suspend fun saveAdminIpBlacklistSettings(raw: String, f: AdminIpBlacklistForm) = postAdminJson("IP 黑名单", raw, false, { p ->
        p.addProperty("enabled", f.enabled)
        p.add("blacklist", arr(f.blacklist.take(1000)))
        p.add("asnBlacklist", arr(f.asnBlacklist.take(1000)))
        p.add("fingerprintBlacklist", arr(f.fingerprintBlacklist.take(1000)))
        p.addProperty("enableWhitelist", f.enableWhitelist)
        p.add("whitelist", arr(f.whitelist.take(1000)))
        p.addProperty("enableDailyLimit", f.enableDailyLimit)
        p.addProperty("dailyRequestLimit", f.dailyRequestLimit.coerceIn(1, 1_000_000))
    }, api::updateAdminIpBlacklistSettings)

    suspend fun fetchAdminUsers(limit: Int = 20, offset: Int = 0, query: String? = null): Result<AdminUsersPageResponse> = withContext(Dispatchers.IO) {
        try {
            val res = api.getAdminUsers(limit, offset, query?.trim()?.takeIf { it.isNotEmpty() })
            if (!res.isSuccessful) throw IllegalStateException(parseError(res, "加载用户列表失败（HTTP ${res.code()}）"))
            Result.success(res.body() ?: AdminUsersPageResponse())
        } catch (e: CancellationException) { throw e } catch (t: Throwable) { Result.failure(t) }
    }

    suspend fun createAdminUser(email: String, password: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val res = api.createAdminUser(AdminCreateUserRequest(email.trim(), password))
            if (!res.isSuccessful) throw IllegalStateException(parseError(res, "新建用户失败（HTTP ${res.code()}）"))
            Result.success(Unit)
        } catch (e: CancellationException) { throw e } catch (t: Throwable) { Result.failure(t) }
    }

    suspend fun resetAdminUserPassword(userId: Long, password: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val res = api.resetAdminUserPassword(userId, AdminResetUserPasswordRequest(password))
            if (!res.isSuccessful) throw IllegalStateException(parseError(res, "重置密码失败（HTTP ${res.code()}）"))
            Result.success(Unit)
        } catch (e: CancellationException) { throw e } catch (t: Throwable) { Result.failure(t) }
    }

    suspend fun fetchAdminUserBoundAddresses(userId: Long): Result<List<AdminUserBoundAddressDto>> = withContext(Dispatchers.IO) {
        try {
            val res = api.getAdminUserBoundAddresses(userId)
            if (!res.isSuccessful) throw IllegalStateException(parseError(res, "获取绑定地址失败（HTTP ${res.code()}）"))
            Result.success(res.body()?.results.orEmpty())
        } catch (e: CancellationException) { throw e } catch (t: Throwable) { Result.failure(t) }
    }

    suspend fun bindAdminUserAddress(userId: Long, address: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val res = api.bindAdminUserAddress(AdminBindUserAddressRequest(userId, address.trim()))
            if (!res.isSuccessful) throw IllegalStateException(parseError(res, "绑定邮箱地址失败（HTTP ${res.code()}）"))
            Result.success(Unit)
        } catch (e: CancellationException) { throw e } catch (t: Throwable) { Result.failure(t) }
    }

    suspend fun deleteAdminUser(userId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val res = api.deleteAdminUser(userId)
            if (!res.isSuccessful) throw IllegalStateException(parseError(res, "删除用户失败（HTTP ${res.code()}）"))
            Result.success(Unit)
        } catch (e: CancellationException) { throw e } catch (t: Throwable) { Result.failure(t) }
    }

    suspend fun saveAdminAccountSettings(raw: String, f: AdminAccountSettingsForm) = postAdminJson("账号设置", raw, false, { p ->
        p.add("blockList", arr(f.blockList)); p.add("sendBlockList", arr(f.sendBlockList))
        p.add("verifiedAddressList", arr(f.verifiedAddressList))
        if (p.has("fromBlockList") || f.fromBlockList.isNotEmpty()) p.add("fromBlockList", arr(f.fromBlockList))
        p.add("noLimitSendAddressList", arr(f.noLimitSendAddressList))
        val cr = p.get("addressCreationSettings")?.takeIf { it.isJsonObject }?.asJsonObject ?: JsonObject()
        cr.addProperty("enableSubdomainMatch", f.enableSubdomainMatch); p.add("addressCreationSettings", cr)
    }, api::updateAdminAccountSettings)

    private suspend fun <T> fetchAdminJson(
        label: String, kv403: Boolean, call: suspend () -> Response<JsonObject>, parse: (JsonObject) -> T
    ): Result<Pair<T, String>> = withContext(Dispatchers.IO) {
        try {
            val r = call()
            if (!r.isSuccessful) throw IllegalStateException(adminErr(r, "获取${label}失败（HTTP ${r.code()}）", kv403))
            val obj = r.body() ?: throw IllegalStateException("服务器未返回有效的$label")
            Result.success(parse(obj) to obj.toString())
        } catch (e: CancellationException) { throw e } catch (t: Throwable) { Result.failure(t) }
    }

    private suspend fun postAdminJson(
        label: String, raw: String, kv403: Boolean, mutate: (JsonObject) -> Unit, call: suspend (JsonObject) -> Response<*>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val el = JsonParser.parseString(raw)
            if (!el.isJsonObject) throw IllegalStateException("${label}原始配置异常，请刷新重试")
            val r = call(el.asJsonObject.also(mutate))
            if (!r.isSuccessful) throw IllegalStateException(adminErr(r, "保存${label}失败（HTTP ${r.code()}）", kv403))
            Result.success(Unit)
        } catch (e: CancellationException) { throw e } catch (t: Throwable) { Result.failure(t) }
    }

    private fun JsonObject.b(k: String) = get(k)?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isBoolean }?.asBoolean ?: false
    private fun JsonObject.s(k: String) = get(k)?.takeIf { it.isJsonPrimitive && !it.isJsonNull }?.let { runCatching { it.asString }.getOrDefault("") } ?: ""
    private fun JsonObject.i(k: String, d: Int): Int {
        val p = get(k)?.takeIf { it.isJsonPrimitive }?.asJsonPrimitive ?: return d
        return if (p.isNumber) runCatching { p.asInt }.getOrDefault(d) else if (p.isString) p.asString.trim().toIntOrNull() ?: d else d
    }
    private fun JsonObject.sl(k: String) = get(k)?.takeIf { it.isJsonArray }?.asJsonArray?.mapNotNull { e ->
        e?.takeIf { it.isJsonPrimitive && !it.isJsonNull }?.let { runCatching { it.asString.trim() }.getOrNull() }?.takeIf { it.isNotEmpty() }
    } ?: emptyList()
    private fun arr(items: List<String>) = JsonArray().apply { items.map { it.trim() }.filter { it.isNotEmpty() }.forEach(::add) }

    private fun adminErr(r: Response<*>, fb: String, kv403: Boolean): String {
        val m = parseError(r, fb)
        if (kv403 && r.code() == 403 && !m.contains("KV", true)) return if (m == fb) "后端未绑定 KV 或无权限（HTTP 403）" else "$m（可能未绑定 KV 或无权限）"
        return m
    }

    private fun parseError(response: Response<*>, fallback: String): String {
        val raw = runCatching { response.errorBody()?.string() }.getOrNull()?.trim()
        if (raw.isNullOrBlank()) return fallback
        val low = raw.trimStart('\uFEFF').take(64).lowercase()
        if (low.startsWith("<!doctype") || low.startsWith("<html")) return fallback
        return if (raw.length > 200) "${raw.take(200)}…" else raw
    }

    companion object {
        private val ACCOUNT_KEYS = setOf("blockList", "sendBlockList", "verifiedAddressList", "fromBlockList", "noLimitSendAddressList", "addressCreationSettings")
    }
}
