package asia.jpedu.mail.data.persistence

import android.content.SharedPreferences

/**
 * 底层统一键值存储抽象（DIP 依赖倒置）：
 * 全部持久化策略（设置命名空间 `settings.*` 与页面缓存命名空间 `cache.<acct>.*`）共享同一套存储抽象，
 * 敏感凭据继续隔离在 EncryptedSharedPreferences，绝不进入设置导出链路。
 * 构造与 init 阶段严禁任何写盘操作（冷启动零写盘红线）。
 */
interface KeyValueStore {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
    fun remove(key: String)
    fun removeByPrefix(prefix: String)
    fun keysByPrefix(prefix: String): Set<String>
}

class SharedPrefsKeyValueStore(private val prefsProvider: () -> SharedPreferences) : KeyValueStore {
    private val prefs: SharedPreferences get() = prefsProvider()

    override fun getString(key: String): String? = prefs.getString(key, null)

    override fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    override fun remove(key: String) {
        prefs.edit().remove(key).apply()
    }

    override fun removeByPrefix(prefix: String) {
        val keys = prefs.all.keys.filter { it.startsWith(prefix) }
        if (keys.isNotEmpty()) {
            prefs.edit().apply { keys.forEach { remove(it) } }.apply()
        }
    }

    override fun keysByPrefix(prefix: String): Set<String> =
        prefs.all.keys.filter { it.startsWith(prefix) }.toSet()
}

/** 纯 JVM 内存实现（LSP 等价替代，供单元测试无 Android 依赖验证）。 */
class InMemoryKeyValueStore : KeyValueStore {
    private val map = LinkedHashMap<String, String>()

    @Synchronized override fun getString(key: String): String? = map[key]
    @Synchronized override fun putString(key: String, value: String) { map[key] = value }
    @Synchronized override fun remove(key: String) { map.remove(key) }
    @Synchronized override fun removeByPrefix(prefix: String) {
        map.keys.filter { it.startsWith(prefix) }.forEach { map.remove(it) }
    }
    @Synchronized override fun keysByPrefix(prefix: String): Set<String> =
        map.keys.filter { it.startsWith(prefix) }.toSet()
}
