package asia.jpedu.mail.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import asia.jpedu.mail.ui.theme.deviceCornerDp

object DrawerSpec {
    const val MASK_ALPHA = 0.25f
    const val OVERLAY_SCALE = 0.14f
    const val MARK_ROTATE_MS = 300_000L
    val CORNER_MAX = 40.dp
    fun clampZeta(v: Float): Float = if (v.isFinite()) v.coerceIn(0.2f, 1.2f) else 0.88f
    fun clampOmega(v: Float): Float = if (v.isFinite()) v.coerceIn(3f, 14f) else 7.1f
}

@Composable
fun rememberScreenCornerDp(): Dp = deviceCornerDp(DrawerSpec.CORNER_MAX)
