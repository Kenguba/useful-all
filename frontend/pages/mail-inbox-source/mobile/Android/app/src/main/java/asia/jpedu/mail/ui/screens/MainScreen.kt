package asia.jpedu.mail.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Upload
import asia.jpedu.mail.data.persistence.SettingsImportPreview
import asia.jpedu.mail.data.remote.CloudBackupClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.runtime.withFrameNanos
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Clear
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.MoveToInbox
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ReportGmailerrorred
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import asia.jpedu.mail.data.local.SavedAccount
import asia.jpedu.mail.data.local.SessionStore
import asia.jpedu.mail.data.local.SessionData
import asia.jpedu.mail.data.model.AddressItemDto
import asia.jpedu.mail.data.model.AddressSenderDto
import asia.jpedu.mail.data.model.AdminStatisticsResponse
import asia.jpedu.mail.data.model.AdminStorageInfo
import asia.jpedu.mail.data.model.AppPreferences
import asia.jpedu.mail.data.model.AuthMode
import asia.jpedu.mail.data.model.DefaultMailView
import asia.jpedu.mail.data.model.ParsedMail
import asia.jpedu.mail.data.model.SentMailItem
import asia.jpedu.mail.data.model.ThemeMode
import asia.jpedu.mail.notification.MailNotificationDispatcher
import asia.jpedu.mail.ui.components.currentWordmarkIndex
import asia.jpedu.mail.ui.components.drawWordmarkMark
import asia.jpedu.mail.ui.components.DrawerSpec
import asia.jpedu.mail.ui.components.DrawerPredictiveBack
import asia.jpedu.mail.ui.components.HorizontalPageTransform
import asia.jpedu.mail.ui.components.PageBackTransform
import asia.jpedu.mail.ui.components.PagePredictiveBackState
import asia.jpedu.mail.ui.components.PagePredictiveBack
import asia.jpedu.mail.ui.components.VerticalPageTransform
import asia.jpedu.mail.ui.components.predictiveBackTransform
import asia.jpedu.mail.ui.components.rememberPagePredictiveBackState
import asia.jpedu.mail.ui.components.CONE_TAN
import asia.jpedu.mail.ui.components.FollowDrawerState
import asia.jpedu.mail.ui.components.LastSegmentVelocity
import asia.jpedu.mail.ui.components.FollowDrawerMode
import asia.jpedu.mail.ui.components.FollowDrawerMode.*
import asia.jpedu.mail.ui.components.FollowNavigationDrawer
import asia.jpedu.mail.ui.components.JmailDialog
import asia.jpedu.mail.ui.components.MyTopAppBar
import asia.jpedu.mail.ui.components.GmailCompactFilterChip
import asia.jpedu.mail.ui.components.GmailSearchTopBar
import asia.jpedu.mail.ui.components.JmailCompactBottomBar
import asia.jpedu.mail.ui.components.JmailDropdownMenu
import asia.jpedu.mail.ui.components.JmailDropdownMenuItem
import asia.jpedu.mail.ui.components.JmailMenuDivider
import asia.jpedu.mail.ui.components.JmailSearchPillField
import asia.jpedu.mail.ui.components.JmailSnackbarHost
import asia.jpedu.mail.ui.components.JmailThemeTextField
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
import asia.jpedu.mail.ui.viewmodel.swipeLinePercentFor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.abs
import asia.jpedu.mail.ui.theme.JmailTokens

private enum class TopOverlayScreen {
    MAIN,
    DATA_PREVIEW,
    SENDER_BALANCES,
    ADMIN_SYSTEM_SETTINGS,
    ADMIN_USERS,
    SETTINGS,
    MAIL_DETAIL,
    SENT_DETAIL
}

private sealed interface FolderRoute {
    data class Folder(val folder: DrawerFolder, val mailboxFilter: String? = null) : FolderRoute
    data object Mailboxes : FolderRoute
}

@Composable
private fun IndependentLayerHost(
    pageBackState: PagePredictiveBackState,
    backActive: Boolean,
    transform: PageBackTransform = HorizontalPageTransform,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .predictiveBackTransform(pageBackState, transform, active = backActive)
            .background(MaterialTheme.colorScheme.background)
            .pointerInput(Unit) {}
    ) {
        content()
    }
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
    val allMailListState = rememberLazyListState()

    var showCreateDialog by remember { mutableStateOf(false) }
    var showAccountPanel by remember { mutableStateOf(false) }
    var showManageAccounts by remember { mutableStateOf(false) }
    var showAccountSettings by remember { mutableStateOf(false) }
    var adminSettingsInitialTab by remember { mutableIntStateOf(0) }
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
    var showSwipeLinePage by remember { mutableStateOf(false) }
    var showDrawerModePage by remember { mutableStateOf(false) }
    var folderLayerStack by remember { mutableStateOf<List<FolderRoute>>(emptyList()) }
    var frozenBaseRoute by remember { mutableStateOf<FolderRoute>(FolderRoute.Folder(DrawerFolder.ALL_MAIL)) }
    var frozenFilters by remember { mutableStateOf<List<Triple<String, MailQuickFilter, Boolean>>>(emptyList()) }

    LaunchedEffect(state.overlayDismissSeq) { if (state.overlayDismissSeq > 0L) { closeAccountOverlays(); folderLayerStack = emptyList(); frozenFilters = emptyList(); showCreateDialog = false; showSwipeLinePage = false; showDrawerModePage = false; pendingDeleteMailbox = null; pendingClearInboxMailbox = null; pendingClearSentMailbox = null; showDeleteCurrentAddressConfirm = false; pendingPermDeleteMail = null; showBatchPermDeleteConfirm = false; showEmptyTrashConfirm = false; drawerState.snapClose() } }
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

    val drawerKeyboard = LocalSoftwareKeyboardController.current
    var drawerSearchQuery by remember { mutableStateOf("") }
    var pendingSettingsSection by remember { mutableStateOf<SettingsDestination?>(null) }
    LaunchedEffect(drawerState.isOpen) {
        if (drawerState.isOpen) {
            viewModel.refreshFolderCounts()
        } else if (drawerSearchQuery.isNotEmpty()) {
            drawerKeyboard?.hide()
            drawerSearchQuery = ""
        }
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
                duration = if (action == "撤销" || action == "撤销设置") SnackbarDuration.Long else SnackbarDuration.Short
            )
            when {
                res == SnackbarResult.ActionPerformed && action == "撤销" -> viewModel.undoPendingDelete()
                res == SnackbarResult.ActionPerformed && action == "撤销设置" -> viewModel.undoSettingsImport()
                else -> viewModel.consumeSnackbar()
            }
        }
    }

    val isAdmin = state.session.authMode == AuthMode.ADMIN
    val inSingleMailboxView = isAdmin && state.activeMailboxFilter != null
    val isMailboxTab = isAdmin && state.currentTab == MainTab.MAILBOXES && !inSingleMailboxView
    val fabExpanded by remember(allMailListState) { derivedStateOf { allMailListState.firstVisibleItemIndex == 0 && allMailListState.firstVisibleItemScrollOffset < 60 } }
    val avatarLabel = if (isAdmin) "A" else state.session.currentAddress.ifBlank { "J" }
    val canToggleRead = state.openSettings?.enableMailReadStatus == true

    val activeOverlay = when {
        state.showSettingsScreen -> TopOverlayScreen.SETTINGS
        state.selectedSentMail != null -> TopOverlayScreen.SENT_DETAIL
        state.selectedMail != null -> TopOverlayScreen.MAIL_DETAIL
        isAdmin && state.showAdminUsersScreen -> TopOverlayScreen.ADMIN_USERS
        isAdmin && state.showAdminSystemSettingsScreen -> TopOverlayScreen.ADMIN_SYSTEM_SETTINGS
        isAdmin && state.showSenderBalancesScreen -> TopOverlayScreen.SENDER_BALANCES
        isAdmin && state.showAdminCenterScreen -> TopOverlayScreen.DATA_PREVIEW
        else -> TopOverlayScreen.MAIN
    }

    val pageBackState = rememberPagePredictiveBackState()

    val syncRouteToVm: (FolderRoute, Boolean) -> Unit = { route, isPop ->
        when (route) {
            is FolderRoute.Mailboxes -> viewModel.selectTab(MainTab.MAILBOXES)
            is FolderRoute.Folder -> when {
                route.mailboxFilter != null -> viewModel.openMailbox(route.mailboxFilter, !isPop)
                isPop && route.folder == DrawerFolder.ALL_MAIL -> viewModel.returnToAllMail()
                else -> viewModel.selectDrawerFolder(route.folder, !isPop)
            }
        }
    }
    val pushFolderLayer: (FolderRoute) -> Unit = push@{ route ->
        val cur = folderLayerStack.lastOrNull() ?: if (isMailboxTab) FolderRoute.Mailboxes else FolderRoute.Folder(state.drawerFolder, state.activeMailboxFilter)
        if (route == cur) return@push
        closeAccountOverlays()
        if (folderLayerStack.isEmpty()) frozenBaseRoute = cur
        frozenFilters = frozenFilters + Triple(if (cur is FolderRoute.Mailboxes) state.addressSearchQuery else state.mailSearchQuery, state.quickFilter, state.showFilterBar)
        viewModel.setLayerFilters(bar = true)
        folderLayerStack = folderLayerStack + route
        syncRouteToVm(route, false)
    }
    val popFolderLayer: () -> Unit = {
        if (folderLayerStack.isNotEmpty()) {
            val next = folderLayerStack.dropLast(1)
            val f = frozenFilters.lastOrNull()
            val target = next.lastOrNull() ?: frozenBaseRoute
            folderLayerStack = next; frozenFilters = frozenFilters.dropLast(1)
            if (target is FolderRoute.Mailboxes) viewModel.setLayerFilters(bar = true) else if (f != null) viewModel.setLayerFilters(f.first, f.second, f.third)
            syncRouteToVm(target, true)
        }
    }

    // 预返回插件挂载条件(插件本体在 PredictiveBackPlugin.kt,手势闩锁收口在插件内):开关开、抽屉在场、且无更高层挡前
    val predictiveHandlesDrawer = state.predictiveBack && drawerState.isOpen && drawerSearchQuery.isEmpty() &&
        !showSwipeLinePage && !showDrawerModePage && !showAddAccount && !showAccountSettings && !showManageAccounts && !showAccountPanel &&
        !state.composeOpen && activeOverlay == TopOverlayScreen.MAIN && folderLayerStack.isEmpty()

    BackHandler(
        enabled = showSwipeLinePage ||
            showDrawerModePage ||
            showAddAccount ||
            showAccountSettings ||
            showManageAccounts ||
            showAccountPanel ||
            state.composeOpen ||
            activeOverlay != TopOverlayScreen.MAIN ||
            folderLayerStack.isNotEmpty() ||
            state.isSelectionMode ||
            inSingleMailboxView ||
            isMailboxTab ||
            state.drawerFolder != DrawerFolder.ALL_MAIL ||
            (drawerState.isOpen && !predictiveHandlesDrawer)
    ) {
        when {
            showSwipeLinePage -> showSwipeLinePage = false
            showDrawerModePage -> showDrawerModePage = false
            showAddAccount -> showAddAccount = false
            showAccountSettings -> showAccountSettings = false
            showManageAccounts -> showManageAccounts = false
            showAccountPanel -> showAccountPanel = false
            state.composeOpen -> viewModel.closeCompose(saveCurrent = true)
            state.showSettingsScreen -> viewModel.closeSettings()
            state.selectedSentMail != null -> viewModel.closeSentMail()
            state.selectedMail != null -> viewModel.closeMailDetail()
            isAdmin && state.showAdminUsersScreen -> viewModel.closeAdminUsers()
            isAdmin && state.showAdminSystemSettingsScreen -> viewModel.closeAdminSystemSettings()
            isAdmin && state.showSenderBalancesScreen -> viewModel.closeSenderBalances()
            isAdmin && state.showAdminCenterScreen -> viewModel.closeAdminCenter()
            state.isSelectionMode -> viewModel.clearSelection()
            folderLayerStack.isNotEmpty() -> popFolderLayer()
            drawerState.isOpen && drawerSearchQuery.isNotEmpty() -> { drawerKeyboard?.hide(); drawerSearchQuery = "" }
            drawerState.isOpen -> scope.launch { drawerState.close() }
            inSingleMailboxView -> viewModel.closeMailbox()
            isMailboxTab || state.drawerFolder != DrawerFolder.ALL_MAIL -> viewModel.returnToAllMail()
        }
    }

    DrawerPredictiveBack(
        enabled = predictiveHandlesDrawer,
        drawerState = drawerState,
        onCommit = { scope.launch { drawerState.close() } }
    )

    // 页面层预返回目标:与中央返回分支同序派生,账号面板上提至根层后优先级与渲染序完全一致
    val pageBackLayer = when {
        !state.predictiveBack -> null
        showSwipeLinePage -> "swipe"
        showDrawerModePage -> "mode"
        showAddAccount -> "add"
        showAccountSettings -> "accset"
        showManageAccounts -> "manage"
        showAccountPanel -> "panel"
        state.composeOpen -> "compose"
        activeOverlay != TopOverlayScreen.MAIN -> "overlay"
        folderLayerStack.isNotEmpty() && !state.isSelectionMode -> "folder"
        else -> null
    }
    val pageBackCommit: () -> Unit = when (pageBackLayer) {
        "swipe" -> ({ showSwipeLinePage = false })
        "mode" -> ({ showDrawerModePage = false })
        "add" -> ({ showAddAccount = false })
        "accset" -> ({ showAccountSettings = false })
        "manage" -> ({ showManageAccounts = false })
        "folder" -> popFolderLayer
        "panel" -> ({ showAccountPanel = false })
        "compose" -> ({ viewModel.closeCompose(saveCurrent = true) })
        "overlay" -> ({
            when (activeOverlay) {
                TopOverlayScreen.SETTINGS -> viewModel.closeSettings()
                TopOverlayScreen.SENT_DETAIL -> viewModel.closeSentMail()
                TopOverlayScreen.MAIL_DETAIL -> viewModel.closeMailDetail()
                TopOverlayScreen.ADMIN_USERS -> viewModel.closeAdminUsers()
                TopOverlayScreen.ADMIN_SYSTEM_SETTINGS -> viewModel.closeAdminSystemSettings()
                TopOverlayScreen.SENDER_BALANCES -> viewModel.closeSenderBalances()
                TopOverlayScreen.DATA_PREVIEW -> viewModel.closeAdminCenter()
                TopOverlayScreen.MAIN -> {}
            }
        })
        else -> ({})
    }
    val back: (() -> Unit) -> () -> Unit = { fn -> { pageBackState.triggerCommit(fn) } }
    PagePredictiveBack(
        enabled = pageBackLayer != null,
        state = pageBackState,
        springZeta = state.springZeta,
        springOmega = state.springOmega,
        layerKey = pageBackLayer?.let { "$it:${folderLayerStack.size}:${folderLayerStack.lastOrNull()}:$activeOverlay" },
        onCommit = pageBackCommit
    )

    // 侧边栏宿主仅包主内容与账号面板;所有文件夹/列表/设置/分界线/管理页均上提至独立不透明上层,进页不关抽屉、下层全程静止,返回直落原抽屉
    val openFromDrawer: (() -> Unit) -> Unit = { open -> closeAccountOverlays(); open() }
    val renderScaffold: @Composable (LazyListState, Boolean, FolderRoute?, Boolean, Boolean, Triple<String, MailQuickFilter, Boolean>?, () -> Unit) -> Unit = { listSt, fabExp, routeOvr, isOvr, isFrz, flt, onOvrBack ->
        MainScaffoldContent(
            context = context, state = state, viewModel = viewModel, drawerState = drawerState,
            snackbarHostState = snackbarHostState, swipeResetSignal = swipeResetSignal,
            mailListState = listSt, fabExpanded = fabExp, isAdmin = isAdmin,
            inSingleMailboxView = if (routeOvr != null) routeOvr is FolderRoute.Folder && routeOvr.mailboxFilter != null else inSingleMailboxView,
            avatarLabel = avatarLabel, canToggleRead = canToggleRead,
            routeOverride = routeOvr, isOverlayLayer = isOvr, isFrozenLayer = isFrz, frozenFilter = flt, onOverlayBack = onOvrBack,
            onOpenMailbox = { addr -> pushFolderLayer(FolderRoute.Folder(DrawerFolder.ALL_MAIL, addr)) },
            onChipMailbox = { a -> (folderLayerStack.lastOrNull() as? FolderRoute.Folder)?.let { folderLayerStack = folderLayerStack.dropLast(1) + it.copy(mailboxFilter = a) }; viewModel.selectMailboxFilterFromChip(a) },
            onOpenCreateDialog = { showCreateDialog = true }, onOpenAccountPanel = { showAccountPanel = true },
            onRequestDeleteMailbox = { pendingDeleteMailbox = it }, onRequestClearInbox = { pendingClearInboxMailbox = it },
            onRequestClearSent = { pendingClearSentMailbox = it }, onRequestPermDeleteMail = { pendingPermDeleteMail = it },
            onRequestBatchPermDelete = { showBatchPermDeleteConfirm = true }, onRequestEmptyTrash = { showEmptyTrashConfirm = true }
        )
    }
    // 面板宽按当前模式的宽度比例×屏宽(三档统一比例驱动,整页档默认 100 即全宽);FollowDrawer 锚点与 r 随此宽走。
    val drawerMode = FollowDrawerMode.fromKey(state.drawerMode)
    val drawerRatio = state.drawerRatios[drawerMode.key] ?: drawerMode.defaultRatio
    val panelWidth = (LocalConfiguration.current.screenWidthDp * drawerRatio / 100).dp

    Box(modifier = Modifier.fillMaxSize()) {
    FollowNavigationDrawer(
        state = drawerState,
        mode = drawerMode,
        drawerWidth = panelWidth,
        sensitivity = state.drawerSensitivity,
        springZeta = state.springZeta,
        springOmega = state.springOmega,
        drawerContent = { panelCornerDp ->
            // 自有 Surface 替代 ModalDrawerSheet(其 sizeIn 上限 360.dp 会把整页档钳住);Push 档方角衔接底衬不留缝,其余跟随屏幕圆角。
            val drawerDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
            val brandGreen = MaterialTheme.colorScheme.primary
            val drawerBg = if (drawerDark) MaterialTheme.colorScheme.surface else Color.White
            val titleInk = if (drawerDark) Color(0xFFF3F4F6) else Color(0xFF111827)
            val subInk = if (drawerDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)
            val sectionInk = if (drawerDark) Color(0xFF858D99) else Color(0xFF8E95A0)
            val itemTextInk = if (drawerDark) Color(0xFFE5E7EB) else Color(0xFF1F2937)
            val itemIconInk = if (drawerDark) Color(0xFFB4BBC6) else Color(0xFF4B5563)
            val gridIconInk = if (drawerDark) Color(0xFFCBD2DC) else Color(0xFF374151)
            val hairline = if (drawerDark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f) else Color(0xFFECEEF1)
            val selBg = brandGreen.copy(alpha = if (drawerDark) 0.18f else 0.10f)
            val navColors = NavigationDrawerItemDefaults.colors(
                selectedContainerColor = selBg,
                unselectedContainerColor = Color.Transparent,
                selectedIconColor = brandGreen,
                unselectedIconColor = itemIconInk,
                selectedTextColor = brandGreen,
                unselectedTextColor = itemTextInk,
                selectedBadgeColor = brandGreen,
                unselectedBadgeColor = subInk
            )
            val navShape = JmailTokens.current.sRd10
            val navMod = Modifier.padding(horizontal = 12.dp, vertical = 1.dp).height(46.dp)
            val drawerMatches = remember(drawerSearchQuery, isAdmin) {
                SettingsSearchIndex.search(drawerSearchQuery, isAdmin)
            }
            val jumpFromDrawerSearch: (SettingsDestination) -> Unit = { dest ->
                drawerKeyboard?.hide()
                drawerSearchQuery = ""
                openFromDrawer {
                    when (dest) {
                        SettingsDestination.APPEARANCE,
                        SettingsDestination.BACKUP_SYNC,
                        SettingsDestination.CACHE,
                        SettingsDestination.SERVER_INFO -> {
                            pendingSettingsSection = dest
                            viewModel.openSettings()
                        }
                        SettingsDestination.SWIPE_LINE -> showSwipeLinePage = true
                        SettingsDestination.DRAWER_MODE -> showDrawerModePage = true
                        SettingsDestination.ACCOUNT_SETTINGS -> showAccountSettings = true
                        SettingsDestination.MANAGE_ACCOUNTS -> showManageAccounts = true
                        SettingsDestination.ADMIN_USER_SETTINGS -> {
                            adminSettingsInitialTab = 0
                            viewModel.openAdminSystemSettings()
                        }
                        SettingsDestination.ADMIN_ACCOUNT_SETTINGS -> {
                            adminSettingsInitialTab = 1
                            viewModel.openAdminSystemSettings()
                        }
                        SettingsDestination.ADMIN_IP_BLACKLIST -> {
                            adminSettingsInitialTab = 2
                            viewModel.openAdminSystemSettings()
                        }
                    }
                }
            }
            Surface(
                color = drawerBg,
                shape = if (drawerMode == Push) RoundedCornerShape(0.dp) else RoundedCornerShape(topEnd = panelCornerDp, bottomEnd = panelCornerDp),
                modifier = if (drawerMode == FullPage) Modifier.fillMaxWidth().fillMaxHeight() else Modifier.width(panelWidth).fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start))
                ) {
                if (drawerSearchQuery.isNotBlank()) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (drawerMatches.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "未找到匹配的设置项",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = subInk
                                )
                            }
                        } else {
                            drawerMatches.forEach { item ->
                                Surface(
                                    shape = JmailTokens.current.sRd16,
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(JmailTokens.current.sRd16)
                                        .clickable { jumpFromDrawerSearch(item.destination) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = item.category,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = item.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium,
                                                color = titleInk
                                            )
                                            Text(
                                                text = item.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = subInk,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = subInk
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 10.dp)
                    ) {
                        // 字标:字形/字号/颜色不动,m 上方标记按时钟每 5 分钟整点对齐唤醒轮换一款(开发彩虹版 DV 百款,数据/渲染在 WordmarkMarks)
                        var titleMBox by remember { mutableStateOf<Rect?>(null) }
                        var markNow by remember { mutableStateOf(System.currentTimeMillis()) }
                        LaunchedEffect(Unit) {
                            while (true) { val p = DrawerSpec.MARK_ROTATE_MS; delay(p - System.currentTimeMillis() % p); markNow = System.currentTimeMillis() }
                        }
                        Box {
                            Text(
                                text = "Jmail",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = (-0.3).sp,
                                color = titleInk,
                                onTextLayout = { layout ->
                                // 标记锚点水平与垂直均落 m 墨迹框:横向按 gb.left..gb.right 取真实墨迹左右缘(去除字体 side-bearing 偏移),纵向沿用墨迹顶再抬 3px 气口
                                val box = layout.getBoundingBox(1)
                                val paint = android.graphics.Paint().apply {
                                    textSize = with(layout.layoutInput.density) { 22.sp.toPx() }
                                    typeface = if (android.os.Build.VERSION.SDK_INT >= 28) {
                                        android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, 600, false)
                                    } else android.graphics.Typeface.DEFAULT_BOLD
                                }
                                val gb = android.graphics.Rect()
                                paint.getTextBounds("m", 0, 1, gb)
                                titleMBox = Rect(box.left + gb.left.toFloat(), layout.getLineBaseline(0) + gb.top.toFloat() - 3f, box.left + gb.right.toFloat(), box.bottom)
                            }
                            )
                            Canvas(modifier = Modifier.matchParentSize()) {
                                val mBox = titleMBox ?: return@Canvas
                                drawWordmarkMark(currentWordmarkIndex(markNow), mBox)
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isAdmin) "管理员模式 · jpedu.asia" else state.session.currentAddress.ifBlank { "单邮箱模式" },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal,
                            color = subInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), thickness = 0.5.dp, color = hairline)
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "全部标签",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.6.sp,
                        color = sectionInk,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                    )

                    val drawerBaseRoute = if (folderLayerStack.isNotEmpty()) frozenBaseRoute else if (isMailboxTab) FolderRoute.Mailboxes else FolderRoute.Folder(state.drawerFolder, state.activeMailboxFilter)
                    val drawerBaseMb = drawerBaseRoute is FolderRoute.Mailboxes
                    val drawerBaseF = (drawerBaseRoute as? FolderRoute.Folder)?.folder
                    val selAll = !drawerBaseMb && drawerBaseF == DrawerFolder.ALL_MAIL && (drawerBaseRoute as? FolderRoute.Folder)?.mailboxFilter == null
                    NavigationDrawerItem(
                        label = { Text("全部邮件", fontSize = 14.5.sp, fontWeight = if (selAll) FontWeight.SemiBold else FontWeight.Normal) },
                        icon = { DrawerLineIcon(DrawerIconKind.INBOX, if (selAll) brandGreen else itemIconInk) },
                        badge = { DrawerCountBadge(state.allMailBadgeCount, selAll) },
                        selected = selAll,
                        onClick = { pushFolderLayer(FolderRoute.Folder(DrawerFolder.ALL_MAIL)) },
                        shape = navShape, colors = navColors, modifier = navMod
                    )

                    val selStar = !drawerBaseMb && drawerBaseF == DrawerFolder.STARRED
                    NavigationDrawerItem(
                        label = { Text("星标邮件", fontSize = 14.5.sp, fontWeight = if (selStar) FontWeight.SemiBold else FontWeight.Normal) },
                        icon = { DrawerLineIcon(DrawerIconKind.STAR, if (selStar) brandGreen else itemIconInk) },
                        badge = { DrawerCountBadge(state.starredIds.size, selStar) },
                        selected = selStar,
                        onClick = { pushFolderLayer(FolderRoute.Folder(DrawerFolder.STARRED)) },
                        shape = navShape, colors = navColors, modifier = navMod
                    )

                    val selSent = !drawerBaseMb && drawerBaseF == DrawerFolder.SENT
                    NavigationDrawerItem(
                        label = { Text("已发送", fontSize = 14.5.sp, fontWeight = if (selSent) FontWeight.SemiBold else FontWeight.Normal) },
                        icon = { DrawerLineIcon(DrawerIconKind.SEND, if (selSent) brandGreen else itemIconInk) },
                        badge = { DrawerCountBadge(state.sendboxBadgeCount.takeIf { it > 0 } ?: state.sentMails.size, selSent) },
                        selected = selSent,
                        onClick = { pushFolderLayer(FolderRoute.Folder(DrawerFolder.SENT)) },
                        shape = navShape, colors = navColors, modifier = navMod
                    )

                    NavigationDrawerItem(
                        label = { Text("草稿箱", fontSize = 14.5.sp, fontWeight = FontWeight.Normal) },
                        icon = { DrawerLineIcon(DrawerIconKind.DRAFT, itemIconInk) },
                        badge = { DrawerCountBadge(if (state.hasDraft) 1 else 0, false) },
                        selected = false,
                        onClick = { openFromDrawer { viewModel.openCompose() } },
                        shape = navShape, colors = navColors, modifier = navMod
                    )
                    val selSpam = !drawerBaseMb && drawerBaseF == DrawerFolder.SPAM
                    NavigationDrawerItem(
                        label = { Text("垃圾邮件", fontSize = 14.5.sp, fontWeight = if (selSpam) FontWeight.SemiBold else FontWeight.Normal) },
                        icon = { DrawerLineIcon(DrawerIconKind.SPAM, if (selSpam) brandGreen else itemIconInk) },
                        badge = { DrawerCountBadge(state.spamBadgeCount, selSpam) },
                        selected = selSpam,
                        onClick = { pushFolderLayer(FolderRoute.Folder(DrawerFolder.SPAM)) },
                        shape = navShape, colors = navColors, modifier = navMod
                    )
                    val selTrash = !drawerBaseMb && drawerBaseF == DrawerFolder.TRASH
                    NavigationDrawerItem(
                        label = { Text("垃圾箱", fontSize = 14.5.sp, fontWeight = if (selTrash) FontWeight.SemiBold else FontWeight.Normal) },
                        icon = { DrawerLineIcon(DrawerIconKind.TRASH, if (selTrash) brandGreen else itemIconInk) },
                        badge = { DrawerCountBadge(state.trashBadgeCount, selTrash) },
                        selected = selTrash,
                        onClick = { pushFolderLayer(FolderRoute.Folder(DrawerFolder.TRASH)) },
                        shape = navShape, colors = navColors, modifier = navMod
                    )

                    if (isAdmin) {
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), thickness = 0.5.dp, color = hairline)
                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "邮箱管理",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.6.sp,
                            color = sectionInk,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp)
                        )

                        val selUnknown = !drawerBaseMb && drawerBaseF == DrawerFolder.UNKNOWN_MAILS
                        val adminTiles = listOf(
                            DrawerGridTileData("创建邮箱", null, false, { openFromDrawer { showCreateDialog = true } }) {
                                DrawerLineIcon(DrawerIconKind.ADD_BOX, gridIconInk, 20.dp)
                            },
                            DrawerGridTileData(
                                "邮箱列表",
                                (state.adminStatistics?.addressCount ?: state.addressesTotal).takeIf { it > 0 }?.toString(),
                                drawerBaseMb,
                                { pushFolderLayer(FolderRoute.Mailboxes) }
                            ) {
                                DrawerLineIcon(DrawerIconKind.AT_SIGN, if (drawerBaseMb) brandGreen else gridIconInk, 20.dp)
                            },
                            DrawerGridTileData(
                                "未知邮件",
                                state.unknownMailsTotal.takeIf { it > 0 }?.toString(),
                                selUnknown,
                                { pushFolderLayer(FolderRoute.Folder(DrawerFolder.UNKNOWN_MAILS)) }
                            ) {
                                DrawerLineIcon(DrawerIconKind.UNKNOWN, if (selUnknown) brandGreen else gridIconInk, 20.dp)
                            },
                            DrawerGridTileData(
                                "发信余额",
                                state.senderBalances.size.takeIf { it > 0 }?.toString(),
                                false,
                                { openFromDrawer { viewModel.openSenderBalances() } }
                            ) {
                                DrawerLineIcon(DrawerIconKind.QUOTA, gridIconInk, 20.dp)
                            },
                            DrawerGridTileData("数据预览", null, false, { openFromDrawer { viewModel.openAdminCenter() } }) {
                                DrawerLineIcon(DrawerIconKind.STATS, gridIconInk, 20.dp)
                            },
                            DrawerGridTileData(
                                "用户管理",
                                state.adminUsersTotal.takeIf { it > 0 }?.toString(),
                                false,
                                { openFromDrawer { viewModel.openAdminUsers() } }
                            ) {
                                DrawerLineIcon(DrawerIconKind.USERS, gridIconInk, 20.dp)
                            },
                            DrawerGridTileData("管理设置", null, false, { adminSettingsInitialTab = 0; openFromDrawer { viewModel.openAdminSystemSettings() } }) {
                                DrawerLineIcon(DrawerIconKind.SLIDERS, gridIconInk, 20.dp)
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

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), thickness = 0.5.dp, color = hairline)
                    Spacer(modifier = Modifier.height(8.dp))

                    NavigationDrawerItem(
                        label = { Text("滑动分界线", fontSize = 14.5.sp, fontWeight = FontWeight.Normal) },
                        icon = { DrawerLineIcon(DrawerIconKind.SWIPE_LINE, itemIconInk) },
                        selected = false,
                        onClick = { openFromDrawer { showSwipeLinePage = true } },
                        shape = navShape, colors = navColors, modifier = navMod
                    )

                    NavigationDrawerItem(
                        label = { Text("侧边栏模式", fontSize = 14.5.sp, fontWeight = FontWeight.Normal) },
                        icon = { DrawerLineIcon(drawerModeIconKind(state.drawerMode), itemIconInk) },
                        selected = false,
                        onClick = { openFromDrawer { showDrawerModePage = true } },
                        shape = navShape, colors = navColors, modifier = navMod
                    )

                }
                }
                DrawerSettingsSearchBar(
                    query = drawerSearchQuery,
                    onQueryChange = { drawerSearchQuery = it },
                    onClear = { drawerSearchQuery = "" },
                    onSettingsClick = {
                        drawerKeyboard?.hide()
                        drawerSearchQuery = ""
                        openFromDrawer {
                            pendingSettingsSection = null
                            viewModel.openSettings()
                        }
                    }
                )
                }
            }
        }
    ) {
        // 主内容常驻底层(预返回第二批偷看前提):内容层打开时列表不销毁、滚动位置不丢
        renderScaffold(allMailListState, fabExpanded, if (folderLayerStack.isNotEmpty()) frozenBaseRoute else null, false, folderLayerStack.isNotEmpty(), frozenFilters.getOrNull(0)) {}
    }
            folderLayerStack.forEachIndexed { idx, route ->
                val isTopFolder = idx == folderLayerStack.lastIndex
                val layerListState = remember(idx, route) { LazyListState() }
                val layerFabExpanded by remember(layerListState) { derivedStateOf { layerListState.firstVisibleItemIndex == 0 && layerListState.firstVisibleItemScrollOffset < 60 } }
                IndependentLayerHost(pageBackState, backActive = pageBackLayer == "folder" && isTopFolder) {
                    renderScaffold(layerListState, layerFabExpanded, route, true, !isTopFolder, if (!isTopFolder) frozenFilters.getOrNull(idx + 1) else null, back(popFolderLayer))
                }
            }
            if (activeOverlay != TopOverlayScreen.MAIN) {
                IndependentLayerHost(pageBackState, backActive = pageBackLayer == "overlay") {
            when (activeOverlay) {
                TopOverlayScreen.DATA_PREVIEW -> {
                    DataPreviewScreen(
                        state = state,
                        snackbarHostState = snackbarHostState,
                        onBack = back { viewModel.closeAdminCenter() },
                        onRefreshStats = { viewModel.refreshAdminStatistics(userInitiated = true) }
                    )
                }
                TopOverlayScreen.SENDER_BALANCES -> {
                    SenderBalanceListScreen(
                        state = state,
                        snackbarHostState = snackbarHostState,
                        onBack = back { viewModel.closeSenderBalances() },
                        onRefresh = { viewModel.refreshSenderBalances(isRefresh = true) },
                        onEditSender = { item -> viewModel.openSenderConfig(item.address, item) }
                    )
                }
                TopOverlayScreen.ADMIN_SYSTEM_SETTINGS -> AdminSystemSettingsScreen(
                    state, snackbarHostState, back { adminSettingsInitialTab = 0; viewModel.closeAdminSystemSettings() },
                    { _ -> viewModel.refreshAdminUserSettings() }, { viewModel.saveAdminUserSettings(it) },
                    { _ -> viewModel.refreshAdminAccountSettings() }, { viewModel.saveAdminAccountSettings(it) },
                    { _ -> viewModel.refreshAdminIpBlacklistSettings() }, { viewModel.saveAdminIpBlacklistSettings(it) },
                    initialTab = adminSettingsInitialTab
                )
                TopOverlayScreen.ADMIN_USERS -> AdminUsersScreen(state, snackbarHostState, viewModel, back { viewModel.closeAdminUsers() })
                TopOverlayScreen.SETTINGS -> {
                    SettingsScreen(
                        state = state,
                        viewModel = viewModel,
                        snackbarHostState = snackbarHostState,
                        initialScrollTarget = pendingSettingsSection,
                        onConsumeScrollTarget = { pendingSettingsSection = null },
                        onBack = back {
                            pendingSettingsSection = null
                            viewModel.closeSettings()
                        },
                        onUpdatePreferences = { viewModel.updatePreferences(it) },
                        onClearAttachmentCache = { viewModel.clearAttachmentCache(context.cacheDir) }
                    )
                }
                TopOverlayScreen.SENT_DETAIL -> {
                    val sent = state.selectedSentMail
                    if (sent != null) {
                        SentMailDetailScreen(
                            item = sent,
                            onBack = back { viewModel.closeSentMail() },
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
                            readStatusEnabled = state.openSettings?.enableMailReadStatus == true,
                            isStarred = selected.id in state.starredIds,
                            defaultMailView = state.appPreferences.defaultMailView,
                            reloading = state.reloadingMailDetail,
                            onBack = back { viewModel.closeMailDetail() },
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
                TopOverlayScreen.MAIN -> Unit
            }
                }
            }
            if (state.composeOpen) {
                IndependentLayerHost(pageBackState, backActive = pageBackLayer == "compose") {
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
                        onBack = back { viewModel.closeCompose(saveCurrent = true) },
                        onDiscard = { viewModel.discardDraft() }
                    )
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
            ConfirmDangerDialog("删除邮箱？", "确定删除 ${target.name}？该邮箱下所有邮件与发件权限都会被一并清除，无法恢复。", "删除", {
                pendingDeleteMailbox = null; viewModel.deleteMailbox(target)
            }, { pendingDeleteMailbox = null })
        }
        pendingClearInboxMailbox?.let { target ->
            ConfirmDangerDialog("清空收件箱？", "确定清空 ${target.name} 的全部收件？此操作不可恢复，邮箱地址本身将保留。", "清空收件箱", {
                pendingClearInboxMailbox = null; viewModel.clearMailboxInbox(target)
            }, { pendingClearInboxMailbox = null })
        }
        pendingClearSentMailbox?.let { target ->
            ConfirmDangerDialog("清空发件箱？", "确定清空 ${target.name} 的全部发件记录？此操作不可恢复。", "清空发件箱", {
                pendingClearSentMailbox = null; viewModel.clearMailboxSentItems(target)
            }, { pendingClearSentMailbox = null })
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
            ConfirmDangerDialog("注销当前邮箱？", "确定永久注销 ${state.session.currentAddress}？所有邮件将被删除且无法恢复。", "确认注销", {
                showDeleteCurrentAddressConfirm = false; closeAccountOverlays(); viewModel.deleteCurrentAddress()
            }, { showDeleteCurrentAddressConfirm = false })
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
                                shape = JmailTokens.current.sRd10,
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

            if (showAccountPanel) {
                IndependentLayerHost(pageBackState, backActive = pageBackLayer == "panel", transform = VerticalPageTransform) {
                    AccountPanelDialog(
                        state = state,
                        avatarLabel = avatarLabel,
                        accountsExpanded = state.accountsPanelExpanded,
                        onAccountsExpandedChange = viewModel::setAccountsExpanded,
                        onDismiss = back(closeAccountOverlays),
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
                        onRefreshStats = { viewModel.refreshAdminStatistics(userInitiated = true) },
                        onRequestSendAccess = { viewModel.requestSendMailAccess() }
                    )
                }
            }

            if (showManageAccounts) {
                IndependentLayerHost(pageBackState, backActive = pageBackLayer == "manage") {
                    ManageAccountsScreen(
                        state = state,
                        onBack = back { showManageAccounts = false },
                        onAddAccount = {
                            addAccountAttempted = false
                            addAccountWasLoading = false
                            showAddAccount = true
                        },
                        onRemoveAccount = { acc, isCurrent -> if (isCurrent) closeAccountOverlays(); viewModel.removeSavedAccount(acc.id) }
                    )
                }
            }

            if (showAccountSettings) {
                IndependentLayerHost(pageBackState, backActive = pageBackLayer == "accset") {
                    AccountSettingsScreen(
                        state = state,
                        avatarLabel = avatarLabel,
                        onBack = back { showAccountSettings = false },
                        onToggleNotif = viewModel::setCurrentAccountNotifEnabled,
                        onLogout = {
                            closeAccountOverlays()
                            viewModel.logout()
                        },
                        onDeleteCurrentAddress = { showDeleteCurrentAddressConfirm = true }
                    )
                }
            }

            if (showAddAccount) {
                val blankSession = remember(state.session.baseUrl, state.session.customAuth, state.session.authMode) {
                    SessionData(
                        authMode = state.session.authMode,
                        baseUrl = state.session.baseUrl.ifBlank { SessionData.DEFAULT_BASE_URL },
                        customAuth = state.session.customAuth
                    )
                }
                IndependentLayerHost(pageBackState, backActive = pageBackLayer == "add") {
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
                        userRegisterEnabled = state.userRegisterEnabled,
                        onLoadUserOpenSettings = { b, c -> viewModel.loadUserOpenSettings(b, c) },
                        onRegisterUser = { b, e, p, c -> viewModel.registerUser(b, e, p, c) },
                        onLoginUser = { b, e, p, c -> viewModel.loginUser(b, e, p, c) },
                        onSelectBoundAddress = { b, u, id, c ->
                            addAccountAttempted = true
                            viewModel.loginUserBoundAddress(b, u, id, c)
                        },
                        onBack = back { showAddAccount = false }
                    )
                }
            }

            if (showDrawerModePage) {
                IndependentLayerHost(pageBackState, backActive = pageBackLayer == "mode") {
                    val pPaused by remember(showSwipeLinePage, pageBackLayer) { derivedStateOf { showSwipeLinePage || (pageBackLayer == "mode" && pageBackState.progressState.floatValue > 0f) } }
                    DrawerModeSettingsScreen(
                        modeKey = state.drawerMode,
                        ratios = state.drawerRatios,
                        onModeChange = { viewModel.setDrawerMode(it) },
                        onRatioChange = { k, v -> viewModel.setDrawerRatio(k, v) },
                        onExperience = back { showDrawerModePage = false },
                        onBack = back { showDrawerModePage = false },
                        paused = pPaused
                    )
                }
            }

            if (showSwipeLinePage) {
                IndependentLayerHost(pageBackState, backActive = pageBackLayer == "swipe") {
                    SwipeLineSettingsScreen(
                        globalPercent = state.swipeLinePercent,
                        pagePercents = state.swipeLinePercents,
                        onPercentChange = { pageKey, v -> viewModel.setSwipeLinePercent(pageKey, v) },
                        onClearPagePercent = { viewModel.clearSwipeLinePercent(it) },
                        sensitivity = state.drawerSensitivity,
                        onSensitivityChange = { viewModel.setDrawerSensitivity(it) },
                        springZeta = state.springZeta,
                        springOmega = state.springOmega,
                        onZetaChange = { viewModel.setSpringZeta(it) },
                        onOmegaChange = { viewModel.setSpringOmega(it) },
                        onBack = back { showSwipeLinePage = false }
                    )
                }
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
    routeOverride: FolderRoute? = null,
    isOverlayLayer: Boolean = false,
    isFrozenLayer: Boolean = false,
    frozenFilter: Triple<String, MailQuickFilter, Boolean>? = null,
    onOverlayBack: () -> Unit = {},
    onOpenMailbox: (String) -> Unit = { viewModel.openMailbox(it) },
    onChipMailbox: (String?) -> Unit,
    onOpenCreateDialog: () -> Unit,
    onOpenAccountPanel: () -> Unit,
    onRequestDeleteMailbox: (AddressItemDto) -> Unit,
    onRequestClearInbox: (AddressItemDto) -> Unit,
    onRequestClearSent: (AddressItemDto) -> Unit,
    onRequestPermDeleteMail: (ParsedMail) -> Unit,
    onRequestBatchPermDelete: () -> Unit,
    onRequestEmptyTrash: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val effectiveFolder = (routeOverride as? FolderRoute.Folder)?.folder ?: state.drawerFolder
    val effectiveMailboxFilter = when (routeOverride) {
        is FolderRoute.Folder -> routeOverride.mailboxFilter ?: if (isFrozenLayer) null else state.activeMailboxFilter
        is FolderRoute.Mailboxes -> null
        null -> state.activeMailboxFilter
    }
    val effectiveSingleMailbox = isAdmin && effectiveMailboxFilter != null
    val isMailboxTab = if (routeOverride != null) routeOverride is FolderRoute.Mailboxes else (isAdmin && state.currentTab == MainTab.MAILBOXES && !inSingleMailboxView)
    val swipeLinePct = if (isOverlayLayer) 0 else state.swipeLinePercentFor(swipeLinePageKey(effectiveFolder, isMailboxTab))
    val zoneActive = remember { mutableStateOf(false) }

    SwipeZoneFeedbackLayer(zoneActive = zoneActive, linePercent = swipeLinePct, drawerState = drawerState) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (state.isSelectionMode && !isFrozenLayer) {
                val hasUnreadSelected = state.filteredMailsFor(effectiveFolder, effectiveMailboxFilter).any { it.id in state.selectedMailIds && it.isUnread }
                val isTrash = effectiveFolder == DrawerFolder.TRASH
                val isSpam = effectiveFolder == DrawerFolder.SPAM
                val isUnknown = effectiveFolder == DrawerFolder.UNKNOWN_MAILS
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
                    query = frozenFilter?.first ?: if (isMailboxTab) state.addressSearchQuery else state.mailSearchQuery,
                    placeholder = when {
                        isMailboxTab -> "按地址关键字搜索邮箱"
                        effectiveFolder == DrawerFolder.SPAM -> "搜索垃圾邮件"
                        effectiveFolder == DrawerFolder.TRASH -> "搜索垃圾箱"
                        effectiveSingleMailbox -> "在 $effectiveMailboxFilter 中搜索"
                        effectiveFolder == DrawerFolder.STARRED -> "搜索星标邮件"
                        effectiveFolder == DrawerFolder.SENT -> "搜索已发邮件"
                        effectiveFolder == DrawerFolder.UNKNOWN_MAILS -> "搜索未知邮件"
                        else -> "在邮件中搜索"
                    },
                    avatarLabel = avatarLabel,
                    showBackButton = isOverlayLayer || effectiveSingleMailbox,
                    onMenuOrBackClick = {
                        when {
                            isOverlayLayer -> onOverlayBack()
                            effectiveSingleMailbox -> viewModel.closeMailbox()
                            else -> scope.launch { drawerState.open() }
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
            if (isAdmin && !isOverlayLayer && !effectiveSingleMailbox && !(state.isSelectionMode && !isFrozenLayer)) {
                JmailCompactBottomBar(
                    isAllMails = !isMailboxTab,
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
                        onOpenMailbox = onOpenMailbox,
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
                        zoneActive = zoneActive,
                        swipeLinePct = swipeLinePct,
                        isFrozenLayer = isFrozenLayer
                    )
                }
                effectiveFolder == DrawerFolder.SENT -> {
                    SendboxListPane(
                        state = state,
                        onRefresh = { viewModel.refreshSendbox(isPullRefresh = true) },
                        onLoadMore = { viewModel.loadMoreSendbox() },
                        onSelectSentMail = { viewModel.selectSentMail(it) },
                        drawerState = drawerState,
                        zoneActive = zoneActive,
                        swipeLinePct = swipeLinePct,
                        frozenQuery = frozenFilter?.first,
                        isFrozenLayer = isFrozenLayer
                    )
                }
                else -> {
                    MailListPane(
                        state = state,
                        listState = mailListState,
                        isAdmin = isAdmin,
                        onRefresh = {
                            when (effectiveFolder) {
                                DrawerFolder.UNKNOWN_MAILS -> viewModel.refreshUnknownMails(isPullRefresh = true)
                                DrawerFolder.TRASH, DrawerFolder.SPAM -> {
                                    viewModel.refreshStateFolder(effectiveFolder, isPullRefresh = true)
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
                            if (effectiveFolder == DrawerFolder.TRASH || effectiveFolder == DrawerFolder.SPAM) onRequestPermDeleteMail(mail)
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
                        onSelectMailboxFilter = onChipMailbox,
                        swipeResetSignal = swipeResetSignal,
                        effectiveFolder = effectiveFolder,
                        effectiveMailboxFilter = effectiveMailboxFilter,
                        swipeLinePct = swipeLinePct,
                        isFrozenLayer = isFrozenLayer,
                        frozenFilter = frozenFilter
                    )
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .animateContentSize(animationSpec = tween(180))
            ) {
                if (!(state.isSelectionMode && !isFrozenLayer)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                top = 14.dp,
                                end = JmailTokens.current.pd16,
                                bottom = if (snackbarHostState.currentSnackbarData != null) 0.dp else JmailTokens.current.pd16
                            ),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        if (isMailboxTab) {
                            ExtendedFloatingActionButton(
                                onClick = onOpenCreateDialog,
                                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                                text = { Text("新建邮箱") },
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                shape = JmailTokens.current.sRd16
                            )
                        } else {
                            ExtendedFloatingActionButton(
                                onClick = { viewModel.openCompose() },
                                expanded = fabExpanded,
                                icon = { Icon(Icons.Default.Edit, contentDescription = "写邮件") },
                                text = { Text("写邮件") },
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                shape = JmailTokens.current.sRd16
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

// T1 区域高亮共享色与画法(主列表闸门反馈与滑动分界线设置页拖动反馈共用此一处来源)。
internal val SwipeZoneGlowColor = Color(0f, 190f / 255f, 1f)

internal fun DrawScope.drawSwipeZoneFeedback(stripW: Float, pullPx: Float, alpha: Float) {
    val cap = 56.dp.toPx()
    val bulge = if (pullPx > 0f) cap * (1f - 1f / (0.55f * pullPx / cap + 1f)) * alpha else 0f
    val edge = stripW + bulge
    if (edge <= 0f) return
    drawPath(
        path = Path().apply {
            moveTo(0f, 0f)
            lineTo(stripW, 0f)
            if (bulge > 0f) cubicTo(edge, size.height * 0.3f, edge, size.height * 0.7f, stripW, size.height) else lineTo(stripW, size.height)
            lineTo(0f, size.height)
            close()
        },
        brush = Brush.horizontalGradient(
            colorStops = arrayOf(
                0f to SwipeZoneGlowColor.copy(alpha = 0.16f * alpha),
                0.85f * stripW / edge to SwipeZoneGlowColor.copy(alpha = 0.16f * alpha),
                1f to SwipeZoneGlowColor.copy(alpha = 0f)
            ),
            startX = 0f,
            endX = edge
        )
    )
}

// T1 区域反馈层(修改 19.3):闸门认领期间在内容区全高绘制左条淡亮——顶栏(普通态搜索栏/多选态计数栏)、
// 全选行与列表一整片贯穿,宽度为分界线百分比,青蓝平匀淡亮标出触控区范围、临近分界线羽化淡出、不带亮边线;仅绘制、无手势修饰,不拦截触摸。
// 当前页页键:邮箱列表标签优先,其余按文件夹(挂载点与反馈层共用,防取值分叉)
private fun swipeLinePageKey(folder: DrawerFolder, isMailboxTab: Boolean): String = when {
    isMailboxTab -> SessionStore.SL_MAILBOXES
    folder == DrawerFolder.SENT -> SessionStore.SL_SENT
    folder == DrawerFolder.STARRED -> SessionStore.SL_STARRED
    folder == DrawerFolder.SPAM -> SessionStore.SL_SPAM
    folder == DrawerFolder.TRASH -> SessionStore.SL_TRASH
    folder == DrawerFolder.UNKNOWN_MAILS -> SessionStore.SL_UNKNOWN_MAILS
    else -> SessionStore.SL_ALL_MAIL
}

@Composable
private fun AutoLoadMore(st: LazyListState, on: Boolean, load: () -> Unit) {
    val cb by rememberUpdatedState(load); val en by rememberUpdatedState(on)
    LaunchedEffect(st) { var hit = -1; snapshotFlow { st.layoutInfo.let { it.totalItemsCount to (it.visibleItemsInfo.lastOrNull()?.index ?: -1) } }.collect { (n, i) -> if (n > 0 && i >= n - 5) { if (en && hit != n) { hit = n; cb() } } else if (i < n - 6) hit = -1 } }
}

@Composable
private fun SwipeZoneFeedbackOverlay(zoneActive: MutableState<Boolean>, linePercent: Int, drawerState: FollowDrawerState) {
    val fade = animateFloatAsState(if (zoneActive.value) 1f else 0f, tween(300))
    val vis by remember(zoneActive, fade) { derivedStateOf { zoneActive.value || fade.value > 0f } }
    if (vis) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawSwipeZoneFeedback(stripW = size.width * linePercent / 100f, pullPx = drawerState.offset, alpha = if (zoneActive.value) 1f else fade.value)
                }
        )
    }
}

@Composable
internal fun SwipeZoneFeedbackLayer(zoneActive: MutableState<Boolean>, linePercent: Int, drawerState: FollowDrawerState, content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        content()
        SwipeZoneFeedbackOverlay(zoneActive = zoneActive, linePercent = linePercent, drawerState = drawerState)
    }
}

// 滑动分区闸门(各列表唯一判定点,挂 LazyColumn,Initial pass 先于行手势):
// 起手落点在分界线左侧且右向横滑过系统阈值 -> 认领并截断本手势(行不再收到滑动),之后每笔位移直接喂
// 自研抽屉宿主(FollowDrawerState.dispatchDrag)跟手呼出,松手按速度 settle 定去留,反向拖回跟随收回;
// 多选模式 blockOnly 时只截断不驱动(防误呼抽屉);
// 右区起手/纵滑/左滑/点击/长按一律不干预,行滑动与列表滚动保持现行仲裁;
// 认领期间(含 blockOnly)置位共享 zoneActive,由内容层 SwipeZoneFeedbackLayer 全高绘制 T1 区域反馈(顶栏到列表底整片淡亮),手势结束即灭。
@Composable
internal fun Modifier.swipeDrawerZone(linePercent: Int, blockOnly: Boolean, drawerState: FollowDrawerState, zoneActive: MutableState<Boolean>, scrolling: () -> Boolean = { false }, veto: () -> Boolean = { false }): Modifier {
    val scope = rememberCoroutineScope()
    val latestScrolling by rememberUpdatedState(scrolling)
    val latestVeto by rememberUpdatedState(veto)
    DisposableEffect(drawerState) { onDispose { drawerState.endGateDrag() } }
    return pointerInput(linePercent, blockOnly, drawerState) {
        awaitPointerEventScope {
            while (true) {
                val down = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.changedToDown() } ?: continue
                // 最左 16px 是系统安全带(ken 定):从这条带起手的滑归系统返回/预返回,闸门不接;热区线位与高亮不变
                if (latestScrolling() || down.position.x < 16f || down.position.x >= size.width * linePercent / 100f) continue
                val pid = down.id
                var dx = 0f
                var dy = 0f
                var fired = false
                var done = false
                var settled = false
                val seg = LastSegmentVelocity()
                var cumX = 0f
                seg.add(down.uptimeMillis, 0f)
                try {
                    while (!done) {
                        val ev = awaitPointerEvent(PointerEventPass.Initial)
                        val ch = ev.changes.firstOrNull { it.id == pid } ?: break
                        if (fired) ev.changes.forEach { if (it.id != pid) it.consume() }
                        cumX += ch.positionChange().x
                        seg.add(ch.uptimeMillis, cumX)
                        if (fired) {
                            if (!blockOnly) drawerState.dispatchDrag(ch.positionChange().x)
                            ch.consume()
                        } else {
                            val d = ch.positionChange(); dx += d.x; dy += d.y
                            val s = viewConfiguration.touchSlop
                            if (dx * dx + dy * dy >= s * s) {
                                if (dx > 0f && abs(dy) <= CONE_TAN * dx) {
                                    if (latestScrolling() || latestVeto()) break
                                    fired = true; zoneActive.value = true
                                    if (!blockOnly) drawerState.dispatchDrag(dx)
                                    ch.consume()
                                } else break
                            }
                        }
                        if (!ch.pressed) done = true
                    }
                    if (fired && !blockOnly) {
                        settled = true
                        val velocityX = seg.velocity()
                        scope.launch { drawerState.settleDrag(velocityX) }
                    }
                } finally {
                    drawerState.endGateDrag()
                    if (fired && !blockOnly && !settled) scope.launch { drawerState.settleDrag(0f) }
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
    swipeResetSignal: Int = 0,
    effectiveFolder: DrawerFolder = state.drawerFolder,
    effectiveMailboxFilter: String? = state.activeMailboxFilter,
    swipeLinePct: Int = state.swipeLinePercentFor(swipeLinePageKey(effectiveFolder, false)),
    isFrozenLayer: Boolean = false,
    frozenFilter: Triple<String, MailQuickFilter, Boolean>? = null
) {
    val effQ = frozenFilter?.first ?: state.mailSearchQuery
    val effF = frozenFilter?.second ?: state.quickFilter
    val effBar = frozenFilter?.third ?: state.showFilterBar
    val effectiveSel = state.isSelectionMode && !isFrozenLayer
    val isUnknownFolder = effectiveFolder == DrawerFolder.UNKNOWN_MAILS
    val isTrashFolder = effectiveFolder == DrawerFolder.TRASH
    val isSpamFolder = effectiveFolder == DrawerFolder.SPAM
    val liveFs = when (effectiveFolder) {
        DrawerFolder.UNKNOWN_MAILS -> MailFolderState(state.unknownMails, state.unknownMailsTotal, state.unknownMailsLoading, state.unknownMailsRefreshing, state.unknownMailsLoadingMore, state.unknownMailsHasMore, state.unknownMailsError)
        DrawerFolder.TRASH -> state.trashState
        DrawerFolder.SPAM -> state.spamState
        else -> if (effectiveMailboxFilter == null) state.allMailState else MailFolderState(state.mails, state.mailsTotal, state.mailsLoading, state.mailsRefreshing, state.mailsLoadingMore, state.mailsHasMore, state.mailError)
    }
    var snap by remember(effectiveFolder, effectiveMailboxFilter) { mutableStateOf(liveFs to state.filteredMailsFor(effectiveFolder, effectiveMailboxFilter, effQ, effF)) }
    val (fs, mails) = if (isFrozenLayer) snap else {
        val liveM = remember(state, effectiveFolder, effectiveMailboxFilter, effQ, effF) { state.filteredMailsFor(effectiveFolder, effectiveMailboxFilter, effQ, effF) }
        SideEffect { snap = liveFs to liveM }
        liveFs to liveM
    }
    val isRefreshing = fs.refreshing
    val isLoading = fs.loading
    val isLoadingMore = fs.loadingMore
    val hasMore = fs.hasMore
    val errMsg = fs.error
    val rawListEmpty = fs.mails.isEmpty()
    val totalCount = fs.total
    val allSelected = mails.isNotEmpty() && mails.all { it.id in state.selectedMailIds }
    var mailboxFilterMenuExpanded by remember { mutableStateOf(false) }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (effectiveSel) {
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
            } else if (effBar) {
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
                            val label = effectiveMailboxFilter?.substringBefore("@")?.let { "邮箱: $it" } ?: "收件邮箱"
                            GmailCompactFilterChip(
                                label = label,
                                selected = effectiveMailboxFilter != null,
                                showDropdownArrow = true,
                                onClick = { mailboxFilterMenuExpanded = true }
                            )
                            JmailDropdownMenu(
                                expanded = mailboxFilterMenuExpanded,
                                onDismissRequest = { mailboxFilterMenuExpanded = false }
                            ) {
                                JmailDropdownMenuItem(
                                    text = "全部邮箱",
                                    selected = effectiveMailboxFilter == null,
                                    onClick = {
                                        mailboxFilterMenuExpanded = false
                                        onSelectMailboxFilter(null)
                                    }
                                )
                                state.addresses.forEach { addr ->
                                    JmailMenuDivider()
                                    JmailDropdownMenuItem(
                                        text = "${addr.name} (${addr.mailCount})",
                                        selected = addr.name == effectiveMailboxFilter,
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
                        selected = effF == MailQuickFilter.ALL,
                        onClick = { onQuickFilterChange(MailQuickFilter.ALL) }
                    )
                    GmailCompactFilterChip(
                        label = "仅未读",
                        selected = effF == MailQuickFilter.UNREAD,
                        onClick = { onQuickFilterChange(MailQuickFilter.UNREAD) }
                    )
                    GmailCompactFilterChip(
                        label = "含附件",
                        selected = effF == MailQuickFilter.HAS_ATTACHMENT,
                        onClick = { onQuickFilterChange(MailQuickFilter.HAS_ATTACHMENT) }
                    )
                }
            }

            AutoLoadMore(listState, !isFrozenLayer && hasMore && !isLoading && !isLoadingMore, onLoadMore)
            when {
                isLoading && rawListEmpty -> {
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
                            .swipeDrawerZone(swipeLinePct, effectiveSel, drawerState, zoneActive) { listState.isScrollInProgress }
                    ) {
                        item(key = "section_header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val headerTitle = when (effectiveFolder) {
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
                                if (isTrashFolder && state.trashState.mails.isNotEmpty() && !effectiveSel) {
                                    Text(
                                        text = if (state.emptyingTrash) "清空中..." else "清空垃圾箱",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (state.emptyingTrash) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                                        modifier = Modifier
                                            .clip(JmailTokens.current.sRd10)
                                            .clickable(enabled = !state.emptyingTrash) { onRequestEmptyTrash() }
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                if (!effectiveSel) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(JmailTokens.current.sRd10)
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
                                            text = if (effBar) "隐藏筛选" else "筛选",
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
                                            effectiveFolder == DrawerFolder.STARRED -> "暂无星标邮件，点击卡片右侧星标即可收藏"
                                            effectiveFolder == DrawerFolder.SPAM -> "暂无垃圾邮件"
                                            effectiveFolder == DrawerFolder.TRASH -> "垃圾箱为空"
                                            effectiveFolder == DrawerFolder.UNKNOWN_MAILS -> "暂无未知收件人邮件"
                                            effQ.isNotBlank() || effF != MailQuickFilter.ALL ->
                                                "当前已加载页中未找到匹配邮件"
                                            else -> "暂无邮件"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (hasMore && (effQ.isNotBlank() || effF != MailQuickFilter.ALL)) {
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
                                    isStarred = mail.id in state.starredIds,
                                    isSelected = effectiveSel && mail.id in state.selectedMailIds,
                                    isSelectionMode = effectiveSel,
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
                                                if (effQ.isNotBlank()) "加载更多以继续查找"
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
    zoneActive: MutableState<Boolean>,
    swipeLinePct: Int = state.swipeLinePercentFor(SessionStore.SL_SENT),
    frozenQuery: String? = null,
    isFrozenLayer: Boolean = false
) {
    var snap by remember { mutableStateOf(state) }
    if (!isFrozenLayer) SideEffect { snap = state }
    val s = if (isFrozenLayer) snap else state
    val items = remember(s) { s.filteredSendboxMails }
    val sentSt = rememberLazyListState(); AutoLoadMore(sentSt, !isFrozenLayer && s.sendboxHasMore && !s.sendboxLoading && !s.sendboxLoadingMore, onLoadMore)
    PullToRefreshBox(
        isRefreshing = s.sendboxRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            s.sendboxLoading && s.sendboxMails.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            !s.sendboxError.isNullOrBlank() && s.sendboxMails.isEmpty() -> {
                ErrorEmptyState(message = s.sendboxError, onRetry = onRefresh)
            }
            items.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if ((frozenQuery ?: state.mailSearchQuery).isNotBlank()) "未找到匹配的已发邮件" else "服务端暂无已发邮件记录",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> {
                LazyColumn(
                    state = sentSt, contentPadding = PaddingValues(bottom = 88.dp, top = 4.dp),
                    modifier = Modifier.fillMaxSize().swipeDrawerZone(swipeLinePct, false, drawerState, zoneActive) { sentSt.isScrollInProgress }
                ) {
                    item(key = "sent_header") {
                        Text(
                            text = "已发送（服务端）· 共 ${s.sendboxTotal} 封",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                    items(items, key = { it.id }) { item ->
                        Surface(
                            shape = JmailTokens.current.sRd16,
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                                .clip(JmailTokens.current.sRd16)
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
                    if (s.sendboxHasMore) {
                        item(key = "load_more_sendbox") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (s.sendboxLoadingMore) {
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
            MyTopAppBar(
                title = "已发邮件",
                onBack = onBack,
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
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = item.subject,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                shape = JmailTokens.current.sRd10,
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
                        shape = JmailTokens.current.sRd10,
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
    viewModel: JmailViewModel,
    snackbarHostState: SnackbarHostState,
    initialScrollTarget: SettingsDestination? = null,
    onConsumeScrollTarget: () -> Unit = {},
    onBack: () -> Unit,
    onUpdatePreferences: (AppPreferences) -> Unit,
    onClearAttachmentCache: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = state.appPreferences
    val scrollState = rememberScrollState()
    val sectionOffsets = remember { mutableMapOf<SettingsDestination, Int>() }
    val accountId = remember(state.session) { viewModel.currentBackupAccountId() }
    val timeFmt = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }

    var pendingImportPayload by remember { mutableStateOf<String?>(null) }
    var pendingImportPreview by remember { mutableStateOf<SettingsImportPreview?>(null) }
    var pendingImportSource by remember { mutableStateOf("") }
    var showCloudListDialog by remember { mutableStateOf(false) }
    var showCloudUrlDialog by remember { mutableStateOf(false) }
    var cloudUrlDraft by remember { mutableStateOf(state.cloudBackupUrl) }
    var cloudUrlError by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val payload = viewModel.exportSettingsJson()
        scope.launch {
            val res = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { it.write(payload.toByteArray(Charsets.UTF_8)); it.flush() }
                        ?: error("无法打开写入流")
                }
            }
            viewModel.notifySettingsMessage(res.fold({ "已导出本地设置文件" }, { "本地导出失败：${it.message ?: "写入异常"}" }))
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val res = withContext(Dispatchers.IO) {
                runCatching {
                    val maxBytes = 512 * 1024
                    context.contentResolver.openInputStream(uri)?.use { ins ->
                        val buf = java.io.ByteArrayOutputStream()
                        val chunk = ByteArray(8192)
                        var total = 0
                        while (true) {
                            val n = ins.read(chunk)
                            if (n <= 0) break
                            total += n
                            require(total <= maxBytes) { "文件过大（超过 512 KB）" }
                            buf.write(chunk, 0, n)
                        }
                        buf.toString("UTF-8")
                    } ?: error("无法读取所选文件")
                }
            }
            res.onSuccess { raw ->
                viewModel.previewSettingsImport(raw).onSuccess { preview ->
                    pendingImportPayload = raw; pendingImportPreview = preview; pendingImportSource = "本地文件"
                }.onFailure { viewModel.notifySettingsMessage("文件校验失败：${it.message ?: "格式无效"}，已保持原设置") }
            }.onFailure { viewModel.notifySettingsMessage("读取本地文件失败：${it.message ?: "无法读取"}") }
        }
    }

    LaunchedEffect(initialScrollTarget) {
        val target = initialScrollTarget ?: return@LaunchedEffect
        withFrameNanos {}
        sectionOffsets[target]?.let { scrollState.animateScrollTo(it) }
        onConsumeScrollTarget()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { JmailSnackbarHost(snackbarHostState) },
        topBar = {
            MyTopAppBar(
                title = "设置",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card 1: Display & Reading preferences
            Surface(
                shape = JmailTokens.current.sRd16,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { sectionOffsets[SettingsDestination.APPEARANCE] = it.positionInParent().y.toInt() }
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

            // Card 2: Settings local & cloud backup / import / export (4 items)
            Surface(
                shape = JmailTokens.current.sRd16, color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().onGloballyPositioned { sectionOffsets[SettingsDestination.BACKUP_SYNC] = it.positionInParent().y.toInt() }
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("设置导入导出与云端备份", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Row(
                                modifier = Modifier
                                    .clip(JmailTokens.current.sRd6)
                                    .clickable(enabled = !state.cloudBackupBusy) {
                                        cloudUrlDraft = state.cloudBackupUrl
                                        cloudUrlError = null
                                        showCloudUrlDialog = true
                                    }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = state.cloudBackupUrl,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "编辑云端备份链接",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                        if (state.cloudBackupBusy) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SettingsBackupActionTile("本地导入", Icons.Default.Download, !state.cloudBackupBusy, { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) }, Modifier.weight(1f))
                        SettingsBackupActionTile("本地导出", Icons.Default.Upload, !state.cloudBackupBusy, { exportLauncher.launch("jmail-settings-${SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())}.json") }, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SettingsBackupActionTile("云端导入", Icons.Default.CloudDownload, !state.cloudBackupBusy, { showCloudListDialog = true; viewModel.loadCloudBackupList() }, Modifier.weight(1f))
                        SettingsBackupActionTile("云端备份", Icons.Default.CloudUpload, !state.cloudBackupBusy, { viewModel.uploadCloudBackup() }, Modifier.weight(1f))
                    }
                }
            }

            // Card 3: Cache management
            Surface(
                shape = JmailTokens.current.sRd16, color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().onGloballyPositioned { sectionOffsets[SettingsDestination.CACHE] = it.positionInParent().y.toInt() }.clip(JmailTokens.current.sRd16).clickable(onClick = onClearAttachmentCache)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CleaningServices, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("清理附件缓存", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text("清理打开或分享附件时写入本机的临时文件", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Card 4: Site announcement & server info
            Surface(
                shape = JmailTokens.current.sRd16, color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().onGloballyPositioned { sectionOffsets[SettingsDestination.SERVER_INFO] = it.positionInParent().y.toInt() }
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("服务器与站点信息", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text("应用版本：Jmail v1.1.0 (com.jpedu.mail)", style = MaterialTheme.typography.bodySmall)
                    Text("接口地址：${state.session.baseUrl}", style = MaterialTheme.typography.bodySmall)
                    Text("可用域名：${state.availableDomains.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                    state.openSettings?.adminContact?.takeIf { it.isNotBlank() }?.let { Text("管理员联系：$it", style = MaterialTheme.typography.bodySmall) }
                    state.openSettings?.announcement?.takeIf { it.isNotBlank() }?.let { ann ->
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(shape = JmailTokens.current.sRd10, color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                            Text("站点公告：${ann.replace(Regex("<[^>]+>"), "").trim()}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                        }
                    }
                }
            }
        }
    }

    if (showCloudUrlDialog) {
        val cs = MaterialTheme.colorScheme
        val tk = JmailTokens.current
        JmailDialog(onDismiss = { showCloudUrlDialog = false }) {
            Text("编辑云端备份链接", fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface)
            Spacer(Modifier.height(4.dp))
            Text("云端备份与云端导入均使用此上传地址", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            Spacer(Modifier.height(14.dp))
            JmailThemeTextField(
                value = cloudUrlDraft,
                onValueChange = { cloudUrlDraft = it; cloudUrlError = null },
                placeholder = CloudBackupClient.DEFAULT_BASE_URL,
                supportingText = cloudUrlError,
                isError = cloudUrlError != null,
                singleLine = false,
                maxLines = 3,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                containerColor = cs.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text(
                    text = "恢复默认链接",
                    style = MaterialTheme.typography.labelMedium,
                    color = cs.primary,
                    modifier = Modifier
                        .clip(tk.sRd6)
                        .clickable {
                            cloudUrlDraft = CloudBackupClient.DEFAULT_BASE_URL
                            cloudUrlError = null
                        }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = CircleShape, color = cs.surface, border = BorderStroke(1.dp, cs.outlineVariant),
                    modifier = Modifier.weight(1f).height(44.dp).clip(CircleShape).clickable { showCloudUrlDialog = false }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("取消", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface)
                    }
                }
                Surface(
                    shape = CircleShape, color = cs.primary,
                    modifier = Modifier.weight(1f).height(44.dp).clip(CircleShape).clickable {
                        viewModel.saveCloudBackupUrl(cloudUrlDraft)
                            .onSuccess { showCloudUrlDialog = false }
                            .onFailure { cloudUrlError = it.message ?: "链接格式无效" }
                    }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("保存", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = cs.onPrimary)
                    }
                }
            }
        }
    }

    if (showCloudListDialog) {
        val cs = MaterialTheme.colorScheme
        val tk = JmailTokens.current
        JmailDialog(onDismiss = { showCloudListDialog = false }) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Surface(shape = tk.sRd16, color = cs.secondaryContainer, modifier = Modifier.size(48.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.CloudDownload, null, tint = cs.primary, modifier = Modifier.size(24.dp))
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text("选择云端备份", fontSize = 20.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface)
                    Spacer(Modifier.height(3.dp))
                    Text(accountId, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.height(20.dp))
            when {
                state.cloudBackupListLoading -> Box(Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(26.dp), strokeWidth = 2.dp, color = cs.primary)
                }
                state.cloudBackupError != null -> Text(state.cloudBackupError, style = MaterialTheme.typography.bodySmall, color = cs.error, modifier = Modifier.padding(vertical = 8.dp))
                state.cloudBackupItems.isEmpty() -> Text("云端暂无该账号的备份记录", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, modifier = Modifier.padding(vertical = 8.dp))
                else -> {
                    Column(Modifier.fillMaxWidth().heightIn(max = 260.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        state.cloudBackupItems.forEachIndexed { idx, item ->
                            val isLatest = idx == 0
                            val lbl = if (item.timestampMs > 0L) timeFmt.format(Date(item.timestampMs)) else item.key
                            Surface(
                                shape = tk.sRd18,
                                color = if (isLatest) cs.secondaryContainer else cs.surface,
                                border = if (isLatest) null else BorderStroke(1.dp, cs.outlineVariant),
                                modifier = Modifier.fillMaxWidth().clip(tk.sRd18).clickable(enabled = !state.cloudBackupBusy) {
                                    viewModel.fetchCloudBackupForPreview(item.key) { raw, prev ->
                                        showCloudListDialog = false; pendingImportPayload = raw; pendingImportPreview = prev; pendingImportSource = "云端备份"
                                    }
                                }
                            ) {
                                Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Box(Modifier.size(9.dp).clip(CircleShape).background(if (isLatest) cs.primary else cs.outlineVariant))
                                    Column(Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(lbl, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold, color = if (isLatest) cs.onSecondaryContainer else cs.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                            if (isLatest) {
                                                Box(Modifier.clip(CircleShape).background(cs.primary).padding(horizontal = 8.dp, vertical = 2.dp)) {
                                                    Text("最新", fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Bold, color = cs.onPrimary)
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(3.dp))
                                        Text("${item.size} B", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                                    }
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = cs.onSurfaceVariant, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("点任意一条预览并恢复该备份", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = CircleShape, color = cs.surface, border = BorderStroke(1.dp, cs.outlineVariant),
                    modifier = Modifier.weight(1f).height(44.dp).clip(CircleShape).clickable { showCloudListDialog = false }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("关闭", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface)
                    }
                }
                Surface(
                    shape = CircleShape, color = if (state.cloudBackupListLoading) cs.primary.copy(alpha = 0.6f) else cs.primary,
                    modifier = Modifier.weight(1f).height(44.dp).clip(CircleShape).clickable(enabled = !state.cloudBackupListLoading) { viewModel.loadCloudBackupList() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("刷新", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = cs.onPrimary)
                    }
                }
            }
        }
    }

    val preview = pendingImportPreview; val rawPayload = pendingImportPayload
    if (preview != null && rawPayload != null) {
        val cs = MaterialTheme.colorScheme
        val tk = JmailTokens.current
        val ts = preview.exportedAt?.let { timeFmt.format(Date(it)) } ?: "未记录"
        val isCloud = pendingImportSource.contains("云端")
        val dismissPreview = { pendingImportPayload = null; pendingImportPreview = null }
        JmailDialog(onDismiss = dismissPreview) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Surface(shape = tk.sRd16, color = cs.secondaryContainer, modifier = Modifier.size(48.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(if (isCloud) Icons.Default.CloudDownload else Icons.Default.Download, null, tint = cs.primary, modifier = Modifier.size(24.dp))
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text("导入预览", fontSize = 20.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface)
                    Spacer(Modifier.height(3.dp))
                    Text("$pendingImportSource · v${preview.schemaVersion}", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.height(18.dp))
            Surface(shape = tk.sRd16, color = cs.surface, border = BorderStroke(1.dp, cs.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("导出时间", fontSize = 13.sp, lineHeight = 18.sp, color = cs.onSurfaceVariant)
                        Text(ts, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium, color = cs.onSurface)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                        Text("包含模块", fontSize = 13.sp, lineHeight = 19.sp, color = cs.onSurfaceVariant)
                        Spacer(Modifier.width(12.dp))
                        Text(preview.sections.joinToString("、"), fontSize = 13.sp, lineHeight = 19.sp, fontWeight = FontWeight.Medium, color = cs.onSurface, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("设置项数", fontSize = 13.sp, lineHeight = 18.sp, color = cs.onSurfaceVariant)
                        Text("共 ${preview.totalKeys} 项（变更 ${preview.changedKeys} 项）", fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold, color = if (preview.changedKeys > 0) cs.primary else cs.onSurface)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("凭据与设备圆角不受影响，导入后可一键撤销。", fontSize = 12.5.sp, lineHeight = 19.sp, color = cs.onSurfaceVariant)
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = CircleShape, color = cs.surface, border = BorderStroke(1.dp, cs.outlineVariant),
                    modifier = Modifier.weight(1f).height(44.dp).clip(CircleShape).clickable(onClick = dismissPreview)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("取消", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface)
                    }
                }
                Surface(
                    shape = CircleShape, color = cs.primary,
                    modifier = Modifier.weight(1f).height(44.dp).clip(CircleShape).clickable {
                        val src = pendingImportSource; dismissPreview()
                        viewModel.commitSettingsImport(rawPayload, src)
                    }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("确认导入", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = cs.onPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsBackupActionTile(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        shape = JmailTokens.current.sRd12, color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (enabled) 0.7f else 0.35f),
        modifier = modifier.height(44.dp).clip(JmailTokens.current.sRd12).clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun DrawerSettingsSearchBar(query: String, onQueryChange: (String) -> Unit, onClear: () -> Unit, onSettingsClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().imePadding().padding(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f), modifier = Modifier.size(44.dp).clip(CircleShape).clickable(onClickLabel = "设置", onClick = onSettingsClick)) {
            Box(contentAlignment = Alignment.Center) { DrawerLineIcon(DrawerIconKind.GEAR, MaterialTheme.colorScheme.onSurfaceVariant, 21.dp) }
        }
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f), modifier = Modifier.weight(1f).height(44.dp)) {
            Row(Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) Text("搜索设置", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    BasicTextField(
                        value = query, onValueChange = onQueryChange, singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (query.isNotEmpty()) IconButton(onClick = onClear, modifier = Modifier.size(28.dp)) { Icon(Icons.Default.Clear, "清空搜索", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(17.dp)) }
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
private fun AccountRoleBadge(text: String, modifier: Modifier = Modifier) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val badgeBg = if (dark) {
        Brush.verticalGradient(listOf(Color(0xFF213C63), Color(0xFF162B47)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFF3F8FF), Color(0xFFD6E6FF)))
    }
    val badgeBorder = if (dark) Color(0xFF4A7BB8) else Color(0xFFA9C8FA)
    val badgeText = if (dark) Color(0xFFE5F0FF) else Color(0xFF0E1B2E)
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(badgeBg)
            .border(0.8.dp, badgeBorder, CircleShape)
            .padding(horizontal = 10.dp, vertical = 2.5.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.5.sp,
            lineHeight = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = badgeText,
            maxLines = 1
        )
    }
}

@Composable
private fun AccountIdentityColumn(
    name: String,
    email: String,
    badgeLabel: String? = null,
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
        if (!badgeLabel.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            AccountRoleBadge(badgeLabel)
        }
    }
}

@Composable
private fun JBrandBadgeIcon(sizeDp: androidx.compose.ui.unit.Dp = 22.dp) {
    val cs = MaterialTheme.colorScheme
    val bgBrush = Brush.linearGradient(listOf(cs.primary, cs.primary.copy(alpha = 0.86f)))
    val ink = cs.onPrimary
    Canvas(modifier = Modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val cr = w * 0.30f
        drawRoundRect(brush = bgBrush, cornerRadius = CornerRadius(cr, cr))
        val inset = 0.5.dp.toPx()
        drawRoundRect(
            color = ink.copy(alpha = 0.18f),
            topLeft = Offset(inset, inset),
            size = Size(w - inset * 2f, h - inset * 2f),
            cornerRadius = CornerRadius((cr - inset).coerceAtLeast(0f), (cr - inset).coerceAtLeast(0f)),
            style = Stroke(width = 0.7.dp.toPx())
        )
        val path = Path().apply {
            moveTo(w * 0.60f, h * 0.25f)
            lineTo(w * 0.60f, h * 0.58f)
            arcTo(Rect(w * 0.32f, h * 0.43f, w * 0.60f, h * 0.73f), 0f, 155f, false)
        }
        drawPath(path, ink, style = Stroke(width = w * 0.125f, cap = StrokeCap.Round, join = StrokeJoin.Round))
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
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            MyTopAppBar(title = title, onBack = onBack)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun AccountPanelDialog(
    state: JmailUiState,
    avatarLabel: String,
    accountsExpanded: Boolean,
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
    val toggleExp = { onAccountsExpandedChange(!accountsExpanded) }
    val heroName = if (isAdmin) "管理员账号" else state.session.currentAddress.substringBefore("@").ifBlank { "单邮箱凭据" }
    val heroEmail = if (isAdmin) formatAccountHost(state.session.baseUrl) else state.session.currentAddress.ifBlank { formatAccountHost(state.session.baseUrl) }
    val gapColor = MaterialTheme.colorScheme.background
    val arrowRotation = animateFloatAsState(
        targetValue = if (accountsExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "accountsArrowRotation"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gapColor)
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
                shape = JmailTokens.current.sRd28,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 100.dp)
                                .clickable(onClick = toggleExp)
                                .padding(start = 16.dp, top = if (isAdmin) 20.dp else 16.dp, end = 16.dp, bottom = 16.dp),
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
                            AccountIdentityColumn(heroName, heroEmail, null, Modifier.weight(1f))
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
                                            .graphicsLayer { rotationZ = arrowRotation.value }
                                    )
                                }
                            }
                        }
                        if (isAdmin) {
                            AccountRoleBadge(
                                text = "Admin",
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 10.dp, end = 16.dp)
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                            .height(44.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onOpenAccountSettings)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            JBrandBadgeIcon(22.dp)
                            Spacer(modifier = Modifier.width(9.dp))
                            Text(
                                text = "管理您的 JMAIL 账户",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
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


                }
            }

            if (isAdmin) { Spacer(Modifier.height(12.dp)); AdminStorageCard(state.adminStorage, state.adminStatisticsLoading) }

            Spacer(modifier = Modifier.height(12.dp))

            // Card 3: Real server statistics (Admin) or send balance (JWT)
            Surface(
                shape = JmailTokens.current.sRd28,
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
                            StatsRefreshButton(loading = state.adminStatisticsLoading, onClick = onRefreshStats)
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
                                shape = JmailTokens.current.sRd16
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

private fun fmtBytes(b: Long): String {
    if (b <= 0L) return "0 B"
    val u = arrayOf("B", "KB", "MB", "GB", "TB"); var v = b.toDouble(); var i = 0
    while (v >= 1024.0 && i < 4) { v /= 1024.0; i++ }
    return String.format(Locale.US, if (v >= 100) "%.0f %s" else if (v >= 10) "%.1f %s" else "%.2f %s", v, u[i])
}
@Composable
private fun AdminStorageCard(st: AdminStorageInfo?, loading: Boolean) {
    val lim = st?.limit?.takeIf { it > 0L }; val pct = if (st != null && lim != null) st.used * 100.0 / lim else null
    val cs = MaterialTheme.colorScheme; val ty = MaterialTheme.typography
    val bar = when { pct == null -> cs.primary; pct >= 90 -> cs.error; pct >= 75 -> Color(0xFFE37400); else -> cs.primary }
    Surface(shape = JmailTokens.current.sRd28, color = cs.surface, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(imageVector = Icons.Default.Cloud, contentDescription = null, modifier = Modifier.size(20.dp), tint = bar)
                Text(text = "全站 D1 存储", modifier = Modifier.weight(1f), color = cs.onSurface, style = ty.titleSmall)
                Text(text = pct?.let { String.format(Locale.US, "%.1f%%", it) } ?: if (st != null) "未设套餐" else if (loading) "获取中..." else "暂不可用", color = if (pct != null) bar else cs.onSurfaceVariant, style = ty.labelMedium)
            }
            if (st != null && lim != null && pct != null) {
                LinearProgressIndicator(progress = { (pct / 100.0).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape), color = bar, trackColor = cs.surfaceVariant)
                Text(text = "已用 ${fmtBytes(st.used)} / ${fmtBytes(lim)} (${if (st.plan == "paid") "Paid" else "Free"})", color = cs.onSurfaceVariant, style = ty.bodySmall)
            } else if (st != null) Text(text = "全站数据库占用：${fmtBytes(st.used)}", color = cs.onSurfaceVariant, style = ty.bodySmall)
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
                shape = JmailTokens.current.sRd28,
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
                shape = JmailTokens.current.sRd28,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(JmailTokens.current.sRd28)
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
            shape = JmailTokens.current.sRd28,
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
                AccountIdentityColumn(name, email, if (isAdmin) "Admin" else "JWT", Modifier.weight(1f))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
            shape = JmailTokens.current.sRd28,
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
        shape = JmailTokens.current.sRd10,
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

private data class DrawerGridTileData(
    val label: String,
    val badge: String?,
    val selected: Boolean,
    val onClick: () -> Unit,
    val icon: @Composable () -> Unit
)

@Composable
private fun DrawerGridTile(tile: DrawerGridTileData, modifier: Modifier = Modifier) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val brand = MaterialTheme.colorScheme.primary
    val bg = when {
        tile.selected -> brand.copy(alpha = if (dark) 0.18f else 0.10f)
        dark -> Color(0xFF23272F)
        else -> Color(0xFFF4F6F8)
    }
    val labelColor = when {
        tile.selected -> brand
        dark -> Color(0xFFE5E7EB)
        else -> Color(0xFF1F2937)
    }
    Surface(
        shape = JmailTokens.current.sRd10,
        color = bg,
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
                    fontSize = 12.sp,
                    fontWeight = if (tile.selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!tile.badge.isNullOrBlank()) {
                val badgeBg = if (tile.selected) brand else if (dark) Color(0xFF343A46) else Color(0xFFE5E8EC)
                val badgeFg = if (tile.selected) MaterialTheme.colorScheme.onPrimary else if (dark) Color(0xFFE5E7EB) else Color(0xFF374151)
                Surface(
                    shape = JmailTokens.current.sRd10,
                    color = badgeBg,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = tile.badge,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = badgeFg,
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

private enum class DrawerIconKind {
    INBOX, STAR, SEND, DRAFT, SPAM, TRASH,
    ADD_BOX, AT_SIGN, UNKNOWN, QUOTA, STATS, USERS, SLIDERS,
    SWIPE_LINE, MODE_FULL, MODE_OVERLAY, MODE_PUSH, GEAR, REFRESH
}

private fun drawerModeIconKind(modeKey: String): DrawerIconKind = when (FollowDrawerMode.fromKey(modeKey)) {
    FullPage -> DrawerIconKind.MODE_FULL
    Push -> DrawerIconKind.MODE_PUSH
    Overlay -> DrawerIconKind.MODE_OVERLAY
}

// 统一线性圆头抽屉图标(24x24 光学栅格,统一 1.65dp 线宽,StrokeCap.Round + StrokeJoin.Round,对位 SF Symbols / Material Symbols Rounded)。
@Composable
private fun DrawerLineIcon(kind: DrawerIconKind, tint: Color, size: Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val u = this.size.minDimension / 24f
        val st = Stroke(width = 1.65.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun pt(x: Float, y: Float) = Offset(x * u, y * u)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) = drawLine(tint, pt(x1, y1), pt(x2, y2), st.width, StrokeCap.Round)
        fun arc(x: Float, y: Float, w: Float, h: Float, start: Float, sweep: Float) =
            drawArc(tint, start, sweep, false, pt(x, y), Size(w * u, h * u), style = st)
        fun rr(x: Float, y: Float, w: Float, h: Float, r: Float) =
            drawRoundRect(tint, pt(x, y), Size(w * u, h * u), CornerRadius(r * u, r * u), style = st)
        when (kind) {
            DrawerIconKind.INBOX -> {
                rr(3.2f, 5.2f, 17.6f, 13.6f, 3f)
                drawPath(Path().apply {
                    moveTo(6f * u, 8.2f * u); lineTo(12f * u, 12.6f * u); lineTo(18f * u, 8.2f * u)
                }, tint, style = st)
            }
            DrawerIconKind.STAR -> {
                drawPath(Path().apply {
                    for (i in 0 until 10) {
                        val ang = (-90.0 + i * 36.0) * PI / 180.0
                        val rad = if (i % 2 == 0) 8.6f else 4f
                        val x = (12f + rad * cos(ang).toFloat()) * u
                        val y = (12.4f + rad * sin(ang).toFloat()) * u
                        if (i == 0) moveTo(x, y) else lineTo(x, y)
                    }
                    close()
                }, tint, style = st)
            }
            DrawerIconKind.SEND -> {
                line(20.2f, 3.8f, 10.5f, 13.5f)
                drawPath(Path().apply {
                    moveTo(20.2f * u, 3.8f * u); lineTo(14f * u, 20.4f * u)
                    lineTo(10.5f * u, 13.5f * u); lineTo(3.6f * u, 10f * u); close()
                }, tint, style = st)
            }
            DrawerIconKind.DRAFT -> {
                line(11.5f, 4.5f, 6.5f, 4.5f); arc(4f, 4.5f, 5f, 5f, 180f, 90f)
                line(4f, 7f, 4f, 17.5f); arc(4f, 15f, 5f, 5f, 90f, 90f)
                line(6.5f, 20f, 17f, 20f); arc(14.5f, 15f, 5f, 5f, 0f, 90f)
                line(19.5f, 17.5f, 19.5f, 12.5f)
                drawPath(Path().apply {
                    moveTo(17.6f * u, 4.2f * u); lineTo(19.8f * u, 6.4f * u)
                    lineTo(11.8f * u, 14.4f * u); lineTo(9.2f * u, 14.8f * u)
                    lineTo(9.6f * u, 12.2f * u); close()
                }, tint, style = st)
            }
            DrawerIconKind.SPAM -> {
                drawPath(Path().apply {
                    moveTo(12f * u, 3.2f * u); lineTo(19.2f * u, 6f * u); lineTo(19.2f * u, 11.4f * u)
                    quadraticTo(19.2f * u, 16.8f * u, 12f * u, 20.6f * u)
                    quadraticTo(4.8f * u, 16.8f * u, 4.8f * u, 11.4f * u)
                    lineTo(4.8f * u, 6f * u); close()
                }, tint, style = st)
                line(12f, 8.6f, 12f, 12.8f)
                drawCircle(tint, 0.95f * u, pt(12f, 15.8f))
            }
            DrawerIconKind.TRASH -> {
                line(4.5f, 6.5f, 19.5f, 6.5f)
                drawPath(Path().apply {
                    moveTo(9.2f * u, 6.5f * u); lineTo(9.2f * u, 4.6f * u); lineTo(10.2f * u, 3.8f * u)
                    lineTo(13.8f * u, 3.8f * u); lineTo(14.8f * u, 4.6f * u); lineTo(14.8f * u, 6.5f * u)
                }, tint, style = st)
                drawPath(Path().apply {
                    moveTo(6.4f * u, 6.5f * u); lineTo(7.3f * u, 18.6f * u); lineTo(8.6f * u, 20f * u)
                    lineTo(15.4f * u, 20f * u); lineTo(16.7f * u, 18.6f * u); lineTo(17.6f * u, 6.5f * u)
                }, tint, style = st)
                line(10.2f, 10.2f, 10.5f, 16.2f); line(13.8f, 10.2f, 13.5f, 16.2f)
            }
            DrawerIconKind.ADD_BOX -> {
                drawCircle(tint, 8.5f * u, pt(12f, 12f), style = st)
                line(12f, 8.2f, 12f, 15.8f); line(8.2f, 12f, 15.8f, 12f)
            }
            DrawerIconKind.AT_SIGN -> {
                drawCircle(tint, 3.6f * u, pt(12f, 12f), style = st)
                arc(3.6f, 3.6f, 16.8f, 16.8f, 45f, 315f)
                line(20.4f, 12f, 20.4f, 13.7f)
                line(15.6f, 8.8f, 15.6f, 13.6f)
                arc(15.6f, 11.4f, 4.8f, 4.6f, 0f, 180f)
            }
            DrawerIconKind.UNKNOWN -> {
                drawCircle(tint, 8.5f * u, pt(12f, 12f), style = st)
                arc(9.2f, 7.2f, 5.6f, 5.2f, 180f, 210f)
                drawPath(Path().apply {
                    moveTo(14.4f * u, 11.1f * u); lineTo(12f * u, 12.4f * u); lineTo(12f * u, 13.6f * u)
                }, tint, style = st)
                drawCircle(tint, 0.95f * u, pt(12f, 16.3f))
            }
            DrawerIconKind.QUOTA -> {
                rr(3.2f, 5.6f, 17.6f, 12.8f, 2.8f)
                line(3.5f, 10f, 20.5f, 10f)
                line(6.8f, 14.5f, 10.8f, 14.5f)
                drawCircle(tint, 1f * u, pt(16.6f, 14.5f))
            }
            DrawerIconKind.STATS -> {
                line(6.5f, 19f, 6.5f, 13.2f); line(12f, 19f, 12f, 5.5f)
                line(17.5f, 19f, 17.5f, 9.8f); line(4f, 19f, 20f, 19f)
            }
            DrawerIconKind.USERS -> {
                drawCircle(tint, 3.1f * u, pt(9.4f, 8.4f), style = st)
                arc(3.6f, 14f, 11.6f, 9.6f, 180f, 180f)
                arc(13.8f, 6.2f, 4.4f, 4.4f, -70f, 140f)
                arc(13.2f, 14.3f, 8.2f, 8f, 265f, 85f)
            }
            DrawerIconKind.SLIDERS -> {
                for ((y, cx) in listOf(6.5f to 9f, 12f to 15.2f, 17.5f to 10.8f)) {
                    line(4f, y, cx - 2f, y); line(cx + 2f, y, 20f, y)
                    drawCircle(tint, 2f * u, pt(cx, y), style = st)
                }
            }
            DrawerIconKind.SWIPE_LINE -> {
                rr(3.5f, 5f, 17f, 14f, 3f)
                line(10f, 3.4f, 10f, 9.9f); line(10f, 14.1f, 10f, 20.6f)
                drawCircle(tint, 2.1f * u, pt(10f, 12f), style = st)
            }
            DrawerIconKind.MODE_FULL -> {
                rr(3.2f, 4.8f, 17.6f, 14.4f, 3f)
                line(16f, 5f, 16f, 19f)
                line(6.8f, 10.2f, 12.2f, 10.2f); line(6.8f, 13.8f, 12.2f, 13.8f)
            }
            DrawerIconKind.MODE_OVERLAY -> {
                rr(3.2f, 4.8f, 12.2f, 14.4f, 2.8f)
                line(6.4f, 10.2f, 11.8f, 10.2f); line(6.4f, 13.8f, 11.8f, 13.8f)
                drawPath(Path().apply {
                    moveTo(15.6f * u, 7.4f * u); lineTo(18.4f * u, 7.4f * u)
                    arcTo(Rect(Offset(16f * u, 7.4f * u), Size(4.8f * u, 4.8f * u)), -90f, 90f, false)
                    lineTo(20.8f * u, 14.2f * u)
                    arcTo(Rect(Offset(16f * u, 11.8f * u), Size(4.8f * u, 4.8f * u)), 0f, 90f, false)
                    lineTo(15.6f * u, 16.6f * u)
                }, tint, style = st)
            }
            DrawerIconKind.MODE_PUSH -> {
                drawPath(Path().apply {
                    moveTo(10.4f * u, 6.6f * u); lineTo(5.6f * u, 6.6f * u)
                    arcTo(Rect(Offset(3.2f * u, 6.6f * u), Size(4.8f * u, 4.8f * u)), -90f, -90f, false)
                    lineTo(3.2f * u, 15f * u)
                    arcTo(Rect(Offset(3.2f * u, 12.6f * u), Size(4.8f * u, 4.8f * u)), 180f, -90f, false)
                    lineTo(10.4f * u, 17.4f * u)
                }, tint, style = st)
                line(5.8f, 10.4f, 8.2f, 10.4f); line(5.8f, 13.6f, 8.2f, 13.6f)
                rr(10.6f, 4.8f, 10.2f, 14.4f, 2.8f)
            }
            DrawerIconKind.GEAR -> {
                // 设置图标定版:宽冠扁齿款(ken 确认)——八齿宽冠扁齿、齿顶对正向、中心圆 r3.7。轮廓按原图采样复刻:单齿 20 个半径值×8 齿(齿顶 9.20/齿根 7.10),表首即 0° 齿顶中心,采样相位与原图对齐
                val gearR = floatArrayOf(
                    9.20f, 9.20f, 9.20f, 9.20f, 9.19f, 8.15f, 7.11f, 7.10f, 7.10f, 7.10f, 7.10f, 7.10f, 7.10f, 7.10f, 7.11f, 8.15f, 9.19f, 9.20f, 9.20f, 9.20f
                )
                drawPath(Path().apply {
                    for (i in 0 until 160) {
                        val ang = i * (2.0 * PI / 160.0)
                        val rad = gearR[i % 20]
                        val x = (12f + rad * cos(ang).toFloat()) * u
                        val y = (12f + rad * sin(ang).toFloat()) * u
                        if (i == 0) moveTo(x, y) else lineTo(x, y)
                    }
                    close()
                }, tint, style = st)
                drawCircle(tint, 3.7f * u, pt(12f, 12f), style = st)
            }
            DrawerIconKind.REFRESH -> {
                arc(4.2f, 4.2f, 15.6f, 15.6f, 35f, 290f)
                drawPath(Path().apply {
                    moveTo(18.4f * u, 4.2f * u); lineTo(18.4f * u, 7.6f * u); lineTo(15.0f * u, 7.6f * u)
                }, tint, style = st)
            }
        }
    }
}

// 统计卡刷新按钮(账号面板与数据预览共用):统一线性圆头图标,点击真刷新并顺滑转圈(快响应亦补足整圈不闪烁)。
@Composable
private fun StatsRefreshButton(loading: Boolean, onClick: () -> Unit) {
    val angle = remember { Animatable(0f) }
    LaunchedEffect(loading) {
        if (loading) {
            while (true) {
                angle.animateTo(angle.value + 360f, tween(650, easing = LinearEasing))
                angle.snapTo(angle.value % 360f)
            }
        } else {
            val rem = angle.value % 360f
            if (rem > 1f) {
                val target = angle.value + (360f - rem)
                val dur = ((360f - rem) / 360f * 420f).toInt().coerceIn(120, 420)
                angle.animateTo(target, tween(dur, easing = FastOutSlowInEasing))
                angle.snapTo(0f)
            } else {
                angle.snapTo(0f)
            }
        }
    }
    IconButton(onClick = onClick, enabled = !loading, modifier = Modifier.size(32.dp)) {
        Box(modifier = Modifier.graphicsLayer { rotationZ = angle.value }) {
            DrawerLineIcon(
                kind = DrawerIconKind.REFRESH,
                tint = if (loading) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                size = 18.dp
            )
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
        topBar = { MyTopAppBar(title = "数据预览", onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = JmailTokens.current.sRd16,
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
                        StatsRefreshButton(loading = state.adminStatisticsLoading, onClick = onRefreshStats)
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
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { JmailSnackbarHost(hostState = snackbarHostState) },
        topBar = {
            MyTopAppBar(
                title = "发信余额总览",
                onBack = onBack,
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
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                JmailSearchPillField(
                    value = query,
                    placeholder = "按邮箱地址本地搜索",
                    onValueChange = { query = it },
                    onSearch = {},
                    onClear = { query = "" },
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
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
                                    shape = JmailTokens.current.sRd16,
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(JmailTokens.current.sRd16)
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
                                                shape = JmailTokens.current.sRd6,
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

    JmailDialog(onDismiss = { if (!saving) onDismiss() }) {
        Text("发信权限与额度", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(address, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
        if (loading) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 20.dp)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Text("正在读取当前配置...")
            }
        } else {
            Surface(
                shape = JmailTokens.current.sRd16,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth().padding(top = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("允许发信", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Switch(checked = enabled, onCheckedChange = { enabled = it }, enabled = !saving)
                }
            }
            Text("剩余发信额度", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 20.dp, bottom = 8.dp))
            JmailThemeTextField(
                value = balanceText,
                onValueChange = { input -> balanceText = input.filter { it in '0'..'9' }.take(9) },
                enabled = !saving,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { onSave(balanceText.toIntOrNull() ?: 0, enabled) },
                enabled = !saving,
                modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
                contentPadding = PaddingValues(vertical = 13.dp)
            ) { Text(if (saving) "保存中..." else "保存", fontWeight = FontWeight.Bold) }
        }
    }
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
    zoneActive: MutableState<Boolean>,
    swipeLinePct: Int = state.swipeLinePercentFor(SessionStore.SL_MAILBOXES),
    isFrozenLayer: Boolean = false
) {
    var snap by remember { mutableStateOf(state) }
    if (!isFrozenLayer) SideEffect { snap = state }
    val s = if (isFrozenLayer) snap else state
    val addrSt = rememberLazyListState()
    PullToRefreshBox(
        isRefreshing = s.addressesRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            s.addressesLoading && s.addresses.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            !s.addressError.isNullOrBlank() && s.addresses.isEmpty() -> {
                ErrorEmptyState(message = s.addressError, onRetry = onRefresh)
            }
            s.addresses.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (s.addressSearchQuery.isNotBlank()) "未找到匹配的邮箱地址" else "暂无邮箱",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> {
                LazyColumn(
                    state = addrSt, contentPadding = PaddingValues(bottom = 88.dp, top = 4.dp),
                    modifier = Modifier.fillMaxSize().swipeDrawerZone(swipeLinePct, false, drawerState, zoneActive) { addrSt.isScrollInProgress }
                ) {
                    item(key = "addr_header") {
                        Text(
                            text = "邮箱列表 · 共 ${s.addressesTotal} 个",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                    items(s.addresses, key = { it.id }) { item ->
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
                    if (s.addressesHasMore) {
                        item(key = "load_more_addresses") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (s.addressesLoadingMore) {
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
                JmailThemeTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "邮箱名称（不含 @域名）",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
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
private fun DrawerCountBadge(count: Int, selected: Boolean) {
    if (count > 0) Text("$count", fontSize = 12.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium, style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"))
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
