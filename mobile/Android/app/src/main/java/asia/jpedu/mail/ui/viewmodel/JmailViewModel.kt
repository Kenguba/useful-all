package asia.jpedu.mail.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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
import kotlinx.coroutines.launch

enum class MainTab {
    ALL_MAILS,
    MAILBOXES
}

data class JmailUiState(
    val session: SessionData = SessionData(),
    val openSettings: OpenSettingsResponse? = null,
    val availableDomains: List<String> = listOf("jpedu.asia"),
    val authLoading: Boolean = false,
    val authError: String? = null,

    val selectedTab: MainTab = MainTab.ALL_MAILS,
    val activeMailboxFilter: String? = null,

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
    val actionInProgress: Boolean = false,
    val snackbarMessage: String? = null
) {
    val filteredMails: List<ParsedMail>
        get() {
            val q = mailSearchQuery.trim().lowercase()
            if (q.isBlank()) return mails
            return mails.filter { mail ->
                mail.subject.lowercase().contains(q) ||
                    mail.senderName.lowercase().contains(q) ||
                    mail.senderEmail.lowercase().contains(q) ||
                    mail.recipientAddress.lowercase().contains(q) ||
                    mail.snippet.lowercase().contains(q)
            }
        }
}

class JmailViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionStore = SessionStore(application)
    private val repository = JmailRepository(sessionStore)

    private val _uiState = MutableStateFlow(
        JmailUiState(
            session = repository.getSession(),
            draft = repository.loadDraft()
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
        _uiState.update {
            it.copy(
                session = current,
                selectedTab = MainTab.ALL_MAILS,
                activeMailboxFilter = null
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
                repository.refreshAddressSettingsIfNeeded().onSuccess {
                    _uiState.update { st -> st.copy(session = repository.getSession()) }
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
        repository.logout()
        _uiState.value = JmailUiState(
            session = repository.getSession(),
            draft = repository.loadDraft()
        )
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(selectedTab = tab, activeMailboxFilter = null) }
        if (tab == MainTab.MAILBOXES && _uiState.value.addresses.isEmpty()) {
            refreshAddresses()
        } else if (tab == MainTab.ALL_MAILS) {
            refreshMails()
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
                    _uiState.update {
                        it.copy(
                            actionInProgress = false,
                            draft = LocalDraft(),
                            showCompose = false,
                            snackbarMessage = "发送成功"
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
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    companion object {
        private const val PAGE_SIZE = 20
    }
}
