package asia.jpedu.mail.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AllInbox
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import asia.jpedu.mail.data.model.AddressItemDto
import asia.jpedu.mail.data.model.AuthMode
import asia.jpedu.mail.data.model.ParsedMail
import asia.jpedu.mail.ui.components.GmailSearchTopBar
import asia.jpedu.mail.ui.components.MailListRow
import asia.jpedu.mail.ui.components.MailboxListRow
import asia.jpedu.mail.ui.viewmodel.JmailUiState
import asia.jpedu.mail.ui.viewmodel.JmailViewModel
import asia.jpedu.mail.ui.viewmodel.MainTab
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    state: JmailUiState,
    viewModel: JmailViewModel
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val clipboard = LocalClipboardManager.current

    var showCreateMailboxDialog by remember { mutableStateOf(false) }
    var mailboxPendingDelete by remember { mutableStateOf<AddressItemDto?>(null) }
    var showAccountDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    val isAdmin = state.session.authMode == AuthMode.ADMIN
    val inSingleMailboxView = isAdmin && state.activeMailboxFilter != null
    val selectedMail = state.selectedMail

    BackHandler(enabled = state.showCompose || selectedMail != null || inSingleMailboxView) {
        when {
            state.showCompose -> viewModel.closeCompose(saveCurrent = true)
            selectedMail != null -> viewModel.closeMailDetail()
            inSingleMailboxView -> viewModel.closeMailbox()
        }
    }

    if (selectedMail != null) {
        MailDetailScreen(
            mail = selectedMail,
            authMode = state.session.authMode,
            readStatusEnabled = state.openSettings?.enableMailReadStatus == true,
            onBack = { viewModel.closeMailDetail() },
            onDelete = { viewModel.deleteMail(selectedMail) },
            onToggleRead = { unread -> viewModel.toggleMailReadStatus(selectedMail, unread) },
            onShowMessage = { viewModel.showMessage(it) }
        )
        return
    }

    if (state.showCompose) {
        ComposeScreen(
            draft = state.draft,
            sending = state.actionInProgress,
            snackbarHostState = snackbarHostState,
            onDraftChange = { viewModel.updateDraft(it) },
            onSend = { viewModel.sendMail() },
            onBack = { viewModel.closeCompose(saveCurrent = true) },
            onDiscard = { viewModel.discardDraft() }
        )
        return
    }
    val avatarLabel = if (isAdmin) "A" else state.session.currentAddress.ifBlank { "J" }

    if (showCreateMailboxDialog && isAdmin) {
        CreateMailboxDialog(
            domains = state.availableDomains,
            busy = state.actionInProgress,
            onDismiss = { showCreateMailboxDialog = false },
            onCreate = { name, domain, enablePrefix ->
                viewModel.createMailbox(name, domain, enablePrefix) {
                    showCreateMailboxDialog = false
                }
            }
        )
    }

    mailboxPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { mailboxPendingDelete = null },
            title = { Text("删除邮箱？") },
            text = { Text("将永久删除 ${target.name} 及其关联的所有邮件与凭据，无法恢复。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        mailboxPendingDelete = null
                        viewModel.deleteMailbox(target)
                    }
                ) {
                    Text("确认删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { mailboxPendingDelete = null }) {
                    Text("取消")
                }
            }
        )
    }

    if (state.credentialDialogAddress != null) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissCredentialDialog() },
            title = { Text("邮箱凭据") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = state.credentialDialogAddress,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (state.credentialLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    } else {
                        SelectionContainer {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = state.credentialDialogJwt.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !state.credentialDialogJwt.isNullOrBlank(),
                    onClick = {
                        clipboard.setText(AnnotatedString(state.credentialDialogJwt.orEmpty()))
                        viewModel.showMessage("已复制邮箱凭据 JWT")
                        viewModel.dismissCredentialDialog()
                    }
                ) {
                    Text("复制凭据")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissCredentialDialog() }) {
                    Text("关闭")
                }
            }
        )
    }

    if (showAccountDialog) {
        AlertDialog(
            onDismissRequest = { showAccountDialog = false },
            title = { Text("当前登录身份") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isAdmin) "管理员模式 (x-admin-auth)" else "单邮箱模式 (Bearer JWT)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (!isAdmin && state.session.currentAddress.isNotBlank()) {
                        Text(
                            text = "邮箱：${state.session.currentAddress}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text(
                        text = "后端：${state.session.baseUrl}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAccountDialog = false
                        viewModel.logout()
                    }
                ) {
                    Text("切换账号 / 退出", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAccountDialog = false }) {
                    Text("关闭")
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("关于 Jmail") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("版本：v1.0.0")
                    Text("包名：asia.jpedu.mail")
                    Text("接口：${state.session.baseUrl}")
                    Text(
                        text = "基于 Kotlin + Jetpack Compose + Material 3 构建，直连 cloudflare_temp_email v1.14.0 后端。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("确定")
                }
            }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.width(300.dp)) {
                Text(
                    text = "Jmail",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp)
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(8.dp))

                NavigationDrawerItem(
                    label = { Text(if (isAdmin) "全部邮件" else "收件箱") },
                    selected = !inSingleMailboxView && state.selectedTab == MainTab.ALL_MAILS,
                    icon = { Icon(Icons.Default.AllInbox, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        viewModel.selectTab(MainTab.ALL_MAILS)
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                if (isAdmin) {
                    NavigationDrawerItem(
                        label = { Text("邮箱列表") },
                        selected = !inSingleMailboxView && state.selectedTab == MainTab.MAILBOXES,
                        icon = { Icon(Icons.Default.AlternateEmail, contentDescription = null) },
                        onClick = {
                            scope.launch { drawerState.close() }
                            viewModel.selectTab(MainTab.MAILBOXES)
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )

                    NavigationDrawerItem(
                        label = { Text("新建邮箱") },
                        selected = false,
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        onClick = {
                            scope.launch { drawerState.close() }
                            showCreateMailboxDialog = true
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(8.dp))

                NavigationDrawerItem(
                    label = { Text("关于与接口信息") },
                    selected = false,
                    icon = { Icon(Icons.Default.Info, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        showAboutDialog = true
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    label = { Text("切换登录身份 / 退出") },
                    selected = false,
                    icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        showAccountDialog = true
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                val isMailboxTab = isAdmin && !inSingleMailboxView && state.selectedTab == MainTab.MAILBOXES
                GmailSearchTopBar(
                    query = if (isMailboxTab) state.addressSearchQuery else state.mailSearchQuery,
                    placeholder = when {
                        inSingleMailboxView -> "在 ${state.activeMailboxFilter} 中筛选"
                        isMailboxTab -> "按地址搜索邮箱"
                        isAdmin -> "在已加载邮件中筛选"
                        else -> "在收件箱中筛选"
                    },
                    avatarLabel = avatarLabel,
                    showBackButton = inSingleMailboxView,
                    onLeadingClick = {
                        if (inSingleMailboxView) {
                            viewModel.closeMailbox()
                        } else {
                            scope.launch { drawerState.open() }
                        }
                    },
                    onQueryChange = { q ->
                        if (isMailboxTab) {
                            viewModel.updateAddressSearchQuery(q)
                        } else {
                            viewModel.updateMailSearchQuery(q)
                        }
                    },
                    onSearchAction = {
                        if (isMailboxTab) {
                            viewModel.executeAddressSearch()
                        }
                    },
                    onClearQuery = {
                        if (isMailboxTab) {
                            viewModel.updateAddressSearchQuery("")
                            viewModel.executeAddressSearch()
                        } else {
                            viewModel.updateMailSearchQuery("")
                        }
                    },
                    onAvatarClick = { showAccountDialog = true }
                )
            },
            bottomBar = {
                if (isAdmin && !inSingleMailboxView) {
                    NavigationBar {
                        NavigationBarItem(
                            selected = state.selectedTab == MainTab.ALL_MAILS,
                            onClick = { viewModel.selectTab(MainTab.ALL_MAILS) },
                            icon = { Icon(Icons.Default.AllInbox, contentDescription = "全部邮件") },
                            label = { Text("全部邮件") }
                        )
                        NavigationBarItem(
                            selected = state.selectedTab == MainTab.MAILBOXES,
                            onClick = { viewModel.selectTab(MainTab.MAILBOXES) },
                            icon = { Icon(Icons.Default.AlternateEmail, contentDescription = "邮箱列表") },
                            label = { Text("邮箱列表") }
                        )
                    }
                }
            },
            floatingActionButton = {
                if (isAdmin && !inSingleMailboxView && state.selectedTab == MainTab.MAILBOXES) {
                    ExtendedFloatingActionButton(
                        onClick = { showCreateMailboxDialog = true },
                        icon = { Icon(Icons.Default.Add, contentDescription = "新建邮箱") },
                        text = { Text("新建邮箱") },
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                } else {
                    ExtendedFloatingActionButton(
                        onClick = { viewModel.openCompose() },
                        icon = { Icon(Icons.Default.Edit, contentDescription = "写邮件") },
                        text = { Text("写邮件") },
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isAdmin && !inSingleMailboxView && state.selectedTab == MainTab.MAILBOXES) {
                    MailboxListPane(
                        state = state,
                        onRefresh = { viewModel.refreshAddresses(isPullRefresh = true) },
                        onLoadMore = { viewModel.loadMoreAddresses() },
                        onOpenMailbox = { viewModel.openMailbox(it.name) },
                        onCopyAddress = { item ->
                            clipboard.setText(AnnotatedString(item.name))
                            viewModel.showMessage("已复制：${item.name}")
                        },
                        onViewCredential = { viewModel.loadAddressCredential(it) },
                        onDeleteMailbox = { mailboxPendingDelete = it }
                    )
                } else {
                    MailListPane(
                        state = state,
                        isAdmin = isAdmin,
                        singleMailboxAddress = state.activeMailboxFilter ?: if (!isAdmin) state.session.currentAddress else null,
                        onCopyCurrentAddress = { addr ->
                            clipboard.setText(AnnotatedString(addr))
                            viewModel.showMessage("已复制：$addr")
                        },
                        onRefresh = { viewModel.refreshMails(isPullRefresh = true) },
                        onLoadMore = { viewModel.loadMoreMails() },
                        onSelectMail = { viewModel.selectMail(it) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MailListPane(
    state: JmailUiState,
    isAdmin: Boolean,
    singleMailboxAddress: String?,
    onCopyCurrentAddress: (String) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onSelectMail: (ParsedMail) -> Unit
) {
    PullToRefreshBox(
        isRefreshing = state.mailsRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            state.mailsLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            !state.mailError.isNullOrBlank() && state.mails.isEmpty() -> {
                ErrorEmptyState(message = state.mailError, onRetry = onRefresh)
            }
            state.filteredMails.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (state.mailSearchQuery.isNotBlank()) "当前已加载邮件中无匹配项" else "暂无邮件",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item(key = "section_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (!singleMailboxAddress.isNullOrBlank()) {
                                    "$singleMailboxAddress · ${state.mailsTotal} 封"
                                } else {
                                    "全部邮件 · ${state.mailsTotal} 封"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (!singleMailboxAddress.isNullOrBlank()) {
                                IconButton(
                                    onClick = { onCopyCurrentAddress(singleMailboxAddress) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "复制当前邮箱地址",
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    items(state.filteredMails, key = { it.id }) { mail ->
                        MailListRow(
                            mail = mail,
                            showRecipientBadge = isAdmin && state.activeMailboxFilter == null,
                            onClick = { onSelectMail(mail) }
                        )
                    }

                    if (state.mailsHasMore) {
                        item(key = "load_more_mails") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (state.mailsLoadingMore) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                } else {
                                    OutlinedButton(onClick = onLoadMore) {
                                        Text("加载更多邮件")
                                    }
                                }
                            }
                        }
                    }

                    item(key = "bottom_spacer") {
                        Spacer(modifier = Modifier.height(88.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MailboxListPane(
    state: JmailUiState,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onOpenMailbox: (AddressItemDto) -> Unit,
    onCopyAddress: (AddressItemDto) -> Unit,
    onViewCredential: (AddressItemDto) -> Unit,
    onDeleteMailbox: (AddressItemDto) -> Unit
) {
    PullToRefreshBox(
        isRefreshing = state.addressesRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            state.addressesLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            !state.addressError.isNullOrBlank() && state.addresses.isEmpty() -> {
                ErrorEmptyState(message = state.addressError, onRetry = onRefresh)
            }
            state.addresses.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (state.addressSearchQuery.isNotBlank()) "未找到匹配的邮箱地址" else "暂无邮箱",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item(key = "mailbox_header") {
                        Text(
                            text = "邮箱列表 · 共 ${state.addressesTotal} 个",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }

                    items(state.addresses, key = { it.id }) { item ->
                        MailboxListRow(
                            item = item,
                            onClick = { onOpenMailbox(item) },
                            onCopyAddress = { onCopyAddress(item) },
                            onViewCredential = { onViewCredential(item) },
                            onDelete = { onDeleteMailbox(item) }
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            modifier = Modifier.padding(start = 70.dp)
                        )
                    }

                    if (state.addressesHasMore) {
                        item(key = "load_more_addresses") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (state.addressesLoadingMore) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                } else {
                                    OutlinedButton(onClick = onLoadMore) {
                                        Text("加载更多邮箱")
                                    }
                                }
                            }
                        }
                    }

                    item(key = "mailbox_bottom_spacer") {
                        Spacer(modifier = Modifier.height(88.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorEmptyState(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(onClick = onRetry) {
            Text("重试")
        }
    }
}

@Composable
private fun CreateMailboxDialog(
    domains: List<String>,
    busy: Boolean,
    onDismiss: () -> Unit,
    onCreate: (name: String, domain: String, enablePrefix: Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var domain by remember { mutableStateOf(domains.firstOrNull() ?: "jpedu.asia") }
    var enablePrefix by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text("新建邮箱") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("邮箱前缀名") },
                    placeholder = { Text("例如 notice01") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = domain,
                    onValueChange = { domain = it },
                    label = { Text("域名") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = enablePrefix,
                        onCheckedChange = { enablePrefix = it }
                    )
                    Text(
                        text = "启用站点默认前缀 (enablePrefix)",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !busy && name.isNotBlank() && domain.isNotBlank(),
                onClick = { onCreate(name, domain, enablePrefix) }
            ) {
                Text(if (busy) "创建中..." else "创建")
            }
        },
        dismissButton = {
            TextButton(enabled = !busy, onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
