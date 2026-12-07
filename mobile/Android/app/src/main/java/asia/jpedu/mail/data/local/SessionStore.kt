package asia.jpedu.mail.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import asia.jpedu.mail.data.model.AppPreferences
import asia.jpedu.mail.data.model.AuthMode
import asia.jpedu.mail.data.model.DefaultMailView
import asia.jpedu.mail.data.model.LocalDraft
import asia.jpedu.mail.data.model.ThemeMode
import asia.jpedu.mail.notification.ActiveNoticeRecord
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

data class FcmAcct(val st: Int = 0, val t: String = "", val at: Long = 0L)
data class FcmMeta(val tok: String = "", val reg: Map<String, FcmAcct> = emptyMap(), val lo: Set<String> = emptySet(), val gms: Long = 0L, val ep: Map<String, Long> = emptyMap(), val fp: Map<String, String> = emptyMap(), val rSt: Int? = null, val rKey: String? = null, val rTok: String? = null, val rAt: Long? = null)
data class FcmUnreg(val k: String = "", val t: String = "", val s: SessionData = SessionData(), val at: Long = 0L, val n: Int = 0, val nx: Long = 0L)

class SessionStore(context: Context) {

    private val app = context.applicationContext
    private val gson = Gson()
    private val notifPrefs = app.getSharedPreferences(NOTIF_PREF_NAME, Context.MODE_PRIVATE)
    @Volatile private var enc = false
    val isPrefsEncrypted get() = run { prefs; enc }

    private val prefs: SharedPreferences by lazy {
        runCatching {
            val mk = MasterKey.Builder(app).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
            EncryptedSharedPreferences.create(app, PREF_NAME, mk, EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV, EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM).also { enc = true }
        }.getOrElse { enc = false; app.getSharedPreferences(PREF_NAME_FALLBACK, Context.MODE_PRIVATE) }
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
        return LocalDraft(
            fromAddress = prefs.getString(KEY_DRAFT_FROM, "") ?: "",
            fromName = prefs.getString(KEY_DRAFT_FROM_NAME, "") ?: "",
            toAddress = prefs.getString(KEY_DRAFT_TO, "") ?: "",
            toName = prefs.getString(KEY_DRAFT_TO_NAME, "") ?: "",
            subject = prefs.getString(KEY_DRAFT_SUBJECT, "") ?: "",
            body = prefs.getString(KEY_DRAFT_BODY, "") ?: "",
            isHtml = prefs.getBoolean(KEY_DRAFT_IS_HTML, false),
            updatedAtMillis = prefs.getLong(KEY_DRAFT_UPDATED, 0L)
        )
    }

    fun saveDraft(draft: LocalDraft) {
        prefs.edit()
            .putString(KEY_DRAFT_FROM, draft.fromAddress)
            .putString(KEY_DRAFT_FROM_NAME, draft.fromName)
            .putString(KEY_DRAFT_TO, draft.toAddress)
            .putString(KEY_DRAFT_TO_NAME, draft.toName)
            .putString(KEY_DRAFT_SUBJECT, draft.subject)
            .putString(KEY_DRAFT_BODY, draft.body)
            .putBoolean(KEY_DRAFT_IS_HTML, draft.isHtml)
            .putLong(KEY_DRAFT_UPDATED, System.currentTimeMillis())
            .apply()
    }

    fun clearDraft() {
        prefs.edit()
            .remove(KEY_DRAFT_FROM)
            .remove(KEY_DRAFT_FROM_NAME)
            .remove(KEY_DRAFT_TO)
            .remove(KEY_DRAFT_TO_NAME)
            .remove(KEY_DRAFT_SUBJECT)
            .remove(KEY_DRAFT_BODY)
            .remove(KEY_DRAFT_IS_HTML)
            .remove(KEY_DRAFT_UPDATED)
            .apply()
    }

    fun loadPreferences(): AppPreferences {
        val themeName = prefs.getString(KEY_PREF_THEME, ThemeMode.SYSTEM.name)
        val viewName = prefs.getString(KEY_PREF_DEFAULT_VIEW, DefaultMailView.HTML.name)
        val pageSize = prefs.getInt(KEY_PREF_PAGE_SIZE, 20).coerceIn(10, 50)
        return AppPreferences(
            themeMode = runCatching { ThemeMode.valueOf(themeName ?: ThemeMode.SYSTEM.name) }
                .getOrDefault(ThemeMode.SYSTEM),
            defaultMailView = runCatching { DefaultMailView.valueOf(viewName ?: DefaultMailView.HTML.name) }
                .getOrDefault(DefaultMailView.HTML),
            pageSize = pageSize,
            newMailNotificationsEnabled = prefs.getBoolean(KEY_PREF_NOTIF_ENABLED, true)
        )
    }

    fun savePreferences(preferences: AppPreferences) {
        prefs.edit()
            .putString(KEY_PREF_THEME, preferences.themeMode.name)
            .putString(KEY_PREF_DEFAULT_VIEW, preferences.defaultMailView.name)
            .putInt(KEY_PREF_PAGE_SIZE, preferences.pageSize.coerceIn(10, 50))
            .apply()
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

    fun loadSentMails(): List<LocalSentMail> {
        val raw = prefs.getString(KEY_SENT_MAILS, null) ?: return emptyList()
        return runCatching {
            val type = object : TypeToken<List<LocalSentMail>>() {}.type
            gson.fromJson<List<LocalSentMail>>(raw, type) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    fun addSentMail(item: LocalSentMail): List<LocalSentMail> {
        val updated = (listOf(item) + loadSentMails()).take(100)
        prefs.edit().putString(KEY_SENT_MAILS, gson.toJson(updated)).apply()
        return updated
    }

    fun saveMailListSnapshot(accountKey: String, bucketKey: String, snapshot: MailListSnapshot) {
        if (accountKey.isBlank()) return
        val merged = loadSnapshotIndex(accountKey).filterNot { it == bucketKey } + bucketKey
        val kept = merged.takeLast(MAX_SNAPSHOT_BUCKETS)
        val evicted = merged.dropLast(kept.size)
        prefs.edit().apply {
            putString(mailCacheEntryKey(accountKey, bucketKey), gson.toJson(snapshot))
            evicted.forEach { remove(mailCacheEntryKey(accountKey, it)) }
            putString(mailCacheIndexKey(accountKey), gson.toJson(kept))
        }.apply()
    }

    fun loadMailListSnapshots(accountKey: String): Map<String, MailListSnapshot> {
        if (accountKey.isBlank()) return emptyMap()
        val idx = loadSnapshotIndex(accountKey)
        if (idx.isEmpty()) return emptyMap()
        val now = System.currentTimeMillis()
        val out = LinkedHashMap<String, MailListSnapshot>()
        val stale = mutableListOf<String>()
        for (b in idx) {
            val raw = prefs.getString(mailCacheEntryKey(accountKey, b), null)
            val snap = raw?.let { runCatching { gson.fromJson(it, MailListSnapshot::class.java) }.getOrNull() }
            if (snap == null || snap.v != MAIL_SNAPSHOT_VERSION || now - snap.savedAt > MAIL_SNAPSHOT_TTL_MS) stale += b else out[b] = snap
        }
        if (stale.isNotEmpty()) {
            val remain = idx.filterNot { it in stale }
            prefs.edit().apply {
                stale.forEach { remove(mailCacheEntryKey(accountKey, it)) }
                if (remain.isEmpty()) remove(mailCacheIndexKey(accountKey)) else putString(mailCacheIndexKey(accountKey), gson.toJson(remain))
            }.apply()
        }
        return out
    }

    fun clearMailListSnapshots(accountKey: String) {
        if (accountKey.isBlank()) return
        val idx = loadSnapshotIndex(accountKey)
        prefs.edit().apply {
            idx.forEach { remove(mailCacheEntryKey(accountKey, it)) }
            remove(mailCacheIndexKey(accountKey))
        }.apply()
    }

    private fun loadSnapshotIndex(accountKey: String): List<String> {
        val raw = prefs.getString(mailCacheIndexKey(accountKey), null) ?: return emptyList()
        return runCatching {
            val type = object : TypeToken<List<String>>() {}.type
            gson.fromJson<List<String>>(raw, type) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    private fun mailCacheEntryKey(accountKey: String, bucketKey: String) = "$KEY_MAILCACHE$accountKey|$bucketKey"
    private fun mailCacheIndexKey(accountKey: String) = "$KEY_MAILCACHE$accountKey|#idx"

    fun loadSavedAccounts(): List<SavedAccount> {
        val raw = prefs.getString(KEY_SAVED_ACCOUNTS, null) ?: return emptyList()
        return runCatching {
            val type = object : TypeToken<List<SavedAccount>>() {}.type
            gson.fromJson<List<SavedAccount>>(raw, type) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    fun upsertSavedAccount(session: SessionData, onEvicted: ((List<SavedAccount>) -> Unit)? = null): List<SavedAccount> {
        if (!session.isLoggedIn) return loadSavedAccounts()
        val id = accountKey(session)
        if (hasCanonicalAccountKey(session)) setLo(id, false)
        val label = when (session.authMode) {
            AuthMode.ADMIN -> "管理员 (${session.baseUrl.removePrefix("https://").removePrefix("http://").trimEnd('/')})"
            AuthMode.ADDRESS_JWT -> session.currentAddress.ifBlank { "单邮箱凭据" }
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
        prefs.edit().putString(KEY_SAVED_ACCOUNTS, gson.toJson(updated)).apply()
        if (all.size > 12) onEvicted?.invoke(all.drop(12))
        return updated
    }

    fun removeSavedAccount(accountId: String): List<SavedAccount> {
        val updated = loadSavedAccounts().filterNot { it.id == accountId }
        prefs.edit().putString(KEY_SAVED_ACCOUNTS, gson.toJson(updated)).apply()
        return updated
    }

    fun isNotifPermissionPrompted(): Boolean = notifPrefs.getBoolean(KEY_NOTIF_PROMPTED, false)
    fun setNotifPermissionPrompted(v: Boolean) { notifPrefs.edit().putBoolean(KEY_NOTIF_PROMPTED, v).apply() }
    fun getMailWatermark(key: String): Long = notifPrefs.getLong(KEY_WM + key, -1L)
    fun setMailWatermark(key: String, id: Long) { notifPrefs.edit().putLong(KEY_WM + key, id).commit() }
    fun clearMailWatermark(key: String) { notifPrefs.edit().remove(KEY_WM + key).commit() }

    fun loadActiveNotices(key: String): List<ActiveNoticeRecord> = notifPrefs.getString(KEY_ACTIVE + key, null)?.let {
        runCatching { gson.fromJson<List<ActiveNoticeRecord>>(it, object : TypeToken<List<ActiveNoticeRecord>>() {}.type) }.getOrNull()
    } ?: emptyList()

    fun saveActiveNotices(key: String, r: List<ActiveNoticeRecord>) {
        notifPrefs.edit().apply { if (r.isEmpty()) remove(KEY_ACTIVE + key) else putString(KEY_ACTIVE + key, gson.toJson(r)) }.commit()
    }
    fun isAccountNotifEnabled(k: String) = if (notifPrefs.contains(KEY_NA + k)) notifPrefs.getBoolean(KEY_NA + k, true) else prefs.getBoolean(KEY_PREF_NOTIF_ENABLED, true)
    fun setAccountNotifEnabled(k: String, v: Boolean) { notifPrefs.edit().putBoolean(KEY_NA + k, v).commit() }
    fun clearAccountNotifPref(k: String) { notifPrefs.edit().remove(KEY_NA + k).commit() }
    fun isAccountsExpanded() = notifPrefs.getBoolean(KEY_AE, true)
    fun setAccountsExpanded(v: Boolean) { notifPrefs.edit().putBoolean(KEY_AE, v).apply() }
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
        private const val KEY_PREF_THEME = "pref_theme_mode"
        private const val KEY_PREF_DEFAULT_VIEW = "pref_default_mail_view"
        private const val KEY_PREF_PAGE_SIZE = "pref_page_size"
        private const val KEY_STARRED_IDS = "starred_mail_ids"
        private const val KEY_SENT_MAILS = "local_sent_mails"
        private const val KEY_MAILCACHE = "mailcache|"
        private const val MAIL_SNAPSHOT_VERSION = 1
        private const val MAX_SNAPSHOT_BUCKETS = 8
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
