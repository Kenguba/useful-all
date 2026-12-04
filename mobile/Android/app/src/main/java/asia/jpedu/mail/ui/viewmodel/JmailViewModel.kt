package asia.jpedu.mail.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import asia.jpedu.mail.data.local.LocalSentMail
import asia.jpedu.mail.data.local.SavedAccount
import asia.jpedu.mail.data.local.SessionData
import asia.jpedu.mail.data.local.SessionStore
import asia.jpedu.mail.data.model.AddressItemDto
import asia.jpedu.mail.data.model.AddressSenderDto
import asia.jpedu.mail.data.model.AdminStatisticsResponse
import asia.jpedu.mail.data.model.AppPreferences
import asia.jpedu.mail.data.model.AuthMode
import asia.jpedu.mail.data.model.LocalDraft
import asia.jpedu.mail.data.model.OpenSettingsResponse
import asia.jpedu.mail.data.model.ParsedMail
import asia.jpedu.mail.data.model.SendMailRequest
import asia.jpedu.mail.data.model.SentMailItem
import asia.jpedu.mail.data.repository.JmailRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

enum class MainTab {
    ALL_MAILS,
    MAILBOXES
}

enum class DrawerFolder {
    ALL_MAIL,
    STARRED,
    SENT,
    UNKNOWN_MAILS
}

enum class MailQuickFilter {
    ALL,
    UNREAD,
    HAS_ATTACHMENT
}

data class JmailUiState(
    val session: SessionData = SessionData(),
    val appPreferences: AppPreferences = AppPreferences(),
    val authLoading: Boolean = false,
    val authError: String? = null,
    val openSettings: OpenSettingsResponse? = null,
    val availableDomains: List<String> = listOf("jpedu.asia"),
    val sendBalance: Int? = null,
    val requestingSendAccess: Boolean = false,
    val adminStatistics: AdminStatisticsResponse? = null,

    val currentTab: MainTab = MainTab.ALL_MAILS,
    val drawerFolder: DrawerFolder = DrawerFolder.ALL_MAIL,
    val activeMailboxFilter: String? = null,
    val showFilterBar: Boolean = true,
    val quickFilter: MailQuickFilter = MailQuickFilter.ALL,
    val showSettingsScreen: Boolean = false,

    val mails: List<ParsedMail> = emptyList(),
    val mailsTotal: Int = 0,
    val mailsLoading: Boolean = false,
    val mailsRefreshing: Boolean = false,
    val mailsLoadingMore: Boolean = false,
    val mailsHasMore: Boolean = false,
    val mailSearchQuery: String = "",
    val mailError: String? = null,
    val selectedMail: ParsedMail? = null,
    val reloadingMailDetail: Boolean = false,

    val unknownMails: List<ParsedMail> = emptyList(),
    val unknownMailsTotal: Int = 0,
    val unknownMailsLoading: Boolean = false,
    val unknownMailsRefreshing: Boolean = false,
    val unknownMailsLoadingMore: Boolean = false,
    val unknownMailsHasMore: Boolean = false,
    val unknownMailsError: String? = null,

    val sendboxMails: List<SentMailItem> = emptyList(),
    val sendboxTotal: Int = 0,
    val sendboxLoading: Boolean = false,
    val sendboxRefreshing: Boolean = false,
    val sendboxLoadingMore: Boolean = false,
    val sendboxHasMore: Boolean = false,
    val sendboxError: String? = null,
    val selectedSentMail: SentMailItem? = null,

    val addresses: List<AddressItemDto> = emptyList(),
    val addressesTotal: Int = 0,
    val addressesLoading: Boolean = false,
    val addressesRefreshing: Boolean = false,
    val addressesLoadingMore: Boolean = false,
    val addressesHasMore: Boolean = false,
    val addressSearchQuery: String = "",
    val addressError: String? = null,

    val senderConfigAddress: String? = null,
    val senderConfigLoading: Boolean = false,
    val senderConfigCurrent: AddressSenderDto? = null,
    val senderConfigSaving: Boolean = false,

    val starredIds: Set<Long> = emptySet(),
    val selectedMailIds: Set<Long> = emptySet(),
    val pendingDeleteIds: Set<Long> = emptySet(),
    val sentMails: List<LocalSentMail> = emptyList(),
    val savedAccounts: List<SavedAccount> = emptyList(),

    val composeOpen: Boolean = false,
    val sendingMail: Boolean = false,
    val draft: LocalDraft = LocalDraft(),

    val credentialDialogAddress: String? = null,
    val credentialDialogJwt: String? = null,
    val credentialDialogLoading: Boolean = false,

    val snackbarMessage: String? = null,
    val snackbarActionLabel: String? = null
) {
    val isSelectionMode: Boolean
        get() = selectedMailIds.isNotEmpty()

    val unreadCount: Int
        get() = mails.count { it.isUnread && it.id !in pendingDeleteIds }

    val hasDraft: Boolean
        get() = draft.toAddress.isNotBlank() || draft.subject.isNotBlank() || draft.body.isNotBlank()

    val filteredMails: List<ParsedMail>
        get() {
            val sourceList = if (drawerFolder == DrawerFolder.UNKNOWN_MAILS) unknownMails else mails
            val q = mailSearchQuery.trim().lowercase()
            return sourceList.filter { mail ->
                if (mail.id in pendingDeleteIds) return@filter false
                if (drawerFolder == DrawerFolder.STARRED && mail.id !in starredIds) return@filter false
                when (quickFilter) {
                    MailQuickFilter.UNREAD -> if (!mail.isUnread) return@filter false
                    MailQuickFilter.HAS_ATTACHMENT -> if (mail.attachments.isEmpty()) return@filter false
                    MailQuickFilter.ALL -> Unit
                }
                if (q.isEmpty()) return@filter true
                mail.subject.lowercase().contains(q) ||
                    mail.senderName.lowercase().contains(q) ||
                    mail.senderEmail.lowercase().contains(q) ||
                    mail.snippet.lowercase().contains(q) ||
                    mail.recipientAddress.lowercase().contains(q)
            }
        }

    val filteredSendboxMails: List<SentMailItem>
        get() {
            val q = mailSearchQuery.trim().lowercase()
            if (q.isEmpty()) return sendboxMails
            return sendboxMails.filter { item ->
                item.subject.lowercase().contains(q) ||
                    item.toAddress.lowercase().contains(q) ||
                    item.fromAddress.lowercase().contains(q) ||
                    item.snippet.lowercase().contains(q)
            }
        }
}

class JmailViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = JmailRepository(SessionStore(application.applicationContext))
    private val _uiState = MutableStateFlow(
        JmailUiState(
            session = repository.getSession(),
            appPreferences = repository.loadPreferences(),
            draft = repository.loadDraft(),
            starredIds = repository.loadStarredIds(),
            sentMails = repository.loadSentMails(),
            savedAccounts = repository.loadSavedAccounts()
        )
    )
    val uiState: StateFlow<JmailUiState> = _uiState.asStateFlow()

    private var pendingDeleteJob: Job? = null

    init {
        val session = repository.getSession()
        if (session.isLoggedIn) {
            val saved = repository.upsertCurrentAccount()
            _uiState.update { it.copy(savedAccounts = saved) }
            bootstrapAfterLogin()
        } else {
            loadPublicOpenSettings(session.baseUrl, session.customAuth)
        }
    }

    private val pageSize: Int
        get() = _uiState.value.appPreferences.pageSize.coerceIn(10, 50)

    fun loadPublicOpenSettings(baseUrl: String, customAuth: String = "") {
        viewModelScope.launch {
            repository.fetchPublicOpenSettings(baseUrl, customAuth).onSuccess { settings ->
                val domains = settings.domains.ifEmpty {
                    settings.defaultDomains.ifEmpty { listOf("jpedu.asia") }
                }
                _uiState.update { it.copy(openSettings = settings, availableDomains = domains) }
            }
        }
    }

    private fun bootstrapAfterLogin() {
        val currentSession = repository.getSession()
        _uiState.update {
            it.copy(
                session = currentSession,
                currentTab = MainTab.ALL_MAILS,
                drawerFolder = DrawerFolder.ALL_MAIL,
                activeMailboxFilter = null,
                selectedMailIds = emptySet(),
                selectedMail = null,
                selectedSentMail = null,
                showSettingsScreen = false,
                mails = emptyList(),
                unknownMails = emptyList(),
                sendboxMails = emptyList(),
                addresses = emptyList(),
                adminStatistics = null,
                sendBalance = null
            )
        }
        viewModelScope.launch {
            repository.fetchOpenSettings().onSuccess { settings ->
                val domains = settings.domains.ifEmpty {
                    settings.defaultDomains.ifEmpty { listOf("jpedu.asia") }
                }
                _uiState.update { it.copy(openSettings = settings, availableDomains = domains) }
            }
            if (currentSession.authMode == AuthMode.ADDRESS_JWT) {
                repository.refreshAddressSettingsIfNeeded().onSuccess { cfg ->
                    val refreshed = repository.getSession()
                    val saved = repository.upsertCurrentAccount()
                    _uiState.update {
                        it.copy(
                            session = refreshed,
                            sendBalance = cfg.sendBalance,
                            savedAccounts = saved
                        )
                    }
                }
            }
        }
        refreshMails()
        if (currentSession.authMode == AuthMode.ADMIN) {
            refreshAddresses()
            refreshAdminStatistics()
        }
    }

    fun loginAdmin(baseUrl: String, password: String, customAuth: String) {
        if (password.isBlank()) {
            _uiState.update { it.copy(authError = "请输入管理员密码") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(authLoading = true, authError = null) }
            repository.loginAdmin(baseUrl, password, customAuth)
                .onSuccess { settings ->
                    val domains = settings?.domains?.ifEmpty {
                        settings.defaultDomains.ifEmpty { listOf("jpedu.asia") }
                    } ?: listOf("jpedu.asia")
                    val saved = repository.upsertCurrentAccount()
                    _uiState.update {
                        it.copy(
                            session = repository.getSession(),
                            authLoading = false,
                            authError = null,
                            openSettings = settings,
                            availableDomains = domains,
                            savedAccounts = saved
                        )
                    }
                    bootstrapAfterLogin()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(authLoading = false, authError = err.message ?: "登录失败，请检查密码和网络")
                    }
                }
        }
    }

    fun loginAddressJwt(baseUrl: String, jwt: String, customAuth: String) {
        if (jwt.isBlank()) {
            _uiState.update { it.copy(authError = "请输入邮箱地址凭据（JWT）") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(authLoading = true, authError = null) }
            repository.loginAddressJwt(baseUrl, jwt, customAuth)
                .onSuccess {
                    val saved = repository.upsertCurrentAccount()
                    _uiState.update {
                        it.copy(
                            session = repository.getSession(),
                            authLoading = false,
                            authError = null,
                            savedAccounts = saved
                        )
                    }
                    bootstrapAfterLogin()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(authLoading = false, authError = err.message ?: "凭据验证失败")
                    }
                }
        }
    }

    fun createPublicAddressAndLogin(baseUrl: String, name: String, domain: String, customAuth: String) {
        if (name.isBlank()) {
            _uiState.update { it.copy(authError = "请输入要新建的邮箱前缀名称") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(authLoading = true, authError = null) }
            repository.createPublicAddressAndLogin(baseUrl, name, domain, customAuth)
                .onSuccess { addr ->
                    val saved = repository.upsertCurrentAccount()
                    _uiState.update {
                        it.copy(
                            session = repository.getSession(),
                            authLoading = false,
                            authError = null,
                            savedAccounts = saved,
                            snackbarMessage = "已创建并登录 $addr",
                            snackbarActionLabel = null
                        )
                    }
                    bootstrapAfterLogin()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(authLoading = false, authError = err.message ?: "自助新建邮箱失败")
                    }
                }
        }
    }

    fun logout() {
        pendingDeleteJob?.cancel()
        repository.logout()
        val session = repository.getSession()
        _uiState.value = JmailUiState(
            session = session,
            appPreferences = repository.loadPreferences(),
            draft = repository.loadDraft(),
            starredIds = repository.loadStarredIds(),
            sentMails = repository.loadSentMails(),
            savedAccounts = repository.loadSavedAccounts()
        )
        loadPublicOpenSettings(session.baseUrl, session.customAuth)
    }

    fun deleteCurrentAddress() {
        if (_uiState.value.session.authMode != AuthMode.ADDRESS_JWT) return
        val currentAddr = _uiState.value.session.currentAddress
        val currentSavedId = _uiState.value.savedAccounts.firstOrNull {
            it.authMode == AuthMode.ADDRESS_JWT &&
                it.baseUrl == _uiState.value.session.baseUrl &&
                it.currentAddress == currentAddr
        }?.id
        viewModelScope.launch {
            repository.deleteCurrentAddress()
                .onSuccess {
                    if (currentSavedId != null) {
                        repository.removeSavedAccount(currentSavedId)
                    }
                    logout()
                    _uiState.update {
                        it.copy(snackbarMessage = "已注销邮箱 $currentAddr", snackbarActionLabel = null)
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(snackbarMessage = err.message ?: "注销当前邮箱失败", snackbarActionLabel = null)
                    }
                }
        }
    }

    fun requestSendMailAccess() {
        if (_uiState.value.session.authMode != AuthMode.ADDRESS_JWT || _uiState.value.requestingSendAccess) return
        viewModelScope.launch {
            _uiState.update { it.copy(requestingSendAccess = true) }
            repository.requestSendMailAccess()
                .onSuccess {
                    repository.refreshAddressSettingsIfNeeded().onSuccess { cfg ->
                        _uiState.update { it.copy(sendBalance = cfg.sendBalance) }
                    }
                    _uiState.update {
                        it.copy(
                            requestingSendAccess = false,
                            snackbarMessage = "已提交发信权限申请",
                            snackbarActionLabel = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            requestingSendAccess = false,
                            snackbarMessage = err.message ?: "申请发信权限失败",
                            snackbarActionLabel = null
                        )
                    }
                }
        }
    }

    fun switchAccount(account: SavedAccount) {
        pendingDeleteJob?.cancel()
        repository.switchToAccount(account)
        val saved = repository.upsertCurrentAccount()
        _uiState.value = JmailUiState(
            session = repository.getSession(),
            appPreferences = repository.loadPreferences(),
            draft = repository.loadDraft(),
            starredIds = repository.loadStarredIds(),
            sentMails = repository.loadSentMails(),
            savedAccounts = saved,
            snackbarMessage = "已切换至 ${account.label}"
        )
        bootstrapAfterLogin()
    }

    fun removeSavedAccount(accountId: String) {
        val updated = repository.removeSavedAccount(accountId)
        _uiState.update {
            it.copy(
                savedAccounts = updated,
                snackbarMessage = "已从本机移除该账号",
                snackbarActionLabel = null
            )
        }
    }

    fun updatePreferences(newPrefs: AppPreferences) {
        val oldPageSize = _uiState.value.appPreferences.pageSize
        repository.savePreferences(newPrefs)
        _uiState.update { it.copy(appPreferences = newPrefs) }
        if (newPrefs.pageSize != oldPageSize && _uiState.value.session.isLoggedIn) {
            refreshMails()
            if (_uiState.value.session.authMode == AuthMode.ADMIN) {
                refreshAddresses()
            }
        }
    }

    fun openSettings() {
        _uiState.update { it.copy(showSettingsScreen = true) }
    }

    fun closeSettings() {
        _uiState.update { it.copy(showSettingsScreen = false) }
    }

    fun clearAttachmentCache(cacheDir: File) {
        val (count, bytes) = repository.clearAttachmentCache(cacheDir)
        val msg = if (count == 0) {
            "附件缓存已为空"
        } else {
            val kb = (bytes / 1024.0)
            "已清理 $count 个缓存文件（${String.format("%.1f KB", kb)}）"
        }
        _uiState.update { it.copy(snackbarMessage = msg, snackbarActionLabel = null) }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update {
            it.copy(
                currentTab = tab,
                drawerFolder = if (tab == MainTab.ALL_MAILS && it.drawerFolder == DrawerFolder.SENT) DrawerFolder.ALL_MAIL else it.drawerFolder,
                activeMailboxFilter = null,
                selectedMailIds = emptySet(),
                selectedSentMail = null
            )
        }
        if (tab == MainTab.MAILBOXES && _uiState.value.addresses.isEmpty()) {
            refreshAddresses()
        } else if (tab == MainTab.ALL_MAILS) {
            refreshMails()
        }
    }

    fun selectDrawerFolder(folder: DrawerFolder) {
        _uiState.update {
            it.copy(
                currentTab = MainTab.ALL_MAILS,
                drawerFolder = folder,
                activeMailboxFilter = null,
                selectedMailIds = emptySet(),
                selectedMail = null,
                selectedSentMail = null
            )
        }
        when (folder) {
            DrawerFolder.ALL_MAIL -> refreshMails()
            DrawerFolder.STARRED -> if (_uiState.value.mails.isEmpty()) refreshMails()
            DrawerFolder.SENT -> refreshSendbox()
            DrawerFolder.UNKNOWN_MAILS -> refreshUnknownMails()
        }
    }

    fun selectMailboxFilterFromChip(address: String?) {
        if (_uiState.value.session.authMode != AuthMode.ADMIN) return
        _uiState.update {
            it.copy(
                currentTab = MainTab.ALL_MAILS,
                drawerFolder = DrawerFolder.ALL_MAIL,
                activeMailboxFilter = address,
                selectedMailIds = emptySet()
            )
        }
        refreshMails()
    }

    fun toggleFilterBar() {
        _uiState.update { it.copy(showFilterBar = !it.showFilterBar) }
    }

    fun setQuickFilter(filter: MailQuickFilter) {
        _uiState.update { it.copy(quickFilter = filter) }
    }

    fun toggleStar(mailId: Long) {
        val current = _uiState.value.starredIds
        val updated = if (mailId in current) current - mailId else current + mailId
        repository.saveStarredIds(updated)
        _uiState.update { it.copy(starredIds = updated) }
    }

    fun toggleMailSelection(mailId: Long) {
        _uiState.update { st ->
            val next = if (mailId in st.selectedMailIds) {
                st.selectedMailIds - mailId
            } else {
                st.selectedMailIds + mailId
            }
            st.copy(selectedMailIds = next)
        }
    }

    fun toggleSelectAllFiltered() {
        _uiState.update { st ->
            val visibleIds = st.filteredMails.map { it.id }.toSet()
            val allSelected = visibleIds.isNotEmpty() && visibleIds.all { it in st.selectedMailIds }
            st.copy(selectedMailIds = if (allSelected) emptySet() else visibleIds)
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(selectedMailIds = emptySet()) }
    }

    fun swipeDeleteMail(mail: ParsedMail) {
        schedulePendingDelete(setOf(mail.id))
    }

    fun batchDeleteSelected() {
        val ids = _uiState.value.selectedMailIds
        if (ids.isEmpty()) return
        schedulePendingDelete(ids)
    }

    private fun schedulePendingDelete(ids: Set<Long>) {
        if (ids.isEmpty()) return
        pendingDeleteJob?.cancel()
        val combined = _uiState.value.pendingDeleteIds + ids
        _uiState.update {
            it.copy(
                selectedMailIds = it.selectedMailIds - ids,
                pendingDeleteIds = combined,
                snackbarMessage = "已删除 ${combined.size} 封邮件",
                snackbarActionLabel = "撤销"
            )
        }
        pendingDeleteJob = viewModelScope.launch {
            delay(4200L)
            commitPendingDeletes()
        }
    }

    fun undoPendingDelete() {
        pendingDeleteJob?.cancel()
        pendingDeleteJob = null
        _uiState.update {
            it.copy(
                pendingDeleteIds = emptySet(),
                snackbarMessage = "已撤销删除",
                snackbarActionLabel = null
            )
        }
    }

    private suspend fun commitPendingDeletes() {
        val ids = _uiState.value.pendingDeleteIds
        if (ids.isEmpty()) return
        var failed = 0
        ids.forEach { id ->
            repository.deleteMail(id).onFailure { failed++ }
        }
        _uiState.update { st ->
            val remaining = st.mails.filterNot { it.id in ids }
            val remainingUnknown = st.unknownMails.filterNot { it.id in ids }
            val newStarred = st.starredIds - ids
            repository.saveStarredIds(newStarred)
            st.copy(
                mails = remaining,
                mailsTotal = (st.mailsTotal - (ids.size - failed)).coerceAtLeast(0),
                unknownMails = remainingUnknown,
                unknownMailsTotal = (st.unknownMailsTotal - (ids.size - failed)).coerceAtLeast(0),
                starredIds = newStarred,
                pendingDeleteIds = emptySet(),
                snackbarMessage = if (failed > 0) "部分删除失败（$failed 封）" else null,
                snackbarActionLabel = null
            )
        }
    }

    fun batchMarkReadSelected(markUnread: Boolean) {
        val ids = _uiState.value.selectedMailIds
        if (ids.isEmpty()) return
        if (_uiState.value.session.authMode != AuthMode.ADDRESS_JWT || _uiState.value.openSettings?.enableMailReadStatus != true) {
            _uiState.update {
                it.copy(
                    selectedMailIds = emptySet(),
                    snackbarMessage = "当前模式或后端未开启服务端已读状态同步",
                    snackbarActionLabel = null
                )
            }
            return
        }
        viewModelScope.launch {
            var failed = 0
            ids.forEach { id ->
                repository.updateMailReadStatus(id, markUnread).onFailure { failed++ }
            }
            _uiState.update { st ->
                st.copy(
                    mails = st.mails.map { if (it.id in ids) it.copy(isUnread = markUnread) else it },
                    selectedMailIds = emptySet(),
                    snackbarMessage = if (failed == 0) {
                        if (markUnread) "已将 ${ids.size} 封标为未读" else "已将 ${ids.size} 封标为已读"
                    } else {
                        "已更新，但有 $failed 封失败"
                    },
                    snackbarActionLabel = null
                )
            }
        }
    }

    fun openMailbox(address: String) {
        _uiState.update {
            it.copy(
                activeMailboxFilter = address,
                drawerFolder = DrawerFolder.ALL_MAIL,
                mailSearchQuery = "",
                selectedMailIds = emptySet(),
                mails = emptyList(),
                mailsTotal = 0
            )
        }
        refreshMails()
    }

    fun closeMailbox() {
        _uiState.update { it.copy(activeMailboxFilter = null, mailSearchQuery = "", selectedMailIds = emptySet()) }
        if (_uiState.value.currentTab == MainTab.ALL_MAILS) {
            refreshMails()
        }
    }

    fun updateMailSearchQuery(query: String) {
        _uiState.update { it.copy(mailSearchQuery = query) }
    }

    fun updateAddressSearchQuery(query: String) {
        _uiState.update { it.copy(addressSearchQuery = query) }
    }

    fun executeAddressSearch() {
        refreshAddresses()
    }

    fun refreshAdminStatistics() {
        if (_uiState.value.session.authMode != AuthMode.ADMIN) return
        viewModelScope.launch {
            repository.fetchAdminStatistics().onSuccess { stats ->
                _uiState.update { it.copy(adminStatistics = stats) }
            }
        }
    }

    fun refreshMails(isPullRefresh: Boolean = false) {
        val addressFilter = _uiState.value.activeMailboxFilter
        val limit = pageSize
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    mailsLoading = !isPullRefresh && it.mails.isEmpty(),
                    mailsRefreshing = isPullRefresh,
                    mailError = null
                )
            }
            repository.fetchMails(limit = limit, offset = 0, addressFilter = addressFilter)
                .onSuccess { (items, total) ->
                    _uiState.update {
                        it.copy(
                            mails = items,
                            mailsTotal = total,
                            mailsHasMore = items.size >= limit && items.size < total,
                            mailsLoading = false,
                            mailsRefreshing = false,
                            mailError = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            mailsLoading = false,
                            mailsRefreshing = false,
                            mailError = err.message ?: "加载邮件失败"
                        )
                    }
                }
        }
    }

    fun loadMoreMails() {
        val state = _uiState.value
        if (state.drawerFolder == DrawerFolder.UNKNOWN_MAILS) {
            loadMoreUnknownMails()
            return
        }
        if (state.mailsLoadingMore || !state.mailsHasMore) return
        val limit = pageSize
        viewModelScope.launch {
            _uiState.update { it.copy(mailsLoadingMore = true) }
            val nextOffset = state.mails.size
            repository.fetchMails(limit = limit, offset = nextOffset, addressFilter = state.activeMailboxFilter)
                .onSuccess { (moreItems, _) ->
                    val merged = (state.mails + moreItems).distinctBy { it.id }
                    _uiState.update {
                        it.copy(
                            mails = merged,
                            mailsHasMore = moreItems.size >= limit && merged.size < it.mailsTotal,
                            mailsLoadingMore = false
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            mailsLoadingMore = false,
                            snackbarMessage = err.message ?: "加载更多失败",
                            snackbarActionLabel = null
                        )
                    }
                }
        }
    }

    fun refreshUnknownMails(isPullRefresh: Boolean = false) {
        if (_uiState.value.session.authMode != AuthMode.ADMIN) return
        val limit = pageSize
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    unknownMailsLoading = !isPullRefresh && it.unknownMails.isEmpty(),
                    unknownMailsRefreshing = isPullRefresh,
                    unknownMailsError = null
                )
            }
            repository.fetchUnknownMails(limit = limit, offset = 0)
                .onSuccess { (items, total) ->
                    _uiState.update {
                        it.copy(
                            unknownMails = items,
                            unknownMailsTotal = total,
                            unknownMailsHasMore = items.size >= limit && items.size < total,
                            unknownMailsLoading = false,
                            unknownMailsRefreshing = false,
                            unknownMailsError = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            unknownMailsLoading = false,
                            unknownMailsRefreshing = false,
                            unknownMailsError = err.message ?: "加载未知邮件失败"
                        )
                    }
                }
        }
    }

    fun loadMoreUnknownMails() {
        val state = _uiState.value
        if (state.unknownMailsLoadingMore || !state.unknownMailsHasMore) return
        val limit = pageSize
        viewModelScope.launch {
            _uiState.update { it.copy(unknownMailsLoadingMore = true) }
            val nextOffset = state.unknownMails.size
            repository.fetchUnknownMails(limit = limit, offset = nextOffset)
                .onSuccess { (moreItems, _) ->
                    val merged = (state.unknownMails + moreItems).distinctBy { it.id }
                    _uiState.update {
                        it.copy(
                            unknownMails = merged,
                            unknownMailsHasMore = moreItems.size >= limit && merged.size < it.unknownMailsTotal,
                            unknownMailsLoadingMore = false
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            unknownMailsLoadingMore = false,
                            snackbarMessage = err.message ?: "加载更多未知邮件失败",
                            snackbarActionLabel = null
                        )
                    }
                }
        }
    }

    fun refreshSendbox(isPullRefresh: Boolean = false) {
        val limit = pageSize
        val addressFilter = _uiState.value.activeMailboxFilter
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sendboxLoading = !isPullRefresh && it.sendboxMails.isEmpty(),
                    sendboxRefreshing = isPullRefresh,
                    sendboxError = null
                )
            }
            repository.fetchSendbox(limit = limit, offset = 0, addressFilter = addressFilter)
                .onSuccess { (items, total) ->
                    _uiState.update {
                        it.copy(
                            sendboxMails = items,
                            sendboxTotal = total,
                            sendboxHasMore = items.size >= limit && items.size < total,
                            sendboxLoading = false,
                            sendboxRefreshing = false,
                            sendboxError = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            sendboxLoading = false,
                            sendboxRefreshing = false,
                            sendboxError = err.message ?: "加载服务端发件箱失败"
                        )
                    }
                }
        }
    }

    fun loadMoreSendbox() {
        val state = _uiState.value
        if (state.sendboxLoadingMore || !state.sendboxHasMore) return
        val limit = pageSize
        viewModelScope.launch {
            _uiState.update { it.copy(sendboxLoadingMore = true) }
            val nextOffset = state.sendboxMails.size
            repository.fetchSendbox(limit = limit, offset = nextOffset, addressFilter = state.activeMailboxFilter)
                .onSuccess { (moreItems, _) ->
                    val merged = (state.sendboxMails + moreItems).distinctBy { it.id }
                    _uiState.update {
                        it.copy(
                            sendboxMails = merged,
                            sendboxHasMore = moreItems.size >= limit && merged.size < it.sendboxTotal,
                            sendboxLoadingMore = false
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            sendboxLoadingMore = false,
                            snackbarMessage = err.message ?: "加载更多已发邮件失败",
                            snackbarActionLabel = null
                        )
                    }
                }
        }
    }

    fun selectSentMail(item: SentMailItem) {
        _uiState.update { it.copy(selectedSentMail = item) }
    }

    fun closeSentMail() {
        _uiState.update { it.copy(selectedSentMail = null) }
    }

    fun deleteSentMail(item: SentMailItem) {
        viewModelScope.launch {
            repository.deleteSendboxItem(item.id)
                .onSuccess {
                    _uiState.update { st ->
                        st.copy(
                            sendboxMails = st.sendboxMails.filterNot { it.id == item.id },
                            sendboxTotal = (st.sendboxTotal - 1).coerceAtLeast(0),
                            selectedSentMail = if (st.selectedSentMail?.id == item.id) null else st.selectedSentMail,
                            snackbarMessage = "已删除发件记录",
                            snackbarActionLabel = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(snackbarMessage = err.message ?: "删除发件记录失败", snackbarActionLabel = null)
                    }
                }
        }
    }

    fun refreshAddresses(isPullRefresh: Boolean = false) {
        if (_uiState.value.session.authMode != AuthMode.ADMIN) return
        val query = _uiState.value.addressSearchQuery
        val limit = pageSize
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    addressesLoading = !isPullRefresh && it.addresses.isEmpty(),
                    addressesRefreshing = isPullRefresh,
                    addressError = null
                )
            }
            repository.fetchAddresses(limit = limit, offset = 0, query = query)
                .onSuccess { (items, total) ->
                    _uiState.update {
                        it.copy(
                            addresses = items,
                            addressesTotal = total,
                            addressesHasMore = items.size >= limit && items.size < total,
                            addressesLoading = false,
                            addressesRefreshing = false,
                            addressError = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            addressesLoading = false,
                            addressesRefreshing = false,
                            addressError = err.message ?: "加载邮箱列表失败"
                        )
                    }
                }
        }
    }

    fun loadMoreAddresses() {
        val state = _uiState.value
        if (state.addressesLoadingMore || !state.addressesHasMore) return
        val limit = pageSize
        viewModelScope.launch {
            _uiState.update { it.copy(addressesLoadingMore = true) }
            val nextOffset = state.addresses.size
            repository.fetchAddresses(limit = limit, offset = nextOffset, query = state.addressSearchQuery)
                .onSuccess { (moreItems, _) ->
                    val merged = (state.addresses + moreItems).distinctBy { it.id }
                    _uiState.update {
                        it.copy(
                            addresses = merged,
                            addressesHasMore = moreItems.size >= limit && merged.size < it.addressesTotal,
                            addressesLoadingMore = false
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            addressesLoadingMore = false,
                            snackbarMessage = err.message ?: "加载更多邮箱失败",
                            snackbarActionLabel = null
                        )
                    }
                }
        }
    }

    fun createMailbox(name: String, domain: String, enablePrefix: Boolean, onSuccess: (String) -> Unit) {
        if (name.isBlank()) {
            _uiState.update { it.copy(snackbarMessage = "请输入邮箱前缀名称", snackbarActionLabel = null) }
            return
        }
        viewModelScope.launch {
            repository.createAddress(name, domain, enablePrefix)
                .onSuccess { res ->
                    val created = res.address ?: "${name.trim()}@${domain.trim()}"
                    _uiState.update {
                        it.copy(snackbarMessage = "已创建邮箱：$created", snackbarActionLabel = null)
                    }
                    onSuccess(created)
                    refreshAddresses()
                    refreshAdminStatistics()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(snackbarMessage = err.message ?: "新建邮箱失败", snackbarActionLabel = null)
                    }
                }
        }
    }

    fun deleteMailbox(item: AddressItemDto) {
        viewModelScope.launch {
            repository.deleteAddress(item.id)
                .onSuccess {
                    _uiState.update { st ->
                        st.copy(
                            addresses = st.addresses.filterNot { it.id == item.id },
                            addressesTotal = (st.addressesTotal - 1).coerceAtLeast(0),
                            snackbarMessage = "已删除邮箱 ${item.name}",
                            snackbarActionLabel = null
                        )
                    }
                    refreshAdminStatistics()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(snackbarMessage = err.message ?: "删除邮箱失败", snackbarActionLabel = null)
                    }
                }
        }
    }

    fun clearMailboxInbox(item: AddressItemDto) {
        viewModelScope.launch {
            repository.clearInbox(item.id)
                .onSuccess {
                    _uiState.update { st ->
                        st.copy(
                            addresses = st.addresses.map { if (it.id == item.id) it.copy(mailCount = 0) else it },
                            snackbarMessage = "已清空 ${item.name} 的收件箱",
                            snackbarActionLabel = null
                        )
                    }
                    refreshMails()
                    refreshAdminStatistics()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(snackbarMessage = err.message ?: "清空收件箱失败", snackbarActionLabel = null)
                    }
                }
        }
    }

    fun clearMailboxSentItems(item: AddressItemDto) {
        viewModelScope.launch {
            repository.clearSentItems(item.id)
                .onSuccess {
                    _uiState.update { st ->
                        st.copy(
                            addresses = st.addresses.map { if (it.id == item.id) it.copy(sendCount = 0) else it },
                            snackbarMessage = "已清空 ${item.name} 的发件箱",
                            snackbarActionLabel = null
                        )
                    }
                    if (_uiState.value.drawerFolder == DrawerFolder.SENT) {
                        refreshSendbox()
                    }
                    refreshAdminStatistics()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(snackbarMessage = err.message ?: "清空发件箱失败", snackbarActionLabel = null)
                    }
                }
        }
    }

    fun openSenderConfig(address: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    senderConfigAddress = address,
                    senderConfigLoading = true,
                    senderConfigCurrent = null
                )
            }
            repository.fetchAddressSender(address)
                .onSuccess { dto ->
                    _uiState.update {
                        it.copy(
                            senderConfigLoading = false,
                            senderConfigCurrent = dto ?: AddressSenderDto(address = address, balance = 0, enabled = 0)
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            senderConfigAddress = null,
                            senderConfigLoading = false,
                            snackbarMessage = err.message ?: "获取发信权限失败",
                            snackbarActionLabel = null
                        )
                    }
                }
        }
    }

    fun saveSenderConfig(address: String, balance: Int, enabled: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(senderConfigSaving = true) }
            repository.updateAddressSender(address, balance, enabled)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            senderConfigSaving = false,
                            senderConfigAddress = null,
                            senderConfigCurrent = null,
                            snackbarMessage = "已更新 $address 的发信权限（余额 $balance）",
                            snackbarActionLabel = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            senderConfigSaving = false,
                            snackbarMessage = err.message ?: "更新发信权限失败",
                            snackbarActionLabel = null
                        )
                    }
                }
        }
    }

    fun dismissSenderConfig() {
        _uiState.update {
            it.copy(
                senderConfigAddress = null,
                senderConfigLoading = false,
                senderConfigSaving = false,
                senderConfigCurrent = null
            )
        }
    }

    fun loadAddressCredential(item: AddressItemDto) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    credentialDialogAddress = item.name,
                    credentialDialogJwt = null,
                    credentialDialogLoading = true
                )
            }
            repository.fetchAddressCredential(item.id)
                .onSuccess { jwt ->
                    _uiState.update {
                        it.copy(credentialDialogJwt = jwt, credentialDialogLoading = false)
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            credentialDialogAddress = null,
                            credentialDialogLoading = false,
                            snackbarMessage = err.message ?: "获取凭据失败",
                            snackbarActionLabel = null
                        )
                    }
                }
        }
    }

    fun dismissCredentialDialog() {
        _uiState.update {
            it.copy(credentialDialogAddress = null, credentialDialogJwt = null, credentialDialogLoading = false)
        }
    }

    fun selectMail(mail: ParsedMail) {
        _uiState.update { it.copy(selectedMail = mail) }
        val state = _uiState.value
        if (
            mail.isUnread &&
            state.session.authMode == AuthMode.ADDRESS_JWT &&
            state.openSettings?.enableMailReadStatus == true
        ) {
            toggleMailReadStatus(mail, markUnread = false, silent = true)
        }
    }

    fun reloadSelectedMail() {
        val current = _uiState.value.selectedMail ?: return
        if (_uiState.value.reloadingMailDetail) return
        viewModelScope.launch {
            _uiState.update { it.copy(reloadingMailDetail = true) }
            repository.fetchSingleMail(current.id)
                .onSuccess { fresh ->
                    _uiState.update { st ->
                        st.copy(
                            reloadingMailDetail = false,
                            selectedMail = fresh,
                            mails = st.mails.map { if (it.id == fresh.id) fresh else it },
                            unknownMails = st.unknownMails.map { if (it.id == fresh.id) fresh else it },
                            snackbarMessage = "已从服务器重新加载邮件",
                            snackbarActionLabel = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            reloadingMailDetail = false,
                            snackbarMessage = err.message ?: "重载邮件失败",
                            snackbarActionLabel = null
                        )
                    }
                }
        }
    }

    fun closeMailDetail() {
        _uiState.update { it.copy(selectedMail = null) }
    }

    fun deleteMail(mail: ParsedMail) {
        viewModelScope.launch {
            repository.deleteMail(mail.id)
                .onSuccess {
                    val newStarred = _uiState.value.starredIds - mail.id
                    repository.saveStarredIds(newStarred)
                    _uiState.update { st ->
                        st.copy(
                            mails = st.mails.filterNot { it.id == mail.id },
                            mailsTotal = (st.mailsTotal - 1).coerceAtLeast(0),
                            unknownMails = st.unknownMails.filterNot { it.id == mail.id },
                            unknownMailsTotal = (st.unknownMailsTotal - 1).coerceAtLeast(0),
                            starredIds = newStarred,
                            selectedMail = if (st.selectedMail?.id == mail.id) null else st.selectedMail,
                            snackbarMessage = "已删除邮件",
                            snackbarActionLabel = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(snackbarMessage = err.message ?: "删除邮件失败", snackbarActionLabel = null)
                    }
                }
        }
    }

    fun toggleMailReadStatus(mail: ParsedMail, markUnread: Boolean, silent: Boolean = false) {
        if (_uiState.value.session.authMode != AuthMode.ADDRESS_JWT) {
            if (!silent) {
                _uiState.update {
                    it.copy(snackbarMessage = "已读状态同步仅在单邮箱凭据模式下支持", snackbarActionLabel = null)
                }
            }
            return
        }
        viewModelScope.launch {
            repository.updateMailReadStatus(mail.id, markUnread)
                .onSuccess {
                    _uiState.update { st ->
                        val updatedList = st.mails.map {
                            if (it.id == mail.id) it.copy(isUnread = markUnread) else it
                        }
                        val updatedSelected = if (st.selectedMail?.id == mail.id) {
                            st.selectedMail.copy(isUnread = markUnread)
                        } else {
                            st.selectedMail
                        }
                        st.copy(
                            mails = updatedList,
                            selectedMail = updatedSelected,
                            snackbarMessage = if (silent) st.snackbarMessage else if (markUnread) "已标为未读" else "已标为已读",
                            snackbarActionLabel = if (silent) st.snackbarActionLabel else null
                        )
                    }
                }
                .onFailure { err ->
                    if (!silent) {
                        _uiState.update {
                            it.copy(snackbarMessage = err.message ?: "状态更新失败", snackbarActionLabel = null)
                        }
                    }
                }
        }
    }

    fun openCompose() {
        val st = _uiState.value
        val defaultFrom = st.draft.fromAddress.ifBlank {
            st.activeMailboxFilter ?: st.session.currentAddress.ifBlank {
                st.addresses.firstOrNull()?.name.orEmpty()
            }
        }
        _uiState.update {
            it.copy(
                composeOpen = true,
                draft = it.draft.copy(fromAddress = defaultFrom)
            )
        }
    }

    fun replyToMail(mail: ParsedMail) {
        val st = _uiState.value
        val fromAddr = mail.recipientAddress.ifBlank {
            st.activeMailboxFilter ?: st.session.currentAddress.ifBlank {
                st.addresses.firstOrNull()?.name.orEmpty()
            }
        }
        val toAddr = mail.senderEmail.ifBlank { mail.senderName }
        val subj = if (mail.subject.startsWith("Re:", ignoreCase = true)) mail.subject else "Re: ${mail.subject}"
        val quotedBody = buildString {
            append("\n\n")
            append("-------- 原始邮件 --------\n")
            append("发件人：${mail.senderName} <${mail.senderEmail}>\n")
            append("时间：${mail.fullDateDisplay.ifBlank { mail.dateDisplay }}\n")
            append("主题：${mail.subject}\n\n")
            append(mail.textBody.ifBlank { mail.snippet })
        }
        val newDraft = LocalDraft(
            fromAddress = fromAddr,
            toAddress = toAddr,
            toName = mail.senderName,
            subject = subj,
            body = quotedBody,
            isHtml = false
        )
        repository.saveDraft(newDraft)
        _uiState.update {
            it.copy(
                selectedMail = null,
                composeOpen = true,
                draft = newDraft
            )
        }
    }

    fun forwardMail(mail: ParsedMail) {
        val st = _uiState.value
        val fromAddr = mail.recipientAddress.ifBlank {
            st.activeMailboxFilter ?: st.session.currentAddress.ifBlank {
                st.addresses.firstOrNull()?.name.orEmpty()
            }
        }
        val subj = if (mail.subject.startsWith("Fwd:", ignoreCase = true)) mail.subject else "Fwd: ${mail.subject}"
        val forwardedBody = buildString {
            append("\n\n")
            append("-------- 转发邮件 --------\n")
            append("发件人：${mail.senderName} <${mail.senderEmail}>\n")
            append("收件人：${mail.toHeader.ifBlank { mail.recipientAddress }}\n")
            append("时间：${mail.fullDateDisplay.ifBlank { mail.dateDisplay }}\n")
            append("主题：${mail.subject}\n\n")
            append(mail.textBody.ifBlank { mail.snippet })
        }
        val newDraft = LocalDraft(
            fromAddress = fromAddr,
            toAddress = "",
            subject = subj,
            body = forwardedBody,
            isHtml = false
        )
        repository.saveDraft(newDraft)
        _uiState.update {
            it.copy(
                selectedMail = null,
                composeOpen = true,
                draft = newDraft
            )
        }
    }

    fun closeCompose(saveCurrent: Boolean = true) {
        if (saveCurrent) {
            repository.saveDraft(_uiState.value.draft)
        }
        _uiState.update { it.copy(composeOpen = false) }
    }

    fun updateDraft(draft: LocalDraft) {
        _uiState.update { it.copy(draft = draft) }
        repository.saveDraft(draft)
    }

    fun sendMail() {
        val st = _uiState.value
        if (st.sendingMail) return
        val draft = st.draft
        val from = draft.fromAddress.trim()
        val to = draft.toAddress.trim()
        val subject = draft.subject.trim()
        val body = draft.body
        if (st.session.authMode == AuthMode.ADMIN && from.isBlank()) {
            _uiState.update { it.copy(snackbarMessage = "请先选择或填写发件邮箱", snackbarActionLabel = null) }
            return
        }
        if (to.isBlank()) {
            _uiState.update { it.copy(snackbarMessage = "请先填写收件人邮箱", snackbarActionLabel = null) }
            return
        }
        if (subject.isBlank()) {
            _uiState.update { it.copy(snackbarMessage = "请先填写邮件主题", snackbarActionLabel = null) }
            return
        }
        if (body.isBlank()) {
            _uiState.update { it.copy(snackbarMessage = "请先填写邮件正文", snackbarActionLabel = null) }
            return
        }
        repository.saveDraft(draft)
        val matchedId = if (st.session.authMode == AuthMode.ADMIN) {
            st.addresses.firstOrNull { it.name.equals(from, ignoreCase = true) }?.id
        } else {
            null
        }
        val req = SendMailRequest(
            fromName = draft.fromName.trim(),
            toName = draft.toName.trim(),
            toMail = to,
            subject = subject,
            isHtml = draft.isHtml,
            content = body
        )
        viewModelScope.launch {
            _uiState.update { it.copy(sendingMail = true) }
            repository.sendMailReserved(req, fromAddress = from, addressId = matchedId)
                .onSuccess {
                    repository.clearDraft()
                    val sentList = repository.addSentMail(
                        LocalSentMail(
                            id = System.currentTimeMillis(),
                            fromAddress = from.ifBlank { st.session.currentAddress },
                            toAddress = to,
                            subject = subject,
                            body = body,
                            sentAtMillis = System.currentTimeMillis()
                        )
                    )
                    _uiState.update {
                        it.copy(
                            sendingMail = false,
                            composeOpen = false,
                            draft = LocalDraft(),
                            sentMails = sentList,
                            snackbarMessage = "邮件发送成功",
                            snackbarActionLabel = null
                        )
                    }
                    if (st.session.authMode == AuthMode.ADDRESS_JWT) {
                        repository.refreshAddressSettingsIfNeeded().onSuccess { cfg ->
                            _uiState.update { it.copy(sendBalance = cfg.sendBalance) }
                        }
                    } else {
                        refreshAdminStatistics()
                    }
                    if (_uiState.value.drawerFolder == DrawerFolder.SENT) {
                        refreshSendbox()
                    }
                }
                .onFailure { err ->
                    repository.saveDraft(draft)
                    _uiState.update {
                        it.copy(
                            sendingMail = false,
                            snackbarMessage = err.message ?: "发送失败",
                            snackbarActionLabel = null
                        )
                    }
                }
        }
    }

    fun discardDraft() {
        repository.clearDraft()
        _uiState.update {
            it.copy(
                draft = LocalDraft(),
                composeOpen = false,
                snackbarMessage = "草稿已清除",
                snackbarActionLabel = null
            )
        }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message, snackbarActionLabel = null) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null, snackbarActionLabel = null) }
    }
}
