package asia.jpedu.mail.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import asia.jpedu.mail.data.local.SessionStore
import asia.jpedu.mail.data.model.ParsedMail
import asia.jpedu.mail.ui.components.MailListRow
import kotlin.math.abs
import kotlin.math.roundToInt

// 滑动分界线设置子页:邮件列表预览(真实列表行样本) + 可拖拽蓝线。
// 每页独立:页卡=全局默认+7 路由页,点卡后全高线/拇指改绑该页有效值,拖动只写该页键;已配页可恢复跟随全局。
// 页卡顺序与 SessionStore.SL_PAGES 一致;全局默认卡对应 pageKey=null。
// 蓝线自页面顶端起贯通全高(线与手柄画在整页覆盖层上,x 按预览区实测位置对齐);
// 仅保留正中压线的圆形拇指显示整数百分比(已去重上方药丸气泡);拖动时直接复用主列表 T1 区域高亮反馈(drawSwipeZoneFeedback + 同色拇指光晕),松手 300ms 淡出并立即保存。
// 手柄拇指与侧边栏模式页的比例滑块共用 drawDrawerSliderThumb 同一画法、同一正本蓝(DrawerAccentBlue)。
// 拖动状态用浮点百分比,取整只留给拇指显示与松手保存两处。
// 手势挂在固定不动的整页手势层上,按手指落点的绝对 x 换算百分比,线即手指位置;
// 旧做法把手势挂在随线移动的 40dp 窄条上按增量累加,窄条自身位移被算进手指位移形成反馈,线必然滞后乱飘(不跟手根因)。
// 落手命中哪张页卡就先选中该卡再起拖,手指、线、目标卡三者恒一致。
// 线只由整页覆盖层单点绘制,页卡内不再各画一段——双线并存就是残影与对不齐的来源。
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeLineSettingsScreen(
    globalPercent: Int,
    pagePercents: Map<String, Int>,
    onPercentChange: (String?, Int) -> Unit,
    onClearPagePercent: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedKey by remember { mutableStateOf<String?>(null) }
    val percent = selectedKey?.let { pagePercents[it] ?: globalPercent } ?: globalPercent
    var dragPercent by remember { mutableStateOf<Float?>(null) }
    var dragStartPercent by remember { mutableFloatStateOf(percent.toFloat()) }
    var previewRect by remember { mutableStateOf<Rect?>(null) }
    var cardRects by remember { mutableStateOf<Map<String?, Rect>>(emptyMap()) }
    val latestGlobal = rememberUpdatedState(globalPercent)
    val latestPages = rememberUpdatedState(pagePercents)
    val latestOnChange = rememberUpdatedState(onPercentChange)
    val dragging = dragPercent != null
    val glowFade by animateFloatAsState(if (dragging) 1f else 0f, tween(300), label = "swipeLineGlow")
    val glowAlpha = if (dragging) 1f else glowFade
    val shown = dragPercent ?: percent.toFloat()
    val primary = DrawerAccentBlue
    val onPrimary = Color.White
    val textMeasurer = rememberTextMeasurer()
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                    title = { Text("滑动分界线") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .verticalScroll(rememberScrollState())
                    .onGloballyPositioned { coords ->
                        // 只消费 left/width:滚动时 top 每帧变,无条件写状态会让整页逐帧重组
                        val b = coords.boundsInWindow()
                        val prev = previewRect
                        if (prev == null || prev.left != b.left || prev.width != b.width) previewRect = b
                    }
            ) {
                val samples = listOf(sampleMailA, sampleMailB, sampleMailC)
                val pageNames = listOf(
                    SessionStore.SL_ALL_MAIL to "全部邮件",
                    SessionStore.SL_STARRED to "星标邮件",
                    SessionStore.SL_SENT to "已发送",
                    SessionStore.SL_SPAM to "垃圾邮件",
                    SessionStore.SL_TRASH to "垃圾箱",
                    SessionStore.SL_UNKNOWN_MAILS to "未知邮件",
                    SessionStore.SL_MAILBOXES to "邮箱列表"
                )
                SwipeLinePageCard(
                    title = "全局默认", sample = sampleMailA, starred = true,
                    badge = "${globalPercent}%",
                    selected = selectedKey == null, canRestore = false,
                    onSelect = { selectedKey = null }, onRestore = {},
                    onBounds = { r -> if (cardRects[null] != r) cardRects = cardRects + (null to r) }
                )
                pageNames.forEachIndexed { i, (key, name) ->
                    Spacer(modifier = Modifier.height(10.dp))
                    val own = pagePercents[key]
                    SwipeLinePageCard(
                        title = name, sample = samples[(i + 1) % samples.size], starred = false,
                        badge = if (own == null) "跟随全局 ${globalPercent}%" else "${own}%",
                        selected = selectedKey == key, canRestore = own != null,
                        onSelect = { selectedKey = key }, onRestore = { onClearPagePercent(key) },
                        onBounds = { r -> if (cardRects[key] != r) cardRects = cardRects + (key to r) }
                    )
                }
            }
        }
        val rect = previewRect
        if (rect != null && rect.width > 0f) {
            val lineX = rect.left + rect.width * shown / 100f
            // 单层全屏 Canvas 用同一浮点 lineX 画 T1 区域高亮、贯通蓝线与圆形拇指(y 轴视觉居中于全屏中点),消除亚像素偏心。
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (glowAlpha > 0f) {
                    val pullPx = 24.dp.toPx() + abs(shown - dragStartPercent) / 100f * rect.width
                    drawSwipeZoneFeedback(stripW = lineX, pullPx = pullPx, alpha = glowAlpha)
                }
                drawLine(
                    color = primary,
                    start = Offset(lineX, 0f),
                    end = Offset(lineX, size.height),
                    strokeWidth = 2.dp.toPx()
                )
                val thumbCenter = Offset(lineX, size.height / 2f)
                if (glowAlpha > 0f) {
                    val haloR = 34.dp.toPx()
                    drawCircle(
                        brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0f to SwipeZoneGlowColor.copy(alpha = 0.42f * glowAlpha),
                                0.52f to SwipeZoneGlowColor.copy(alpha = 0.16f * glowAlpha),
                                1f to Color.Transparent
                            ),
                            center = thumbCenter,
                            radius = haloR
                        ),
                        radius = haloR,
                        center = thumbCenter
                    )
                }
                drawDrawerSliderThumb(
                    center = thumbCenter,
                    label = "${shown.roundToInt()}",
                    primary = primary,
                    onPrimary = onPrimary,
                    textMeasurer = textMeasurer
                )
            }
            // 固定整页手势层:自身永不移动,change.position 即窗口坐标,按绝对 x 换算百分比
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(rect) {
                        fun percentAt(x: Float) =
                            ((x - rect.left) / rect.width * 100f).coerceIn(15f, 75f)
                        detectHorizontalDragGestures(
                            onDragStart = { start ->
                                val hit = cardRects.entries.firstOrNull { (_, r) ->
                                    start.y >= r.top && start.y <= r.bottom &&
                                        start.x >= r.left && start.x <= r.right
                                }
                                if (hit != null && hit.key != selectedKey) selectedKey = hit.key
                                val targetKey = hit?.key ?: selectedKey
                                dragStartPercent =
                                    (targetKey?.let { latestPages.value[it] ?: latestGlobal.value }
                                        ?: latestGlobal.value).toFloat()
                                dragPercent = percentAt(start.x)
                            },
                            onDragEnd = {
                                dragPercent?.let { latestOnChange.value(selectedKey, it.roundToInt()) }
                                dragPercent = null
                            },
                            onDragCancel = { dragPercent = null },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                dragPercent = percentAt(change.position.x)
                            }
                        )
                    }
            )
        }
    }
}

private val sampleMailA = ParsedMail(
    id = -19L, recipientAddress = "ai@jpedu.asia", senderName = "示例发件人", senderEmail = "demo@example.com",
    toHeader = "ai@jpedu.asia", ccHeader = "", subject = "这是一封示例邮件", snippet = "分界线左侧起手右滑打开抽屉",
    textBody = "", htmlBody = null, dateDisplay = "12:30", fullDateDisplay = "", createdAtRaw = "",
    isUnread = true, rawMime = ""
)
private val sampleMailB = ParsedMail(
    id = -20L, recipientAddress = "ai@jpedu.asia", senderName = "Jmail 通知", senderEmail = "notice@jpedu.asia",
    toHeader = "ai@jpedu.asia", ccHeader = "", subject = "示例邮件二", snippet = "右侧起手左滑删除、右滑收藏",
    textBody = "", htmlBody = null, dateDisplay = "09:15", fullDateDisplay = "", createdAtRaw = "",
    isUnread = false, rawMime = ""
)
private val sampleMailC = ParsedMail(
    id = -21L, recipientAddress = "ai@jpedu.asia", senderName = "云存储服务", senderEmail = "drive@example.com",
    toHeader = "ai@jpedu.asia", ccHeader = "", subject = "示例邮件三", snippet = "分界线只决定起手归属,滑动定向后不改判",
    textBody = "", htmlBody = null, dateDisplay = "昨天", fullDateDisplay = "", createdAtRaw = "",
    isUnread = false, rawMime = ""
)

@Composable
private fun SwipeLinePageCard(
    title: String,
    sample: ParsedMail,
    starred: Boolean,
    badge: String,
    selected: Boolean,
    canRestore: Boolean,
    onSelect: () -> Unit,
    onRestore: () -> Unit,
    onBounds: (Rect) -> Unit
) {
    val primary = DrawerAccentBlue
    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) primary else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { onBounds(it.boundsInWindow()) }
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Text(badge, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            MailListRow(
                mail = sample, showRecipientBadge = false, isStarred = starred, isSelected = false,
                isSelectionMode = false, onClick = onSelect, onLongClick = {}, onAvatarClick = {}, onStarClick = {}
            )
            if (canRestore) {
                TextButton(onClick = onRestore, modifier = Modifier.align(Alignment.End)) { Text("恢复跟随全局") }
            }
        }
    }
}
