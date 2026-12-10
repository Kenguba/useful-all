package asia.jpedu.mail.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.PointerInputChange
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import asia.jpedu.mail.data.local.SessionStore
import asia.jpedu.mail.data.model.ParsedMail
import asia.jpedu.mail.ui.components.FollowDrawerValue
import asia.jpedu.mail.ui.components.rememberFollowDrawerState
import asia.jpedu.mail.ui.components.MailListRow
import asia.jpedu.mail.ui.components.MyTopAppBar
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

// 滑动分界线设置子页:邮件列表预览(真实列表行样本) + 可拖拽蓝线。
// 每页独立:页卡=全局默认+7 路由页,点卡后全高线/拇指改绑该页有效值,拖动只写该页键;已配页可恢复跟随全局。
// 页卡顺序与 SessionStore.SL_PAGES 一致;全局默认卡对应 pageKey=null。
// 蓝线自页面顶端起贯通全高(线与手柄画在整页覆盖层上,x 按预览区实测位置对齐);
// 仅保留正中压线的圆形拇指显示整数百分比(已去重上方药丸气泡);拖动时直接复用主列表 T1 区域高亮反馈(drawSwipeZoneFeedback + 同色拇指光晕),松手 300ms 淡出并立即保存。
// 手柄拇指与侧边栏模式页的比例滑块共用 drawDrawerSliderThumb 同一画法、同一正本蓝(DrawerAccentBlue)。
// 拖动状态用浮点百分比,取整只留给拇指显示与松手保存两处。
// 触控热区调节(ken 定版):被调的是热区(线只是它的右边界),调节入口是全局卡内弹簧组之下的「触控热区」长条——
// 系统长按抓住长条(变深色)才呼出整页竖线,之后手指窗口 x 换算百分比、线即手指位置;松手线收起落盘。
// 整页不再挂任何拖线手势:平时页面上只有数字拇指,手指怎么划线都不动,根除随手乱飘(旧整页 draggable 已拆)。
// 整页滚不动+点按全灭的真根因是命中路径而非消费:旧版带 pointerInput 的整屏手势层是 Scaffold 的上层兄弟,
// pointerInput 节点默认不与兄弟共享命中(NodeCoordinator.shouldSharePointerInputWithSiblings 恒为 false),命中测试在该层命中后即停,
// Scaffold 整支(滚动/点按/返回键)根本进不了命中路径——自写事件仲裁写得再对也救不了不在路径上的节点。
// 拖动目标=起手时已点选中的卡,与落点无关(ken 定版);旧版按落点命中选卡,先点全局卡再在别的卡上起拖会跳选改错卡(ken 真机视频实证)。
// 线只由整页覆盖层单点绘制,页卡内不再各画一段——双线并存就是残影与对不齐的来源。
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SwipeLineSettingsScreen(
    globalPercent: Int,
    pagePercents: Map<String, Int>,
    onPercentChange: (String?, Int) -> Unit,
    onClearPagePercent: (String) -> Unit,
    sensitivity: Int,
    onSensitivityChange: (Int) -> Unit,
    springZeta: Float,
    springOmega: Float,
    onZetaChange: (Float) -> Unit,
    onOmegaChange: (Float) -> Unit,
    onBack: () -> Unit
) {
    var selectedKey by remember { mutableStateOf<String?>(null) }
    var dragging by remember { mutableStateOf(false) }
    var dragTargetKey by remember { mutableStateOf<String?>(null) }
    var dragPercent by remember { mutableFloatStateOf(globalPercent.toFloat()) }
    var dragStartPercent by remember { mutableFloatStateOf(globalPercent.toFloat()) }
    var previewRect by remember { mutableStateOf<Rect?>(null) }
    var globalStripRect by remember { mutableStateOf<Rect?>(null) }
    var pageStrip by remember { mutableStateOf<Pair<String, Rect>?>(null) }
    var contentTopWindowY by remember { mutableFloatStateOf(0f) }
    var layerOrigin by remember { mutableStateOf(Offset.Zero) }
    val latestGlobal = rememberUpdatedState(globalPercent)
    val latestPagePercents = rememberUpdatedState(pagePercents)
    val latestOnChange = rememberUpdatedState(onPercentChange)
    val latestRect = rememberUpdatedState(previewRect)
    val latestGlobalStrip = rememberUpdatedState(globalStripRect)
    val latestPageStrip = rememberUpdatedState(pageStrip)
    // 热区长条在全局卡与选中页卡复用同一套 HotZoneRow:全局写 pageKey=null,页卡改值即独立写入 pages.swipeLinePercents.<pageKey>
    var sensInteracting by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val stepHaptic = rememberStepHaptic()
    var holdProgress by remember { mutableFloatStateOf(0f) }
    val lastTickPercent = remember { IntArray(1) { -1 } }
    val effectivePercent: (String?) -> Int = { k ->
        if (k == null) latestGlobal.value else latestPagePercents.value[k] ?: latestGlobal.value
    }
    val stripFor: (String?) -> Rect? = { k ->
        if (k == null) latestGlobalStrip.value
        else latestPageStrip.value?.takeIf { it.first == k }?.second
    }
    val beginLineDrag: (String?, Float) -> Unit = { targetKey, windowX ->
        if (targetKey == null && selectedKey != null) selectedKey = null
        dragTargetKey = targetKey
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        lastTickPercent[0] = -1
        dragStartPercent = effectivePercent(targetKey).toFloat()
        val r = stripFor(targetKey) ?: latestRect.value
        if (r != null && r.width > 0f) {
            dragPercent = ((windowX - r.left) / r.width * 100f).coerceIn(0f, 100f)
            dragging = true
        }
    }
    val moveLineDrag: (Float) -> Unit = { windowX ->
        val r = stripFor(dragTargetKey) ?: latestRect.value
        if (r != null && r.width > 0f) {
            val p = ((windowX - r.left) / r.width * 100f).coerceIn(0f, 100f)
            dragPercent = p
            val nowInt = p.roundToInt()
            if (nowInt != lastTickPercent[0]) {
                lastTickPercent[0] = nowInt
                stepHaptic()
            }
        }
    }
    val onHoldProgress: (Float) -> Unit = { holdProgress = it }
    val endLineDrag: () -> Unit = {
        holdProgress = 0f
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (dragging) {
            val target = dragTargetKey
            val v = dragPercent.roundToInt()
            if (target == null || latestPagePercents.value[target] != null || v != dragStartPercent.roundToInt()) {
                latestOnChange.value(target, v)
            }
            dragging = false
        }
    }
    val glowFade by animateFloatAsState(if (dragging) 1f else 0f, tween(300), label = "swipeLineGlow")
    val gateZoneActive = remember { mutableStateOf(false) }
    // 整页竖线与设置高亮只跟当前激活长条走;热区呼出抽屉走共享 SwipeZoneFeedbackLayer(同邮件列表,不画竖线)
    val glowAlpha = if (dragging) 1f else glowFade
    val activePageKey: String? = selectedKey?.takeIf { it != NO_SELECTION }
    val globalShownPercent: () -> Float = { if (dragging && dragTargetKey == null) dragPercent else latestGlobal.value.toFloat() }
    val activeShownPercent: () -> Float = { if (dragging) dragPercent else effectivePercent(activePageKey).toFloat() }
    val primary = DrawerAccentBlue
    val onPrimary = Color.White
    val previewDrawer = rememberFollowDrawerState()
    val px = with(LocalDensity.current) { 280.dp.toPx() }
    LaunchedEffect(previewDrawer, px) {
        previewDrawer.openOffsetPx = px; previewDrawer.fractionState.floatValue = 2f; previewDrawer.velTh = Float.MAX_VALUE
        previewDrawer.anchoredState.updateAnchors(DraggableAnchors { FollowDrawerValue.Closed at 0f; FollowDrawerValue.Open at px })
    }
    val scrollState = rememberScrollState()
    val textMeasurer = rememberTextMeasurer()
    SwipeZoneFeedbackLayer(zoneActive = gateZoneActive, linePercent = globalPercent, drawerState = previewDrawer) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { layerOrigin = it.boundsInWindow().topLeft }
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = { MyTopAppBar(title = "滑动分界线", onBack = onBack) }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .onGloballyPositioned { val t = it.boundsInWindow().top; if (contentTopWindowY != t) contentTopWindowY = t }
                    // 选中互斥(ken 定):点页面任意空白处(含外侧留白与卡间缝隙)取消全部选中;点别的卡选中转移;点已选中的卡不取消
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { selectedKey = NO_SELECTION }
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp)
                    .verticalScroll(scrollState)
                    .swipeDrawerZone(globalPercent, false, previewDrawer, gateZoneActive, { scrollState.isScrollInProgress }, veto = { sensInteracting || dragging })
                    .onGloballyPositioned { coords ->
                        // 只消费 left/width:滚动时 top 每帧变,无条件写状态会让整页逐帧重组
                        val b = coords.boundsInWindow()
                        val prev = previewRect
                        if (prev == null || prev.left != b.left || prev.width != b.width) previewRect = b
                    }
            ) {
                val pageNames = listOf(
                    SessionStore.SL_ALL_MAIL to "全部邮件",
                    SessionStore.SL_STARRED to "星标邮件",
                    SessionStore.SL_SENT to "已发送",
                    SessionStore.SL_SPAM to "垃圾邮件",
                    SessionStore.SL_TRASH to "垃圾箱",
                    SessionStore.SL_UNKNOWN_MAILS to "未知邮件",
                    SessionStore.SL_MAILBOXES to "邮箱列表"
                )
                GlobalSettingsCard(
                    selected = selectedKey == null,
                    onSelect = { selectedKey = null },
                    sensitivity = sensitivity,
                    onSensitivityChange = onSensitivityChange,
                    springZeta = springZeta,
                    springOmega = springOmega,
                    onZetaChange = onZetaChange,
                    onOmegaChange = onOmegaChange,
                    onInteractionChange = { sensInteracting = it },
                    linePercent = globalShownPercent,
                    lineEnabled = !sensInteracting,
                    onStripRect = { if (globalStripRect != it) globalStripRect = it },
                    onLinePress = { beginLineDrag(null, it) },
                    onLineDrag = moveLineDrag,
                    onLineRelease = endLineDrag,
                    onHold = onHoldProgress
                )
                val samples = listOf(sampleMailA, sampleMailB, sampleMailC)
                pageNames.forEachIndexed { i, (key, name) ->
                    Spacer(modifier = Modifier.height(10.dp))
                    val own = pagePercents[key]
                    SwipeLinePageCard(
                        title = name,
                        sample = samples[i % samples.size],
                        selected = selectedKey == key,
                        ownPercent = own,
                        linePercent = { if (dragging && dragTargetKey == key) dragPercent else effectivePercent(key).toFloat() },
                        lineEnabled = !sensInteracting,
                        onSelect = { selectedKey = key },
                        onRestore = { onClearPagePercent(key) },
                        onStripRect = { r -> if (pageStrip?.first != key || pageStrip?.second != r) pageStrip = key to r },
                        onLinePress = { beginLineDrag(key, it) },
                        onLineDrag = moveLineDrag,
                        onLineRelease = endLineDrag,
                        onHold = onHoldProgress
                    )
                }
            }
        }
        val rect = previewRect
        val activeStrip: Rect? = if (activePageKey != null) pageStrip?.takeIf { it.first == activePageKey }?.second else globalStripRect
        val badgeJelly by animateFloatAsState(targetValue = if (dragging) 1.2f else 1f, animationSpec = spring(dampingRatio = 0.42f, stiffness = 380f), label = "stripBadgeJelly")
        val badgeCache = remember { mutableMapOf<String, TextLayoutResult>() }
        if (rect != null && rect.width > 0f) {
            val localLeft = rect.left - layerOrigin.x
            val strip = activeStrip
            val contentTopLocal = (contentTopWindowY - layerOrigin.y).coerceAtLeast(0f)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val shown = activeShownPercent()
                // 线位绘制用根层局部坐标:长条拖动及松手淡出期统一按长条窗口框对齐(防松手瞬间横跳),闸门呼出按内容列宽算
                val lineX = if (!gateZoneActive.value && strip != null) (strip.left - layerOrigin.x) + strip.width * shown / 100f
                    else localLeft + rect.width * shown / 100f
                if (glowAlpha > 0f) {
                    val pullPx = 24.dp.toPx() + abs(shown - dragStartPercent) / 100f * rect.width
                    drawSwipeZoneFeedback(stripW = lineX, pullPx = pullPx, alpha = glowAlpha)
                    drawLine(
                        color = primary.copy(alpha = glowAlpha),
                        start = Offset(lineX, 0f),
                        end = Offset(lineX, size.height),
                        strokeWidth = 2.dp.toPx()
                    )
                }
                // 数字徽只有一个:画在竖线之后(徽压线),按长条左右边界与内容区顶边裁切(0%/100% 半圆贴边、滚动不穿透顶栏),样式与滑块拇指统一白圈蓝盘+果冻
                if (strip != null) {
                    val stripL = strip.left - layerOrigin.x
                    val stripR = stripL + strip.width
                    val badgeCx = stripL + strip.width * shown / 100f
                    val badgeCy = (strip.top + strip.height / 2f) - layerOrigin.y
                    clipRect(left = stripL, top = contentTopLocal, right = stripR, bottom = size.height) {
                        val r = 13.dp.toPx() * badgeJelly * (if (dragging) 1f else 1f + 0.3f * holdProgress)
                        drawCircle(color = Color.White, radius = r, center = Offset(badgeCx, badgeCy))
                        drawCircle(color = primary, radius = r - 2.dp.toPx(), center = Offset(badgeCx, badgeCy))
                        val label = "${shown.roundToInt()}"
                        val measured = badgeCache.getOrPut(label) { textMeasurer.measure(label, TextStyle(color = onPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)) }
                        drawText(measured, topLeft = Offset(badgeCx - measured.size.width / 2f, badgeCy - measured.size.height / 2f))
                    }
                }
            }
        }
    }
    }
}

// 说明文字与上方控件的统一视觉间距(ken 定版:4dp,单点来源——滑块按轨道下沿量,长条按长条下沿量);
// 滑块 48dp 触控盒不压矮,轨道 16dp 居中时盒底距轨道下沿 16dp,故说明经 SliderDesc 向上收进 16dp-DescGap=12dp
private val DescGap = 4.dp

@Composable
private fun SliderDesc(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.layout { measurable, constraints ->
            val p = measurable.measure(constraints)
            val lift = (16.dp - DescGap).roundToPx()
            layout(p.width, (p.height - lift).coerceAtLeast(0)) { p.placeRelative(0, -lift) }
        }
    )
}

// 本仓 Compose UI 1.7 没有 changedToUpOrCanceled 与 isCanceled(均 1.8 才有);与闸门现行口径对齐:
// Cancel 在本版以 pressed=false 的 change 送达,故 !pressed 即手势结束(Up 与 Cancel 同判)
private fun PointerInputChange.upOrCanceled(): Boolean = !pressed

// 原点长按:按住不动达系统 longPressTimeoutMillis 才认上;抬手、挪出系统 touchSlop 或被父层消费即作废
private suspend fun AwaitPointerEventScope.awaitOriginLongPress(down: PointerInputChange): PointerInputChange? {
    val slop = viewConfiguration.touchSlop
    var last = down
    val aborted = withTimeoutOrNull<Boolean>(viewConfiguration.longPressTimeoutMillis) {
        while (true) {
            val ch = awaitPointerEvent(PointerEventPass.Main).changes.firstOrNull { it.id == down.id } ?: continue
            last = ch
            if (ch.upOrCanceled() || ch.isConsumed || (ch.position - down.position).getDistance() > slop) return@withTimeoutOrNull true
            if (awaitPointerEvent(PointerEventPass.Final).changes.any { it.isConsumed }) return@withTimeoutOrNull true
        }
        @Suppress("UNREACHABLE_CODE") true // while(true) 只经 return 退出,此行仅满足 Boolean 返回类型
    } ?: false
    return if (aborted) null else last
}

// 跨步震动脱离手势循环:CONFLATED 通道自动合并积压、45ms 节流、零协程分配,避免主线程震动 IPC 阻塞手势队列导致重放滞后
@Composable
private fun rememberStepHaptic(): () -> Unit {
    val haptic = LocalHapticFeedback.current
    val ch = remember { Channel<Unit>(Channel.CONFLATED) }
    LaunchedEffect(ch) { for (u in ch) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
    return remember(ch) {
        var lastMs = 0L
        {
            val now = System.currentTimeMillis()
            if (now - lastMs >= 45L) { lastMs = now; ch.trySend(Unit) }
        }
    }
}

// 选中哨兵:互斥单选组里的「无选中」一员(ken 定:点空白取消全部选中);null=全局默认卡,其余=页卡 key
private const val NO_SELECTION = "__none__"

// 全局默认卡:分界线百分比(卡头与示例行)之下收纳全部全局手感设置——灵敏度与弹簧 ζ/ω,
// 均存 jm_settings 一份配置(ken 定版:都放在全局默认这里);滑块与试拖条交互期间关掉整页拖线手势防误改分界线。
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GlobalSettingsCard(
    selected: Boolean,
    onSelect: () -> Unit,
    sensitivity: Int,
    onSensitivityChange: (Int) -> Unit,
    springZeta: Float,
    springOmega: Float,
    onZetaChange: (Float) -> Unit,
    onOmegaChange: (Float) -> Unit,
    onInteractionChange: (Boolean) -> Unit,
    onStripRect: (Rect) -> Unit,
    linePercent: () -> Float,
    lineEnabled: Boolean,
    onLinePress: (Float) -> Unit,
    onLineDrag: (Float) -> Unit,
    onLineRelease: () -> Unit,
    onHold: (Float) -> Unit
) {
    val onTap = onSelect
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (selected) 6.dp else 0.dp,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.combinedClickable(onClick = onTap, onLongClick = onTap)) {
            SampleIntroRow()
            HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)
            Column(modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 12.dp)) {
                Text("弹簧", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(6.dp))
                SpringTrial(zeta = springZeta, omega = springOmega, onInteractionChange = onInteractionChange)
                Spacer(modifier = Modifier.height(6.dp))
                GlobalSliderRow(
                    title = "灵敏度", saved = sensitivity.toFloat(), range = 0f..100f,
                    format = { "${it.roundToInt()}" },
                    onSave = { onSensitivityChange(it.roundToInt()) },
                    onInteractionChange = onInteractionChange
                )
                SliderDesc("抽屉拖多远、甩多快才开合；全局一份，所有页面共用")
                Spacer(modifier = Modifier.height(12.dp))
                HotZoneRow(
                    onStripRect = onStripRect,
                    percent = linePercent,
                    enabled = lineEnabled,
                    onPress = onLinePress,
                    onDrag = onLineDrag,
                    onRelease = onLineRelease,
                    onHold = onHold
                )
                Spacer(modifier = Modifier.height(12.dp))
                GlobalSliderRow(
                    title = "ζ 阻尼比", saved = springZeta, range = 0.2f..1.2f,
                    format = { "${(it * 100).roundToInt() / 100.0}" },
                    onSave = onZetaChange,
                    onInteractionChange = onInteractionChange
                )
                GlobalSliderRow(
                    title = "ω 弹力", saved = springOmega, range = 3f..14f,
                    format = { "${(it * 10).roundToInt() / 10.0}" },
                    onSave = onOmegaChange,
                    onInteractionChange = onInteractionChange
                )
                SliderDesc("ζ=1 临界最稳、越小越弹；ω 越大拉得越猛、整体越快；滑块松手即生效，拖上面的小条试")
            }
        }
    }
}

// 触控热区行(ken 定名):名字在上、长条在下,长条即整屏的缩样——左侧着色段是抽屉起手热区,竖线是它的右边界。
// 系统长按抓住长条(转深蓝),抓住后整页竖线呼出并跟手指走;松手保存,线收起。
// 没抓住时长条不消费任何手势,页面滚动与点按照常,从根上防乱飘
@Composable
private fun HotZoneRow(
    onStripRect: (Rect) -> Unit,
    percent: () -> Float,
    enabled: Boolean,
    onPress: (Float) -> Unit,
    onDrag: (Float) -> Unit,
    onRelease: () -> Unit,
    onHold: (Float) -> Unit,
    showChrome: Boolean = true
) {
    val primary = DrawerAccentBlue
    var stripLeft by remember { mutableFloatStateOf(0f) }
    var pressing by remember { mutableStateOf(false) }
    val vc = LocalViewConfiguration.current
    LaunchedEffect(pressing) {
        if (pressing) {
            val t0 = System.currentTimeMillis()
            while (true) {
                val e = System.currentTimeMillis() - t0
                onHold((e.toFloat() / vc.longPressTimeoutMillis).coerceIn(0f, 1f))
                if (e >= vc.longPressTimeoutMillis) break
                delay(16)
            }
        } else onHold(0f)
    }
    if (showChrome) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("触控热区", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .onGloballyPositioned { val b = it.boundsInWindow(); stripLeft = b.left; onStripRect(b) }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var armedNow = false
                    pressing = true
                    try {
                        // 认上判定用系统长按(ken 定):按住不动、系统判定是长按就在原点触发,触发后同一指直接拖;挪出系统容差/被消费/抬手都不触发——轻触拖拽从根上不存在。胀大进度由 pressing 的 LaunchedEffect 单独报
                        val lp = awaitOriginLongPress(down)
                        if (lp != null) {
                            armedNow = true
                            onPress(stripLeft + lp.position.x)
                            var up = false
                            while (!up) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: continue
                                if (change.upOrCanceled()) {
                                    up = true
                                } else {
                                    change.consume()
                                    onDrag(stripLeft + change.position.x)
                                }
                            }
                        }
                    } finally {
                        // 任何出口(松手/取消/协程取消)都收尾:认上过就释放保存——绝不留僵尸拖动态
                        pressing = false
                        if (armedNow) onRelease()
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val x = size.width * percent() / 100f
            // 左段实心蓝=热区、右段底灰=非热区,竖线为界(ken 定)
            drawRect(
                color = primary,
                size = Size(x, size.height)
            )
            drawLine(
                color = primary,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 2.dp.toPx()
            )
        }
    }
    if (showChrome) {
        Spacer(modifier = Modifier.height(DescGap))
        Text("长按长条拖动调节；线左是抽屉起手热区，线右不是", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// 全局设置通用滑块行(ken 定版手势):系统长按触发解锁、与拖动同一场手势——按住不动触发后同一指直接拖,
// 认上后同一根手指不松开直接拖,松手保存并回锁;触控盒 48dp(视觉轨道 16dp/拇指 30dp 不变,多出的是隐藏触控区)。
// 草稿态本地持有,松手才保存;认上期间经 onInteractionChange 与整页闸门互斥。
@Composable
private fun GlobalSliderRow(
    title: String,
    saved: Float,
    range: ClosedFloatingPointRange<Float>,
    format: (Float) -> String,
    onSave: (Float) -> Unit,
    onInteractionChange: (Boolean) -> Unit
) {
    var draft by remember { mutableFloatStateOf(saved) }
    var unlocked by remember { mutableStateOf(false) }
    LaunchedEffect(saved) { if (!unlocked) draft = saved }
    var holdP by remember { mutableFloatStateOf(0f) }
    var pressing by remember { mutableStateOf(false) }
    val vc = LocalViewConfiguration.current
    LaunchedEffect(pressing) {
        if (pressing) {
            val t0 = System.currentTimeMillis()
            while (true) {
                val e = System.currentTimeMillis() - t0
                holdP = (e.toFloat() / vc.longPressTimeoutMillis).coerceIn(0f, 1f)
                if (e >= vc.longPressTimeoutMillis) break
                delay(16)
            }
        } else holdP = 0f
    }
    var trackW by remember { mutableFloatStateOf(0f) }
    val haptic = LocalHapticFeedback.current
    val stepHaptic = rememberStepHaptic()
    val tm = rememberTextMeasurer()
    val lastTickText = remember { arrayOf("") }
    val density = LocalDensity.current
    val span = range.endInclusive - range.start
    fun valueAt(x: Float): Float {
        val thumbR = with(density) { 15.dp.toPx() }
        val inner = (trackW - 2f * thumbR).coerceAtLeast(1f)
        val frac = ((x - thumbR) / inner).coerceIn(0f, 1f)
        return range.start + frac * span
    }
    fun setDraft(v: Float) {
        draft = v.coerceIn(range.start, range.endInclusive)
        val t = format(draft)
        if (t != lastTickText[0]) { lastTickText[0] = t; stepHaptic() }
    }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .onSizeChanged { trackW = it.width.toFloat() }
                .pointerInput(title, range) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        var armedNow = false
                        pressing = true
                        try {
                            // 认上判定用系统长按(ken 定):按住不动、系统判定是长按就触发,触发后同一指直接拖;挪出系统容差/被消费/抬手都不触发。手数 450 与漂移容忍全废,胀大进度由 pressing 的 LaunchedEffect 单独报
                            val lp = awaitOriginLongPress(down)
                            if (lp != null) {
                                armedNow = true
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                unlocked = true
                                onInteractionChange(true)
                                setDraft(valueAt(lp.position.x))
                                var up = false
                                while (!up) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: continue
                                    if (change.upOrCanceled()) {
                                        up = true
                                    } else {
                                        change.consume()
                                        setDraft(valueAt(change.position.x))
                                    }
                                }
                            }
                        } finally {
                            pressing = false
                            if (armedNow) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSave(draft)
                                unlocked = false
                                onInteractionChange(false)
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            val inactive = MaterialTheme.colorScheme.surfaceVariant
            // 轨道与拇指合为一画布:draft 仅在绘制阶段读(拖动零重组),文字按标签缓存;长按随进度胀到 1.15、认上 1.25 弹簧过渡
            val jelly by animateFloatAsState(targetValue = if (unlocked) 1.25f else 1f + 0.15f * holdP, animationSpec = spring(dampingRatio = 0.42f, stiffness = 380f), label = "thumbJelly")
            val textCache = remember { mutableMapOf<String, TextLayoutResult>() }
            Canvas(Modifier.fillMaxWidth().height(30.dp)) {
                val frac = ((draft - range.start) / span).coerceIn(0f, 1f)
                val cy = size.height / 2f
                val trackH = 16.dp.toPx()
                val thumbR = 15.dp.toPx()
                drawLine(inactive, Offset(trackH / 2f, cy), Offset(size.width - trackH / 2f, cy), strokeWidth = trackH, cap = StrokeCap.Round)
                val cx = thumbR + (size.width - 2f * thumbR) * frac
                if (frac > 0f) drawLine(DrawerAccentBlue, Offset(trackH / 2f, cy), Offset(cx, cy), strokeWidth = trackH, cap = StrokeCap.Round)
                drawCircle(DrawerAccentBlue, radius = 2.dp.toPx(), center = Offset(size.width - 6.dp.toPx(), cy))
                val center = Offset(cx, cy)
                val r = 12.dp.toPx() * jelly
                drawCircle(color = Color.White, radius = r, center = center)
                drawCircle(color = DrawerAccentBlue, radius = r - 2.dp.toPx(), center = center)
                val tl = format(draft)
                val tlay = textCache.getOrPut(tl) { tm.measure(tl, TextStyle(color = Color.White, fontSize = when { tl.length <= 2 -> 11.sp; tl.length == 3 -> 10.sp; else -> 8.5.sp }, fontWeight = FontWeight.Bold)) }
                drawText(tlay, topLeft = Offset(center.x - tlay.size.width / 2f, center.y - tlay.size.height / 2f))
            }
        }
    }
}

// Initial 段同步声明占用,确保热区内起手拖已解锁滑块或弹簧试拖条时,父层 swipeDrawerZone 立即让行(不与 Main 段/LaunchedEffect 竞态)。
@Composable
private fun Modifier.claimDrawerVeto(active: Boolean, onClaim: (Boolean) -> Unit): Modifier {
    val latestOnClaim by rememberUpdatedState(onClaim)
    return pointerInput(active) {
        if (!active) return@pointerInput
        awaitPointerEventScope {
            while (true) {
                val down = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.changedToDown() } ?: continue
                latestOnClaim(true)
                try {
                    while (true) {
                        val ch = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id } ?: break
                        if (!ch.pressed) break
                    }
                } finally {
                    latestOnClaim(false)
                }
            }
        }
    }
}

// 弹簧试拖条:横拖小面板后松手,以当前 ζ/ω 的弹簧(刚度 k=ω²)带松手速度回 0,当场感受回弹;不碰真抽屉。
@Composable
private fun SpringTrial(zeta: Float, omega: Float, onInteractionChange: (Boolean) -> Unit) {
    val offset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var trackW by remember { mutableFloatStateOf(0f) }
    val dragState = rememberDraggableState { delta ->
        val max = (trackW * 0.6f).coerceAtLeast(0f)
        scope.launch { offset.snapTo((offset.value + delta).coerceIn(0f, max)) }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .onSizeChanged { trackW = it.width.toFloat() }
            .claimDrawerVeto(true, onInteractionChange)
            .draggable(
                state = dragState,
                orientation = Orientation.Horizontal,
                onDragStopped = { velocity ->
                    scope.launch {
                        offset.animateTo(0f, spring(dampingRatio = zeta, stiffness = omega * omega), initialVelocity = velocity)
                    }
                }
            )
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(offset.value.roundToInt(), 0) }
                .fillMaxHeight()
                .fillMaxWidth(0.38f)
                .clip(RoundedCornerShape(10.dp))
                .background(DrawerAccentBlue),
            contentAlignment = Alignment.Center
        ) {
            Text("拖开我，松手看回弹", color = Color.White, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
        }
    }
}


// 页卡示例邮件(ken 定:页卡标题行删、页名落示例行发件人位;时间按圈图定版全删、故 dateDisplay 留空)
private val sampleMailA = ParsedMail(
    id = -19L, recipientAddress = "ai@jpedu.asia", senderName = "示例发件人", senderEmail = "demo@example.com",
    toHeader = "ai@jpedu.asia", ccHeader = "", subject = "这是一封示例邮件", snippet = "分界线左侧起手右滑打开抽屉",
    textBody = "", htmlBody = null, dateDisplay = "", fullDateDisplay = "", createdAtRaw = "",
    isUnread = true, rawMime = ""
)
private val sampleMailB = ParsedMail(
    id = -20L, recipientAddress = "ai@jpedu.asia", senderName = "Jmail 通知", senderEmail = "notice@jpedu.asia",
    toHeader = "ai@jpedu.asia", ccHeader = "", subject = "示例邮件二", snippet = "右侧起手左滑删除、右滑收藏",
    textBody = "", htmlBody = null, dateDisplay = "", fullDateDisplay = "", createdAtRaw = "",
    isUnread = false, rawMime = ""
)
private val sampleMailC = ParsedMail(
    id = -21L, recipientAddress = "ai@jpedu.asia", senderName = "云存储服务", senderEmail = "drive@example.com",
    toHeader = "ai@jpedu.asia", ccHeader = "", subject = "示例邮件三", snippet = "分界线只决定起手归属,滑动定向后不改判",
    textBody = "", htmlBody = null, dateDisplay = "", fullDateDisplay = "", createdAtRaw = "",
    isUnread = false, rawMime = ""
)

// 全局默认卡头与说明行合一(ken 定版):通用设置图标+全局默认+单行短说明;时间/主题/星标/卡头百分比全删
@Composable
private fun SampleIntroRow() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text("全局默认", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text("线左起手右滑开抽屉；长按长条调热区", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SwipeLinePageCard(
    title: String,
    sample: ParsedMail,
    selected: Boolean,
    ownPercent: Int?,
    linePercent: () -> Float,
    lineEnabled: Boolean,
    onSelect: () -> Unit,
    onRestore: () -> Unit,
    onStripRect: (Rect) -> Unit,
    onLinePress: (Float) -> Unit,
    onLineDrag: (Float) -> Unit,
    onLineRelease: () -> Unit,
    onHold: (Float) -> Unit
) {
    val onTap = onSelect
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (selected) 6.dp else 0.dp,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.combinedClickable(onClick = onTap, onLongClick = onTap)) {
            Box(modifier = Modifier.fillMaxWidth()) {
                MailListRow(
                    mail = sample.copy(senderName = title, isUnread = false), showRecipientBadge = false, isStarred = false, isSelected = false,
                    isSelectionMode = false, onClick = onTap, onLongClick = onTap, onAvatarClick = {}, onStarClick = {}, sampleMode = true
                )
                if (ownPercent != null && !selected) {
                    Text(
                        text = "${ownPercent}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = DrawerAccentBlue,
                        modifier = Modifier.align(Alignment.TopEnd).padding(top = 12.dp, end = 12.dp)
                    )
                }
                if (selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surface)
                    ) {
                        HotZoneRow(
                            onStripRect = onStripRect,
                            percent = linePercent,
                            enabled = lineEnabled,
                            onPress = onLinePress,
                            onDrag = onLineDrag,
                            onRelease = onLineRelease,
                            onHold = onHold,
                            showChrome = false
                        )
                    }
                }
            }
            if (ownPercent != null) {
                TextButton(onClick = onRestore, modifier = Modifier.align(Alignment.End), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) { Text("恢复跟随全局") }
            }
        }
    }
}
