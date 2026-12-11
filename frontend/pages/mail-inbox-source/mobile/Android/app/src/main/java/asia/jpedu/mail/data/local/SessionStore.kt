package asia.jpedu.mail.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import asia.jpedu.mail.data.model.AddressItemDto
import asia.jpedu.mail.data.model.AdminUserItemDto
import asia.jpedu.mail.data.model.AppPreferences
import asia.jpedu.mail.data.model.AuthMode
import asia.jpedu.mail.data.model.DefaultMailView
import asia.jpedu.mail.data.model.LocalDraft
import asia.jpedu.mail.data.model.ThemeMode
import asia.jpedu.mail.notification.ActiveNoticeRecord
import asia.jpedu.mail.ui.components.DrawerSpec
import asia.jpedu.mail.ui.components.FollowDrawerMode
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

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
    private val jmSettings = JmSettingsStore(app)
    @Volatile private var enc = false
    val isPrefsEncrypted get() = run { prefs; enc }

    private val prefs: SharedPreferences by lazy {
        runCatching {
            val mk = MasterKey.Builder(app).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
            EncryptedSharedPreferences.create(app, PREF_NAME, mk, EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV, EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM).also { enc = true }
        }.getOrElse { enc = false; app.getSharedPreferences(PREF_NAME_FALLBACK, Context.MODE_PRIVATE) }
    }

    init {
        // 一次性迁移:旧 SharedPreferences 的 UI 参数(模式/比例/分界线/账号面板展开)搬进 jm_settings,迁完以 jm_settings 为准;旧键原样保留作冷备,凭据与业务数据不迁
        if (!jmSettings.has("ui.drawerMode")) {
            notifPrefs.getString(KEY_DM, null)?.let { jmSettings.put("ui.drawerMode", it) }
            for (m in listOf("full_page", "overlay", "push")) {
                if (notifPrefs.contains(m + "_ratio")) jmSettings.put("ui.drawerRatios." + m, notifPrefs.getInt(m + "_ratio", FollowDrawerMode.fromKey(m).defaultRatio))
            }
            if (notifPrefs.contains(KEY_SL)) jmSettings.put("ui.swipeLinePercent", notifPrefs.getInt(KEY_SL, 30))
            if (notifPrefs.contains(KEY_AE)) jmSettings.put("ui.accountsPanelExpanded", notifPrefs.getBoolean(KEY_AE, false))
            for ((k, v) in notifPrefs.all) {
                if (k.startsWith(KEY_SL + "|") && v is Int) jmSettings.put("pages.swipeLinePercents." + k.substring(KEY_SL.length + 1), v)
            }
        }
    }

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
        prefs.edit()
            .remove(KEY_ADMIN_PASSWORD)
            .remove(KEY_ADDRESS_JWT)
            .remove(KEY_CURRENT_ADDRESS)
            .apply()
    }

    fun loadDraft(): LocalDraft {
        jLoad(KEY_DRAFT_JSON, LocalDraft::class.java, null as LocalDraft?)?.let { return it }
        // 旧版分键草稿:读出后迁入 JSON 单键(旧键留待 clearDraft 一并清),不丢草稿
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
        if (legacy.updatedAtMillis > 0L) jSave(KEY_DRAFT_JSON, legacy)
        return legacy
    }

    fun saveDraft(draft: LocalDraft) =
        jSave(KEY_DRAFT_JSON, draft.copy(updatedAtMillis = System.currentTimeMillis()))

    fun clearDraft() {
        prefs.edit().apply { remove(KEY_DRAFT_JSON); DRAFT_KEYS.forEach { remove(it) } }.apply()
    }

    fun defaultAccountNotifEnabled() = prefs.getBoolean(KEY_PREF_NOTIF_ENABLED, true)

    fun loadPreferences(): AppPreferences {
        val mig = jmSettings.getBoolean("ui.prefsMigrated", false)
        val tm = if (mig) jmSettings.getString("ui.themeMode", "") else prefs.getString(KEY_PREF_THEME, null) ?: ""
        val dv = if (mig) jmSettings.getString("ui.defaultMailView", "") else prefs.getString(KEY_PREF_DEFAULT_VIEW, null) ?: ""
        val ps = (if (mig) jmSettings.getInt("ui.pageSize", 20) else prefs.getInt(KEY_PREF_PAGE_SIZE, 20)).coerceIn(10, 50)
        return AppPreferences(
            runCatching { ThemeMode.valueOf(tm) }.getOrDefault(ThemeMode.SYSTEM),
            runCatching { DefaultMailView.valueOf(dv) }.getOrDefault(DefaultMailView.HTML),
            ps
        ).also { if (!mig) savePreferences(it) }
    }

    fun savePreferences(p: AppPreferences) {
        jmSettings.put("ui.themeMode", p.themeMode.name)
        jmSettings.put("ui.defaultMailView", p.defaultMailView.name)
        jmSettings.put("ui.pageSize", p.pageSize.coerceIn(10, 50))
        jmSettings.put("ui.prefsMigrated", true)
    }

    fun loadStarredIds(): Set<Long> {
        val raw = prefs.getString(KEY_STARRED_IDS, "") ?: ""
        if (raw.isBlank()) return emptySet()
        return raw.split(",").mapNotNull { it.trim().toLongOrNull() }.toSet()
    }

    fun saveStarredIds(ids: Set<Long>) {
        prefs.edit()
            .putString(KEY_STARRED_IDS, ids.joinToString(","))
            .apply()
    }

    // 共用落盘底层: 加密 prefs 的 JSON 存/取/按前缀清理/TTL 判定,新落盘一律走这里,不再各写一套
    private fun <T> jLoad(key: String, type: java.lang.reflect.Type, def: T): T =
        runCatching { gson.fromJson<T>(prefs.getString(key, null), type) }.getOrNull() ?: def

    private fun jSave(key: String, v: Any?) {
        prefs.edit().apply { if (v == null) remove(key) else putString(key, gson.toJson(v)) }.apply()
    }

    private fun jClearPrefix(prefix: String) {
        val ks = prefs.all.keys.filter { it.startsWith(prefix) }
        if (ks.isNotEmpty()) prefs.edit().apply { ks.forEach { remove(it) } }.apply()
    }

    private fun isFresh(savedAt: Long, ttlMs: Long) = savedAt > 0 && System.currentTimeMillis() - savedAt <= ttlMs

    fun loadSentMails(): List<LocalSentMail> =
        jLoad(KEY_SENT_MAILS, object : TypeToken<List<LocalSentMail>>() {}.type, emptyList())

    fun addSentMail(item: LocalSentMail): List<LocalSentMail> {
        val updated = (listOf(item) + loadSentMails()).take(100)
        jSave(KEY_SENT_MAILS, updated)
        return updated
    }

    fun saveMailListSnapshot(a: String, b: String, s: MailListSnapshot, prune: Boolean = true) {
        if (a.isNotBlank()) { jSave(mailCacheEntryKey(a, b), s); if (prune) pruneMailListSnapshots(a) }
    }
    fun pruneMailListSnapshots(a: String) {
        val e = if (a.isBlank()) return else mailCacheEntries(a)
        if (e.size > MAX_SNAPSHOT_BUCKETS) e.entries.filterNot { it.key.isEmpty() || (it.key.startsWith("s:") && it.key.endsWith(":")) }.sortedBy { it.value.savedAt }.take(e.size - MAX_SNAPSHOT_BUCKETS).forEach { jSave(mailCacheEntryKey(a, it.key), null) }
    }
    private fun okSnap(s: MailListSnapshot) = s.v == MAIL_SNAPSHOT_VERSION && isFresh(s.savedAt, MAIL_SNAPSHOT_TTL_MS)
    fun loadMailListSnapshot(a: String, b: String) = if (a.isBlank()) null else jLoad<MailListSnapshot?>(mailCacheEntryKey(a, b), MailListSnapshot::class.java, null)?.takeIf(::okSnap)

    fun loadMailListSnapshots(accountKey: String): Map<String, MailListSnapshot> {
        if (accountKey.isBlank()) return emptyMap()
        val all = mailCacheEntries(accountKey)
        val out = all.filterValues(::okSnap)
        (all.keys - out.keys).forEach { jSave(mailCacheEntryKey(accountKey, it), null) }
        return out
    }

    fun clearMailListSnapshots(accountKey: String) {
        if (accountKey.isNotBlank()) { jClearPrefix(mailCachePrefix(accountKey)); jSave("$KEY_ADMINUSERS$accountKey", null) }
    }

    fun removeMailListSnapshot(accountKey: String, bucketKey: String) {
        if (accountKey.isNotBlank()) jSave(mailCacheEntryKey(accountKey, bucketKey), null)
    }

    // 前缀枚举读全部快照条目;旧版索引条目(#idx)解析不成快照自动跳过,清理时随前缀一并删除
    private fun mailCacheEntries(accountKey: String): Map<String, MailListSnapshot> {
        val prefix = mailCachePrefix(accountKey)
        val out = LinkedHashMap<String, MailListSnapshot>()
        runCatching {
            for ((k, v) in prefs.all) {
                if (!k.startsWith(prefix) || v !is String) continue
                runCatching { gson.fromJson(v, MailListSnapshot::class.java) }.getOrNull()?.let { out[k.removePrefix(prefix)] = it }
            }
        }
        return out
    }

    private fun mailCachePrefix(accountKey: String) = "$KEY_MAILCACHE$accountKey|"
    private fun mailCacheEntryKey(accountKey: String, bucketKey: String) = "${mailCachePrefix(accountKey)}$bucketKey"

    fun saveAdminUsersCache(a: String, c: AdminUsersCache) { if (a.isNotBlank()) jSave("$KEY_ADMINUSERS$a", c) }
    fun loadAdminUsersCache(a: String) = if (a.isBlank()) null else jLoad<AdminUsersCache?>("$KEY_ADMINUSERS$a", AdminUsersCache::class.java, null)?.takeIf { isFresh(it.savedAt, MAIL_SNAPSHOT_TTL_MS) }

    fun saveAddressBook(accountKey: String, items: List<AddressItemDto>) {
        if (accountKey.isNotBlank()) jSave("$KEY_ADDRBOOK$accountKey", items)
    }

    fun loadAddressBook(accountKey: String): List<AddressItemDto> =
        if (accountKey.isBlank()) emptyList()
        else jLoad("$KEY_ADDRBOOK$accountKey", object : TypeToken<List<AddressItemDto>>() {}.type, emptyList())

    fun loadSavedAccounts(): List<SavedAccount> =
        jLoad(KEY_SAVED_ACCOUNTS, object : TypeToken<List<SavedAccount>>() {}.type, emptyList())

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
        jSave(KEY_SAVED_ACCOUNTS, updated)
        if (all.size > 12) onEvicted?.invoke(all.drop(12))
        return updated
    }

    fun removeSavedAccount(accountId: String): List<SavedAccount> {
        val updated = loadSavedAccounts().filterNot { it.id == accountId }
        jSave(KEY_SAVED_ACCOUNTS, updated)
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
    fun isAccountNotifEnabled(k: String) = if (notifPrefs.contains(KEY_NA + k)) notifPrefs.getBoolean(KEY_NA + k, true) else prefs.getBoolean(KEY_PREF_NOTIF_ENABLED, true)
    fun setAccountNotifEnabled(k: String, v: Boolean) { notifPrefs.edit().putBoolean(KEY_NA + k, v).apply() }
    fun clearAccountNotifPref(k: String) { notifPrefs.edit().remove(KEY_NA + k).apply() }
    fun predictiveBack() = jmSettings.getBoolean("ui.predictiveBack", true)
    fun setPredictiveBack(v: Boolean) { jmSettings.put("ui.predictiveBack", v) }
    fun isAccountsExpanded() = jmSettings.getBoolean("ui.accountsPanelExpanded", false)
    fun setAccountsExpanded(v: Boolean) { jmSettings.put("ui.accountsPanelExpanded", v) }
    fun swipeLinePercent() = jmSettings.getInt("ui.swipeLinePercent", 30).coerceIn(0, 100)
    fun setSwipeLinePercent(v: Int) { jmSettings.put("ui.swipeLinePercent", v.coerceIn(0, 100)) }
    // 每页独立分界线:jm_settings 的 pages.swipeLinePercents.<pageKey>,未配返回 null 回退全局
    fun swipeLinePercent(pageKey: String): Int? = jmSettings.getIntOrNull("pages.swipeLinePercents." + pageKey)?.coerceIn(0, 100)
    fun setSwipeLinePercent(pageKey: String, v: Int) { jmSettings.put("pages.swipeLinePercents." + pageKey, v.coerceIn(0, 100)) }
    fun clearSwipeLinePercent(pageKey: String) { jmSettings.remove("pages.swipeLinePercents." + pageKey) }
    fun swipeLinePercents(): Map<String, Int> = SL_PAGES.mapNotNull { k -> swipeLinePercent(k)?.let { v -> k to v } }.toMap()
    fun drawerMode() = FollowDrawerMode.fromKey(jmSettings.getString("ui.drawerMode", FollowDrawerMode.FullPage.key)).key
    fun setDrawerMode(v: String) { jmSettings.put("ui.drawerMode", FollowDrawerMode.fromKey(v).key) }
    // 侧栏宽度比例(对位 jpdict 正本 <mode>_ratio,默认 full_page=100、其余 90,钳 0..100,三档均由比例驱动)。
    // 比例 0 自救:存量 0(抽屉宽 0、设置入口又在抽屉内、无路可回)读时回退该档默认;写入钳 1..100,0 不再落盘
    fun drawerRatio(modeKey: String): Int {
        val def = FollowDrawerMode.fromKey(modeKey).defaultRatio
        val v = jmSettings.getInt("ui.drawerRatios." + modeKey, def)
        return if (v == 0) def else v.coerceIn(1, 100)
    }
    fun setDrawerRatio(modeKey: String, v: Int) { jmSettings.put("ui.drawerRatios." + modeKey, v.coerceIn(1, 100)) }
    // 抽屉去留灵敏度(全局一份,所有页面共用,分界线页可调):0..100、默认 50,同时映射去留位置线与速度线(映射见 FollowDrawer)
    fun drawerSensitivity(): Int = jmSettings.getInt("ui.drawerSensitivity", 50).coerceIn(0, 100)
    fun setDrawerSensitivity(v: Int) { jmSettings.put("ui.drawerSensitivity", v.coerceIn(0, 100)) }
    // 弹簧物理量(全局一份):ζ 阻尼比 0.2..1.2 默认 0.88;ω 弹力(固有频率)3..14 默认 7.1,框架刚度 k=ω²
    fun springZeta(): Float = DrawerSpec.clampZeta(jmSettings.getDouble("ui.springZeta", 0.88).toFloat())
    fun setSpringZeta(v: Float) { jmSettings.put("ui.springZeta", DrawerSpec.clampZeta(v).toDouble()) }
    fun springOmega(): Float = DrawerSpec.clampOmega(jmSettings.getDouble("ui.springOmega", 7.1).toFloat())
    fun setSpringOmega(v: Float) { jmSettings.put("ui.springOmega", DrawerSpec.clampOmega(v).toDouble()) }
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
        private const val KEY_SL = "swipe_line_percent"
        // 分界线路由页键(集中一处,顺序即设置页页卡序)
        const val SL_ALL_MAIL = "all_mail"
        const val SL_STARRED = "starred"
        const val SL_SENT = "sent"
        const val SL_SPAM = "spam"
        const val SL_TRASH = "trash"
        const val SL_UNKNOWN_MAILS = "unknown_mails"
        const val SL_MAILBOXES = "mailboxes"
        val SL_PAGES = listOf(SL_ALL_MAIL, SL_STARRED, SL_SENT, SL_SPAM, SL_TRASH, SL_UNKNOWN_MAILS, SL_MAILBOXES)
        private const val KEY_DM = "drawer_mode"
        private const val KEY_WM = "wm|"
        private const val KEY_ACTIVE = "active|"
        private val ML = Any(); private const val KEY_NA = "notif|"; private const val KEY_AE = "accounts_panel_expanded"
        private const val KEY_PREF_NOTIF_ENABLED = "pref_new_mail_notif_enabled"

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
        private const val KEY_PREF_THEME = "pref_theme_mode"
        private const val KEY_PREF_DEFAULT_VIEW = "pref_default_mail_view"
        private const val KEY_PREF_PAGE_SIZE = "pref_page_size"
        private const val KEY_STARRED_IDS = "starred_mail_ids"
        private const val KEY_SENT_MAILS = "local_sent_mails"
        private const val KEY_MAILCACHE = "mailcache|"
        private const val KEY_ADDRBOOK = "addrbook|"
        private const val KEY_ADMINUSERS = "adminusers|"
        internal const val MAIL_SNAPSHOT_VERSION = 1
        private const val MAX_SNAPSHOT_BUCKETS = 16
        private const val MAIL_SNAPSHOT_TTL_MS = 7L * 24 * 60 * 60 * 1000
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
