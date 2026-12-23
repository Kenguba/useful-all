package asia.jpedu.mail.data.local

import android.content.Context
import android.content.SharedPreferences
import asia.jpedu.mail.data.persistence.ExportableSettings
import asia.jpedu.mail.data.persistence.KeyValueStore
import asia.jpedu.mail.data.persistence.SettingsImportPreview
import asia.jpedu.mail.data.persistence.SettingsStorageStrategy
import asia.jpedu.mail.data.persistence.SharedPrefsKeyValueStore
import asia.jpedu.mail.data.persistence.UndoableMemento
import asia.jpedu.mail.patterns.gesture.FollowDrawerMode
import org.json.JSONObject
import java.io.File
import java.util.concurrent.Executors

// jm_settings: 全 App 共用设置存储层（委托给 SettingsStorageStrategy + AdaptiveDeltaMemento）。
// 底层与页面缓存共享同一 KeyValueStore（按 settings.* vs cache.<acct>.* 命名空间分离），
// 构造与 init 阶段零写盘；首次读取无损兼容旧 filesDir/jm_settings.json 与旧 notifPrefs 键。
class JmSettingsStore(
    context: Context,
    store: KeyValueStore? = null,
    private val legacyNotifPrefs: SharedPreferences? = null,
    private val legacyPrefsProvider: (() -> SharedPreferences)? = null
) : ExportableSettings, UndoableMemento {

    private val app = context.applicationContext
    private val legacyFile = File(app.filesDir, "jm_settings.json")
    private val kv: KeyValueStore = store ?: SharedPrefsKeyValueStore {
        app.getSharedPreferences("jmail_settings_kv", Context.MODE_PRIVATE)
    }

    val strategy = SettingsStorageStrategy(
        store = kv,
        defaultsProvider = {
            runCatching {
                app.assets.open("jm_settings.json").bufferedReader().use { JSONObject(it.readText()) }
            }.getOrElse { JSONObject() }
        },
        legacyLoader = { loadLegacySettings() }
    )

    private fun loadLegacySettings(): JSONObject? {
        val root = runCatching {
            if (legacyFile.exists()) JSONObject(legacyFile.readText()) else null
        }.getOrNull() ?: JSONObject()
        val ui = root.optJSONObject("ui") ?: JSONObject()
        legacyNotifPrefs?.let { np ->
            if (!ui.has("navigationDrawerMode")) np.getString("drawer_mode", null)?.let { ui.put("navigationDrawerMode", it) }
            val ratios = ui.optJSONObject("navigationDrawerRatios") ?: JSONObject()
            for (m in listOf("full_page", "overlay", "push")) {
                if (!ratios.has(m) && np.contains("${m}_ratio")) ratios.put(m, np.getInt("${m}_ratio", FollowDrawerMode.fromKey(m).defaultRatio))
            }
            if (ratios.length() > 0) ui.put("navigationDrawerRatios", ratios)
            if (!ui.has("edgeTouchRatioPercent") && np.contains("swipe_line_percent")) ui.put("edgeTouchRatioPercent", np.getInt("swipe_line_percent", 30))
            if (!ui.has("accountsPanelExpanded") && np.contains("accounts_panel_expanded")) ui.put("accountsPanelExpanded", np.getBoolean("accounts_panel_expanded", false))
            val pageLines = root.optJSONObject("pages")?.optJSONObject("edgeTouchPageRatioOverrides") ?: JSONObject()
            val notifAccts = JSONObject()
            for ((k, v) in np.all) {
                if (k.startsWith("swipe_line_percent|") && v is Int) {
                    val pk = k.substring("swipe_line_percent|".length)
                    if (!pageLines.has(pk)) pageLines.put(pk, v)
                } else if (k.startsWith(SessionStore.KEY_NA) && v is Boolean) {
                    val ak = k.substring(SessionStore.KEY_NA.length)
                    if (ak.startsWith("ADMIN|") || (ak.startsWith("JWT|") && ak.substringAfterLast('|').contains('@'))) {
                        notifAccts.put(ak, v)
                    }
                }
            }
            if (pageLines.length() > 0) root.put("pages", JSONObject().put("edgeTouchPageRatioOverrides", pageLines))
            if (notifAccts.length() > 0) {
                val nObj = root.optJSONObject("notifications") ?: JSONObject()
                nObj.put("accounts", notifAccts)
                root.put("notifications", nObj)
            }
        }
        legacyPrefsProvider?.invoke()?.let { lp ->
            if (!ui.has("themeMode")) lp.getString(SessionStore.KEY_PREF_THEME, null)?.takeIf { it.isNotBlank() }?.let { ui.put("themeMode", it) }
            if (!ui.has("defaultMailView")) lp.getString(SessionStore.KEY_PREF_DEFAULT_VIEW, null)?.takeIf { it.isNotBlank() }?.let { ui.put("defaultMailView", it) }
            if (!ui.has("pageSize") && lp.contains(SessionStore.KEY_PREF_PAGE_SIZE)) ui.put("pageSize", lp.getInt(SessionStore.KEY_PREF_PAGE_SIZE, 20).coerceIn(10, 50))
            lp.getString(SessionStore.KEY_CLOUD_BACKUP_URL, null)?.trim()?.trimEnd('/')?.takeIf { it.isNotBlank() }?.let { url ->
                root.put("backup", JSONObject().put("cloudBackupUrl", url))
            }
            if (lp.contains(SessionStore.KEY_PREF_NOTIF_ENABLED)) {
                val nObj = root.optJSONObject("notifications") ?: JSONObject()
                nObj.put("defaultEnabled", lp.getBoolean(SessionStore.KEY_PREF_NOTIF_ENABLED, true))
                root.put("notifications", nObj)
            }
        }
        if (ui.length() > 0) root.put("ui", ui)
        return if (root.length() > 0) root else null
    }

    fun has(path: String): Boolean = strategy.has(path)
    fun getInt(path: String, fallback: Int): Int = strategy.getInt(path, fallback)
    fun getDouble(path: String, fallback: Double): Double = strategy.getDouble(path, fallback)
    fun getIntOrNull(path: String): Int? = strategy.getIntOrNull(path)
    fun getString(path: String, fallback: String): String = strategy.getString(path, fallback)
    fun getBoolean(path: String, fallback: Boolean): Boolean = strategy.getBoolean(path, fallback)
    fun put(path: String, value: Any) = strategy.putPath(path, value)
    fun remove(path: String) = strategy.removePath(path)
    fun getBooleanEntry(parentPath: String, key: String): Boolean? = strategy.getBooleanEntry(parentPath, key)
    fun putEntry(parentPath: String, key: String, value: Any?) = strategy.putEntry(parentPath, key, value)
    fun applyBatch(changes: Map<String, Any?>, forceFullSnapshot: Boolean = false) =
        strategy.applyBatch(changes, forceFullSnapshot)

    override fun exportJson(): String = strategy.exportJson()
    override fun previewImport(payload: String): Result<SettingsImportPreview> = strategy.previewImport(payload)
    override fun importJson(payload: String): Result<Unit> = strategy.importJson(payload)
    override fun canUndo(): Boolean = strategy.canUndo()
    override fun undo(): Boolean = strategy.undo()
    override fun clearHistory() = strategy.clearHistory()

    companion object {
        internal val io = Executors.newSingleThreadExecutor()
    }
}
