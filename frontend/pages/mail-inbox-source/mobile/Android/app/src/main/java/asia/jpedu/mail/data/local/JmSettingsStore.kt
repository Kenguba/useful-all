package asia.jpedu.mail.data.local

import android.content.Context
import org.json.JSONObject
import java.io.File

// jm_settings:全 App 共用的 JSON 配置层(页面设置与 UI 参数,各页共用一份)。
// 默认值在 assets/jm_settings.json;用户值落 filesDir/jm_settings.json,整份覆盖、临时文件改名原子落盘。
// 读取顺序:用户文件 → assets 默认 → 调用方兜底;文件缺失或损坏回退默认、不抛异常。严禁存凭据(凭据仍走加密存储)。
class JmSettingsStore(context: Context) {

    private val app = context.applicationContext
    private val file = File(app.filesDir, "jm_settings.json")
    private val defaults: JSONObject by lazy {
        try {
            app.assets.open("jm_settings.json").bufferedReader().use { JSONObject(it.readText()) }
        } catch (e: Exception) {
            JSONObject()
        }
    }
    @Volatile private var user: JSONObject? = null

    private fun userRoot(): JSONObject {
        user?.let { return it }
        val loaded = try {
            if (file.exists()) JSONObject(file.readText()) else JSONObject()
        } catch (e: Exception) {
            JSONObject()
        }
        user = loaded
        return loaded
    }

    private fun find(root: JSONObject, path: String): Any? {
        var cur: Any? = root
        for (seg in path.split('.')) {
            cur = (cur as? JSONObject)?.opt(seg) ?: return null
        }
        return cur
    }

    fun has(path: String): Boolean = find(userRoot(), path) != null

    fun getInt(path: String, fallback: Int): Int =
        (find(userRoot(), path) as? Number)?.toInt()
            ?: (find(defaults, path) as? Number)?.toInt()
            ?: fallback

    fun getDouble(path: String, fallback: Double): Double =
        (find(userRoot(), path) as? Number)?.toDouble()
            ?: (find(defaults, path) as? Number)?.toDouble()
            ?: fallback

    fun getIntOrNull(path: String): Int? =
        (find(userRoot(), path) as? Number)?.toInt()
            ?: (find(defaults, path) as? Number)?.toInt()

    fun getString(path: String, fallback: String): String =
        (find(userRoot(), path) as? String)
            ?: (find(defaults, path) as? String)
            ?: fallback

    fun getBoolean(path: String, fallback: Boolean): Boolean =
        (find(userRoot(), path) as? Boolean)
            ?: (find(defaults, path) as? Boolean)
            ?: fallback

    @Synchronized
    fun put(path: String, value: Any) {
        val root = userRoot()
        val segs = path.split('.')
        var cur = root
        for (seg in segs.dropLast(1)) {
            cur = cur.optJSONObject(seg) ?: JSONObject().also { cur.put(seg, it) }
        }
        cur.put(segs.last(), value)
        persist(root)
    }

    @Synchronized
    fun remove(path: String) {
        val segs = path.split('.')
        var cur: JSONObject? = userRoot()
        for (seg in segs.dropLast(1)) {
            cur = cur?.optJSONObject(seg) ?: return
        }
        cur?.remove(segs.last())
        persist(userRoot())
    }

    private fun persist(root: JSONObject) {
        val snap = root.toString()
        io.execute {
            try {
                val tmp = File(app.filesDir, "jm_settings.json.tmp")
                tmp.writeText(snap)
                if (!tmp.renameTo(file)) { file.writeText(snap); tmp.delete() }
            } catch (_: Exception) {}
        }
    }
    companion object { internal val io = java.util.concurrent.Executors.newSingleThreadExecutor() }
}
