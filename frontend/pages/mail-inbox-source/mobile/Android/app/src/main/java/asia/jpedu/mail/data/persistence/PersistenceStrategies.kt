package asia.jpedu.mail.data.persistence

import com.google.gson.Gson
import org.json.JSONObject
import java.lang.reflect.Type

/** ISP 接口隔离：基础持久化读写契约。 */
interface PersistenceStrategy<T> {
    fun load(): T?
    fun save(value: T)
    fun clear()
}

data class SettingsImportPreview(val schemaVersion: Int, val exportedAt: Long?, val totalKeys: Int, val changedKeys: Int, val sections: List<String>)

/** ISP 接口隔离：仅设置命名空间实现导入导出，缓存绝不实现。 */
interface ExportableSettings {
    fun exportJson(): String
    fun previewImport(payload: String): Result<SettingsImportPreview>
    fun importJson(payload: String): Result<Unit>
}

/** ISP 接口隔离：仅设置命名空间实现自适应备忘录撤销。 */
interface UndoableMemento {
    fun canUndo(): Boolean
    fun undo(): Boolean
    fun clearHistory()
}

/**
 * 策略一：设置存储策略（命名空间 `settings.*`）。
 * 组合持有 KeyValueStore 与 AdaptiveDeltaMemento（CRP）；
 * 导出直接打包同一命名空间，导入校验后写回同一命名空间；
 * 严格拒绝凭据字段进入设置存储与导出包。
 */
class SettingsStorageStrategy(
    private val store: KeyValueStore,
    private val defaultsProvider: () -> JSONObject = { JSONObject() },
    private val legacyLoader: (() -> JSONObject?)? = null,
    private val memento: AdaptiveDeltaMemento = AdaptiveDeltaMemento(),
    private val namespaceKey: String = SETTINGS_BUNDLE_KEY
) : PersistenceStrategy<JSONObject>, ExportableSettings, UndoableMemento {

    @Volatile private var cachedRoot: JSONObject? = null
    private val defaults: JSONObject by lazy { runCatching { defaultsProvider() }.getOrElse { JSONObject() } }

    @Synchronized
    private fun root(): JSONObject {
        cachedRoot?.let { return it }
        val raw = store.getString(namespaceKey)
        val loaded = if (!raw.isNullOrBlank()) {
            val parsed = runCatching { JSONObject(raw) }.getOrElse { JSONObject() }
            runCatching { legacyLoader?.invoke() }.getOrNull()?.let { mergeMissing(parsed, it) }
            mig(parsed); parsed
        } else {
            runCatching { legacyLoader?.invoke() }.getOrNull()?.also(::mig) ?: JSONObject()
        }
        cachedRoot = loaded
        return loaded
    }

    private fun mergedRoot(): JSONObject = deepCopy(defaults).also { mergeInto(it, root()) }

    @Synchronized
    override fun load(): JSONObject = JSONObject(root().toString())

    @Synchronized
    override fun save(value: JSONObject) {
        val clean = sanitize(value)
        clean.put("schemaVersion", SCHEMA_VERSION)
        cachedRoot = clean
        store.putString(namespaceKey, clean.toString())
    }

    @Synchronized
    override fun clear() {
        memento.recordBeforeBatchChange(
            oldValues = emptyMap(),
            totalLeafCount = countLeaves(root()),
            forceFullSnapshot = true,
            fullSnapshotProvider = { root().toString() }
        )
        val empty = JSONObject().put("schemaVersion", SCHEMA_VERSION)
        cachedRoot = empty
        store.remove(namespaceKey)
    }

    @Synchronized
    fun has(path: String): Boolean = find(root(), path) != null

    @Synchronized
    fun getInt(path: String, fallback: Int): Int =
        (find(root(), path) as? Number)?.toInt()
            ?: (find(defaults, path) as? Number)?.toInt()
            ?: fallback

    @Synchronized
    fun getIntOrNull(path: String): Int? =
        (find(root(), path) as? Number)?.toInt()
            ?: (find(defaults, path) as? Number)?.toInt()

    @Synchronized
    fun getDouble(path: String, fallback: Double): Double =
        (find(root(), path) as? Number)?.toDouble()
            ?: (find(defaults, path) as? Number)?.toDouble()
            ?: fallback

    @Synchronized
    fun getString(path: String, fallback: String): String =
        (find(root(), path) as? String)
            ?: (find(defaults, path) as? String)
            ?: fallback

    @Synchronized
    fun getBoolean(path: String, fallback: Boolean): Boolean =
        (find(root(), path) as? Boolean)
            ?: (find(defaults, path) as? Boolean)
            ?: fallback

    @Synchronized
    fun putPath(path: String, value: Any?) {
        if (isForbiddenPath(path)) return
        val r = root()
        val oldVal = find(r, path)
        if (oldVal == value) return
        memento.recordBeforeSingleChange(
            path = path,
            oldValue = oldVal,
            totalLeafCount = countLeaves(r).coerceAtLeast(countLeaves(defaults)),
            fullSnapshotProvider = { r.toString() }
        )
        writePath(r, path, value)
        r.put("schemaVersion", SCHEMA_VERSION)
        store.putString(namespaceKey, r.toString())
    }

    @Synchronized
    fun applyBatch(changes: Map<String, Any?>, forceFullSnapshot: Boolean = false) {
        val filtered = changes.filterKeys { !isForbiddenPath(it) }
        if (filtered.isEmpty()) return
        val r = root()
        val oldMap = LinkedHashMap<String, Any?>(filtered.size)
        for ((k, v) in filtered) {
            val prev = find(r, k)
            if (prev != v) oldMap[k] = prev
        }
        if (oldMap.isEmpty() && !forceFullSnapshot) return
        memento.recordBeforeBatchChange(
            oldValues = oldMap,
            totalLeafCount = countLeaves(r).coerceAtLeast(countLeaves(defaults)),
            forceFullSnapshot = forceFullSnapshot,
            fullSnapshotProvider = { r.toString() }
        )
        for ((k, v) in filtered) writePath(r, k, v)
        r.put("schemaVersion", SCHEMA_VERSION)
        store.putString(namespaceKey, r.toString())
    }

    @Synchronized
    fun removePath(path: String) = putPath(path, null)

    @Synchronized
    fun getBooleanEntry(parentPath: String, key: String): Boolean? =
        (find(root(), parentPath) as? JSONObject)?.opt(key) as? Boolean

    @Synchronized
    fun putEntry(parentPath: String, key: String, value: Any?) {
        if (isForbiddenPath(parentPath) || isForbiddenSegment(key)) return
        val r = root()
        val existingParent = find(r, parentPath) as? JSONObject
        val oldVal = existingParent?.opt(key)?.takeIf { it !== JSONObject.NULL }
        if (oldVal == value) return
        memento.recordBeforeBatchChange(
            oldValues = emptyMap(),
            totalLeafCount = countLeaves(r).coerceAtLeast(countLeaves(defaults)),
            forceFullSnapshot = true,
            fullSnapshotProvider = { mergedRoot().toString() }
        )
        if (value == null) {
            existingParent?.remove(key)
        } else {
            var cur = r
            for (seg in parentPath.split('.')) {
                cur = cur.optJSONObject(seg) ?: JSONObject().also { cur.put(seg, it) }
            }
            cur.put(key, value)
        }
        r.put("schemaVersion", SCHEMA_VERSION)
        store.putString(namespaceKey, r.toString())
    }

    @Synchronized
    override fun exportJson(): String {
        val clean = sanitize(mergedRoot())
        clean.put("schemaVersion", SCHEMA_VERSION)
        clean.put("exportedAt", System.currentTimeMillis())
        return clean.toString(2)
    }

    private fun parseVersion(parsed: JSONObject): Int {
        if (!parsed.has("schemaVersion")) return SCHEMA_VERSION
        val v = parsed.opt("schemaVersion")
        require(v is Number && v.toInt() in 1..SCHEMA_VERSION) { "不支持的配置版本: $v" }
        return v.toInt()
    }

    @Synchronized
    override fun previewImport(payload: String): Result<SettingsImportPreview> = runCatching {
        val parsed = JSONObject(payload.trim())
        val version = parseVersion(parsed)
        val exportedAt = parsed.optLong("exportedAt", 0L).takeIf { it > 0L }
        val clean = sanitize(parsed).also(::mig)
        val flatNew = LinkedHashMap<List<String>, Any?>()
        flattenLeaves(clean, emptyList(), flatNew)
        require(flatNew.isNotEmpty()) { "配置内容为空或不含可导入项" }
        val cur = sanitize(mergedRoot())
        var changed = 0
        for ((segs, v) in flatNew) {
            val curVal = findBySegments(cur, segs)
            val same = if (curVal is Number && v is Number) curVal.toDouble() == v.toDouble() else curVal?.toString() == v?.toString()
            if (!same) changed++
        }
        val ui = clean.optJSONObject("ui")
        val sections = buildList {
            if (ui != null && (ui.has("themeMode") || ui.has("defaultMailView") || ui.has("pageSize"))) add("外观与阅读")
            if (ui != null && (ui.has("navigationDrawerMode") || ui.has("navigationDrawerRatios") || ui.has("drawerScales") || ui.has("drawerMasks") || ui.has("overlayPreset") || ui.has("overlaySinkScale") || ui.has("overlayMaskAlpha") || ui.has("edgeTouchRatioPercent") || ui.has("edgeTouchSensitivity") || ui.has("edgeTouchDampingRatio") || ui.has("edgeTouchStiffness") || ui.has("predictiveBack") || ui.has("accountsPanelExpanded"))) add("侧栏与手势")
            if (clean.optJSONObject("pages")?.optJSONObject("edgeTouchPageRatioOverrides")?.let { it.length() > 0 } == true) add("单页边缘触控")
            if (clean.optJSONObject("backup")?.has("cloudBackupUrl") == true) add("云端备份")
            if (clean.has("notifications")) add("新邮件通知")
            if (isEmpty()) add("通用设置")
        }
        SettingsImportPreview(version, exportedAt, flatNew.size, changed, sections)
    }

    @Synchronized
    override fun importJson(payload: String): Result<Unit> = runCatching {
        val parsed = JSONObject(payload.trim())
        parseVersion(parsed)
        val clean = sanitize(parsed).also(::mig)
        require(countLeaves(clean) > 0) { "配置内容为空或不含可导入项" }
        val before = sanitize(mergedRoot())
        memento.recordBeforeBatchChange(
            oldValues = emptyMap(),
            totalLeafCount = countLeaves(before),
            forceFullSnapshot = true,
            fullSnapshotProvider = { before.toString() }
        )
        val merged = deepCopy(defaults).also { mergeInto(it, clean) }
        save(merged)
    }

    override fun canUndo(): Boolean = memento.canUndo()

    @Synchronized
    override fun undo(): Boolean {
        val entry = memento.popUndo() ?: return false
        when (entry) {
            is MementoEntry.DeltaEntry -> {
                val r = root()
                for ((path, oldVal) in entry.oldValues) writePath(r, path, oldVal)
                r.put("schemaVersion", SCHEMA_VERSION)
                store.putString(namespaceKey, r.toString())
            }
            is MementoEntry.FullSnapshot -> {
                val restored = runCatching { JSONObject(entry.snapshotJson) }.getOrElse { JSONObject() }
                cachedRoot = restored
                store.putString(namespaceKey, restored.toString())
            }
        }
        return true
    }

    override fun clearHistory() = memento.clear()

    private fun find(root: JSONObject, path: String): Any? {
        var cur: Any? = root
        for (seg in path.split('.')) {
            cur = (cur as? JSONObject)?.opt(seg) ?: return null
        }
        return if (cur === JSONObject.NULL) null else cur
    }

    private fun writePath(root: JSONObject, path: String, value: Any?) {
        val segs = path.split('.')
        if (segs.isEmpty()) return
        if (value == null) {
            var cur: JSONObject? = root
            for (seg in segs.dropLast(1)) cur = cur?.optJSONObject(seg) ?: return
            cur?.remove(segs.last())
            return
        }
        var cur = root
        for (seg in segs.dropLast(1)) {
            cur = cur.optJSONObject(seg) ?: JSONObject().also { cur.put(seg, it) }
        }
        cur.put(segs.last(), value)
    }

    private fun findBySegments(root: JSONObject, segs: List<String>): Any? {
        var cur: Any? = root
        for (seg in segs) {
            cur = (cur as? JSONObject)?.opt(seg) ?: return null
        }
        return if (cur === JSONObject.NULL) null else cur
    }

    private fun flattenLeaves(obj: JSONObject, prefix: List<String>, out: MutableMap<List<String>, Any?>) {
        val it = obj.keys()
        while (it.hasNext()) {
            val k = it.next()
            if (prefix.isEmpty() && (k == "schemaVersion" || k == "exportedAt")) continue
            val path = prefix + k
            val v = obj.opt(k)
            if (v is JSONObject) flattenLeaves(v, path, out) else if (v != null && v !== JSONObject.NULL) out[path] = v
        }
    }

    private fun countLeaves(obj: JSONObject): Int {
        var count = 0
        val it = obj.keys()
        while (it.hasNext()) {
            val k = it.next()
            if (k == "schemaVersion") continue
            val v = obj.opt(k)
            count += if (v is JSONObject) countLeaves(v) else 1
        }
        return count
    }

    private fun deepCopy(src: JSONObject): JSONObject = JSONObject(src.toString())

    private fun mergeInto(target: JSONObject, overlay: JSONObject) {
        val it = overlay.keys()
        while (it.hasNext()) {
            val k = it.next()
            val v = overlay.opt(k)
            val existing = target.opt(k)
            if (v is JSONObject && existing is JSONObject) mergeInto(existing, v)
            else if (v != null && v !== JSONObject.NULL) target.put(k, v)
        }
    }

    // 仅在首次冷读旧版 settings.bundle 时无损补齐未迁入的旧键，不覆盖已存在分支（避免导入/重置后复活旧值）。
    private fun mergeMissing(target: JSONObject, fallback: JSONObject) {
        val it = fallback.keys()
        while (it.hasNext()) {
            val k = it.next()
            val v = fallback.opt(k) ?: continue
            if (v === JSONObject.NULL) continue
            if (!target.has(k)) {
                target.put(k, if (v is JSONObject) deepCopy(v) else v)
            } else if (k == "ui" && v is JSONObject) {
                val curUi = target.optJSONObject("ui") ?: continue
                val uIt = v.keys()
                while (uIt.hasNext()) {
                    val uk = uIt.next()
                    if (!curUi.has(uk)) {
                        val uv = v.opt(uk)
                        if (uv != null && uv !== JSONObject.NULL) curUi.put(uk, if (uv is JSONObject) deepCopy(uv) else uv)
                    }
                }
            }
        }
    }

    private fun mig(r: JSONObject) {
        r.optJSONObject("ui")?.let { u -> "drawerMode:navigationDrawerMode,drawerRatios:navigationDrawerRatios,swipeLinePercent:edgeTouchRatioPercent,drawerSensitivity:edgeTouchSensitivity,springZeta:edgeTouchDampingRatio,springOmega:edgeTouchStiffness".split(",").forEach { val (o, n) = it.split(":"); if (!u.has(n)) u.opt(o)?.let { v -> u.put(n, v) }; u.remove(o) } }
        r.optJSONObject("pages")?.let { if (!it.has("edgeTouchPageRatioOverrides")) it.opt("swipeLinePercents")?.let { v -> it.put("edgeTouchPageRatioOverrides", v) }; it.remove("swipeLinePercents") }
    }

    private fun sanitize(src: JSONObject): JSONObject {
        val out = JSONObject()
        val it = src.keys()
        while (it.hasNext()) {
            val k = it.next()
            if (isForbiddenSegment(k)) continue
            val v = src.opt(k)
            if (v is JSONObject) out.put(k, sanitize(v))
            else if (v != null && v !== JSONObject.NULL) out.put(k, v)
        }
        return out
    }

    private fun isForbiddenPath(path: String): Boolean =
        path.split('.').any(::isForbiddenSegment)

    private fun isForbiddenSegment(seg: String): Boolean {
        val low = seg.lowercase()
        return low in FORBIDDEN_KEYS || low.startsWith("cache.")
    }

    companion object {
        const val SCHEMA_VERSION = 1
        const val SETTINGS_BUNDLE_KEY = "settings.bundle"
        private val FORBIDDEN_KEYS = setOf(
            "admin_password", "adminpassword", "address_jwt", "addressjwt",
            "custom_auth", "customauth", "saved_accounts", "savedaccounts",
            "password", "token", "jwt", "fcm_u", "secret",
            "device_corner", "devicecorner", "radius_dp", "radiusdp",
            "backup_token", "backuptoken", "exportedat", "prefsmigrated"
        )
    }
}

/** 页面缓存信封：统一承载 Schema 版本、写入时间戳、分页元数据与业务载荷。 */
data class CacheEnvelope<T>(
    val v: Int = 1,
    val savedAt: Long = 0L,
    val total: Int = 0,
    val hasMore: Boolean = false,
    val data: T
)

/**
 * 策略二：单键页面缓存策略（实现基础 PersistenceStrategy，严守 ISP 不实现导出与撤销）。
 */
class PageCacheStrategy<T>(
    private val store: KeyValueStore,
    private val gson: Gson,
    private val envelopeType: Type,
    private val key: String,
    private val schemaVersion: Int = 1,
    private val ttlMs: Long = DEFAULT_TTL_MS,
    private val legacyReader: (() -> CacheEnvelope<T>?)? = null
) : PersistenceStrategy<CacheEnvelope<T>> {

    override fun load(): CacheEnvelope<T>? {
        val raw = store.getString(key)
        if (!raw.isNullOrBlank()) {
            val env = runCatching { gson.fromJson<CacheEnvelope<T>>(raw, envelopeType) }.getOrNull()
            if (env != null && isValid(env)) return env
            store.remove(key)
            return null
        }
        return legacyReader?.invoke()?.takeIf(::isValid)
    }

    override fun save(value: CacheEnvelope<T>) {
        store.putString(key, gson.toJson(value))
    }

    override fun clear() {
        store.remove(key)
    }

    private fun isValid(env: CacheEnvelope<T>): Boolean =
        (env.data as Any?) != null && env.v == schemaVersion && env.savedAt > 0L && (System.currentTimeMillis() - env.savedAt) <= ttlMs

    companion object {
        const val DEFAULT_TTL_MS = 7L * 24 * 60 * 60 * 1000L
    }
}

/**
 * 统一页面缓存仓库（CRP 组合 KeyValueStore + MergeStrategy）：
 * 命名空间严格隔离：`cache.<accountKey>.<pageKey>[.<subKey>]`。
 * 登出/删号时调用 clearAccount(store, accountKey) 一键清除该账号全部 5 类页面缓存。
 */
class PageCacheRepository<T>(
    private val store: KeyValueStore,
    private val gson: Gson,
    private val envelopeType: Type,
    private val pageKey: String,
    val mergeStrategy: MergeStrategy<T>,
    private val schemaVersion: Int = 1,
    private val ttlMs: Long = PageCacheStrategy.DEFAULT_TTL_MS,
    private val maxBuckets: Int = 0,
    private val bucketed: Boolean = false
) {
    private fun keyPrefix(accountKey: String): String = "cache.$accountKey|$pageKey|"
    private fun fullKey(accountKey: String, subKey: String): String =
        if (bucketed || subKey.isNotEmpty()) "${keyPrefix(accountKey)}$subKey" else "cache.$accountKey|$pageKey"

    private fun strategyFor(
        accountKey: String,
        subKey: String = "",
        legacyReader: (() -> CacheEnvelope<T>?)? = null
    ) = PageCacheStrategy(store, gson, envelopeType, fullKey(accountKey, subKey), schemaVersion, ttlMs, legacyReader)

    fun load(
        accountKey: String,
        subKey: String = "",
        legacyReader: (() -> CacheEnvelope<T>?)? = null
    ): CacheEnvelope<T>? {
        if (accountKey.isBlank()) return null
        return strategyFor(accountKey, subKey, legacyReader).load()
    }

    fun loadAllBuckets(accountKey: String): Map<String, CacheEnvelope<T>> {
        if (accountKey.isBlank()) return emptyMap()
        val prefix = keyPrefix(accountKey)
        val out = LinkedHashMap<String, CacheEnvelope<T>>()
        for (k in store.keysByPrefix(prefix)) {
            val sub = k.removePrefix(prefix)
            strategyFor(accountKey, sub).load()?.let { out[sub] = it }
        }
        return out
    }

    fun save(
        accountKey: String,
        data: T,
        total: Int = 0,
        hasMore: Boolean = false,
        subKey: String = "",
        prune: Boolean = true,
        keepPredicate: (String) -> Boolean = { false }
    ) {
        if (accountKey.isBlank()) return
        strategyFor(accountKey, subKey).save(
            CacheEnvelope(v = schemaVersion, savedAt = System.currentTimeMillis(), total = total, hasMore = hasMore, data = data)
        )
        if (prune && maxBuckets > 0) pruneBuckets(accountKey, keepPredicate)
    }

    fun merge(cached: T?, fresh: T, ctx: MergeContext = MergeContext()): T =
        mergeStrategy.merge(cached, fresh, ctx)

    fun remove(accountKey: String, subKey: String = "") {
        if (accountKey.isBlank()) return
        strategyFor(accountKey, subKey).clear()
    }

    fun pruneBuckets(accountKey: String, keepPredicate: (String) -> Boolean = { false }) {
        if (accountKey.isBlank() || maxBuckets <= 0) return
        val all = loadAllBuckets(accountKey)
        if (all.size <= maxBuckets) return
        all.entries
            .filterNot { keepPredicate(it.key) }
            .sortedBy { it.value.savedAt }
            .take(all.size - maxBuckets)
            .forEach { remove(accountKey, it.key) }
    }

    companion object {
        fun clearAccount(store: KeyValueStore, accountKey: String) {
            if (accountKey.isNotBlank()) store.removeByPrefix("cache.$accountKey|")
        }
    }
}
