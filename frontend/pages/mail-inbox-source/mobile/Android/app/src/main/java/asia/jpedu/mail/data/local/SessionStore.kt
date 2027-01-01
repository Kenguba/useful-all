package asia.jpedu.mail.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import asia.jpedu.mail.data.model.AddressItemDto
import asia.jpedu.mail.data.model.AddressSenderDto
import asia.jpedu.mail.data.model.AdminUserBoundAddressDto
import asia.jpedu.mail.data.model.AdminUserItemDto
import asia.jpedu.mail.data.model.AppPreferences
import asia.jpedu.mail.data.model.AuthMode
import asia.jpedu.mail.data.model.DefaultMailView
import asia.jpedu.mail.data.model.LocalDraft
import asia.jpedu.mail.data.model.ThemeMode
import asia.jpedu.mail.data.persistence.AdminUsersTailMerge
import asia.jpedu.mail.data.persistence.CacheEnvelope
import asia.jpedu.mail.data.persistence.KeyValueStore
import asia.jpedu.mail.data.persistence.PageCacheRepository
import asia.jpedu.mail.data.persistence.ReplaceMerge
import asia.jpedu.mail.data.persistence.SharedPrefsKeyValueStore
import asia.jpedu.mail.notification.ActiveNoticeRecord
import asia.jpedu.mail.patterns.gesture.DrawerSpec
import asia.jpedu.mail.patterns.gesture.OverlayConfig
import asia.jpedu.mail.patterns.gesture.FollowDrawerMode
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.security.MessageDigest

data class SessionData(
    val authMode: AuthMode = AuthMode.ADMIN,
    val baseUrl: String = DEFAULT_BASE_URL,
    val adminPassword: String = "",
    val addressJwt: String = "",
    val customAuth: String = "",
    val currentAddress: String = ""
) {
    val isLoggedIn: Boolean
        get() = when (authMode) {
            AuthMode.ADMIN -> adminPassword.isNotBlank()
            AuthMode.ADDRESS_JWT -> addressJwt.isNotBlank()
            AuthMode.USER -> false
        }

    companion object {
        const val DEFAULT_BASE_URL = "https://mail-api.jpedu.asia/"
    }
}

data class SavedAccount(
    val id: String,
    val authMode: AuthMode,
    val baseUrl: String,
    val adminPassword: String = "",
    val addressJwt: String = "",
    val customAuth: String = "",
    val currentAddress: String = "",
    val label: String = ""
) {
    fun toSession(): SessionData = SessionData(
        authMode = authMode,
        baseUrl = baseUrl,
        adminPassword = adminPassword,
        addressJwt = addressJwt,
        customAuth = customAuth,
        currentAddress = currentAddress
    )
}

data class LocalSentMail(
    val id: Long,
    val fromAddress: String,
    val toAddress: String,
    val subject: String,
    val body: String,
    val sentAtMillis: Long
)

data class MailListItemSnapshot(
    val id: Long = 0L,
    val address: String = "",
    val senderName: String = "",
    val senderEmail: String = "",
    val subject: String = "",
    val snippet: String = "",
    val createdAtRaw: String = "",
    val dateDisplay: String = "",
    val fullDateDisplay: String = "",
    val isUnread: Boolean = false,
    val mailState: Int = 0,
    val hasAttachment: Boolean = false,
    val attNames: List<String> = emptyList()
)

data class MailListSnapshot(
    val v: Int = 1,
    val savedAt: Long = 0L,
    val total: Int = 0,
    val hasMore: Boolean = false,
    val items: List<MailListItemSnapshot> = emptyList()
)

data class AdminUsersCache(val savedAt: Long = 0L, val total: Int = 0, val hasMore: Boolean = false, val items: List<AdminUserItemDto> = emptyList())

data class FcmAcct(val st: Int = 0, val t: String = "", val at: Long = 0L)
data class FcmMeta(val tok: String = "", val reg: Map<String, FcmAcct> = emptyMap(), val lo: Set<String> = emptySet(), val gms: Long = 0L, val ep: Map<String, Long> = emptyMap(), val fp: Map<String, String> = emptyMap(), val rSt: Int? = null, val rKey: String? = null, val rTok: String? = null, val rAt: Long? = null)
data class FcmUnreg(val k: String = "", val t: String = "", val s: SessionData = SessionData(), val at: Long = 0L, val n: Int = 0, val nx: Long = 0L)

class SessionStore(context: Context) {

    private val app = context.applicationContext
    private val gson = Gson()
    private val notifPrefs = app.getSharedPreferences(NOTIF_PREF_NAME, Context.MODE_PRIVATE)
    @Volatile private var enc = false
    val isPrefsEncrypted get() = run { prefs; enc }

    // 凭据继续严格隔离在 EncryptedSharedPreferences，绝不进入设置导出链路。
    private val prefs: SharedPreferences by lazy {
        runCatching {
            val mk = MasterKey.Builder(app).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
            EncryptedSharedPreferences.create(app, PREF_NAME, mk, EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV, EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM).also { enc = true }
        }.getOrElse { enc = false; app.getSharedPreferences(PREF_NAME_FALLBACK, Context.MODE_PRIVATE) }
    }

    // 统一底层存储引擎：一套 KeyValueStore 按 settings.* 与 cache.<acct>.* 命名空间分离；构造与 init 零写盘。
    private val kvStore: KeyValueStore = SharedPrefsKeyValueStore { prefs }
    private val jmSettings = JmSettingsStore(app, kvStore)

    // 策略二：5 类页面数据缓存统一接入 PageCacheRepository<T> + MergeStrategy<T>
    private val mailCacheRepo = PageCacheRepository<List<MailListItemSnapshot>>(
        store = kvStore,
        gson = gson,
        envelopeType = object : TypeToken<CacheEnvelope<List<MailListItemSnapshot>>>() {}.type,
        pageKey = "mail",
        mergeStrategy = ReplaceMerge(),
        schemaVersion = MAIL_SNAPSHOT_VERSION,
        maxBuckets = MAX_SNAPSHOT_BUCKETS,
        bucketed = true
    )
    private val adminUsersRepo by lazy { PageCacheRepository<List<AdminUserItemDto>>(
        store = kvStore,
        gson = gson,
        envelopeType = object : TypeToken<CacheEnvelope<List<AdminUserItemDto>>>() {}.type,
        pageKey = "admin_users",
        mergeStrategy = AdminUsersTailMerge
    ) }
    private val adminUserAddrsRepo by lazy { PageCacheRepository<List<AdminUserBoundAddressDto>>(
        store = kvStore,
        gson = gson,
        envelopeType = object : TypeToken<CacheEnvelope<List<AdminUserBoundAddressDto>>>() {}.type,
        pageKey = "admin_user_addrs",
        mergeStrategy = ReplaceMerge(),
        bucketed = true
    ) }
    private val addressBookRepo by lazy { PageCacheRepository<List<AddressItemDto>>(
        store = kvStore,
        gson = gson,
        envelopeType = object : TypeToken<CacheEnvelope<List<AddressItemDto>>>() {}.type,
        pageKey = "addr_book",
        mergeStrategy = ReplaceMerge()
    ) }
    private val senderBalancesRepo by lazy { PageCacheRepository<List<AddressSenderDto>>(
        store = kvStore,
        gson = gson,
        envelopeType = object : TypeToken<CacheEnvelope<List<AddressSenderDto>>>() {}.type,
        pageKey = "sender_balances",
        mergeStrategy = ReplaceMerge()
    ) }

    fun loadSession(): SessionData {
        val modeName = prefs.getString(KEY_AUTH_MODE, AuthMode.ADMIN.name)
        val authMode = runCatching { AuthMode.valueOf(modeName ?: AuthMode.ADMIN.name) }
            .getOrDefault(AuthMode.ADMIN)
        return SessionData(
            authMode = authMode,
            baseUrl = normalizeBaseUrl(prefs.getString(KEY_BASE_URL, SessionData.DEFAULT_BASE_URL)),
            adminPassword = prefs.getString(KEY_ADMIN_PASSWORD, "") ?: "",
            addressJwt = prefs.getString(KEY_ADDRESS_JWT, "") ?: "",
            customAuth = prefs.getString(KEY_CUSTOM_AUTH, "") ?: "",
            currentAddress = prefs.getString(KEY_CURRENT_ADDRESS, "") ?: ""
        )
    }

    fun saveSession(session: SessionData) {
        prefs.edit()
            .putString(KEY_AUTH_MODE, session.authMode.name)
            .putString(KEY_BASE_URL, normalizeBaseUrl(session.baseUrl))
            .putString(KEY_ADMIN_PASSWORD, session.adminPassword)
            .putString(KEY_ADDRESS_JWT, session.addressJwt)
            .putString(KEY_CUSTOM_AUTH, session.customAuth)
            .putString(KEY_CURRENT_ADDRESS, session.currentAddress)
            .apply()
    }

    fun clearCredentials() {
        val cur = loadSession()
        val ed = prefs.edit()
            .remove(KEY_ADMIN_PASSWORD)
            .remove(KEY_ADDRESS_JWT)
            .remove(KEY_CURRENT_ADDRESS)
            .remove(LEGACY_CLOUD_BACKUP_TOKEN)
        if (cur.isLoggedIn && hasCanonicalAccountKey(cur)) {
            val h = backupAcctHash(accountKey(cur))
            ed.remove(KEY_CLOUD_BACKUP_TOK_PREFIX + h).remove(KEY_CLOUD_BACKUP_EXP_PREFIX + h)
        }
        ed.apply()
    }

    private fun <T> kvLoad(key: String, type: java.lang.reflect.Type, def: T): T =
        runCatching { gson.fromJson<T>(kvStore.getString(key), type) }.getOrNull() ?: def

    private fun kvSave(key: String, v: Any?) {
        if (v == null) kvStore.remove(key) else kvStore.putString(key, gson.toJson(v))
    }

    fun loadDraft(): LocalDraft {
        kvLoad(KEY_DRAFT_JSON, LocalDraft::class.java, null as LocalDraft?)?.let { return it }
        val legacy = LocalDraft(
            fromAddress = prefs.getString(KEY_DRAFT_FROM, "") ?: "",
            fromName = prefs.getString(KEY_DRAFT_FROM_NAME, "") ?: "",
            toAddress = prefs.getString(KEY_DRAFT_TO, "") ?: "",
            toName = prefs.getString(KEY_DRAFT_TO_NAME, "") ?: "",
            subject = prefs.getString(KEY_DRAFT_SUBJECT, "") ?: "",
            body = prefs.getString(KEY_DRAFT_BODY, "") ?: "",
            isHtml = prefs.getBoolean(KEY_DRAFT_IS_HTML, false),
            updatedAtMillis = prefs.getLong(KEY_DRAFT_UPDATED, 0L)
        )
        if (legacy.updatedAtMillis > 0L) kvSave(KEY_DRAFT_JSON, legacy)
        return legacy
    }

    fun saveDraft(draft: LocalDraft) =
        kvSave(KEY_DRAFT_JSON, draft.copy(updatedAtMillis = System.currentTimeMillis()))

    fun clearDraft() {
        prefs.edit().apply { remove(KEY_DRAFT_JSON); DRAFT_KEYS.forEach { remove(it) } }.apply()
    }

    fun defaultAccountNotifEnabled() = jmSettings.getBoolean("notifications.defaultEnabled", true)

    fun loadPreferences(): AppPreferences {
        val tm = jmSettings.getString("ui.themeMode", ThemeMode.SYSTEM.name)
        val dv = jmSettings.getString("ui.defaultMailView", DefaultMailView.HTML.name)
        val ps = jmSettings.getInt("ui.pageSize", 20).coerceIn(10, 50)
        return AppPreferences(
            runCatching { ThemeMode.valueOf(tm) }.getOrDefault(ThemeMode.SYSTEM),
            runCatching { DefaultMailView.valueOf(dv) }.getOrDefault(DefaultMailView.HTML),
            ps
        )
    }

    fun savePreferences(p: AppPreferences) {
        jmSettings.applyBatch(
            mapOf(
                "ui.themeMode" to p.themeMode.name,
                "ui.defaultMailView" to p.defaultMailView.name,
                "ui.pageSize" to p.pageSize.coerceIn(10, 50)
            )
        )
    }

    // 设置导入导出与自适应增量备忘录撤销（与 settings.* 同一持久化源）
    fun exportSettingsJson(): String = jmSettings.exportJson()
    fun previewSettingsImport(payload: String) = jmSettings.previewImport(payload)
    fun importSettingsJson(payload: String): Result<Unit> = jmSettings.importJson(payload)
    fun undoSettings(): Boolean = jmSettings.undo()

    fun loadCloudBackupUrl(): String {
        val raw = jmSettings.getString("backup.cloudBackupUrl", asia.jpedu.mail.data.remote.CloudBackupClient.DEFAULT_BASE_URL).trim()
        if (raw.isEmpty()) return asia.jpedu.mail.data.remote.CloudBackupClient.DEFAULT_BASE_URL
        return asia.jpedu.mail.data.remote.CloudBackupClient.validateBaseUrl(raw).getOrDefault(raw)
    }

    fun saveCloudBackupUrl(url: String?) {
        val clean = url?.trim()?.trimEnd('/').orEmpty()
        val target = clean.ifEmpty { asia.jpedu.mail.data.remote.CloudBackupClient.DEFAULT_BASE_URL }
        jmSettings.put("backup.cloudBackupUrl", target)
    }

    private fun backupAcctHash(accountKey: String): String =
        MessageDigest.getInstance("SHA-256").digest(accountKey.trim().toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }.take(32)

    fun loadCloudBackupToken(accountKey: String): String {
        if (accountKey.isBlank()) return ""
        val h = backupAcctHash(accountKey)
        val tok = prefs.getString(KEY_CLOUD_BACKUP_TOK_PREFIX + h, "")?.trim().orEmpty()
        if (tok.isEmpty()) return ""
        val exp = prefs.getLong(KEY_CLOUD_BACKUP_EXP_PREFIX + h, 0L)
        if (exp > 0L && System.currentTimeMillis() >= exp - 30_000L) return ""
        return tok
    }

    fun loadCloudBackupTokenExpiry(accountKey: String): Long {
        if (accountKey.isBlank()) return 0L
        return prefs.getLong(KEY_CLOUD_BACKUP_EXP_PREFIX + backupAcctHash(accountKey), 0L)
    }

    fun saveCloudBackupToken(accountKey: String, token: String?, expiresAtMs: Long) {
        if (accountKey.isBlank()) return
        val h = backupAcctHash(accountKey)
        val clean = token?.trim().orEmpty()
        prefs.edit().apply {
            remove(LEGACY_CLOUD_BACKUP_TOKEN)
            if (clean.isEmpty()) {
                remove(KEY_CLOUD_BACKUP_TOK_PREFIX + h)
                remove(KEY_CLOUD_BACKUP_EXP_PREFIX + h)
            } else {
                putString(KEY_CLOUD_BACKUP_TOK_PREFIX + h, clean)
                putLong(KEY_CLOUD_BACKUP_EXP_PREFIX + h, expiresAtMs)
            }
        }.apply()
    }

    fun clearCloudBackupToken(accountKey: String) {
        if (accountKey.isBlank()) return
        val h = backupAcctHash(accountKey)
        prefs.edit()
            .remove(LEGACY_CLOUD_BACKUP_TOKEN)
            .remove(KEY_CLOUD_BACKUP_TOK_PREFIX + h)
            .remove(KEY_CLOUD_BACKUP_EXP_PREFIX + h)
            .apply()
    }

    fun loadStarredIds(): Set<Long> {
        val raw = prefs.getString(KEY_STARRED_IDS, "") ?: ""
        if (raw.isBlank()) return emptySet()
        return raw.split(",").mapNotNull { it.trim().toLongOrNull() }.toSet()
    }

    fun saveStarredIds(ids: Set<Long>) {
        prefs.edit().putString(KEY_STARRED_IDS, ids.joinToString(",")).apply()
    }

    private fun sentKey() = loadSession().let { if (it.isLoggedIn && hasCanonicalAccountKey(it)) "$KEY_SENT_MAILS|${accountKey(it)}" else "" }
    fun loadSentMails(): List<LocalSentMail> = sentKey().let { if (it.isEmpty()) emptyList() else kvLoad(it, object : TypeToken<List<LocalSentMail>>() {}.type, emptyList()) }
    fun addSentMail(item: LocalSentMail): List<LocalSentMail> = sentKey().let { k -> if (k.isEmpty()) emptyList() else (listOf(item) + loadSentMails()).take(100).also { kvSave(k, it) } }

    private fun isProtectedMailBucket(key: String) = key.isEmpty() || (key.startsWith("s:") && key.endsWith(":"))

    private fun CacheEnvelope<List<MailListItemSnapshot>>.toMailSnapshot() =
        MailListSnapshot(v = v, savedAt = savedAt, total = total, hasMore = hasMore, items = data)

    fun saveMailListSnapshot(a: String, b: String, s: MailListSnapshot, prune: Boolean = true) {
        mailCacheRepo.save(a, s.items, s.total, s.hasMore, subKey = b, prune = prune, keepPredicate = ::isProtectedMailBucket)
    }

    fun pruneMailListSnapshots(a: String) = mailCacheRepo.pruneBuckets(a, ::isProtectedMailBucket)

    fun loadMailListSnapshot(a: String, b: String): MailListSnapshot? =
        mailCacheRepo.load(a, subKey = b, legacyReader = {
            kvLoad<MailListSnapshot?>("$KEY_MAILCACHE$a|$b", MailListSnapshot::class.java, null)?.takeIf { (it.items as Any?) != null }?.let {
                CacheEnvelope(it.v, it.savedAt, it.total, it.hasMore, it.items)
            }
        })?.toMailSnapshot()

    fun loadMailListSnapshots(accountKey: String): Map<String, MailListSnapshot> {
        if (accountKey.isBlank()) return emptyMap()
        val out = LinkedHashMap<String, MailListSnapshot>()
        mailCacheRepo.loadAllBuckets(accountKey).forEach { (k, env) -> out[k] = env.toMailSnapshot() }
        // 兼容老版本 mailcache|<acct>| 前缀条目，首读无损承接
        val legacyPrefix = "$KEY_MAILCACHE$accountKey|"
        for (k in kvStore.keysByPrefix(legacyPrefix)) {
            val bucket = k.removePrefix(legacyPrefix)
            if (bucket in out) continue
            loadMailListSnapshot(accountKey, bucket)?.let { out[bucket] = it }
        }
        return out
    }

    fun removeMailListSnapshot(accountKey: String, bucketKey: String) {
        mailCacheRepo.remove(accountKey, bucketKey)
        if (accountKey.isNotBlank()) kvStore.remove("$KEY_MAILCACHE$accountKey|$bucketKey")
    }

    // 登出/删号一键清空该账号全部 5 类页面缓存（cache.<acct>.* + 老键），不碰其他账号与 settings.*
    fun clearMailListSnapshots(accountKey: String) {
        if (accountKey.isBlank()) return
        PageCacheRepository.clearAccount(kvStore, accountKey)
        kvStore.removeByPrefix("$KEY_MAILCACHE$accountKey|")
        kvStore.remove("$KEY_ADMINUSERS$accountKey")
        kvStore.remove("$KEY_ADDRBOOK$accountKey")
    }

    fun saveAdminUsersCache(a: String, c: AdminUsersCache) =
        adminUsersRepo.save(a, c.items, c.total, c.hasMore)

    fun loadAdminUsersCache(a: String): AdminUsersCache? =
        adminUsersRepo.load(a, legacyReader = {
            kvLoad<AdminUsersCache?>("$KEY_ADMINUSERS$a", AdminUsersCache::class.java, null)?.takeIf { (it.items as Any?) != null }?.let {
                CacheEnvelope(1, it.savedAt, it.total, it.hasMore, it.items)
            }
        })?.let { AdminUsersCache(it.savedAt, it.total, it.hasMore, it.data) }

    fun saveAdminUserBoundAddresses(accountKey: String, userId: Long, items: List<AdminUserBoundAddressDto>) =
        adminUserAddrsRepo.save(accountKey, items, total = items.size, subKey = userId.toString())

    fun loadAdminUserBoundAddresses(accountKey: String, userId: Long): List<AdminUserBoundAddressDto>? =
        adminUserAddrsRepo.load(accountKey, subKey = userId.toString())?.data

    fun removeAdminUserBoundAddresses(accountKey: String, userId: Long) =
        adminUserAddrsRepo.remove(accountKey, subKey = userId.toString())

    fun saveAddressBook(accountKey: String, items: List<AddressItemDto>, total: Int = items.size, hasMore: Boolean = false) =
        addressBookRepo.save(accountKey, items, total = total, hasMore = hasMore)

    fun loadAddressBook(accountKey: String): CacheEnvelope<List<AddressItemDto>>? =
        addressBookRepo.load(accountKey, legacyReader = {
            val legacy = kvLoad<List<AddressItemDto>>("$KEY_ADDRBOOK$accountKey", object : TypeToken<List<AddressItemDto>>() {}.type, emptyList())
            if (legacy.isEmpty()) null else CacheEnvelope(1, System.currentTimeMillis(), legacy.size, false, legacy)
        })

    fun saveSenderBalances(accountKey: String, items: List<AddressSenderDto>) =
        senderBalancesRepo.save(accountKey, items, total = items.size)

    fun loadSenderBalances(accountKey: String): List<AddressSenderDto>? =
        senderBalancesRepo.load(accountKey)?.data

    fun loadSavedAccounts(): List<SavedAccount> =
        kvLoad(KEY_SAVED_ACCOUNTS, object : TypeToken<List<SavedAccount>>() {}.type, emptyList())

    fun upsertSavedAccount(session: SessionData, onEvicted: ((List<SavedAccount>) -> Unit)? = null): List<SavedAccount> {
        if (!session.isLoggedIn) return loadSavedAccounts()
        val id = accountKey(session)
        if (hasCanonicalAccountKey(session)) setLo(id, false)
        val label = when (session.authMode) {
            AuthMode.ADMIN -> "管理员 (${session.baseUrl.removePrefix("https://").removePrefix("http://").trimEnd('/')})"
            AuthMode.ADDRESS_JWT -> session.currentAddress.ifBlank { "单邮箱凭据" }
            AuthMode.USER -> session.currentAddress.ifBlank { "用户账号" }
        }
        val entry = SavedAccount(
            id = id,
            authMode = session.authMode,
            baseUrl = normalizeBaseUrl(session.baseUrl),
            adminPassword = session.adminPassword,
            addressJwt = session.addressJwt,
            customAuth = session.customAuth,
            currentAddress = session.currentAddress,
            label = label
        )
        val all = listOf(entry) + loadSavedAccounts().filterNot { it.id == id }
        val updated = all.take(12)
        kvSave(KEY_SAVED_ACCOUNTS, updated)
        if (all.size > 12) onEvicted?.invoke(all.drop(12))
        return updated
    }

    fun removeSavedAccount(accountId: String): List<SavedAccount> {
        val all = loadSavedAccounts()
        all.filter { it.id == accountId }.forEach { clearCloudBackupToken(accountKey(it.toSession())) }
        val updated = all.filterNot { it.id == accountId }
        kvSave(KEY_SAVED_ACCOUNTS, updated)
        return updated
    }

    fun isNotifPermissionPrompted(): Boolean = notifPrefs.getBoolean(KEY_NOTIF_PROMPTED, false)
    fun setNotifPermissionPrompted(v: Boolean) { notifPrefs.edit().putBoolean(KEY_NOTIF_PROMPTED, v).apply() }
    fun getMailWatermark(key: String): Long = notifPrefs.getLong(KEY_WM + key, -1L)
    fun setMailWatermark(key: String, id: Long) { notifPrefs.edit().putLong(KEY_WM + key, id).apply() }
    fun clearMailWatermark(key: String) { notifPrefs.edit().remove(KEY_WM + key).apply() }

    fun loadActiveNotices(key: String): List<ActiveNoticeRecord> = notifPrefs.getString(KEY_ACTIVE + key, null)?.let {
        runCatching { gson.fromJson<List<ActiveNoticeRecord>>(it, object : TypeToken<List<ActiveNoticeRecord>>() {}.type) }.getOrNull()
    } ?: emptyList()

    fun saveActiveNotices(key: String, r: List<ActiveNoticeRecord>) {
        notifPrefs.edit().apply { if (r.isEmpty()) remove(KEY_ACTIVE + key) else putString(KEY_ACTIVE + key, gson.toJson(r)) }.commit()
    }
    private fun mSuf(k: String) = when (k) { "overlay" -> "Overlay"; "push" -> "Push"; else -> "FullPage" }
    fun isAccountNotifEnabled(k: String) = jmSettings.getBooleanEntry("notifications", "account_$k") ?: defaultAccountNotifEnabled()
    fun setAccountNotifEnabled(k: String, v: Boolean) { jmSettings.putEntry("notifications", "account_$k", v) }
    fun clearAccountNotifPref(k: String) { jmSettings.putEntry("notifications", "account_$k", null) }
    fun predictiveBack() = jmSettings.getBoolean("ui.predictiveBack", true)
    fun isAccountsExpanded() = jmSettings.getBoolean("ui.accountsPanelExpanded", false)
    fun setAccountsExpanded(v: Boolean) { jmSettings.put("ui.accountsPanelExpanded", v) }
    fun edgePercent() = jmSettings.getInt("drawer.edgeTouchRatioPercent", 30).coerceIn(0, 100)
    fun setEdgePercent(v: Int) { jmSettings.put("drawer.edgeTouchRatioPercent", v.coerceIn(0, 100)) }
    fun edgePercent(pageKey: String): Int? = jmSettings.getIntOrNull("drawer.edgeTouchPageRatioOverrides_" + pageKey)?.coerceIn(0, 100)
    fun setEdgePercent(pageKey: String, v: Int) { jmSettings.put("drawer.edgeTouchPageRatioOverrides_" + pageKey, v.coerceIn(0, 100)) }
    fun clearEdgePercent(pageKey: String) { jmSettings.remove("drawer.edgeTouchPageRatioOverrides_" + pageKey) }
    fun pageRatios(): Map<String, Int> = SL_PAGES.mapNotNull { k -> edgePercent(k)?.let { v -> k to v } }.toMap()
    fun drawerMode() = FollowDrawerMode.fromKey(jmSettings.getString("drawer.navigationDrawerMode", FollowDrawerMode.FullPage.key)).key
    fun setDrawerMode(v: String) { jmSettings.put("drawer.navigationDrawerMode", FollowDrawerMode.fromKey(v).key) }
    fun drawerRatio(modeKey: String): Int {
        val m = FollowDrawerMode.fromKey(modeKey)
        val v = jmSettings.getInt("drawer.navigationDrawerRatio" + mSuf(m.key), m.defaultRatio)
        return if (v == 0) m.defaultRatio else v.coerceIn(1, 100)
    }
    fun setDrawerRatio(modeKey: String, v: Int) { jmSettings.put("drawer.navigationDrawerRatio" + mSuf(FollowDrawerMode.fromKey(modeKey).key), v.coerceIn(1, 100)) }
    fun drawerConfig(modeKey: String): OverlayConfig {
        val k = FollowDrawerMode.fromKey(modeKey).key; val ov = k == FollowDrawerMode.Overlay.key; val sf = mSuf(k)
        val def = if (ov) DrawerSpec.preset(jmSettings.getString("drawer.overlayPreset", DrawerSpec.P_SHALLOW)) else DrawerSpec.PLAIN
        val s = DrawerSpec.clampScale(jmSettings.getDouble(if (ov) "drawer.overlaySinkScale" else "drawer.drawerScale$sf", def.overlayScale.toDouble()).toFloat(), def.overlayScale)
        val m = DrawerSpec.clampMask(jmSettings.getDouble(if (ov) "drawer.overlayMaskAlpha" else "drawer.drawerMask$sf", def.overlayMask.toDouble()).toFloat(), def.overlayMask)
        return OverlayConfig(def.overlayPreset, s, m)
    }
    fun saveDrawerConfig(modeKey: String, scale: Float, mask: Float, preset: String? = null): OverlayConfig {
        val k = FollowDrawerMode.fromKey(modeKey).key; val ov = k == FollowDrawerMode.Overlay.key; val sf = mSuf(k)
        val def = if (ov) DrawerSpec.preset(preset ?: jmSettings.getString("drawer.overlayPreset", DrawerSpec.P_SHALLOW)) else DrawerSpec.PLAIN
        val s = DrawerSpec.clampScale(scale, def.overlayScale); val m = DrawerSpec.clampMask(mask, def.overlayMask)
        jmSettings.applyBatch(if (ov) mapOf("drawer.overlayPreset" to def.overlayPreset, "drawer.overlaySinkScale" to s.toDouble(), "drawer.overlayMaskAlpha" to m.toDouble()) else mapOf("drawer.drawerScale$sf" to s.toDouble(), "drawer.drawerMask$sf" to m.toDouble()))
        return OverlayConfig(def.overlayPreset, s, m)
    }
    fun edgeSensitivity(): Int = jmSettings.getInt("drawer.edgeTouchSensitivity", 100).coerceIn(0, 100)
    fun setEdgeSensitivity(v: Int) { jmSettings.put("drawer.edgeTouchSensitivity", v.coerceIn(0, 100)) }
    fun edgeDamping(): Float = DrawerSpec.clampZeta(jmSettings.getDouble("drawer.edgeTouchDampingRatio", 0.88).toFloat())
    fun setEdgeDamping(v: Float) { jmSettings.put("drawer.edgeTouchDampingRatio", DrawerSpec.clampZeta(v).toDouble()) }
    fun edgeStiffness(): Float = DrawerSpec.clampOmega(jmSettings.getDouble("drawer.edgeTouchStiffness", 14.0).toFloat())
    fun setEdgeStiffness(v: Float) { jmSettings.put("drawer.edgeTouchStiffness", DrawerSpec.clampOmega(v).toDouble()) }
    fun setLo(k: String, o: Boolean) { if (k.isNotBlank()) updMeta { if (o == (k in it.lo)) it else it.copy(lo = if (o) it.lo + k else it.lo - k) } }
    fun updMeta(f: (FcmMeta) -> FcmMeta): FcmMeta = synchronized(ML) { f(fcmMeta()).also { notifPrefs.edit().putString("fcm_m", gson.toJson(it)).commit() } }
    fun activeSessions(): LinkedHashMap<String, SessionData> = LinkedHashMap<String, SessionData>().apply {
      val lo = fcmMeta().lo
      (listOf(loadSession()) + loadSavedAccounts().map(SavedAccount::toSession)).forEachIndexed { i, s -> if (s.isLoggedIn && hasCanonicalAccountKey(s)) { val k = accountKey(s); if ((i == 0 || k !in lo) && k !in this) put(k, s.copy(baseUrl = normalizeBaseUrl(s.baseUrl))) } }
    }
    private fun ts(x: Any?) = (x as? String)?.trim()?.takeIf(String::isNotEmpty)
    private fun <V : Any> cm(r: Any?, fv: (Any?) -> V?) = (r as? Map<*, *>)?.entries?.mapNotNull { (k, v) -> ts(k)?.let { s -> fv(v)?.let { s to it } } }?.toMap().orEmpty()
    fun fcmMeta(): FcmMeta = runCatching { gson.fromJson(notifPrefs.getString("fcm_m", null), FcmMeta::class.java)?.let { m ->
      val reg = cm(m.reg) { v -> (v as? FcmAcct)?.takeIf { a -> a.st != 0 }?.let { a -> ts(a.t)?.let { tk -> FcmAcct(a.st, tk, a.at) } } }.ifEmpty { val s = m.rSt ?: 0; val k = ts(m.rKey); val t = ts(m.rTok); if (s != 0 && k != null && t != null) mapOf(k to FcmAcct(s, t, m.rAt ?: 0L)) else emptyMap() }
      FcmMeta((m.tok as? String).orEmpty(), reg, (m.lo as? Set<*>)?.mapNotNull(::ts)?.toSet().orEmpty(), m.gms, cm(m.ep) { (it as? Number)?.toLong() }, cm(m.fp, ::ts))
    } }.getOrNull() ?: FcmMeta()
    fun fcmPend(): List<FcmUnreg> = if (!isPrefsEncrypted) emptyList() else runCatching { gson.fromJson(prefs.getString("fcm_u", null), Array<FcmUnreg?>::class.java)?.filterNotNull()?.filter { runCatching { it.k.isNotBlank() && it.t.isNotBlank() && it.s.isLoggedIn }.getOrDefault(false) } }.getOrNull().orEmpty()
    fun putFcmPend(l: List<FcmUnreg>) { if (isPrefsEncrypted) prefs.edit().apply { if (l.isEmpty()) remove("fcm_u") else putString("fcm_u", gson.toJson(l)) }.commit() }

    companion object {
        private const val PREF_NAME = "jmail_secure_prefs"
        private const val PREF_NAME_FALLBACK = "jmail_fallback_prefs"
        private const val NOTIF_PREF_NAME = "jmail_notif_state"
        private const val KEY_NOTIF_PROMPTED = "notif_perm_prompted"
        const val SL_ALL_MAIL = "all_mail"
        const val SL_STARRED = "starred"
        const val SL_SENT = "sent"
        const val SL_SPAM = "spam"
        const val SL_TRASH = "trash"
        const val SL_UNKNOWN_MAILS = "unknown_mails"
        const val SL_MAILBOXES = "mailboxes"
        val SL_PAGES = listOf(SL_ALL_MAIL, SL_STARRED, SL_SENT, SL_SPAM, SL_TRASH, SL_UNKNOWN_MAILS, SL_MAILBOXES)
        private const val KEY_WM = "wm|"
        private const val KEY_ACTIVE = "active|"
        private val ML = Any()

        fun hasCanonicalAccountKey(s: SessionData): Boolean =
            s.authMode == AuthMode.ADMIN || s.currentAddress.trim().isNotEmpty()

        fun accountKey(s: SessionData): String {
            val host = normalizeBaseUrl(s.baseUrl)
            return if (s.authMode == AuthMode.ADMIN) "ADMIN|$host"
            else "JWT|$host|${s.currentAddress.trim().lowercase().ifBlank { s.addressJwt.trim().takeLast(16) }}"
        }
        private const val KEY_AUTH_MODE = "auth_mode"
        private const val KEY_BASE_URL = "base_url"
        private const val KEY_ADMIN_PASSWORD = "admin_password"
        private const val KEY_ADDRESS_JWT = "address_jwt"
        private const val KEY_CUSTOM_AUTH = "custom_auth"
        private const val LEGACY_CLOUD_BACKUP_TOKEN = "cloud_backup_token"
        private const val KEY_CLOUD_BACKUP_TOK_PREFIX = "cloud_backup_tok|"
        private const val KEY_CLOUD_BACKUP_EXP_PREFIX = "cloud_backup_exp|"
        private const val KEY_CURRENT_ADDRESS = "current_address"
        private const val KEY_DRAFT_FROM = "draft_from"
        private const val KEY_DRAFT_FROM_NAME = "draft_from_name"
        private const val KEY_DRAFT_TO = "draft_to"
        private const val KEY_DRAFT_TO_NAME = "draft_to_name"
        private const val KEY_DRAFT_SUBJECT = "draft_subject"
        private const val KEY_DRAFT_BODY = "draft_body"
        private const val KEY_DRAFT_IS_HTML = "draft_is_html"
        private const val KEY_DRAFT_UPDATED = "draft_updated"
        private const val KEY_DRAFT_JSON = "draft_json"
        private val DRAFT_KEYS = listOf(KEY_DRAFT_FROM, KEY_DRAFT_FROM_NAME, KEY_DRAFT_TO, KEY_DRAFT_TO_NAME, KEY_DRAFT_SUBJECT, KEY_DRAFT_BODY, KEY_DRAFT_IS_HTML, KEY_DRAFT_UPDATED)
        private const val KEY_STARRED_IDS = "starred_mail_ids"
        private const val KEY_SENT_MAILS = "local_sent_mails"
        private const val KEY_MAILCACHE = "mailcache|"
        private const val KEY_ADDRBOOK = "addrbook|"
        private const val KEY_ADMINUSERS = "adminusers|"
        internal const val MAIL_SNAPSHOT_VERSION = 1
        private const val MAX_SNAPSHOT_BUCKETS = 16
        private const val KEY_SAVED_ACCOUNTS = "saved_accounts"

        fun normalizeBaseUrl(raw: String?): String {
            val cleaned = (raw ?: SessionData.DEFAULT_BASE_URL).trim().ifBlank {
                SessionData.DEFAULT_BASE_URL
            }
            val withScheme = if (cleaned.startsWith("http://") || cleaned.startsWith("https://")) {
                cleaned
            } else {
                "https://$cleaned"
            }
            return if (withScheme.endsWith("/")) withScheme else "$withScheme/"
        }
    }
}
