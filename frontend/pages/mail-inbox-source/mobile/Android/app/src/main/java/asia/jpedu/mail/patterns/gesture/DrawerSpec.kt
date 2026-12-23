package asia.jpedu.mail.patterns.gesture

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import asia.jpedu.mail.patterns.style.deviceCornerDp

@Immutable data class OverlayConfig(val preset: String = DrawerSpec.P_SHALLOW, val scale: Float = 0.02f, val mask: Float = 0.30f, val ratio: Int = 90)

object DrawerSpec {
    const val MASK_ALPHA = 0.25f
    const val OVERLAY_SCALE = 0.14f
    const val P_SHALLOW = "shallow"; const val P_DEEP = "deep"; const val P_CUSTOM = "custom"
    val SHALLOW = OverlayConfig(P_SHALLOW, 0.02f, 0.30f, 90); val DEEP = OverlayConfig(P_DEEP, OVERLAY_SCALE, 0.30f, 94)
    val PLAIN = OverlayConfig(P_CUSTOM, 0f, MASK_ALPHA)
    fun preset(p: String?) = if (p == P_DEEP) DEEP else SHALLOW
    fun defaultConfig(modeKey: String) = if (modeKey == FollowDrawerMode.Overlay.key) SHALLOW else PLAIN
    const val SETTLE_VELOCITY_FACTOR = 0.2f
    const val MARK_ROTATE_MS = 300_000L
    val CORNER_MAX = 40.dp
    fun clampZeta(v: Float): Float = if (v.isFinite()) v.coerceIn(0.2f, 1.2f) else 0.88f
    fun clampOmega(v: Float): Float = if (v.isFinite()) v.coerceIn(3f, 14f) else 14.0f
    fun clampScale(v: Float, def: Float = SHALLOW.scale) = if (v.isFinite()) v.coerceIn(0f, 0.25f) else def
    fun clampMask(v: Float, def: Float = SHALLOW.mask) = if (v.isFinite()) v.coerceIn(0f, 0.70f) else def
}

@Composable
fun rememberScreenCornerDp(): Dp = deviceCornerDp(DrawerSpec.CORNER_MAX)
