package asia.jpedu.mail.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import asia.jpedu.mail.data.model.ParsedMail
import asia.jpedu.mail.ui.components.MailListRow
import kotlin.math.roundToInt

// 滑动分界线设置子页:邮件列表预览(真实列表行样本) + 可拖拽红线。
// 拖动时把手上方气泡显示整数百分比,松手气泡消失并立即保存;无滑杆、无单独数值行。
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeLineSettingsScreen(
    percent: Int,
    onPercentChange: (Int) -> Unit,
    onBack: () -> Unit
) {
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
                text = "邮件列表上,分界线左侧起手右滑打开抽屉,右侧起手左滑删除、右滑收藏。拖动红线调整分界位置。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            SwipeLinePreview(percent = percent, onPercentChange = onPercentChange)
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
private fun SwipeLinePreview(percent: Int, onPercentChange: (Int) -> Unit) {
    var dragPercent by remember { mutableStateOf<Int?>(null) }
    val shown = dragPercent ?: percent
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()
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
        val lineX = widthPx * shown / 100f
        Box(
            modifier = Modifier
                .offset { IntOffset((lineX - 1.dp.toPx()).roundToInt(), 0) }
                .width(2.dp)
                .fillMaxHeight()
                .background(Color.Red)
        )
        if (dragPercent != null) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.Red,
                modifier = Modifier.offset {
                    IntOffset(
                        (lineX - 20.dp.toPx()).roundToInt().coerceIn(0, (widthPx - 40.dp.toPx()).roundToInt().coerceAtLeast(0)),
                        (heightPx / 2 - 40.dp.toPx()).roundToInt().coerceAtLeast(0)
                    )
                }
            ) {
                Text(
                    text = "$shown%",
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
        Box(
            modifier = Modifier
                .offset { IntOffset((lineX - 14.dp.toPx()).roundToInt().coerceAtLeast(0), 0) }
                .width(28.dp)
                .fillMaxHeight()
                .pointerInput(widthPx) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragPercent = percent },
                        onDragEnd = { dragPercent?.let(onPercentChange); dragPercent = null },
                        onDragCancel = { dragPercent = null },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            val cur = dragPercent ?: percent
                            dragPercent = (cur + dragAmount / widthPx * 100).roundToInt().coerceIn(15, 75)
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color.Red),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(14.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White)
                )
            }
        }
    }
}
