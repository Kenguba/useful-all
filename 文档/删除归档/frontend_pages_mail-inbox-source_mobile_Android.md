# 删除归档：frontend/pages/mail-inbox-source/mobile/Android/

> 源目录现路径：`frontend/pages/mail-inbox-source/mobile/Android/`
> 规则：本归档不参与运行、不被加载、不计入生产代码量；原文逐字留存，恢复时按每条的原位置锚点（前后相邻元素）原位放回。
> 「删除字节」口径：所存原文自身 UTF-8 字节数（不含外围代码块围栏换行）。
> 覆盖范围：A1 历史漏归档补登（`c7545a203`、`8815d4c5e`、`053bb3a4e`、`042c27cb8`）+ `jmail1229` 批 1 安全删除（`D-A1`~`D-A7`、`A2`、`A3-3`、`A4-1`、`A5`）。
> 说明：`8815d4c5e` 为中短名统一替换提交，`053bb3a4e`/`042c27cb8` 含结构重构替换行；按「补齐历史删除留痕、不混生产账」口径逐 hunk 全存其 `-` 原文，恢复或追溯均完整可查。


## app/build.gradle.kts

### [A1-042c27cb8-1] 历史删除补登（`042c27cb8`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `042c27cb8`（26.12.25-00002R 前驱）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `dependencies {` 区域（原提交 `042c27cb8` 删除段，恢复时结合 `git show 042c27cb8` 上下文原位放回）
- **删除原因**：jmail1225 性能优化与 bug 修复（历史提交漏归档，2026-12-29 补登）
- **删除字节**：136 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    implementation("androidx.navigation:navigation-compose:2.8.4")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
```

### [A1-042c27cb8-2] 历史删除补登（`042c27cb8`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `042c27cb8`（26.12.25-00002R 前驱）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `dependencies {` 区域（原提交 `042c27cb8` 删除段，恢复时结合 `git show 042c27cb8` 上下文原位放回）
- **删除原因**：jmail1225 性能优化与 bug 修复（历史提交漏归档，2026-12-29 补登）
- **删除字节**：238 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    // WebView enhancements
    implementation("androidx.webkit:webkit:1.12.1")

    implementation("androidx.fragment:fragment-ktx:1.8.5")
// CI rebuild marker 2026-12-06: repackage after ken reported install failure on previous download
```

## app/src/main/assets/jm_settings.json

### [A1-053bb3a4e-1] 历史删除补登（`053bb3a4e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `053bb3a4e`（26.12.25-00001R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：文件内 `053bb3a4e` 删除段（恢复时结合 `git show 053bb3a4e` 上下文原位放回）
- **删除原因**：id609 分组一层同构不兼容旧版（历史提交漏归档，2026-12-29 补登）
- **删除字节**：323 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```json
  "ui": {
    "themeMode": "SYSTEM",
    "defaultMailView": "HTML",
    "pageSize": 20,
    "navigationDrawerRatios": {
      "full_page": 100,
      "overlay": 90,
      "push": 90
    },
    "edgeTouchStiffness": 14.0,
  "pages": {
    "edgeTouchPageRatioOverrides": {}
  },
    "defaultEnabled": true,
    "accounts": {}
```

## app/src/main/java/asia/jpedu/mail/MainActivity.kt

### [A1-042c27cb8-3] 历史删除补登（`042c27cb8`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `042c27cb8`（26.12.25-00002R 前驱）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class MainActivity : ComponentActivity() {` 区域（原提交 `042c27cb8` 删除段，恢复时结合 `git show 042c27cb8` 上下文原位放回）
- **删除原因**：jmail1225 性能优化与 bug 修复（历史提交漏归档，2026-12-29 补登）
- **删除字节**：192 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin

// build trigger: 18.1+18.2 release 26.12.07-00010R

// build trigger: jmail fix23 version bump to 26.12.07-00012R (comment only)

// fix19 build retrigger: version bump past 00014R collision
```

## app/src/main/java/asia/jpedu/mail/data/local/JmSettingsStore.kt

### [A1-053bb3a4e-2] 历史删除补登（`053bb3a4e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `053bb3a4e`（26.12.25-00001R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：文件内 `053bb3a4e` 删除段（恢复时结合 `git show 053bb3a4e` 上下文原位放回）
- **删除原因**：id609 分组一层同构不兼容旧版（历史提交漏归档，2026-12-29 补登）
- **删除字节**：665 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
import android.content.SharedPreferences
import asia.jpedu.mail.patterns.gesture.FollowDrawerMode
import java.io.File
// 底层与页面缓存共享同一 KeyValueStore（按 settings.* vs cache.<acct>.* 命名空间分离），
// 构造与 init 阶段零写盘；首次读取无损兼容旧 filesDir/jm_settings.json 与旧 notifPrefs 键。
class JmSettingsStore(
    context: Context,
    store: KeyValueStore? = null,
    private val legacyNotifPrefs: SharedPreferences? = null,
    private val legacyPrefsProvider: (() -> SharedPreferences)? = null
) : ExportableSettings, UndoableMemento {

    private val legacyFile = File(app.filesDir, "jm_settings.json")
```

### [A1-053bb3a4e-3] 历史删除补登（`053bb3a4e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `053bb3a4e`（26.12.25-00001R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class JmSettingsStore(` 区域（原提交 `053bb3a4e` 删除段，恢复时结合 `git show 053bb3a4e` 上下文原位放回）
- **删除原因**：id609 分组一层同构不兼容旧版（历史提交漏归档，2026-12-29 补登）
- **删除字节**：3,513 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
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
```

### [A1-053bb3a4e-4] 历史删除补登（`053bb3a4e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `053bb3a4e`（26.12.25-00001R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class JmSettingsStore(` 区域（原提交 `053bb3a4e` 删除段，恢复时结合 `git show 053bb3a4e` 上下文原位放回）
- **删除原因**：id609 分组一层同构不兼容旧版（历史提交漏归档，2026-12-29 补登）
- **删除字节**：217 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    fun getBooleanEntry(parentPath: String, key: String): Boolean? = strategy.getBooleanEntry(parentPath, key)
    fun putEntry(parentPath: String, key: String, value: Any?) = strategy.putEntry(parentPath, key, value)
```

### [D-A5-import] jmail1229 批 1 删除

- **归档日期**：2026-12-29
- **批次与版本**：jmail1229 批 1（基线 `8b7606b8d`）
- **状态**：已归档
- **原位置锚点**：位于 `import asia.jpedu.mail.data.persistence.SharedPrefsKeyValueStore` 之后、`import org.json.JSONObject` 之前
- **删除原因**：移除死接口 `UndoableMemento` 实现声明（保留 `fun undo(): Boolean = strategy.undo()`）
- **删除字节**：55 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
import asia.jpedu.mail.data.persistence.UndoableMemento
```

### [D-A5-methods] jmail1229 批 1 删除

- **归档日期**：2026-12-29
- **批次与版本**：jmail1229 批 1（基线 `8b7606b8d`）
- **状态**：已归档
- **原位置锚点**：位于 `override fun importJson(payload: String)` 之后、`override fun undo(): Boolean` 与 `companion object` 之间
- **删除原因**：`canUndo()` 与 `clearHistory()` 外部 0 消费（保留 `fun undo(): Boolean = strategy.undo()`）
- **删除字节**：165 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    override fun canUndo(): Boolean = strategy.canUndo()
    override fun undo(): Boolean = strategy.undo()
    override fun clearHistory() = strategy.clearHistory()
```

## app/src/main/java/asia/jpedu/mail/data/local/SessionStore.kt

### [A1-8815d4c5e-1] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class SessionStore(context: Context) {` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：2,441 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    fun edgePct() = jmSettings.getInt("ui.edgeTouchRatioPercent", 30).coerceIn(0, 100)
    fun setEdgePct(v: Int) { jmSettings.put("ui.edgeTouchRatioPercent", v.coerceIn(0, 100)) }
    fun edgePct(pageKey: String): Int? = jmSettings.getIntOrNull("pages.edgeTouchPageRatioOverrides." + pageKey)?.coerceIn(0, 100)
    fun setEdgePct(pageKey: String, v: Int) { jmSettings.put("pages.edgeTouchPageRatioOverrides." + pageKey, v.coerceIn(0, 100)) }
    fun clearEdgePct(pageKey: String) { jmSettings.remove("pages.edgeTouchPageRatioOverrides." + pageKey) }
    fun edgePcts(): Map<String, Int> = SL_PAGES.mapNotNull { k -> edgePct(k)?.let { v -> k to v } }.toMap()
    fun navMode() = FollowDrawerMode.fromKey(jmSettings.getString("ui.navigationDrawerMode", FollowDrawerMode.FullPage.key)).key
    fun setNavMode(v: String) { jmSettings.put("ui.navigationDrawerMode", FollowDrawerMode.fromKey(v).key) }
    fun navRatio(modeKey: String): Int {
    fun setNavRatio(modeKey: String, v: Int) { jmSettings.put("ui.navigationDrawerRatios." + modeKey, v.coerceIn(1, 100)) }
        val s = DrawerSpec.clampScale(jmSettings.getDouble(if (ov) "ui.overlaySinkScale" else "ui.drawerScales.$k", def.scale.toDouble()).toFloat(), def.scale)
        val m = DrawerSpec.clampMask(jmSettings.getDouble(if (ov) "ui.overlayMaskAlpha" else "ui.drawerMasks.$k", def.mask.toDouble()).toFloat(), def.mask)
        return OverlayConfig(def.preset, s, m)
        val s = DrawerSpec.clampScale(scale, def.scale); val m = DrawerSpec.clampMask(mask, def.mask)
        jmSettings.applyBatch(if (ov) mapOf("ui.overlayPreset" to def.preset, "ui.overlaySinkScale" to s.toDouble(), "ui.overlayMaskAlpha" to m.toDouble()) else mapOf("ui.drawerScales.$k" to s.toDouble(), "ui.drawerMasks.$k" to m.toDouble()))
        return OverlayConfig(def.preset, s, m)
    fun edgeSens(): Int = jmSettings.getInt("ui.edgeTouchSensitivity", 100).coerceIn(0, 100)
    fun setEdgeSens(v: Int) { jmSettings.put("ui.edgeTouchSensitivity", v.coerceIn(0, 100)) }
    fun zeta(): Float = DrawerSpec.clampZeta(jmSettings.getDouble("ui.edgeTouchDampingRatio", 0.88).toFloat())
    fun setZeta(v: Float) { jmSettings.put("ui.edgeTouchDampingRatio", DrawerSpec.clampZeta(v).toDouble()) }
    fun omega(): Float = DrawerSpec.clampOmega(jmSettings.getDouble("ui.edgeTouchStiffness", 14.0).toFloat())
    fun setOmega(v: Float) { jmSettings.put("ui.edgeTouchStiffness", DrawerSpec.clampOmega(v).toDouble()) }
```

### [A1-053bb3a4e-5] 历史删除补登（`053bb3a4e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `053bb3a4e`（26.12.25-00001R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class SessionStore(context: Context) {` 区域（原提交 `053bb3a4e` 删除段，恢复时结合 `git show 053bb3a4e` 上下文原位放回）
- **删除原因**：id609 分组一层同构不兼容旧版（历史提交漏归档，2026-12-29 补登）
- **删除字节**：80 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    private val jmSettings = JmSettingsStore(app, kvStore, notifPrefs) { prefs }
```

### [A1-053bb3a4e-6] 历史删除补登（`053bb3a4e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `053bb3a4e`（26.12.25-00001R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class SessionStore(context: Context) {` 区域（原提交 `053bb3a4e` 删除段，恢复时结合 `git show 053bb3a4e` 上下文原位放回）
- **删除原因**：id609 分组一层同构不兼容旧版（历史提交漏归档，2026-12-29 补登）
- **删除字节**：3,256 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    fun isAccountNotifEnabled(k: String) = jmSettings.getBooleanEntry("notifications.accounts", k) ?: defaultAccountNotifEnabled()
    fun setAccountNotifEnabled(k: String, v: Boolean) { jmSettings.putEntry("notifications.accounts", k, v) }
    fun clearAccountNotifPref(k: String) { jmSettings.putEntry("notifications.accounts", k, null); notifPrefs.edit().remove(KEY_NA + k).apply() }
    fun edgePercent() = jmSettings.getInt("ui.edgeTouchRatioPercent", 30).coerceIn(0, 100)
    fun setEdgePercent(v: Int) { jmSettings.put("ui.edgeTouchRatioPercent", v.coerceIn(0, 100)) }
    fun edgePercent(pageKey: String): Int? = jmSettings.getIntOrNull("pages.edgeTouchPageRatioOverrides." + pageKey)?.coerceIn(0, 100)
    fun setEdgePercent(pageKey: String, v: Int) { jmSettings.put("pages.edgeTouchPageRatioOverrides." + pageKey, v.coerceIn(0, 100)) }
    fun clearEdgePercent(pageKey: String) { jmSettings.remove("pages.edgeTouchPageRatioOverrides." + pageKey) }
    fun drawerMode() = FollowDrawerMode.fromKey(jmSettings.getString("ui.navigationDrawerMode", FollowDrawerMode.FullPage.key)).key
    fun setDrawerMode(v: String) { jmSettings.put("ui.navigationDrawerMode", FollowDrawerMode.fromKey(v).key) }
        val def = FollowDrawerMode.fromKey(modeKey).defaultRatio
        val v = jmSettings.getInt("ui.navigationDrawerRatios." + modeKey, def)
        return if (v == 0) def else v.coerceIn(1, 100)
    fun setDrawerRatio(modeKey: String, v: Int) { jmSettings.put("ui.navigationDrawerRatios." + modeKey, v.coerceIn(1, 100)) }
        val k = FollowDrawerMode.fromKey(modeKey).key; val ov = k == FollowDrawerMode.Overlay.key
        val def = if (ov) DrawerSpec.preset(jmSettings.getString("ui.overlayPreset", DrawerSpec.P_SHALLOW)) else DrawerSpec.PLAIN
        val s = DrawerSpec.clampScale(jmSettings.getDouble(if (ov) "ui.overlaySinkScale" else "ui.drawerScales.$k", def.overlayScale.toDouble()).toFloat(), def.overlayScale)
        val m = DrawerSpec.clampMask(jmSettings.getDouble(if (ov) "ui.overlayMaskAlpha" else "ui.drawerMasks.$k", def.overlayMask.toDouble()).toFloat(), def.overlayMask)
        val k = FollowDrawerMode.fromKey(modeKey).key; val ov = k == FollowDrawerMode.Overlay.key
        val def = if (ov) DrawerSpec.preset(preset ?: jmSettings.getString("ui.overlayPreset", DrawerSpec.P_SHALLOW)) else DrawerSpec.PLAIN
        jmSettings.applyBatch(if (ov) mapOf("ui.overlayPreset" to def.overlayPreset, "ui.overlaySinkScale" to s.toDouble(), "ui.overlayMaskAlpha" to m.toDouble()) else mapOf("ui.drawerScales.$k" to s.toDouble(), "ui.drawerMasks.$k" to m.toDouble()))
    fun edgeSensitivity(): Int = jmSettings.getInt("ui.edgeTouchSensitivity", 100).coerceIn(0, 100)
    fun setEdgeSensitivity(v: Int) { jmSettings.put("ui.edgeTouchSensitivity", v.coerceIn(0, 100)) }
    fun edgeDamping(): Float = DrawerSpec.clampZeta(jmSettings.getDouble("ui.edgeTouchDampingRatio", 0.88).toFloat())
    fun setEdgeDamping(v: Float) { jmSettings.put("ui.edgeTouchDampingRatio", DrawerSpec.clampZeta(v).toDouble()) }
    fun edgeStiffness(): Float = DrawerSpec.clampOmega(jmSettings.getDouble("ui.edgeTouchStiffness", 14.0).toFloat())
    fun setEdgeStiffness(v: Float) { jmSettings.put("ui.edgeTouchStiffness", DrawerSpec.clampOmega(v).toDouble()) }
```

### [A1-053bb3a4e-7] 历史删除补登（`053bb3a4e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `053bb3a4e`（26.12.25-00001R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class SessionStore(context: Context) {` 区域（原提交 `053bb3a4e` 删除段，恢复时结合 `git show 053bb3a4e` 上下文原位放回）
- **删除原因**：id609 分组一层同构不兼容旧版（历史提交漏归档，2026-12-29 补登）
- **删除字节**：150 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
        private val ML = Any(); internal const val KEY_NA = "notif|"
        internal const val KEY_PREF_NOTIF_ENABLED = "pref_new_mail_notif_enabled"
```

### [A1-053bb3a4e-8] 历史删除补登（`053bb3a4e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `053bb3a4e`（26.12.25-00001R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class SessionStore(context: Context) {` 区域（原提交 `053bb3a4e` 删除段，恢复时结合 `git show 053bb3a4e` 上下文原位放回）
- **删除原因**：id609 分组一层同构不兼容旧版（历史提交漏归档，2026-12-29 补登）
- **删除字节**：276 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
        internal const val KEY_PREF_THEME = "pref_theme_mode"
        internal const val KEY_PREF_DEFAULT_VIEW = "pref_default_mail_view"
        internal const val KEY_PREF_PAGE_SIZE = "pref_page_size"
        internal const val KEY_CLOUD_BACKUP_URL = "pref_cloud_backup_url"
```

### [A1-042c27cb8-4] 历史删除补登（`042c27cb8`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `042c27cb8`（26.12.25-00002R 前驱）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class SessionStore(context: Context) {` 区域（原提交 `042c27cb8` 删除段，恢复时结合 `git show 042c27cb8` 上下文原位放回）
- **删除原因**：jmail1225 性能优化与 bug 修复（历史提交漏归档，2026-12-29 补登）
- **删除字节**：350 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    private val adminUsersRepo = PageCacheRepository<List<AdminUserItemDto>>(
    )
    private val adminUserAddrsRepo = PageCacheRepository<List<AdminUserBoundAddressDto>>(
    )
    private val addressBookRepo = PageCacheRepository<List<AddressItemDto>>(
    )
    private val senderBalancesRepo = PageCacheRepository<List<AddressSenderDto>>(
    )
```

### [D-A4] jmail1229 批 1 删除

- **归档日期**：2026-12-29
- **批次与版本**：jmail1229 批 1（基线 `8b7606b8d`）
- **状态**：已归档
- **原位置锚点**：位于 `fun importSettingsJson(payload: String)` 之后、`fun undoSettings(): Boolean` 之前
- **删除原因**：仅被 D-A3 死函数调用，同步删除后 0 引用
- **删除字节**：57 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    fun canUndoSettings(): Boolean = jmSettings.canUndo()
```

## app/src/main/java/asia/jpedu/mail/data/persistence/AdaptiveDeltaMemento.kt

### [D-A7] jmail1229 批 1 删除

- **归档日期**：2026-12-29
- **批次与版本**：jmail1229 批 1（基线 `8b7606b8d`）
- **状态**：已归档
- **原位置锚点**：`class AdaptiveDeltaMemento` 末尾，围绕 `@Synchronized fun popUndo()`
- **删除原因**：全仓含单测 0 调用 `canUndo()`、`clear()`、`size()`，保留活跃 `popUndo()`
- **删除字节**：154 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    @Synchronized fun canUndo(): Boolean = stack.isNotEmpty()
    @Synchronized fun clear() = stack.clear()
    @Synchronized fun size(): Int = stack.size
```

## app/src/main/java/asia/jpedu/mail/data/persistence/PersistenceStrategies.kt

### [A1-053bb3a4e-9] 历史删除补登（`053bb3a4e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `053bb3a4e`（26.12.25-00001R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `interface UndoableMemento {` 区域（原提交 `053bb3a4e` 删除段，恢复时结合 `git show 053bb3a4e` 上下文原位放回）
- **删除原因**：id609 分组一层同构不兼容旧版（历史提交漏归档，2026-12-29 补登）
- **删除字节**：210 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
 * 组合持有 KeyValueStore 与 AdaptiveDeltaMemento（CRP）；
 * 导出直接打包同一命名空间，导入校验后写回同一命名空间；
    private val legacyLoader: (() -> JSONObject?)? = null,
```

### [A1-053bb3a4e-10] 历史删除补登（`053bb3a4e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `053bb3a4e`（26.12.25-00001R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class SettingsStorageStrategy(` 区域（原提交 `053bb3a4e` 删除段，恢复时结合 `git show 053bb3a4e` 上下文原位放回）
- **删除原因**：id609 分组一层同构不兼容旧版（历史提交漏归档，2026-12-29 补登）
- **删除字节**：2,238 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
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
        val clean = sanitize(value)
        clean.put("schemaVersion", SCHEMA_VERSION)
        cachedRoot = clean
        memento.recordBeforeBatchChange(
            oldValues = emptyMap(),
            totalLeafCount = countLeaves(root()),
            forceFullSnapshot = true,
            fullSnapshotProvider = { root().toString() }
        )
        val empty = JSONObject().put("schemaVersion", SCHEMA_VERSION)
        cachedRoot = empty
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
```

### [A1-053bb3a4e-11] 历史删除补登（`053bb3a4e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `053bb3a4e`（26.12.25-00001R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class SettingsStorageStrategy(` 区域（原提交 `053bb3a4e` 删除段，恢复时结合 `git show 053bb3a4e` 上下文原位放回）
- **删除原因**：id609 分组一层同构不兼容旧版（历史提交漏归档，2026-12-29 补登）
- **删除字节**：374 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
        memento.recordBeforeSingleChange(
            path = path,
            oldValue = oldVal,
            totalLeafCount = countLeaves(r).coerceAtLeast(countLeaves(defaults)),
            fullSnapshotProvider = { r.toString() }
        )
        writePath(r, path, value)
        r.put("schemaVersion", SCHEMA_VERSION)
        store.putString(namespaceKey, r.toString())
```

### [A1-053bb3a4e-12] 历史删除补登（`053bb3a4e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `053bb3a4e`（26.12.25-00001R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class SettingsStorageStrategy(` 区域（原提交 `053bb3a4e` 删除段，恢复时结合 `git show 053bb3a4e` 上下文原位放回）
- **删除原因**：id609 分组一层同构不兼容旧版（历史提交漏归档，2026-12-29 补登）
- **删除字节**：2,461 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
        for ((k, v) in filtered) {
            val prev = find(r, k)
            if (prev != v) oldMap[k] = prev
        }
        memento.recordBeforeBatchChange(
            oldValues = oldMap,
            totalLeafCount = countLeaves(r).coerceAtLeast(countLeaves(defaults)),
            forceFullSnapshot = forceFullSnapshot,
            fullSnapshotProvider = { r.toString() }
        )
        for ((k, v) in filtered) writePath(r, k, v)
        r.put("schemaVersion", SCHEMA_VERSION)
        store.putString(namespaceKey, r.toString())
    @Synchronized
    fun removePath(path: String) = putPath(path, null)

    @Synchronized
    fun getBooleanEntry(parentPath: String, key: String): Boolean? =
        (find(root(), parentPath) as? JSONObject)?.opt(key) as? Boolean
    fun putEntry(parentPath: String, key: String, value: Any?) {
        if (isForbiddenPath(parentPath) || isForbiddenSegment(key)) return
        val existingParent = find(r, parentPath) as? JSONObject
        val oldVal = existingParent?.opt(key)?.takeIf { it !== JSONObject.NULL }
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
        val clean = sanitize(mergedRoot())
        clean.put("schemaVersion", SCHEMA_VERSION)
        clean.put("exportedAt", System.currentTimeMillis())
        return clean.toString(2)
    private fun parseVersion(parsed: JSONObject): Int {
        if (!parsed.has("schemaVersion")) return SCHEMA_VERSION
        require(v is Number && v.toInt() in 1..SCHEMA_VERSION) { "不支持的配置版本: $v" }
        return v.toInt()
        val parsed = JSONObject(payload.trim())
        val version = parseVersion(parsed)
        val exportedAt = parsed.optLong("exportedAt", 0L).takeIf { it > 0L }
        val clean = sanitize(parsed).also(::mig)
        require(flatNew.isNotEmpty()) { "配置内容为空或不含可导入项" }
```

### [A1-053bb3a4e-13] 历史删除补登（`053bb3a4e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `053bb3a4e`（26.12.25-00001R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class SettingsStorageStrategy(` 区域（原提交 `053bb3a4e` 删除段，恢复时结合 `git show 053bb3a4e` 上下文原位放回）
- **删除原因**：id609 分组一层同构不兼容旧版（历史提交漏归档，2026-12-29 补登）
- **删除字节**：878 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
        val ui = clean.optJSONObject("ui")
            if (ui != null && (ui.has("themeMode") || ui.has("defaultMailView") || ui.has("pageSize"))) add("外观与阅读")
            if (ui != null && (ui.has("navigationDrawerMode") || ui.has("navigationDrawerRatios") || ui.has("drawerScales") || ui.has("drawerMasks") || ui.has("overlayPreset") || ui.has("overlaySinkScale") || ui.has("overlayMaskAlpha") || ui.has("edgeTouchRatioPercent") || ui.has("edgeTouchSensitivity") || ui.has("edgeTouchDampingRatio") || ui.has("edgeTouchStiffness") || ui.has("predictiveBack") || ui.has("accountsPanelExpanded"))) add("侧栏与手势")
            if (clean.optJSONObject("pages")?.optJSONObject("edgeTouchPageRatioOverrides")?.let { it.length() > 0 } == true) add("单页边缘触控")
            if (clean.optJSONObject("backup")?.has("cloudBackupUrl") == true) add("云端备份")
```

### [A1-053bb3a4e-14] 历史删除补登（`053bb3a4e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `053bb3a4e`（26.12.25-00001R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class SettingsStorageStrategy(` 区域（原提交 `053bb3a4e` 删除段，恢复时结合 `git show 053bb3a4e` 上下文原位放回）
- **删除原因**：id609 分组一层同构不兼容旧版（历史提交漏归档，2026-12-29 补登）
- **删除字节**：534 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
        val parsed = JSONObject(payload.trim())
        parseVersion(parsed)
        val clean = sanitize(parsed).also(::mig)
        require(countLeaves(clean) > 0) { "配置内容为空或不含可导入项" }
        memento.recordBeforeBatchChange(
            oldValues = emptyMap(),
            totalLeafCount = countLeaves(before),
            forceFullSnapshot = true,
            fullSnapshotProvider = { before.toString() }
        )
        val merged = deepCopy(defaults).also { mergeInto(it, clean) }
        save(merged)
```

### [A1-053bb3a4e-15] 历史删除补登（`053bb3a4e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `053bb3a4e`（26.12.25-00001R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class SettingsStorageStrategy(` 区域（原提交 `053bb3a4e` 删除段，恢复时结合 `git show 053bb3a4e` 上下文原位放回）
- **删除原因**：id609 分组一层同构不兼容旧版（历史提交漏归档，2026-12-29 补登）
- **删除字节**：266 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
                val r = root()
                for ((path, oldVal) in entry.oldValues) writePath(r, path, oldVal)
                r.put("schemaVersion", SCHEMA_VERSION)
                store.putString(namespaceKey, r.toString())
                cachedRoot = restored
```

### [A1-053bb3a4e-16] 历史删除补登（`053bb3a4e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `053bb3a4e`（26.12.25-00001R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class SettingsStorageStrategy(` 区域（原提交 `053bb3a4e` 删除段，恢复时结合 `git show 053bb3a4e` 上下文原位放回）
- **删除原因**：id609 分组一层同构不兼容旧版（历史提交漏归档，2026-12-29 补登）
- **删除字节**：173 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    private fun find(root: JSONObject, path: String): Any? {
        for (seg in path.split('.')) {
            cur = (cur as? JSONObject)?.opt(seg) ?: return null
        }
```

### [A1-053bb3a4e-17] 历史删除补登（`053bb3a4e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `053bb3a4e`（26.12.25-00001R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class SettingsStorageStrategy(` 区域（原提交 `053bb3a4e` 删除段，恢复时结合 `git show 053bb3a4e` 上下文原位放回）
- **删除原因**：id609 分组一层同构不兼容旧版（历史提交漏归档，2026-12-29 补登）
- **删除字节**：559 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
        for (seg in segs.dropLast(1)) {
            cur = cur.optJSONObject(seg) ?: JSONObject().also { cur.put(seg, it) }
        }
    private fun findBySegments(root: JSONObject, segs: List<String>): Any? {
        var cur: Any? = root
        for (seg in segs) {
            cur = (cur as? JSONObject)?.opt(seg) ?: return null
        }
        return if (cur === JSONObject.NULL) null else cur
    }

            val path = prefix + k
            if (v is JSONObject) flattenLeaves(v, path, out) else if (v != null && v !== JSONObject.NULL) out[path] = v
```

### [A1-053bb3a4e-18] 历史删除补登（`053bb3a4e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `053bb3a4e`（26.12.25-00001R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class SettingsStorageStrategy(` 区域（原提交 `053bb3a4e` 删除段，恢复时结合 `git show 053bb3a4e` 上下文原位放回）
- **删除原因**：id609 分组一层同构不兼容旧版（历史提交漏归档，2026-12-29 补登）
- **删除字节**：83 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    private fun deepCopy(src: JSONObject): JSONObject = JSONObject(src.toString())

```

### [A1-053bb3a4e-19] 历史删除补登（`053bb3a4e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `053bb3a4e`（26.12.25-00001R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class SettingsStorageStrategy(` 区域（原提交 `053bb3a4e` 删除段，恢复时结合 `git show 053bb3a4e` 上下文原位放回）
- **删除原因**：id609 分组一层同构不兼容旧版（历史提交漏归档，2026-12-29 补登）
- **删除字节**：2,382 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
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
            if (isForbiddenSegment(k)) continue
            if (v is JSONObject) out.put(k, sanitize(v))
    private fun isForbiddenPath(path: String): Boolean =
        path.split('.').any(::isForbiddenSegment)
        return low in FORBIDDEN_KEYS || low.startsWith("cache.")
        private val FORBIDDEN_KEYS = setOf(
            "admin_password", "adminpassword", "address_jwt", "addressjwt",
            "custom_auth", "customauth", "saved_accounts", "savedaccounts",
            "password", "token", "jwt", "fcm_u", "secret",
            "device_corner", "devicecorner", "radius_dp", "radiusdp",
            "backup_token", "backuptoken", "exportedat", "prefsmigrated"
```

### [D-A6-interface] jmail1229 批 1 删除

- **归档日期**：2026-12-29
- **批次与版本**：jmail1229 批 1（基线 `8b7606b8d`）
- **状态**：已归档
- **原位置锚点**：位于 `interface ExportableSettings { ... }` 之后、`class SettingsStorageStrategy` 类注释之前
- **删除原因**：`SettingsStorageStrategyTest.kt` 与全仓均 0 消费 `UndoableMemento` 接口
- **删除字节**：184 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
/** ISP 接口隔离：仅设置命名空间实现自适应备忘录撤销。 */
interface UndoableMemento {
    fun canUndo(): Boolean
    fun undo(): Boolean
    fun clearHistory()
}
```

### [D-A6-methods] jmail1229 批 1 删除

- **归档日期**：2026-12-29
- **批次与版本**：jmail1229 批 1（基线 `8b7606b8d`）
- **状态**：已归档
- **原位置锚点**：`SettingsStorageStrategy` 内，位于 `override fun importJson(payload: String)` 之后、`override fun undo(): Boolean` 之前（`canUndo`）与 `override fun undo()` 之后、`private fun find` 之前（`clearHistory`）
- **删除原因**：死链清理：外部与单测 0 调用，保留活跃 `fun undo(): Boolean`
- **删除字节**：105 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    override fun canUndo(): Boolean = memento.canUndo()
    override fun clearHistory() = memento.clear()
```

## app/src/main/java/asia/jpedu/mail/data/remote/ApiClientFactory.kt

### [A1-042c27cb8-5] 历史删除补登（`042c27cb8`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `042c27cb8`（26.12.25-00002R 前驱）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `import retrofit2.Retrofit` 区域（原提交 `042c27cb8` 删除段，恢复时结合 `git show 042c27cb8` 上下文原位放回）
- **删除原因**：jmail1225 性能优化与 bug 修复（历史提交漏归档，2026-12-29 补登）
- **删除字节**：537 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
import java.util.concurrent.ConcurrentHashMap
    private val warmed = ConcurrentHashMap.newKeySet<String>()

    fun warmUp(baseUrl: String) {
        val u = baseUrl.trim().trimEnd('/').ifBlank { SessionData.DEFAULT_BASE_URL }
        if (!warmed.add(u)) return
        runCatching { baseClient.newCall(Request.Builder().url("$u/open_api/settings").head().build()).enqueue(object : Callback { override fun onFailure(c: Call, e: IOException) = Unit; override fun onResponse(c: Call, r: Response) { runCatching { r.close() } } }) }
    }
```

## app/src/main/java/asia/jpedu/mail/data/repository/JmailRepository.kt

### [A1-042c27cb8-6] 历史删除补登（`042c27cb8`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `042c27cb8`（26.12.25-00002R 前驱）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class JmailRepository(private val sessionStore: SessionStore) {` 区域（原提交 `042c27cb8` 删除段，恢复时结合 `git show 042c27cb8` 上下文原位放回）
- **删除原因**：jmail1225 性能优化与 bug 修复（历史提交漏归档，2026-12-29 补登）
- **删除字节**：80 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    private var api: JmailApiService = ApiClientFactory.create { cachedSession }
```

### [A1-042c27cb8-7] 历史删除补登（`042c27cb8`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `042c27cb8`（26.12.25-00002R 前驱）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class JmailRepository(private val sessionStore: SessionStore) {` 区域（原提交 `042c27cb8` 删除段，恢复时结合 `git show 042c27cb8` 上下文原位放回）
- **删除原因**：jmail1225 性能优化与 bug 修复（历史提交漏归档，2026-12-29 补登）
- **删除字节**：55 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
        api = ApiClientFactory.create { cachedSession }
```

## app/src/main/java/asia/jpedu/mail/patterns/back/PredictiveBackPlugin.kt

### [A1-8815d4c5e-2] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class PagePredictiveBackState {` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：390 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
private suspend fun PagePredictiveBackState.animateSpring(target: Float, zeta: Float, omega: Float, v0: Float = 0f) {
    val w = DrawerSpec.clampOmega(omega)
    animatable.animateTo(target, if (vertical && target >= 1f) tween(230, easing = FastOutLinearInEasing) else spring(DrawerSpec.clampZeta(zeta), w * w, if (target >= 1f) 0.03f else 0.002f), v0) { progressState.floatValue = value }
```

### [A1-8815d4c5e-3] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `fun Modifier.predictiveBackTransform(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：34 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    zeta: Float,
    omega: Float,
```

### [A1-8815d4c5e-4] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `fun PagePredictiveBack(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：177 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
        try { state.animateSpring(1f, zeta, omega, v0); currentOnCommit(); state.progressState.floatValue = 0f } finally { if (state.commitSeq == seq) state.committing = false }
```

### [A1-8815d4c5e-5] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `fun PagePredictiveBack(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：113 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
            if (sawProgress) state.cancelJob = scope.launch { state.animateSpring(0f, zeta, omega, rv(-6f, 0f)) }
```

## app/src/main/java/asia/jpedu/mail/patterns/gesture/DrawerSpec.kt

### [A1-8815d4c5e-6] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `import androidx.compose.ui.unit.Dp` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：490 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
@Immutable data class OverlayConfig(val preset: String = DrawerSpec.P_SHALLOW, val scale: Float = 0.02f, val mask: Float = 0.30f, val ratio: Int = 90)
    const val MASK_ALPHA = 0.25f
    const val OVERLAY_SCALE = 0.14f
    const val P_SHALLOW = "shallow"; const val P_DEEP = "deep"; const val P_CUSTOM = "custom"
    val SHALLOW = OverlayConfig(P_SHALLOW, 0.02f, 0.30f, 90); val DEEP = OverlayConfig(P_DEEP, OVERLAY_SCALE, 0.30f, 94)
    val PLAIN = OverlayConfig(P_CUSTOM, 0f, MASK_ALPHA)
```

### [A1-8815d4c5e-7] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `object DrawerSpec {` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：213 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    fun clampScale(v: Float, def: Float = SHALLOW.scale) = if (v.isFinite()) v.coerceIn(0f, 0.25f) else def
    fun clampMask(v: Float, def: Float = SHALLOW.mask) = if (v.isFinite()) v.coerceIn(0f, 0.70f) else def
```

### [D-A1] jmail1229 批 1 删除

- **归档日期**：2026-12-29
- **批次与版本**：jmail1229 批 1（基线 `8b7606b8d`）
- **状态**：已归档
- **原位置锚点**：`object DrawerSpec` 内，位于 `fun defaultConfig(modeKey: String)` 之后、`const val MARK_ROTATE_MS = 300_000L` 之前
- **删除原因**：全仓 `git grep SETTLE_VELOCITY_FACTOR` 仅此 1 处定义，0 引用
- **删除字节**：43 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    const val SETTLE_VELOCITY_FACTOR = 0.2f
```

## app/src/main/java/asia/jpedu/mail/patterns/gesture/FollowDrawer.kt

### [A1-8815d4c5e-8] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `fun FollowNavigationDrawer(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：50 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    zeta: Float = 0.88f,
    omega: Float = 14.0f,
```

### [A1-8815d4c5e-9] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `fun FollowNavigationDrawer(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：95 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
            val z = DrawerSpec.clampZeta(zeta)
            val w = DrawerSpec.clampOmega(omega)
```

### [A1-8815d4c5e-10] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `fun FollowNavigationDrawer(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：210 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
                    withDrawerCardTransform(tx, state.ratio, overlay.scale) {
                            drawRoundRect(Color.Black, alpha = overlay.mask * state.progress, cornerRadius = CornerRadius(mcr, mcr))
```

### [A1-8815d4c5e-11] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `private fun FollowDrawerScrim(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：196 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
                withDrawerCardTransform(tx, state.ratio, overlay.scale) {
                    drawRoundRect(Color.Black, alpha = overlay.mask * state.progress, cornerRadius = CornerRadius(cr, cr))
```

### [A1-042c27cb8-8] 历史删除补登（`042c27cb8`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `042c27cb8`（26.12.25-00002R 前驱）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `fun FollowNavigationDrawer(` 区域（原提交 `042c27cb8` 删除段，恢复时结合 `git show 042c27cb8` 上下文原位放回）
- **删除原因**：jmail1225 性能优化与 bug 修复（历史提交漏归档，2026-12-29 补登）
- **删除字节**：50 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
        if (mode == FollowDrawerMode.Push) panel()
```

### [A1-042c27cb8-9] 历史删除补登（`042c27cb8`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `042c27cb8`（26.12.25-00002R 前驱）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `fun FollowNavigationDrawer(` 区域（原提交 `042c27cb8` 删除段，恢复时结合 `git show 042c27cb8` 上下文原位放回）
- **删除原因**：jmail1225 性能优化与 bug 修复（历史提交漏归档，2026-12-29 补登）
- **删除字节**：50 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
        if (mode != FollowDrawerMode.Push) panel()
```

### [A4-1-FollowDrawer-mount] jmail1229 批 1 删除

- **归档日期**：2026-12-29
- **批次与版本**：jmail1229 批 1（基线 `8b7606b8d`）
- **状态**：已归档
- **原位置锚点**：`FollowNavigationDrawer` 内，位于 `var drawerMounted by remember { mutableStateOf(drawerVisible) }` 之后、`val showPanel = drawerMounted || drawerVisible` 之前
- **删除原因**：移除冗余 `SideEffect` 与固定 `delay(300)` 盲挂载，改空闲帧间隙挂载且挂载后撤出 `LaunchedEffect`
- **删除字节**：189 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
        if (drawerVisible && !drawerMounted) SideEffect { drawerMounted = true }
        LaunchedEffect(Unit) { if (!drawerMounted) { withFrameNanos {}; delay(300); drawerMounted = true } }
```

## app/src/main/java/asia/jpedu/mail/patterns/style/Theme.kt

### [D-A2] jmail1229 批 1 删除

- **归档日期**：2026-12-29
- **批次与版本**：jmail1229 批 1（基线 `8b7606b8d`）
- **状态**：已归档
- **原位置锚点**：位于 `val GmailBlueContainer = Color(0xFFD8E5FF)` 之后、`val GmailRed = Color(0xFFC5221F)` 之前
- **删除原因**：全仓 `git grep GmailOnBlueContainer` 仅此 1 处定义，0 引用
- **删除字节**：36 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
val GmailOnBlueContainer = GmailBlue
```

## app/src/main/java/asia/jpedu/mail/ui/screens/DrawerModeSettingsScreen.kt

### [A1-8815d4c5e-12] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `private fun DrawerPreviewScene(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：50 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
                        val s = 1f - cfg.scale * r
```

### [A1-8815d4c5e-13] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `private fun DrawerPreviewScene(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：76 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
                            Modifier.drawPreviewMask(travel, true, cfg.mask)
```

### [A1-8815d4c5e-14] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `private fun DrawerPreviewScene(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：65 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
                        .drawPreviewMask(travel, false, cfg.mask)
```

### [A1-8815d4c5e-15] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `private fun DrawerModeParamsDialog(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：109 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    val def = if (m == Overlay) DrawerSpec.preset(cfg.preset) else DrawerSpec.PLAIN; val ac = p.selectionBlue
```

### [A1-8815d4c5e-16] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `private fun DrawerModeParamsDialog(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：951 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
                        val sel = def.preset == pr.preset; val sh = JmailTokens.current.sRd10
                        Surface(Modifier.weight(1f).clip(sh).clickable { onParams(pr.scale, pr.mask, pr.preset); onRatio(pr.ratio) }, shape = sh, color = if (sel) cs.primaryContainer else cs.secondaryContainer) {
            JmailCapsuleSlider("下沉幅度", cfg.scale, 0f..0.25f, { "${(it * 100f).roundToInt()}%" }, { onParams(it, cfg.mask, null) }, longPress = false, debounce = 180L, accent = ac, trackColor = p.line)
            JmailCapsuleSlider("遮罩浓度", cfg.mask, 0f..0.70f, { "${(it * 100f).roundToInt()}%" }, { onParams(cfg.scale, it, null) }, longPress = false, debounce = 180L, accent = ac, trackColor = p.line)
            FilledTonalButton(onClick = { onParams(def.scale, def.mask, def.preset); onRatio(if (m == Overlay) def.ratio else m.defaultRatio) }, modifier = Modifier.fillMaxWidth(), shape = CircleShape) { Text("恢复默认") }
```

## app/src/main/java/asia/jpedu/mail/ui/screens/MainScreen.kt

### [A1-c7545a203-1] 历史删除补登（`c7545a203`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-23）
- **批次与版本**：A1 历史补登 · `c7545a203`（26.12.23-00004R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `private fun MailListPane(` 区域（原提交 `c7545a203` 删除段，恢复时结合 `git show c7545a203` 上下文原位放回）
- **删除原因**：id576 jmail 触底加载重构（历史提交漏归档，2026-12-29 补登）
- **删除字节**：106 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
            AutoLoadMore(listState, !isFrozenLayer && hasMore && !isLoading && !isLoadingMore, onLoadMore)
```

### [A1-c7545a203-2] 历史删除补登（`c7545a203`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-23）
- **批次与版本**：A1 历史补登 · `c7545a203`（26.12.23-00004R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `private fun MailListPane(` 区域（原提交 `c7545a203` 删除段，恢复时结合 `git show c7545a203` 上下文原位放回）
- **删除原因**：id576 jmail 触底加载重构（历史提交漏归档，2026-12-29 补登）
- **删除字节**：1,154 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
                        if (hasMore && mails.isNotEmpty()) {
                            item(key = "load_more_mails") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isLoadingMore) {
                                        LinearProgressIndicator(Modifier.fillMaxWidth())
                                    } else {
                                        FilledTonalButton(onClick = onLoadMore, shape = CircleShape) {
                                            Text(
                                                if (effQ.isNotBlank()) "加载更多以继续查找"
                                                else "加载更多邮件"
                                            )
                                        }
                                    }
                                }
                            }
```

### [A1-c7545a203-3] 历史删除补登（`c7545a203`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-23）
- **批次与版本**：A1 历史补登 · `c7545a203`（26.12.23-00004R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `private fun SendboxListPane(` 区域（原提交 `c7545a203` 删除段，恢复时结合 `git show c7545a203` 上下文原位放回）
- **删除原因**：id576 jmail 触底加载重构（历史提交漏归档，2026-12-29 补登）
- **删除字节**：121 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    AutoLoadMore(listState, !isFrozenLayer && s.sendboxHasMore && !s.sendboxLoading && !s.sendboxLoadingMore, onLoadMore)
```

### [A1-c7545a203-4] 历史删除补登（`c7545a203`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-23）
- **批次与版本**：A1 历史补登 · `c7545a203`（26.12.23-00004R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `private fun SendboxListPane(` 区域（原提交 `c7545a203` 删除段，恢复时结合 `git show c7545a203` 上下文原位放回）
- **删除原因**：id576 jmail 触底加载重构（历史提交漏归档，2026-12-29 补登）
- **删除字节**：888 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
                    if (s.sendboxHasMore) {
                        item(key = "load_more_sendbox") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (s.sendboxLoadingMore) {
                                    LinearProgressIndicator(Modifier.fillMaxWidth())
                                } else {
                                    FilledTonalButton(onClick = onLoadMore, shape = CircleShape) {
                                        Text("加载更多已发邮件")
                                    }
                                }
                            }
                        }
```

### [A1-8815d4c5e-17] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `fun MainScreen(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：55 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
        zeta = state.zeta,
        omega = state.omega,
```

### [A1-8815d4c5e-18] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `fun MainScreen(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：424 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    val navMode = FollowDrawerMode.fromKey(state.navMode)
    val navRatio = state.navRatios[navMode.key] ?: navMode.defaultRatio
    val panelWidth = (LocalConfiguration.current.screenWidthDp * navRatio / 100).dp
        mode = navMode,
        sensitivity = state.edgeSens,
        zeta = state.zeta,
        omega = state.omega,
        overlay = state.drawerConfigs[navMode.key] ?: DrawerSpec.defaultConfig(navMode.key),
```

### [A1-8815d4c5e-19] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `fun MainScreen(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：285 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
                shape = if (navMode == Push) RoundedCornerShape(0.dp) else RoundedCornerShape(topEnd = panelCornerDp, bottomEnd = panelCornerDp),
                modifier = if (navMode == FullPage) Modifier.fillMaxWidth().fillMaxHeight() else Modifier.width(panelWidth).fillMaxHeight()
```

### [A1-8815d4c5e-20] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `fun MainScreen(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：98 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
                        icon = { DrawerLineIcon(drawerModeIconKind(state.navMode), itemIconInk) },
```

### [A1-8815d4c5e-21] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `fun MainScreen(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：224 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
                        modeKey = state.navMode,
                        ratios = state.navRatios,
                        onModeChange = viewModel::setNavMode,
                        onRatioChange = viewModel::setNavRatio,
```

### [A1-8815d4c5e-22] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `fun MainScreen(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：633 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
                        globalPercent = state.edgePct,
                        pagePercents = state.edgePcts,
                        onPercentChange = { pageKey, v -> viewModel.setEdgePct(pageKey, v) },
                        onClearPagePercent = { viewModel.clearEdgePct(it) },
                        sensitivity = state.edgeSens,
                        onSensitivityChange = { viewModel.setEdgeSens(it) },
                        zeta = state.zeta,
                        omega = state.omega,
                        onZetaChange = { viewModel.setZeta(it) },
                        onOmegaChange = { viewModel.setOmega(it) },
```

### [A1-042c27cb8-10] 历史删除补登（`042c27cb8`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `042c27cb8`（26.12.25-00002R 前驱）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `private fun MailListPane(` 区域（原提交 `042c27cb8` 删除段，恢复时结合 `git show 042c27cb8` 上下文原位放回）
- **删除原因**：jmail1225 性能优化与 bug 修复（历史提交漏归档，2026-12-29 补登）
- **删除字节**：171 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    var snap by remember(effectiveFolder, effectiveMailboxFilter) { mutableStateOf(liveFs to state.filteredMailsFor(effectiveFolder, effectiveMailboxFilter, effQ, effF)) }
```

### [A2-import] jmail1229 批 1 删除

- **归档日期**：2026-12-29
- **批次与版本**：jmail1229 批 1（基线 `8b7606b8d`）
- **状态**：已归档
- **原位置锚点**：位于 `import androidx.compose.runtime.mutableStateOf` 之后、`import androidx.compose.runtime.remember` 之前
- **删除原因**：FreezeBox<T> 替代 Snapshot neverEqualPolicy 状态盒后，全仓零引用（git grep 仅此 1 处 import）
- **删除字节**：48 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
import androidx.compose.runtime.neverEqualPolicy
```

### [A5-AutoLoadMore] jmail1229 批 1 删除

- **归档日期**：2026-12-29
- **批次与版本**：jmail1229 批 1（基线 `8b7606b8d`）
- **状态**：已归档
- **原位置锚点**：位于 `private fun swipeLinePageKey(...)` 之后、`private fun LoadMoreFooter(...)` 之前（`AutoLoadMore` 函数体内）
- **删除原因**：修复三类卡死 Bug（未观察 `en`、`hit` 锁死旧 totalItemsCount、每帧 Pair 装箱），重写为单布尔 `snapshotFlow`
- **删除字节**：267 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    LaunchedEffect(st) { var hit = -1; snapshotFlow { st.layoutInfo.let { it.totalItemsCount to (it.visibleItemsInfo.lastOrNull()?.index ?: -1) } }.collect { (n, i) -> if (n > 0 && i >= n - 5) { if (en && hit != n) { hit = n; cb() } } else if (i < n - 6) hit = -1 } }
```

### [A2-MailListPane-snap] jmail1229 批 1 删除

- **归档日期**：2026-12-29
- **批次与版本**：jmail1229 批 1（基线 `8b7606b8d`）
- **状态**：已归档
- **原位置锚点**：`MailListPane` 内，位于 `val liveFs = when (effectiveFolder) { ... }` 之后、`val isRefreshing = fs.refreshing` 之前
- **删除原因**：消除非冻结态每帧 Snapshot 写事务与 Pair 分配，改为普通引用盒 `FreezeBox`
- **删除字节**：589 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    var snap by remember(effectiveFolder, effectiveMailboxFilter) { mutableStateOf(liveFs to state.filteredMailsFor(effectiveFolder, effectiveMailboxFilter, effQ, effF), neverEqualPolicy()) }
    val (fs, mails) = if (isFrozenLayer) snap else {
        val liveM = remember(liveFs.mails, liveFs.ownerKey, state.mails, state.mailsOwnerKey, state.pendingDeleteIds, state.starredIds, effectiveFolder, effectiveMailboxFilter, effQ, effF) { state.filteredMailsFor(effectiveFolder, effectiveMailboxFilter, effQ, effF) }
        SideEffect { snap = liveFs to liveM }
        liveFs to liveM
    }
```

### [A2-SendboxListPane-snap] jmail1229 批 1 删除

- **归档日期**：2026-12-29
- **批次与版本**：jmail1229 批 1（基线 `8b7606b8d`）
- **状态**：已归档
- **原位置锚点**：`SendboxListPane` 函数体开头，位于函数参数括号闭合之后、`val items = remember(s.sendboxMails, s.mailSearchQuery)` 之前
- **删除原因**：消除每次重组对 122 字段 `JmailUiState` 的全量深 `equals` 比较，改为 `FreezeBox`
- **删除字节**：149 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    var snap by remember { mutableStateOf(state) }
    if (!isFrozenLayer) SideEffect { snap = state }
    val s = if (isFrozenLayer) snap else state
```

### [A2-MailboxListPane-snap] jmail1229 批 1 删除

- **归档日期**：2026-12-29
- **批次与版本**：jmail1229 批 1（基线 `8b7606b8d`）
- **状态**：已归档
- **原位置锚点**：`MailboxListPane` 函数体开头，位于函数参数括号闭合之后、`PullToRefreshContainer(s.addressesRefreshing` 之前
- **删除原因**：消除每次重组对 122 字段 `JmailUiState` 的全量深 `equals` 比较，改为 `FreezeBox`
- **删除字节**：149 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    var snap by remember { mutableStateOf(state) }
    if (!isFrozenLayer) SideEffect { snap = state }
    val s = if (isFrozenLayer) snap else state
```

## app/src/main/java/asia/jpedu/mail/ui/screens/SwipeLineSettingsScreen.kt

### [A1-8815d4c5e-23] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `fun SwipeLineSettingsScreen(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：34 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    zeta: Float,
    omega: Float,
```

### [A1-8815d4c5e-24] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `fun SwipeLineSettingsScreen(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：67 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
                    zeta = zeta,
                    omega = omega,
```

### [A1-8815d4c5e-25] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `private fun GlobalSettingsCard(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：34 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    zeta: Float,
    omega: Float,
```

### [A1-8815d4c5e-26] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `private fun GlobalSettingsCard(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：98 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
                SpringTrial(zeta = zeta, omega = omega, onInteractionChange = onInteractionChange)
```

### [A1-8815d4c5e-27] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `private fun GlobalSettingsCard(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：150 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
                    title = "ζ 阻尼比", saved = zeta, range = 0.2f..1.2f,
                    title = "ω 弹力", saved = omega, range = 3f..14f,
```

### [A1-8815d4c5e-28] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `private fun Modifier.claimDrawerVeto(active: Boolean, onClaim: (Boolean) -> Unit` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：92 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
private fun SpringTrial(zeta: Float, omega: Float, onInteractionChange: (Boolean) -> Unit) {
```

### [A1-8815d4c5e-29] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `private fun SpringTrial(zeta: Float, omega: Float, onInteractionChange: (Boolean` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：162 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
                        offset.animateTo(0f, spring(dampingRatio = zeta, stiffness = omega * omega), initialVelocity = (velocity * 0.45f).coerceIn(-2000f, 2000f))
```

## app/src/main/java/asia/jpedu/mail/ui/viewmodel/JmailViewModel.kt

### [A1-c7545a203-5] 历史删除补登（`c7545a203`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-23）
- **批次与版本**：A1 历史补登 · `c7545a203`（26.12.23-00004R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class JmailViewModel(application: Application) : AndroidViewModel(application) {` 区域（原提交 `c7545a203` 删除段，恢复时结合 `git show c7545a203` 上下文原位放回）
- **删除原因**：id576 jmail 触底加载重构（历史提交漏归档，2026-12-29 补登）
- **删除字节**：90 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
        _uiState.update { it.withStateFolder(folder) { f -> f.copy(loadingMore = true) } }
```

### [A1-c7545a203-6] 历史删除补登（`c7545a203`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-23）
- **批次与版本**：A1 历史补登 · `c7545a203`（26.12.23-00004R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class JmailViewModel(application: Application) : AndroidViewModel(application) {` 区域（原提交 `c7545a203` 删除段，恢复时结合 `git show c7545a203` 上下文原位放回）
- **删除原因**：id576 jmail 触底加载重构（历史提交漏归档，2026-12-29 补登）
- **删除字节**：212 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
                        else s.withStateFolder(folder) { f -> f.copy(loadingMore = false) }.copy(snackbarMessage = err.message ?: "加载更多失败", snackbarActionLabel = null, snackbarSeq = s.snackbarSeq + 1)
```

### [A1-c7545a203-7] 历史删除补登（`c7545a203`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-23）
- **批次与版本**：A1 历史补登 · `c7545a203`（26.12.23-00004R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class JmailViewModel(application: Application) : AndroidViewModel(application) {` 区域（原提交 `c7545a203` 删除段，恢复时结合 `git show c7545a203` 上下文原位放回）
- **删除原因**：id576 jmail 触底加载重构（历史提交漏归档，2026-12-29 补登）
- **删除字节**：60 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
        _uiState.update { it.copy(mailsLoadingMore = true) }
```

### [A1-c7545a203-8] 历史删除补登（`c7545a203`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-23）
- **批次与版本**：A1 历史补登 · `c7545a203`（26.12.23-00004R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class JmailViewModel(application: Application) : AndroidViewModel(application) {` 区域（原提交 `c7545a203` 删除段，恢复时结合 `git show c7545a203` 上下文原位放回）
- **删除原因**：id576 jmail 触底加载重构（历史提交漏归档，2026-12-29 补登）
- **删除字节**：163 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
                            snackbarMessage = err.message ?: "加载更多失败",
                            snackbarActionLabel = null
                        )
```

### [A1-c7545a203-9] 历史删除补登（`c7545a203`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-23）
- **批次与版本**：A1 历史补登 · `c7545a203`（26.12.23-00004R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class JmailViewModel(application: Application) : AndroidViewModel(application) {` 区域（原提交 `c7545a203` 删除段，恢复时结合 `git show c7545a203` 上下文原位放回）
- **删除原因**：id576 jmail 触底加载重构（历史提交漏归档，2026-12-29 补登）
- **删除字节**：71 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
            _uiState.update { it.copy(unknownMailsLoadingMore = true) }
```

### [A1-c7545a203-10] 历史删除补登（`c7545a203`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-23）
- **批次与版本**：A1 历史补登 · `c7545a203`（26.12.23-00004R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class JmailViewModel(application: Application) : AndroidViewModel(application) {` 区域（原提交 `c7545a203` 删除段，恢复时结合 `git show c7545a203` 上下文原位放回）
- **删除原因**：id576 jmail 触底加载重构（历史提交漏归档，2026-12-29 补登）
- **删除字节**：149 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
                            snackbarMessage = err.message ?: "加载更多未知邮件失败",
                            snackbarActionLabel = null
```

### [A1-c7545a203-11] 历史删除补登（`c7545a203`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-23）
- **批次与版本**：A1 历史补登 · `c7545a203`（26.12.23-00004R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class JmailViewModel(application: Application) : AndroidViewModel(application) {` 区域（原提交 `c7545a203` 删除段，恢复时结合 `git show c7545a203` 上下文原位放回）
- **删除原因**：id576 jmail 触底加载重构（历史提交漏归档，2026-12-29 补登）
- **删除字节**：66 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
            _uiState.update { it.copy(sendboxLoadingMore = true) }
```

### [A1-c7545a203-12] 历史删除补登（`c7545a203`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-23）
- **批次与版本**：A1 历史补登 · `c7545a203`（26.12.23-00004R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class JmailViewModel(application: Application) : AndroidViewModel(application) {` 区域（原提交 `c7545a203` 删除段，恢复时结合 `git show c7545a203` 上下文原位放回）
- **删除原因**：id576 jmail 触底加载重构（历史提交漏归档，2026-12-29 补登）
- **删除字节**：149 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
                            snackbarMessage = err.message ?: "加载更多已发邮件失败",
                            snackbarActionLabel = null
```

### [A1-8815d4c5e-30] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `private data class UndoMailStateAction(val ids: Set<Long>, val revertState: Int,` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：252 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    val edgePct: Int = 30,
    val edgePcts: Map<String, Int> = emptyMap(),
    val navMode: String = "full_page",
    val navRatios: Map<String, Int> = emptyMap(),
    val edgeSens: Int = 100,
    val zeta: Float = 0.88f,
    val omega: Float = 14.0f,
```

### [A1-8815d4c5e-31] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `data class JmailUiState(` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：66 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    if (pageKey == null) edgePct else edgePcts[pageKey] ?: edgePct
```

### [A1-8815d4c5e-32] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class JmailViewModel(application: Application) : AndroidViewModel(application) {` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：349 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
        edgePct = sessionStore.edgePct(),
        edgePcts = sessionStore.edgePcts(),
        navMode = sessionStore.navMode(),
        navRatios = listOf("full_page", "overlay", "push").associateWith { sessionStore.navRatio(it) },
        edgeSens = sessionStore.edgeSens(),
        zeta = sessionStore.zeta(),
        omega = sessionStore.omega(),
```

### [A1-8815d4c5e-33] 历史删除补登（`8815d4c5e`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-24）
- **批次与版本**：A1 历史补登 · `8815d4c5e`（26.12.24-00003R）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class JmailViewModel(application: Application) : AndroidViewModel(application) {` 区域（原提交 `8815d4c5e` 删除段，恢复时结合 `git show 8815d4c5e` 上下文原位放回）
- **删除原因**：id601 批1 中短名统一安全删除（历史提交漏归档，2026-12-29 补登）
- **删除字节**：1,271 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    fun setEdgePct(v: Int) {
        val c = v.coerceIn(0, 100); sessionStore.setEdgePct(c); _uiState.update { it.copy(edgePct = c) }
    fun setEdgePct(pageKey: String?, v: Int) {
        if (pageKey == null) { setEdgePct(v); return }
        val c = v.coerceIn(0, 100); sessionStore.setEdgePct(pageKey, c)
        _uiState.update { it.copy(edgePcts = it.edgePcts + (pageKey to c)) }
    fun clearEdgePct(pageKey: String) {
        sessionStore.clearEdgePct(pageKey)
        _uiState.update { it.copy(edgePcts = it.edgePcts - pageKey) }
    fun setNavMode(v: String) {
        sessionStore.setNavMode(k); _uiState.update { it.copy(navMode = k) }
    fun setNavRatio(modeKey: String, v: Int) {
        val c = v.coerceIn(1, 100); sessionStore.setNavRatio(modeKey, c)
        _uiState.update { it.copy(navRatios = it.navRatios + (modeKey to c)) }
    fun setEdgeSens(v: Int) {
        val c = v.coerceIn(0, 100); sessionStore.setEdgeSens(c)
        _uiState.update { it.copy(edgeSens = c) }
    fun setZeta(v: Float) {
        val c = DrawerSpec.clampZeta(v); sessionStore.setZeta(c)
        _uiState.update { it.copy(zeta = c) }
    fun setOmega(v: Float) {
        val c = DrawerSpec.clampOmega(v); sessionStore.setOmega(c)
        _uiState.update { it.copy(omega = c) }
```

### [A1-042c27cb8-11] 历史删除补登（`042c27cb8`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `042c27cb8`（26.12.25-00002R 前驱）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `import asia.jpedu.mail.data.persistence.AdminUsersTailMerge` 区域（原提交 `042c27cb8` 删除段，恢复时结合 `git show 042c27cb8` 上下文原位放回）
- **删除原因**：jmail1225 性能优化与 bug 修复（历史提交漏归档，2026-12-29 补登）
- **删除字节**：51 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
import asia.jpedu.mail.data.remote.ApiClientFactory
```

### [A1-042c27cb8-12] 历史删除补登（`042c27cb8`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `042c27cb8`（26.12.25-00002R 前驱）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class JmailViewModel(application: Application) : AndroidViewModel(application) {` 区域（原提交 `042c27cb8` 删除段，恢复时结合 `git show 042c27cb8` 上下文原位放回）
- **删除原因**：jmail1225 性能优化与 bug 修复（历史提交漏归档，2026-12-29 补登）
- **删除字节**：229 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    private fun snapOf(items: List<ParsedMail>, total: Int, hasMore: Boolean) = MailListSnapshot(SessionStore.MAIL_SNAPSHOT_VERSION, System.currentTimeMillis(), total, hasMore, items.take(100).map(ParsedMail::toListItemSnapshot))
```

### [A1-042c27cb8-13] 历史删除补登（`042c27cb8`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `042c27cb8`（26.12.25-00002R 前驱）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class JmailViewModel(application: Application) : AndroidViewModel(application) {` 区域（原提交 `042c27cb8` 删除段，恢复时结合 `git show 042c27cb8` 上下文原位放回）
- **删除原因**：jmail1225 性能优化与 bug 修复（历史提交漏归档，2026-12-29 补登）
- **删除字节**：41 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
            for (item in items.take(6)) {
```

### [A1-042c27cb8-14] 历史删除补登（`042c27cb8`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `042c27cb8`（26.12.25-00002R 前驱）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class JmailViewModel(application: Application) : AndroidViewModel(application) {` 区域（原提交 `042c27cb8` 删除段，恢复时结合 `git show 042c27cb8` 上下文原位放回）
- **删除原因**：jmail1225 性能优化与 bug 修复（历史提交漏归档，2026-12-29 补登）
- **删除字节**：55 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
        ApiClientFactory.warmUp(currentSession.baseUrl)
```

### [A1-042c27cb8-15] 历史删除补登（`042c27cb8`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `042c27cb8`（26.12.25-00002R 前驱）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class JmailViewModel(application: Application) : AndroidViewModel(application) {` 区域（原提交 `042c27cb8` 删除段，恢复时结合 `git show 042c27cb8` 上下文原位放回）
- **删除原因**：jmail1225 性能优化与 bug 修复（历史提交漏归档，2026-12-29 补登）
- **删除字节**：141 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
            refreshFolderCounts()
            if (currentSession.authMode == AuthMode.ADMIN) { refreshAddresses(); refreshAdminStatistics() }
```

### [A1-042c27cb8-16] 历史删除补登（`042c27cb8`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `042c27cb8`（26.12.25-00002R 前驱）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class JmailViewModel(application: Application) : AndroidViewModel(application) {` 区域（原提交 `042c27cb8` 删除段，恢复时结合 `git show 042c27cb8` 上下文原位放回）
- **删除原因**：jmail1225 性能优化与 bug 修复（历史提交漏归档，2026-12-29 补登）
- **删除字节**：5,130 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
        val limit = pageSize
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    unknownMailsLoading = !isPullRefresh && it.unknownMails.isEmpty(),
                    unknownMailsRefreshing = isPullRefresh,
                    unknownMailsError = null
                )
            }
            repository.fetchUnknownMails(limit = limit, offset = 0)
                    markFresh("unk"); _uiState.update {
                        it.copy(
                            unknownMails = items,
                            unknownMailsTotal = total,
                            unknownMailsHasMore = items.size >= limit && items.size < total,
                            unknownMailsLoading = false,
                            unknownMailsRefreshing = false,
                            unknownMailsError = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            unknownMailsLoading = false,
                            unknownMailsRefreshing = false,
                            unknownMailsError = err.message ?: "加载未知邮件失败"
                        )
                    }
        val state = _uiState.value
        if (state.unknownMailsLoadingMore || !state.unknownMailsHasMore) return
        val limit = pageSize
        viewModelScope.launch {
            _uiState.update { it.copy(unknownMailsLoadingMore = true, unknownMailsError = null) }
            val nextOffset = state.unknownMails.size
            repository.fetchUnknownMails(limit = limit, offset = nextOffset)
                .onSuccess { (moreItems, _) ->
                    val merged = (state.unknownMails + moreItems).distinctBy { it.id }
                    _uiState.update {
                        it.copy(
                            unknownMails = merged,
                            unknownMailsHasMore = moreItems.size >= limit && merged.size < it.unknownMailsTotal,
                            unknownMailsLoadingMore = false
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            unknownMailsLoadingMore = false,
                            unknownMailsError = err.message ?: "加载更多未知邮件失败"
                        )
        val limit = pageSize
        val addressFilter = _uiState.value.activeMailboxFilter
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sendboxLoading = !isPullRefresh && it.sendboxMails.isEmpty(),
                    sendboxRefreshing = isPullRefresh,
                    sendboxError = null
                )
            }
            repository.fetchSendbox(limit = limit, offset = 0, addressFilter = addressFilter)
                    if (addressFilter == null) markFresh("sb"); _uiState.update {
                        it.copy(
                            sendboxMails = items,
                            sendboxTotal = total,
                            sendboxBadgeCount = if (addressFilter == null) total else it.sendboxBadgeCount,
                            sendboxHasMore = items.size >= limit && items.size < total,
                            sendboxLoading = false,
                            sendboxRefreshing = false,
                            sendboxError = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            sendboxLoading = false,
                            sendboxRefreshing = false,
                            sendboxError = err.message ?: "加载服务端发件箱失败"
                        )
                    }
        val state = _uiState.value
        if (state.sendboxLoadingMore || !state.sendboxHasMore) return
        val limit = pageSize
        viewModelScope.launch {
            _uiState.update { it.copy(sendboxLoadingMore = true, sendboxError = null) }
            val nextOffset = state.sendboxMails.size
            repository.fetchSendbox(limit = limit, offset = nextOffset, addressFilter = state.activeMailboxFilter)
                .onSuccess { (moreItems, _) ->
                    val merged = (state.sendboxMails + moreItems).distinctBy { it.id }
                    _uiState.update {
                        it.copy(
                            sendboxMails = merged,
                            sendboxHasMore = moreItems.size >= limit && merged.size < it.sendboxTotal,
                            sendboxLoadingMore = false
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            sendboxLoadingMore = false,
                            sendboxError = err.message ?: "加载更多已发邮件失败"
                        )
```

### [A1-042c27cb8-17] 历史删除补登（`042c27cb8`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `042c27cb8`（26.12.25-00002R 前驱）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class JmailViewModel(application: Application) : AndroidViewModel(application) {` 区域（原提交 `042c27cb8` 删除段，恢复时结合 `git show 042c27cb8` 上下文原位放回）
- **删除原因**：jmail1225 性能优化与 bug 修复（历史提交漏归档，2026-12-29 补登）
- **删除字节**：2,550 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
        val query = _uiState.value.addressSearchQuery
        val limit = pageSize
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    addressesLoading = !isPullRefresh && it.addresses.isEmpty(),
                    addressesRefreshing = isPullRefresh,
                    addressError = null
                )
            }
            repository.fetchAddresses(limit = limit, offset = 0, query = query)
                    _uiState.update {
                        it.copy(
                            addresses = items,
                            addressesTotal = total,
                            addressesHasMore = items.size >= limit && items.size < total,
                            addressesLoading = false,
                            addressesRefreshing = false,
                            addressError = null
                        )
                    }
                    if (query.isBlank()) {
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            addressesLoading = false,
                            addressesRefreshing = false,
                            addressError = err.message ?: "加载邮箱列表失败"
                        )
                    }
                }
        val state = _uiState.value
        if (state.addressesLoadingMore || !state.addressesHasMore) return
        val limit = pageSize
        viewModelScope.launch {
            _uiState.update { it.copy(addressesLoadingMore = true) }
            val nextOffset = state.addresses.size
            repository.fetchAddresses(limit = limit, offset = nextOffset, query = state.addressSearchQuery)
                .onSuccess { (moreItems, _) ->
                    val merged = (state.addresses + moreItems).distinctBy { it.id }
                    _uiState.update {
                        it.copy(
                            addresses = merged,
                            addressesHasMore = moreItems.size >= limit && merged.size < it.addressesTotal,
                            addressesLoadingMore = false
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            addressesLoadingMore = false,
                            snackbarMessage = err.message ?: "加载更多邮箱失败",
                            snackbarActionLabel = null
                        )
```

### [A1-042c27cb8-18] 历史删除补登（`042c27cb8`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `042c27cb8`（26.12.25-00002R 前驱）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class JmailViewModel(application: Application) : AndroidViewModel(application) {` 区域（原提交 `042c27cb8` 删除段，恢复时结合 `git show 042c27cb8` 上下文原位放回）
- **删除原因**：jmail1225 性能优化与 bug 修复（历史提交漏归档，2026-12-29 补登）
- **删除字节**：67 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
            _uiState.update { it.copy(reloadingMailDetail = true) }
```

### [A1-042c27cb8-19] 历史删除补登（`042c27cb8`）

- **归档日期**：2026-12-29（补登；原提交日期 2026-12-25）
- **批次与版本**：A1 历史补登 · `042c27cb8`（26.12.25-00002R 前驱）
- **状态**：已归档（补登历史漏归档）
- **原位置锚点**：位于 `class JmailViewModel(application: Application) : AndroidViewModel(application) {` 区域（原提交 `042c27cb8` 删除段，恢复时结合 `git show 042c27cb8` 上下文原位放回）
- **删除原因**：jmail1225 性能优化与 bug 修复（历史提交漏归档，2026-12-29 补登）
- **删除字节**：59 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
            _uiState.update { it.copy(sendingMail = true) }
```

### [D-A3] jmail1229 批 1 删除

- **归档日期**：2026-12-29
- **批次与版本**：jmail1229 批 1（基线 `8b7606b8d`）
- **状态**：已归档
- **原位置锚点**：位于 `fun commitSettingsImport(...)` 的 `.onFailure` 之后、`fun undoSettings(): Boolean` 之前
- **删除原因**：UI 与单测 `git grep canUndoSettings` 0 调用（保留活跃 `undoSettings()`/`undoSettingsImport()`）
- **删除字节**：67 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    fun canUndoSettings(): Boolean = sessionStore.canUndoSettings()
```

### [A3-3-deleteMail-dup] jmail1229 批 1 删除

- **归档日期**：2026-12-29
- **批次与版本**：jmail1229 批 1（基线 `8b7606b8d`）
- **状态**：已归档
- **原位置锚点**：位于 `fun closeMailDetail()` 之后、`fun toggleMailReadStatus(...)` 之前
- **删除原因**：消除重复删除实现并补齐防连点与 `sessionEpoch` 守卫：收敛复用 `permanentlyDeleteIds(setOf(mail.id), "已删除邮件", failMsg = "删除邮件失败")`
- **删除字节**：1,051 B（UTF-8 原文自身，不含围栏换行）

#### 原文全存

```kotlin
    fun deleteMail(mail: ParsedMail) {
        viewModelScope.launch {
            repository.deleteMail(mail.id)
                .onSuccess {
                    val deleted = setOf(mail.id)
                    removeMailsFromCache(deleted); dismissNotifs(deleted)
                    val newStarred = _uiState.value.starredIds - mail.id
                    repository.saveStarredIds(newStarred)
                    _uiState.update { st ->
                        st.withoutDeletedMails(deleted, newStarred).copy(
                            selectedMail = if (st.selectedMail?.id == mail.id) null else st.selectedMail,
                            snackbarMessage = "已删除邮件",
                            snackbarActionLabel = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(snackbarMessage = err.message ?: "删除邮件失败", snackbarActionLabel = null)
                    }
                }
        }
    }
```

## README.md

### [B2-readme-debug-bullet] jmail1229 批 2 文档同步删除

- **归档日期**：2026-12-29
- **批次与版本**：jmail1229 批 2（基线 `8b7606b8d`）
- **状态**：已归档
- **原位置锚点**：`### 方式一：GitHub Actions 自动出包（推荐）` 列表内，位于 `- \`Jmail-release.apk\`` 条目之前
- **删除原因**：`de17c15ac` 起工作流已下线 `Jmail-debug.apk` 构建，同步清理过时文档条目
- **删除字节**：87 B

#### 原文全存

```markdown
- `Jmail-debug.apk`（开箱即可安装体验，无需预先配置 Keystore Secrets）
```
