package asia.jpedu.mail.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AllInbox
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Drafts
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import asia.jpedu.mail.data.local.LocalSentMail
import asia.jpedu.mail.data.local.SavedAccount
import asia.jpedu.mail.data.model.AddressItemDto
import asia.jpedu.mail.data.model.AuthMode
import asia.jpedu.mail.data.model.ParsedMail
import asia.jpedu.mail.ui.components.GmailSearchTopBar
import asia.jpedu.mail.ui.components.MailListRow
import asia.jpedu.mail.ui.components.MailboxListRow
import asia.jpedu.mail.ui.components.SelectionTopBar
import asia.jpedu.mail.ui.components.SenderAvatar
import asia.jpedu.mail.ui.viewmodel.DrawerFolder
import asia.jpedu.mail.ui.viewmodel.JmailUiState
import asia.jpedu.mail.ui.viewmodel.JmailViewModel
import asia.jpedu.mail.ui.viewmodel.MailQuickFilter
import asia.jpedu.mail.ui.viewmodel.MainTab
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
    val mailListState = rememberLazyListState()
    val fabExpanded by remember { derivedStateOf { mailListState.firstVisibleItemIndex == 0 } }

    var showCreateMailboxDialog by remember { mutableStateOf(false) }
    var mailboxPendingDelete by remember { mutableStateOf<AddressItemDto?>(null) }
    var showAccountPanel by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.snackbarMessage, state.snackbarActionLabel) {
        val msg = state.snackbarMessage
        if (!msg.isNullOrBlank()) {
            val action = state.snackbarActionLabel
            val res = snackbarHostState.showSnackbar(
                message = msg,
                actionLabel = action,
                duration = if (action != null) SnackbarDuration.Short else SnackbarDuration.Short
            )
            if (res == SnackbarResult.ActionPerformed && action == "撤销") {
                viewModel.undoPendingDelete()
            } else {
                viewModel.consumeSnackbar()
            }
        }
    }

    val isAdmin = state.session.authMode == AuthMode.ADMIN
    val inSingleMailboxView = isAdmin && state.activeMailboxFilter != null
    val selectedMail = state.selectedMail
    val inSelectionMode = state.selectedMailIds.isNotEmpty()

    BackHandler(
        enabled = inSelectionMode || showAccountPanel || state.showCompose || selectedMail != null || inSingleMailboxView
    ) {
        when {
            inSelectionMode -> viewModel.clearSelection()
            showAccountPanel -> showAccountPanel = false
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
            title = { Text("邮箱地址凭据 (JWT)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = state.credentialDialogAddress,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (state.credentialLoading) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text("正在获取凭据...", style = MaterialTheme.typography.bodySmall)
                        }
                    } else {
                        SelectionContainer {
                            Text(
                                text = state.credentialDialogJwt.orEmpty(),
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)
                            )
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

    if (showAccountPanel) {
        AccountPanelDialog(
            state = state,
            avatarLabel = avatarLabel,
            onDismiss = { showAccountPanel = false },
            onSwitchAccount = { acc ->
                showAccountPanel = false
                viewModel.switchAccount(acc)
            },
            onAddAccount = {
                showAccountPanel = false
                viewModel.logout()
            },
            onLogout = {
                showAccountPanel = false
                viewModel.logout()
            },
            onOpenAbout = {
                showAccountPanel = false
                showAboutDialog = true
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("关于 Jmail") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("版本：v1.1.0")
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
            ModalDrawerSheet(
                modifier = Modifier.width(304.dp),
                drawerContainerColor = MaterialTheme.colorScheme.background
            ) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = "Jmail",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp)
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "全部标签",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
                    )

                    NavigationDrawerItem(
                        label = { Text(if (isAdmin) "全部邮件" else "收件箱") },
                        selected = !inSingleMailboxView && state.selectedTab == MainTab.ALL_MAILS && state.drawerFolder == DrawerFolder.ALL_MAILS,
                        icon = { Icon(Icons.Default.AllInbox, contentDescription = null) },
                        badge = {
                            if (state.mailsTotal > 0) {
                                Text("${state.mailsTotal}", style = MaterialTheme.typography.labelMedium)
                            }
                        },
                        onClick = {
                            scope.launch { drawerState.close() }
                            viewModel.selectDrawerFolder(DrawerFolder.ALL_MAILS)
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )

                    NavigationDrawerItem(
                        label = { Text("星标邮件") },
                        selected = !inSingleMailboxView && state.selectedTab == MainTab.ALL_MAILS && state.drawerFolder == DrawerFolder.STARRED,
                        icon = { Icon(Icons.Default.Star, contentDescription = null) },
                        badge = {
                            if (state.starredIds.isNotEmpty()) {
                                Text("${state.starredIds.size}", style = MaterialTheme.typography.labelMedium)
                            }
                        },
                        onClick = {
                            scope.launch { drawerState.close() }
                            viewModel.selectDrawerFolder(DrawerFolder.STARRED)
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )

                    NavigationDrawerItem(
                        label = { Text("已发送") },
                        selected = !inSingleMailboxView && state.selectedTab == MainTab.ALL_MAILS && state.drawerFolder == DrawerFolder.SENT,
                        icon = { Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null) },
                        badge = {
                            if (state.sentMails.isNotEmpty()) {
                                Text("${state.sentMails.size}", style = MaterialTheme.typography.labelMedium)
                            }
                        },
                        onClick = {
                            scope.launch { drawerState.close() }
                            viewModel.selectDrawerFolder(DrawerFolder.SENT)
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )

                    NavigationDrawerItem(
                        label = { Text("草稿箱") },
                        selected = false,
                        icon = { Icon(Icons.Default.Drafts, contentDescription = null) },
                        badge = {
                            if (state.hasDraft) {
                                Text("1", style = MaterialTheme.typography.labelMedium)
                            }
                        },
                        onClick = {
                            scope.launch { drawerState.close() }
                            viewModel.openCompose()
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )

                    if (isAdmin) {
                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Text(
                            text = "邮箱管理",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
                        )

                        NavigationDrawerItem(
                            label = { Text("邮箱列表") },
                            selected = !inSingleMailboxView && state.selectedTab == MainTab.MAILBOXES,
                            icon = { Icon(Icons.Default.AlternateEmail, contentDescription = null) },
                            badge = {
                                if (state.addressesTotal > 0) {
                                    Text("${state.addressesTotal}", style = MaterialTheme.typography.labelMedium)
                                }
                            },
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

                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "系统",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
                    )

                    NavigationDrawerItem(
                        label = { Text("账号与凭据面板") },
                        selected = false,
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        onClick = {
                            scope.launch { drawerState.close() }
                            showAccountPanel = true
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )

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
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (inSelectionMode) {
                    SelectionTopBar(
                        selectedCount = state.selectedMailIds.size,
                        canToggleRead = !isAdmin,
                        onClose = { viewModel.clearSelection() },
                        onDeleteSelected = { viewModel.batchDeleteSelected() },
                        onMarkRead = { viewModel.batchMarkReadSelected(markUnread = false) },
                        onMarkUnread = { viewModel.batchMarkReadSelected(markUnread = true) }
                    )
                } else {
                    val isMailboxTab = isAdmin && !inSingleMailboxView && state.selectedTab == MainTab.MAILBOXES
                    GmailSearchTopBar(
                        query = if (isMailboxTab) state.addressSearchQuery else state.mailSearchQuery,
                        placeholder = when {
                            inSingleMailboxView -> "在 ${state.activeMailboxFilter} 中搜索"
                            isMailboxTab -> "按地址搜索邮箱"
                            else -> "在邮件中搜索"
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
                        onAvatarClick = { showAccountPanel = true }
                    )
                }
            },
            bottomBar = {
                if (isAdmin && !inSingleMailboxView && !inSelectionMode) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.background) {
                        NavigationBarItem(
                            selected = state.selectedTab == MainTab.ALL_MAILS,
                            onClick = { viewModel.selectTab(MainTab.ALL_MAILS) },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (state.unreadCount > 0) {
                                            Badge { Text("${state.unreadCount}") }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.AllInbox, contentDescription = "全部邮件")
                                }
                            },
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
                        expanded = fabExpanded,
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
                } else if (state.drawerFolder == DrawerFolder.SENT && !inSingleMailboxView) {
                    SentListPane(sentMails = state.sentMails)
                } else {
                    MailListPane(
                        state = state,
                        listState = mailListState,
                        isAdmin = isAdmin,
                        singleMailboxAddress = state.activeMailboxFilter ?: if (!isAdmin) state.session.currentAddress else null,
                        onCopyCurrentAddress = { addr ->
                            clipboard.setText(AnnotatedString(addr))
                            viewModel.showMessage("已复制：$addr")
                        },
                        onRefresh = { viewModel.refreshMails(isPullRefresh = true) },
                        onLoadMore = { viewModel.loadMoreMails() },
                        onSelectMail = { mail ->
                            if (inSelectionMode) {
                                viewModel.toggleMailSelection(mail.id)
                            } else {
                                viewModel.selectMail(mail)
                            }
                        },
                        onLongSelectMail = { viewModel.toggleMailSelection(it.id) },
                        onToggleStar = { viewModel.toggleStar(it.id) },
                        onToggleSelectAll = { viewModel.toggleSelectAllFiltered() },
                        onToggleFilterBar = { viewModel.toggleFilterBar() },
                        onQuickFilterChange = { viewModel.setQuickFilter(it) }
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
    listState: androidx.compose.foundation.lazy.LazyListState,
    isAdmin: Boolean,
    singleMailboxAddress: String?,
    onCopyCurrentAddress: (String) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onSelectMail: (ParsedMail) -> Unit,
    onLongSelectMail: (ParsedMail) -> Unit,
    onToggleStar: (ParsedMail) -> Unit,
    onToggleSelectAll: () -> Unit,
    onToggleFilterBar: () -> Unit,
    onQuickFilterChange: (MailQuickFilter) -> Unit
) {
    val inSelectionMode = state.selectedMailIds.isNotEmpty()
    val visibleMails = state.filteredMails
    val allSelected = visibleMails.isNotEmpty() && visibleMails.all { it.id in state.selectedMailIds }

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
            else -> {
                LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                    if (inSelectionMode) {
                        item(key = "select_all_bar") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleSelectAll() }
                                    .padding(horizontal = 14.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = allSelected,
                                    onCheckedChange = { onToggleSelectAll() }
                                )
                                Text(
                                    text = if (allSelected) "取消全选" else "全选当前列表",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    } else if (state.showFilterBar) {
                        item(key = "filter_chips_bar") {
                            LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                item {
                                    FilterChip(
                                        selected = state.quickFilter == MailQuickFilter.ALL,
                                        onClick = { onQuickFilterChange(MailQuickFilter.ALL) },
                                        label = { Text("全部") }
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = state.quickFilter == MailQuickFilter.UNREAD,
                                        onClick = { onQuickFilterChange(MailQuickFilter.UNREAD) },
                                        label = { Text("仅未读") }
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = state.quickFilter == MailQuickFilter.HAS_ATTACHMENT,
                                        onClick = { onQuickFilterChange(MailQuickFilter.HAS_ATTACHMENT) },
                                        label = { Text("含附件") }
                                    )
                                }
                            }
                        }
                    }

                    item(key = "section_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val titleText = when {
                                !singleMailboxAddress.isNullOrBlank() -> "$singleMailboxAddress · ${state.mailsTotal} 封"
                                state.drawerFolder == DrawerFolder.STARRED -> "星标邮件 · ${visibleMails.size} 封"
                                else -> "全部邮件 · ${state.mailsTotal} 封"
                            }
                            Text(
                                text = titleText,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (!singleMailboxAddress.isNullOrBlank()) {
                                IconButton(
                                    onClick = { onCopyCurrentAddress(singleMailboxAddress) },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "复制当前邮箱地址",
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (!inSelectionMode) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onToggleFilterBar() }
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FilterList,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (state.showFilterBar) "隐藏筛选" else "筛选",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (visibleMails.isEmpty()) {
                        item(key = "empty_mails") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 80.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (state.mailSearchQuery.isNotBlank() || state.quickFilter != MailQuickFilter.ALL) {
                                        "当前筛选条件下无匹配邮件"
                                    } else if (state.drawerFolder == DrawerFolder.STARRED) {
                                        "暂无星标邮件，点卡片右侧星标即可收藏"
                                    } else {
                                        "暂无邮件"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(visibleMails, key = { it.id }) { mail ->
                            MailListRow(
                                mail = mail,
                                showRecipientBadge = isAdmin && state.activeMailboxFilter == null,
                                isSelected = mail.id in state.selectedMailIds,
                                isStarred = mail.id in state.starredIds,
                                onClick = { onSelectMail(mail) },
                                onLongClick = { onLongSelectMail(mail) },
                                onAvatarClick = { onLongSelectMail(mail) },
                                onToggleStar = { onToggleStar(mail) }
                            )
                        }
                    }

                    if (state.mailsHasMore && state.drawerFolder == DrawerFolder.ALL_MAILS) {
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

@Composable
private fun SentListPane(sentMails: List<LocalSentMail>) {
    val fmt = remember { SimpleDateFormat("MM/dd HH:mm", Locale.getDefault()) }
    if (sentMails.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "暂无本机发信记录",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item(key = "sent_header") {
            Text(
                text = "已发送 · ${sentMails.size} 封",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        items(sentMails, key = { it.id }) { item ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    SenderAvatar(label = item.toAddress, size = 40.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "收件人：${item.toAddress}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = fmt.format(Date(item.sentAtMillis)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.subject,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.body.replace('\n', ' ').take(120),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        item(key = "sent_spacer") { Spacer(modifier = Modifier.height(88.dp)) }
    }
}

@Composable
private fun AccountPanelDialog(
    state: JmailUiState,
    avatarLabel: String,
    onDismiss: () -> Unit,
    onSwitchAccount: (SavedAccount) -> Unit,
    onAddAccount: () -> Unit,
    onLogout: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val isAdmin = state.session.authMode == AuthMode.ADMIN
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Jmail 账号",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.align(Alignment.Center)
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "关闭")
                }
            }

            // Card 1: Current identity + saved accounts + actions
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SenderAvatar(label = avatarLabel, size = 48.dp, showRing = true)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAdmin) "管理员账号" else state.session.currentAddress.ifBlank { "单邮箱凭据" },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = state.session.baseUrl,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = if (isAdmin) "Admin" else "JWT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    val otherAccounts = state.savedAccounts.filterNot {
                        it.authMode == state.session.authMode &&
                            it.baseUrl == state.session.baseUrl &&
                            it.currentAddress == state.session.currentAddress
                    }
                    if (otherAccounts.isNotEmpty()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        otherAccounts.forEach { acc ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSwitchAccount(acc) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SenderAvatar(label = acc.label, size = 34.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = acc.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (acc.authMode == AuthMode.ADMIN) "管理员模式" else "单邮箱凭据",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAddAccount() }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.width(14.dp))
                        Text("添加 / 切换其他账号", style = MaterialTheme.typography.bodyMedium)
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLogout() }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(14.dp))
                        Text("退出当前登录", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            // Card 2: Server & App config
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onOpenAbout() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("服务器与关于信息", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text(
                            text = "${state.session.baseUrl} · v1.1.0",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Card 3: Balance / Stats progress card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val headerText = if (!isAdmin && state.sendBalance != null) {
                        "当前邮箱发信余额：${state.sendBalance}"
                    } else {
                        "已管邮箱 ${state.addressesTotal} 个 · 邮件 ${state.mailsTotal} 封"
                    }
                    val progress = if (!isAdmin && state.sendBalance != null) {
                        (state.sendBalance.coerceIn(0, 100)) / 100f
                    } else {
                        ((state.mailsTotal.coerceAtMost(500)) / 500f).coerceAtLeast(0.05f)
                    }
                    Text(
                        text = headerText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                    )
                    Text(
                        text = "本机星标 ${state.starredIds.size} 封 · 本机发信记录 ${state.sentMails.size} 封",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
