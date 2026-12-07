package asia.jpedu.mail.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AllInbox
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Drafts
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.MoveToInbox
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ReportGmailerrorred
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.ViewSidebar
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AllInbox
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Drafts
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.Report
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import asia.jpedu.mail.data.local.SavedAccount
import asia.jpedu.mail.data.local.SessionData
import asia.jpedu.mail.data.model.AddressItemDto
import asia.jpedu.mail.data.model.AddressSenderDto
import asia.jpedu.mail.data.model.AdminStatisticsResponse
import asia.jpedu.mail.data.model.AppPreferences
import asia.jpedu.mail.data.model.AuthMode
import asia.jpedu.mail.data.model.DefaultMailView
import asia.jpedu.mail.data.model.ParsedMail
import asia.jpedu.mail.data.model.SentMailItem
import asia.jpedu.mail.data.model.ThemeMode
import asia.jpedu.mail.notification.MailNotificationDispatcher
import asia.jpedu.mail.ui.components.FollowDrawerState
import asia.jpedu.mail.ui.components.FollowDrawerMode
import asia.jpedu.mail.ui.components.FollowNavigationDrawer
import asia.jpedu.mail.ui.components.GmailCompactFilterChip
import asia.jpedu.mail.ui.components.GmailSearchTopBar
import asia.jpedu.mail.ui.components.JmailCompactBottomBar
import asia.jpedu.mail.ui.components.JmailDropdownMenu
import asia.jpedu.mail.ui.components.JmailDropdownMenuItem
import asia.jpedu.mail.ui.components.JmailMenuDivider
import asia.jpedu.mail.ui.components.JmailSnackbarHost
import asia.jpedu.mail.ui.components.MailboxListRow
import asia.jpedu.mail.ui.components.SelectionTopBar
import asia.jpedu.mail.ui.components.SenderAvatar
import asia.jpedu.mail.ui.components.SwipeableMailListRow
import asia.jpedu.mail.ui.components.rememberFollowDrawerState
import asia.jpedu.mail.ui.viewmodel.DrawerFolder
import asia.jpedu.mail.ui.viewmodel.JmailUiState
import asia.jpedu.mail.ui.viewmodel.JmailViewModel
import asia.jpedu.mail.ui.viewmodel.MailFolderState
import asia.jpedu.mail.ui.viewmodel.MailQuickFilter
import asia.jpedu.mail.ui.viewmodel.MainTab
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs

private enum class TopOverlayScreen {
    MAIN,
    DATA_PREVIEW,
    SENDER_BALANCES,
    ADMIN_SYSTEM_SETTINGS,
    ADMIN_USERS,
    SETTINGS,
    COMPOSE,
    MAIL_DETAIL,
    SENT_DETAIL
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    state: JmailUiState,
    viewModel: JmailViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberFollowDrawerState()
    val snackbarHostState = remember { SnackbarHostState() }
    var swipeResetSignal by remember { mutableIntStateOf(0) }
    val mailListState = rememberLazyListState()

    var showCreateDialog by remember { mutableStateOf(false) }
    var showAccountPanel by remember { mutableStateOf(false) }
    var showManageAccounts by remember { mutableStateOf(false) }
    var showAccountSettings by remember { mutableStateOf(false) }
    var showAddAccount by remember { mutableStateOf(false) }
    val closeAccountOverlays = {
        showAddAccount = false
        showAccountSettings = false
        showManageAccounts = false
        showAccountPanel = false
    }
    var addAccountWasLoading by remember { mutableStateOf(false) }
    var addAccountAttempted by remember { mutableStateOf(false) }
    var pendingDeleteMailbox by remember { mutableStateOf<AddressItemDto?>(null) }
    var pendingClearInboxMailbox by remember { mutableStateOf<AddressItemDto?>(null) }
    var pendingClearSentMailbox by remember { mutableStateOf<AddressItemDto?>(null) }
    var showDeleteCurrentAddressConfirm by remember { mutableStateOf(false) }
    var pendingPermDeleteMail by remember { mutableStateOf<ParsedMail?>(null) }
    var showBatchPermDeleteConfirm by remember { mutableStateOf(false) }
    var showEmptyTrashConfirm by remember { mutableStateOf(false) }
    var backToDrawer by remember { mutableStateOf(false) }
    var unknownBackToDrawer by remember { mutableStateOf(false) }
    var showSwipeLinePage by remember { mutableStateOf(false) }
    var showDrawerStylePage by remember { mutableStateOf(false) }

    val fabExpanded by remember {
        derivedStateOf {
            mailListState.firstVisibleItemIndex == 0 && mailListState.firstVisibleItemScrollOffset < 60
        }
    }

    LaunchedEffect(state.overlayDismissSeq) { if (state.overlayDismissSeq > 0L) { closeAccountOverlays(); showCreateDialog = false; showSwipeLinePage = false; showDrawerStylePage = false; pendingDeleteMailbox = null; pendingClearInboxMailbox = null; pendingClearSentMailbox = null; showDeleteCurrentAddressConfirm = false; pendingPermDeleteMail = null; showBatchPermDeleteConfirm = false; showEmptyTrashConfirm = false; backToDrawer = false; drawerState.close() } }
    LaunchedEffect(showAddAccount, state.authLoading, state.authError) {
        if (!showAddAccount) {
            addAccountWasLoading = false
            addAccountAttempted = false
        } else if (state.authLoading) {
            addAccountWasLoading = true
        } else if (addAccountWasLoading) {
            addAccountWasLoading = false
            if (state.authError == null) {
                closeAccountOverlays()
            }
        }
    }

    LaunchedEffect(drawerState.isOpen) {
        if (drawerState.isOpen) viewModel.refreshFolderCounts()
    }

    LaunchedEffect(state.snackbarMessage, state.snackbarActionLabel, state.snackbarSeq) {
        val msg = state.snackbarMessage
        val action = state.snackbarActionLabel
        if (!msg.isNullOrBlank()) {
            if (action == null && msg !in setOf("已标为已读", "已标为未读", "已删除邮件")) {
                swipeResetSignal++
            }
            snackbarHostState.currentSnackbarData?.dismiss()
            val res = snackbarHostState.showSnackbar(
                message = msg,
                actionLabel = action,
                duration = if (action == "撤销") SnackbarDuration.Long else SnackbarDuration.Short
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
    val avatarLabel = if (isAdmin) "A" else state.session.currentAddress.ifBlank { "J" }
    val canToggleRead = state.openSettings?.enableMailReadStatus == true

    val activeOverlay = when {
        state.showSettingsScreen -> TopOverlayScreen.SETTINGS
        state.composeOpen -> TopOverlayScreen.COMPOSE
        state.selectedSentMail != null -> TopOverlayScreen.SENT_DETAIL
        state.selectedMail != null -> TopOverlayScreen.MAIL_DETAIL
        isAdmin && state.showAdminUsersScreen -> TopOverlayScreen.ADMIN_USERS
        isAdmin && state.showAdminSystemSettingsScreen -> TopOverlayScreen.ADMIN_SYSTEM_SETTINGS
        isAdmin && state.showSenderBalancesScreen -> TopOverlayScreen.SENDER_BALANCES
        isAdmin && state.showAdminCenterScreen -> TopOverlayScreen.DATA_PREVIEW
        else -> TopOverlayScreen.MAIN
    }

    BackHandler(
        enabled = showSwipeLinePage ||
            showDrawerStylePage ||
            showAddAccount ||
            showAccountSettings ||
            showManageAccounts ||
            showAccountPanel ||
            activeOverlay != TopOverlayScreen.MAIN ||
            state.isSelectionMode ||
            inSingleMailboxView ||
            state.drawerFolder != DrawerFolder.ALL_MAIL ||
            drawerState.isOpen
    ) {
        when {
            showSwipeLinePage -> showSwipeLinePage = false
            showDrawerStylePage -> showDrawerStylePage = false
            showAddAccount -> showAddAccount = false
            showAccountSettings -> showAccountSettings = false
            showManageAccounts -> showManageAccounts = false
            showAccountPanel -> showAccountPanel = false
            state.showSettingsScreen -> viewModel.closeSettings()
            state.composeOpen -> viewModel.closeCompose(saveCurrent = true)
            state.selectedSentMail != null -> viewModel.closeSentMail()
            state.selectedMail != null -> viewModel.closeMailDetail()
            isAdmin && state.showAdminUsersScreen -> viewModel.closeAdminUsers()
            isAdmin && state.showAdminSystemSettingsScreen -> viewModel.closeAdminSystemSettings()
            isAdmin && state.showSenderBalancesScreen -> viewModel.closeSenderBalances()
            isAdmin && state.showAdminCenterScreen -> viewModel.closeAdminCenter()
            state.isSelectionMode -> viewModel.clearSelection()
            inSingleMailboxView -> viewModel.closeMailbox()
            state.drawerFolder != DrawerFolder.ALL_MAIL -> {
                viewModel.selectDrawerFolder(DrawerFolder.ALL_MAIL)
                if (unknownBackToDrawer) { unknownBackToDrawer = false; scope.launch { drawerState.open() } }
            }
            drawerState.isOpen -> scope.launch { drawerState.close() }
        }
    }

    LaunchedEffect(activeOverlay, showAccountPanel, showCreateDialog, showSwipeLinePage, showDrawerStylePage) {
        if (backToDrawer && activeOverlay == TopOverlayScreen.MAIN && !showAccountPanel && !showCreateDialog && !showSwipeLinePage && !showDrawerStylePage) { backToDrawer = false; drawerState.open() }
    }
    LaunchedEffect(state.drawerFolder, state.currentTab) {
        if (state.drawerFolder != DrawerFolder.UNKNOWN_MAILS || state.currentTab != MainTab.ALL_MAILS) unknownBackToDrawer = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
        targetState = activeOverlay,
        transitionSpec = {
            val isForward = (targetState != TopOverlayScreen.MAIN && initialState == TopOverlayScreen.MAIN) ||
                (initialState == TopOverlayScreen.DATA_PREVIEW && (targetState == TopOverlayScreen.SENDER_BALANCES || targetState == TopOverlayScreen.ADMIN_SYSTEM_SETTINGS || targetState == TopOverlayScreen.ADMIN_USERS))
            val isBackward = (targetState == TopOverlayScreen.MAIN && initialState != TopOverlayScreen.MAIN) ||
                ((initialState == TopOverlayScreen.SENDER_BALANCES || initialState == TopOverlayScreen.ADMIN_SYSTEM_SETTINGS || initialState == TopOverlayScreen.ADMIN_USERS) && targetState == TopOverlayScreen.DATA_PREVIEW)
            if (isForward) {
                (slideInHorizontally { it / 6 } + fadeIn()) togetherWith fadeOut()
            } else if (isBackward) {
                fadeIn() togetherWith (slideOutHorizontally { it / 6 } + fadeOut())
            } else {
                fadeIn() togetherWith fadeOut()
            }
        },
        label = "jmail_overlay_transition"
    ) { screen ->
        when (screen) {
            TopOverlayScreen.DATA_PREVIEW -> {
                DataPreviewScreen(
                    state = state,
                    snackbarHostState = snackbarHostState,
                    onBack = { viewModel.closeAdminCenter() },
                    onRefreshStats = { viewModel.refreshAdminStatistics() }
                )
            }
            TopOverlayScreen.SENDER_BALANCES -> {
                SenderBalanceListScreen(
                    state = state,
                    snackbarHostState = snackbarHostState,
                    onBack = { viewModel.closeSenderBalances() },
                    onRefresh = { viewModel.refreshSenderBalances(isRefresh = true) },
                    onEditSender = { item -> viewModel.openSenderConfig(item.address, item) }
                )
            }
            TopOverlayScreen.ADMIN_SYSTEM_SETTINGS -> AdminSystemSettingsScreen(
                state, snackbarHostState, { viewModel.closeAdminSystemSettings() },
                { viewModel.refreshAdminUserSettings(it) }, { viewModel.saveAdminUserSettings(it) },
                { viewModel.refreshAdminAccountSettings(it) }, { viewModel.saveAdminAccountSettings(it) },
                { viewModel.refreshAdminIpBlacklistSettings(it) }, { viewModel.saveAdminIpBlacklistSettings(it) }
            )
            TopOverlayScreen.ADMIN_USERS -> AdminUsersScreen(state, snackbarHostState, viewModel)
            TopOverlayScreen.SETTINGS -> {
                SettingsScreen(
                    state = state,
                    snackbarHostState = snackbarHostState,
                    onBack = { viewModel.closeSettings() },
                    onUpdatePreferences = { viewModel.updatePreferences(it) },
                    onClearAttachmentCache = { viewModel.clearAttachmentCache(context.cacheDir) }
                )
            }
            TopOverlayScreen.COMPOSE -> {
                ComposeScreen(
                    draft = state.draft,
                    authMode = state.session.authMode,
                    availableFromAddresses = state.addresses.map { it.name },
                    sendBalance = state.sendBalance,
                    requestingSendAccess = state.requestingSendAccess,
                    sending = state.sendingMail,
                    snackbarHostState = snackbarHostState,
                    onDraftChange = { viewModel.updateDraft(it) },
                    onRequestSendAccess = { viewModel.requestSendMailAccess() },
                    onSend = { viewModel.sendMail() },
                    onBack = { viewModel.closeCompose(saveCurrent = true) },
                    onDiscard = { viewModel.discardDraft() }
                )
            }
            TopOverlayScreen.SENT_DETAIL -> {
                val sent = state.selectedSentMail
                if (sent != null) {
                    SentMailDetailScreen(
                        item = sent,
                        onBack = { viewModel.closeSentMail() },
                        onDelete = { viewModel.deleteSentMail(sent) }
                    )
                }
            }
            TopOverlayScreen.MAIL_DETAIL -> {
                val selected = state.selectedMail
                if (selected != null) {
                    val dTrash = state.drawerFolder == DrawerFolder.TRASH
                    val dSpam = state.drawerFolder == DrawerFolder.SPAM
                    val dUnknown = state.drawerFolder == DrawerFolder.UNKNOWN_MAILS
                    MailDetailScreen(
                        mail = selected,
                        authMode = state.session.authMode,
                        readStatusEnabled = state.openSettings?.enableMailReadStatus == true,
                        isStarred = selected.id in state.starredIds,
                        defaultMailView = state.appPreferences.defaultMailView,
                        reloading = state.reloadingMailDetail,
                        onBack = { viewModel.closeMailDetail() },
                        onDelete = {
                            when {
                                dTrash || dSpam -> viewModel.permanentlyDeleteMail(selected)
                                dUnknown -> viewModel.deleteMail(selected)
                                else -> viewModel.moveMailToTrash(selected)
                            }
                        },
                        onToggleRead = { markUnread -> viewModel.toggleMailReadStatus(selected, markUnread) },
                        onToggleStar = { viewModel.toggleStar(selected.id) },
                        onReply = { viewModel.replyToMail(selected) },
                        onForward = { viewModel.forwardMail(selected) },
                        onReload = { viewModel.reloadSelectedMail() },
                        onShowMessage = { viewModel.showMessage(it) },
                        isTrash = dTrash,
                        isSpam = dSpam,
                        isUnknown = dUnknown,
                        onMoveToSpam = { viewModel.moveMailToSpam(selected) },
                        onRestore = { viewModel.restoreMail(selected) }
                    )
                }
            }
            TopOverlayScreen.MAIN -> {
                MainScaffoldContent(
                    context = context,
                    state = state,
                    viewModel = viewModel,
                    drawerState = drawerState,
                    snackbarHostState = snackbarHostState,
                    swipeResetSignal = swipeResetSignal,
                    mailListState = mailListState,
                    fabExpanded = fabExpanded,
                    isAdmin = isAdmin,
                    inSingleMailboxView = inSingleMailboxView,
                    avatarLabel = avatarLabel,
                    canToggleRead = canToggleRead,
                    onOpenCreateDialog = { showCreateDialog = true },
                    onOpenAccountPanel = { showAccountPanel = true },
                    onOpenSwipeLinePage = { showSwipeLinePage = true },
                    onOpenDrawerStylePage = { showDrawerStylePage = true },
                    onDrawerPageOpen = { backToDrawer = true },
                    onUnknownDrawerPageOpen = { unknownBackToDrawer = true },
                    onRequestDeleteMailbox = { pendingDeleteMailbox = it },
                    onRequestClearInbox = { pendingClearInboxMailbox = it },
                    onRequestClearSent = { pendingClearSentMailbox = it },
                    onRequestPermDeleteMail = { pendingPermDeleteMail = it },
                    onRequestBatchPermDelete = { showBatchPermDeleteConfirm = true },
                    onRequestEmptyTrash = { showEmptyTrashConfirm = true }
                )
            }
        }
    }

    if (showCreateDialog) {
        CreateMailboxDialog(
            domains = state.availableDomains,
            onDismiss = { showCreateDialog = false },
            onCreate = { name, domain, enablePrefix ->
                viewModel.createMailbox(name, domain, enablePrefix) {
                    showCreateDialog = false
                }
            }
        )
    }

    pendingDeleteMailbox?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteMailbox = null },
            title = { Text("删除邮箱？") },
            text = { Text("确定删除 ${target.name}？该邮箱下所有邮件与发件权限都会被一并清除，无法恢复。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDeleteMailbox = null
                        viewModel.deleteMailbox(target)
                    }
                ) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteMailbox = null }) {
                    Text("取消")
                }
            }
        )
    }

    pendingClearInboxMailbox?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingClearInboxMailbox = null },
            title = { Text("清空收件箱？") },
            text = { Text("确定清空 ${target.name} 的全部收件？此操作不可恢复，邮箱地址本身将保留。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingClearInboxMailbox = null
                        viewModel.clearMailboxInbox(target)
                    }
                ) {
                    Text("清空收件箱", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingClearInboxMailbox = null }) {
                    Text("取消")
                }
            }
        )
    }

    pendingClearSentMailbox?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingClearSentMailbox = null },
            title = { Text("清空发件箱？") },
            text = { Text("确定清空 ${target.name} 的全部发件记录？此操作不可恢复。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingClearSentMailbox = null
                        viewModel.clearMailboxSentItems(target)
                    }
                ) {
                    Text("清空发件箱", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingClearSentMailbox = null }) {
                    Text("取消")
                }
            }
        )
    }

    pendingPermDeleteMail?.let { target ->
        ConfirmDangerDialog("彻底删除这封邮件？", "彻底删除后将从服务器永久移除，无法恢复。", "彻底删除", {
            pendingPermDeleteMail = null; viewModel.permanentlyDeleteMail(target)
        }, { pendingPermDeleteMail = null })
    }
    if (showBatchPermDeleteConfirm) {
        ConfirmDangerDialog("彻底删除选中的 ${state.selectedMailIds.size} 封邮件？", "彻底删除后将从服务器永久移除，无法恢复。", "彻底删除", {
            showBatchPermDeleteConfirm = false; viewModel.permanentlyDeleteSelected()
        }, { showBatchPermDeleteConfirm = false })
    }
    if (showEmptyTrashConfirm) {
        val hint = if (state.trashState.hasMore) "（仍有未加载邮件，清空后可刷新继续处理）" else ""
        ConfirmDangerDialog("清空垃圾箱？", "确定彻底删除当前垃圾箱列表中的 ${state.trashState.mails.size} 封邮件？此操作不可恢复。$hint", "清空垃圾箱", {
            showEmptyTrashConfirm = false; viewModel.emptyTrash()
        }, { showEmptyTrashConfirm = false })
    }

    if (showDeleteCurrentAddressConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteCurrentAddressConfirm = false },
            title = { Text("注销当前邮箱？") },
            text = { Text("确定永久注销 ${state.session.currentAddress}？所有邮件将被删除且无法恢复。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteCurrentAddressConfirm = false
                        closeAccountOverlays()
                        viewModel.deleteCurrentAddress()
                    }
                ) {
                    Text("确认注销", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteCurrentAddressConfirm = false }) {
                    Text("取消")
                }
            }
        )
    }

    if (state.senderConfigAddress != null) {
        SenderConfigDialog(
            address = state.senderConfigAddress,
            loading = state.senderConfigLoading,
            saving = state.senderConfigSaving,
            initialBalance = state.senderConfigCurrent?.balance ?: 0,
            initialEnabled = (state.senderConfigCurrent?.enabled ?: 0) != 0,
            onDismiss = { viewModel.dismissSenderConfig() },
            onSave = { balance, enabled ->
                viewModel.saveSenderConfig(state.senderConfigAddress, balance, enabled)
            }
        )
    }

    if (state.credentialDialogAddress != null) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissCredentialDialog() },
            title = { Text("邮箱凭据 (JWT)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = state.credentialDialogAddress,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (state.credentialDialogLoading) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text("正在获取凭据...")
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = state.credentialDialogJwt.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                if (!state.credentialDialogLoading && !state.credentialDialogJwt.isNullOrBlank()) {
                    TextButton(
                        onClick = {
                            copyToClipboard(context, "Jmail JWT", state.credentialDialogJwt)
                            viewModel.showMessage("已复制邮箱凭据")
                            viewModel.dismissCredentialDialog()
                        }
                    ) {
                        Text("复制凭据")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissCredentialDialog() }) {
                    Text("关闭")
                }
            }
        )
    }

        AnimatedVisibility(
            visible = showAccountPanel,
            enter = fadeIn() + slideInVertically { it / 20 },
            exit = fadeOut() + slideOutVertically { it / 20 }
        ) {
            AccountPanelDialog(
                state = state,
                avatarLabel = avatarLabel,
                initialAccountsExpanded = viewModel.isAccountsExpanded(),
                onAccountsExpandedChange = viewModel::setAccountsExpanded,
                onDismiss = closeAccountOverlays,
                onSwitchAccount = { acc ->
                    closeAccountOverlays()
                    viewModel.switchAccount(acc)
                },
                onAddAccount = {
                    addAccountAttempted = false
                    addAccountWasLoading = false
                    showAddAccount = true
                },
                onOpenManageAccounts = { showManageAccounts = true },
                onOpenAccountSettings = { showAccountSettings = true },
                onRefreshStats = { viewModel.refreshAdminStatistics() },
                onRequestSendAccess = { viewModel.requestSendMailAccess() }
            )
        }

        AnimatedVisibility(
            visible = showManageAccounts,
            enter = fadeIn() + slideInHorizontally { it / 6 },
            exit = fadeOut() + slideOutHorizontally { it / 6 }
        ) {
            ManageAccountsScreen(
                state = state,
                onBack = { showManageAccounts = false },
                onAddAccount = {
                    addAccountAttempted = false
                    addAccountWasLoading = false
                    showAddAccount = true
                },
                onRemoveAccount = { acc, isCurrent -> if (isCurrent) closeAccountOverlays(); viewModel.removeSavedAccount(acc.id) }
            )
        }

        AnimatedVisibility(
            visible = showAccountSettings,
            enter = fadeIn() + slideInHorizontally { it / 6 },
            exit = fadeOut() + slideOutHorizontally { it / 6 }
        ) {
            AccountSettingsScreen(
                state = state,
                avatarLabel = avatarLabel,
                onBack = { showAccountSettings = false },
                onToggleNotif = viewModel::setCurrentAccountNotifEnabled,
                onLogout = {
                    closeAccountOverlays()
                    viewModel.logout()
                },
                onDeleteCurrentAddress = { showDeleteCurrentAddressConfirm = true }
            )
        }

        AnimatedVisibility(
            visible = showAddAccount,
            enter = fadeIn() + slideInHorizontally { it / 6 },
            exit = fadeOut() + slideOutHorizontally { it / 6 }
        ) {
            val blankSession = remember(state.session.baseUrl, state.session.customAuth, state.session.authMode) {
                SessionData(
                    authMode = state.session.authMode,
                    baseUrl = state.session.baseUrl.ifBlank { SessionData.DEFAULT_BASE_URL },
                    customAuth = state.session.customAuth
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(remember { MutableInteractionSource() }, null) {}
            ) {
                LoginScreen(
                    initialSession = blankSession,
                    openSettings = state.openSettings,
                    availableDomains = state.availableDomains,
                    loading = state.authLoading,
                    error = if (addAccountAttempted) state.authError else null,
                    onLoginAdmin = { baseUrl, password, customAuth ->
                        addAccountAttempted = true
                        viewModel.loginAdmin(baseUrl, password, customAuth)
                    },
                    onLoginJwt = { baseUrl, jwt, customAuth ->
                        addAccountAttempted = true
                        viewModel.loginAddressJwt(baseUrl, jwt, customAuth)
                    },
                    onCreatePublicAddress = { baseUrl, name, domain, customAuth ->
                        addAccountAttempted = true
                        viewModel.createPublicAddressAndLogin(baseUrl, name, domain, customAuth)
                    },
                    onBack = { showAddAccount = false }
                )
            }
        }

        if (showSwipeLinePage) {
            SwipeLineSettingsScreen(
                percent = state.swipeLinePercent,
                onPercentChange = { viewModel.setSwipeLinePercent(it) },
                onBack = { showSwipeLinePage = false }
            )
        }

        if (showDrawerStylePage) {
            DrawerModeSettingsScreen(
                modeKey = state.drawerMode,
                ratios = state.drawerRatios,
                onModeChange = { viewModel.setDrawerMode(it) },
                onRatioChange = { k, v -> viewModel.setDrawerRatio(k, v) },
                onExperience = { showDrawerStylePage = false },
                onBack = { showDrawerStylePage = false }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScaffoldContent(
    context: Context,
    state: JmailUiState,
    viewModel: JmailViewModel,
    drawerState: FollowDrawerState,
    snackbarHostState: SnackbarHostState,
    swipeResetSignal: Int,
    mailListState: LazyListState,
    fabExpanded: Boolean,
    isAdmin: Boolean,
    inSingleMailboxView: Boolean,
    avatarLabel: String,
    canToggleRead: Boolean,
    onOpenCreateDialog: () -> Unit,
    onOpenAccountPanel: () -> Unit,
    onOpenSwipeLinePage: () -> Unit,
    onOpenDrawerStylePage: () -> Unit,
    onDrawerPageOpen: () -> Unit,
    onUnknownDrawerPageOpen: () -> Unit,
    onRequestDeleteMailbox: (AddressItemDto) -> Unit,
    onRequestClearInbox: (AddressItemDto) -> Unit,
    onRequestClearSent: (AddressItemDto) -> Unit,
    onRequestPermDeleteMail: (ParsedMail) -> Unit,
    onRequestBatchPermDelete: () -> Unit,
    onRequestEmptyTrash: () -> Unit
) {
    val scope = rememberCoroutineScope()
    // 抽屉呼出通用路:openFromDrawer 关抽屉+登记来源+打开目标一处完成(返回自动回抽屉);switchInDrawer 只关抽屉+切换、不登记来源
    val openFromDrawer: (() -> Unit) -> Unit = { open -> scope.launch { drawerState.close() }; onDrawerPageOpen(); open() }
    val openUnknownFromDrawer: (() -> Unit) -> Unit = { open -> scope.launch { drawerState.close() }; onUnknownDrawerPageOpen(); open() }
    val switchInDrawer: (() -> Unit) -> Unit = { act -> scope.launch { drawerState.close() }; act() }
    val isMailboxTab = isAdmin && state.currentTab == MainTab.MAILBOXES && !inSingleMailboxView
    val zoneActive = remember { mutableStateOf(false) }
    // 面板宽按当前模式的宽度比例×屏宽(三档统一比例驱动,整页档默认 100 即全宽);FollowDrawer 锚点与 r 随此宽走。
    val drawerRatio = state.drawerRatios[state.drawerMode] ?: if (state.drawerMode == "full_page") 100 else 90
    val panelWidth = (LocalConfiguration.current.screenWidthDp * drawerRatio / 100).dp

    FollowNavigationDrawer(
        state = drawerState,
        mode = FollowDrawerMode.fromKey(state.drawerMode),
        drawerWidth = panelWidth,
        drawerContent = {
            // 自有 Surface 替代 ModalDrawerSheet(其 sizeIn 上限 360.dp 会把整页档钳住);shape 统一 18.dp。
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topEnd = 18.dp, bottomEnd = 18.dp),
                modifier = if (state.drawerMode == "full_page") Modifier.fillMaxWidth().fillMaxHeight() else Modifier.width(panelWidth).fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start))
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = "Jmail",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isAdmin) "管理员模式 · jpedu.asia" else state.session.currentAddress.ifBlank { "单邮箱模式" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "全部标签",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                    )

                    NavigationDrawerItem(
                        label = { Text("全部邮件") },
                        icon = { Icon(Icons.Outlined.AllInbox, contentDescription = null) },
                        badge = {
                            val total = state.adminStatistics?.mailCount ?: state.mailsTotal
                            if (total > 0) {
                                Text("$total", style = MaterialTheme.typography.labelMedium)
                            }
                        },
                        selected = !isMailboxTab && state.drawerFolder == DrawerFolder.ALL_MAIL && !inSingleMailboxView,
                        onClick = { switchInDrawer { viewModel.selectDrawerFolder(DrawerFolder.ALL_MAIL) } },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )

                    NavigationDrawerItem(
                        label = { Text("星标邮件") },
                        icon = { Icon(Icons.Outlined.Star, contentDescription = null) },
                        badge = {
                            if (state.starredIds.isNotEmpty()) {
                                Text("${state.starredIds.size}", style = MaterialTheme.typography.labelMedium)
                            }
                        },
                        selected = !isMailboxTab && state.drawerFolder == DrawerFolder.STARRED,
                        onClick = { switchInDrawer { viewModel.selectDrawerFolder(DrawerFolder.STARRED) } },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )

                    NavigationDrawerItem(
                        label = { Text("已发送") },
                        icon = { Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = null) },
                        badge = {
                            val count = state.sendboxTotal.takeIf { it > 0 }
                                ?: state.adminStatistics?.sendMailCount?.takeIf { it > 0 }
                                ?: state.sentMails.size
                            if (count > 0) {
                                Text("$count", style = MaterialTheme.typography.labelMedium)
                            }
                        },
                        selected = !isMailboxTab && state.drawerFolder == DrawerFolder.SENT,
                        onClick = { switchInDrawer { viewModel.selectDrawerFolder(DrawerFolder.SENT) } },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )

                    NavigationDrawerItem(
                        label = { Text("草稿箱") },
                        icon = { Icon(Icons.Outlined.Drafts, contentDescription = null) },
                        badge = { if (state.hasDraft) Text("1", style = MaterialTheme.typography.labelMedium) },
                        selected = false,
                        onClick = { openFromDrawer { viewModel.openCompose() } },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                    NavigationDrawerItem(
                        label = { Text("垃圾邮件") },
                        icon = { Icon(Icons.Outlined.Report, contentDescription = null) },
                        badge = { if (state.spamBadgeCount > 0) Text("${state.spamBadgeCount}", style = MaterialTheme.typography.labelMedium) },
                        selected = !isMailboxTab && state.drawerFolder == DrawerFolder.SPAM,
                        onClick = { switchInDrawer { viewModel.selectDrawerFolder(DrawerFolder.SPAM) } },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                    NavigationDrawerItem(
                        label = { Text("垃圾箱") },
                        icon = { Icon(Icons.Outlined.Delete, contentDescription = null) },
                        badge = { if (state.trashBadgeCount > 0) Text("${state.trashBadgeCount}", style = MaterialTheme.typography.labelMedium) },
                        selected = !isMailboxTab && state.drawerFolder == DrawerFolder.TRASH,
                        onClick = { switchInDrawer { viewModel.selectDrawerFolder(DrawerFolder.TRASH) } },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )

                    if (isAdmin) {
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "邮箱管理",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                        )

                        val adminTiles = listOf(
                            DrawerGridTileData(
                                label = "创建邮箱",
                                badge = null,
                                selected = false,
                                onClick = { openFromDrawer { onOpenCreateDialog() } }
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
                            },
                            DrawerGridTileData(
                                label = "邮箱列表",
                                badge = (state.adminStatistics?.addressCount ?: state.addressesTotal).takeIf { it > 0 }?.toString(),
                                selected = isMailboxTab,
                                onClick = { switchInDrawer { viewModel.selectTab(MainTab.MAILBOXES) } }
                            ) {
                                Icon(Icons.Outlined.AlternateEmail, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
                            },
                            DrawerGridTileData(
                                label = "未知邮件",
                                badge = state.unknownMailsTotal.takeIf { it > 0 }?.toString(),
                                selected = !isMailboxTab && state.drawerFolder == DrawerFolder.UNKNOWN_MAILS,
                                onClick = { openUnknownFromDrawer { viewModel.selectDrawerFolder(DrawerFolder.UNKNOWN_MAILS) } }
                            ) {
                                Icon(Icons.Outlined.HelpOutline, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
                            },
                            DrawerGridTileData(
                                label = "发信余额",
                                badge = state.senderBalances.size.takeIf { it > 0 }?.toString(),
                                selected = false,
                                onClick = { openFromDrawer { viewModel.openSenderBalances() } }
                            ) {
                                Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
                            },
                            DrawerGridTileData(
                                label = "数据预览",
                                badge = null,
                                selected = false,
                                onClick = { openFromDrawer { viewModel.openAdminCenter() } }
                            ) {
                                Icon(Icons.Outlined.BarChart, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
                            },
                            DrawerGridTileData(
                                label = "用户管理",
                                badge = state.adminUsersTotal.takeIf { it > 0 }?.toString(),
                                selected = false,
                                onClick = { openFromDrawer { viewModel.openAdminUsers() } }
                            ) {
                                Icon(Icons.Outlined.ManageAccounts, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
                            },
                            DrawerGridTileData(
                                label = "管理设置",
                                badge = null,
                                selected = false,
                                onClick = { openFromDrawer { viewModel.openAdminSystemSettings() } }
                            ) {
                                Icon(Icons.Outlined.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
                            }
                        )
                        val tileColumns = when {
                            adminTiles.size % 3 == 0 -> 3
                            adminTiles.size % 2 == 0 -> 2
                            else -> 3
                        }
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            adminTiles.chunked(tileColumns).forEach { rowTiles ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    rowTiles.forEach { tile ->
                                        DrawerGridTile(tile = tile, modifier = Modifier.weight(1f))
                                    }
                                    repeat(tileColumns - rowTiles.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(8.dp))

                    NavigationDrawerItem(
                        label = { Text("滑动分界线") },
                        icon = { DrawerSwipeLineIcon() },
                        selected = false,
                        onClick = { openFromDrawer { onOpenSwipeLinePage() } },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )

                    NavigationDrawerItem(
                        label = { Text("侧边栏展开方式") },
                        icon = { DrawerModeIcon(modeKey = state.drawerMode) },
                        selected = false,
                        onClick = { openFromDrawer { onOpenDrawerStylePage() } },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )

                    NavigationDrawerItem(
                        label = { Text("设置") },
                        icon = { Icon(Icons.Outlined.Settings, contentDescription = null) },
                        selected = false,
                        onClick = { openFromDrawer { viewModel.openSettings() } },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        }
    ) {
        SwipeZoneFeedbackLayer(zoneActive = zoneActive, linePercent = state.swipeLinePercent, drawerState = drawerState) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                if (state.isSelectionMode) {
                    val hasUnreadSelected = state.filteredMails.any { it.id in state.selectedMailIds && it.isUnread }
                    val isTrash = state.drawerFolder == DrawerFolder.TRASH
                    val isSpam = state.drawerFolder == DrawerFolder.SPAM
                    val isUnknown = state.drawerFolder == DrawerFolder.UNKNOWN_MAILS
                    val selectionMenuContent: (@Composable (dismiss: () -> Unit) -> Unit)? = if (isUnknown) null else { dismiss ->
                        MailStateMenuItems(
                            isTrash = isTrash, isSpam = isSpam, dismiss = dismiss,
                            onRestore = { viewModel.batchRestoreSelected() },
                            onMoveToSpam = { viewModel.batchMoveSelectedToSpam() },
                            onPermDelete = onRequestBatchPermDelete
                        )
                    }
                    SelectionTopBar(
                        selectedCount = state.selectedMailIds.size,
                        canToggleRead = canToggleRead,
                        hasUnreadSelected = hasUnreadSelected,
                        onClearSelection = { viewModel.clearSelection() },
                        onDeleteSelected = { if (isTrash || isSpam) onRequestBatchPermDelete() else viewModel.batchDeleteSelected() },
                        onToggleReadSelected = { viewModel.batchMarkReadSelected(markUnread = !hasUnreadSelected) },
                        deleteContentDescription = if (isTrash || isSpam) "彻底删除选中邮件" else if (isUnknown) "删除选中邮件" else "移入垃圾箱",
                        menuContent = selectionMenuContent
                    )
                } else {
                    GmailSearchTopBar(
                        query = if (isMailboxTab) state.addressSearchQuery else state.mailSearchQuery,
                        placeholder = when {
                            isMailboxTab -> "按地址关键字搜索邮箱"
                            state.drawerFolder == DrawerFolder.SPAM -> "搜索垃圾邮件"
                            state.drawerFolder == DrawerFolder.TRASH -> "搜索垃圾箱"
                            inSingleMailboxView -> "在 ${state.activeMailboxFilter} 中搜索"
                            state.drawerFolder == DrawerFolder.STARRED -> "搜索星标邮件"
                            state.drawerFolder == DrawerFolder.SENT -> "搜索已发邮件"
                            state.drawerFolder == DrawerFolder.UNKNOWN_MAILS -> "搜索未知邮件"
                            else -> "在邮件中搜索"
                        },
                        avatarLabel = avatarLabel,
                        showBackButton = inSingleMailboxView,
                        onMenuOrBackClick = {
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
                        onAvatarClick = onOpenAccountPanel
                    )
                }
            },
            bottomBar = {
                if (isAdmin && !inSingleMailboxView && !state.isSelectionMode) {
                    JmailCompactBottomBar(
                        isAllMails = state.currentTab == MainTab.ALL_MAILS,
                        unreadCount = state.unreadCount,
                        onSelectAllMails = { viewModel.selectTab(MainTab.ALL_MAILS) },
                        onSelectMailboxes = { viewModel.selectTab(MainTab.MAILBOXES) }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when {
                    isMailboxTab -> {
                        MailboxListPane(
                            state = state,
                            onRefresh = { viewModel.refreshAddresses(isPullRefresh = true) },
                            onLoadMore = { viewModel.loadMoreAddresses() },
                            onOpenMailbox = { addr -> viewModel.openMailbox(addr) },
                            onCopyAddress = { addr ->
                                copyToClipboard(context, "Jmail Address", addr)
                                viewModel.showMessage("已复制：$addr")
                            },
                            onViewCredential = { item -> viewModel.loadAddressCredential(item) },
                            onConfigSender = { item -> viewModel.openSenderConfig(item.name) },
                            onClearInbox = onRequestClearInbox,
                            onClearSentItems = onRequestClearSent,
                            onDeleteMailbox = onRequestDeleteMailbox,
                            drawerState = drawerState,
                            zoneActive = zoneActive
                        )
                    }
                    state.drawerFolder == DrawerFolder.SENT -> {
                        SendboxListPane(
                            state = state,
                            onRefresh = { viewModel.refreshSendbox(isPullRefresh = true) },
                            onLoadMore = { viewModel.loadMoreSendbox() },
                            onSelectSentMail = { viewModel.selectSentMail(it) },
                            drawerState = drawerState,
                            zoneActive = zoneActive
                        )
                    }
                    else -> {
                        MailListPane(
                            state = state,
                            listState = mailListState,
                            isAdmin = isAdmin,
                            onRefresh = {
                                when (state.drawerFolder) {
                                    DrawerFolder.UNKNOWN_MAILS -> viewModel.refreshUnknownMails(isPullRefresh = true)
                                    DrawerFolder.TRASH, DrawerFolder.SPAM -> {
                                        viewModel.refreshStateFolder(state.drawerFolder, isPullRefresh = true)
                                        viewModel.refreshFolderCounts()
                                    }
                                    else -> {
                                        viewModel.refreshMails(isPullRefresh = true)
                                        viewModel.refreshFolderCounts()
                                    }
                                }
                            },
                            onLoadMore = { viewModel.loadMoreMails() },
                            onSelectMail = { mail ->
                                if (state.isSelectionMode) {
                                    viewModel.toggleMailSelection(mail.id)
                                } else {
                                    viewModel.selectMail(mail)
                                }
                            },
                            onLongClickMail = { mail -> viewModel.toggleMailSelection(mail.id) },
                            onAvatarClickMail = { mail -> viewModel.toggleMailSelection(mail.id) },
                            onStarClick = { mail -> viewModel.toggleStar(mail.id) },
                            onSwipeDelete = { mail ->
                                if (state.drawerFolder == DrawerFolder.TRASH || state.drawerFolder == DrawerFolder.SPAM) onRequestPermDeleteMail(mail)
                                else viewModel.swipeDeleteMail(mail)
                            },
                            drawerState = drawerState,
                            zoneActive = zoneActive,
                            onMoveToSpam = { viewModel.moveMailToSpam(it) },
                            onRestoreMail = { viewModel.restoreMail(it) },
                            onRequestPermDelete = onRequestPermDeleteMail,
                            onRequestEmptyTrash = onRequestEmptyTrash,
                            onToggleSelectAll = { viewModel.toggleSelectAllFiltered() },
                            onToggleFilterBar = { viewModel.toggleFilterBar() },
                            onQuickFilterChange = { viewModel.setQuickFilter(it) },
                            onSelectMailboxFilter = { addr -> viewModel.selectMailboxFilterFromChip(addr) },
                            swipeResetSignal = swipeResetSignal
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .animateContentSize(animationSpec = tween(180))
                ) {
                    if (!state.isSelectionMode) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp, end = 16.dp, bottom = 18.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            if (isMailboxTab) {
                                ExtendedFloatingActionButton(
                                    onClick = onOpenCreateDialog,
                                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                                    text = { Text("新建邮箱") },
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    shape = RoundedCornerShape(16.dp)
                                )
                            } else {
                                ExtendedFloatingActionButton(
                                    onClick = { viewModel.openCompose() },
                                    expanded = fabExpanded,
                                    icon = { Icon(Icons.Default.Edit, contentDescription = "写邮件") },
                                    text = { Text("写邮件") },
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    shape = RoundedCornerShape(16.dp)
                                )
                            }
                        }
                    }
                    JmailSnackbarHost(hostState = snackbarHostState)
                }
            }
        }
        }
    }
}

// T1 区域反馈层(修改 19.3):闸门认领期间在内容区全高绘制左条淡亮——顶栏(普通态搜索栏/多选态计数栏)、
// 全选行与列表一整片贯穿,宽度为分界线百分比,青蓝平匀淡亮标出触控区范围、临近分界线羽化淡出、不带亮边线;仅绘制、无手势修饰,不拦截触摸。
@Composable
private fun SwipeZoneFeedbackLayer(zoneActive: MutableState<Boolean>, linePercent: Int, drawerState: FollowDrawerState, content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        content()
        val fade by animateFloatAsState(if (zoneActive.value) 1f else 0f, tween(300))
        val a = if (zoneActive.value) 1f else fade
        if (zoneActive.value || fade > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        val stripW = size.width * linePercent / 100f
                        val cap = 56.dp.toPx()
                        val off = drawerState.offset
                        val bulge = if (off > 0f) cap * (1f - 1f / (0.55f * off / cap + 1f)) * a else 0f
                        val edge = stripW + bulge
                        if (edge <= 0f) return@drawWithContent
                        drawPath(
                            path = Path().apply {
                                moveTo(0f, 0f)
                                lineTo(stripW, 0f)
                                if (bulge > 0f) cubicTo(edge, size.height * 0.3f, edge, size.height * 0.7f, stripW, size.height) else lineTo(stripW, size.height)
                                lineTo(0f, size.height)
                                close()
                            },
                            brush = Brush.horizontalGradient(
                                colorStops = arrayOf(0f to Color(0f, 190f / 255f, 1f, 0.16f * a), 0.85f * stripW / edge to Color(0f, 190f / 255f, 1f, 0.16f * a), 1f to Color(0f, 190f / 255f, 1f, 0f)),
                                startX = 0f,
                                endX = edge
                            )
                        )
                    }
            )
        }
    }
}

// 滑动分区闸门(各列表唯一判定点,挂 LazyColumn,Initial pass 先于行手势):
// 起手落点在分界线左侧且右向横滑过系统阈值 -> 认领并截断本手势(行不再收到滑动),之后每笔位移直接喂
// 自研抽屉宿主(FollowDrawerState.dispatchDrag)跟手呼出,松手按速度 settle 定去留,反向拖回跟随收回;
// 多选模式 blockOnly 时只截断不驱动(防误呼抽屉);
// 右区起手/纵滑/左滑/点击/长按一律不干预,行滑动与列表滚动保持现行仲裁;
// 认领期间(含 blockOnly)置位共享 zoneActive,由内容层 SwipeZoneFeedbackLayer 全高绘制 T1 区域反馈(顶栏到列表底整片淡亮),手势结束即灭。
@Composable
private fun Modifier.swipeDrawerZone(linePercent: Int, blockOnly: Boolean, drawerState: FollowDrawerState, zoneActive: MutableState<Boolean>): Modifier {
    val scope = rememberCoroutineScope()
    var settleJob by remember { mutableStateOf<Job?>(null) }
    return pointerInput(linePercent, blockOnly, drawerState) {
        awaitPointerEventScope {
            while (true) {
                val down = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.changedToDown() } ?: continue
                if (down.position.x >= size.width * linePercent / 100f) continue
                val pid = down.id
                var dx = 0f
                var dy = 0f
                var fired = false
                var done = false
                val tracker = VelocityTracker()
                tracker.addPosition(down.uptimeMillis, down.position)
                try {
                    while (!done) {
                        val ch = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == pid } ?: break
                        tracker.addPosition(ch.uptimeMillis, ch.position)
                        if (fired) {
                            if (!blockOnly) drawerState.dispatchDrag(ch.positionChange().x)
                            ch.consume()
                        } else {
                            val d = ch.positionChange()
                            dx += d.x
                            dy += d.y
                            val adx = abs(dx)
                            val ady = abs(dy)
                            if (adx > viewConfiguration.touchSlop || ady > viewConfiguration.touchSlop) {
                                if (dx > 0 && adx > ady) {
                                    fired = true
                                    zoneActive.value = true
                                    if (!blockOnly) {
                                        settleJob?.cancel()
                                        drawerState.dispatchDrag(dx - viewConfiguration.touchSlop)
                                    }
                                    ch.consume()
                                } else break
                            }
                        }
                        if (!ch.pressed) done = true
                    }
                    if (fired && !blockOnly) {
                        val velocityX = tracker.calculateVelocity().x
                        settleJob = scope.launch { drawerState.settleDrag(velocityX) }
                    }
                } finally {
                    zoneActive.value = false
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MailListPane(
    state: JmailUiState,
    listState: LazyListState,
    isAdmin: Boolean,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onSelectMail: (asia.jpedu.mail.data.model.ParsedMail) -> Unit,
    onLongClickMail: (asia.jpedu.mail.data.model.ParsedMail) -> Unit,
    onAvatarClickMail: (asia.jpedu.mail.data.model.ParsedMail) -> Unit,
    onStarClick: (asia.jpedu.mail.data.model.ParsedMail) -> Unit,
    onSwipeDelete: (asia.jpedu.mail.data.model.ParsedMail) -> Unit,
    onMoveToSpam: (ParsedMail) -> Unit,
    onRestoreMail: (ParsedMail) -> Unit,
    onRequestPermDelete: (ParsedMail) -> Unit,
    onRequestEmptyTrash: () -> Unit,
    onToggleSelectAll: () -> Unit,
    onToggleFilterBar: () -> Unit,
    onQuickFilterChange: (MailQuickFilter) -> Unit,
    onSelectMailboxFilter: (String?) -> Unit,
    drawerState: FollowDrawerState,
    zoneActive: MutableState<Boolean>,
    swipeResetSignal: Int = 0
) {
    val isUnknownFolder = state.drawerFolder == DrawerFolder.UNKNOWN_MAILS
    val isTrashFolder = state.drawerFolder == DrawerFolder.TRASH
    val isSpamFolder = state.drawerFolder == DrawerFolder.SPAM
    val fs = when (state.drawerFolder) {
        DrawerFolder.UNKNOWN_MAILS -> MailFolderState(state.unknownMails, state.unknownMailsTotal, state.unknownMailsLoading, state.unknownMailsRefreshing, state.unknownMailsLoadingMore, state.unknownMailsHasMore, state.unknownMailsError)
        DrawerFolder.TRASH -> state.trashState
        DrawerFolder.SPAM -> state.spamState
        else -> MailFolderState(state.mails, state.mailsTotal, state.mailsLoading, state.mailsRefreshing, state.mailsLoadingMore, state.mailsHasMore, state.mailError)
    }
    val isRefreshing = fs.refreshing
    val isLoading = fs.loading
    val isLoadingMore = fs.loadingMore
    val hasMore = fs.hasMore
    val errMsg = fs.error
    val rawListEmpty = fs.mails.isEmpty()
    val totalCount = fs.total

    val mails = state.filteredMails
    val allSelected = mails.isNotEmpty() && mails.all { it.id in state.selectedMailIds }
    var mailboxFilterMenuExpanded by remember { mutableStateOf(false) }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (state.isSelectionMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = allSelected,
                        onCheckedChange = { onToggleSelectAll() }
                    )
                    Text(
                        text = if (allSelected) "取消全选" else "全选当前列表 (${mails.size})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.clickable { onToggleSelectAll() }
                    )
                }
            } else if (state.showFilterBar) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isAdmin && !isUnknownFolder && state.addresses.isNotEmpty()) {
                        Box {
                            val label = state.activeMailboxFilter?.substringBefore("@")?.let { "邮箱: $it" } ?: "收件邮箱"
                            GmailCompactFilterChip(
                                label = label,
                                selected = state.activeMailboxFilter != null,
                                showDropdownArrow = true,
                                onClick = { mailboxFilterMenuExpanded = true }
                            )
                            JmailDropdownMenu(
                                expanded = mailboxFilterMenuExpanded,
                                onDismissRequest = { mailboxFilterMenuExpanded = false }
                            ) {
                                JmailDropdownMenuItem(
                                    text = "全部邮箱",
                                    selected = state.activeMailboxFilter == null,
                                    onClick = {
                                        mailboxFilterMenuExpanded = false
                                        onSelectMailboxFilter(null)
                                    }
                                )
                                state.addresses.forEach { addr ->
                                    JmailMenuDivider()
                                    JmailDropdownMenuItem(
                                        text = "${addr.name} (${addr.mailCount})",
                                        selected = addr.name == state.activeMailboxFilter,
                                        onClick = {
                                            mailboxFilterMenuExpanded = false
                                            onSelectMailboxFilter(addr.name)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    GmailCompactFilterChip(
                        label = "全部",
                        selected = state.quickFilter == MailQuickFilter.ALL,
                        onClick = { onQuickFilterChange(MailQuickFilter.ALL) }
                    )
                    GmailCompactFilterChip(
                        label = "仅未读",
                        selected = state.quickFilter == MailQuickFilter.UNREAD,
                        onClick = { onQuickFilterChange(MailQuickFilter.UNREAD) }
                    )
                    GmailCompactFilterChip(
                        label = "含附件",
                        selected = state.quickFilter == MailQuickFilter.HAS_ATTACHMENT,
                        onClick = { onQuickFilterChange(MailQuickFilter.HAS_ATTACHMENT) }
                    )
                }
            }

            when {
                isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                !errMsg.isNullOrBlank() && rawListEmpty -> {
                    ErrorEmptyState(message = errMsg, onRetry = onRefresh)
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(bottom = 88.dp, top = 0.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .swipeDrawerZone(state.swipeLinePercent, state.isSelectionMode, drawerState, zoneActive)
                    ) {
                        item(key = "section_header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val headerTitle = when (state.drawerFolder) {
                                    DrawerFolder.STARRED -> "星标邮件 · ${mails.size} 封"
                                    DrawerFolder.SPAM -> "垃圾邮件 · 共 $totalCount 封"
                                    DrawerFolder.TRASH -> "垃圾箱 · 共 $totalCount 封"
                                    DrawerFolder.UNKNOWN_MAILS -> "未知邮件 · 共 $totalCount 封"
                                    else -> "收件箱 · 共 $totalCount 封"
                                }
                                Text(
                                    text = headerTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isTrashFolder && state.trashState.mails.isNotEmpty() && !state.isSelectionMode) {
                                    Text(
                                        text = if (state.emptyingTrash) "清空中..." else "清空垃圾箱",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (state.emptyingTrash) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable(enabled = !state.emptyingTrash) { onRequestEmptyTrash() }
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                if (!state.isSelectionMode) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onToggleFilterBar() }
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.FilterList,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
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

                        if (mails.isEmpty()) {
                            item(key = "empty_mails") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp, vertical = 48.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = when {
                                            state.drawerFolder == DrawerFolder.STARRED -> "暂无星标邮件，点击卡片右侧星标即可收藏"
                                            state.drawerFolder == DrawerFolder.SPAM -> "暂无垃圾邮件"
                                            state.drawerFolder == DrawerFolder.TRASH -> "垃圾箱为空"
                                            state.drawerFolder == DrawerFolder.UNKNOWN_MAILS -> "暂无未知收件人邮件"
                                            state.mailSearchQuery.isNotBlank() || state.quickFilter != MailQuickFilter.ALL ->
                                                "当前已加载页中未找到匹配邮件"
                                            else -> "暂无邮件"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (hasMore && (state.mailSearchQuery.isNotBlank() || state.quickFilter != MailQuickFilter.ALL)) {
                                        OutlinedButton(
                                            onClick = onLoadMore,
                                            enabled = !isLoadingMore
                                        ) {
                                            if (isLoadingMore) {
                                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                                Spacer(modifier = Modifier.width(8.dp))
                                            }
                                            Text("从服务器加载更多以继续查找")
                                        }
                                    }
                                }
                            }
                        } else {
                            items(mails, key = { it.id }) { mail ->
                                val rowMenuContent: (@Composable (dismiss: () -> Unit) -> Unit)? = if (isUnknownFolder) null else { dismiss ->
                                    MailStateMenuItems(
                                        isTrash = isTrashFolder, isSpam = isSpamFolder, dismiss = dismiss,
                                        onRestore = { onRestoreMail(mail) },
                                        onMoveToSpam = { onMoveToSpam(mail) },
                                        onMoveToTrash = { onSwipeDelete(mail) },
                                        onPermDelete = { onRequestPermDelete(mail) }
                                    )
                                }
                                SwipeableMailListRow(
                                    mail = mail,
                                    showRecipientBadge = false,
                                    isStarred = mail.id in state.starredIds,
                                    isSelected = mail.id in state.selectedMailIds,
                                    isSelectionMode = state.isSelectionMode,
                                    onClick = { onSelectMail(mail) },
                                    onLongClick = { onLongClickMail(mail) },
                                    onAvatarClick = { onAvatarClickMail(mail) },
                                    onStarClick = { onStarClick(mail) },
                                    onSwipeDelete = { onSwipeDelete(mail) },
                                    menuContent = rowMenuContent,
                                    slideOutOnDelete = !isTrashFolder && !isSpamFolder,
                                    resetSignal = swipeResetSignal,
                                    modifier = Modifier.animateItem()
                                )
                            }
                        }

                        if (hasMore && mails.isNotEmpty()) {
                            item(key = "load_more_mails") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isLoadingMore) {
                                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                                    } else {
                                        TextButton(onClick = onLoadMore) {
                                            Text(
                                                if (state.mailSearchQuery.isNotBlank()) "加载更多以继续查找"
                                                else "加载更多邮件"
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SendboxListPane(
    state: JmailUiState,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onSelectSentMail: (SentMailItem) -> Unit,
    drawerState: FollowDrawerState,
    zoneActive: MutableState<Boolean>
) {
    val items = state.filteredSendboxMails
    PullToRefreshBox(
        isRefreshing = state.sendboxRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            state.sendboxLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            !state.sendboxError.isNullOrBlank() && state.sendboxMails.isEmpty() -> {
                ErrorEmptyState(message = state.sendboxError, onRetry = onRefresh)
            }
            items.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (state.mailSearchQuery.isNotBlank()) "未找到匹配的已发邮件" else "服务端暂无已发邮件记录",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 88.dp, top = 4.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .swipeDrawerZone(state.swipeLinePercent, false, drawerState, zoneActive)
                ) {
                    item(key = "sent_header") {
                        Text(
                            text = "已发送（服务端）· 共 ${state.sendboxTotal} 封",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                    items(items, key = { it.id }) { item ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectSentMail(item) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                SenderAvatar(label = item.toAddress.ifBlank { item.fromAddress }, size = 40.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "发至：${item.toAddress.ifBlank { "(未知收件人)" }}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = item.dateDisplay,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.subject,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.snippet.ifBlank { "(无正文内容)" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (item.fromAddress.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "发件邮箱：${item.fromAddress}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (state.sendboxHasMore) {
                        item(key = "load_more_sendbox") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (state.sendboxLoadingMore) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                                } else {
                                    TextButton(onClick = onLoadMore) {
                                        Text("加载更多已发邮件")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SentMailDetailScreen(
    item: SentMailItem,
    onBack: () -> Unit,
    onDelete: () -> Unit
) {
    var showRaw by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("删除发件记录？") },
            text = { Text("删除后将从服务端发件箱移除，无法恢复。") },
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
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                title = { Text("已发邮件", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = { showRaw = !showRaw }) {
                        Icon(Icons.Default.Code, contentDescription = "查看原始数据")
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "删除发件记录")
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
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = item.subject,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("发件人：${if (item.fromName.isNotBlank()) "${item.fromName} <${item.fromAddress}>" else item.fromAddress}", style = MaterialTheme.typography.bodySmall)
                    Text("收件人：${if (item.toName.isNotBlank()) "${item.toName} <${item.toAddress}>" else item.toAddress}", style = MaterialTheme.typography.bodySmall)
                    Text("时间：${item.fullDateDisplay.ifBlank { item.createdAtRaw }}", style = MaterialTheme.typography.bodySmall)
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            when {
                showRaw -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = item.rawContent.ifBlank { "(无原始数据)" },
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                item.isHtml && item.body.isNotBlank() -> {
                    val htmlDoc = remember(item.id, item.body) {
                        "<!DOCTYPE html><html><head><meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\" /><style>html,body,*{scrollbar-width:none;-ms-overflow-style:none;}::-webkit-scrollbar{display:none;width:0;height:0;}body{font-family:sans-serif;font-size:15px;line-height:1.55;color:#202124;margin:0;padding:4px 0;word-break:break-word;}</style></head><body>${item.body}</body></html>"
                    }
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                isVerticalScrollBarEnabled = false
                                isHorizontalScrollBarEnabled = false
                                settings.javaScriptEnabled = false
                                settings.allowFileAccess = false
                                settings.allowContentAccess = false
                                settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                            }
                        },
                        update = { it.loadDataWithBaseURL(null, htmlDoc, "text/html", "utf-8", null) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                else -> {
                    Text(
                        text = item.body.ifBlank { "(无正文内容)" },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreen(
    state: JmailUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onUpdatePreferences: (AppPreferences) -> Unit,
    onClearAttachmentCache: () -> Unit
) {
    val prefs = state.appPreferences
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                title = { Text("设置") },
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card 1: Display & Reading preferences
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("外观与阅读", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("主题模式", style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = prefs.themeMode == ThemeMode.SYSTEM,
                                onClick = { onUpdatePreferences(prefs.copy(themeMode = ThemeMode.SYSTEM)) },
                                label = { Text("跟随系统") }
                            )
                            FilterChip(
                                selected = prefs.themeMode == ThemeMode.LIGHT,
                                onClick = { onUpdatePreferences(prefs.copy(themeMode = ThemeMode.LIGHT)) },
                                label = { Text("浅色") }
                            )
                            FilterChip(
                                selected = prefs.themeMode == ThemeMode.DARK,
                                onClick = { onUpdatePreferences(prefs.copy(themeMode = ThemeMode.DARK)) },
                                label = { Text("深色") }
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("邮件详情默认视图", style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = prefs.defaultMailView == DefaultMailView.HTML,
                                onClick = { onUpdatePreferences(prefs.copy(defaultMailView = DefaultMailView.HTML)) },
                                label = { Text("网页视图 (HTML)") }
                            )
                            FilterChip(
                                selected = prefs.defaultMailView == DefaultMailView.TEXT,
                                onClick = { onUpdatePreferences(prefs.copy(defaultMailView = DefaultMailView.TEXT)) },
                                label = { Text("纯文本") }
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("单页拉取条数", style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(10, 20, 30, 50).forEach { size ->
                                FilterChip(
                                    selected = prefs.pageSize == size,
                                    onClick = { onUpdatePreferences(prefs.copy(pageSize = size)) },
                                    label = { Text("$size 条") }
                                )
                            }
                        }
                    }
                }
            }

            // Card 2: Cache management
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onClearAttachmentCache)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CleaningServices, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("清理附件缓存", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text(
                            text = "清理打开或分享附件时写入本机的临时文件",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Card 3: Site announcement & server info
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("服务器与站点信息", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text("应用版本：Jmail v1.1.0 (com.jpedu.mail)", style = MaterialTheme.typography.bodySmall)
                    Text("接口地址：${state.session.baseUrl}", style = MaterialTheme.typography.bodySmall)
                    val domains = state.availableDomains.joinToString(", ")
                    Text("可用域名：$domains", style = MaterialTheme.typography.bodySmall)
                    val contact = state.openSettings?.adminContact?.takeIf { it.isNotBlank() }
                    if (contact != null) {
                        Text("管理员联系：$contact", style = MaterialTheme.typography.bodySmall)
                    }
                    val announcement = state.openSettings?.announcement?.takeIf { it.isNotBlank() }
                    if (announcement != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "站点公告：${announcement.replace(Regex("<[^>]+>"), "").trim()}",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatAccountHost(baseUrl: String): String =
    baseUrl.trim().removePrefix("https://").removePrefix("http://").trimEnd('/')

private fun accountPrimaryTitle(acc: SavedAccount): String =
    if (acc.authMode == AuthMode.ADMIN) {
        "管理员账号"
    } else {
        acc.currentAddress.substringBefore("@").ifBlank { acc.label.ifBlank { "单邮箱凭据" } }
    }

private fun accountSubtitleAddress(acc: SavedAccount): String =
    if (acc.authMode == AuthMode.ADMIN) {
        formatAccountHost(acc.baseUrl)
    } else {
        acc.currentAddress.ifBlank { formatAccountHost(acc.baseUrl) }
    }

private fun isCurrentAccount(acc: SavedAccount, state: JmailUiState): Boolean =
    acc.authMode == state.session.authMode &&
        acc.baseUrl == state.session.baseUrl &&
        acc.currentAddress == state.session.currentAddress

@Composable
private fun AddAccountCircleIcon() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun AccountPanelActionRow(
    label: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false,
    leading: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.width(40.dp), contentAlignment = Alignment.Center) {
            leading()
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            fontSize = 15.sp,
            color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun AccountIdentityColumn(
    name: String,
    email: String,
    isAdmin: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = name,
            fontSize = 20.sp,
            lineHeight = 25.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = email,
            fontSize = 13.5.sp,
            lineHeight = 18.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(7.dp))
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
            Text(
                text = if (isAdmin) "Admin" else "JWT",
                fontSize = 11.5.sp,
                lineHeight = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
            )
        }
    }
}

@Composable
private fun AccountSubPage(
    title: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clickable(remember { MutableInteractionSource() }, null) {}
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "返回",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            content()
        }
    }
}

@Composable
private fun AccountPanelDialog(
    state: JmailUiState,
    avatarLabel: String,
    initialAccountsExpanded: Boolean,
    onAccountsExpandedChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    onSwitchAccount: (SavedAccount) -> Unit,
    onAddAccount: () -> Unit,
    onOpenManageAccounts: () -> Unit,
    onOpenAccountSettings: () -> Unit,
    onRefreshStats: () -> Unit,
    onRequestSendAccess: () -> Unit
) {
    val isAdmin = state.session.authMode == AuthMode.ADMIN
    val otherAccounts = state.savedAccounts.filterNot { isCurrentAccount(it, state) }
    var accountsExpanded by remember { mutableStateOf(initialAccountsExpanded) }
    val toggleExp = { val n = !accountsExpanded; accountsExpanded = n; onAccountsExpandedChange(n) }
    val heroName = if (isAdmin) "管理员账号" else state.session.currentAddress.substringBefore("@").ifBlank { "单邮箱凭据" }
    val heroEmail = if (isAdmin) formatAccountHost(state.session.baseUrl) else state.session.currentAddress.ifBlank { formatAccountHost(state.session.baseUrl) }
    val gapColor = MaterialTheme.colorScheme.background
    val arrowRotation by animateFloatAsState(
        targetValue = if (accountsExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "accountsArrowRotation"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gapColor)
            .clickable(remember { MutableInteractionSource() }, null) {}
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 20.dp)
        ) {
            // Single panel close button outside above Card 1 (1:1 Gmail layout)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 14.dp)
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.CenterEnd).size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "关闭",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Card 1: Current account hero + expandable saved accounts + action rows
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 100.dp)
                            .clickable(onClick = toggleExp)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(66.dp)) {
                            SenderAvatar(label = avatarLabel, size = 66.dp, showRing = true)
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        AccountIdentityColumn(heroName, heroEmail, isAdmin, Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .width(26.dp)
                                .height(36.dp)
                                .clip(CircleShape)
                                .clickable(onClick = toggleExp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.ExpandMore,
                                    contentDescription = if (accountsExpanded) "收起账号列表" else "展开账号列表",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .graphicsLayer { rotationZ = arrowRotation }
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = accountsExpanded,
                        enter = expandVertically(animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)) + fadeIn(animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)),
                        exit = shrinkVertically(animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)) + fadeOut(animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing))
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            otherAccounts.forEach { acc ->
                                HorizontalDivider(thickness = 2.dp, color = gapColor)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 56.dp)
                                        .clickable { onSwitchAccount(acc) }
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(modifier = Modifier.width(40.dp), contentAlignment = Alignment.Center) {
                                        SenderAvatar(label = acc.label, size = 38.dp)
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = accountPrimaryTitle(acc),
                                            fontSize = 14.5.sp,
                                            lineHeight = 19.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = accountSubtitleAddress(acc),
                                            fontSize = 12.5.sp,
                                            lineHeight = 16.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(thickness = 2.dp, color = gapColor)
                            AccountPanelActionRow(label = "添加账号", onClick = onAddAccount) {
                                AddAccountCircleIcon()
                            }

                            HorizontalDivider(thickness = 2.dp, color = gapColor)
                            AccountPanelActionRow(label = "管理账号", onClick = onOpenManageAccounts) {
                                Icon(
                                    imageVector = Icons.Default.ManageAccounts,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(thickness = 2.dp, color = gapColor)
                    AccountPanelActionRow(
                        label = if (isAdmin) "管理当前账号" else "管理当前邮箱",
                        onClick = onOpenAccountSettings
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Card 3: Real server statistics (Admin) or send balance (JWT)
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isAdmin) {
                        val stats = state.adminStatistics
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "全站实时统计",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = onRefreshStats, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "刷新统计",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        AdminStatsGrid(
                            stats = stats,
                            fallbackAddressCount = state.addressesTotal,
                            fallbackMailCount = state.mailsTotal
                        )
                    } else {
                        val bal = state.sendBalance
                        Text(
                            text = if (bal != null) "当前邮箱发信余额：$bal" else "发信余额：未获取",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (bal != null && bal <= 0) {
                            OutlinedButton(
                                onClick = onRequestSendAccess,
                                enabled = !state.requestingSendAccess,
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Text(if (state.requestingSendAccess) "申请中..." else "申请发信权限")
                            }
                        }
                        Text(
                            text = "本机星标 ${state.starredIds.size} 封 · 已收邮件 ${state.mailsTotal} 封",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ManageAccountsScreen(
    state: JmailUiState,
    onBack: () -> Unit,
    onAddAccount: () -> Unit,
    onRemoveAccount: (SavedAccount, Boolean) -> Unit
) {
    var pendingRemove by remember { mutableStateOf<SavedAccount?>(null) }
    val gapColor = MaterialTheme.colorScheme.background
    val sortedAccounts = remember(state.savedAccounts, state.session) {
        state.savedAccounts.sortedByDescending { isCurrentAccount(it, state) }
    }

    pendingRemove?.let { target ->
        val removingCurrent = isCurrentAccount(target, state)
        val displayTitle = "${accountPrimaryTitle(target)}（${accountSubtitleAddress(target)}）"
        AlertDialog(
            onDismissRequest = { pendingRemove = null },
            title = { Text("移除已保存账号？") },
            text = {
                Text(
                    if (removingCurrent) {
                        "「$displayTitle」是当前正在使用的账号。移除后将退出当前登录并返回登录页，下次使用需重新登录（不会删除服务器数据）。"
                    } else {
                        "将从本机移除「$displayTitle」。移除后该账号需重新登录才能使用（不会删除服务器数据）。"
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingRemove = null
                    onRemoveAccount(target, removingCurrent)
                }) {
                    Text("移除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRemove = null }) { Text("取消") }
            }
        )
    }

    AccountSubPage(title = "管理账号", onBack = onBack) {

            Text(
                text = "本机已保存账号 (${sortedAccounts.size})",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
            )

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (sortedAccounts.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "本机暂无已保存账号",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        sortedAccounts.forEachIndexed { index, acc ->
                            if (index > 0) HorizontalDivider(thickness = 2.dp, color = gapColor)
                            val current = isCurrentAccount(acc, state)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 64.dp)
                                    .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SenderAvatar(label = acc.label, size = 40.dp, showRing = current)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = accountPrimaryTitle(acc),
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (current) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    text = "当前",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = "${accountSubtitleAddress(acc)} · ${if (acc.authMode == AuthMode.ADMIN) "Admin" else "JWT"}",
                                        fontSize = 12.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                TextButton(onClick = { pendingRemove = acc }) {
                                    Text("移除", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
            ) {
                AccountPanelActionRow(label = "添加账号", onClick = onAddAccount) {
                    AddAccountCircleIcon()
                }
            }
    }
}

@Composable
private fun AccountSettingsScreen(
    state: JmailUiState,
    avatarLabel: String,
    onBack: () -> Unit,
    onToggleNotif: (Boolean) -> Unit,
    onLogout: () -> Unit,
    onDeleteCurrentAddress: () -> Unit
) {
    val ctx = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val notifOn = state.currentAccountNotifEnabled
    var notifOk by remember { mutableStateOf(MailNotificationDispatcher.hasNotificationPermission(ctx)) }
    DisposableEffect(owner) {
        val o = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) notifOk = MailNotificationDispatcher.hasNotificationPermission(ctx) }
        owner.lifecycle.addObserver(o); onDispose { owner.lifecycle.removeObserver(o) }
    }
    val isAdmin = state.session.authMode == AuthMode.ADMIN
    val name = if (isAdmin) "管理员账号" else state.session.currentAddress.substringBefore("@").ifBlank { "单邮箱凭据" }
    val email = if (isAdmin) formatAccountHost(state.session.baseUrl) else state.session.currentAddress.ifBlank { formatAccountHost(state.session.baseUrl) }
    val gapColor = MaterialTheme.colorScheme.background

    AccountSubPage(title = if (isAdmin) "账号设置" else "邮箱设置", onBack = onBack) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 96.dp)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SenderAvatar(label = avatarLabel, size = 64.dp, showRing = true)
                Spacer(modifier = Modifier.width(16.dp))
                AccountIdentityColumn(name, email, isAdmin, Modifier.weight(1f))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Notifications, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text("新邮件通知", style = MaterialTheme.typography.bodyLarge)
                        Text("每 15 分钟自查", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(notifOn, onToggleNotif)
                }
                if (notifOn && !notifOk) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("系统通知权限未开启", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                        TextButton({ MailNotificationDispatcher.openSystemSettings(ctx) }) { Text("前往设置") }
                    }
                }
                HorizontalDivider(thickness = 2.dp, color = gapColor)
                AccountPanelActionRow(label = "退出当前登录", onClick = onLogout) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (!isAdmin && state.openSettings?.enableUserDeleteEmail == true) {
                    HorizontalDivider(thickness = 2.dp, color = gapColor)
                    AccountPanelActionRow(
                        label = "注销当前邮箱",
                        onClick = onDeleteCurrentAddress,
                        isDestructive = true
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteForever,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStatsGrid(
    stats: AdminStatisticsResponse?,
    fallbackAddressCount: Int,
    fallbackMailCount: Int
) {
    if (stats != null) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatPill("邮箱数", "${stats.addressCount}", modifier = Modifier.weight(1f))
                StatPill("用户数", "${stats.userCount}", modifier = Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatPill("收件数", "${stats.mailCount}", modifier = Modifier.weight(1f))
                StatPill("发件数", "${stats.sendMailCount}", modifier = Modifier.weight(1f))
            }
            if (stats.activeAddressCount7d != null || stats.activeAddressCount30d != null) {
                Text(
                    text = "近 7 天活跃邮箱：${stats.activeAddressCount7d ?: 0} · 近 30 天：${stats.activeAddressCount30d ?: 0}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        Text(
            text = "已管邮箱 $fallbackAddressCount 个 · 收件 $fallbackMailCount 封",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}


// 抽屉自绘线性图标两枚(material 图标库无同语义现成款):与本轮 Outlined 图标同语言——24dp 画布、1.8dp 圆头描边、色随行内容色。
// 滑动分界线:中央竖线 + 左右双向箭头(线左呼抽屉、线右行操作)。
@Composable
private fun DrawerSwipeLineIcon(modifier: Modifier = Modifier) {
    val color = LocalContentColor.current
    Canvas(modifier = modifier.size(24.dp)) {
        val sw = 1.8.dp.toPx()
        val cx = size.width / 2f
        val ay = size.height / 2f
        drawLine(color, Offset(cx, 3.dp.toPx()), Offset(cx, 21.dp.toPx()), sw, StrokeCap.Round)
        drawLine(color, Offset(4.dp.toPx(), ay), Offset(9.5.dp.toPx(), ay), sw, StrokeCap.Round)
        drawLine(color, Offset(9.5.dp.toPx(), ay), Offset(6.8.dp.toPx(), ay - 2.7.dp.toPx()), sw, StrokeCap.Round)
        drawLine(color, Offset(9.5.dp.toPx(), ay), Offset(6.8.dp.toPx(), ay + 2.7.dp.toPx()), sw, StrokeCap.Round)
        drawLine(color, Offset(14.5.dp.toPx(), ay), Offset(20.dp.toPx(), ay), sw, StrokeCap.Round)
        drawLine(color, Offset(14.5.dp.toPx(), ay), Offset(17.2.dp.toPx(), ay - 2.7.dp.toPx()), sw, StrokeCap.Round)
        drawLine(color, Offset(14.5.dp.toPx(), ay), Offset(17.2.dp.toPx(), ay + 2.7.dp.toPx()), sw, StrokeCap.Round)
    }
}

// 侧边栏展开方式行图标(随现行模式变,当前模式只由此图标表达、行内不写文字):
// 整页=全幅单卡带侧栏界线;覆盖=侧栏在前压住露边的页面;推动=侧栏与页面同高并排。
@Composable
private fun DrawerModeIcon(modeKey: String, modifier: Modifier = Modifier) {
    val color = LocalContentColor.current
    Canvas(modifier = modifier.size(24.dp)) {
        val sw = 1.8.dp.toPx()
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val r = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx())
        when (modeKey) {
            "full_page" -> {
                drawRoundRect(color, Offset(3.dp.toPx(), 4.dp.toPx()), Size(18.dp.toPx(), 16.dp.toPx()), r, style = stroke)
                drawLine(color, Offset(9.dp.toPx(), 4.dp.toPx()), Offset(9.dp.toPx(), 20.dp.toPx()), sw, StrokeCap.Round)
            }
            "push" -> {
                drawRoundRect(color, Offset(2.5.dp.toPx(), 4.dp.toPx()), Size(7.dp.toPx(), 16.dp.toPx()), r, style = stroke)
                drawRoundRect(color, Offset(12.5.dp.toPx(), 4.dp.toPx()), Size(9.dp.toPx(), 16.dp.toPx()), r, style = stroke)
            }
            else -> {
                drawRoundRect(color, Offset(8.dp.toPx(), 3.dp.toPx()), Size(13.dp.toPx(), 15.dp.toPx()), r, style = stroke)
                drawRoundRect(color, Offset(3.dp.toPx(), 6.dp.toPx()), Size(12.dp.toPx(), 15.dp.toPx()), r, style = stroke)
            }
        }
    }
}

private data class DrawerGridTileData(
    val label: String,
    val badge: String?,
    val selected: Boolean,
    val onClick: () -> Unit,
    val icon: @Composable () -> Unit
)

@Composable
private fun DrawerGridTile(tile: DrawerGridTileData, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (tile.selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        modifier = modifier.clickable(onClick = tile.onClick)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tile.icon()
                Text(
                    text = tile.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!tile.badge.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = tile.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DataPreviewScreen(
    state: JmailUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onRefreshStats: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { JmailSnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                title = { Text("数据预览") },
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "全站实时统计",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onRefreshStats, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "刷新统计",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    AdminStatsGrid(
                        stats = state.adminStatistics,
                        fallbackAddressCount = state.addressesTotal,
                        fallbackMailCount = state.mailsTotal
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SenderBalanceListScreen(
    state: JmailUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onEditSender: (AddressSenderDto) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var statusFilter by rememberSaveable { mutableStateOf(0) }
    val trimmed = query.trim()
    val queryMatched = remember(state.senderBalances, trimmed) {
        if (trimmed.isEmpty()) state.senderBalances
        else state.senderBalances.filter { it.address.contains(trimmed, ignoreCase = true) }
    }
    val enabledCount = remember(queryMatched) { queryMatched.count { it.enabled != 0 } }
    val disabledCount = queryMatched.size - enabledCount
    val filtered = remember(queryMatched, statusFilter) {
        when (statusFilter) {
            1 -> queryMatched.filter { it.enabled != 0 }
            2 -> queryMatched.filter { it.enabled == 0 }
            else -> queryMatched
        }
    }
    val clearSearchIcon: (@Composable () -> Unit)? = if (query.isNotEmpty()) {
        {
            IconButton(onClick = { query = "" }) {
                Icon(Icons.Default.Clear, contentDescription = "清空搜索")
            }
        }
    } else {
        null
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { JmailSnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                title = { Text("发信余额总览") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(
                        onClick = onRefresh,
                        enabled = !state.senderBalancesLoading && !state.senderBalancesRefreshing
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "刷新")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("按邮箱地址本地搜索") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = clearSearchIcon,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GmailCompactFilterChip(
                        label = "全部 (${queryMatched.size})",
                        selected = statusFilter == 0,
                        onClick = { statusFilter = 0 }
                    )
                    GmailCompactFilterChip(
                        label = "已启用 ($enabledCount)",
                        selected = statusFilter == 1,
                        onClick = { statusFilter = 1 }
                    )
                    GmailCompactFilterChip(
                        label = "待审批·停用 ($disabledCount)",
                        selected = statusFilter == 2,
                        onClick = { statusFilter = 2 }
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            PullToRefreshBox(
                isRefreshing = state.senderBalancesRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when {
                    (state.senderBalancesLoading || state.senderBalancesRefreshing) && state.senderBalances.isEmpty() -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    !state.senderBalancesError.isNullOrBlank() && state.senderBalances.isEmpty() -> {
                        ErrorEmptyState(message = state.senderBalancesError, onRetry = onRefresh)
                    }
                    state.senderBalances.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "暂无发信权限记录",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    filtered.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "未找到匹配的发信记录",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(onClick = { query = ""; statusFilter = 0 }) {
                                Text("重置筛选")
                            }
                        }
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(
                                items = filtered,
                                key = { it.address.trim().lowercase() }
                            ) { item ->
                                val isEnabled = item.enabled != 0
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onEditSender(item) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = item.address,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = if (isEnabled) {
                                                    MaterialTheme.colorScheme.primaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.surfaceVariant
                                                }
                                            ) {
                                                Text(
                                                    text = if (isEnabled) "已启用" else "待审批·停用",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isEnabled) {
                                                        MaterialTheme.colorScheme.onPrimaryContainer
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    },
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "${item.balance}",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isEnabled && item.balance > 0) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                maxLines = 1
                                            )
                                            Text(
                                                text = "剩余额度",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "配置发信权限",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SenderConfigDialog(
    address: String,
    loading: Boolean,
    saving: Boolean,
    initialBalance: Int,
    initialEnabled: Boolean,
    onDismiss: () -> Unit,
    onSave: (balance: Int, enabled: Boolean) -> Unit
) {
    var enabled by remember(address, initialEnabled, loading) { mutableStateOf(initialEnabled) }
    var balanceText by remember(address, initialBalance, loading) { mutableStateOf(initialBalance.toString()) }

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text("发信权限与额度") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(address, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                if (loading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text("正在读取当前配置...")
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("允许发信", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = enabled, onCheckedChange = { enabled = it }, enabled = !saving)
                    }
                    OutlinedTextField(
                        value = balanceText,
                        onValueChange = { input -> balanceText = input.filter { it in '0'..'9' }.take(9) },
                        label = { Text("剩余发信额度") },
                        enabled = !saving,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            if (!loading) {
                TextButton(
                    onClick = { onSave(balanceText.toIntOrNull() ?: 0, enabled) },
                    enabled = !saving
                ) {
                    Text(if (saving) "保存中..." else "保存")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !saving) {
                Text("取消")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MailboxListPane(
    state: JmailUiState,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onOpenMailbox: (String) -> Unit,
    onCopyAddress: (String) -> Unit,
    onViewCredential: (AddressItemDto) -> Unit,
    onConfigSender: (AddressItemDto) -> Unit,
    onClearInbox: (AddressItemDto) -> Unit,
    onClearSentItems: (AddressItemDto) -> Unit,
    onDeleteMailbox: (AddressItemDto) -> Unit,
    drawerState: FollowDrawerState,
    zoneActive: MutableState<Boolean>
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
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 88.dp, top = 4.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .swipeDrawerZone(state.swipeLinePercent, false, drawerState, zoneActive)
                ) {
                    item(key = "addr_header") {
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
                            onClick = { onOpenMailbox(item.name) },
                            onCopyAddress = { onCopyAddress(item.name) },
                            onViewCredential = { onViewCredential(item) },
                            onConfigSender = { onConfigSender(item) },
                            onClearInbox = { onClearInbox(item) },
                            onClearSentItems = { onClearSentItems(item) },
                            onDelete = { onDeleteMailbox(item) }
                        )
                    }
                    if (state.addressesHasMore) {
                        item(key = "load_more_addresses") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (state.addressesLoadingMore) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                                } else {
                                    TextButton(onClick = onLoadMore) {
                                        Text("加载更多邮箱")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ErrorEmptyState(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(12.dp))
        TextButton(onClick = onRetry) {
            Text("重试")
        }
    }
}

@Composable
private fun CreateMailboxDialog(
    domains: List<String>,
    onDismiss: () -> Unit,
    onCreate: (name: String, domain: String, enablePrefix: Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedDomain by remember { mutableStateOf(domains.firstOrNull() ?: "jpedu.asia") }
    var enablePrefix by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("新建邮箱地址") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("邮箱名称（不含 @域名）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (domains.size > 1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        domains.forEach { domain ->
                            FilterChip(
                                selected = selectedDomain == domain,
                                onClick = { selectedDomain = domain },
                                label = { Text(domain) }
                            )
                        }
                    }
                } else {
                    Text(
                        text = "域名：@$selectedDomain",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("自动附加系统前缀", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = enablePrefix, onCheckedChange = { enablePrefix = it })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onCreate(name, selectedDomain, enablePrefix) }) {
                Text("创建")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}

@Composable
private fun ConfirmDangerDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirmText, color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

@Composable
private fun MailStateMenuItems(
    isTrash: Boolean,
    isSpam: Boolean,
    dismiss: () -> Unit,
    onRestore: () -> Unit,
    onMoveToSpam: () -> Unit,
    onMoveToTrash: (() -> Unit)? = null,
    onPermDelete: () -> Unit
) {
    if (isTrash || isSpam) {
        JmailDropdownMenuItem(
            text = if (isSpam) "不是垃圾邮件" else "还原",
            icon = if (isSpam) Icons.Default.MoveToInbox else Icons.Default.RestoreFromTrash,
            onClick = { dismiss(); onRestore() }
        )
        JmailMenuDivider()
        JmailDropdownMenuItem(
            text = "彻底删除",
            icon = Icons.Default.DeleteForever,
            destructive = true,
            onClick = { dismiss(); onPermDelete() }
        )
    } else {
        JmailDropdownMenuItem(
            text = "移入垃圾邮件",
            icon = Icons.Default.ReportGmailerrorred,
            onClick = { dismiss(); onMoveToSpam() }
        )
        if (onMoveToTrash != null) {
            JmailMenuDivider()
            JmailDropdownMenuItem(
                text = "移入垃圾箱",
                icon = Icons.Default.DeleteOutline,
                destructive = true,
                onClick = { dismiss(); onMoveToTrash() }
            )
        }
    }
}
