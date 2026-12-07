package asia.jpedu.mail.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import asia.jpedu.mail.data.model.ParsedMail
import asia.jpedu.mail.ui.components.MailListRow
import kotlin.math.roundToInt

// 滑动分界线设置子页:邮件列表预览(真实列表行样本) + 可拖拽蓝线。
// 蓝线自页面顶端起贯通全高(线与手柄画在整页覆盖层上,x 按预览区实测位置对齐);
// 指示只留圆形拇指一处(圆心正中压线、圆内整数百分比),拖动时拇指带左区反馈同款淡亮鼓包光晕,松手立即保存;无滑杆、无气泡、无单独数值行。
// 手柄拇指与侧边栏展开方式页的比例滑块共用 drawDrawerSliderThumb 同一画法、同一正本蓝(DrawerAccentBlue)。
// 拖动状态用浮点百分比:整数取整会把每事件不足 0.5% 的位移永久吞掉,线只能在约 1% 格点上跳、
// 系统性落后手指(卡+飘的根因);取整只留给拇指显示与松手保存两处。
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeLineSettingsScreen(
    percent: Int,
    onPercentChange: (Int) -> Unit,
    onBack: () -> Unit
) {
    var dragPercent by remember { mutableStateOf<Float?>(null) }
    var previewRect by remember { mutableStateOf<Rect?>(null) }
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
            ) {
                Text(
                    text = "邮件列表上,分界线左侧起手右滑打开抽屉,右侧起手左滑删除、右滑收藏。拖动蓝线调整分界位置。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                SwipeLinePreview(onBoundsChanged = { previewRect = it })
            }
        }
        val rect = previewRect
        if (rect != null && rect.width > 0f) {
            val lineX = rect.left + rect.width * shown / 100f
            val centerY = rect.top + rect.height / 2f
            Box(
                modifier = Modifier
                    .offset { IntOffset((lineX - 1.dp.toPx()).roundToInt(), 0) }
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(primary)
            )
            Canvas(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (lineX - 48.dp.toPx()).roundToInt(),
                            (centerY - 48.dp.toPx()).roundToInt().coerceAtLeast(0)
                        )
                    }
                    .size(96.dp)
            ) {
                val c = Offset(size.width / 2f, size.height / 2f)
                if (dragPercent != null) {
                    // 左区反馈同款画法(SwipeZoneFeedbackLayer):青蓝(0,190,255)平匀淡亮 + 贝塞尔弧形鼓包 + 向外羽化淡出;
                    // 此处绕拇指成竖向鼓包透镜,拖动期间亮起、松手即灭,与闸门认领反馈同色同语言,不另发明。
                    val fb = Color(0f, 190f / 255f, 1f)
                    val bulge = 13.dp.toPx()
                    val halfH = 44.dp.toPx()
                    drawPath(
                        path = Path().apply {
                            moveTo(c.x, c.y - halfH)
                            cubicTo(c.x + bulge, c.y - halfH * 0.5f, c.x + bulge, c.y + halfH * 0.5f, c.x, c.y + halfH)
                            cubicTo(c.x - bulge, c.y + halfH * 0.5f, c.x - bulge, c.y - halfH * 0.5f, c.x, c.y - halfH)
                            close()
                        },
                        brush = Brush.radialGradient(
                            colors = listOf(fb.copy(alpha = 0.20f), fb.copy(alpha = 0f)),
                            center = c,
                            radius = halfH
                        )
                    )
                }
                drawDrawerSliderThumb(
                    center = c,
                    label = "${shown.roundToInt()}",
                    primary = primary,
                    onPrimary = onPrimary,
                    textMeasurer = textMeasurer
                )
            }
            Box(
                modifier = Modifier
                    .offset { IntOffset((lineX - 20.dp.toPx()).roundToInt().coerceAtLeast(0), 0) }
                    .width(40.dp)
                    .fillMaxHeight()
                    .pointerInput(rect.width) {
                        detectHorizontalDragGestures(
                            onDragStart = { dragPercent = percent.toFloat() },
                            onDragEnd = { dragPercent?.let { onPercentChange(it.roundToInt()) }; dragPercent = null },
                            onDragCancel = { dragPercent = null },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                val cur = dragPercent ?: percent.toFloat()
                                dragPercent = (cur + dragAmount / rect.width * 100).coerceIn(15f, 75f)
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
private fun SwipeLinePreview(onBoundsChanged: (Rect) -> Unit) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .onGloballyPositioned { onBoundsChanged(it.boundsInWindow()) }
    ) {
        Column(modifier = Modifier.padding(vertical = 6.dp)) {
            MailListRow(
                mail = sampleMailA, showRecipientBadge = false, isStarred = true, isSelected = false,
                isSelectionMode = false, onClick = {}, onLongClick = {}, onAvatarClick = {}, onStarClick = {}
            )
            MailListRow(
                mail = sampleMailB, showRecipientBadge = false, isStarred = false, isSelected = false,
                isSelectionMode = false, onClick = {}, onLongClick = {}, onAvatarClick = {}, onStarClick = {}
            )
            MailListRow(
                mail = sampleMailC, showRecipientBadge = false, isStarred = false, isSelected = false,
                isSelectionMode = false, onClick = {}, onLongClick = {}, onAvatarClick = {}, onStarClick = {}
            )
        }
    }
}
