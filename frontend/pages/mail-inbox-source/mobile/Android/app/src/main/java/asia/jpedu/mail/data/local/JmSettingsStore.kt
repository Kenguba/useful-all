package asia.jpedu.mail.data.local

import android.content.Context
import asia.jpedu.mail.data.persistence.ExportableSettings
import asia.jpedu.mail.data.persistence.KeyValueStore
import asia.jpedu.mail.data.persistence.SettingsImportPreview
import asia.jpedu.mail.data.persistence.SettingsStorageStrategy
import asia.jpedu.mail.data.persistence.SharedPrefsKeyValueStore
import asia.jpedu.mail.data.persistence.UndoableMemento
import org.json.JSONObject
import java.util.concurrent.Executors

// jm_settings: 全 App 共用设置存储层（委托给 SettingsStorageStrategy + AdaptiveDeltaMemento）。
// 内部存储与备份格式同构（外部分组+组内一层扁平），构造阶段零写盘。
class JmSettingsStore(context: Context, store: KeyValueStore? = null) : ExportableSettings, UndoableMemento {
    private val app = context.applicationContext
    private val kv: KeyValueStore = store ?: SharedPrefsKeyValueStore {
        app.getSharedPreferences("jmail_settings_kv", Context.MODE_PRIVATE)
    }

    val strategy = SettingsStorageStrategy(
        store = kv,
        defaultsProvider = {
            runCatching {
                app.assets.open("jm_settings.json").bufferedReader().use { JSONObject(it.readText()) }
            }.getOrElse { JSONObject() }
        }
    )

    fun has(path: String): Boolean = strategy.has(path)
    fun getInt(path: String, fallback: Int): Int = strategy.getInt(path, fallback)
    fun getDouble(path: String, fallback: Double): Double = strategy.getDouble(path, fallback)
    fun getIntOrNull(path: String): Int? = strategy.getIntOrNull(path)
    fun getString(path: String, fallback: String): String = strategy.getString(path, fallback)
    fun getBoolean(path: String, fallback: Boolean): Boolean = strategy.getBoolean(path, fallback)
    fun put(path: String, value: Any) = strategy.putPath(path, value)
    fun remove(path: String) = strategy.removePath(path)
    fun getBooleanEntry(group: String, key: String): Boolean? = strategy.getBooleanEntry(group, key)
    fun putEntry(group: String, key: String, value: Any?) = strategy.putEntry(group, key, value)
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
