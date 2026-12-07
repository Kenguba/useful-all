package asia.jpedu.mail.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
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

/**
 * 侧边栏展开方式,对位 jpdict 正本 DrawerStyleSettings.Mode 的键与命名:
 * FullPage 整页切换(菜单整页滑入、主页同步右移如同翻页,不缩放);
 * Overlay 覆盖展开(菜单覆盖主页、遮罩渐暗、主页下沉缩放,现行档);
 * Push 推动页面(菜单在主页下层随沉降展开、推动主页右移,主页带圆角阴影)。
 * Jmail 默认 Overlay(与正本默认 FullPage 不同,为保老用户行为不变)。
 */
enum class FollowDrawerMode(val key: String) {
    FullPage("full_page"), Overlay("overlay"), Push("push");

    companion object {
        fun fromKey(key: String?): FollowDrawerMode = entries.firstOrNull { it.key == key } ?: Overlay
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Stable
class FollowDrawerState internal constructor(
    internal val anchoredState: AnchoredDraggableState<FollowDrawerValue>
) {
    internal var openOffsetPx: Float = 0f
    internal var screenWidthPx: Float = 0f

    /** 与原 DrawerState.isOpen 对齐:当前锚点值是否为 Open(拖拽过半即翻转)。 */
    val isOpen: Boolean
        get() = anchoredState.currentValue == FollowDrawerValue.Open

    /** 当前偏移(0=全关,openOffsetPx=全开);锚点未初始化前按 0 处理。 */
    val offset: Float
        get() = anchoredState.offset.let { if (it.isNaN()) 0f else it }

    /** 打开进度 0..1(面板几何、手势门与 mask 用;缩放/圆角驱动量见 ratio)。 */
    val progress: Float
        get() = if (openOffsetPx > 0f) (offset / openOffsetPx).coerceIn(0f, 1f) else 0f

    /**
     * 侧栏宽占屏宽比 r=当前已露侧栏宽/屏幕全宽(ken 定版:缩放/圆角/阴影的共同驱动量;mask 另按 progress 驱动、终值恒 0.46)。
     * 覆盖/推动档面板仅约屏宽 70%,全开 r 只到约 0.7;只有侧栏真全屏时 r 才恰好到 1。
     */
    val ratio: Float
        get() = if (screenWidthPx > 0f) (offset / screenWidthPx).coerceIn(0f, 1f) else 0f

    suspend fun open() {
        anchoredState.animateTo(FollowDrawerValue.Open)
    }

    suspend fun close() {
        anchoredState.animateTo(FollowDrawerValue.Closed)
    }

    /** 闸门拖拽:直接喂位移增量,抽屉跟随手指移动。 */
    fun dispatchDrag(delta: Float): Float = anchoredState.dispatchRawDelta(delta)

    /**
     * 闸门松手:按当前速度 settle 到最近锚点(抽屉自身的位置/速度阈值判定去留)。
     * 落位初速封顶 ±1500 px/s(ken 定版):封顶以下仍跟力度走(轻推慢消失、重推快消失),
     * 超过封顶不再更快——快拉时弹簧接住的能量过大正是回弹晃动过重的主因;400.dp/s 判定阈值不动。
     */
    suspend fun settleDrag(velocity: Float) {
        anchoredState.settle(velocity.coerceIn(-1500f, 1500f))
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
                // 开合/settle 走弹簧(弹性沉降;阻尼 0.8 为 ken 定版:晃动约为 0.65 时一半);拖拽直驱不经此规格、仍 1:1。
                snapAnimationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
                decayAnimationSpec = exponentialDecay()
            )
        )
    }
}

/**
 * 抽屉宿主,三档展开方式共用同一 AnchoredDraggableState 与进度:
 * Overlay 内容层静止下沉缩放、遮罩在内容之上、面板滑入覆盖;
 * FullPage 面板占满全宽滑入、内容层与面板边缘同步右移(整页横滑);
 * Push 面板在内容下层(左中锚沉降展开)、内容层全尺寸右移压住面板(圆角+阴影在内容层),点内容区关闭。
 * 锚点随生效面板宽度更新(FullPage 为全宽,其余为 drawerWidth,默认 304.dp)。
 * 面板内容由调用方自有 Surface 承载(脱离 ModalDrawerSheet 的 360.dp 上限),整页档真全宽。
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Composable
fun FollowNavigationDrawer(
    state: FollowDrawerState,
    drawerContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    drawerWidth: Dp = 304.dp,
    mode: FollowDrawerMode = FollowDrawerMode.Overlay,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        // 面板宽一律由调用方按当前模式比例算好的 drawerWidth 决定(整页档默认比例 100 即全宽;比例改小按比例收窄,对位正本 ratio 驱动)。
        val effWidth = drawerWidth
        val widthPx = with(density) { effWidth.toPx() }
        SideEffect {
            state.openOffsetPx = widthPx
            state.screenWidthPx = with(density) { maxWidth.toPx() }
            state.anchoredState.updateAnchors(
                DraggableAnchors {
                    FollowDrawerValue.Closed at 0f
                    FollowDrawerValue.Open at widthPx
                }
            )
        }
        val panel: @Composable () -> Unit = {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(effWidth)
                    .then(
                        if (mode == FollowDrawerMode.Push) {
                            // 下层面板沉降展开(正本 Push 几何):左中锚,自左偏 -12.dp、上偏 10.dp、缩放 0.958 随进度归位。
                            Modifier.graphicsLayer {
                                val rest = 1f - state.progress
                                translationX = -12.dp.toPx() * rest
                                translationY = 10.dp.toPx() * rest
                                val sc = 1f - 0.042f * rest
                                scaleX = sc
                                scaleY = sc
                                transformOrigin = TransformOrigin(0f, 0.5f)
                            }
                        } else {
                            // 面板在页面上投柔和阴影卖深度(与 Push 内容影同口径 16.dp×r;形状对位面板圆角、clip 关,影落在页面一侧不画硬边)。
                            Modifier.offset { IntOffset((state.offset.roundToInt() - widthPx.roundToInt()).coerceAtMost(0), 0) }
                                .graphicsLayer {
                                    shadowElevation = 16.dp.toPx() * state.ratio
                                    shape = RoundedCornerShape(topEnd = 18.dp, bottomEnd = 18.dp)
                                    clip = false
                                }
                        }
                    )
                    .pointerInput(Unit) {
                        // 面板触摸兜底消费:Main 段在本节点修饰链里晚于 anchoredDraggable、且晚于面板子节点
                        // (行/格子点击、抽屉自身竖滚都在 Main 段先处理),剩下的未消费事件(如面板处竖拖——
                        // 抽屉竖滚滚不动时不消费、Surface 与行本身不消费拖动)在此全量吃掉,不许穿透到
                        // 背后主界面列表(scrim 只守面板右缘以外,面板区此前无总消费口,即穿透根因)。
                        awaitPointerEventScope {
                            while (true) {
                                awaitPointerEvent(PointerEventPass.Main).changes.forEach { it.consume() }
                            }
                        }
                    }
                    .anchoredDraggable(state = state.anchoredState, orientation = Orientation.Horizontal)
                    .semantics {
                        if (state.offset <= 0f) invisibleToUser()
                    }
            ) {
                drawerContent()
            }
        }
        if (mode == FollowDrawerMode.Push) panel()
        // 位移/下沉缩放只走绘制变换、不进 graphicsLayer:图层变换会经坐标逆映射污染手势
        // 坐标(缩放放大 1/s、位移令速度采样≈0);绘制变换不动坐标系。缩放严格 1-0.14×r
        // (r=侧栏宽/屏宽,见 state.ratio,钳 [0,1];侧栏全屏才到 0.86),正中锚、无额外缓动。
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    // mask 单层构图(全开等效 alpha 恒 0.46):Overlay/FullPage 只由 scrim 单层承担;
                    // Push 露出区(面板右缘以外)在此打底 0.46×progress,内容本体由其内 mask 同值承担,互不叠加。
                    if (mode == FollowDrawerMode.Push) drawRect(color = Color.Black, alpha = 0.46f * state.progress, topLeft = Offset(state.offset, 0f), size = Size(size.width - state.offset, size.height))
                    val tx = if (mode == FollowDrawerMode.Overlay) 0f else state.offset
                    // Push 对 ken 定版层级:主界面全尺寸(不缩放)右移压住侧栏,自身圆角+阴影落在侧栏之上、右缘出屏;
                    // 缩放档只剩 Overlay 一档(1-0.14×r)。
                    val s = if (mode == FollowDrawerMode.Overlay) 1f - 0.14f * state.ratio else 1f
                    with(drawContext.canvas) {
                        save()
                        translate(tx, 0f)
                        translate(size.width / 2f, size.height / 2f)
                        scale(s, s)
                        translate(-size.width / 2f, -size.height / 2f)
                        drawContent()
                        restore()
                    }
                }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        // 恒等变换图层:主场四角圆角(18.dp×r)+推动档阴影(16.dp×r)。
                        if (mode == FollowDrawerMode.Push) shadowElevation = 16.dp.toPx() * state.ratio
                        shape = RoundedCornerShape(18.dp * state.ratio)
                        clip = state.progress > 0f
                    }
                    .then(
                        if (mode == FollowDrawerMode.Push) {
                            // 推动档 mask:与 scrim 同值。
                            Modifier.drawWithContent {
                                drawContent()
                                drawRect(color = Color.Black, alpha = 0.46f * state.progress)
                            }
                        } else {
                            Modifier
                        }
                    )
            ) {
                content()
            }
        }
        when (mode) {
            FollowDrawerMode.Overlay -> FollowDrawerScrim(state = state, onClose = { scope.launch { state.close() } })
            FollowDrawerMode.Push -> FollowDrawerPushDismiss(state = state, onClose = { scope.launch { state.close() } })
            FollowDrawerMode.FullPage -> FollowDrawerScrim(state = state, onClose = { scope.launch { state.close() } })
        }
        if (mode != FollowDrawerMode.Push) panel()
    }
}

/**
 * mask 层手势(Overlay/FullPage 的 scrim 与 Push 的点按关闭层共用):抽屉打开(进度>0)时,
 * 面板右缘以外的内容区触摸在 Initial 段全量消费——行滑动/列表滚动/行点击都只认未被消费的
 * 按下,消费即全灭;未越触摸阈值的点按仍按既有行为关抽屉。面板区不拦,面板自身拖拽关不受
 * 影响;本层出现前已按下的指针不进拦截集,闸门拖拽不被中途截断;抽屉关闭时本层不组合、零影响。
 */
private fun Modifier.maskGestures(
    state: FollowDrawerState,
    rightEdge: () -> Float,
    onClose: () -> Unit
): Modifier = pointerInput(state) {
    awaitPointerEventScope {
        val blocked = mutableSetOf<PointerId>()
        var tapId: PointerId? = null
        var tapStart = Offset.Zero
        var tapMoved = false
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            for (change in event.changes) {
                when (event.type) {
                    PointerEventType.Press -> {
                        if (tapId != null) tapMoved = true
                        if (state.progress > 0f && change.position.x > rightEdge()) {
                            blocked += change.id
                            change.consume()
                            if (tapId == null) {
                                tapId = change.id
                                tapStart = change.position
                                tapMoved = false
                            }
                        }
                    }
                    PointerEventType.Move -> {
                        if (change.id in blocked) {
                            change.consume()
                            if (change.id == tapId &&
                                (change.position - tapStart).getDistance() > viewConfiguration.touchSlop
                            ) {
                                tapMoved = true
                            }
                        }
                    }
                    PointerEventType.Release -> {
                        if (change.id in blocked) {
                            change.consume()
                            if (change.id == tapId && !tapMoved) onClose()
                        }
                        if (change.id == tapId) tapId = null
                        blocked -= change.id
                    }
                    PointerEventType.Scroll -> {
                        if (state.progress > 0f && change.position.x > rightEdge()) change.consume()
                    }
                    else -> Unit
                }
            }
        }
    }
}

/** 推动档的点按关闭层:透明层随内容层右移同幅覆盖内容区(对位正本 dismiss 层跟随 pageX)。 */
@Composable
private fun FollowDrawerPushDismiss(state: FollowDrawerState, onClose: () -> Unit) {
    // 可见性直读 progress(组合期读快照即订阅 offset),不经 derivedStateOf:其记录只订阅首算时
    // 读到的状态,progress 被 openOffsetPx 守卫(SideEffect 前为 0)短路漏读 offset 时,记录空
    // 依赖便永不重算、整层永不进组合树——遮罩不画、触摸不拦的根因。
    if (state.progress <= 0f) return
    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset { IntOffset(state.offset.roundToInt(), 0) }
            .maskGestures(state = state, rightEdge = { 0f }, onClose = onClose)
    )
}

@Composable
private fun FollowDrawerScrim(state: FollowDrawerState, onClose: () -> Unit) {
    // 可见性直读 progress(理由见 FollowDrawerPushDismiss 注),不经 derivedStateOf。
    if (state.progress <= 0f) return
    Box(
        modifier = Modifier
            .fillMaxSize()
            .semantics {
                onClick(label = "关闭导航菜单") { onClose(); true }
            }
            .maskGestures(state = state, rightEdge = { state.offset }, onClose = onClose)
            .drawWithContent {
                drawRect(color = Color.Black, alpha = 0.46f * state.progress)
            }
    )
}
