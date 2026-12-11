package asia.jpedu.mail.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import asia.jpedu.mail.ui.components.JmailSnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import asia.jpedu.mail.data.model.AuthMode
import asia.jpedu.mail.data.model.LocalDraft
import asia.jpedu.mail.ui.components.JmailDropdownMenu
import asia.jpedu.mail.ui.components.MyTopAppBar
import asia.jpedu.mail.ui.components.JmailDropdownMenuItem
import asia.jpedu.mail.ui.components.JmailMenuDivider
import asia.jpedu.mail.ui.components.JmailFilterChip
import asia.jpedu.mail.ui.components.JmailLinkButton
import asia.jpedu.mail.ui.components.JmailThemeTextField
import asia.jpedu.mail.ui.theme.JmailTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComposeScreen(
    draft: LocalDraft,
    authMode: AuthMode,
    availableFromAddresses: List<String>,
    sendBalance: Int?,
    requestingSendAccess: Boolean,
    sending: Boolean,
    snackbarHostState: SnackbarHostState,
    onDraftChange: (LocalDraft) -> Unit,
    onRequestSendAccess: () -> Unit,
    onSend: () -> Unit,
    onBack: () -> Unit,
    onDiscard: () -> Unit
) {
    var fromMenuExpanded by remember { mutableStateOf(false) }
    var showDisplayNames by remember {
        mutableStateOf(draft.fromName.isNotBlank() || draft.toName.isNotBlank())
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { JmailSnackbarHost(snackbarHostState) },
        topBar = {
            MyTopAppBar(
                title = "撰写",
                onBack = onBack,
                backDescription = "返回并保存草稿",
                actions = {
                    JmailFilterChip(
                        selected = draft.isHtml,
                        onClick = { onDraftChange(draft.copy(isHtml = !draft.isHtml)) },
                        label = { Text(if (draft.isHtml) "HTML" else "纯文本", style = MaterialTheme.typography.labelMedium) },
                        leadingIcon = if (draft.isHtml) {
                            {
                                Icon(
                                    imageVector = Icons.Default.Code,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        } else null,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    IconButton(onClick = onDiscard, enabled = !sending) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "丢弃草稿"
                        )
                    }
                    IconButton(onClick = onSend, enabled = !sending) {
                        if (sending) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "发送",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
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
            if (authMode == AuthMode.ADDRESS_JWT && sendBalance != null) {
                Surface(
                    color = if (sendBalance > 0) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (sendBalance > 0) "当前邮箱剩余发信额度：$sendBalance" else "当前邮箱发信额度为 0",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (sendBalance > 0) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onErrorContainer
                        )
                        if (sendBalance <= 0) {
                            JmailLinkButton(
                                onClick = onRequestSendAccess,
                                enabled = !requestingSendAccess
                            ) {
                                Text(if (requestingSendAccess) "申请中..." else "申请发信权限")
                            }
                        }
                    }
                }
            }

            // From row with dropdown picker in Admin mode
            Box(modifier = Modifier.fillMaxWidth()) {
                ComposeFieldRow(
                    label = "发件人",
                    value = draft.fromAddress,
                    placeholder = "选择或输入发件邮箱（如 ai@jpedu.asia）",
                    readOnly = authMode == AuthMode.ADDRESS_JWT && draft.fromAddress.isNotBlank(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                    onValueChange = { onDraftChange(draft.copy(fromAddress = it)) },
                    trailingIcon = if (authMode == AuthMode.ADMIN && availableFromAddresses.isNotEmpty()) {
                        {
                            IconButton(
                                onClick = { fromMenuExpanded = true },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "选择发件邮箱",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else null
                )
                JmailDropdownMenu(
                    expanded = fromMenuExpanded,
                    onDismissRequest = { fromMenuExpanded = false }
                ) {
                    availableFromAddresses.forEachIndexed { index, addr ->
                        if (index > 0) JmailMenuDivider()
                        JmailDropdownMenuItem(
                            text = addr,
                            selected = addr.equals(draft.fromAddress, ignoreCase = true),
                            onClick = {
                                fromMenuExpanded = false
                                onDraftChange(draft.copy(fromAddress = addr))
                            }
                        )
                    }
                }
            }

            ComposeFieldRow(
                label = "收件人",
                value = draft.toAddress,
                placeholder = "输入收件人邮箱地址",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                onValueChange = { onDraftChange(draft.copy(toAddress = it)) },
                trailingIcon = {
                    IconButton(
                        onClick = { showDisplayNames = !showDisplayNames },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (showDisplayNames) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "展开或收起显示名",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )

            AnimatedVisibility(visible = showDisplayNames) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ComposeFieldRow(
                        label = "发件名",
                        value = draft.fromName,
                        placeholder = "可选，发件人显示名称",
                        onValueChange = { onDraftChange(draft.copy(fromName = it)) }
                    )
                    ComposeFieldRow(
                        label = "收件名",
                        value = draft.toName,
                        placeholder = "可选，收件人显示名称",
                        onValueChange = { onDraftChange(draft.copy(toName = it)) }
                    )
                }
            }

            ComposeFieldRow(
                label = "主题",
                value = draft.subject,
                placeholder = "邮件主题",
                onValueChange = { onDraftChange(draft.copy(subject = it)) }
            )

            if (draft.isHtml) {
                Surface(
                    shape = JmailTokens.current.sRd10,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "当前为 HTML 发信模式（is_html = true），可直接输入 HTML 标签",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            JmailThemeTextField(
                value = draft.body,
                onValueChange = { onDraftChange(draft.copy(body = it)) },
                placeholder = if (draft.isHtml) "撰写 HTML 邮件内容..." else "撰写邮件正文...",
                singleLine = false,
                minLines = 12,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Default),
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun ComposeFieldRow(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    keyboardOptions: KeyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
    readOnly: Boolean = false,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(56.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        JmailThemeTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder,
            keyboardOptions = keyboardOptions,
            readOnly = readOnly,
            trailingIcon = trailingIcon,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.weight(1f)
        )
    }
}
