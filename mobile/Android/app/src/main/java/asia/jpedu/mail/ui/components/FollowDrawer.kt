package asia.jpedu.mail.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.invisibleToUser
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign

// 自研抽屉宿主(修改 19.2):material3 1.3.1 的 DrawerState 不开放偏移驱动接口(anchoredDraggableState 为
// internal),抽屉只能整段动画弹开、无法跟手;这里用 foundation 公开的 AnchoredDraggableState 自建宿主,
// 对外语义与原 DrawerState 对齐(open/close 走动画、isOpen 看当前锚点值),闸门拖拽改走
// dispatchDrag/settleDrag 直接驱动偏移,实现 1:1 跟手(修改 19.5 起闸门先读位移、后 consume)。预返回(predictive back)未接。
/** 灵敏度(0..100,全局一份存 jm_settings 的 ui.drawerSensitivity,分界线页可调、默认 50)到去留位置线的映射:50 → 11/30(2/5 与 1/3 的中间值,ken 定),0 → 0.5、100 → 约 0.233。 */
internal fun drawerSensitivityFraction(sensitivity: Int): Float =
    0.5f - (0.5f - 0.2333f) * (sensitivity.coerceIn(0, 100) / 100f)

/** 灵敏度到去留速度线(dp/s):50 → 325(400 与 250 的中间值,ken 定),0 → 500、100 → 150。 */
internal fun drawerSensitivityVelocityDp(sensitivity: Int): Float =
    500f - 3.5f * sensitivity.coerceIn(0, 100)
enum class FollowDrawerValue { Closed, Open }

/**
 * 侧边栏模式,对位 jpdict 正本 DrawerModeSettings.Mode 的键与命名:
 * FullPage 整页切换(菜单整页滑入、主页同步右移如同翻页,不缩放);
 * Overlay 覆盖展开(菜单覆盖主页、遮罩渐暗、主页下沉缩放,现行档);
 * Push 推动页面(菜单在主页下层随沉降展开、推动主页右移,主页带圆角、无阴影)。
 * Jmail 默认 Overlay(与正本默认 FullPage 不同,为保老用户行为不变)。
 */
enum class FollowDrawerMode(val key: String, val defaultRatio: Int) {
    FullPage("full_page", 100), Overlay("overlay", 90), Push("push", 90);

    companion object {
        fun fromKey(key: String?): FollowDrawerMode = entries.firstOrNull { it.key == key } ?: FullPage
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Stable
class FollowDrawerState internal constructor(
    internal val anchoredState: AnchoredDraggableState<FollowDrawerValue>,
    internal var velTh: Float,
    internal val fractionState: MutableFloatState
) {
    /** 当前灵敏度映射出的去留位置线(宿主按 jm_settings 灵敏度写入,框架 positionalThreshold 同源读此值)。 */
    val posFraction: Float get() = fractionState.floatValue

    /** 当前弹簧规格(宿主按 jm_settings 的 ζ/ω 写入,k=ω²;settleDrag 与 open/close 共用,不走框架构造规格)。 */
    internal var springSpec: AnimationSpec<Float> = spring(dampingRatio = 0.88f, stiffness = 50f)
    internal var openOffsetPx: Float = 0f
    internal var screenWidthPx: Float = 0f
    internal var gateDragging: Boolean by mutableStateOf(false)
    /** 最近一次闸门喂入时刻(兜底静默判据,非快照量)。 */
    internal var lastGateDragMs: Long = 0L

    /** 与原 DrawerState.isOpen 对齐:当前锚点值是否为 Open(拖拽过半即翻转)。 */
    val isOpen: Boolean
        get() = anchoredState.currentValue == FollowDrawerValue.Open

    /** 当前偏移(0=全关,openOffsetPx=全开);锚点未初始化前按 0 处理。 */
    val offset: Float
        get() = anchoredState.offset.let { if (it.isNaN()) 0f else it }

    /** 打开进度 0..1(面板几何、手势门与 mask 用;缩放/圆角驱动量见 ratio)。 */
    val progress: Float
        get() {
            val o = offset
            return if (openOffsetPx > 0f) (o / openOffsetPx).coerceIn(0f, 1f) else 0f
        }

    /**
     * 侧栏宽占屏宽比 r=当前已露侧栏宽/屏幕全宽(ken 定版:缩放/圆角/阴影的共同驱动量;mask 另按 progress 驱动、三档满开终值恒 0.3)。
     * 覆盖/推动档面板仅约屏宽 70%,全开 r 只到约 0.7;只有侧栏真全屏时 r 才恰好到 1。
     */
    val ratio: Float
        get() {
            val o = offset
            return if (screenWidthPx > 0f) (o / screenWidthPx).coerceIn(0f, 1f) else 0f
        }

    suspend fun open() = settleTo(FollowDrawerValue.Open)

    suspend fun close() = settleTo(FollowDrawerValue.Closed)

    /** 程序化开合与拖拽落位共用同一弹簧规格(jm_settings 的 ζ/ω),不走框架 animateTo 的构造规格。 */
    private suspend fun settleTo(target: FollowDrawerValue) {
        gateDragging = false
        anchoredState.anchoredDrag(target) { a, t ->
            a.positionOf(t).takeIf { !it.isNaN() }?.let { animate(offset, it, 0f, springSpec) { v, u -> dragTo(v, u) } }
        }
    }

    /** 拖拽位移直喂,抽屉跟随手指移动。fromGate 仅闸门拖拽传 true:置位 gateDragging 冻结 Push 命中框;面板直拖不抑制 pushHitShift,命中框随抽屉同步。 */
    fun dispatchDrag(delta: Float, fromGate: Boolean = true): Float {
        if (fromGate) {
            gateDragging = true
            lastGateDragMs = System.currentTimeMillis()
        }
        return anchoredState.dispatchRawDelta(delta)
    }

    /** 原始速度判去留(速度线/位置线由灵敏度映射,默认 50 → ±325.dp/s、慢拖过 11/30 即开),落位初速 ×0.2 封顶 ±1000 px/s。关侧与面板直拖同口径:起点为 Open 时左移过位置线(即 progress<1−位置线)即关,两条链路对称一致。 */
    suspend fun settleDrag(velocity: Float) {
        gateDragging = false
        val posTh = if (anchoredState.settledValue == FollowDrawerValue.Open) 1f - posFraction else posFraction
        val target = if (velocity >= velTh || (velocity > -velTh && progress >= posTh)) FollowDrawerValue.Open else FollowDrawerValue.Closed
        anchoredState.anchoredDrag(target) { a, t ->
            a.positionOf(t).takeIf { !it.isNaN() }?.let { animate(offset, it, (velocity * 0.2f).coerceIn(-1000f, 1000f), springSpec) { v, u -> dragTo(v, u) } }
        }
    }
}


// 面板直拖:与闸门同一套拖拽-落位(原位替换框架 anchoredDraggable——其默认落位把 fling 速度原样喂弹簧、没有 ×0.2 换算,快滑即快消失)。
// Initial 段先于面板内子项判定:横向占优过 touchSlop 才认领,认领后位移经 dispatchDrag 1:1 跟手,松手走 settleDrag(原始速度判去留、落位初速 ×0.2 封顶 ±1000);纵滑不认领,面板内滚动与子项点按照常。
@Composable
private fun Modifier.panelDrawerDrag(state: FollowDrawerState): Modifier {
    val scope = rememberCoroutineScope()
    var settleJob by remember { mutableStateOf<Job?>(null) }
    return pointerInput(state) {
        awaitPointerEventScope {
            while (true) {
                val down = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.changedToDown() } ?: continue
                val pid = down.id
                var dx = 0f
                var dy = 0f
                var fired = false
                var done = false
                var settled = false
                val tracker = VelocityTracker()
                tracker.addPosition(down.uptimeMillis, down.position)
                try {
                    while (!done) {
                        val ev = awaitPointerEvent(PointerEventPass.Initial)
                        val ch = ev.changes.firstOrNull { it.id == pid } ?: break
                        if (fired) ev.changes.forEach { if (it.id != pid) it.consume() }
                        tracker.addPosition(ch.uptimeMillis, ch.position)
                        if (fired) {
                            state.dispatchDrag(ch.positionChange().x, fromGate = false)
                            ch.consume()
                        } else {
                            val d = ch.positionChange()
                            dx += d.x
                            dy += d.y
                            val adx = abs(dx)
                            val ady = abs(dy)
                            if (adx > viewConfiguration.touchSlop || ady > viewConfiguration.touchSlop) {
                                if (adx > ady) {
                                    fired = true
                                    settleJob?.cancel()
                                    state.dispatchDrag(dx - sign(dx) * viewConfiguration.touchSlop, fromGate = false)
                                    ch.consume()
                                } else break
                            }
                        }
                        if (!ch.pressed) done = true
                    }
                    if (fired) {
                        settled = true
                        val velocityX = tracker.calculateVelocity().x
                        settleJob = scope.launch { state.settleDrag(velocityX) }
                    }
                } finally {
                    if (fired && !settled) settleJob = scope.launch { state.settleDrag(0f) }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun rememberFollowDrawerState(): FollowDrawerState {
    val density = LocalDensity.current
    // 速度线初值取灵敏度默认 50 的 325.dp(宿主 SideEffect 按 jm_settings 现值覆盖 state.velTh)。
    val velocityThresholdPx = with(density) { 325.dp.toPx() }
    val fractionState = remember { mutableFloatStateOf(drawerSensitivityFraction(50)) }
    return remember {
        FollowDrawerState(
            AnchoredDraggableState(
                initialValue = FollowDrawerValue.Closed,
                positionalThreshold = { it * fractionState.floatValue },
                velocityThreshold = { velocityThresholdPx },
                // 开合/settle 走弹簧(弹性沉降;阻尼 0.88(ken 定版):几乎不回弹、不晃,顺滑收尾);拖拽直驱不经此规格、仍 1:1。
                // 刚度 MediumLow→Low→VeryLow(ken 两度指出落位返回过快、逐档放缓):阻尼 0.88 不变,开合与 settle 共用此规格、一处生效。
                snapAnimationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessVeryLow),
                decayAnimationSpec = exponentialDecay()
            ),
            velocityThresholdPx,
            fractionState
        )
    }
}

private inline fun androidx.compose.ui.graphics.drawscope.DrawScope.withDrawerCardTransform(
    tx: Float, mode: FollowDrawerMode, ratio: Float, block: () -> Unit
) {
    val s = if (mode == FollowDrawerMode.Overlay) 1f - DrawerSpec.OVERLAY_SCALE * ratio else 1f
    with(drawContext.canvas) {
        save(); translate(tx, 0f); translate(size.width / 2f, size.height / 2f); scale(s, s)
        translate(-size.width / 2f, -size.height / 2f); block(); restore()
    }
}

/**
 * 抽屉宿主,三档展开方式共用同一 AnchoredDraggableState 与进度:
 * Overlay 内容层静止下沉缩放、遮罩在内容之上、面板滑入覆盖;
 * FullPage 面板占满全宽滑入、内容层与面板边缘同步右移(整页横滑);
 * Push 面板在内容下层(左中锚沉降展开)、内容层全尺寸右移压住面板(圆角在内容层),点内容区关闭。
 * 锚点随生效面板宽度更新(FullPage 为全宽,其余为 drawerWidth,默认 304.dp)。
 * 面板内容由调用方自有 Surface 承载(脱离 ModalDrawerSheet 的 360.dp 上限),整页档真全宽。
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Composable
fun FollowNavigationDrawer(
    state: FollowDrawerState,
    drawerContent: @Composable (Dp) -> Unit,
    modifier: Modifier = Modifier,
    drawerWidth: Dp = 304.dp,
    mode: FollowDrawerMode = FollowDrawerMode.Overlay,
    sensitivity: Int = 50,
    closeZonePercent: Int = 20,
    springZeta: Float = 0.88f,
    springOmega: Float = 7.1f,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val screenCornerDp = rememberScreenCornerDp()
    val pushBackdrop = MaterialTheme.colorScheme.surface
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .drawWithContent {
                // Push 档全幅底衬:只铺与侧栏一致的干净底色(主界面圆角外侧凹三角与下沉面板边缘露出的就是这层),
                // 底衬不压灰;mask 罩在主卡卡面上(见内容层绘制:同形圆角、黑 0.3×progress,三档统一满开值)。
                if (mode == FollowDrawerMode.Push && state.offset > 0f) {
                    drawRect(pushBackdrop)
                }
                drawContent()
            }
    ) {
        // 面板宽一律由调用方按当前模式比例算好的 drawerWidth 决定(整页档默认比例 100 即全宽;比例改小按比例收窄,对位正本 ratio 驱动)。
        val effWidth = drawerWidth
        val widthPx = with(density) { effWidth.toPx() }
        var anchorW by remember { mutableFloatStateOf(Float.NaN) }
        SideEffect {
            state.velTh = with(density) { drawerSensitivityVelocityDp(sensitivity).dp.toPx() }
            state.fractionState.floatValue = drawerSensitivityFraction(sensitivity)
            state.springSpec = spring(
                dampingRatio = springZeta.coerceIn(0.2f, 1.2f),
                stiffness = springOmega.coerceIn(3f, 14f).let { it * it }
            )
            state.openOffsetPx = widthPx
            state.screenWidthPx = with(density) { maxWidth.toPx() }
            if (widthPx > 0f && widthPx != anchorW) {
                anchorW = widthPx
                state.anchoredState.updateAnchors(DraggableAnchors {
                    FollowDrawerValue.Closed at 0f; FollowDrawerValue.Open at widthPx
                })
            }
        }
        // gateDragging 卡死兜底:手势取消漏走 settleDrag 时滞留 true 令 Push 命中框永不右移、穿透复现;
        // 偏移静止于任一锚点且喂入静默满 500ms 即自动复位(拖拽中喂入持续刷新,兜底不触发、shift 恒 0)。
        LaunchedEffect(state) {
            snapshotFlow { state.gateDragging }.collect { dragging ->
                if (!dragging) return@collect
                while (state.gateDragging) {
                    delay(100)
                    val o = state.offset
                    val atAnchor = o <= 0f || (state.openOffsetPx > 0f && o >= state.openOffsetPx)
                    if (atAnchor && System.currentTimeMillis() - state.lastGateDragMs >= 500L) state.gateDragging = false
                }
            }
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
                            Modifier.offset { IntOffset((state.offset.roundToInt() - widthPx.roundToInt()).coerceAtMost(0), 0) }
                        }
                    )
                    // 同 Material3 Surface:空 pointerInput 节点即阻断 Box 下层兄弟命中,不在 Main 段 consume 以免 Final 段取消子项 clickable。
                    .pointerInput(Unit) {}
                    .panelDrawerDrag(state)
                    .semantics {
                        if (state.offset <= 0f) invisibleToUser()
                    }
            ) {
                drawerContent(screenCornerDp)
            }
        }
        if (mode == FollowDrawerMode.Push) panel()
        // 位移/下沉缩放只走绘制变换、不进 graphicsLayer:图层变换会经坐标逆映射污染手势
        // 坐标(缩放放大 1/s、位移令速度采样≈0);绘制变换不动坐标系。缩放严格 1-0.14×r
        // (r=侧栏宽/屏宽,见 state.ratio,钳 [0,1];侧栏全屏才到 0.86),正中锚、无额外缓动。
        // Push 非闸门拖拽期间同步右移布局命中框,释放 [0, offset) 给下层 panel;闸门拖拽中保持 0 防手势坐标畸变(保 00032R 不变量)。
        val pushHitShift: () -> Int = {
            if (mode == FollowDrawerMode.Push && state.offset > 0f && !state.gateDragging) state.offset.roundToInt() else 0
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(pushHitShift(), 0) }
                .drawWithContent {
                    val shift = pushHitShift().toFloat()
                    val tx = (if (mode == FollowDrawerMode.Overlay) 0f else state.offset) - shift
                    withDrawerCardTransform(tx, mode, state.ratio) {
                        drawContent()
                        if (mode == FollowDrawerMode.Push && state.progress > 0f) {
                            val mcr = DrawerSpec.PUSH_CORNER.toPx() * state.ratio
                            drawRoundRect(Color.Black, alpha = DrawerSpec.MASK_ALPHA * state.progress, cornerRadius = CornerRadius(mcr, mcr))
                        }
                    }
                }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        // 恒等变换图层:Overlay/FullPage 圆角基值跟随屏幕物理圆角(读不到回退 25.dp)×r;Push 档 28.dp×r 饱满圆角卡(对位 Muse 参照,无阴影、无压暗)。
                        val cornerDp = if (mode == FollowDrawerMode.Push) DrawerSpec.PUSH_CORNER else screenCornerDp
                        shape = RoundedCornerShape(cornerDp * state.ratio)
                        clip = state.progress > 0f
                    }
            ) {
                content()
            }
        }
        when (mode) {
            FollowDrawerMode.Overlay -> FollowDrawerScrim(state = state, mode = mode, screenCornerDp = screenCornerDp, closeZonePercent = closeZonePercent, onClose = { scope.launch { state.close() } })
            FollowDrawerMode.Push -> FollowDrawerPushDismiss(state = state, onClose = { scope.launch { state.close() } })
            FollowDrawerMode.FullPage -> FollowDrawerScrim(state = state, mode = mode, screenCornerDp = screenCornerDp, closeZonePercent = closeZonePercent, onClose = { scope.launch { state.close() } })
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
    onClose: () -> Unit,
    dragZonePercent: Int = 0,
    settleScope: CoroutineScope? = null
): Modifier = pointerInput(state, dragZonePercent) {
    awaitPointerEventScope {
        val blocked = mutableSetOf<PointerId>()
        var tapId: PointerId? = null
        var tapStart = Offset.Zero
        var tapMoved = false
        // 关闭触控区:起手落入右侧 dragZonePercent% 区域者,横拖直驱抽屉、松手 settleDrag(与面板直拖同路);
        // 点按关仍只认面板右缘以外的露条区(起点 x ≥ rightEdge),与原行为一致。PushDismiss 不传此参(0),行为不变。
        var dragId: PointerId? = null
        var dragStartX = 0f
        var dragFired = false
        var dragSettleJob: Job? = null
        val tracker = VelocityTracker()
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            for (change in event.changes) {
                when (event.type) {
                    PointerEventType.Press -> {
                        if (tapId != null) tapMoved = true
                        val dragEdge = size.width * (1f - dragZonePercent.coerceIn(0, 100) / 100f)
                        if (state.progress > 0f && (change.position.x >= rightEdge() || change.position.x >= dragEdge)) {
                            blocked += change.id
                            change.consume()
                            if (tapId == null) {
                                tapId = change.id
                                tapStart = change.position
                                tapMoved = false
                            }
                            if (dragId == null && change.position.x >= dragEdge) {
                                dragId = change.id
                                dragStartX = change.position.x
                                dragFired = false
                                tracker.resetTracking()
                                tracker.addPosition(change.uptimeMillis, change.position)
                            }
                        }
                    }
                    PointerEventType.Move -> {
                        if (change.id in blocked) {
                            change.consume()
                            if (change.id == dragId) {
                                tracker.addPosition(change.uptimeMillis, change.position)
                                val totalDx = change.position.x - dragStartX
                                if (!dragFired && abs(totalDx) > viewConfiguration.touchSlop) {
                                    dragFired = true
                                    tapMoved = true
                                    dragSettleJob?.cancel()
                                    state.dispatchDrag(totalDx - sign(totalDx) * viewConfiguration.touchSlop, fromGate = false)
                                } else if (dragFired) {
                                    state.dispatchDrag(change.positionChange().x, fromGate = false)
                                }
                            }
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
                            if (change.id == dragId && dragFired) {
                                val velocityX = tracker.calculateVelocity().x
                                dragSettleJob = settleScope?.launch { state.settleDrag(velocityX) }
                            } else if (change.id == tapId && !tapMoved && tapStart.x >= rightEdge()) {
                                onClose()
                            }
                        }
                        if (change.id == tapId) tapId = null
                        if (change.id == dragId) {
                            dragId = null
                            dragFired = false
                        }
                        blocked -= change.id
                    }
                    PointerEventType.Scroll -> {
                        if (state.progress > 0f && change.position.x >= rightEdge()) change.consume()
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
    // 直判 offset > 0f(无非快照宽度守卫短路),首帧必订阅 anchoredState.offset 且仅在 0↔>0 边界重组。
    val visible by remember(state) { derivedStateOf { state.offset > 0f } }
    if (!visible) return
    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset { IntOffset(state.offset.roundToInt(), 0) }
            .maskGestures(state = state, rightEdge = { 0f }, onClose = onClose)
    )
}

@Composable
private fun FollowDrawerScrim(
    state: FollowDrawerState,
    mode: FollowDrawerMode,
    screenCornerDp: Dp,
    closeZonePercent: Int = 0,
    onClose: () -> Unit
) {
    // 同 FollowDrawerPushDismiss:无短路守卫,首帧必订阅 offset 且避免拖拽逐帧重组。
    val visible by remember(state) { derivedStateOf { state.offset > 0f } }
    if (!visible) return
    val settleScope = rememberCoroutineScope()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .semantics {
                onClick(label = "关闭导航菜单") { onClose(); true }
            }
            .maskGestures(state = state, rightEdge = { state.offset }, onClose = onClose, dragZonePercent = closeZonePercent, settleScope = settleScope)
            .drawWithContent {
                // mask 与主卡同形:在与内容层相同的绘制变换下(整页平移/覆盖中心缩放),按主卡圆角
                // screenCornerDp×ratio(与内容层 graphicsLayer 同一数值)画圆角矩形,不许方角盖圆角;
                // 只改绘制,手势与命中坐标不动。
                val tx = if (mode == FollowDrawerMode.FullPage) state.offset else 0f
                val cr = screenCornerDp.toPx() * state.ratio
                withDrawerCardTransform(tx, mode, state.ratio) {
                    drawRoundRect(Color.Black, alpha = DrawerSpec.MASK_ALPHA * state.progress, cornerRadius = CornerRadius(cr, cr))
                }
            }
    )
}

// 注:本行仅为补触发 CI 构建而加,无功能变更(推动 mask 罩卡面版,前版 tag 撞号顺延)。
// 构建触发:Tag 撞号顺延重跑,本行无功能变化
