package asia.jpedu.mail.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import asia.jpedu.mail.data.model.LocalDraft

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComposeScreen(
    draft: LocalDraft,
    onDraftChange: (LocalDraft) -> Unit,
    onBack: () -> Unit,
    onDiscard: () -> Unit
) {
    var showResendNotice by remember { mutableStateOf(false) }

    if (showResendNotice) {
        AlertDialog(
            onDismissRequest = { showResendNotice = false },
            icon = { Icon(Icons.Default.Info, contentDescription = null) },
            title = { Text("发信后端暂未接通") },
            text = {
                Text("当前后端 Resend 发信服务尚未配置，第一版暂不实际发送邮件。你的内容已自动保存为本机草稿，待后端接通 Resend 后即可直接启用发送。")
            },
            confirmButton = {
                TextButton(onClick = { showResendNotice = false }) {
                    Text("知道了")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("写邮件") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回并保存草稿"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onDiscard) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "丢弃草稿"
                        )
                    }
                    IconButton(onClick = { showResendNotice = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "发送",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "提示：发信后端（Resend）待配置，编辑内容会自动保存在本机草稿箱。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            ComposeFieldRow(
                label = "发件人",
                value = draft.fromAddress,
                placeholder = "例如 name@jpedu.asia",
                onValueChange = { onDraftChange(draft.copy(fromAddress = it)) }
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            ComposeFieldRow(
                label = "收件人",
                value = draft.toAddress,
                placeholder = "输入收件人邮箱地址",
                onValueChange = { onDraftChange(draft.copy(toAddress = it)) }
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            ComposeFieldRow(
                label = "主题",
                value = draft.subject,
                placeholder = "邮件主题",
                onValueChange = { onDraftChange(draft.copy(subject = it)) }
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            BasicTextField(
                value = draft.body,
                onValueChange = { onDraftChange(draft.copy(body = it)) },
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                decorationBox = { innerTextField ->
                    if (draft.body.isEmpty()) {
                        Text(
                            text = "撰写邮件正文...",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    innerTextField()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp)
                    .padding(16.dp)
            )
        }
    }
}

@Composable
private fun ComposeFieldRow(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(60.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurface
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
                inner()
            },
            modifier = Modifier.weight(1f)
        )
    }
}
