package asia.jpedu.mail.ui.components

import android.os.Build
import android.view.RoundedCorner
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object DrawerSpec {
    const val MASK_ALPHA = 0.25f
    const val OVERLAY_SCALE = 0.14f
    const val MARK_ROTATE_MS = 300_000L
    val PUSH_CORNER = 28.dp
    val CORNER_MAX = 40.dp
    val CORNER_FALLBACK = 25.dp
    fun clampZeta(v: Float): Float = if (v.isFinite()) v.coerceIn(0.2f, 1.2f) else 0.88f
    fun clampOmega(v: Float): Float = if (v.isFinite()) v.coerceIn(3f, 14f) else 7.1f
}

@Composable
fun rememberScreenCornerDp(): Dp {
    val view = LocalView.current
    val density = LocalDensity.current
    val cfg = LocalConfiguration.current
    return remember(view, density, cfg) {
        val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val ins = view.rootWindowInsets
            intArrayOf(
                RoundedCorner.POSITION_TOP_LEFT, RoundedCorner.POSITION_TOP_RIGHT,
                RoundedCorner.POSITION_BOTTOM_RIGHT, RoundedCorner.POSITION_BOTTOM_LEFT
            ).maxOf { ins?.getRoundedCorner(it)?.radius ?: 0 }
        } else 0
        if (r > 0) with(density) { r.toDp() }.coerceIn(0.dp, DrawerSpec.CORNER_MAX) else DrawerSpec.CORNER_FALLBACK
    }
}
