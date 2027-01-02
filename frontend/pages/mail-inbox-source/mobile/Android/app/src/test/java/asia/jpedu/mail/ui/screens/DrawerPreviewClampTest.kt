package asia.jpedu.mail.ui.screens

import asia.jpedu.mail.patterns.gesture.DrawerSpec
import asia.jpedu.mail.patterns.gesture.FollowDrawerMode.*
import org.junit.Assert.assertEquals
import org.junit.Test

class DrawerPreviewClampTest {
    @Test fun defaultsAndClampAt90() {
        val s = DrawerSpec.SHALLOW; val p = DrawerSpec.PLAIN
        assertEquals(listOf(100, 90, 90), listOf(FullPage, Overlay, Push).map { it.defaultRatio })
        assertEquals(listOf("shallow", 0.02f, 0.30f, 0f, 0.25f), listOf(s.overlayPreset, s.overlayScale, s.overlayMask, p.overlayScale, p.overlayMask))
        assertEquals(listOf(0, 25, 50, 75, 90), listOf(0f, 25f / 90f, 50f / 90f, 75f / 90f, 1f).map { previewPct(it, 90) })
        assertEquals(listOf(0, 0, 90, 90), listOf(-0.0722f, -0.044f, 1.044f, 1.0722f).map { previewPct(it, 90) })
        assertEquals(listOf(0f, 0f, 1f, 1f), listOf(-0.0722f, 0f, 1f, 1.0722f).map(::previewClamp))
    }
}
