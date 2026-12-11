package asia.jpedu.mail.ui.components

object DrawerSpec {
    const val MASK_ALPHA = 0.25f
    const val OVERLAY_SCALE = 0.14f
    const val MARK_ROTATE_MS = 300_000L
    fun clampZeta(v: Float): Float = if (v.isFinite()) v.coerceIn(0.2f, 1.2f) else 0.88f
    fun clampOmega(v: Float): Float = if (v.isFinite()) v.coerceIn(3f, 14f) else 7.1f
}
