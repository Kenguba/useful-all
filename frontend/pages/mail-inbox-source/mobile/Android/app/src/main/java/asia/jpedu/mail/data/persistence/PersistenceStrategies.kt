package asia.jpedu.mail.data.persistence

import asia.jpedu.mail.patterns.gesture.DrawerSpec
import asia.jpedu.mail.patterns.gesture.FollowDrawerMode
import com.google.gson.Gson
import org.json.JSONArray
import org.json.JSONObject
import java.lang.reflect.Type
import java.time.Instant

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
 * 内部存储与备份格式完全同构（外部分组+组内一层扁平），零双向转换；
 * 严格拒绝凭据字段进入设置存储与导出包。
 */
class SettingsStorageStrategy(
    private val store: KeyValueStore,
    private val defaultsProvider: () -> JSONObject = { JSONObject() },
    private val memento: AdaptiveDeltaMemento = AdaptiveDeltaMemento(),
    private val namespaceKey: String = SETTINGS_BUNDLE_KEY
) : PersistenceStrategy<JSONObject>, ExportableSettings, UndoableMemento {

    @Volatile private var cachedRoot: JSONObject? = null
    private val defaults: JSONObject by lazy { runCatching { defaultsProvider() }.getOrElse { JSONObject() } }

    @Synchronized
    private fun root(): JSONObject = cachedRoot ?: (
        store.getString(namespaceKey)?.takeIf { it.isNotBlank() }?.let { runCatching { JSONObject(it) }.getOrNull() } ?: JSONObject()
    ).also { cachedRoot = it }

    private fun mergedRoot(): JSONObject = JSONObject(defaults.toString()).also { mergeInto(it, root()) }

    @Synchronized override fun load(): JSONObject = JSONObject(root().toString())

    @Synchronized
    override fun save(value: JSONObject) {
        val clean = sanitize(value).put("schemaVersion", SCHEMA_VERSION)
        store.putString(namespaceKey, clean.toString())
        cachedRoot = clean
    }

    @Synchronized
    override fun clear() {
        memento.recordBeforeBatchChange(emptyMap(), countLeaves(root()), true) { root().toString() }
        store.remove(namespaceKey)
        cachedRoot = JSONObject().put("schemaVersion", SCHEMA_VERSION)
    }

    @Synchronized fun has(path: String): Boolean = find(root(), path) != null
    @Synchronized fun getInt(path: String, fallback: Int): Int = (find(root(), path) as? Number)?.toInt() ?: (find(defaults, path) as? Number)?.toInt() ?: fallback
    @Synchronized fun getIntOrNull(path: String): Int? = (find(root(), path) as? Number)?.toInt() ?: (find(defaults, path) as? Number)?.toInt()
    @Synchronized fun getDouble(path: String, fallback: Double): Double = (find(root(), path) as? Number)?.toDouble() ?: (find(defaults, path) as? Number)?.toDouble() ?: fallback
    @Synchronized fun getString(path: String, fallback: String): String = (find(root(), path) as? String) ?: (find(defaults, path) as? String) ?: fallback
    @Synchronized fun getBoolean(path: String, fallback: Boolean): Boolean = (find(root(), path) as? Boolean) ?: (find(defaults, path) as? Boolean) ?: fallback

    @Synchronized
    fun putPath(path: String, value: Any?) {
        if (isForbiddenPath(path)) return
        val r = root()
        val oldVal = find(r, path)
        if (oldVal == value) return
        memento.recordBeforeSingleChange(path, oldVal, countLeaves(r).coerceAtLeast(countLeaves(defaults))) { r.toString() }
        val next = JSONObject(r.toString()).also { writePath(it, path, value); it.put("schemaVersion", SCHEMA_VERSION) }
        store.putString(namespaceKey, next.toString())
        cachedRoot = next
    }

    @Synchronized
    fun applyBatch(changes: Map<String, Any?>, forceFullSnapshot: Boolean = false) {
        val filtered = changes.filterKeys { !isForbiddenPath(it) }
        if (filtered.isEmpty()) return
        val r = root()
        val oldMap = LinkedHashMap<String, Any?>(filtered.size)
        for ((k, v) in filtered) { val prev = find(r, k); if (prev != v) oldMap[k] = prev }
        if (oldMap.isEmpty() && !forceFullSnapshot) return
        memento.recordBeforeBatchChange(oldMap, countLeaves(r).coerceAtLeast(countLeaves(defaults)), forceFullSnapshot) { r.toString() }
        val next = JSONObject(r.toString()).also { for ((k, v) in filtered) writePath(it, k, v); it.put("schemaVersion", SCHEMA_VERSION) }
        store.putString(namespaceKey, next.toString())
        cachedRoot = next
    }

    @Synchronized fun removePath(path: String) = putPath(path, null)
    @Synchronized fun getBooleanEntry(group: String, key: String): Boolean? = root().optJSONObject(group)?.opt(key) as? Boolean

    @Synchronized
    fun putEntry(group: String, key: String, value: Any?) {
        if (isForbiddenSegment(group) || isForbiddenKey(group, key)) return
        val r = root()
        val oldVal = r.optJSONObject(group)?.opt(key)?.takeIf { it !== JSONObject.NULL }
        if (oldVal == value) return
        memento.recordBeforeBatchChange(emptyMap(), countLeaves(r).coerceAtLeast(countLeaves(defaults)), true) { mergedRoot().toString() }
        val next = JSONObject(r.toString())
        val grp = next.optJSONObject(group)
        if (value == null) grp?.remove(key) else (grp ?: JSONObject().also { next.put(group, it) }).put(key, value)
        next.put("schemaVersion", SCHEMA_VERSION)
        store.putString(namespaceKey, next.toString())
        cachedRoot = next
    }

    @Synchronized
    override fun exportJson(): String {
        val s = sanitize(mergedRoot()).apply { remove("schemaVersion") }
        return JSONObject().put("schemaVersion", SCHEMA_VERSION).put("appId", APP_ID)
            .put("exportedAt", Instant.now().toString()).put("settings", s).toString(2)
    }

    private fun parseBackup(payload: String): Triple<Int, Long, JSONObject> {
        val parsed = JSONObject(payload.trim())
        val v = parsed.opt("schemaVersion")
        require(v is Number && v.toInt() == SCHEMA_VERSION) { "不支持的配置版本: $v" }
        val appId = parsed.opt("appId") as? String
        require(appId in ALLOWED_APP_IDS) { "不支持的应用标识: $appId" }
        val ts = (parsed.opt("exportedAt") as? String)?.takeIf { it.isNotBlank() } ?: error("缺少导出时间")
        val exportedAt = runCatching { Instant.parse(ts).toEpochMilli() }.getOrElse { error("导出时间格式无效") }
        val raw = parsed.optJSONObject("settings") ?: error("缺少 settings 分组对象")
        val out = JSONObject()
        val groups = if (appId == ANKI_APP_ID) listOf("drawer") else ALLOWED_GROUPS
        for (g in groups) {
            val src = raw.optJSONObject(g) ?: continue
            val dst = JSONObject()
            val it = src.keys()
            while (it.hasNext()) {
                val k = it.next()
                if (isForbiddenKey(g, k)) continue
                val rv = src.opt(k) ?: continue
                if (rv === JSONObject.NULL || rv is JSONObject || rv is JSONArray) continue
                validateEntry(g, k, rv)?.let { dst.put(k, it) }
            }
            if (dst.length() > 0) out.put(g, dst)
        }
        require(countLeaves(out) > 0) { "配置内容为空或不含可导入项" }
        return Triple(v.toInt(), exportedAt, out)
    }

    private fun num(v: Any?) = (v as? Number)?.toDouble()?.takeIf { it.isFinite() }?.toInt()
    private fun fl(v: Any?) = (v as? Number)?.toFloat() ?: Float.NaN

    private fun validateEntry(g: String, k: String, v: Any): Any? = when (g) {
        "drawer" -> when {
            k == "navigationDrawerMode" -> FollowDrawerMode.fromKey(v as? String).key
            k == "navigationDrawerRatioFullPage" || k == "navigationDrawerRatioOverlay" || k == "navigationDrawerRatioPush" -> {
                val def = if (k.endsWith("FullPage")) 100 else 90
                num(v)?.let { if (it == 0) def else it.coerceIn(1, 100) } ?: def
            }
            k == "overlayPreset" -> if (v == DrawerSpec.P_DEEP) DrawerSpec.P_DEEP else DrawerSpec.P_SHALLOW
            k == "overlaySinkScale" -> DrawerSpec.clampScale(fl(v)).toDouble()
            k == "overlayMaskAlpha" -> DrawerSpec.clampMask(fl(v)).toDouble()
            k == "drawerScaleFullPage" || k == "drawerScalePush" -> DrawerSpec.clampScale(fl(v), DrawerSpec.PLAIN.overlayScale).toDouble()
            k == "drawerMaskFullPage" || k == "drawerMaskPush" -> DrawerSpec.clampMask(fl(v), DrawerSpec.PLAIN.overlayMask).toDouble()
            k == "edgeTouchRatioPercent" -> num(v)?.coerceIn(0, 100) ?: 30
            k == "edgeTouchSensitivity" -> num(v)?.coerceIn(0, 100) ?: 100
            k == "edgeTouchDampingRatio" -> DrawerSpec.clampZeta(fl(v)).toDouble()
            k == "edgeTouchStiffness" -> DrawerSpec.clampOmega(fl(v)).toDouble()
            k.startsWith(PAGE_PFX) && k.removePrefix(PAGE_PFX) in JMAIL_PAGES -> num(v)?.coerceIn(0, 100)
            else -> null
        }
        "ui" -> when (k) {
            "themeMode" -> if (v is String && v in THEME_MODES) v else "SYSTEM"
            "defaultMailView" -> if (v is String && v in MAIL_VIEWS) v else "HTML"
            "pageSize" -> num(v)?.coerceIn(10, 50) ?: 20
            "accountsPanelExpanded", "predictiveBack" -> v as? Boolean
            else -> null
        }
        "backup" -> if (k == "cloudBackupUrl" && v is String) v.trim().trimEnd('/').takeIf { it.startsWith("https://") } else null
        "notifications" -> if ((k == "defaultEnabled" || k.startsWith("account_")) && v is Boolean) v else null
        "data" -> if (v is Boolean || v is String || (v is Number && v.toDouble().isFinite())) v else null
        else -> null
    }

    @Synchronized
    override fun previewImport(payload: String): Result<SettingsImportPreview> = runCatching {
        val (version, exportedAt, clean) = parseBackup(payload)
        val flatNew = LinkedHashMap<List<String>, Any?>()
        flattenLeaves(clean, emptyList(), flatNew)
        val cur = sanitize(mergedRoot())
        var changed = 0
        for ((segs, v) in flatNew) {
            val curVal = findBySegments(cur, segs)
            val same = if (curVal is Number && v is Number) curVal.toDouble() == v.toDouble() else curVal?.toString() == v?.toString()
            if (!same) changed++
        }
        val sections = buildList {
            if (clean.has("ui")) add("外观与阅读")
            if (clean.has("drawer")) add("侧栏与手势")
            if (clean.has("backup")) add("云端备份")
            if (clean.has("notifications")) add("新邮件通知")
            if (isEmpty()) add("通用设置")
        }
        SettingsImportPreview(version, exportedAt, flatNew.size, changed, sections)
    }

    @Synchronized
    override fun importJson(payload: String): Result<Unit> = runCatching {
        val (_, _, clean) = parseBackup(payload)
        val before = sanitize(mergedRoot())
        memento.recordBeforeBatchChange(emptyMap(), countLeaves(before), true) { before.toString() }
        save(JSONObject(before.toString()).also { mergeInto(it, clean) })
    }

    override fun canUndo(): Boolean = memento.canUndo()

    @Synchronized
    override fun undo(): Boolean {
        val entry = memento.popUndo() ?: return false
        when (entry) {
            is MementoEntry.DeltaEntry -> {
                val next = JSONObject(root().toString()).also {
                    for ((p, old) in entry.oldValues) writePath(it, p, old)
                    it.put("schemaVersion", SCHEMA_VERSION)
                }
                store.putString(namespaceKey, next.toString())
                cachedRoot = next
            }
            is MementoEntry.FullSnapshot -> {
                val restored = runCatching { JSONObject(entry.snapshotJson) }.getOrElse { JSONObject() }
                store.putString(namespaceKey, restored.toString())
                cachedRoot = restored
            }
        }
        return true
    }

    override fun clearHistory() = memento.clear()

    private fun find(root: JSONObject, path: String): Any? = findBySegments(root, path.split('.'))

    private fun findBySegments(root: JSONObject, segs: List<String>): Any? {
        var cur: Any? = root
        for (seg in segs) cur = (cur as? JSONObject)?.opt(seg) ?: return null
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
        for (seg in segs.dropLast(1)) cur = cur.optJSONObject(seg) ?: JSONObject().also { cur.put(seg, it) }
        cur.put(segs.last(), value)
    }

    private fun flattenLeaves(obj: JSONObject, prefix: List<String>, out: MutableMap<List<String>, Any?>) {
        val it = obj.keys()
        while (it.hasNext()) {
            val k = it.next()
            if (prefix.isEmpty() && (k == "schemaVersion" || k == "exportedAt")) continue
            val v = obj.opt(k)
            if (v is JSONObject) flattenLeaves(v, prefix + k, out)
            else if (v != null && v !== JSONObject.NULL) out[prefix + k] = v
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

    private fun sanitize(src: JSONObject, group: String? = null): JSONObject {
        val out = JSONObject()
        val it = src.keys()
        while (it.hasNext()) {
            val k = it.next()
            if (if (group == null) isForbiddenSegment(k) else isForbiddenKey(group, k)) continue
            val v = src.opt(k)
            if (v is JSONObject) out.put(k, sanitize(v, k))
            else if (v != null && v !== JSONObject.NULL) out.put(k, v)
        }
        return out
    }

    private fun isForbiddenKey(group: String, key: String): Boolean =
        !(group == "notifications" && key.startsWith("account_")) && isForbiddenSegment(key)

    private fun isForbiddenPath(path: String): Boolean = path.split('.').any(::isForbiddenSegment)

    private fun isForbiddenSegment(seg: String): Boolean {
        val low = seg.lowercase()
        return FORBIDDEN_PREFIXES.any(low::startsWith) || low.replace("_", "").let { n -> FORBIDDEN_TOKENS.any(n::contains) }
    }

    companion object {
        const val SCHEMA_VERSION = 1
        const val APP_ID = "asia.jpedu.mail"
        const val ANKI_APP_ID = "asia.jpedu.anki"
        const val SETTINGS_BUNDLE_KEY = "settings.bundle"
        private const val PAGE_PFX = "edgeTouchPageRatioOverrides_"
        private val ALLOWED_APP_IDS = setOf(APP_ID, ANKI_APP_ID)
        private val ALLOWED_GROUPS = listOf("drawer", "ui", "backup", "notifications", "data")
        private val JMAIL_PAGES = setOf("all_mail", "starred", "sent", "spam", "trash", "unknown_mails", "mailboxes")
        private val THEME_MODES = setOf("SYSTEM", "LIGHT", "DARK")
        private val MAIL_VIEWS = setOf("HTML", "TEXT")
        private val FORBIDDEN_PREFIXES = listOf("cache.", "tmp.", "internal.", "sync_")
        private val FORBIDDEN_TOKENS = setOf(
            "hkey", "username", "password", "token", "jwt", "secret", "cookie", "auth",
            "credential", "apikey", "savedaccounts", "fcmu", "devicecorner", "radiusdp",
            "exportedat", "prefsmigrated", "customsyncuri", "customsynccertificate", "deckpath", "analyticsoptin"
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
