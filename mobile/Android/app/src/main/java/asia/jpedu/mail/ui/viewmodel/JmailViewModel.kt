package asia.jpedu.mail.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import asia.jpedu.mail.data.local.LocalSentMail
import asia.jpedu.mail.data.local.SavedAccount
import asia.jpedu.mail.data.local.SessionData
import asia.jpedu.mail.data.local.SessionStore
import asia.jpedu.mail.data.model.AddressItemDto
import asia.jpedu.mail.data.model.AuthMode
import asia.jpedu.mail.data.model.LocalDraft
import asia.jpedu.mail.data.model.OpenSettingsResponse
import asia.jpedu.mail.data.model.ParsedMail
import asia.jpedu.mail.data.model.SendMailRequest
import asia.jpedu.mail.data.repository.JmailRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class MainTab {
    ALL_MAILS,
    MAILBOXES
}

enum class DrawerFolder {
    ALL_MAILS,
    STARRED,
    SENT
}

enum class MailQuickFilter {
    ALL,
    UNREAD,
    HAS_ATTACHMENT
}

data class JmailUiState(
    val session: SessionData = SessionData(),
    val openSettings: OpenSettingsResponse? = null,
    val availableDomains: List<String> = listOf("jpedu.asia"),
    val authLoading: Boolean = false,
    val authError: String? = null,

    val selectedTab: MainTab = MainTab.ALL_MAILS,
    val drawerFolder: DrawerFolder = DrawerFolder.ALL_MAILS,
    val activeMailboxFilter: String? = null,
    val showFilterBar: Boolean = true,
    val quickFilter: MailQuickFilter = MailQuickFilter.ALL,

    // Mail list state
    val mails: List<ParsedMail> = emptyList(),
    val mailsTotal: Int = 0,
    val mailsLoading: Boolean = false,
    val mailsRefreshing: Boolean = false,
    val mailsLoadingMore: Boolean = false,
    val mailsHasMore: Boolean = false,
    val mailSearchQuery: String = "",
    val mailError: String? = null,

    // Address list state (admin)
    val addresses: List<AddressItemDto> = emptyList(),
    val addressesTotal: Int = 0,
    val addressesLoading: Boolean = false,
    val addressesRefreshing: Boolean = false,
    val addressesLoadingMore: Boolean = false,
    val addressesHasMore: Boolean = false,
    val addressSearchQuery: String = "",
    val addressError: String? = null,

    // Detail & dialogs
    val selectedMail: ParsedMail? = null,
    val showCompose: Boolean = false,
    val draft: LocalDraft = LocalDraft(),
    val credentialDialogAddress: String? = null,
    val credentialDialogJwt: String? = null,
    val credentialLoading: Boolean = false,
    val starredIds: Set<Long> = emptySet(),
    val sentMails: List<LocalSentMail> = emptyList(),
    val savedAccounts: List<SavedAccount> = emptyList(),
    val sendBalance: Int? = null,
    val selectedMailIds: Set<Long> = emptySet(),
    val pendingDeleteIds: Set<Long> = emptySet(),
    val actionInProgress: Boolean = false,
    val snackbarMessage: String? = null,
    val snackbarActionLabel: String? = null
) {
    val hasDraft: Boolean
        get() = draft.toAddress.isNotBlank() || draft.subject.isNotBlank() || draft.body.isNotBlank()

    val unreadCount: Int
        get() = mails.count { it.isUnread && it.id !in pendingDeleteIds }

    val filteredMails: List<ParsedMail>
        get() {
            val q = mailSearchQuery.trim().lowercase()
            return mails.filter { mail ->
                if (mail.id in pendingDeleteIds) return@filter false
                if (drawerFolder == DrawerFolder.STARRED && mail.id !in starredIds) return@filter false
                when (quickFilter) {
                    MailQuickFilter.UNREAD -> if (!mail.isUnread) return@filter false
                    MailQuickFilter.HAS_ATTACHMENT -> if (mail.attachments.isEmpty()) return@filter false
                    MailQuickFilter.ALL -> Unit
                }
                if (q.isBlank()) true else (
                    mail.subject.lowercase().contains(q) ||
                        mail.senderName.lowercase().contains(q) ||
                        mail.senderEmail.lowercase().contains(q) ||
                        mail.recipientAddress.lowercase().contains(q) ||
                        mail.snippet.lowercase().contains(q)
                )
            }
        }
}

class JmailViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionStore = SessionStore(application)
    private val repository = JmailRepository(sessionStore)

    private var pendingDeleteJob: Job? = null

    private val _uiState = MutableStateFlow(
        JmailUiState(
            session = repository.getSession(),
            draft = repository.loadDraft(),
            starredIds = repository.loadStarredIds(),
            sentMails = repository.loadSentMails(),
            savedAccounts = repository.loadSavedAccounts()
        )
    )
    val uiState: StateFlow<JmailUiState> = _uiState.asStateFlow()

    init {
        if (_uiState.value.session.isLoggedIn) {
            bootstrapAfterLogin()
        }
    }

    private fun bootstrapAfterLogin() {
        val current = repository.getSession()
        val accounts = repository.upsertCurrentAccount()
        _uiState.update {
            it.copy(
                session = current,
                savedAccounts = accounts,
                selectedTab = MainTab.ALL_MAILS,
                drawerFolder = DrawerFolder.ALL_MAILS,
                activeMailboxFilter = null,
                selectedMailIds = emptySet()
            )
        }
        viewModelScope.launch {
            repository.fetchOpenSettings().onSuccess { settings ->
                val domains = settings.domains.ifEmpty {
                    settings.defaultDomains.ifEmpty { listOf("jpedu.asia") }
                }
                _uiState.update { it.copy(openSettings = settings, availableDomains = domains) }
            }
            if (current.authMode == AuthMode.ADDRESS_JWT) {
                repository.refreshAddressSettingsIfNeeded().onSuccess { cfg ->
                    val accounts = repository.upsertCurrentAccount()
                    _uiState.update { st ->
                        st.copy(
                            session = repository.getSession(),
                            savedAccounts = accounts,
                            sendBalance = cfg.sendBalance
                        )
                    }
                }
            }
        }
        refreshMails()
        if (current.authMode == AuthMode.ADMIN) {
            refreshAddresses()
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
                    val domains = settings?.domains?.takeIf { it.isNotEmpty() } ?: listOf("jpedu.asia")
                    _uiState.update {
                        it.copy(
                            session = repository.getSession(),
                            openSettings = settings,
                            availableDomains = domains,
                            authLoading = false,
                            authError = null
                        )
                    }
                    bootstrapAfterLogin()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(authLoading = false, authError = err.message ?: "登录失败")
                    }
                }
        }
    }

    fun loginAddressJwt(baseUrl: String, jwt: String, customAuth: String) {
        if (jwt.isBlank()) {
            _uiState.update { it.copy(authError = "请输入邮箱地址凭据 (JWT)") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(authLoading = true, authError = null) }
            repository.loginAddressJwt(baseUrl, jwt, customAuth)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            session = repository.getSession(),
                            authLoading = false,
                            authError = null
                        )
                    }
                    bootstrapAfterLogin()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(authLoading = false, authError = err.message ?: "凭据登录失败")
                    }
                }
        }
    }

    fun logout() {
        pendingDeleteJob?.cancel()
        repository.logout()
        _uiState.value = JmailUiState(
            session = repository.getSession(),
            draft = repository.loadDraft(),
            starredIds = repository.loadStarredIds(),
            sentMails = repository.loadSentMails(),
            savedAccounts = repository.loadSavedAccounts()
        )
    }

    fun switchAccount(account: SavedAccount) {
        pendingDeleteJob?.cancel()
        repository.switchToAccount(account)
        _uiState.value = JmailUiState(
            session = repository.getSession(),
            draft = repository.loadDraft(),
            starredIds = repository.loadStarredIds(),
            sentMails = repository.loadSentMails(),
            savedAccounts = repository.loadSavedAccounts()
        )
        bootstrapAfterLogin()
    }

    fun removeSavedAccount(accountId: String) {
        val updated = repository.removeSavedAccount(accountId)
        _uiState.update { it.copy(savedAccounts = updated, snackbarMessage = "已移除保存的账号") }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update {
            it.copy(
                selectedTab = tab,
                drawerFolder = if (tab == MainTab.ALL_MAILS && it.drawerFolder == DrawerFolder.SENT) DrawerFolder.ALL_MAILS else it.drawerFolder,
                activeMailboxFilter = null,
                selectedMailIds = emptySet()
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
                selectedTab = MainTab.ALL_MAILS,
                drawerFolder = folder,
                activeMailboxFilter = null,
                selectedMailIds = emptySet()
            )
        }
        if (folder != DrawerFolder.SENT && _uiState.value.mails.isEmpty()) {
            refreshMails()
        }
    }

    fun toggleFilterBar() {
        _uiState.update { it.copy(showFilterBar = !it.showFilterBar) }
    }

    fun setQuickFilter(filter: MailQuickFilter) {
        _uiState.update { it.copy(quickFilter = filter) }
    }

    fun toggleStar(mailId: Long) {
        val next = _uiState.value.starredIds.toMutableSet().apply {
            if (!add(mailId)) remove(mailId)
        }
        repository.saveStarredIds(next)
        _uiState.update { it.copy(starredIds = next) }
    }

    fun toggleMailSelection(mailId: Long) {
        _uiState.update { st ->
            val next = st.selectedMailIds.toMutableSet().apply {
                if (!add(mailId)) remove(mailId)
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

    fun batchDeleteSelected() {
        val ids = _uiState.value.selectedMailIds
        if (ids.isEmpty()) return
        pendingDeleteJob?.cancel()
        val combined = _uiState.value.pendingDeleteIds + ids
        _uiState.update {
            it.copy(
                selectedMailIds = emptySet(),
                pendingDeleteIds = combined,
                snackbarMessage = "已删除 ${ids.size} 封邮件",
                snackbarActionLabel = "撤销"
            )
        }
        pendingDeleteJob = viewModelScope.launch {
            delay(4200)
            commitPendingDeletes()
        }
    }

    fun undoPendingDelete() {
        pendingDeleteJob?.cancel()
        pendingDeleteJob = null
        _uiState.update {
            it.copy(
                pendingDeleteIds = emptySet(),
                snackbarMessage = null,
                snackbarActionLabel = null
            )
        }
    }

    private suspend fun commitPendingDeletes() {
        val toDelete = _uiState.value.pendingDeleteIds
        if (toDelete.isEmpty()) return
        val deleted = mutableSetOf<Long>()
        var failedCount = 0
        for (id in toDelete) {
            repository.deleteMail(id)
                .onSuccess { deleted.add(id) }
                .onFailure { failedCount += 1 }
        }
        _uiState.update { st ->
            st.copy(
                mails = st.mails.filterNot { it.id in deleted },
                mailsTotal = (st.mailsTotal - deleted.size).coerceAtLeast(0),
                pendingDeleteIds = emptySet(),
                snackbarMessage = if (failedCount > 0) "${failedCount} 封邮件删除失败" else st.snackbarMessage,
                snackbarActionLabel = null
            )
        }
    }

    fun batchMarkReadSelected(markUnread: Boolean) {
        val st = _uiState.value
        if (st.session.authMode != AuthMode.ADDRESS_JWT) {
            _uiState.update { it.copy(snackbarMessage = "仅单邮箱凭据模式支持修改已读状态", snackbarActionLabel = null) }
            return
        }
        val ids = st.selectedMailIds
        if (ids.isEmpty()) return
        viewModelScope.launch {
            var ok = 0
            for (id in ids) {
                repository.updateMailReadStatus(id, markUnread).onSuccess { ok += 1 }
            }
            _uiState.update { cur ->
                cur.copy(
                    selectedMailIds = emptySet(),
                    mails = cur.mails.map { if (it.id in ids) it.copy(isUnread = markUnread) else it },
                    snackbarMessage = "已将 ${ok} 封邮件标为${if (markUnread) "未读" else "已读"}",
                    snackbarActionLabel = null
                )
            }
        }
    }

    fun openMailbox(address: String) {
        _uiState.update {
            it.copy(
                activeMailboxFilter = address,
                mailSearchQuery = "",
                mails = emptyList(),
                mailsTotal = 0
            )
        }
        refreshMails()
    }

    fun closeMailbox() {
        _uiState.update { it.copy(activeMailboxFilter = null, mailSearchQuery = "") }
        if (_uiState.value.selectedTab == MainTab.ALL_MAILS) {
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

    fun refreshMails(isPullRefresh: Boolean = false) {
        val addressFilter = _uiState.value.activeMailboxFilter
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    mailsLoading = !isPullRefresh && it.mails.isEmpty(),
                    mailsRefreshing = isPullRefresh,
                    mailError = null
                )
            }
            repository.fetchMails(limit = PAGE_SIZE, offset = 0, addressFilter = addressFilter)
                .onSuccess { (items, count) ->
                    val total = if (count > 0) count else items.size
                    _uiState.update {
                        it.copy(
                            mails = items,
                            mailsTotal = total,
                            mailsHasMore = items.size >= PAGE_SIZE && items.size < total,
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
        if (state.mailsLoadingMore || !state.mailsHasMore) return
        viewModelScope.launch {
            _uiState.update { it.copy(mailsLoadingMore = true) }
            val nextOffset = state.mails.size
            repository.fetchMails(limit = PAGE_SIZE, offset = nextOffset, addressFilter = state.activeMailboxFilter)
                .onSuccess { (moreItems, _) ->
                    val merged = (state.mails + moreItems).distinctBy { it.id }
                    _uiState.update {
                        it.copy(
                            mails = merged,
                            mailsHasMore = moreItems.size >= PAGE_SIZE && merged.size < it.mailsTotal,
                            mailsLoadingMore = false
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(mailsLoadingMore = false, snackbarMessage = err.message ?: "加载更多失败")
                    }
                }
        }
    }

    fun refreshAddresses(isPullRefresh: Boolean = false) {
        if (_uiState.value.session.authMode != AuthMode.ADMIN) return
        val query = _uiState.value.addressSearchQuery
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    addressesLoading = !isPullRefresh && it.addresses.isEmpty(),
                    addressesRefreshing = isPullRefresh,
                    addressError = null
                )
            }
            repository.fetchAddresses(limit = PAGE_SIZE, offset = 0, query = query)
                .onSuccess { (items, count) ->
                    val total = if (count > 0) count else items.size
                    _uiState.update {
                        it.copy(
                            addresses = items,
                            addressesTotal = total,
                            addressesHasMore = items.size >= PAGE_SIZE && items.size < total,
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
        viewModelScope.launch {
            _uiState.update { it.copy(addressesLoadingMore = true) }
            val nextOffset = state.addresses.size
            repository.fetchAddresses(limit = PAGE_SIZE, offset = nextOffset, query = state.addressSearchQuery)
                .onSuccess { (moreItems, _) ->
                    val merged = (state.addresses + moreItems).distinctBy { it.id }
                    _uiState.update {
                        it.copy(
                            addresses = merged,
                            addressesHasMore = moreItems.size >= PAGE_SIZE && merged.size < it.addressesTotal,
                            addressesLoadingMore = false
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(addressesLoadingMore = false, snackbarMessage = err.message ?: "加载更多邮箱失败")
                    }
                }
        }
    }

    fun createMailbox(name: String, domain: String, enablePrefix: Boolean, onSuccess: (String) -> Unit) {
        if (name.isBlank()) {
            _uiState.update { it.copy(snackbarMessage = "请输入邮箱名称") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(actionInProgress = true) }
            repository.createAddress(name, domain, enablePrefix)
                .onSuccess { res ->
                    val created = res.address ?: "${name.trim()}@${domain.trim()}"
                    _uiState.update {
                        it.copy(
                            actionInProgress = false,
                            snackbarMessage = "已创建邮箱：$created"
                        )
                    }
                    onSuccess(created)
                    refreshAddresses()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(actionInProgress = false, snackbarMessage = err.message ?: "创建邮箱失败")
                    }
                }
        }
    }

    fun deleteMailbox(item: AddressItemDto) {
        viewModelScope.launch {
            _uiState.update { it.copy(actionInProgress = true) }
            repository.deleteAddress(item.id)
                .onSuccess {
                    _uiState.update { st ->
                        st.copy(
                            actionInProgress = false,
                            addresses = st.addresses.filterNot { it.id == item.id },
                            addressesTotal = (st.addressesTotal - 1).coerceAtLeast(0),
                            snackbarMessage = "已删除邮箱：${item.name}"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(actionInProgress = false, snackbarMessage = err.message ?: "删除邮箱失败")
                    }
                }
        }
    }

    fun loadAddressCredential(item: AddressItemDto) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    credentialDialogAddress = item.name,
                    credentialDialogJwt = null,
                    credentialLoading = true
                )
            }
            repository.fetchAddressCredential(item.id)
                .onSuccess { jwt ->
                    _uiState.update { it.copy(credentialDialogJwt = jwt, credentialLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            credentialDialogAddress = null,
                            credentialLoading = false,
                            snackbarMessage = err.message ?: "获取凭据失败"
                        )
                    }
                }
        }
    }

    fun dismissCredentialDialog() {
        _uiState.update { it.copy(credentialDialogAddress = null, credentialDialogJwt = null) }
    }

    fun selectMail(mail: ParsedMail) {
        _uiState.update { it.copy(selectedMail = mail) }
        val state = _uiState.value
        if (state.session.authMode == AuthMode.ADDRESS_JWT &&
            mail.isUnread &&
            state.openSettings?.enableMailReadStatus == true
        ) {
            toggleMailReadStatus(mail, markUnread = false, silent = true)
        }
    }

    fun closeMailDetail() {
        _uiState.update { it.copy(selectedMail = null) }
    }

    fun deleteMail(mail: ParsedMail) {
        viewModelScope.launch {
            _uiState.update { it.copy(actionInProgress = true) }
            repository.deleteMail(mail.id)
                .onSuccess {
                    _uiState.update { st ->
                        st.copy(
                            actionInProgress = false,
                            selectedMail = if (st.selectedMail?.id == mail.id) null else st.selectedMail,
                            mails = st.mails.filterNot { it.id == mail.id },
                            mailsTotal = (st.mailsTotal - 1).coerceAtLeast(0),
                            snackbarMessage = "已删除邮件"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(actionInProgress = false, snackbarMessage = err.message ?: "删除邮件失败")
                    }
                }
        }
    }

    fun toggleMailReadStatus(mail: ParsedMail, markUnread: Boolean, silent: Boolean = false) {
        if (_uiState.value.session.authMode != AuthMode.ADDRESS_JWT) return
        viewModelScope.launch {
            repository.updateMailReadStatus(mail.id, markUnread)
                .onSuccess {
                    _uiState.update { st ->
                        val updatedMails = st.mails.map {
                            if (it.id == mail.id) it.copy(isUnread = markUnread) else it
                        }
                        val updatedSelected = st.selectedMail?.let {
                            if (it.id == mail.id) it.copy(isUnread = markUnread) else it
                        }
                        st.copy(
                            mails = updatedMails,
                            selectedMail = updatedSelected,
                            snackbarMessage = if (silent) st.snackbarMessage else if (markUnread) "已标为未读" else "已标为已读"
                        )
                    }
                }
                .onFailure { err ->
                    if (!silent) {
                        _uiState.update { it.copy(snackbarMessage = err.message ?: "更新状态失败") }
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
                showCompose = true,
                draft = it.draft.copy(fromAddress = defaultFrom)
            )
        }
    }

    fun closeCompose(saveCurrent: Boolean = true) {
        if (saveCurrent) {
            repository.saveDraft(_uiState.value.draft)
        }
        _uiState.update { it.copy(showCompose = false) }
    }

    fun updateDraft(draft: LocalDraft) {
        _uiState.update { it.copy(draft = draft) }
        repository.saveDraft(draft)
    }

    fun sendMail() {
        val st = _uiState.value
        if (st.actionInProgress) return
        val draft = st.draft
        val from = draft.fromAddress.trim()
        val to = draft.toAddress.trim()
        val subject = draft.subject.trim()
        val body = draft.body
        if (st.session.authMode == AuthMode.ADMIN && from.isBlank()) {
            _uiState.update { it.copy(snackbarMessage = "请输入发件人邮箱") }
            return
        }
        if (to.isBlank()) {
            _uiState.update { it.copy(snackbarMessage = "请输入收件人邮箱") }
            return
        }
        if (subject.isBlank()) {
            _uiState.update { it.copy(snackbarMessage = "请输入邮件主题") }
            return
        }
        if (body.isBlank()) {
            _uiState.update { it.copy(snackbarMessage = "请输入邮件正文") }
            return
        }
        repository.saveDraft(draft)
        val matchedId = if (st.session.authMode == AuthMode.ADMIN) {
            st.addresses.firstOrNull { it.name.equals(from, ignoreCase = true) }?.id
        } else {
            null
        }
        val req = SendMailRequest(
            fromName = from.substringBefore('@'),
            toName = to.substringBefore('@'),
            toMail = to,
            subject = subject,
            isHtml = false,
            content = body
        )
        viewModelScope.launch {
            _uiState.update { it.copy(actionInProgress = true) }
            repository.sendMailReserved(req, fromAddress = from, addressId = matchedId)
                .onSuccess {
                    repository.clearDraft()
                    val updatedSent = repository.addSentMail(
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
                            actionInProgress = false,
                            draft = LocalDraft(),
                            sentMails = updatedSent,
                            showCompose = false,
                            snackbarMessage = "发送成功",
                            snackbarActionLabel = null
                        )
                    }
                }
                .onFailure { err ->
                    repository.saveDraft(draft)
                    _uiState.update {
                        it.copy(
                            actionInProgress = false,
                            snackbarMessage = err.message ?: "发信失败"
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
                showCompose = false,
                snackbarMessage = "草稿已丢弃"
            )
        }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null, snackbarActionLabel = null) }
    }

    companion object {
        private const val PAGE_SIZE = 20
    }
}
