package asia.jpedu.mail.ui.screens

import android.content.Intent
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import asia.jpedu.mail.data.model.AuthMode
import asia.jpedu.mail.data.model.MailAttachment
import asia.jpedu.mail.data.model.ParsedMail
import asia.jpedu.mail.ui.components.SenderAvatar
import java.io.File

private enum class BodyViewMode {
    HTML,
    TEXT,
    RAW
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MailDetailScreen(
    mail: ParsedMail,
    authMode: AuthMode,
    readStatusEnabled: Boolean,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onToggleRead: (Boolean) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var headerExpanded by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var viewMode by remember(mail.id) {
        mutableStateOf(if (!mail.htmlBody.isNullOrBlank()) BodyViewMode.HTML else BodyViewMode.TEXT)
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("删除这封邮件？") },
            text = { Text("删除后将从服务器移除，无法恢复。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    }
                ) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("取消")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                },
                actions = {
                    if (authMode == AuthMode.ADDRESS_JWT && readStatusEnabled) {
                        IconButton(onClick = { onToggleRead(!mail.isUnread) }) {
                            Icon(
                                imageVector = if (mail.isUnread) Icons.Default.MarkEmailRead else Icons.Default.MarkEmailUnread,
                                contentDescription = if (mail.isUnread) "标为已读" else "标为未读"
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            viewMode = if (viewMode == BodyViewMode.RAW) {
                                if (!mail.htmlBody.isNullOrBlank()) BodyViewMode.HTML else BodyViewMode.TEXT
                            } else {
                                BodyViewMode.RAW
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Code,
                            contentDescription = "查看原始邮件"
                        )
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "删除邮件"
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = mail.subject,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (mail.recipientAddress.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "收件邮箱：${mail.recipientAddress}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { headerExpanded = !headerExpanded },
                verticalAlignment = Alignment.CenterVertically
            ) {
                SenderAvatar(label = mail.senderName.ifBlank { mail.senderEmail }, size = 40.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = mail.senderName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = mail.dateDisplay,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "发至 ${mail.recipientAddress.ifBlank { mail.toHeader }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Icon(
                            imageVector = if (headerExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "展开邮件头",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            AnimatedVisibility(visible = headerExpanded) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        HeaderDetailLine("发件人", "${mail.senderName} <${mail.senderEmail}>")
                        HeaderDetailLine("收件人", mail.toHeader.ifBlank { mail.recipientAddress })
                        if (mail.ccHeader.isNotBlank()) {
                            HeaderDetailLine("抄送", mail.ccHeader)
                        }
                        HeaderDetailLine("时间", mail.fullDateDisplay.ifBlank { mail.createdAtRaw })
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!mail.htmlBody.isNullOrBlank()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = viewMode == BodyViewMode.HTML,
                        onClick = { viewMode = BodyViewMode.HTML },
                        label = { Text("网页视图") }
                    )
                    FilterChip(
                        selected = viewMode == BodyViewMode.TEXT,
                        onClick = { viewMode = BodyViewMode.TEXT },
                        label = { Text("纯文本") }
                    )
                    FilterChip(
                        selected = viewMode == BodyViewMode.RAW,
                        onClick = { viewMode = BodyViewMode.RAW },
                        label = { Text("原始报文") }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(12.dp))

            when (viewMode) {
                BodyViewMode.HTML -> {
                    val html = mail.htmlBody.orEmpty()
                    val wrappedHtml = remember(html) {
                        """
                        <!DOCTYPE html>
                        <html>
                        <head>
                        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=4.0, user-scalable=yes" />
                        <style>
                          body { margin: 0; padding: 0; font-family: sans-serif; font-size: 15px; line-height: 1.6; color: #1F1F1F; word-break: break-word; }
                          img { max-width: 100%; height: auto; }
                          table { max-width: 100% !important; }
                          pre { white-space: pre-wrap; overflow-x: auto; }
                        </style>
                        </head>
                        <body>$html</body>
                        </html>
                        """.trimIndent()
                    }
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = false
                                settings.allowFileAccess = false
                                settings.allowContentAccess = false
                                settings.loadWithOverviewMode = true
                                settings.useWideViewPort = true
                                settings.builtInZoomControls = true
                                settings.displayZoomControls = false
                                settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: WebResourceRequest?
                                    ): Boolean {
                                        val url = request?.url ?: return false
                                        if (url.scheme == "http" || url.scheme == "https" || url.scheme == "mailto") {
                                            runCatching {
                                                ctx.startActivity(Intent(Intent.ACTION_VIEW, url))
                                            }
                                            return true
                                        }
                                        return false
                                    }
                                }
                            }
                        },
                        update = { webView ->
                            webView.loadDataWithBaseURL(null, wrappedHtml, "text/html", "UTF-8", null)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(480.dp)
                    )
                }

                BodyViewMode.TEXT -> {
                    SelectionContainer {
                        Text(
                            text = mail.textBody.ifBlank { "(无正文内容)" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                BodyViewMode.RAW -> {
                    SelectionContainer {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = mail.rawMime.ifBlank { "(无原始报文)" },
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            if (mail.attachments.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "附件 (${mail.attachments.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                mail.attachments.forEach { att ->
                    AttachmentCard(
                        attachment = att,
                        onShare = {
                            runCatching {
                                val dir = File(context.cacheDir, "attachments").apply { mkdirs() }
                                val safeName = att.filename.replace(Regex("[^a-zA-Z0-9._\\-\u4e00-\u9fa5]"), "_")
                                val outFile = File(dir, safeName.ifBlank { "attachment.bin" })
                                outFile.writeBytes(att.data)
                                val uri: Uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    outFile
                                )
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = att.mimeType
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "打开或保存附件"))
                            }.onFailure {
                                onShowMessage("导出附件失败：${it.message}")
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun HeaderDetailLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "$label：",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(56.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun AttachmentCard(
    attachment: MailAttachment,
    onShare: () -> Unit
) {
    val sizeLabel = remember(attachment.sizeBytes) {
        when {
            attachment.sizeBytes >= 1024 * 1024 -> String.format("%.1f MB", attachment.sizeBytes / (1024f * 1024f))
            attachment.sizeBytes >= 1024 -> String.format("%.1f KB", attachment.sizeBytes / 1024f)
            else -> "${attachment.sizeBytes} B"
        }
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onShare)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AttachFile,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = attachment.filename,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${attachment.mimeType} · $sizeLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = "导出附件",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
