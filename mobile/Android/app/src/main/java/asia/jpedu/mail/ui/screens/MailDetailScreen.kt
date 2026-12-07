package asia.jpedu.mail.ui.screens

import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Forward
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MoveToInbox
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ReportGmailerrorred
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import asia.jpedu.mail.data.model.AuthMode
import asia.jpedu.mail.data.model.DefaultMailView
import asia.jpedu.mail.data.model.MailAttachment
import asia.jpedu.mail.data.model.ParsedMail
import asia.jpedu.mail.ui.components.JmailDropdownMenu
import asia.jpedu.mail.ui.components.JmailDropdownMenuItem
import asia.jpedu.mail.ui.components.JmailMenuDivider
import asia.jpedu.mail.ui.components.SenderAvatar
import java.io.File
import java.io.FileOutputStream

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
    isStarred: Boolean,
    defaultMailView: DefaultMailView,
    reloading: Boolean,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onToggleRead: (Boolean) -> Unit,
    onToggleStar: () -> Unit,
    onReply: () -> Unit,
    onForward: () -> Unit,
    onReload: () -> Unit,
    onShowMessage: (String) -> Unit,
    isTrash: Boolean = false,
    isSpam: Boolean = false,
    isUnknown: Boolean = false,
    onMoveToSpam: (() -> Unit)? = null,
    onRestore: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var headerExpanded by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var moreMenuExpanded by remember { mutableStateOf(false) }
    var previewImageAttachment by remember { mutableStateOf<MailAttachment?>(null) }
    var previewVideoAttachment by remember { mutableStateOf<MailAttachment?>(null) }
    var viewMode by remember(mail.id, defaultMailView) {
        mutableStateOf(
            when {
                defaultMailView == DefaultMailView.TEXT -> BodyViewMode.TEXT
                !mail.htmlBody.isNullOrBlank() -> BodyViewMode.HTML
                else -> BodyViewMode.TEXT
            }
        )
    }

    if (showDeleteConfirm) {
        val isPerm = isTrash || isSpam
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(if (isPerm) "彻底删除这封邮件？" else "删除这封邮件？") },
            text = { Text(if (isPerm) "彻底删除后将从服务器永久移除，无法恢复。" else "删除后将从服务器移除，无法恢复。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    }
                ) {
                    Text(if (isPerm) "彻底删除" else "删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("取消")
                }
            }
        )
    }

    previewImageAttachment?.let { imgAtt ->
        ImageAttachmentPreviewDialog(
            attachment = imgAtt,
            onDismiss = { previewImageAttachment = null },
            onDownload = {
                saveAttachmentToDownloads(context, imgAtt)
                    .onSuccess { msg -> onShowMessage(msg) }
                    .onFailure { err -> onShowMessage("保存失败：${err.message}") }
            },
            onShare = {
                shareAttachment(context, imgAtt)
                    .onFailure { err -> onShowMessage("分享失败：${err.message}") }
            }
        )
    }

    previewVideoAttachment?.let { vidAtt ->
        VideoAttachmentPreviewDialog(
            attachment = vidAtt,
            onDismiss = { previewVideoAttachment = null },
            onOpenExternal = {
                openAttachment(context, vidAtt)
                    .onFailure { err -> onShowMessage("打开附件失败：${err.message}") }
            },
            onDownload = {
                saveAttachmentToDownloads(context, vidAtt)
                    .onSuccess { msg -> onShowMessage(msg) }
                    .onFailure { err -> onShowMessage("保存失败：${err.message}") }
            },
            onShare = {
                shareAttachment(context, vidAtt)
                    .onFailure { err -> onShowMessage("分享失败：${err.message}") }
            },
            onError = { msg -> onShowMessage(msg) }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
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
                    if (reloading) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(horizontal = 12.dp)
                                .size(18.dp),
                            strokeWidth = 2.dp
                        )
                    }
                    if (readStatusEnabled) {
                        IconButton(onClick = { onToggleRead(!mail.isUnread) }) {
                            Icon(
                                imageVector = if (mail.isUnread) Icons.Default.MarkEmailRead else Icons.Default.MarkEmailUnread,
                                contentDescription = if (mail.isUnread) "标为已读" else "标为未读"
                            )
                        }
                    }
                    if ((isTrash || isSpam) && onRestore != null) {
                        IconButton(onClick = onRestore) {
                            Icon(
                                imageVector = if (isSpam) Icons.Default.MoveToInbox else Icons.Default.RestoreFromTrash,
                                contentDescription = if (isSpam) "不是垃圾邮件" else "还原邮件"
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            if (isTrash || isSpam || isUnknown) {
                                showDeleteConfirm = true
                            } else {
                                onDelete()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (isTrash || isSpam) Icons.Default.DeleteForever else Icons.Default.DeleteOutline,
                            contentDescription = if (isTrash || isSpam) "彻底删除" else "移入垃圾箱"
                        )
                    }
                    Box {
                        IconButton(onClick = { moreMenuExpanded = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "更多操作"
                            )
                        }
                        JmailDropdownMenu(
                            expanded = moreMenuExpanded,
                            onDismissRequest = { moreMenuExpanded = false }
                        ) {
                            if (isTrash || isSpam) {
                                if (onRestore != null) {
                                    JmailDropdownMenuItem(
                                        text = if (isSpam) "不是垃圾邮件" else "还原",
                                        icon = if (isSpam) Icons.Default.MoveToInbox else Icons.Default.RestoreFromTrash,
                                        onClick = {
                                            moreMenuExpanded = false
                                            onRestore()
                                        }
                                    )
                                    JmailMenuDivider()
                                }
                            } else if (!isUnknown && onMoveToSpam != null) {
                                JmailDropdownMenuItem(
                                    text = "移入垃圾邮件",
                                    icon = Icons.Default.ReportGmailerrorred,
                                    onClick = {
                                        moreMenuExpanded = false
                                        onMoveToSpam()
                                    }
                                )
                                JmailMenuDivider()
                            }
                            JmailDropdownMenuItem(
                                text = "从服务器重载完整邮件",
                                icon = Icons.Default.Refresh,
                                onClick = {
                                    moreMenuExpanded = false
                                    onReload()
                                }
                            )
                            JmailMenuDivider()
                            JmailDropdownMenuItem(
                                text = if (viewMode == BodyViewMode.RAW) "退出原始报文视图" else "查看原始报文",
                                icon = Icons.Default.Code,
                                onClick = {
                                    moreMenuExpanded = false
                                    viewMode = if (viewMode == BodyViewMode.RAW) {
                                        if (!mail.htmlBody.isNullOrBlank()) BodyViewMode.HTML else BodyViewMode.TEXT
                                    } else {
                                        BodyViewMode.RAW
                                    }
                                }
                            )
                            if (isTrash || isSpam) {
                                JmailMenuDivider()
                                JmailDropdownMenuItem(
                                    text = "彻底删除",
                                    icon = Icons.Default.DeleteForever,
                                    destructive = true,
                                    onClick = {
                                        moreMenuExpanded = false
                                        showDeleteConfirm = true
                                    }
                                )
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onReply,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Reply,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("回复")
                    }
                    OutlinedButton(
                        onClick = onForward,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Forward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("转发")
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = mail.subject,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onToggleStar,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (isStarred) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = if (isStarred) "取消星标" else "添加星标",
                        tint = if (isStarred) Color(0xFFF4B400) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (mail.recipientAddress.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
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
                    val htmlDoc = remember(mail.id, mail.htmlBody) {
                        """
                        <!DOCTYPE html>
                        <html>
                        <head>
                          <meta name="viewport" content="width=device-width, initial-scale=1.0" />
                          <style>
                            html, body, * { scrollbar-width: none; -ms-overflow-style: none; }
                            ::-webkit-scrollbar { display: none; width: 0; height: 0; }
                            body { font-family: sans-serif; font-size: 15px; line-height: 1.55; color: #202124; margin: 0; padding: 4px 0; word-break: break-word; }
                            img { max-width: 100%; height: auto; }
                            table { max-width: 100%; }
                            pre, code { white-space: pre-wrap; word-break: break-all; }
                          </style>
                        </head>
                        <body>${mail.htmlBody.orEmpty()}</body>
                        </html>
                        """.trimIndent()
                    }
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                isVerticalScrollBarEnabled = false
                                isHorizontalScrollBarEnabled = false
                                settings.javaScriptEnabled = false
                                settings.allowFileAccess = false
                                settings.allowContentAccess = false
                                settings.builtInZoomControls = true
                                settings.displayZoomControls = false
                                settings.loadWithOverviewMode = true
                                settings.useWideViewPort = true
                                settings.cacheMode = WebSettings.LOAD_CACHE_ELSE_NETWORK
                                settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: WebResourceRequest?
                                    ): Boolean {
                                        val url = request?.url ?: return true
                                        runCatching {
                                            ctx.startActivity(Intent(Intent.ACTION_VIEW, url))
                                        }
                                        return true
                                    }
                                }
                            }
                        },
                        update = { webView ->
                            webView.loadDataWithBaseURL(
                                null,
                                htmlDoc,
                                "text/html",
                                "utf-8",
                                null
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                BodyViewMode.TEXT -> {
                    Text(
                        text = mail.textBody.ifBlank { "(无纯文本正文)" },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                BodyViewMode.RAW -> {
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
                        onPreviewImage = { previewImageAttachment = att },
                        onPreviewVideo = { previewVideoAttachment = att },
                        onOpen = {
                            openAttachment(context, att)
                                .onFailure { err -> onShowMessage("打开附件失败：${err.message}") }
                        },
                        onDownload = {
                            saveAttachmentToDownloads(context, att)
                                .onSuccess { msg -> onShowMessage(msg) }
                                .onFailure { err -> onShowMessage("保存失败：${err.message}") }
                        },
                        onShare = {
                            shareAttachment(context, att)
                                .onFailure { err -> onShowMessage("分享失败：${err.message}") }
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

private fun sanitizeFilename(name: String): String {
    return name.replace(Regex("[^a-zA-Z0-9._\\--]"), "_").ifBlank { "attachment.bin" }
}

private fun writeAttachmentToCache(context: Context, att: MailAttachment): File {
    val dir = File(context.cacheDir, "attachments").apply { mkdirs() }
    val outFile = File(dir, sanitizeFilename(att.filename))
    outFile.writeBytes(att.data)
    return outFile
}

private fun openAttachment(context: Context, att: MailAttachment): Result<Unit> = runCatching {
    val outFile = writeAttachmentToCache(context, att)
    val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, att.mimeType.ifBlank { "*/*" })
        clipData = ClipData.newRawUri(att.filename, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(intent, "打开附件").apply {
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(chooser)
}

private fun shareAttachment(context: Context, att: MailAttachment): Result<Unit> = runCatching {
    val outFile = writeAttachmentToCache(context, att)
    val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = att.mimeType.ifBlank { "*/*" }
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, att.filename)
        clipData = ClipData.newRawUri(att.filename, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(intent, "分享附件").apply {
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(chooser)
}

private fun saveAttachmentToDownloads(context: Context, att: MailAttachment): Result<String> = runCatching {
    val safeName = sanitizeFilename(att.filename)
    val mime = att.mimeType.ifBlank { "application/octet-stream" }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, safeName)
            put(MediaStore.Downloads.MIME_TYPE, mime)
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Jmail")
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: throw IllegalStateException("无法写入系统下载目录")
        resolver.openOutputStream(uri)?.use { out ->
            out.write(att.data)
        } ?: throw IllegalStateException("无法打开下载输出流")
        "已保存到 下载/Jmail/$safeName"
    } else {
        @Suppress("DEPRECATION")
        val downloadsDir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            "Jmail"
        ).apply { mkdirs() }
        val target = File(downloadsDir, safeName)
        FileOutputStream(target).use { it.write(att.data) }
        "已保存到 ${target.absolutePath}"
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
    onPreviewImage: () -> Unit,
    onPreviewVideo: () -> Unit,
    onOpen: () -> Unit,
    onDownload: () -> Unit,
    onShare: () -> Unit
) {
    val sizeLabel = remember(attachment.sizeBytes) {
        when {
            attachment.sizeBytes >= 1024 * 1024 -> String.format("%.1f MB", attachment.sizeBytes / (1024f * 1024f))
            attachment.sizeBytes >= 1024 -> String.format("%.1f KB", attachment.sizeBytes / 1024f)
            else -> "${attachment.sizeBytes} B"
        }
    }
    val isImage = attachment.mimeType.startsWith("image/", ignoreCase = true)
    val isVideo = attachment.mimeType.startsWith("video/", ignoreCase = true)
    val imageBitmap = remember(attachment.filename, attachment.sizeBytes) {
        if (isImage && attachment.data.isNotEmpty()) {
            runCatching { BitmapFactory.decodeByteArray(attachment.data, 0, attachment.data.size)?.asImageBitmap() }
                .getOrNull()
        } else {
            null
        }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (imageBitmap != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (imageBitmap.height > imageBitmap.width) 220.dp else 180.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f))
                        .clickable { onPreviewImage() }
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = attachment.filename,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        when {
                            imageBitmap != null -> onPreviewImage()
                            isVideo -> onPreviewVideo()
                            else -> onOpen()
                        }
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = when {
                        isImage -> Icons.Default.Photo
                        isVideo -> Icons.Default.PlayCircleOutline
                        else -> Icons.Default.AttachFile
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = attachment.filename,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${attachment.mimeType} · $sizeLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onOpen, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = "打开附件",
                        modifier = Modifier.size(19.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDownload, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "保存到下载",
                        modifier = Modifier.size(19.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onShare, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "分享附件",
                        modifier = Modifier.size(19.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ImageAttachmentPreviewDialog(
    attachment: MailAttachment,
    onDismiss: () -> Unit,
    onDownload: () -> Unit,
    onShare: () -> Unit
) {
    val bitmap = remember(attachment.filename, attachment.sizeBytes) {
        runCatching { BitmapFactory.decodeByteArray(attachment.data, 0, attachment.data.size)?.asImageBitmap() }
            .getOrNull()
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = attachment.filename,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 64.dp, horizontal = 12.dp)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "关闭预览", tint = Color.White)
                }
                Text(
                    text = attachment.filename,
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDownload) {
                    Icon(Icons.Default.Download, contentDescription = "保存到下载", tint = Color.White)
                }
                IconButton(onClick = onShare) {
                    Icon(Icons.Default.Share, contentDescription = "分享", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun VideoAttachmentPreviewDialog(
    attachment: MailAttachment,
    onDismiss: () -> Unit,
    onOpenExternal: () -> Unit,
    onDownload: () -> Unit,
    onShare: () -> Unit,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    val videoFile = remember(attachment.filename, attachment.sizeBytes) {
        runCatching { writeAttachmentToCache(context, attachment) }.getOrNull()
    }
    var loadFailed by remember(videoFile) { mutableStateOf(videoFile == null) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }

    DisposableEffect(videoFile) {
        onDispose {
            runCatching { videoViewRef?.stopPlayback() }
            videoViewRef = null
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            if (videoFile != null && !loadFailed) {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            isVerticalScrollBarEnabled = false
                            isHorizontalScrollBarEnabled = false
                            val controller = MediaController(ctx)
                            controller.setAnchorView(this)
                            setMediaController(controller)
                            setOnPreparedListener { mp ->
                                mp.isLooping = false
                                start()
                            }
                            setOnErrorListener { _, _, _ ->
                                loadFailed = true
                                onError("内置播放器暂不支持此视频，可点右上角外部打开")
                                true
                            }
                            setVideoPath(videoFile.absolutePath)
                            videoViewRef = this
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center)
                        .navigationBarsPadding()
                        .padding(top = 64.dp, bottom = 16.dp)
                )
            } else {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "无法直接预览该视频",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedButton(onClick = onOpenExternal) {
                        Text("使用外部播放器打开", color = Color.White)
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(Color.Black.copy(alpha = 0.55f))
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "关闭播放", tint = Color.White)
                }
                Text(
                    text = attachment.filename,
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onOpenExternal) {
                    Icon(Icons.Default.OpenInNew, contentDescription = "外部打开", tint = Color.White)
                }
                IconButton(onClick = onDownload) {
                    Icon(Icons.Default.Download, contentDescription = "保存到下载", tint = Color.White)
                }
                IconButton(onClick = onShare) {
                    Icon(Icons.Default.Share, contentDescription = "分享", tint = Color.White)
                }
            }
        }
    }
}
