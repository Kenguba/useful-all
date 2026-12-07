package asia.jpedu.mail.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.invisibleToUser
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// 自研抽屉宿主(修改 19.2):material3 1.3.1 的 DrawerState 不开放偏移驱动接口(anchoredDraggableState 为
// internal),抽屉只能整段动画弹开、无法跟手;这里用 foundation 公开的 AnchoredDraggableState 自建宿主,
// 对外语义与原 DrawerState 对齐(open/close 走动画、isOpen 看当前锚点值),闸门拖拽改走
// dispatchDrag/settleDrag 直接驱动偏移,实现 1:1 跟手(修改 19.5 起闸门先读位移、后 consume)。预返回(predictive back)未接。
enum class FollowDrawerValue { Closed, Open }

@OptIn(ExperimentalFoundationApi::class)
@Stable
class FollowDrawerState internal constructor(
    internal val anchoredState: AnchoredDraggableState<FollowDrawerValue>
) {
    internal var openOffsetPx: Float = 0f

    /** 与原 DrawerState.isOpen 对齐:当前锚点值是否为 Open(拖拽过半即翻转)。 */
    val isOpen: Boolean
        get() = anchoredState.currentValue == FollowDrawerValue.Open

    /** 当前偏移(0=全关,openOffsetPx=全开);锚点未初始化前按 0 处理。 */
    val offset: Float
        get() = anchoredState.offset.let { if (it.isNaN()) 0f else it }

    /** 打开进度 0..1(遮罩透明度用)。 */
    val progress: Float
        get() = if (openOffsetPx > 0f) (offset / openOffsetPx).coerceIn(0f, 1f) else 0f

    suspend fun open() {
        anchoredState.animateTo(FollowDrawerValue.Open)
    }

    suspend fun close() {
        anchoredState.animateTo(FollowDrawerValue.Closed)
    }

    /** 闸门拖拽:直接喂位移增量,抽屉跟随手指移动。 */
    fun dispatchDrag(delta: Float): Float = anchoredState.dispatchRawDelta(delta)

    /** 闸门松手:按当前速度 settle 到最近锚点(抽屉自身的位置/速度阈值判定去留)。 */
    suspend fun settleDrag(velocity: Float) {
        anchoredState.settle(velocity)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun rememberFollowDrawerState(): FollowDrawerState {
    val density = LocalDensity.current
    // 与 material3 抽屉同值(DrawerVelocityThreshold = 400.dp)。原 125.dp 过低:慢拉松手速度即越阈,
    // settle 的 computeTarget 便不再看位置、直接取速度方向锚点全开(修改 19.4 根因修正)。
    val velocityThresholdPx = with(density) { 400.dp.toPx() }
    return remember {
        FollowDrawerState(
            AnchoredDraggableState(
                initialValue = FollowDrawerValue.Closed,
                positionalThreshold = { totalDistance -> totalDistance * 0.5f },
                velocityThreshold = { velocityThresholdPx },
                // 开合/settle 走弹簧(弹性沉降);拖拽直驱不经此规格、仍 1:1。
                snapAnimationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
                decayAnimationSpec = exponentialDecay()
            )
        )
    }
}

/**
 * 抽屉宿主:内容层在底(随进度下沉缩放、全开 0.78、正中锚、只动变换层),
 * 遮罩随进度变暗且点击关闭,抽屉面板按 state.offset 平移,
 * 面板自身可横拖跟手关。锚点随面板宽度(默认与现行 ModalDrawerSheet 一致的 304.dp)更新。
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Composable
fun FollowNavigationDrawer(
    state: FollowDrawerState,
    drawerContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    drawerWidth: Dp = 304.dp,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val widthPx = with(density) { drawerWidth.toPx() }
    SideEffect {
        state.openOffsetPx = widthPx
        state.anchoredState.updateAnchors(
            DraggableAnchors {
                FollowDrawerValue.Closed at 0f
                FollowDrawerValue.Open at widthPx
            }
        )
    }
    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val s = 1f - 0.22f * state.progress
                    scaleX = s
                    scaleY = s
                }
        ) {
            content()
        }
        FollowDrawerScrim(state = state, onClose = { scope.launch { state.close() } })
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(drawerWidth)
                .offset { IntOffset(state.offset.roundToInt() - widthPx.roundToInt(), 0) }
                .anchoredDraggable(state = state.anchoredState, orientation = Orientation.Horizontal)
                .semantics {
                    if (state.offset <= 0f) invisibleToUser()
                }
        ) {
            drawerContent()
        }
    }
}

@Composable
private fun FollowDrawerScrim(state: FollowDrawerState, onClose: () -> Unit) {
    val visible by remember { derivedStateOf { state.progress > 0f } }
    if (!visible) return
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .semantics {
                onClick(label = "关闭导航菜单") { onClose(); true }
            }
            .clickable(interactionSource = interactionSource, indication = null) { onClose() }
            .drawWithContent {
                drawRect(color = Color.Black, alpha = 0.56f * state.progress)
            }
    )
}
