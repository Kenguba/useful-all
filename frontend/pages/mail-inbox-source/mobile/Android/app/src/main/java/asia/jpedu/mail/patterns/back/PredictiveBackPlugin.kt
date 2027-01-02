package asia.jpedu.mail.patterns.back

import asia.jpedu.mail.patterns.gesture.DrawerSpec
import asia.jpedu.mail.patterns.gesture.FollowDrawerState
import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * 预返回插件(ken 定版,插件化:策略模式+依赖倒置)。
 *
 * 返回中枢只认本文件的挂载点与 jm_settings 开关 ui.predictiveBack,不认实现细节:
 * 软脱=关开关,行为立即回到无预返回的旧路;硬脱=删本文件+宿主注册一处,核心零改动。
 * 批次一仅接抽屉层:抽屉本就按偏移驱动,手势进度直喂位移;预览期只动画面、不动任何状态,
 * 闩锁收口在插件内(手势途中 isOpen 翻转或进度抵 1f 均不撤挂载),提交才执行 onCommit,
 * 取消按抽屉同一弹簧规格平滑弹回全开。
 */
@Composable
fun DrawerPredictiveBack(
    enabled: Boolean,
    drawerState: FollowDrawerState,
    onCommit: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val currentOnCommit by rememberUpdatedState(onCommit)
    var inGesture by remember { mutableStateOf(false) }
    PredictiveBackHandler(enabled = enabled || inGesture) { progress: Flow<BackEventCompat> ->
        inGesture = true
        var sawProgress = false
        try {
            progress.collect { ev ->
                sawProgress = true
                val width = drawerState.openOffsetPx
                if (width > 0f) {
                    val p = ev.progress.coerceIn(0f, 1f)
                    val delta = width * (1f - p) - drawerState.offset
                    if (delta != 0f) drawerState.dispatchDrag(delta, fromGate = false)
                }
            }
            // 流程正常走完=手势已提交(或普通返回键直达):此刻才真正执行返回动作
            currentOnCommit()
        } catch (_: CancellationException) {
            // 取消=用户反悔:本协程正在被取消,另起协程按抽屉同一弹簧规格平滑弹回全开
            if (sawProgress) scope.launch { drawerState.open() }
        } finally {
            inGesture = false
        }
    }
}

/** 批次二:页面层。参数单点＋位移策略＋进度状态＋托管器,与抽屉层同一手势契约。 */
object PredictiveBackSpec {
    const val PEEK_REMAIN_PX: Float = 32f
    const val VERTICAL_FRACTION: Float = 1f
}

interface PageBackTransform {
    fun dx(progress: Float, width: Float): Float = 0f
    fun dy(progress: Float, height: Float): Float = 0f
}

object HorizontalPageTransform : PageBackTransform {
    override fun dx(progress: Float, width: Float): Float = progress * width
}

object VerticalPageTransform : PageBackTransform {
    override fun dy(progress: Float, height: Float): Float =
        progress * height * PredictiveBackSpec.VERTICAL_FRACTION
}

class PagePredictiveBackState {
    val progressState: MutableFloatState = mutableFloatStateOf(0f)
    internal val animatable: Animatable<Float, AnimationVector1D> = Animatable(0f)
    internal var cancelJob: Job? = null
    internal var commitJob: Job? = null
    internal var spanPx: Float = 0f
    internal var committing: Boolean = false; internal var commitSeq: Long = 0L; internal var boundKey: Any? = null
    internal var onTriggerCommit: (() -> Unit)? = null
    internal fun syncLayerKey(key: Any?) { if (boundKey != key) { boundKey = key; progressState.floatValue = 0f } }
    fun triggerCommit(fallback: () -> Unit) { onTriggerCommit?.invoke() ?: fallback() }
}

private suspend fun PagePredictiveBackState.animateSpring(target: Float, edgeDamping: Float, edgeStiffness: Float, v0: Float = 0f) {
    animatable.snapTo(progressState.floatValue)
    val w = DrawerSpec.clampOmega(edgeStiffness)
    animatable.animateTo(target, if (target >= 1f) tween(230, easing = FastOutLinearInEasing) else spring(DrawerSpec.clampZeta(edgeDamping), w * w, 0.002f), v0) { progressState.floatValue = value }
}

@Composable
fun rememberPagePredictiveBackState(): PagePredictiveBackState = remember { PagePredictiveBackState() }

fun Modifier.predictiveBackTransform(
    state: PagePredictiveBackState,
    transform: PageBackTransform,
    active: Boolean
): Modifier {
    if (!active) return this
    return graphicsLayer {
        clip = true
        state.spanPx = if (transform === VerticalPageTransform) size.height else size.width
        val p = state.progressState.floatValue
        translationX = transform.dx(p, size.width)
        translationY = transform.dy(p, size.height)
    }
}

@Composable
fun PagePredictiveBack(
    enabled: Boolean,
    state: PagePredictiveBackState,
    edgeDamping: Float,
    edgeStiffness: Float,
    layerKey: Any? = null,
    onCommit: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val currentOnCommit by rememberUpdatedState(onCommit)
    var inGesture by remember { mutableStateOf(false) }
    suspend fun runCommit(seq: Long, v0: Float = 0f) {
        try { state.animateSpring(1f, edgeDamping, edgeStiffness, v0); state.progressState.floatValue = 1f; currentOnCommit() } finally { if (state.commitSeq == seq) state.committing = false }
    }
    SideEffect {
        state.syncLayerKey(layerKey)
        state.onTriggerCommit = if (enabled) ({ if (!state.committing) { state.committing = true; val seq = ++state.commitSeq; state.cancelJob?.cancel(); state.commitJob = scope.launch { runCommit(seq) } } }) else null
    }
    LaunchedEffect(layerKey) {
        state.commitJob?.cancel(); state.cancelJob?.cancel(); state.committing = false
        state.progressState.floatValue = 0f; state.animatable.snapTo(0f)
    }
    PredictiveBackHandler(enabled = enabled || inGesture) { progress: Flow<BackEventCompat> ->
        inGesture = true; state.commitJob?.cancel(); state.cancelJob?.cancel(); state.committing = false
        var sawProgress = false; var lp = 0f; var lt = 0L; var v = 0f
        fun rv(a: Float, b: Float) = if (lt > 0L && System.nanoTime() - lt <= 100_000_000L) v.coerceIn(a, b) else 0f
        try {
            progress.collect { ev ->
                sawProgress = true
                val s = if (state.spanPx > 0f) (1f - PredictiveBackSpec.PEEK_REMAIN_PX / state.spanPx).coerceAtLeast(0f) else 1f
                val p = ev.progress.coerceIn(0f, 1f) * s; val t = System.nanoTime()
                if (lt > 0L) { val dt = (t - lt) * 1e-9f; if (dt in 0.004f..0.15f) v = v * 0.4f + (p - lp) / dt * 0.6f }
                lp = p; lt = t; state.progressState.floatValue = p
            }
            if (!state.committing) { state.committing = true; state.commitJob = scope.launch { runCommit(++state.commitSeq, rv(0f, 6f)) } }
        } catch (_: CancellationException) {
            if (sawProgress) state.cancelJob = scope.launch { state.animateSpring(0f, edgeDamping, edgeStiffness, rv(-6f, 0f)) }
            else state.progressState.floatValue = 0f
        } finally {
            inGesture = false
        }
    }
}
