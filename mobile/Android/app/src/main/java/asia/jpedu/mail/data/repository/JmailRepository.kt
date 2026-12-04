package asia.jpedu.mail.data.repository

import asia.jpedu.mail.data.local.LocalSentMail
import asia.jpedu.mail.data.local.SavedAccount
import asia.jpedu.mail.data.local.SessionData
import asia.jpedu.mail.data.local.SessionStore
import asia.jpedu.mail.data.model.AddressSettingsResponse
import asia.jpedu.mail.data.model.AddressItemDto
import asia.jpedu.mail.data.model.AuthMode
import asia.jpedu.mail.data.model.LocalDraft
import asia.jpedu.mail.data.model.NewAddressRequest
import asia.jpedu.mail.data.model.NewAddressResponse
import asia.jpedu.mail.data.model.OpenSettingsResponse
import asia.jpedu.mail.data.model.ParsedMail
import asia.jpedu.mail.data.model.ReadStatusRequest
import asia.jpedu.mail.data.model.SendMailRequest
import asia.jpedu.mail.data.parser.MimeMailParser
import asia.jpedu.mail.data.remote.ApiClientFactory
import asia.jpedu.mail.data.remote.JmailApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

class JmailRepository(private val sessionStore: SessionStore) {

    @Volatile
    private var cachedSession: SessionData = sessionStore.loadSession()

    @Volatile
    private var api: JmailApiService = ApiClientFactory.create { cachedSession }

    fun getSession(): SessionData = cachedSession

    private fun rebuildClient(newSession: SessionData) {
        val baseChanged = newSession.baseUrl != cachedSession.baseUrl
        cachedSession = newSession
        sessionStore.saveSession(newSession)
        if (baseChanged) {
            api = ApiClientFactory.create { cachedSession }
        }
    }

    suspend fun loginAdmin(baseUrl: String, adminPassword: String, customAuth: String): Result<OpenSettingsResponse?> =
        withContext(Dispatchers.IO) {
            val candidate = SessionData(
                baseUrl = baseUrl.trim().trimEnd('/').ifBlank { SessionData.DEFAULT_BASE_URL },
                authMode = AuthMode.ADMIN,
                adminPassword = adminPassword.trim(),
                customAuth = customAuth.trim()
            )
            val prev = cachedSession
            rebuildClient(candidate)
            try {
                val check = api.getAdminAddresses(limit = 1, offset = 0)
                if (!check.isSuccessful) {
                    rebuildClient(prev)
                    return@withContext Result.failure(Exception(parseError(check, "管理员密码验证失败")))
                }
                val settings = runCatching { api.getOpenSettings().body() }.getOrNull()
                Result.success(settings)
            } catch (e: Exception) {
                rebuildClient(prev)
                Result.failure(e)
            }
        }

    suspend fun loginAddressJwt(baseUrl: String, jwt: String, customAuth: String): Result<String> =
        withContext(Dispatchers.IO) {
            val candidate = SessionData(
                baseUrl = baseUrl.trim().trimEnd('/').ifBlank { SessionData.DEFAULT_BASE_URL },
                authMode = AuthMode.ADDRESS_JWT,
                addressJwt = jwt.trim(),
                customAuth = customAuth.trim()
            )
            val prev = cachedSession
            rebuildClient(candidate)
            try {
                val res = api.getAddressSettings()
                if (!res.isSuccessful) {
                    rebuildClient(prev)
                    return@withContext Result.failure(Exception(parseError(res, "邮箱凭据验证失败")))
                }
                val body = res.body()
                val address = body?.address.orEmpty()
                val refreshedJwt = body?.newAddressToken?.takeIf { it.isNotBlank() } ?: jwt.trim()
                rebuildClient(candidate.copy(addressJwt = refreshedJwt, currentAddress = address))
                Result.success(address)
            } catch (e: Exception) {
                rebuildClient(prev)
                Result.failure(e)
            }
        }

    fun logout() {
        sessionStore.clearAuth()
        cachedSession = sessionStore.loadSession()
    }

    suspend fun fetchOpenSettings(): Result<OpenSettingsResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val res = api.getOpenSettings()
            if (!res.isSuccessful || res.body() == null) {
                throw Exception(parseError(res, "获取站点配置失败"))
            }
            res.body()!!
        }
    }

    suspend fun refreshAddressSettingsIfNeeded(): Result<AddressSettingsResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val res = api.getAddressSettings()
            if (!res.isSuccessful || res.body() == null) {
                throw Exception(parseError(res, "获取邮箱配置失败"))
            }
            val body = res.body()!!
            if (!body.newAddressToken.isNullOrBlank()) {
                sessionStore.updateAddressJwt(body.newAddressToken)
                cachedSession = cachedSession.copy(addressJwt = body.newAddressToken)
            }
            val addr = body.address.orEmpty()
            if (addr.isNotBlank() && addr != cachedSession.currentAddress) {
                cachedSession = cachedSession.copy(currentAddress = addr)
                sessionStore.saveSession(cachedSession)
            }
            body
        }
    }

    suspend fun fetchAddresses(limit: Int = 20, offset: Int = 0, query: String? = null): Result<Pair<List<AddressItemDto>, Int>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val cleanQuery = query?.trim()?.takeIf { it.isNotBlank() }
                val res = api.getAdminAddresses(limit = limit, offset = offset, query = cleanQuery)
                if (!res.isSuccessful || res.body() == null) {
                    throw Exception(parseError(res, "加载邮箱列表失败"))
                }
                val body = res.body()!!
                body.results to body.count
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
                    throw Exception(parseError(res, "创建邮箱失败"))
                }
                res.body()!!
            }
        }

    suspend fun deleteAddress(addressId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val res = api.deleteAdminAddress(addressId)
            if (!res.isSuccessful) {
                throw Exception(parseError(res, "删除邮箱失败"))
            }
        }
    }

    suspend fun fetchAddressCredential(addressId: Long): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val res = api.getAddressCredential(addressId)
            if (!res.isSuccessful || res.body()?.jwt.isNullOrBlank()) {
                throw Exception(parseError(res, "获取邮箱凭据失败"))
            }
            res.body()!!.jwt!!
        }
    }

    suspend fun fetchMails(limit: Int = 20, offset: Int = 0, addressFilter: String? = null): Result<Pair<List<ParsedMail>, Int>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val res = when (cachedSession.authMode) {
                    AuthMode.ADMIN -> api.getAdminMails(
                        limit = limit,
                        offset = offset,
                        address = addressFilter?.trim()?.takeIf { it.isNotBlank() }
                    )
                    AuthMode.ADDRESS_JWT -> api.getAddressMails(limit = limit, offset = offset)
                }
                if (!res.isSuccessful || res.body() == null) {
                    throw Exception(parseError(res, "加载邮件列表失败"))
                }
                val body = res.body()!!
                val parsed = body.results.map { MimeMailParser.parse(it) }
                parsed to body.count
            }
        }

    suspend fun deleteMail(mailId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val res = when (cachedSession.authMode) {
                AuthMode.ADMIN -> api.deleteAdminMail(mailId)
                AuthMode.ADDRESS_JWT -> api.deleteAddressMail(mailId)
            }
            if (!res.isSuccessful) {
                throw Exception(parseError(res, "删除邮件失败"))
            }
        }
    }

    suspend fun updateMailReadStatus(mailId: Long, isUnread: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val res = api.updateMailReadStatus(mailId, ReadStatusRequest(isUnread = isUnread))
            if (!res.isSuccessful) {
                throw Exception(parseError(res, "更新已读状态失败"))
            }
        }
    }

    suspend fun sendMailReserved(
        request: SendMailRequest,
        fromAddress: String? = null,
        addressId: Long? = null
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val authHeader = if (cachedSession.authMode == AuthMode.ADMIN) {
                val targetId = addressId ?: run {
                    val addr = fromAddress?.trim().orEmpty()
                    if (addr.isBlank()) throw Exception("请先填写发件人邮箱")
                    val listRes = api.getAdminAddresses(limit = 20, offset = 0, query = addr)
                    if (!listRes.isSuccessful || listRes.body() == null) {
                        throw Exception(parseError(listRes, "查询发件邮箱失败"))
                    }
                    listRes.body()!!.results.firstOrNull { it.name.equals(addr, ignoreCase = true) }?.id
                        ?: throw Exception("未找到发件邮箱：$addr")
                }
                "Bearer ${fetchAddressCredential(targetId).getOrThrow().trim()}"
            } else {
                null
            }
            val res = api.sendMail(request, authHeader)
            if (!res.isSuccessful) {
                throw Exception(parseError(res, "发信失败"))
            }
        }
    }

    fun loadDraft(): LocalDraft = sessionStore.loadDraft()
    fun saveDraft(draft: LocalDraft) = sessionStore.saveDraft(draft)
    fun clearDraft() = sessionStore.clearDraft()
    fun loadStarredIds(): Set<Long> = sessionStore.loadStarredIds()
    fun saveStarredIds(ids: Set<Long>) = sessionStore.saveStarredIds(ids)
    fun loadSentMails(): List<LocalSentMail> = sessionStore.loadSentMails()
    fun addSentMail(item: LocalSentMail): List<LocalSentMail> = sessionStore.addSentMail(item)
    fun loadSavedAccounts(): List<SavedAccount> = sessionStore.loadSavedAccounts()
    fun upsertCurrentAccount(): List<SavedAccount> = sessionStore.upsertSavedAccount(cachedSession)
    fun removeSavedAccount(accountId: String): List<SavedAccount> = sessionStore.removeSavedAccount(accountId)
    fun switchToAccount(account: SavedAccount) = rebuildClient(account.toSession())

    private fun parseError(response: Response<*>, fallback: String): String {
        val err = runCatching { response.errorBody()?.string() }.getOrNull().orEmpty().trim()
        return if (err.isNotBlank()) {
            "$fallback (HTTP ${response.code()}): ${err.take(160)}"
        } else {
            "$fallback (HTTP ${response.code()})"
        }
    }
}
