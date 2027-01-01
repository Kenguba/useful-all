package asia.jpedu.mail.data.persistence

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsStorageStrategyTest {

    private class MemoryKv(var failNextPut: Boolean = false) : KeyValueStore {
        val map = LinkedHashMap<String, String>()
        override fun getString(key: String): String? = map[key]
        override fun putString(key: String, value: String) {
            if (failNextPut) {
                failNextPut = false
                error("simulated disk error")
            }
            map[key] = value
        }
        override fun remove(key: String) { map.remove(key) }
        override fun keysByPrefix(prefix: String): Set<String> = map.keys.filter { it.startsWith(prefix) }.toSet()
        override fun removeByPrefix(prefix: String) { keysByPrefix(prefix).forEach(map::remove) }
    }

    private fun defaultsJson(): JSONObject = JSONObject(
        """
        {
          "schemaVersion": 1,
          "drawer": {
            "navigationDrawerMode": "full_page",
            "navigationDrawerRatioFullPage": 100,
            "navigationDrawerRatioOverlay": 90,
            "navigationDrawerRatioPush": 90,
            "overlayPreset": "shallow",
            "overlaySinkScale": 0.02,
            "overlayMaskAlpha": 0.30,
            "edgeTouchRatioPercent": 30,
            "edgeTouchSensitivity": 100,
            "edgeTouchDampingRatio": 0.88,
            "edgeTouchStiffness": 14.0
          },
          "ui": { "themeMode": "SYSTEM", "defaultMailView": "HTML", "pageSize": 20, "accountsPanelExpanded": false, "predictiveBack": true },
          "backup": { "cloudBackupUrl": "https://api.mail.jpedu.asia/kv-backup" },
          "notifications": { "defaultEnabled": true },
          "data": {}
        }
        """.trimIndent()
    )

    @Test
    fun groupedEnvelopeRoundTripAndDottedAccountKeys() {
        val kv = MemoryKv()
        val s = SettingsStorageStrategy(kv, defaultsProvider = ::defaultsJson)
        s.putPath("drawer.navigationDrawerMode", "overlay")
        s.putPath("drawer.navigationDrawerRatioOverlay", 86)
        s.putEntry("notifications", "account_JWT|https://mail.jpedu.asia/|u@a.com", false)

        val exported = s.exportJson()
        val env = JSONObject(exported)
        assertEquals(1, env.getInt("schemaVersion"))
        assertEquals(SettingsStorageStrategy.APP_ID, env.getString("appId"))
        assertTrue(env.getString("exportedAt").endsWith("Z"))
        val settings = env.getJSONObject("settings")
        assertEquals("overlay", settings.getJSONObject("drawer").getString("navigationDrawerMode"))
        assertEquals(86, settings.getJSONObject("drawer").getInt("navigationDrawerRatioOverlay"))
        assertEquals(false, settings.getJSONObject("notifications").getBoolean("account_JWT|https://mail.jpedu.asia/|u@a.com"))

        val kv2 = MemoryKv()
        val s2 = SettingsStorageStrategy(kv2, defaultsProvider = ::defaultsJson)
        assertTrue(s2.previewImport(exported).isSuccess)
        assertTrue(s2.importJson(exported).isSuccess)
        assertEquals("overlay", s2.getString("drawer.navigationDrawerMode", ""))
        assertEquals(86, s2.getInt("drawer.navigationDrawerRatioOverlay", 0))
        assertEquals(false, s2.getBooleanEntry("notifications", "account_JWT|https://mail.jpedu.asia/|u@a.com"))
    }

    @Test
    fun rejectsLegacyRootBackupAndBadVersion() {
        val s = SettingsStorageStrategy(MemoryKv(), defaultsProvider = ::defaultsJson)
        assertTrue(s.importJson("""{"schemaVersion":1,"ui":{"themeMode":"DARK"}}""").isFailure)
        assertTrue(s.importJson("""{"schemaVersion":2,"appId":"asia.jpedu.mail","exportedAt":"2026-12-24T00:00:00Z","settings":{"drawer":{"navigationDrawerMode":"push"}}}""").isFailure)
        assertTrue(s.importJson("{bad").isFailure)
    }

    @Test
    fun crossAppAnkiImportsDrawerOnlyAndClampsValues() {
        val kv = MemoryKv()
        val s = SettingsStorageStrategy(kv, defaultsProvider = ::defaultsJson)
        s.putPath("ui.themeMode", "DARK")
        val ankiPayload =
            """
            {
              "schemaVersion": 1,
              "appId": "asia.jpedu.anki",
              "exportedAt": "2026-12-24T08:00:00Z",
              "settings": {
                "drawer": {
                  "navigationDrawerMode": "push",
                  "navigationDrawerRatioPush": 180,
                  "overlaySinkScale": 0.9,
                  "edgeTouchDampingRatio": 9.0,
                  "edgeTouchStiffness": 0.5,
                  "edgeTouchPageRatioOverrides_reviewer": 50,
                  "password": "leak"
                },
                "general": { "cardZoom": 150 }
              }
            }
            """.trimIndent()
        assertTrue(s.importJson(ankiPayload).isSuccess)
        assertEquals("push", s.getString("drawer.navigationDrawerMode", ""))
        assertEquals(100, s.getInt("drawer.navigationDrawerRatioPush", 0))
        assertEquals(0.25, s.getDouble("drawer.overlaySinkScale", 0.0), 1e-4)
        assertEquals(1.2, s.getDouble("drawer.edgeTouchDampingRatio", 0.0), 1e-4)
        assertEquals(3.0, s.getDouble("drawer.edgeTouchStiffness", 0.0), 1e-4)
        assertEquals("DARK", s.getString("ui.themeMode", ""))
        assertFalse(s.has("drawer.password"))
        assertFalse(s.has("drawer.edgeTouchPageRatioOverrides_reviewer"))
    }

    @Test
    fun saveWriteFailureDoesNotPolluteCache() {
        val kv = MemoryKv()
        val s = SettingsStorageStrategy(kv, defaultsProvider = ::defaultsJson)
        s.putPath("ui.themeMode", "LIGHT")
        kv.failNextPut = true
        val res = s.importJson(
            """{"schemaVersion":1,"appId":"asia.jpedu.mail","exportedAt":"2026-12-24T08:00:00Z","settings":{"ui":{"themeMode":"DARK"}}}"""
        )
        assertTrue(res.isFailure)
        assertEquals("LIGHT", s.getString("ui.themeMode", ""))
    }

    @Test
    fun addressBookCachePreservesRealTotalAndHasMore() {
        val repo = PageCacheRepository<List<String>>(
            store = MemoryKv(),
            gson = Gson(),
            envelopeType = object : TypeToken<CacheEnvelope<List<String>>>() {}.type,
            pageKey = "addr_book",
            mergeStrategy = ReplaceMerge()
        )
        val firstPage = (1..20).map { "u$it@jpedu.asia" }
        repo.save("acct", firstPage, total = 107, hasMore = true)
        val loaded = repo.load("acct")!!
        assertEquals(20, loaded.data.size)
        assertEquals(107, loaded.total)
        assertTrue(loaded.hasMore)
    }
}
