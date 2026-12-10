package asia.jpedu.mail.ui.components

import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
    /** 全屏页偷看推满时原页剩余可见宽度(物理像素,共用口径,ken 定 32px;与间距档位的 dp 不是一回事)。 */
    const val PEEK_REMAIN_PX: Float = 32f

    /** 提交补完时长(毫秒):松手后先把进度顺势补满再切换状态,消除回弹闪跳。 */
    const val COMMIT_ANIM_MILLIS: Int = 150
    const val VERTICAL_FRACTION: Float = 0.5f
}

interface PageBackTransform {
    fun dx(progress: Float, width: Float): Float = 0f
    fun dy(progress: Float, height: Float): Float = 0f
}

object HorizontalPageTransform : PageBackTransform {
    override fun dx(progress: Float, width: Float): Float =
        progress * (width - PredictiveBackSpec.PEEK_REMAIN_PX).coerceAtLeast(0f)
}

object VerticalPageTransform : PageBackTransform {
    override fun dy(progress: Float, height: Float): Float =
        progress * height * PredictiveBackSpec.VERTICAL_FRACTION
}

class PagePredictiveBackState {
    val progressState: MutableFloatState = mutableFloatStateOf(0f)
    internal val animatable: Animatable<Float, AnimationVector1D> = Animatable(0f)
    internal var cancelJob: Job? = null
    internal var suppressExit by mutableStateOf(false)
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
        val p = state.progressState.floatValue
        translationX = transform.dx(p, size.width.toFloat())
        translationY = transform.dy(p, size.height.toFloat())
    }
}

@Composable
fun PagePredictiveBack(
    enabled: Boolean,
    state: PagePredictiveBackState,
    springZeta: Float,
    springOmega: Float,
    onCommit: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val currentOnCommit by rememberUpdatedState(onCommit)
    var inGesture by remember { mutableStateOf(false) }
    PredictiveBackHandler(enabled = enabled || inGesture) { progress: Flow<BackEventCompat> ->
        inGesture = true
        state.cancelJob?.cancel()
        state.suppressExit = false
        var sawProgress = false
        try {
            progress.collect { ev ->
                sawProgress = true
                state.progressState.floatValue = ev.progress.coerceIn(0f, 1f)
            }
            val from = state.progressState.floatValue
            state.animatable.snapTo(from)
            state.animatable.animateTo(1f, tween(PredictiveBackSpec.COMMIT_ANIM_MILLIS)) {
                state.progressState.floatValue = value
            }
            state.suppressExit = true
            currentOnCommit()
            state.progressState.floatValue = 0f
            state.animatable.snapTo(0f)
            scope.launch { withFrameNanos {}; withFrameNanos {}; state.suppressExit = false }
        } catch (_: CancellationException) {
            if (sawProgress) {
                val from = state.progressState.floatValue
                state.cancelJob = scope.launch {
                    state.animatable.snapTo(from)
                    val z = if (springZeta.isFinite()) springZeta.coerceIn(0.2f, 1.2f) else 0.88f
                    val w = if (springOmega.isFinite()) springOmega.coerceIn(3f, 14f) else 7.1f
                    state.animatable.animateTo(
                        0f,
                        spring(dampingRatio = z, stiffness = w * w)
                    ) { state.progressState.floatValue = value }
                }
            } else {
                state.progressState.floatValue = 0f
            }
        } finally {
            inGesture = false
        }
    }
}
