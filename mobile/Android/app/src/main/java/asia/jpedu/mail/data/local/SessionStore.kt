package asia.jpedu.mail.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import asia.jpedu.mail.data.model.AuthMode
import asia.jpedu.mail.data.model.LocalDraft

data class SessionData(
    val baseUrl: String = DEFAULT_BASE_URL,
    val authMode: AuthMode = AuthMode.ADMIN,
    val adminPassword: String = "",
    val addressJwt: String = "",
    val currentAddress: String = "",
    val customAuth: String = ""
) {
    val isLoggedIn: Boolean
        get() = when (authMode) {
            AuthMode.ADMIN -> adminPassword.isNotBlank()
            AuthMode.ADDRESS_JWT -> addressJwt.isNotBlank()
        }

    companion object {
        const val DEFAULT_BASE_URL = "https://mail-api.jpedu.asia"
    }
}

class SessionStore(context: Context) {

    private val prefs: SharedPreferences = createSecurePrefs(context.applicationContext)

    private fun createSecurePrefs(context: Context): SharedPreferences {
        return try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context,
                PREF_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (_: Exception) {
            context.getSharedPreferences(PREF_NAME + "_fallback", Context.MODE_PRIVATE)
        }
    }

    fun loadSession(): SessionData {
        val modeName = prefs.getString(KEY_AUTH_MODE, AuthMode.ADMIN.name) ?: AuthMode.ADMIN.name
        val mode = runCatching { AuthMode.valueOf(modeName) }.getOrDefault(AuthMode.ADMIN)
        val rawBase = prefs.getString(KEY_BASE_URL, SessionData.DEFAULT_BASE_URL)
            ?.trim()
            ?.trimEnd('/')
            .orEmpty()
        return SessionData(
            baseUrl = rawBase.ifBlank { SessionData.DEFAULT_BASE_URL },
            authMode = mode,
            adminPassword = prefs.getString(KEY_ADMIN_PASSWORD, "") ?: "",
            addressJwt = prefs.getString(KEY_ADDRESS_JWT, "") ?: "",
            currentAddress = prefs.getString(KEY_CURRENT_ADDRESS, "") ?: "",
            customAuth = prefs.getString(KEY_CUSTOM_AUTH, "") ?: ""
        )
    }

    fun saveSession(session: SessionData) {
        prefs.edit()
            .putString(KEY_BASE_URL, session.baseUrl.trim().trimEnd('/').ifBlank { SessionData.DEFAULT_BASE_URL })
            .putString(KEY_AUTH_MODE, session.authMode.name)
            .putString(KEY_ADMIN_PASSWORD, session.adminPassword.trim())
            .putString(KEY_ADDRESS_JWT, session.addressJwt.trim())
            .putString(KEY_CURRENT_ADDRESS, session.currentAddress.trim())
            .putString(KEY_CUSTOM_AUTH, session.customAuth.trim())
            .apply()
    }

    fun updateAddressJwt(newJwt: String) {
        prefs.edit().putString(KEY_ADDRESS_JWT, newJwt.trim()).apply()
    }

    fun clearAuth() {
        prefs.edit()
            .remove(KEY_ADMIN_PASSWORD)
            .remove(KEY_ADDRESS_JWT)
            .remove(KEY_CURRENT_ADDRESS)
            .apply()
    }

    fun loadDraft(): LocalDraft {
        return LocalDraft(
            fromAddress = prefs.getString(KEY_DRAFT_FROM, "") ?: "",
            toAddress = prefs.getString(KEY_DRAFT_TO, "") ?: "",
            subject = prefs.getString(KEY_DRAFT_SUBJECT, "") ?: "",
            body = prefs.getString(KEY_DRAFT_BODY, "") ?: "",
            updatedAtMillis = prefs.getLong(KEY_DRAFT_UPDATED, 0L)
        )
    }

    fun saveDraft(draft: LocalDraft) {
        prefs.edit()
            .putString(KEY_DRAFT_FROM, draft.fromAddress)
            .putString(KEY_DRAFT_TO, draft.toAddress)
            .putString(KEY_DRAFT_SUBJECT, draft.subject)
            .putString(KEY_DRAFT_BODY, draft.body)
            .putLong(KEY_DRAFT_UPDATED, System.currentTimeMillis())
            .apply()
    }

    fun clearDraft() {
        prefs.edit()
            .remove(KEY_DRAFT_FROM)
            .remove(KEY_DRAFT_TO)
            .remove(KEY_DRAFT_SUBJECT)
            .remove(KEY_DRAFT_BODY)
            .remove(KEY_DRAFT_UPDATED)
            .apply()
    }

    companion object {
        private const val PREF_NAME = "jmail_secure_prefs"
        private const val KEY_BASE_URL = "base_url"
        private const val KEY_AUTH_MODE = "auth_mode"
        private const val KEY_ADMIN_PASSWORD = "admin_password"
        private const val KEY_ADDRESS_JWT = "address_jwt"
        private const val KEY_CURRENT_ADDRESS = "current_address"
        private const val KEY_CUSTOM_AUTH = "custom_auth"
        private const val KEY_DRAFT_FROM = "draft_from"
        private const val KEY_DRAFT_TO = "draft_to"
        private const val KEY_DRAFT_SUBJECT = "draft_subject"
        private const val KEY_DRAFT_BODY = "draft_body"
        private const val KEY_DRAFT_UPDATED = "draft_updated"
    }
}
