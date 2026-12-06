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

data class FcmMeta(val tok: String = "", val rSt: Int = 0, val rKey: String = "", val rTok: String = "", val rAt: Long = 0L, val gms: Long = 0L, val ep: Map<String, Long> = emptyMap(), val fp: Map<String, String> = emptyMap())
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
            .putBoolean(KEY_PREF_NOTIF_ENABLED, preferences.newMailNotificationsEnabled)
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

    fun loadSavedAccounts(): List<SavedAccount> {
        val raw = prefs.getString(KEY_SAVED_ACCOUNTS, null) ?: return emptyList()
        return runCatching {
            val type = object : TypeToken<List<SavedAccount>>() {}.type
            gson.fromJson<List<SavedAccount>>(raw, type) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    fun upsertSavedAccount(session: SessionData): List<SavedAccount> {
        if (!session.isLoggedIn) return loadSavedAccounts()
        val id = accountKey(session)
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
        val existing = loadSavedAccounts().filterNot { it.id == id }
        val updated = (listOf(entry) + existing).take(12)
        prefs.edit().putString(KEY_SAVED_ACCOUNTS, gson.toJson(updated)).apply()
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
    fun fcmMeta() = runCatching { gson.fromJson(notifPrefs.getString("fcm_m", null), FcmMeta::class.java)?.let { m -> FcmMeta(m.tok.orEmpty(), m.rSt, m.rKey.orEmpty(), m.rTok.orEmpty(), m.rAt, m.gms, m.ep.orEmpty(), m.fp.orEmpty()) } }.getOrNull() ?: FcmMeta()
    fun putFcmMeta(m: FcmMeta) { notifPrefs.edit().putString("fcm_m", gson.toJson(m)).commit() }
    fun fcmPend(): List<FcmUnreg> = if (!isPrefsEncrypted) emptyList() else runCatching { gson.fromJson(prefs.getString("fcm_u", null), Array<FcmUnreg?>::class.java)?.filterNotNull()?.filter { runCatching { it.k.isNotBlank() && it.t.isNotBlank() && it.s.isLoggedIn }.getOrDefault(false) } }.getOrNull().orEmpty()
    fun putFcmPend(l: List<FcmUnreg>) { if (isPrefsEncrypted) prefs.edit().apply { if (l.isEmpty()) remove("fcm_u") else putString("fcm_u", gson.toJson(l)) }.commit() }

    companion object {
        private const val PREF_NAME = "jmail_secure_prefs"
        private const val PREF_NAME_FALLBACK = "jmail_fallback_prefs"
        private const val NOTIF_PREF_NAME = "jmail_notif_state"
        private const val KEY_NOTIF_PROMPTED = "notif_perm_prompted"
        private const val KEY_WM = "wm|"
        private const val KEY_ACTIVE = "active|"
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
