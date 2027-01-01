package asia.jpedu.mail.patterns.gesture

import org.junit.Assert.assertEquals
import org.junit.Test

class DrawerDefaultsContractTest {
    @Test fun defaultsMatchSpec() {
        val m = listOf(FollowDrawerMode.FullPage, FollowDrawerMode.Overlay, FollowDrawerMode.Push)
        assertEquals("full_page", m[0].key)
        assertEquals(listOf(100, 90, 90), m.map { it.defaultRatio })
        val s = DrawerSpec.SHALLOW; val p = DrawerSpec.PLAIN
        assertEquals(listOf("shallow", 0.02f, 0.30f), listOf(s.overlayPreset, s.overlayScale, s.overlayMask))
        assertEquals(listOf(0f, 0.25f, 0.88f, 14f), listOf(p.overlayScale, p.overlayMask, DrawerSpec.clampZeta(Float.NaN), DrawerSpec.clampOmega(Float.NaN)))
    }
}
