package asia.jpedu.mail.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import asia.jpedu.mail.data.local.AdminUsersCache
import asia.jpedu.mail.data.local.JmSettingsStore
import asia.jpedu.mail.data.persistence.AdminUsersTailMerge
import asia.jpedu.mail.data.persistence.MailHeadMerge
import asia.jpedu.mail.data.persistence.MergeContext
import asia.jpedu.mail.data.persistence.SettingsImportPreview
import asia.jpedu.mail.data.remote.CloudBackupClient
import asia.jpedu.mail.data.remote.CloudBackupEntry
import asia.jpedu.mail.patterns.components.DeferredDeleteController
import asia.jpedu.mail.data.local.LocalSentMail
import asia.jpedu.mail.data.local.MailListItemSnapshot
import asia.jpedu.mail.data.local.MailListSnapshot
import asia.jpedu.mail.data.local.SavedAccount
import asia.jpedu.mail.data.local.SessionData
import asia.jpedu.mail.data.local.SessionStore
import asia.jpedu.mail.data.model.AddressItemDto
import asia.jpedu.mail.data.model.AddressSenderDto
import asia.jpedu.mail.data.model.AdminAccountSettingsForm
import asia.jpedu.mail.data.model.AdminIpBlacklistForm
import asia.jpedu.mail.data.model.AdminUserBoundAddressDto
import asia.jpedu.mail.data.model.AdminUserItemDto
import asia.jpedu.mail.data.model.AdminSettingsSlot
import asia.jpedu.mail.data.model.AdminStatisticsResponse
import asia.jpedu.mail.data.model.AdminStorageInfo
import asia.jpedu.mail.data.model.AdminUserSettingsForm
import asia.jpedu.mail.data.model.AppPreferences
import asia.jpedu.mail.data.model.AuthMode
import asia.jpedu.mail.data.model.LocalDraft
import asia.jpedu.mail.data.model.MAIL_STATE_NORMAL
import asia.jpedu.mail.data.model.MailAttachment
import asia.jpedu.mail.data.model.MAIL_STATE_SPAM
import asia.jpedu.mail.data.model.MAIL_STATE_TRASH
import asia.jpedu.mail.data.model.OpenSettingsResponse
import asia.jpedu.mail.data.model.ParsedMail
import asia.jpedu.mail.data.model.SendMailRequest
import asia.jpedu.mail.data.model.SentMailItem
import asia.jpedu.mail.data.repository.JmailRepository
import asia.jpedu.mail.notification.*
import asia.jpedu.mail.patterns.gesture.DrawerSpec
import asia.jpedu.mail.patterns.gesture.OverlayConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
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
    SPAM,
    TRASH,
    UNKNOWN_MAILS
}

data class MailFolderState(
    val mails: List<ParsedMail> = emptyList(),
    val total: Int = 0,
    val loading: Boolean = false,
    val refreshing: Boolean = false,
    val loadingMore: Boolean = false,
    val hasMore: Boolean = false,
    val error: String? = null,
    val ownerKey: String = "",
    val loaded: Boolean = false
)

enum class MailQuickFilter {
    ALL,
    UNREAD,
    HAS_ATTACHMENT
}

private const val ALL_MAILBOX_KEY = ""
private const val MAX_MAILBOX_CACHE_SIZE = 32
private fun mailboxKeyOf(address: String?): String = address?.trim()?.lowercase().orEmpty()
private data class MailboxMailCache(val mails: List<ParsedMail>, val total: Int, val hasMore: Boolean, val gen: Long = 0L, val fromDisk: Boolean = false, val off: Int = mails.size)

private fun ParsedMail.toListItemSnapshot() = MailListItemSnapshot(
    id = id, address = recipientAddress, senderName = senderName, senderEmail = senderEmail,
    subject = subject, snippet = snippet, createdAtRaw = createdAtRaw, dateDisplay = dateDisplay,
    fullDateDisplay = fullDateDisplay, isUnread = isUnread, mailState = mailState,
    hasAttachment = attachments.isNotEmpty(), attNames = attachments.map { it.filename }
)

private fun MailListItemSnapshot.toParsedMail() = ParsedMail(
    id = id, recipientAddress = address, senderName = senderName, senderEmail = senderEmail,
    toHeader = "", ccHeader = "", subject = subject, snippet = snippet, textBody = "", htmlBody = null,
    dateDisplay = dateDisplay, fullDateDisplay = fullDateDisplay, createdAtRaw = createdAtRaw,
    isUnread = isUnread, rawMime = "",
    attachments = attNames.map { MailAttachment(it, "", 0, ByteArray(0)) },
    mailState = mailState
)

private fun ParsedMail.isListStub() = rawMime.isEmpty() && textBody.isEmpty() && htmlBody.isNullOrEmpty()
private data class IdxMail(val i: Int, val m: ParsedMail)
private data class BSnap(val g: Long, val e: List<IdxMail>)
private data class UndoMailStateAction(val ids: Set<Long>, val revertState: Int, val fromState: Int, val snaps: Map<String, BSnap>, val mails: Map<Long, ParsedMail>, val fbAddr: String?)

data class JmailUiState(
    val session: SessionData = SessionData(),
    val appPreferences: AppPreferences = AppPreferences(),
    val edgePercent: Int = 30,
    val pageRatios: Map<String, Int> = emptyMap(),
    val drawerMode: String = "full_page",
    val drawerRatios: Map<String, Int> = emptyMap(),
    val drawerConfigs: Map<String, OverlayConfig> = emptyMap(),
    val edgeSensitivity: Int = 100,
    val predictiveBack: Boolean = true,
    val edgeDamping: Float = 0.88f,
    val edgeStiffness: Float = 14.0f,
    val accountsPanelExpanded: Boolean = false,
    val currentAccountNotifEnabled: Boolean = true,
    val authLoading: Boolean = false,
    val authError: String? = null,
    val openSettings: OpenSettingsResponse? = null,
    val userRegisterEnabled: Boolean = false,
    val availableDomains: List<String> = listOf("jpedu.asia"),
    val sendBalance: Int? = null,
    val requestingSendAccess: Boolean = false,
    val adminStatistics: AdminStatisticsResponse? = null,
    val adminStorage: AdminStorageInfo? = null,
    val adminStatisticsLoading: Boolean = false,

    val currentTab: MainTab = MainTab.ALL_MAILS,
    val drawerFolder: DrawerFolder = DrawerFolder.ALL_MAIL,
    val activeMailboxFilter: String? = null,
    val mailsOwnerKey: String = ALL_MAILBOX_KEY,
    val showFilterBar: Boolean = true,
    val quickFilter: MailQuickFilter = MailQuickFilter.ALL,
    val showSettingsScreen: Boolean = false,
    val showAdminCenterScreen: Boolean = false,
    val showSenderBalancesScreen: Boolean = false,
    val showAdminSystemSettingsScreen: Boolean = false,
    val showAdminUsersScreen: Boolean = false,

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

    val allMailState: MailFolderState = MailFolderState(),
    val trashState: MailFolderState = MailFolderState(),
    val spamState: MailFolderState = MailFolderState(),
    val allMailBadgeCount: Int = 0,
    val trashBadgeCount: Int = 0,
    val spamBadgeCount: Int = 0,
    val emptyingTrash: Boolean = false,

    val sendboxMails: List<SentMailItem> = emptyList(),
    val sendboxTotal: Int = 0,
    val sendboxBadgeCount: Int = 0,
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
    val senderBalances: List<AddressSenderDto> = emptyList(),
    val senderBalancesLoading: Boolean = false,
    val senderBalancesRefreshing: Boolean = false,
    val senderBalancesError: String? = null,
    val userSettings: AdminSettingsSlot<AdminUserSettingsForm> = AdminSettingsSlot(),
    val accountSettings: AdminSettingsSlot<AdminAccountSettingsForm> = AdminSettingsSlot(),
    val ipBlacklistSettings: AdminSettingsSlot<AdminIpBlacklistForm> = AdminSettingsSlot(),
    val adminUsers: List<AdminUserItemDto> = emptyList(),
    val adminUsersTotal: Int = 0,
    val adminUsersHasMore: Boolean = false,
    val adminUsersQuery: String = "",
    val adminUsersActiveQuery: String = "",
    val adminUsersLoading: Boolean = false,
    val adminUsersRefreshing: Boolean = false,
    val adminUsersLoadingMore: Boolean = false,
    val adminUsersError: String? = null,
    val adminUsersSubmitting: Boolean = false,
    val selectedAdminUser: AdminUserItemDto? = null,
    val selectedUserAddresses: List<AdminUserBoundAddressDto> = emptyList(),
    val selectedUserAddressesLoading: Boolean = false,
    val selectedUserAddressesError: String? = null,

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
    val snackbarActionLabel: String? = null,
    val snackbarSeq: Long = 0L,
    val overlayDismissSeq: Long = 0L,
    val cloudBackupUrl: String = CloudBackupClient.DEFAULT_BASE_URL,
    val hasCloudBackupToken: Boolean = false,
    val cloudBackupTokenExpiresAt: Long = 0L,
    val cloudBackupBusy: Boolean = false,
    val cloudBackupListLoading: Boolean = false,
    val cloudBackupItems: List<CloudBackupEntry> = emptyList(), val cloudDef: String? = null,
    val pendingCloudDeleteKeys: Set<String> = emptySet(),
    val cloudBackupError: String? = null
) {
    val isSelectionMode: Boolean
        get() = selectedMailIds.isNotEmpty()

    val unreadCount: Int
        get() = allMailState.mails.count { it.isUnread && it.id !in pendingDeleteIds }

    val hasDraft: Boolean
        get() = draft.toAddress.isNotBlank() || draft.subject.isNotBlank() || draft.body.isNotBlank()

    fun filteredMailsFor(folder: DrawerFolder, mailboxFilter: String? = null, query: String = mailSearchQuery, qf: MailQuickFilter = quickFilter): List<ParsedMail> {
        val key = mailboxKeyOf(mailboxFilter)
        val sourceList = when {
            folder == DrawerFolder.UNKNOWN_MAILS -> unknownMails
            folder == DrawerFolder.TRASH -> if (trashState.ownerKey == key) trashState.mails else emptyList()
            folder == DrawerFolder.SPAM -> if (spamState.ownerKey == key) spamState.mails else emptyList()
            mailsOwnerKey == key -> mails
            key == ALL_MAILBOX_KEY -> allMailState.mails
            else -> emptyList()
        }
        val q = query.trim().lowercase()
        return sourceList.filter { mail ->
            if (mail.id in pendingDeleteIds) return@filter false
            if (folder == DrawerFolder.STARRED && mail.id !in starredIds) return@filter false
            when (qf) {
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

    val filteredMails: List<ParsedMail>
        get() = filteredMailsFor(drawerFolder, activeMailboxFilter)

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

// 页有效值:配了页键用页值,否则回退全局(无页键与现行单值行为一致)
fun JmailUiState.edgePctFor(pageKey: String?): Int =
    if (pageKey == null) edgePercent else pageRatios[pageKey] ?: edgePercent

class JmailViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionStore = SessionStore(application.applicationContext)
    private val repository = JmailRepository(sessionStore)
    private val appCtx get() = getApplication<Application>().applicationContext
    private val _uiState = MutableStateFlow(
        JmailUiState(
            session = repository.getSession(),
            appPreferences = repository.loadPreferences(),
            currentAccountNotifEnabled = acctNotifOn(repository.getSession()),
            starredIds = repository.loadStarredIds()
        ).withStoredUiConfig()
    )
    val uiState: StateFlow<JmailUiState> = _uiState.asStateFlow()

    private var pendingDeleteJob: Job? = null
    private var pendingTrashJob: Job? = null
    private var pendingTrashAction: UndoMailStateAction? = null
    private var pendingTrashSeqs: Map<Long, Long> = emptyMap()
    private var snapshotSyncJob: Job? = null
    private var lastUndoStateAction: UndoMailStateAction? = null
    private val cloudBackupClient: CloudBackupClient by lazy {
        CloudBackupClient(
            baseUrlProvider = { _uiState.value.cloudBackupUrl },
            authTokenProvider = { currentBackupStoreKey().let { k -> if (k.isEmpty()) "" else sessionStore.loadCloudBackupToken(k) } },
            onUnauthorizedRefresh = { refreshCloudBackupTokenSync(force = true) }
        )
    }
    private var cloudListJob: Job? = null
    private val lastBak = mutableMapOf<String, Pair<String, String>>()
    private fun bakBody(j: String) = org.json.JSONObject(j).apply { remove("exportedAt") }.toString()
    private val cloudDeleteCtrl: DeferredDeleteController<CloudBackupEntry, String> by lazy {
        DeferredDeleteController(
            scope = viewModelScope,
            keyOf = { it.key },
            onPendingChanged = { keys -> _uiState.update { it.copy(pendingCloudDeleteKeys = keys) } },
            onCommit = { batch ->
                var err: Throwable? = null
                val ok = mutableSetOf<String>()
                for (entry in batch) {
                    cloudBackupClient.deleteByKey(entry.key)
                        .onSuccess { ok += entry.key }
                        .onFailure { if (err == null) err = it }
                }
                if (ok.isNotEmpty()) { lastBak.values.removeAll { it.second in ok }; _uiState.update { it.copy(cloudBackupItems = it.cloudBackupItems.filterNot { e -> e.key in ok }, cloudDef = it.cloudDef?.takeUnless(ok::contains)) } }
                if (err != null) Result.failure(err!!) else Result.success(Unit)
            },
            onShowUndo = { n ->
                _uiState.update { it.copy(snackbarMessage = "已删除 $n 条云端备份", snackbarActionLabel = "撤销", snackbarSeq = it.snackbarSeq + 1L) }
            },
            onRestored = { msg -> notifySettingsMessage(msg) }
        )
    }
    private var mailsFetchJob: Job? = null
    private var mailsLoadMoreJob: Job? = null
    private var stateFolderFetchJob: Job? = null
    private var stateFolderLoadMoreJob: Job? = null
    private var folderCountsJob: Job? = null
    private var adminStatsJob: Job? = null
    private var senderBalancesJob: Job? = null
    private var senderConfigFetchJob: Job? = null
    private var userSettingsJob: Job? = null; private var accountSettingsJob: Job? = null; private var ipBlacklistJob: Job? = null
    private var userSaveJob: Job? = null; private var accountSaveJob: Job? = null; private var ipBlacklistSaveJob: Job? = null
    private var adminUsersJob: Job? = null; private var adminUsersLoadMoreJob: Job? = null; private var adminUserAddrsJob: Job? = null
    private class ListReq { var f: Job? = null; var m: Job? = null; var seq = 0L; fun reset(): Long { f?.cancel(); f = null; m?.cancel(); m = null; return ++seq } }
    private val unkReq = ListReq(); private val sbReq = ListReq(); private val addrReq = ListReq(); private var addrLoadedQuery = ""
    private var mailsRequestSeq = 0L
    private var stateFolderRequestSeq = 0L
    private var senderBalancesRequestSeq = 0L
    private var senderConfigRequestSeq = 0L
    private var userSettingsSeq = 0L; private var accountSettingsSeq = 0L; private var ipBlacklistSeq = 0L
    private var adminUsersSeq = 0L; private var adminUserAddrsSeq = 0L
    private var senderBalancesLoaded = false
    private var pendingNotifTap: NotificationTapPayload? = null
    @Volatile private var sessionEpoch = 0L; private var cacheGen = 0L; private var opSeq = 0L; private var activeOps = 0
    private val freshAt = HashMap<String, Long>(); private fun isFresh(k: String) = freshAt["$sessionEpoch:$k"]?.let { System.nanoTime() - it < 15_000_000_000L } == true; private fun markFresh(k: String) { freshAt["$sessionEpoch:$k"] = System.nanoTime() }
    private val mailOp = HashMap<Long, Long>(); private val deletingIds = HashSet<Long>()
    private val acctCache = LinkedHashMap<String, LinkedHashMap<String, MailboxMailCache>>()
    private var mailboxCache = LinkedHashMap<String, MailboxMailCache>()

    init {
        val s = repository.getSession()
        viewModelScope.launch(Dispatchers.IO) {
            val d = repository.loadDraft(); val sm = repository.loadSentMails(); val sa = if (s.isLoggedIn) upsertAcct() else repository.loadSavedAccounts()
            _uiState.update { it.copy(draft = d, sentMails = sm, savedAccounts = sa) }
        }
        if (s.isLoggedIn) bootstrapAfterLogin() else {
            viewModelScope.launch(Dispatchers.IO) { MailPollScheduler.cancel(appCtx); syncFcm() }
            loadPublicOpenSettings(s.baseUrl, s.customAuth)
        }
    }

    private val pageSize: Int
        get() = _uiState.value.appPreferences.pageSize.coerceIn(10, 50)

    private fun cancelMailRequests(): Long {
        mailsFetchJob?.cancel(); mailsFetchJob = null
        mailsLoadMoreJob?.cancel(); mailsLoadMoreJob = null
        return ++mailsRequestSeq
    }

    private fun cancelStateFolderRequests(): Long {
        stateFolderFetchJob?.cancel(); stateFolderFetchJob = null
        stateFolderLoadMoreJob?.cancel(); stateFolderLoadMoreJob = null
        return ++stateFolderRequestSeq
    }

    private fun resetMailBuckets(clear: Boolean = true) {
        sessionEpoch++
        cancelMailRequests()
        stateFolderFetchJob?.cancel(); stateFolderFetchJob = null
        stateFolderLoadMoreJob?.cancel(); stateFolderLoadMoreJob = null
        folderCountsJob?.cancel(); folderCountsJob = null
        adminStatsJob?.cancel(); adminStatsJob = null
        senderBalancesJob?.cancel(); senderBalancesJob = null
        senderConfigFetchJob?.cancel(); senderConfigFetchJob = null
        userSettingsJob?.cancel(); userSettingsJob = null; userSaveJob?.cancel(); userSaveJob = null; userSettingsSeq++
        accountSettingsJob?.cancel(); accountSettingsJob = null; accountSaveJob?.cancel(); accountSaveJob = null; accountSettingsSeq++
        ipBlacklistJob?.cancel(); ipBlacklistJob = null; ipBlacklistSaveJob?.cancel(); ipBlacklistSaveJob = null; ipBlacklistSeq++
        adminUsersJob?.cancel(); adminUsersJob = null; adminUsersLoadMoreJob?.cancel(); adminUsersLoadMoreJob = null; adminUsersSeq++
        adminUserAddrsJob?.cancel(); adminUserAddrsJob = null; adminUserAddrsSeq++
        unkReq.reset(); sbReq.reset(); addrReq.reset()
        stateFolderRequestSeq++
        senderBalancesRequestSeq++
        senderConfigRequestSeq++
        senderBalancesLoaded = false
        pendingTrashJob?.cancel(); pendingTrashJob = null; pendingTrashAction = null; pendingTrashSeqs = emptyMap()
        lastUndoStateAction = null; activeOps = 0; mailOp.clear(); deletingIds.clear(); if (clear) mailboxCache.clear()
    }

    private fun folderApiState(folder: DrawerFolder): String? = when (folder) {
        DrawerFolder.TRASH -> "trash"
        DrawerFolder.SPAM -> "spam"
        else -> null
    }

    private fun JmailUiState.withStateFolder(folder: DrawerFolder, fn: (MailFolderState) -> MailFolderState): JmailUiState =
        if (folder == DrawerFolder.TRASH) copy(trashState = fn(trashState)) else copy(spamState = fn(spamState))

    private fun MailFolderState.removeIds(ids: Set<Long>): MailFolderState {
        val rem = mails.filterNot { it.id in ids }
        return if (rem.size == mails.size) this else copy(mails = rem, total = (total - (mails.size - rem.size)).coerceAtLeast(0))
    }

    private fun MailFolderState.mapMails(fn: (ParsedMail) -> ParsedMail): MailFolderState =
        if (mails.isEmpty()) this else copy(mails = mails.map(fn))

    private fun folderMailState(folder: DrawerFolder): Int? = when (folder) {
        DrawerFolder.TRASH -> MAIL_STATE_TRASH
        DrawerFolder.SPAM -> MAIL_STATE_SPAM
        else -> null
    }
    private fun bucketKey(ms: Int, address: String?): String = mailboxKeyOf(address).let { if (ms == MAIL_STATE_NORMAL) it else "s:$ms:$it" }
    private fun bucketState(key: String): Int = when {
        key.startsWith("s:$MAIL_STATE_TRASH:") -> MAIL_STATE_TRASH
        key.startsWith("s:$MAIL_STATE_SPAM:") -> MAIL_STATE_SPAM
        else -> MAIL_STATE_NORMAL
    }
    private fun bucketAddrKey(key: String): String = if (key.startsWith("s:")) key.substringAfter(':').substringAfter(':') else key
    private fun isStaleMailReq(epoch: Long, seq: Long, key: String? = null, st: JmailUiState? = null): Boolean =
        epoch != sessionEpoch || seq != mailsRequestSeq || (key != null && st != null && mailboxKeyOf(st.activeMailboxFilter) != key)
    private fun isStaleStateReq(epoch: Long, seq: Long, folder: DrawerFolder? = null, addrKey: String? = null, st: JmailUiState? = null): Boolean =
        epoch != sessionEpoch || seq != stateFolderRequestSeq || (folder != null && addrKey != null && st != null && (st.drawerFolder != folder || mailboxKeyOf(st.activeMailboxFilter) != addrKey))

    private fun putMailboxCache(key: String, entry: MailboxMailCache) {
        mailboxCache.remove(key)
        mailboxCache[key] = entry
        if (mailboxCache.size > MAX_MAILBOX_CACHE_SIZE) mailboxCache.keys.firstOrNull()?.let { mailboxCache.remove(it) }
    }

    private fun mergeHead(old: MailboxMailCache?, f: List<ParsedMail>, lim: Int, tot: Int): MailboxMailCache {
        val m = MailHeadMerge.merge(old?.mails, f, MergeContext(limit = lim, total = tot))
        return MailboxMailCache(m, tot, f.size >= lim && m.size < tot, ++cacheGen, off = m.size)
    }
    private fun <T, K> appendTail(c: List<T>, m: List<T>, k: (T) -> K) = if (m.isEmpty()) c else c.mapTo(HashSet(c.size * 2), k).let { s -> c + m.filter { k(it) !in s } }
    private fun snapOf(items: List<ParsedMail>, total: Int, hasMore: Boolean) = MailListSnapshot(SessionStore.MAIL_SNAPSHOT_VERSION, System.currentTimeMillis(), total, hasMore, items.take(50).map(ParsedMail::toListItemSnapshot))
    private fun persistMailSnapshot(b: String, m: List<ParsedMail>, t: Int, hm: Boolean) {
        val a = canonicalKey() ?: return; val ep = sessionEpoch; val s = snapOf(m, t, hm)
        JmSettingsStore.io.execute { if (ep == sessionEpoch) sessionStore.saveMailListSnapshot(a, b, s) }
    }
    private fun syncSnapshotsSoon() {
        snapshotSyncJob?.cancel()
        snapshotSyncJob = viewModelScope.launch {
            delay(300); val a = canonicalKey() ?: return@launch; val ep = sessionEpoch
            val b = mailboxCache.map { (k, e) -> k to snapOf(e.mails, e.total, e.hasMore) }
            JmSettingsStore.io.execute { b.forEach { (k, s) -> if (ep == sessionEpoch) sessionStore.saveMailListSnapshot(a, k, s, false) }; if (ep == sessionEpoch) sessionStore.pruneMailListSnapshots(a) }
        }
    }

    private fun preheatAddressBuckets(items: List<AddressItemDto>) {
        val ep = sessionEpoch
        viewModelScope.launch {
            delay(1500); if (ep != sessionEpoch) return@launch
            for (item in items.take(3)) {
                val key = mailboxKeyOf(item.name)
                if (ep != sessionEpoch || key.isEmpty() || key in mailboxCache) continue
                repository.fetchMails(limit = pageSize, addressFilter = item.name).onSuccess { (m, t) ->
                    if (ep != sessionEpoch) return@onSuccess
                    val hm = m.size >= pageSize && m.size < t
                    putMailboxCache(key, MailboxMailCache(m, t, hm, ++cacheGen)); persistMailSnapshot(key, m, t, hm)
                }
            }
        }
    }

    private fun removeMailsFromCache(ids: Set<Long>) {
        if (ids.isEmpty()) return
        var changed = false
        for (k in mailboxCache.keys.toList()) {
            val e = mailboxCache[k] ?: continue
            val kept = e.mails.filterNot { it.id in ids }
            if (kept.size != e.mails.size) { val d = e.mails.size - kept.size; mailboxCache[k] = e.copy(mails = kept, total = (e.total - d).coerceAtLeast(0), off = (e.off - d).coerceAtLeast(kept.size)); changed = true }
        }
        if (changed) syncSnapshotsSoon()
    }

    private fun mapCachedMails(transform: (ParsedMail) -> ParsedMail) {
        var changed = false
        for (k in mailboxCache.keys.toList()) {
            val e = mailboxCache[k] ?: continue
            val mapped = e.mails.map(transform)
            if (mapped != e.mails) { mailboxCache[k] = e.copy(mails = mapped); changed = true }
        }
        if (changed) syncSnapshotsSoon()
    }

    private fun clearAddressInCache(address: String, keepEmpty: Boolean) {
        val k = mailboxKeyOf(address)
        if (keepEmpty) putMailboxCache(k, MailboxMailCache(emptyList(), 0, false, ++cacheGen)) else mailboxCache.remove(k)
        if (!keepEmpty) {
            for (ms in listOf(MAIL_STATE_TRASH, MAIL_STATE_SPAM)) mailboxCache.remove(bucketKey(ms, address))
        }
        val allStates = if (keepEmpty) listOf(MAIL_STATE_NORMAL) else listOf(MAIL_STATE_NORMAL, MAIL_STATE_TRASH, MAIL_STATE_SPAM)
        for (ms in allStates) {
            val ak = bucketKey(ms, null)
            mailboxCache[ak]?.let { all ->
                val kept = all.mails.filterNot { it.recipientAddress.equals(address, ignoreCase = true) }
                if (kept.size != all.mails.size) mailboxCache[ak] = all.copy(mails = kept, total = (all.total - (all.mails.size - kept.size)).coerceAtLeast(0))
            }
        }
        if (!keepEmpty) canonicalKey()?.let { sessionStore.removeMailListSnapshot(it, k) }
        syncSnapshotsSoon()
    }

    private fun JmailUiState.syncAllMail() = if (mailsOwnerKey == ALL_MAILBOX_KEY) copy(allMailState = MailFolderState(mails, mailsTotal, mailsLoading, mailsRefreshing, mailsLoadingMore, mailsHasMore, mailError, loaded = true)) else this
    private fun JmailUiState.mapMail(fn: (ParsedMail) -> ParsedMail) = copy(mails = mails.map(fn), allMailState = allMailState.mapMails(fn))

    private fun JmailUiState.withMailboxBucket(target: String?, cached: MailboxMailCache?, loadingIfUncached: Boolean): JmailUiState = copy(
        activeMailboxFilter = target,
        mailsOwnerKey = mailboxKeyOf(target),
        mails = cached?.mails ?: emptyList(),
        mailsTotal = cached?.total ?: 0,
        mailsHasMore = cached?.hasMore ?: false,
        mailsLoading = cached == null && loadingIfUncached,
        mailsRefreshing = false,
        mailsLoadingMore = false,
        mailError = null
    ).syncAllMail()

    private fun JmailUiState.withStateFolderBucket(folder: DrawerFolder, target: String?, cached: MailboxMailCache?, loadingIfUncached: Boolean): JmailUiState {
        val next = MailFolderState(
            mails = cached?.mails ?: emptyList(),
            total = cached?.total ?: 0,
            loading = cached == null && loadingIfUncached,
            hasMore = cached?.hasMore ?: false,
            ownerKey = mailboxKeyOf(target),
            loaded = cached != null
        )
        return copy(activeMailboxFilter = target).withStateFolder(folder) { next }
    }

    private fun JmailUiState.withoutDeletedMails(deletedIds: Set<Long>, newStarred: Set<Long>): JmailUiState {
        val rem = mails.filterNot { it.id in deletedIds }
        val remUnk = unknownMails.filterNot { it.id in deletedIds }
        val nt = trashState.removeIds(deletedIds)
        val ns = spamState.removeIds(deletedIds)
        return copy(
            mails = rem,
            mailsTotal = (mailsTotal - (mails.size - rem.size)).coerceAtLeast(0),
            allMailState = allMailState.removeIds(deletedIds),
            unknownMails = remUnk,
            unknownMailsTotal = (unknownMailsTotal - (unknownMails.size - remUnk.size)).coerceAtLeast(0),
            trashState = nt,
            spamState = ns,
            allMailBadgeCount = (allMailBadgeCount - (mails.size - rem.size)).coerceAtLeast(0),
            trashBadgeCount = (trashBadgeCount - (trashState.mails.size - nt.mails.size)).coerceAtLeast(0),
            spamBadgeCount = (spamBadgeCount - (spamState.mails.size - ns.mails.size)).coerceAtLeast(0),
            starredIds = newStarred
        )
    }

    private fun syncAfterAddressMutation(st: JmailUiState, targetKey: String, deleted: Boolean): JmailUiState {
        val nextFilter = if (deleted && mailboxKeyOf(st.activeMailboxFilter) == targetKey) null else st.activeMailboxFilter
        val nextOwner = mailboxKeyOf(nextFilter)
        fun syncSt(f: MailFolderState, ms: Int): MailFolderState {
            val c = mailboxCache[bucketKey(ms, nextFilter)]
            return when {
                c != null -> f.copy(mails = c.mails, total = c.total, hasMore = c.hasMore, ownerKey = nextOwner, loaded = true, loading = false)
                nextOwner == targetKey -> MailFolderState(ownerKey = nextOwner, loaded = false)
                deleted && nextFilter == null -> MailFolderState(ownerKey = ALL_MAILBOX_KEY, loaded = false)
                else -> f
            }
        }
        val base = when {
            mailboxKeyOf(st.activeMailboxFilter) == targetKey ->
                if (deleted) st.withMailboxBucket(null, mailboxCache[ALL_MAILBOX_KEY], loadingIfUncached = true)
                else st.copy(mails = emptyList(), mailsTotal = 0, mailsHasMore = false, mailError = null)
            st.activeMailboxFilter == null ->
                mailboxCache[ALL_MAILBOX_KEY]?.let { st.copy(mails = it.mails, mailsTotal = it.total, mailsHasMore = it.hasMore) } ?: st
            else -> st
        }
        return base.copy(allMailState = mailboxCache[ALL_MAILBOX_KEY]?.let { MailFolderState(it.mails, it.total, hasMore = it.hasMore, loaded = true) } ?: base.allMailState, trashState = syncSt(base.trashState, MAIL_STATE_TRASH), spamState = syncSt(base.spamState, MAIL_STATE_SPAM))
    }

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

    private fun bootstrapAfterLogin(sd: Boolean = false) {
        pendingDeleteJob?.cancel(); pendingDeleteJob = null
        resetMailBuckets(false)
        val currentSession = repository.getSession()
        val ep = sessionEpoch
        canonicalKey(currentSession)?.let { a ->
            val ex = acctCache.remove(a)
            mailboxCache = ex ?: LinkedHashMap<String, MailboxMailCache>().also { if (acctCache.size >= 3) acctCache.keys.firstOrNull()?.let(acctCache::remove) }
            acctCache[a] = mailboxCache
            if (ex == null) {
                fun tc(s: MailListSnapshot) = MailboxMailCache(s.items.map { it.toParsedMail() }, s.total, s.hasMore, ++cacheGen, true)
                sessionStore.loadMailListSnapshot(a, ALL_MAILBOX_KEY)?.let { putMailboxCache(ALL_MAILBOX_KEY, tc(it)) }
                JmSettingsStore.io.execute { val r = sessionStore.loadMailListSnapshots(a); if (r.isNotEmpty()) viewModelScope.launch { if (ep == sessionEpoch) r.forEach { (b, s) -> if (b !in mailboxCache) putMailboxCache(b, tc(s)) } } }
            }
            if (currentSession.authMode == AuthMode.ADMIN) JmSettingsStore.io.execute { val r = sessionStore.loadAddressBook(a); if (r != null && r.data.isNotEmpty()) viewModelScope.launch { if (ep == sessionEpoch && _uiState.value.addresses.isEmpty()) { addrLoadedQuery = ""; _uiState.update { it.copy(addresses = r.data, addressesTotal = maxOf(r.total, r.data.size), addressesHasMore = r.hasMore) } } } }
        } ?: run { mailboxCache = LinkedHashMap() }
        _uiState.update {
            it.withMailboxBucket(null, mailboxCache[ALL_MAILBOX_KEY], loadingIfUncached = true).copy(
                session = currentSession,
                currentTab = MainTab.ALL_MAILS,
                drawerFolder = DrawerFolder.ALL_MAIL,
                selectedMailIds = emptySet(),
                selectedMail = null, selectedSentMail = null,
                mailSearchQuery = "", addressSearchQuery = "", quickFilter = MailQuickFilter.ALL, showFilterBar = true,
                composeOpen = false, sendingMail = false, sentMails = repository.loadSentMails(), pendingDeleteIds = emptySet(),
                credentialDialogAddress = null, credentialDialogJwt = null, credentialDialogLoading = false,
                showSettingsScreen = false,
                showAdminCenterScreen = false,
                showSenderBalancesScreen = false,
                showAdminSystemSettingsScreen = false,
                showAdminUsersScreen = false,
                overlayDismissSeq = it.overlayDismissSeq + 1L,
                unknownMails = emptyList(),
                unknownMailsTotal = 0,
                trashState = MailFolderState(),
                spamState = MailFolderState(),
                allMailBadgeCount = 0,
                trashBadgeCount = 0,
                spamBadgeCount = 0,
                emptyingTrash = false,
                sendboxMails = emptyList(),
                sendboxTotal = 0,
                sendboxBadgeCount = 0,
                addresses = emptyList(),
                addressesTotal = 0,
                adminStatistics = null,
                adminStorage = null,
                adminStatisticsLoading = false,
                senderBalances = emptyList(),
                senderBalancesLoading = false,
                senderBalancesRefreshing = false,
                senderBalancesError = null,
                userSettings = AdminSettingsSlot(revision = it.userSettings.revision + 1L),
                accountSettings = AdminSettingsSlot(revision = it.accountSettings.revision + 1L),
                ipBlacklistSettings = AdminSettingsSlot(revision = it.ipBlacklistSettings.revision + 1L),
                adminUsers = emptyList(), adminUsersTotal = 0, adminUsersHasMore = false, adminUsersQuery = "", adminUsersActiveQuery = "",
                adminUsersLoading = false, adminUsersRefreshing = false, adminUsersLoadingMore = false,
                adminUsersError = null, adminUsersSubmitting = false,
                selectedAdminUser = null, selectedUserAddresses = emptyList(),
                selectedUserAddressesLoading = false, selectedUserAddressesError = null,
                senderConfigAddress = null,
                senderConfigLoading = false,
                senderConfigCurrent = null,
                senderConfigSaving = false,
                sendBalance = null
            )
        }
        pendingNotifTap?.let(::handleNotificationTap); refreshMails()
        if (currentSession.authMode == AuthMode.ADDRESS_JWT) viewModelScope.launch {
            repository.refreshAddressSettingsIfNeeded().onSuccess { cfg ->
                if (ep != sessionEpoch) return@onSuccess
                val r = repository.getSession(); val sv = withContext(Dispatchers.IO) { upsertAcct() }
                _uiState.update { it.copy(session = r, sendBalance = cfg.sendBalance, savedAccounts = sv, currentAccountNotifEnabled = acctNotifOn(r)) }
                withContext(Dispatchers.IO) { refreshCloudBackupTokenSync(force = false) }
                // 水位守卫:当前列表若还是磁盘快照恢复的存根,不许拿过期数据推进通知水位(等静默刷新以服务器数据覆盖后由 refreshMails 推进)
                if (mailboxCache[ALL_MAILBOX_KEY]?.fromDisk != true) recordInboxWm(r, _uiState.value.mails)
                pendingNotifTap?.let(::handleNotificationTap)
            }
        }
        viewModelScope.launch {
            delay(800); if (ep != sessionEpoch) return@launch
            withContext(Dispatchers.IO) { syncPoll(); syncFcm() }
            if (ep != sessionEpoch) return@launch
            repository.fetchOpenSettings().onSuccess { st -> if (ep == sessionEpoch) _uiState.update { it.copy(openSettings = st, availableDomains = st.domains.ifEmpty { st.defaultDomains.ifEmpty { listOf("jpedu.asia") } }) } }
        }
        viewModelScope.launch {
            withContext(Dispatchers.IO) { refreshCloudBackupTokenSync(force = false) }
            if (sd && sessionEpoch == ep) {
                val id = currentBackupAccountId(); val k = cloudBackupClient.list(id).getOrNull()?.second ?: return@launch
                cloudBackupClient.fetchByKey(k).onSuccess { if (sessionEpoch == ep && currentBackupAccountId() == id) { _uiState.update { s -> s.copy(cloudDef = k) }; importSettingsJson(it.data) } }
            }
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
                    stopNotifs(false)
                    val domains = settings?.domains?.ifEmpty {
                        settings.defaultDomains.ifEmpty { listOf("jpedu.asia") }
                    } ?: listOf("jpedu.asia")
                    val cur = repository.getSession(); val saved = upsertAcct()
                    _uiState.update {
                        it.copy(
                            session = cur, currentAccountNotifEnabled = acctNotifOn(cur),
                            authLoading = false,
                            authError = null,
                            openSettings = settings,
                            availableDomains = domains,
                            savedAccounts = saved
                        )
                    }
                    bootstrapAfterLogin(true)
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
                    stopNotifs(false)
                    val cur = repository.getSession(); val saved = upsertAcct()
                    _uiState.update {
                        it.copy(
                            session = cur, currentAccountNotifEnabled = acctNotifOn(cur),
                            authLoading = false,
                            authError = null,
                            savedAccounts = saved
                        )
                    }
                    bootstrapAfterLogin(true)
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(authLoading = false, authError = err.message ?: "凭据验证失败")
                    }
                }
        }
    }

    fun loadUserOpenSettings(baseUrl: String, customAuth: String = "") {
        viewModelScope.launch {
            val enabled = repository.fetchUserOpenSettings(baseUrl, customAuth)
                .map { it.enable }
                .getOrDefault(false)
            _uiState.update { it.copy(userRegisterEnabled = enabled) }
        }
    }

    suspend fun registerUser(baseUrl: String, email: String, password: String, customAuth: String): Result<Unit> =
        repository.registerUser(baseUrl, email, password, customAuth)

    suspend fun loginUser(
        baseUrl: String,
        email: String,
        password: String,
        customAuth: String
    ): Result<Pair<String, List<AdminUserBoundAddressDto>>> =
        repository.loginUserAndFetchBoundAddresses(baseUrl, email, password, customAuth)

    fun loginUserBoundAddress(baseUrl: String, userJwt: String, addressId: Long, customAuth: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(authLoading = true, authError = null) }
            repository.fetchBoundAddressJwt(baseUrl, userJwt, addressId, customAuth)
                .onSuccess { addrJwt -> loginAddressJwt(baseUrl, addrJwt, customAuth) }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(authLoading = false, authError = err.message ?: "获取邮箱凭据失败")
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
                    stopNotifs(false)
                    val cur = repository.getSession(); val saved = upsertAcct()
                    _uiState.update {
                        it.copy(
                            session = cur, currentAccountNotifEnabled = acctNotifOn(cur),
                            authLoading = false,
                            authError = null,
                            savedAccounts = saved,
                            snackbarMessage = "已创建并登录 $addr",
                            snackbarActionLabel = null
                        )
                    }
                    bootstrapAfterLogin(true)
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(authLoading = false, authError = err.message ?: "自助新建邮箱失败")
                    }
                }
        }
    }

    fun logout() = logoutInternal(false)
    private fun logoutInternal(deleted: Boolean) {
        val prev = repository.getSession(); val pk = canonicalKey(prev); val saved = repository.loadSavedAccounts()
        val keepLo = !deleted && pk != null && saved.any { canonicalKey(it.toSession()) == pk }
        pendingDeleteJob?.cancel(); cloudDeleteCtrl.clear(); stopNotifs(true); resetMailBuckets(); repository.logout()
        pk?.let { acctCache.remove(it); sessionStore.clearMailListSnapshots(it); JmSettingsStore.io.execute { sessionStore.clearMailListSnapshots(it) } }
        FcmDeviceSyncManager.onLogout(appCtx, prev, deleted, keepLo)
        val session = repository.getSession()
        _uiState.value = JmailUiState(
            session = session, appPreferences = repository.loadPreferences(), currentAccountNotifEnabled = acctNotifOn(session),
            draft = repository.loadDraft(), starredIds = repository.loadStarredIds(), sentMails = repository.loadSentMails(), savedAccounts = saved
        ).withStoredUiConfig()
        loadPublicOpenSettings(session.baseUrl, session.customAuth)
    }

    fun deleteCurrentAddress() {
        if (_uiState.value.session.authMode != AuthMode.ADDRESS_JWT) return
        val currentAddr = _uiState.value.session.currentAddress; val tk = canonicalKey()
        val currentSavedId = _uiState.value.savedAccounts.firstOrNull { tk != null && (it.id == tk || canonicalKey(it.toSession()) == tk) }?.id
        viewModelScope.launch {
            repository.deleteCurrentAddress()
                .onSuccess {
                    currentSavedId?.let(repository::removeSavedAccount)
                    tk?.let { sessionStore.setLo(it, false); sessionStore.clearAccountNotifPref(it) }
                    logoutInternal(true)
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
                    syncAddrSettings()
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

    // 切号/登出重建 UiState 时统一回读 jm_settings 的 UI 配置(单点):漏读会让分界线、模式、比例、
    // 灵敏度与弹簧在内存里瞬间回默认、杀进程重启才恢复(开发 P0-5 核验属实,原位收口)
    private fun JmailUiState.withStoredUiConfig(): JmailUiState = copy(
        edgePercent = sessionStore.edgePercent(),
        pageRatios = sessionStore.pageRatios(),
        drawerMode = sessionStore.drawerMode(),
        drawerRatios = listOf("full_page", "overlay", "push").associateWith { sessionStore.drawerRatio(it) },
        drawerConfigs = listOf("full_page", "overlay", "push").associateWith { sessionStore.drawerConfig(it) },
        edgeSensitivity = sessionStore.edgeSensitivity(),
        predictiveBack = sessionStore.predictiveBack(),
        edgeDamping = sessionStore.edgeDamping(),
        edgeStiffness = sessionStore.edgeStiffness(),
        accountsPanelExpanded = sessionStore.isAccountsExpanded(),
        cloudBackupUrl = sessionStore.loadCloudBackupUrl(),
        hasCloudBackupToken = currentBackupStoreKey(session).let { k -> k.isNotEmpty() && sessionStore.loadCloudBackupToken(k).isNotEmpty() },
        cloudBackupTokenExpiresAt = currentBackupStoreKey(session).let { k -> if (k.isEmpty()) 0L else sessionStore.loadCloudBackupTokenExpiry(k) }
    )

    fun switchAccount(account: SavedAccount) {
        val prevSeq = _uiState.value.overlayDismissSeq
        pendingDeleteJob?.cancel(); cloudDeleteCtrl.clear(); stopNotifs(false); resetMailBuckets(false); repository.switchToAccount(account)
        val cur = repository.getSession(); val saved = upsertAcct()
        _uiState.value = JmailUiState(
            session = cur, appPreferences = repository.loadPreferences(), currentAccountNotifEnabled = acctNotifOn(cur),
            draft = repository.loadDraft(), starredIds = repository.loadStarredIds(), sentMails = repository.loadSentMails(),
            savedAccounts = saved, snackbarMessage = "已切换至 ${account.label}", overlayDismissSeq = prevSeq
        ).withStoredUiConfig()
        bootstrapAfterLogin(true)
    }

    fun removeSavedAccount(accountId: String) {
        val rem = repository.loadSavedAccounts().firstOrNull { it.id == accountId }
        val rk = rem?.let { canonicalKey(it.toSession()) }; val curMatch = rem != null && repository.getSession().let { it.isLoggedIn && SessionStore.accountKey(rem.toSession()) == SessionStore.accountKey(it) }
        val upd = repository.removeSavedAccount(accountId)
        rk?.let { acctCache.remove(it); sessionStore.setLo(it, false); sessionStore.clearAccountNotifPref(it); sessionStore.clearMailListSnapshots(it); JmSettingsStore.io.execute { sessionStore.clearMailListSnapshots(it) } }
        if (curMatch) logoutInternal(false)
        else if (rem != null && rk != null) { MailNotificationDispatcher.dismissAll(appCtx, rk); FcmDeviceSyncManager.onLogout(appCtx, rem.toSession()) }
        _uiState.update { it.copy(savedAccounts = upd, snackbarMessage = "已从本机移除该账号", snackbarActionLabel = null) }
    }

    fun setCurrentAccountNotifEnabled(enabled: Boolean) {
        val k = canonicalKey() ?: return
        sessionStore.setAccountNotifEnabled(k, enabled); _uiState.update { it.copy(currentAccountNotifEnabled = enabled) }
        MailNotificationDispatcher.dismissAll(appCtx, k)
        if (enabled) { sessionStore.clearMailWatermark(k); alignWm(k) { syncFcm() } } else syncFcm()
        syncPoll()
    }

    fun updatePreferences(newPrefs: AppPreferences) {
        val old = _uiState.value.appPreferences; repository.savePreferences(newPrefs); _uiState.update { it.copy(appPreferences = newPrefs) }
        if (newPrefs.pageSize != old.pageSize && _uiState.value.session.isLoggedIn) { refreshMails(); if (_uiState.value.session.authMode == AuthMode.ADMIN) refreshAddresses() }
    }

    fun setAccountsExpanded(v: Boolean) {
        sessionStore.setAccountsExpanded(v)
        _uiState.update { it.copy(accountsPanelExpanded = v) }
    }
    fun setEdgePercent(v: Int) {
        val c = v.coerceIn(0, 100); sessionStore.setEdgePercent(c); _uiState.update { it.copy(edgePercent = c) }
    }
    // pageKey=null 写全局键;clear 删页键即恢复跟随全局
    fun setEdgePercent(pageKey: String?, v: Int) {
        if (pageKey == null) { setEdgePercent(v); return }
        val c = v.coerceIn(0, 100); sessionStore.setEdgePercent(pageKey, c)
        _uiState.update { it.copy(pageRatios = it.pageRatios + (pageKey to c)) }
    }
    fun clearEdgePercent(pageKey: String) {
        sessionStore.clearEdgePercent(pageKey)
        _uiState.update { it.copy(pageRatios = it.pageRatios - pageKey) }
    }
    fun setDrawerMode(v: String) {
        val k = asia.jpedu.mail.patterns.gesture.FollowDrawerMode.fromKey(v).key
        sessionStore.setDrawerMode(k); _uiState.update { it.copy(drawerMode = k) }
    }
    fun setDrawerRatio(modeKey: String, v: Int) {
        val c = v.coerceIn(1, 100); sessionStore.setDrawerRatio(modeKey, c)
        _uiState.update { it.copy(drawerRatios = it.drawerRatios + (modeKey to c)) }
    }
    fun setDrawerParams(modeKey: String, scale: Float, mask: Float, preset: String? = null) {
        val k = asia.jpedu.mail.patterns.gesture.FollowDrawerMode.fromKey(modeKey).key; val c = sessionStore.saveDrawerConfig(k, scale, mask, preset)
        _uiState.update { it.copy(drawerConfigs = it.drawerConfigs + (k to c)) }
    }
    fun setEdgeSensitivity(v: Int) {
        val c = v.coerceIn(0, 100); sessionStore.setEdgeSensitivity(c)
        _uiState.update { it.copy(edgeSensitivity = c) }
    }
    fun setEdgeDamping(v: Float) {
        val c = DrawerSpec.clampZeta(v); sessionStore.setEdgeDamping(c)
        _uiState.update { it.copy(edgeDamping = c) }
    }
    fun setEdgeStiffness(v: Float) {
        val c = DrawerSpec.clampOmega(v); sessionStore.setEdgeStiffness(c)
        _uiState.update { it.copy(edgeStiffness = c) }
    }
    fun consumeNotifPermPrompt(): Boolean = if (sessionStore.isNotifPermissionPrompted()) false else { sessionStore.setNotifPermissionPrompted(true); true }

    fun onNotificationPermissionGranted() {
        canonicalKey()?.let { if (sessionStore.getMailWatermark(it) < 0L) alignWm(it) }
        syncPoll()
    }

    fun handleNotificationTap(p: NotificationTapPayload) {
        val st = _uiState.value; val key = canonicalKey(st.session)
        if (key == null && st.session.isLoggedIn) { pendingNotifTap = p; return }
        pendingNotifTap = null
        if (key != p.accountKey) {
            val lo = sessionStore.fcmMeta().lo
            val tgt = repository.loadSavedAccounts().firstOrNull { canonicalKey(it.toSession()) == p.accountKey && p.accountKey !in lo }
            if (tgt != null) { if (st.composeOpen) repository.saveDraft(st.draft); pendingNotifTap = p; switchAccount(tgt); return }
            _uiState.update { it.copy(snackbarMessage = "该通知属于其他账号，请先切换", snackbarActionLabel = null, snackbarSeq = it.snackbarSeq + 1) }; return
        }
        if (st.composeOpen) repository.saveDraft(st.draft)
        if (p.isSummary) MailNotificationDispatcher.dismissAll(appCtx, key)
        else if (p.mailId > 0L) MailNotificationDispatcher.dismissForReadMails(appCtx, key, setOf(p.mailId))
        senderConfigFetchJob?.cancel(); senderConfigFetchJob = null
        _uiState.update { it.copy(currentTab = MainTab.ALL_MAILS, drawerFolder = DrawerFolder.ALL_MAIL, selectedMail = null, selectedSentMail = null, showSettingsScreen = false, showAdminCenterScreen = false, showSenderBalancesScreen = false, showAdminSystemSettingsScreen = false, showAdminUsersScreen = false, composeOpen = false, quickFilter = MailQuickFilter.ALL, credentialDialogAddress = null, senderConfigAddress = null, overlayDismissSeq = it.overlayDismissSeq + 1) }
        val box = p.targetMailbox?.trim()?.takeIf { it.isNotEmpty() }
        if (st.session.authMode == AuthMode.ADMIN && box != null) openMailbox(box) else closeMailbox()
    }

    private fun canonicalKey(s: SessionData = _uiState.value.session): String? =
        if (s.isLoggedIn && SessionStore.hasCanonicalAccountKey(s)) SessionStore.accountKey(s) else null

    private fun acctNotifOn(s: SessionData = repository.getSession()) = canonicalKey(s)?.let(sessionStore::isAccountNotifEnabled) ?: sessionStore.defaultAccountNotifEnabled()
    private fun upsertAcct() = repository.upsertCurrentAccount { ev -> ev.forEach { FcmDeviceSyncManager.onLogout(appCtx, it.toSession()) } }
    private suspend fun syncAddrSettings() { val oj = repository.getSession().addressJwt; repository.refreshAddressSettingsIfNeeded().onSuccess { c -> val r = repository.getSession(); _uiState.update { it.copy(session = r, sendBalance = c.sendBalance, savedAccounts = repository.loadSavedAccounts()) }; if (r.addressJwt != oj) syncFcm() } }
    private fun syncFcm() = FcmDeviceSyncManager.syncCurrent(appCtx)
    private fun syncPoll() = _uiState.value.let { MailPollScheduler.sync(appCtx, it.session.isLoggedIn, it.currentAccountNotifEnabled) }
    private fun stopNotifs(clearTap: Boolean) { if (clearTap) { canonicalKey()?.let { MailNotificationDispatcher.dismissAll(appCtx, it) }; pendingNotifTap = null }; MailPollScheduler.cancel(appCtx) }
    private fun dismissNotifs(ids: Set<Long>) { if (ids.isNotEmpty()) canonicalKey()?.let { MailNotificationDispatcher.dismissForReadMails(appCtx, it, ids) } }
    private fun recordWm(k: String, id: Long) { if (sessionStore.getMailWatermark(k).let { it < 0L || id > it }) sessionStore.setMailWatermark(k, id) }
    private fun recordInboxWm(s: SessionData, items: List<ParsedMail>, zero: Boolean = false) {
        if (_uiState.value.activeMailboxFilter == null && _uiState.value.drawerFolder == DrawerFolder.ALL_MAIL) canonicalKey(s)?.let { k -> (items.maxOfOrNull { it.id } ?: if (zero) 0L else null)?.let { recordWm(k, it) } }
    }

    private fun alignWm(key: String, onDone: (() -> Unit)? = null) {
        val ep = sessionEpoch
        viewModelScope.launch {
            try { repository.fetchMails(limit = 1, offset = 0).onSuccess { (items, _) -> if (ep == sessionEpoch && canonicalKey() == key) recordWm(key, items.maxOfOrNull { it.id } ?: 0L) } }
            finally { onDone?.invoke() }
        }
    }

    fun openSettings() {
        _uiState.update { it.copy(showSettingsScreen = true) }
    }

    fun closeSettings() {
        _uiState.update { it.copy(showSettingsScreen = false) }
    }

    fun openAdminCenter() {
        if (_uiState.value.session.authMode != AuthMode.ADMIN) return
        _uiState.update {
            it.copy(
                showSettingsScreen = false,
                showAdminCenterScreen = true,
                showSenderBalancesScreen = false,
                showAdminSystemSettingsScreen = false,
                showAdminUsersScreen = false
            )
        }
        refreshAdminStatistics()
    }

    fun closeAdminCenter() {
        _uiState.update {
            it.copy(showAdminCenterScreen = false, showSenderBalancesScreen = false, showAdminSystemSettingsScreen = false, showAdminUsersScreen = false)
        }
    }

    fun exportSettingsJson(): String = sessionStore.exportSettingsJson()

    fun previewSettingsImport(payload: String): Result<SettingsImportPreview> =
        sessionStore.previewSettingsImport(payload)

    fun importSettingsJson(payload: String): Result<Unit> =
        sessionStore.importSettingsJson(payload).onSuccess { reloadSettingsUiState() }

    fun commitSettingsImport(payload: String, src: String, ck: String? = null): Result<Unit> =
        importSettingsJson(payload).onSuccess {
            _uiState.update { it.copy(snackbarMessage = "已从${src}导入设置", snackbarActionLabel = "撤销设置", snackbarSeq = it.snackbarSeq + 1L) }
            if (ck != null) viewModelScope.launch { val id = currentBackupAccountId(); cloudBackupClient.setDefault(id, ck).onSuccess { if (currentBackupAccountId() == id) _uiState.update { s -> s.copy(cloudDef = ck) } } }
        }.onFailure { notifySettingsMessage("导入失败：${it.message ?: "格式无效"}，已保持原设置") }

    fun undoSettings(): Boolean = sessionStore.undoSettings().also { if (it) reloadSettingsUiState() }
    fun undoSettingsImport() = notifySettingsMessage(if (undoSettings()) "已撤销导入，恢复原设置" else "无可撤销记录")
    fun notifySettingsMessage(msg: String) { _uiState.update { it.toast(msg) } }

    fun currentBackupAccountId(): String {
        val s = _uiState.value.session
        val raw = if (s.authMode == AuthMode.ADMIN) "admin@${s.baseUrl.trim().removePrefix("https://").removePrefix("http://").trimEnd('/').ifBlank { "jmail" }}"
        else s.currentAddress.ifBlank { "default@jmail" }
        return CloudBackupClient.sanitizeAccountId(raw)
    }

    private fun currentBackupStoreKey(s: SessionData = _uiState.value.session): String =
        if (s.isLoggedIn && SessionStore.hasCanonicalAccountKey(s)) SessionStore.accountKey(s) else ""

    private fun refreshCloudBackupTokenSync(force: Boolean = false): String? {
        val s = _uiState.value.session
        val acctKey = currentBackupStoreKey(s)
        if (!s.isLoggedIn || acctKey.isEmpty()) return null
        if (!force) {
            val cached = sessionStore.loadCloudBackupToken(acctKey)
            val exp = sessionStore.loadCloudBackupTokenExpiry(acctKey)
            if (cached.isNotEmpty() && (exp <= 0L || exp - System.currentTimeMillis() > 5 * 60_000L)) {
                _uiState.update { it.copy(hasCloudBackupToken = true, cloudBackupTokenExpiresAt = exp) }
                return cached
            }
        }
        val authHdr = if (s.authMode == AuthMode.ADDRESS_JWT && s.addressJwt.isNotBlank()) "Bearer ${s.addressJwt.trim()}" else null
        val adminAuth = if (s.authMode == AuthMode.ADMIN && s.adminPassword.isNotBlank()) s.adminPassword.trim() else null
        if (authHdr == null && adminAuth == null) return null
        val res = cloudBackupClient.exchangeTokenSync(authHdr, adminAuth, s.customAuth.trim().ifEmpty { null })
        val issued = res.getOrNull() ?: return null
        if (currentBackupStoreKey() == acctKey) {
            sessionStore.saveCloudBackupToken(acctKey, issued.token, issued.expiresAtMs)
            _uiState.update { it.copy(hasCloudBackupToken = true, cloudBackupTokenExpiresAt = issued.expiresAtMs) }
        }
        return issued.token
    }

    fun refreshCloudBackupToken() {
        viewModelScope.launch {
            _uiState.update { it.copy(cloudBackupBusy = true) }
            val tok = withContext(Dispatchers.IO) { refreshCloudBackupTokenSync(force = true) }
            _uiState.update { it.copy(cloudBackupBusy = false) }
            notifySettingsMessage(if (!tok.isNullOrEmpty()) "云端备份凭据已自动同步" else "同步云端凭据失败，请检查登录状态或网络")
        }
    }

    fun saveCloudBackupUrl(raw: String): Result<String> = CloudBackupClient.validateBaseUrl(raw).onSuccess { clean ->
        val changed = clean != _uiState.value.cloudBackupUrl
        sessionStore.saveCloudBackupUrl(clean)
        cloudListJob?.cancel()
        val acctKey = currentBackupStoreKey()
        if (changed && acctKey.isNotEmpty()) sessionStore.clearCloudBackupToken(acctKey)
        val hasTok = acctKey.isNotEmpty() && sessionStore.loadCloudBackupToken(acctKey).isNotEmpty()
        val expAt = if (hasTok) sessionStore.loadCloudBackupTokenExpiry(acctKey) else 0L
        _uiState.update {
            it.copy(cloudBackupUrl = clean, hasCloudBackupToken = hasTok, cloudBackupTokenExpiresAt = expAt, cloudBackupItems = emptyList(), cloudDef = null, cloudBackupError = null)
                .toast(if (clean == CloudBackupClient.DEFAULT_BASE_URL) "已恢复默认云端备份链接" else "云端备份链接已保存")
        }
        if (changed) viewModelScope.launch { withContext(Dispatchers.IO) { refreshCloudBackupTokenSync(force = true) } }
    }

    fun uploadCloudBackup() {
        val st = _uiState.value; if (st.cloudBackupBusy) return
        val id = currentBackupAccountId(); val data = exportSettingsJson()
        val scope = "${st.cloudBackupUrl}|$id"; val body = bakBody(data)
        if (lastBak[scope]?.let { (b, k) -> b == body && k !in st.pendingCloudDeleteKeys } == true) return notifySettingsMessage("设置无变更，无需重复备份")
        viewModelScope.launch {
            _uiState.update { it.copy(cloudBackupBusy = true) }
            val res = cloudBackupClient.backup(id, data)
            res.onSuccess { k -> lastBak[scope] = body to k }
            _uiState.update { it.copy(cloudBackupBusy = false, cloudDef = res.getOrNull()?.takeIf { currentBackupAccountId() == id } ?: it.cloudDef) }
            notifySettingsMessage(res.fold({ "云端备份成功（$it）" }, { "云端备份失败：${it.message ?: "网络异常"}" }))
        }
    }

    fun deleteCloudBackup(entry: CloudBackupEntry) = cloudDeleteCtrl.delete(entry)

    fun loadCloudBackupList() {
        val id = currentBackupAccountId()
        cloudDeleteCtrl.flushNow()
        cloudListJob?.cancel()
        cloudListJob = viewModelScope.launch {
            _uiState.update { it.copy(cloudBackupListLoading = true, cloudBackupError = null) }
            cloudBackupClient.list(id).onSuccess { (items, dk) ->
                if (currentBackupAccountId() != id) return@onSuccess
                _uiState.update { it.copy(cloudBackupListLoading = false, cloudBackupItems = items, cloudDef = dk, cloudBackupError = null) }
            }.onFailure { e ->
                if (currentBackupAccountId() != id) return@onFailure
                _uiState.update { it.copy(cloudBackupListLoading = false, cloudBackupError = e.message ?: "获取列表失败") }
            }
        }
    }

    fun fetchCloudBackupForPreview(key: String, onLoaded: (String, SettingsImportPreview) -> Unit) {
        if (_uiState.value.cloudBackupBusy) return
        viewModelScope.launch {
            _uiState.update { it.copy(cloudBackupBusy = true) }
            val res = cloudBackupClient.fetchByKey(key)
            _uiState.update { it.copy(cloudBackupBusy = false) }
            res.onSuccess { p ->
                previewSettingsImport(p.data).onSuccess { onLoaded(p.data, it) }
                    .onFailure { notifySettingsMessage("云端备份校验失败：${it.message ?: "格式无效"}，已保持原设置") }
            }.onFailure { notifySettingsMessage("拉取云端备份失败：${it.message ?: "网络异常"}") }
        }
    }

    private fun reloadSettingsUiState() {
        val prev = _uiState.value
        val newPrefs = repository.loadPreferences()
        val newNotif = acctNotifOn(prev.session)
        val newCloudUrl = sessionStore.loadCloudBackupUrl()
        val cloudChanged = newCloudUrl != prev.cloudBackupUrl
        if (cloudChanged) { cloudListJob?.cancel(); cloudDeleteCtrl.clear() }
        _uiState.update {
            it.copy(
                appPreferences = newPrefs,
                currentAccountNotifEnabled = newNotif,
                cloudBackupItems = if (cloudChanged) emptyList() else it.cloudBackupItems, cloudDef = if (cloudChanged) null else it.cloudDef,
                cloudBackupError = if (cloudChanged) null else it.cloudBackupError
            ).withStoredUiConfig()
        }
        if (newPrefs.pageSize != prev.appPreferences.pageSize && prev.session.isLoggedIn) {
            refreshMails()
            if (prev.session.authMode == AuthMode.ADMIN) refreshAddresses()
        }
        if (newNotif != prev.currentAccountNotifEnabled) {
            syncFcm()
            syncPoll()
        }
    }

    fun openSenderBalances(forceRefresh: Boolean = false) {
        if (_uiState.value.session.authMode != AuthMode.ADMIN) return
        _uiState.update { it.copy(showSettingsScreen = false, showAdminCenterScreen = false, showSenderBalancesScreen = true, showAdminSystemSettingsScreen = false, showAdminUsersScreen = false) }
        if (_uiState.value.senderBalances.isEmpty()) {
            canonicalKey()?.let { a -> sessionStore.loadSenderBalances(a)?.let { cached -> _uiState.update { it.copy(senderBalances = cached, senderBalancesError = null) } } }
        }
        val hasCached = _uiState.value.senderBalances.isNotEmpty()
        if (forceRefresh || (!senderBalancesLoaded && !_uiState.value.senderBalancesLoading && !_uiState.value.senderBalancesRefreshing)) {
            refreshSenderBalances(isRefresh = hasCached, silent = hasCached && !forceRefresh)
        }
    }

    fun closeSenderBalances() {
        _uiState.update { it.copy(showSenderBalancesScreen = false) }
    }

    fun openAdminSystemSettings() {
        if (_uiState.value.session.authMode != AuthMode.ADMIN) return
        _uiState.update { it.copy(showSettingsScreen = false, showAdminCenterScreen = false, showSenderBalancesScreen = false, showAdminSystemSettingsScreen = true, showAdminUsersScreen = false) }
        val s = _uiState.value
        if (!s.userSettings.loaded && !s.userSettings.busy) refreshAdminUserSettings()
        if (!s.accountSettings.loaded && !s.accountSettings.busy) refreshAdminAccountSettings()
        if (!s.ipBlacklistSettings.loaded && !s.ipBlacklistSettings.busy) refreshAdminIpBlacklistSettings()
    }

    fun openAdminUsers() {
        if (_uiState.value.session.authMode != AuthMode.ADMIN) return
        _uiState.update { it.copy(showSettingsScreen = false, showAdminCenterScreen = false, showSenderBalancesScreen = false, showAdminSystemSettingsScreen = false, showAdminUsersScreen = true) }
        if (_uiState.value.adminUsers.isEmpty() && _uiState.value.adminUsersQuery.isBlank()) {
            canonicalKey()?.let { a -> sessionStore.loadAdminUsersCache(a)?.let { c -> _uiState.update { it.copy(adminUsers = c.items, adminUsersTotal = c.total, adminUsersHasMore = c.hasMore, adminUsersActiveQuery = "") } } }
        }
        val s = _uiState.value
        if (!s.adminUsersLoading && !s.adminUsersRefreshing && !isFresh("au")) refreshAdminUsers(isRefresh = s.adminUsers.isNotEmpty(), silent = s.adminUsers.isNotEmpty())
    }

    fun closeAdminUsers() {
        adminUserAddrsJob?.cancel(); adminUserAddrsSeq++
        _uiState.update { it.copy(showAdminUsersScreen = false, selectedAdminUser = null, selectedUserAddresses = emptyList(), selectedUserAddressesLoading = false, selectedUserAddressesError = null) }
    }
    fun closeAdminSystemSettings() { _uiState.update { it.copy(showAdminSystemSettingsScreen = false) } }

    fun refreshAdminUserSettings(postSave: Boolean = false) {
        if (_uiState.value.session.authMode != AuthMode.ADMIN || _uiState.value.userSettings.saving) return
        val seq = ++userSettingsSeq; userSettingsJob?.cancel()
        userSettingsJob = fetchSlot("注册设置", postSave, { seq == userSettingsSeq }, { it.userSettings }, { s, v -> s.copy(userSettings = v) }, repository::fetchAdminUserSettings)
    }
    fun saveAdminUserSettings(form: AdminUserSettingsForm) {
        val st = _uiState.value; val raw = st.userSettings.rawJson ?: return
        if (st.session.authMode != AuthMode.ADMIN || st.userSettings.saving) return
        val err = validateVerifyMailSender(form.enableMailVerify, form.verifyMailSender, if (st.openSettings != null) st.availableDomains else emptyList()) ?: if (form.maxAddressCount < 0) "单用户最大邮箱数不能为负数" else null
        if (err != null) { _uiState.update { it.toast(err) }; return }
        userSettingsJob?.cancel(); userSettingsJob = null; userSettingsSeq++
        userSaveJob = saveSlot("注册设置", { it.userSettings }, { s, v -> s.copy(userSettings = v) }, { repository.saveAdminUserSettings(raw, form) }) { refreshAdminUserSettings(postSave = true) }
    }
    fun refreshAdminAccountSettings(postSave: Boolean = false) {
        if (_uiState.value.session.authMode != AuthMode.ADMIN || _uiState.value.accountSettings.saving) return
        val seq = ++accountSettingsSeq; accountSettingsJob?.cancel()
        accountSettingsJob = fetchSlot("账号设置", postSave, { seq == accountSettingsSeq }, { it.accountSettings }, { s, v -> s.copy(accountSettings = v) }, repository::fetchAdminAccountSettings)
    }
    fun refreshAdminIpBlacklistSettings(postSave: Boolean = false) {
        if (_uiState.value.session.authMode != AuthMode.ADMIN || _uiState.value.ipBlacklistSettings.saving) return
        val seq = ++ipBlacklistSeq; ipBlacklistJob?.cancel()
        ipBlacklistJob = fetchSlot("IP 黑名单", postSave, { seq == ipBlacklistSeq }, { it.ipBlacklistSettings }, { s, v -> s.copy(ipBlacklistSettings = v) }, repository::fetchAdminIpBlacklistSettings)
    }

    fun saveAdminIpBlacklistSettings(form: AdminIpBlacklistForm) {
        val st = _uiState.value; val raw = st.ipBlacklistSettings.rawJson ?: return
        if (st.session.authMode != AuthMode.ADMIN || st.ipBlacklistSettings.saving) return
        if (form.dailyRequestLimit !in 1..1_000_000) { _uiState.update { it.toast("每日请求上限须在 1 至 1,000,000 之间") }; return }
        ipBlacklistJob?.cancel(); ipBlacklistJob = null; ipBlacklistSeq++
        ipBlacklistSaveJob = saveSlot("IP 黑名单", { it.ipBlacklistSettings }, { s, v -> s.copy(ipBlacklistSettings = v) }, { repository.saveAdminIpBlacklistSettings(raw, form) }) { refreshAdminIpBlacklistSettings(postSave = true) }
    }

    private fun mergeAdminUsers(old: List<AdminUserItemDto>, fresh: List<AdminUserItemDto>, total: Int): List<AdminUserItemDto> =
        AdminUsersTailMerge.merge(old, fresh, MergeContext(limit = 20, total = total, isDefaultQuery = true))
    private fun persistAdminUsersCache() {
        val a = canonicalKey() ?: return; val ep = sessionEpoch; val s = _uiState.value
        val c = AdminUsersCache(System.currentTimeMillis(), s.adminUsersTotal, s.adminUsersHasMore, s.adminUsers)
        JmSettingsStore.io.execute { if (ep == sessionEpoch) sessionStore.saveAdminUsersCache(a, c) }
    }
    fun refreshAdminUsers(isRefresh: Boolean = false, query: String = _uiState.value.adminUsersQuery, silent: Boolean = false) {
        if (_uiState.value.session.authMode != AuthMode.ADMIN) return
        val q = query.trim()
        val ep = sessionEpoch
        val seq = ++adminUsersSeq
        adminUsersJob?.cancel(); adminUsersLoadMoreJob?.cancel()
        val showFull = !isRefresh && _uiState.value.adminUsers.isEmpty()
        _uiState.update { it.copy(adminUsersQuery = query, adminUsersLoading = showFull, adminUsersRefreshing = !showFull && !silent, adminUsersLoadingMore = false, adminUsersError = null) }
        adminUsersJob = viewModelScope.launch {
            repository.fetchAdminUsers(limit = 20, offset = 0, query = q).onSuccess { page ->
                if (ep != sessionEpoch || seq != adminUsersSeq) return@onSuccess
                adminUsersLoadMoreJob?.cancel()
                _uiState.update { s ->
                    val merged = if (q == s.adminUsersActiveQuery && s.adminUsers.isNotEmpty()) mergeAdminUsers(s.adminUsers, page.results, page.count) else page.results
                    val sel = s.selectedAdminUser?.let { cur -> merged.firstOrNull { it.id == cur.id } ?: cur }
                    s.copy(adminUsers = merged, adminUsersTotal = page.count, adminUsersHasMore = page.results.size >= 20 && merged.size < page.count, adminUsersActiveQuery = q, adminUsersLoading = false, adminUsersRefreshing = false, adminUsersError = null, selectedAdminUser = sel)
                }
                if (q.isEmpty()) { markFresh("au"); persistAdminUsersCache() }
            }.onFailure { e ->
                if (ep != sessionEpoch || seq != adminUsersSeq) return@onFailure
                val m = e.message ?: "加载用户列表失败"
                _uiState.update { s ->
                    if (s.adminUsers.isEmpty()) s.copy(adminUsersLoading = false, adminUsersRefreshing = false, adminUsersError = m)
                    else s.copy(adminUsersLoading = false, adminUsersRefreshing = false).let { if (silent) it else it.toast(m) }
                }
            }
        }
    }

    fun loadMoreAdminUsers() {
        val st = _uiState.value
        if (st.session.authMode != AuthMode.ADMIN || st.adminUsersLoading || st.adminUsersRefreshing || st.adminUsersLoadingMore || !st.adminUsersHasMore) return
        val ep = sessionEpoch; val seq = adminUsersSeq; val offset = st.adminUsers.size; val q = st.adminUsersActiveQuery
        _uiState.update { it.copy(adminUsersLoadingMore = true) }
        adminUsersLoadMoreJob?.cancel()
        adminUsersLoadMoreJob = viewModelScope.launch {
            repository.fetchAdminUsers(limit = 20, offset = offset, query = q).onSuccess { page ->
                if (ep != sessionEpoch || seq != adminUsersSeq) return@onSuccess
                _uiState.update { s ->
                    val merged = (s.adminUsers + page.results).distinctBy { it.id }
                    val total = if (page.count > 0) page.count else s.adminUsersTotal
                    s.copy(adminUsers = merged, adminUsersTotal = total, adminUsersHasMore = page.results.size >= 20 && merged.size < total, adminUsersLoadingMore = false)
                }
                if (q.isEmpty()) persistAdminUsersCache()
            }.onFailure { e ->
                if (ep != sessionEpoch || seq != adminUsersSeq) return@onFailure
                _uiState.update { it.copy(adminUsersLoadingMore = false).toast(e.message ?: "加载更多用户失败") }
            }
        }
    }

    fun openAdminUserActions(user: AdminUserItemDto) {
        val cached = canonicalKey()?.let { sessionStore.loadAdminUserBoundAddresses(it, user.id) }
        _uiState.update {
            it.copy(
                selectedAdminUser = user,
                selectedUserAddresses = cached ?: emptyList(),
                selectedUserAddressesLoading = cached == null,
                selectedUserAddressesError = null
            )
        }
        refreshAdminUserBoundAddresses(user.id, silent = cached != null)
    }

    fun closeAdminUserActions() {
        adminUserAddrsJob?.cancel(); adminUserAddrsSeq++
        _uiState.update { it.copy(selectedAdminUser = null, selectedUserAddresses = emptyList(), selectedUserAddressesLoading = false, selectedUserAddressesError = null) }
    }

    fun refreshAdminUserBoundAddresses(userId: Long, silent: Boolean = false) {
        if (_uiState.value.session.authMode != AuthMode.ADMIN) return
        val ep = sessionEpoch; val seq = ++adminUserAddrsSeq
        adminUserAddrsJob?.cancel()
        if (!silent) _uiState.update { it.copy(selectedUserAddressesLoading = true, selectedUserAddressesError = null) }
        adminUserAddrsJob = viewModelScope.launch {
            repository.fetchAdminUserBoundAddresses(userId).onSuccess { list ->
                if (ep != sessionEpoch || seq != adminUserAddrsSeq || _uiState.value.selectedAdminUser?.id != userId) return@onSuccess
                _uiState.update { it.copy(selectedUserAddresses = list, selectedUserAddressesLoading = false, selectedUserAddressesError = null) }
                canonicalKey()?.let { a -> JmSettingsStore.io.execute { if (ep == sessionEpoch) sessionStore.saveAdminUserBoundAddresses(a, userId, list) } }
            }.onFailure { e ->
                if (ep != sessionEpoch || seq != adminUserAddrsSeq || _uiState.value.selectedAdminUser?.id != userId) return@onFailure
                _uiState.update { st ->
                    if (silent && st.selectedUserAddresses.isNotEmpty()) st.copy(selectedUserAddressesLoading = false)
                    else st.copy(selectedUserAddressesLoading = false, selectedUserAddressesError = e.message ?: "加载已绑定地址失败")
                }
            }
        }
    }

    fun createAdminUser(email: String, password: String, onError: (String) -> Unit, onDone: () -> Unit) {
        val st = _uiState.value
        if (st.session.authMode != AuthMode.ADMIN || st.adminUsersSubmitting) return
        val em = email.trim()
        if (em.isEmpty() || !em.contains('@') || password.isEmpty()) { onError("请输入有效的用户邮箱与密码"); return }
        val ep = sessionEpoch
        _uiState.update { it.copy(adminUsersSubmitting = true) }
        viewModelScope.launch {
            repository.createAdminUser(em, password).onSuccess {
                if (ep != sessionEpoch) return@onSuccess
                _uiState.update { it.copy(adminUsersSubmitting = false).toast("已创建用户 $em") }
                onDone()
                refreshAdminUsers(isRefresh = true, silent = true)
                refreshAdminStatistics()
            }.onFailure { e ->
                if (ep != sessionEpoch) return@onFailure
                val msg = e.message ?: "创建用户失败"
                _uiState.update { it.copy(adminUsersSubmitting = false) }
                onError(msg)
            }
        }
    }

    fun resetAdminUserPassword(userId: Long, password: String, onError: (String) -> Unit, onDone: () -> Unit) {
        val st = _uiState.value
        if (st.session.authMode != AuthMode.ADMIN || st.adminUsersSubmitting) return
        if (password.isEmpty()) { onError("请输入新密码"); return }
        val ep = sessionEpoch
        _uiState.update { it.copy(adminUsersSubmitting = true) }
        viewModelScope.launch {
            repository.resetAdminUserPassword(userId, password).onSuccess {
                if (ep != sessionEpoch) return@onSuccess
                _uiState.update { it.copy(adminUsersSubmitting = false).toast("已重置用户密码") }
                onDone()
            }.onFailure { e ->
                if (ep != sessionEpoch) return@onFailure
                val msg = e.message ?: "重置密码失败"
                _uiState.update { it.copy(adminUsersSubmitting = false) }
                onError(msg)
            }
        }
    }

    fun bindAdminUserAddress(userId: Long, address: String, onError: (String) -> Unit, onDone: () -> Unit) {
        val st = _uiState.value
        if (st.session.authMode != AuthMode.ADMIN || st.adminUsersSubmitting) return
        val addr = address.trim()
        if (addr.isEmpty() || !addr.contains('@')) { onError("请输入完整的邮箱地址"); return }
        val ep = sessionEpoch
        _uiState.update { it.copy(adminUsersSubmitting = true) }
        viewModelScope.launch {
            repository.bindAdminUserAddress(userId, addr).onSuccess {
                if (ep != sessionEpoch) return@onSuccess
                _uiState.update { it.copy(adminUsersSubmitting = false).toast("已绑定地址 $addr") }
                onDone()
                refreshAdminUserBoundAddresses(userId)
                refreshAdminUsers(isRefresh = true, silent = true)
            }.onFailure { e ->
                if (ep != sessionEpoch) return@onFailure
                val msg = e.message ?: "绑定地址失败"
                _uiState.update { it.copy(adminUsersSubmitting = false) }
                onError(msg)
            }
        }
    }

    fun deleteAdminUser(userId: Long) {
        val st = _uiState.value
        if (st.session.authMode != AuthMode.ADMIN || st.adminUsersSubmitting) return
        val ep = sessionEpoch
        _uiState.update { it.copy(adminUsersSubmitting = true) }
        viewModelScope.launch {
            repository.deleteAdminUser(userId).onSuccess {
                if (ep != sessionEpoch) return@onSuccess
                _uiState.update { s ->
                    val kept = s.adminUsers.filterNot { it.id == userId }
                    s.copy(
                        adminUsers = kept,
                        adminUsersTotal = (s.adminUsersTotal - 1).coerceAtLeast(kept.size),
                        adminUsersSubmitting = false,
                        selectedAdminUser = if (s.selectedAdminUser?.id == userId) null else s.selectedAdminUser,
                        selectedUserAddresses = if (s.selectedAdminUser?.id == userId) emptyList() else s.selectedUserAddresses
                    ).toast("已删除用户")
                }
                canonicalKey()?.let { a -> JmSettingsStore.io.execute { if (ep == sessionEpoch) sessionStore.removeAdminUserBoundAddresses(a, userId) } }
                if (_uiState.value.adminUsersActiveQuery.isEmpty()) persistAdminUsersCache()
                else canonicalKey()?.let { a -> JmSettingsStore.io.execute { if (ep == sessionEpoch) sessionStore.loadAdminUsersCache(a)?.let { c -> val k = c.items.filterNot { it.id == userId }; if (k.size != c.items.size) sessionStore.saveAdminUsersCache(a, c.copy(items = k, total = (c.total - 1).coerceAtLeast(k.size))) } } }
                refreshAdminStatistics()
            }.onFailure { e ->
                if (ep != sessionEpoch) return@onFailure
                _uiState.update { it.copy(adminUsersSubmitting = false).toast(e.message ?: "删除用户失败") }
            }
        }
    }

    fun saveAdminAccountSettings(form: AdminAccountSettingsForm) {
        val st = _uiState.value; val raw = st.accountSettings.rawJson ?: return
        if (st.session.authMode != AuthMode.ADMIN || st.accountSettings.saving) return
        accountSettingsJob?.cancel(); accountSettingsJob = null; accountSettingsSeq++
        accountSaveJob = saveSlot("账号设置", { it.accountSettings }, { s, v -> s.copy(accountSettings = v) }, { repository.saveAdminAccountSettings(raw, form) }) { refreshAdminAccountSettings(postSave = true) }
    }
    private fun JmailUiState.toast(m: String) = copy(snackbarMessage = m, snackbarActionLabel = null, snackbarSeq = snackbarSeq + 1L)
    private fun <T> fetchSlot(
        lbl: String, postSave: Boolean, cur: () -> Boolean,
        get: (JmailUiState) -> AdminSettingsSlot<T>, set: (JmailUiState, AdminSettingsSlot<T>) -> JmailUiState,
        call: suspend () -> Result<Pair<T, String>>
    ): Job {
        val ep = sessionEpoch; val full = !get(_uiState.value).loaded
        _uiState.update { s -> set(s, get(s).copy(loading = full, refreshing = !full, error = null)) }
        return viewModelScope.launch {
            call().onSuccess { (f, raw) ->
                if (ep != sessionEpoch || !cur()) return@onSuccess
                _uiState.update { s -> val c = get(s); set(s, c.copy(form = f, rawJson = raw, revision = c.revision + 1L, loading = false, refreshing = false, error = null)) }
            }.onFailure { e ->
                if (ep != sessionEpoch || !cur()) return@onFailure
                val b = e.message ?: "获取${lbl}失败"; val m = if (postSave) "已保存${lbl}，但重拉失败：$b" else b
                _uiState.update { s -> val c = get(s); val n = set(s, c.copy(loading = false, refreshing = false, error = if (c.loaded) null else b)); if (c.loaded) n.toast(m) else n }
            }
        }
    }
    private fun <T> saveSlot(
        lbl: String, get: (JmailUiState) -> AdminSettingsSlot<T>, set: (JmailUiState, AdminSettingsSlot<T>) -> JmailUiState,
        call: suspend () -> Result<Unit>, onSaved: () -> Unit
    ): Job {
        val ep = sessionEpoch
        _uiState.update { s -> set(s, get(s).copy(saving = true, loading = false, refreshing = false)) }
        return viewModelScope.launch {
            call().onSuccess {
                if (ep != sessionEpoch) return@onSuccess
                _uiState.update { s -> set(s, get(s).copy(saving = false)).toast("已保存$lbl") }; onSaved()
            }.onFailure { e ->
                if (ep != sessionEpoch) return@onFailure
                _uiState.update { s -> set(s, get(s).copy(saving = false)).toast(e.message ?: "保存${lbl}失败") }
            }
        }
    }

    private fun persistSenderBalances(list: List<AddressSenderDto>) {
        val a = canonicalKey() ?: return; val ep = sessionEpoch
        JmSettingsStore.io.execute { if (ep == sessionEpoch) sessionStore.saveSenderBalances(a, list) }
    }

    fun refreshSenderBalances(isRefresh: Boolean = false, silent: Boolean = false) {
        if (_uiState.value.session.authMode != AuthMode.ADMIN) return
        val epoch = sessionEpoch
        val seq = ++senderBalancesRequestSeq
        senderBalancesJob?.cancel()
        val showFullLoading = !isRefresh && _uiState.value.senderBalances.isEmpty()
        _uiState.update {
            it.copy(
                senderBalancesLoading = showFullLoading,
                senderBalancesRefreshing = !showFullLoading && !silent,
                senderBalancesError = null
            )
        }
        senderBalancesJob = viewModelScope.launch {
            repository.fetchAllAddressSenders()
                .onSuccess { list ->
                    if (epoch != sessionEpoch || seq != senderBalancesRequestSeq) return@onSuccess
                    senderBalancesLoaded = true
                    _uiState.update {
                        it.copy(
                            senderBalances = list,
                            senderBalancesLoading = false,
                            senderBalancesRefreshing = false,
                            senderBalancesError = null
                        )
                    }
                    persistSenderBalances(list)
                }
                .onFailure { err ->
                    if (epoch != sessionEpoch || seq != senderBalancesRequestSeq) return@onFailure
                    val msg = err.message ?: "加载发信余额列表失败"
                    _uiState.update { st ->
                        if (st.senderBalances.isEmpty()) {
                            st.copy(
                                senderBalancesLoading = false,
                                senderBalancesRefreshing = false,
                                senderBalancesError = msg
                            )
                        } else if (silent) {
                            st.copy(senderBalancesLoading = false, senderBalancesRefreshing = false)
                        } else {
                            st.copy(
                                senderBalancesLoading = false,
                                senderBalancesRefreshing = false,
                                snackbarMessage = msg,
                                snackbarActionLabel = null,
                                snackbarSeq = st.snackbarSeq + 1
                            )
                        }
                    }
                }
        }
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
        val prev = _uiState.value
        val nextFolder = if (tab == MainTab.ALL_MAILS) DrawerFolder.ALL_MAIL else prev.drawerFolder
        val fetchAll = tab == MainTab.ALL_MAILS
        if (prev.activeMailboxFilter != null || fetchAll) cancelMailRequests()
        if (prev.drawerFolder == DrawerFolder.TRASH || prev.drawerFolder == DrawerFolder.SPAM) cancelStateFolderRequests()
        _uiState.update {
            it.withMailboxBucket(null, mailboxCache[ALL_MAILBOX_KEY], fetchAll && nextFolder != DrawerFolder.UNKNOWN_MAILS).copy(
                currentTab = tab,
                drawerFolder = nextFolder,
                selectedMailIds = emptySet(),
                selectedSentMail = null
            )
        }
        if (tab == MainTab.MAILBOXES && (_uiState.value.addresses.isEmpty() || !isFresh("addr"))) {
            refreshAddresses()
        } else if (fetchAll) {
            refreshMails()
        }
    }

    fun selectDrawerFolder(folder: DrawerFolder, refresh: Boolean = true) {
        val cached = mailboxCache[ALL_MAILBOX_KEY]
        val af = isFresh("m:$ALL_MAILBOX_KEY"); val stMs = folderMailState(folder); val stKey = stMs?.let { bucketKey(it, null) }; val sf = stKey != null && isFresh("sf:$stKey")
        val fetchAll = refresh && !af && (folder == DrawerFolder.ALL_MAIL || (folder == DrawerFolder.STARRED && cached == null))
        val sc = stKey?.let { mailboxCache[it] }
        cancelMailRequests()
        cancelStateFolderRequests()
        _uiState.update { st ->
            val base = st.withMailboxBucket(null, cached, fetchAll).copy(
                currentTab = MainTab.ALL_MAILS,
                drawerFolder = folder,
                selectedMailIds = emptySet(),
                selectedMail = null,
                selectedSentMail = null
            )
            if (stMs != null) base.withStateFolderBucket(folder, null, sc, loadingIfUncached = refresh && !sf) else base
        }
        if (!refresh) return
        when (folder) {
            DrawerFolder.ALL_MAIL -> if (!af) refreshMails()
            DrawerFolder.STARRED -> if (cached == null && !af) refreshMails()
            DrawerFolder.SENT -> if (!isFresh("sb")) refreshSendbox()
            DrawerFolder.TRASH, DrawerFolder.SPAM -> if (!sf) refreshStateFolder(folder)
            DrawerFolder.UNKNOWN_MAILS -> if (!isFresh("unk")) refreshUnknownMails()
        }
    }

    fun returnToAllMail() {
        val cached = mailboxCache[ALL_MAILBOX_KEY]
        cancelStateFolderRequests()
        _uiState.update { st ->
            val b = if (st.activeMailboxFilter != null || st.mailsOwnerKey != ALL_MAILBOX_KEY) st.withMailboxBucket(null, cached, false) else st
            b.copy(currentTab = MainTab.ALL_MAILS, drawerFolder = DrawerFolder.ALL_MAIL, selectedMailIds = emptySet(), selectedMail = null, selectedSentMail = null)
        }
    }

    fun selectMailboxFilterFromChip(address: String?) {
        if (_uiState.value.session.authMode != AuthMode.ADMIN) return
        val target = address?.trim()?.takeIf { it.isNotBlank() }
        val cur = _uiState.value.drawerFolder
        val stMs = folderMailState(cur)
        if (stMs != null) {
            cancelStateFolderRequests()
            val sc = mailboxCache[bucketKey(stMs, target)]
            _uiState.update { it.withStateFolderBucket(cur, target, sc, loadingIfUncached = true).copy(selectedMailIds = emptySet()) }
            refreshStateFolder(cur)
            return
        }
        cancelMailRequests()
        _uiState.update {
            it.withMailboxBucket(target, mailboxCache[mailboxKeyOf(target)], loadingIfUncached = true).copy(
                currentTab = MainTab.ALL_MAILS,
                drawerFolder = cur,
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
        if (_uiState.value.drawerFolder == DrawerFolder.UNKNOWN_MAILS) schedulePendingDelete(setOf(mail.id))
        else moveMailToTrash(mail)
    }

    fun batchDeleteSelected() {
        val ids = _uiState.value.selectedMailIds
        if (ids.isEmpty()) return
        if (_uiState.value.drawerFolder == DrawerFolder.UNKNOWN_MAILS) schedulePendingDelete(ids)
        else moveMailsToState(ids, MAIL_STATE_TRASH, MAIL_STATE_NORMAL, if (ids.size == 1) "已移入垃圾箱" else "已将 ${ids.size} 封邮件移入垃圾箱")
    }

    fun moveMailToTrash(mail: ParsedMail) =
        moveMailsToState(setOf(mail.id), MAIL_STATE_TRASH, MAIL_STATE_NORMAL, "已移入垃圾箱")

    fun moveMailToSpam(mail: ParsedMail) =
        moveMailsToState(setOf(mail.id), MAIL_STATE_SPAM, if (_uiState.value.drawerFolder == DrawerFolder.TRASH) MAIL_STATE_TRASH else MAIL_STATE_NORMAL, "已移入垃圾邮件")

    fun batchMoveSelectedToSpam() {
        val ids = _uiState.value.selectedMailIds
        if (ids.isEmpty()) return
        val from = if (_uiState.value.drawerFolder == DrawerFolder.TRASH) MAIL_STATE_TRASH else MAIL_STATE_NORMAL
        moveMailsToState(ids, MAIL_STATE_SPAM, from, if (ids.size == 1) "已移入垃圾邮件" else "已将 ${ids.size} 封邮件移入垃圾邮件")
    }

    fun restoreMail(mail: ParsedMail) {
        val isSpam = _uiState.value.drawerFolder == DrawerFolder.SPAM
        moveMailsToState(setOf(mail.id), MAIL_STATE_NORMAL, if (isSpam) MAIL_STATE_SPAM else MAIL_STATE_TRASH, if (isSpam) "已移回正常邮件" else "已还原邮件")
    }

    fun batchRestoreSelected() {
        val ids = _uiState.value.selectedMailIds
        if (ids.isEmpty()) return
        val isSpam = _uiState.value.drawerFolder == DrawerFolder.SPAM
        moveMailsToState(ids, MAIL_STATE_NORMAL, if (isSpam) MAIL_STATE_SPAM else MAIL_STATE_TRASH, if (isSpam) "已将 ${ids.size} 封移回正常邮件" else "已还原 ${ids.size} 封邮件")
    }

  private fun mAddr(m: ParsedMail, fb: String?) = mailboxKeyOf(m.recipientAddress.ifBlank { fb.orEmpty() })
  private fun inBkt(m: ParsedMail, bk: String, fb: String?) = bk == ALL_MAILBOX_KEY || mAddr(m, fb) == bk
  private fun insIdx(b: List<ParsedMail>, e: List<IdxMail>, ts: Int): Pair<List<ParsedMail>, Int> {
    val r = b.toMutableList(); val s = b.mapTo(HashSet()) { it.id }; var n = 0
    e.sortedBy { it.i }.forEach { if (s.add(it.m.id)) { r.add(it.i.coerceIn(0, r.size), it.m.copy(mailState = ts)); n++ } }
    return r to n
  }
  private fun insDesc(b: List<ParsedMail>, its: Collection<ParsedMail>, more: Boolean, ts: Int): Pair<List<ParsedMail>, Int> {
    val lo = b.minOfOrNull { it.id }; val r = b.toMutableList(); val s = b.mapTo(HashSet()) { it.id }; var d = 0
    its.sortedByDescending { it.id }.forEach { m -> if (s.add(m.id)) { d++; if (!more || lo == null || m.id >= lo) r.add(r.indexOfFirst { it.id < m.id }.let { if (it < 0) r.size else it }, m.copy(mailState = ts)) } }
    return r to d
  }
  private fun insBkt(b: List<ParsedMail>, more: Boolean, ts: Int, ids: Set<Long>, its: List<ParsedMail>, bk: String, sp: BSnap?, gen: Long, fb: String?) =
    if (sp != null && sp.g == gen) insIdx(b, sp.e.filter { it.m.id in ids }, ts)
    else insDesc(b, its.filter { inBkt(it, bk, fb) }, more, ts)
  private fun snapState(st: JmailUiState, ids: Set<Long>, src: Int, dst: Int): UndoMailStateAction {
    val ms = LinkedHashMap<Long, ParsedMail>(); val sn = LinkedHashMap<String, BSnap>()
    fun pk(l: List<ParsedMail>) = l.mapIndexedNotNull { i, m -> if (m.id in ids) IdxMail(i, m).also { ms.putIfAbsent(m.id, m) } else null }
    mailboxCache.forEach { (k, e) -> if (bucketState(k) == src) pk(e.mails).takeIf { it.isNotEmpty() }?.let { sn[k] = BSnap(e.gen, it) } }
    val curKey = bucketKey(src, st.activeMailboxFilter)
    if (curKey !in sn) {
      val fallback = when (src) { MAIL_STATE_TRASH -> st.trashState.mails; MAIL_STATE_SPAM -> st.spamState.mails; else -> st.mails }
      pk(fallback).takeIf { it.isNotEmpty() }?.let { sn[curKey] = BSnap(-1L, it) }
    }
    st.selectedMail?.takeIf { it.id in ids }?.let { ms.putIfAbsent(it.id, it) }
    return UndoMailStateAction(ids, src, dst, sn, ms, st.activeMailboxFilter)
  }
  private fun applyLocalMove(ids: Set<Long>, ts: Int, ss: Int, a: UndoMailStateAction, msg: String?, al: String?) {
    if (ids.isEmpty()) return
    val its = ids.mapNotNull(a.mails::get); val cs = _uiState.value
    val clrM = ts == MAIL_STATE_NORMAL && (cs.mailsOwnerKey in mailboxCache || !cs.mailsLoading)
    if (clrM) cancelMailRequests()
    for (k in mailboxCache.keys.toList()) {
      val e = mailboxCache[k] ?: continue; val ks = bucketState(k); val ak = bucketAddrKey(k)
      if (ks == ts) {
        val (nl, d) = insBkt(e.mails, e.hasMore, ts, ids, its, ak, a.snaps[k], e.gen, a.fbAddr)
        if (d > 0) mailboxCache[k] = e.copy(mails = nl, total = e.total + d)
      } else if (ks == ss) {
        val kp = e.mails.filterNot { it.id in ids }
        val dp = maxOf(e.mails.size - kp.size, its.count { inBkt(it, ak, a.fbAddr) })
        if (kp.size != e.mails.size || dp > 0) mailboxCache[k] = e.copy(mails = kp, total = (e.total - dp).coerceAtLeast(kp.size))
      }
    }
    if (ss == MAIL_STATE_NORMAL) dismissNotifs(ids)
    val inT = cs.drawerFolder == DrawerFolder.TRASH && (ts == MAIL_STATE_TRASH || ss == MAIL_STATE_TRASH) && (bucketKey(MAIL_STATE_TRASH, cs.activeMailboxFilter) in mailboxCache || cs.trashState.loaded)
    val inS = cs.drawerFolder == DrawerFolder.SPAM && (ts == MAIL_STATE_SPAM || ss == MAIL_STATE_SPAM) && (bucketKey(MAIL_STATE_SPAM, cs.activeMailboxFilter) in mailboxCache || cs.spamState.loaded)
    if (inT || inS) cancelStateFolderRequests()
    fun mf(f: MailFolderState, ms: Int, on: Boolean): MailFolderState {
      val bKey = bucketKey(ms, f.ownerKey); val c = mailboxCache[bKey]
      return when {
        c != null && (ts == ms || ss == ms) -> f.copy(mails = c.mails, total = c.total, hasMore = c.hasMore, loaded = true, loading = if (on) false else f.loading, refreshing = if (on) false else f.refreshing, loadingMore = if (on) false else f.loadingMore)
        ss == ms -> f.removeIds(ids).let { if (on) it.copy(loading = false, refreshing = false, loadingMore = false) else it }
        ts == ms && on && f.loaded -> insBkt(f.mails, f.hasMore, ts, ids, its, f.ownerKey, a.snaps[bKey], -1L, a.fbAddr).let { (nl, d) -> f.copy(mails = nl, total = f.total + d, loading = false, refreshing = false, loadingMore = false) }
        else -> f
      }
    }
    val sg = (if (ts == MAIL_STATE_NORMAL) 1 else 0) - (if (ss == MAIL_STATE_NORMAL) 1 else 0)
    val ac = if (sg != 0) its.map { mAddr(it, a.fbAddr) }.filter(String::isNotEmpty).groupingBy { it }.eachCount() else emptyMap()
    fun dOf(x: Int) = ((if (ts == x) 1 else 0) - (if (ss == x) 1 else 0)) * ids.size
    _uiState.update { st ->
      val c = mailboxCache[st.mailsOwnerKey]
      val (nm, nt, nh) = when {
        c != null && (ts == MAIL_STATE_NORMAL || ss == MAIL_STATE_NORMAL) -> Triple(c.mails, c.total, c.hasMore)
        clrM -> insBkt(st.mails, st.mailsHasMore, ts, ids, its, st.mailsOwnerKey, a.snaps[st.mailsOwnerKey], -1L, a.fbAddr).let { (nl, d) -> Triple(nl, st.mailsTotal + d, st.mailsHasMore) }
        ss == MAIL_STATE_NORMAL -> st.mails.filterNot { it.id in ids }.let { rm -> Triple(rm, (st.mailsTotal - (st.mails.size - rm.size)).coerceAtLeast(rm.size), st.mailsHasMore) }
        else -> Triple(st.mails, st.mailsTotal, st.mailsHasMore)
      }
      st.copy(
        mails = nm, mailsTotal = nt, mailsHasMore = nh,
        mailsLoading = !clrM && st.mailsLoading, mailsRefreshing = !clrM && st.mailsRefreshing, mailsLoadingMore = !clrM && st.mailsLoadingMore,
        allMailState = mf(st.allMailState, MAIL_STATE_NORMAL, false),
        trashState = mf(st.trashState, MAIL_STATE_TRASH, inT),
        spamState = mf(st.spamState, MAIL_STATE_SPAM, inS),
        allMailBadgeCount = (st.allMailBadgeCount + dOf(MAIL_STATE_NORMAL)).coerceAtLeast(0), trashBadgeCount = (st.trashBadgeCount + dOf(MAIL_STATE_TRASH)).coerceAtLeast(0), spamBadgeCount = (st.spamBadgeCount + dOf(MAIL_STATE_SPAM)).coerceAtLeast(0),
        addresses = if (ac.isEmpty()) st.addresses else st.addresses.map { x -> (ac[mailboxKeyOf(x.name)] ?: 0).let { d -> if (d > 0) x.copy(mailCount = (x.mailCount + sg * d).coerceAtLeast(0)) else x } },
        selectedMailIds = st.selectedMailIds - ids, selectedMail = if (st.selectedMail?.id in ids) null else st.selectedMail,
        snackbarMessage = msg ?: st.snackbarMessage, snackbarActionLabel = if (msg != null) al else st.snackbarActionLabel,
        snackbarSeq = if (msg != null) st.snackbarSeq + 1 else st.snackbarSeq
      )
    }
    syncSnapshotsSoon()
  }
  private fun flushPendingTrash(cancelTimer: Boolean = true) {
    val act = pendingTrashAction ?: return
    val sq = pendingTrashSeqs
    pendingTrashAction = null; pendingTrashSeqs = emptyMap()
    if (cancelTimer) pendingTrashJob?.cancel()
    pendingTrashJob = null
    val keepUndo = if (!cancelTimer) act else null
    if (keepUndo != null) lastUndoStateAction = keepUndo
    commitStateMove(act, sq, sessionEpoch, act.fromState, act.revertState, "移入垃圾箱", allowUndo = false, opt = true, ur = keepUndo, successMsg = "")
  }
  private fun commitStateMove(sn: UndoMailStateAction, sq: Map<Long, Long>, ep: Long, targetState: Int, revertState: Int, failLabel: String, allowUndo: Boolean, opt: Boolean, ur: UndoMailStateAction?, successMsg: String) {
    val ids = sn.ids
    activeOps++
    viewModelScope.launch {
      try {
        val ok = mutableSetOf<Long>(); var err: String? = null
        ids.forEach { id -> repository.updateMailState(id, targetState).onSuccess { ok.add(id) }.onFailure { err = it.message } }
        if (ep != sessionEpoch) return@launch
        val bad = ids - ok
        if (opt && bad.isNotEmpty()) {
          if (ur != null && lastUndoStateAction === ur) lastUndoStateAction = if (ok.isEmpty()) null else ur.copy(ids = ok.toSet())
          val mine = bad.filter { mailOp[it] == sq[it] }.toSet()
          val em = err ?: "${failLabel}失败"
          val tip = if (bad.size == ids.size) em else "${failLabel}部分失败（${bad.size} 封）：$em"
          if (mine.isNotEmpty()) applyLocalMove(mine, revertState, targetState, sn, tip, null)
          else _uiState.update { it.copy(snackbarMessage = tip, snackbarActionLabel = null, snackbarSeq = it.snackbarSeq + 1) }
        } else if (!opt) {
          if (ok.isEmpty()) { _uiState.update { it.copy(snackbarMessage = err ?: "更新邮件状态失败", snackbarActionLabel = null, snackbarSeq = it.snackbarSeq + 1) }; return@launch }
          val os = ok.toSet(); lastUndoStateAction = if (allowUndo) sn.copy(ids = os) else null
          applyLocalMove(os, targetState, revertState, sn, if (bad.isEmpty()) successMsg else "$successMsg（另有 ${bad.size} 封失败）", if (allowUndo) "撤销" else null)
        }
      } finally { if (ep == sessionEpoch && --activeOps == 0) { refreshFolderCounts(true); if (_uiState.value.session.authMode == AuthMode.ADMIN) refreshAdminStatistics() } }
    }
  }
  private fun moveMailsToState(ids: Set<Long>, targetState: Int, revertState: Int, successMsg: String, allowUndo: Boolean = true, opt: Boolean = targetState == MAIL_STATE_NORMAL, preset: UndoMailStateAction? = null) {
    if (ids.isEmpty()) return
    flushPendingTrash()
    val ep = sessionEpoch; val sn = preset ?: snapState(_uiState.value, ids, revertState, targetState)
    val sq = ids.associateWith { id -> val v = ++opSeq; mailOp[id] = v; v }
    if (allowUndo && targetState == MAIL_STATE_TRASH) {
      lastUndoStateAction = null; pendingTrashAction = sn; pendingTrashSeqs = sq
      applyLocalMove(ids, targetState, revertState, sn, successMsg, "撤销")
      pendingTrashJob = viewModelScope.launch { delay(10500L); if (ep == sessionEpoch && pendingTrashAction === sn) flushPendingTrash(false) }
      return
    }
    val ur = if (allowUndo) sn else null
    if (opt) { lastUndoStateAction = ur; applyLocalMove(ids, targetState, revertState, sn, successMsg, if (allowUndo) "撤销" else null) }
    commitStateMove(sn, sq, ep, targetState, revertState, if (allowUndo) "还原" else "撤销", allowUndo, opt, ur, successMsg)
  }

    private fun schedulePendingDelete(ids: Set<Long>) {
        if (ids.isEmpty()) return
        flushPendingTrash()
        pendingDeleteJob?.cancel()
        val combined = _uiState.value.pendingDeleteIds + ids
        _uiState.update {
            it.copy(
                selectedMailIds = it.selectedMailIds - ids,
                pendingDeleteIds = combined,
                snackbarMessage = "已删除 ${combined.size} 封邮件",
                snackbarActionLabel = "撤销",
                snackbarSeq = it.snackbarSeq + 1
            )
        }
        pendingDeleteJob = viewModelScope.launch {
            delay(4200L)
            commitPendingDeletes()
        }
    }

    fun undoPendingDelete() {
        if (cloudDeleteCtrl.undo()) return
        if (_uiState.value.pendingDeleteIds.isNotEmpty()) {
            pendingDeleteJob?.cancel()
            pendingDeleteJob = null
            _uiState.update { it.copy(pendingDeleteIds = emptySet(), snackbarMessage = "已撤销删除", snackbarActionLabel = null, snackbarSeq = it.snackbarSeq + 1) }
            return
        }
        pendingTrashAction?.let { pt ->
            pendingTrashAction = null; pendingTrashSeqs = emptyMap()
            pendingTrashJob?.cancel(); pendingTrashJob = null
            pt.ids.forEach { mailOp[it] = ++opSeq }
            applyLocalMove(pt.ids, pt.revertState, pt.fromState, pt, "已撤销", null)
            return
        }
        val act = lastUndoStateAction ?: return
        lastUndoStateAction = null
        moveMailsToState(act.ids, act.revertState, act.fromState, "已撤销", allowUndo = false, opt = true, preset = act)
    }

    fun permanentlyDeleteMail(mail: ParsedMail) = permanentlyDeleteIds(setOf(mail.id), "已彻底删除邮件")

    fun permanentlyDeleteSelected() {
        val ids = _uiState.value.selectedMailIds
        if (ids.isEmpty()) return
        permanentlyDeleteIds(ids, if (ids.size == 1) "已彻底删除邮件" else "已彻底删除 ${ids.size} 封邮件")
    }

    fun emptyTrash() {
        val st = _uiState.value
        if (st.emptyingTrash || st.trashState.loading || st.trashState.ownerKey != mailboxKeyOf(st.activeMailboxFilter)) return
        val ids = st.trashState.mails.map { it.id }.toSet()
        if (ids.isEmpty()) return
        permanentlyDeleteIds(ids, "已彻底删除 ${ids.size} 封垃圾箱邮件", isEmptyTrash = true)
    }

    private fun permanentlyDeleteIds(ids: Set<Long>, successMsg: String, isEmptyTrash: Boolean = false, failMsg: String = "彻底删除失败") {
        val targets = ids.filter(deletingIds::add).toSet()
        if (targets.isEmpty()) return
        pendingTrashAction?.let { pt ->
            val rem = pt.ids - targets
            if (rem.isEmpty()) { pendingTrashAction = null; pendingTrashSeqs = emptyMap(); pendingTrashJob?.cancel(); pendingTrashJob = null }
            else if (rem.size != pt.ids.size) { pendingTrashAction = pt.copy(ids = rem); pendingTrashSeqs = pendingTrashSeqs - targets }
        }
        targets.forEach { mailOp[it] = ++opSeq }
        val epoch = sessionEpoch
        viewModelScope.launch {
            try {
                if (isEmptyTrash) _uiState.update { it.copy(emptyingTrash = true) }
                val deleted = mutableSetOf<Long>()
                var lastErr: String? = null
                targets.forEach { id -> repository.deleteMail(id).onSuccess { deleted.add(id) }.onFailure { lastErr = it.message } }
                if (epoch != sessionEpoch) return@launch
                if (deleted.isNotEmpty()) {
                    removeMailsFromCache(deleted); dismissNotifs(deleted)
                    val newStarred = _uiState.value.starredIds - deleted
                    repository.saveStarredIds(newStarred)
                    _uiState.update { st ->
                        st.withoutDeletedMails(deleted, newStarred).copy(
                            selectedMailIds = st.selectedMailIds - deleted,
                            selectedMail = if (st.selectedMail?.id in deleted) null else st.selectedMail
                        )
                    }
                }
                val failed = targets.size - deleted.size
                val msg = when {
                    deleted.isEmpty() -> lastErr ?: if (isEmptyTrash) "清空垃圾箱失败" else failMsg
                    failed == 0 -> successMsg
                    else -> "已彻底删除 ${deleted.size} 封，$failed 封失败"
                }
                _uiState.update { it.copy(emptyingTrash = if (isEmptyTrash) false else it.emptyingTrash, snackbarMessage = msg, snackbarActionLabel = null, snackbarSeq = it.snackbarSeq + 1) }
                if (isEmptyTrash && _uiState.value.drawerFolder == DrawerFolder.TRASH) refreshStateFolder(DrawerFolder.TRASH)
                else if (deleted.isNotEmpty() && (_uiState.value.drawerFolder == DrawerFolder.TRASH || _uiState.value.drawerFolder == DrawerFolder.SPAM)) cancelStateFolderRequests()
                refreshFolderCounts(true)
                if (_uiState.value.session.authMode == AuthMode.ADMIN) refreshAdminStatistics()
            } finally { if (epoch == sessionEpoch) deletingIds.removeAll(targets) }
        }
    }

    private suspend fun commitPendingDeletes() {
        val ep = sessionEpoch
        val ids = _uiState.value.pendingDeleteIds
        if (ids.isEmpty()) return
        val deletedIds = mutableSetOf<Long>()
        var failed = 0
        for (id in ids) {
            if (ep != sessionEpoch) return
            repository.deleteMail(id).onSuccess { deletedIds.add(id) }.onFailure { failed++ }
        }
        if (ep != sessionEpoch) return
        val newStarred = _uiState.value.starredIds - deletedIds
        if (deletedIds.isNotEmpty()) { removeMailsFromCache(deletedIds); dismissNotifs(deletedIds); repository.saveStarredIds(newStarred) }
        _uiState.update { st ->
            st.withoutDeletedMails(deletedIds, newStarred).copy(
                pendingDeleteIds = st.pendingDeleteIds - ids,
                snackbarMessage = if (failed > 0) "部分删除失败（$failed 封），已恢复" else null,
                snackbarActionLabel = null,
                snackbarSeq = if (failed > 0) st.snackbarSeq + 1 else st.snackbarSeq
            )
        }
    }

    fun batchMarkReadSelected(markUnread: Boolean) {
        val ids = _uiState.value.selectedMailIds
        if (ids.isEmpty()) return
        if (_uiState.value.openSettings?.enableMailReadStatus != true) {
            _uiState.update {
                it.copy(
                    selectedMailIds = emptySet(),
                    snackbarMessage = "后端未开启服务端已读状态同步",
                    snackbarActionLabel = null
                )
            }
            return
        }
        viewModelScope.launch {
            var failed = 0
            val updatedIds = mutableSetOf<Long>()
            ids.forEach { id ->
                repository.updateMailReadStatus(id, markUnread).onSuccess { updatedIds.add(id) }.onFailure { failed++ }
            }
            if (updatedIds.isNotEmpty()) { mapCachedMails { if (it.id in updatedIds) it.copy(isUnread = markUnread) else it }; if (!markUnread) dismissNotifs(updatedIds) }
            _uiState.update { st ->
                st.mapMail { if (it.id in updatedIds) it.copy(isUnread = markUnread) else it }.copy(
                    unknownMails = st.unknownMails.map { if (it.id in updatedIds) it.copy(isUnread = markUnread) else it },
                    trashState = st.trashState.mapMails { if (it.id in updatedIds) it.copy(isUnread = markUnread) else it },
                    spamState = st.spamState.mapMails { if (it.id in updatedIds) it.copy(isUnread = markUnread) else it },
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

    fun openMailbox(address: String, refresh: Boolean = true) {
        val target = address.trim().takeIf { it.isNotBlank() } ?: return
        cancelMailRequests()
        cancelStateFolderRequests()
        _uiState.update {
            it.withMailboxBucket(target, mailboxCache[mailboxKeyOf(target)], loadingIfUncached = refresh).copy(
                drawerFolder = DrawerFolder.ALL_MAIL,
                mailSearchQuery = if (refresh) "" else it.mailSearchQuery,
                selectedMailIds = emptySet()
            )
        }
        if (refresh) refreshMails()
    }

    fun closeMailbox() {
        val cur = _uiState.value.drawerFolder
        val stMs = folderMailState(cur)
        if (stMs != null) {
            cancelStateFolderRequests()
            val sc = mailboxCache[bucketKey(stMs, null)]
            _uiState.update { it.withStateFolderBucket(cur, null, sc, loadingIfUncached = true).copy(mailSearchQuery = "", selectedMailIds = emptySet()) }
            refreshStateFolder(cur)
            return
        }
        val fetchAll = _uiState.value.currentTab == MainTab.ALL_MAILS
        cancelMailRequests()
        _uiState.update {
            it.withMailboxBucket(null, mailboxCache[ALL_MAILBOX_KEY], loadingIfUncached = fetchAll).copy(
                mailSearchQuery = "",
                selectedMailIds = emptySet()
            )
        }
        if (fetchAll) refreshMails()
    }

    fun setLayerFilters(q: String = "", f: MailQuickFilter = MailQuickFilter.ALL, bar: Boolean? = null) = _uiState.update { it.copy(mailSearchQuery = q, quickFilter = f, showFilterBar = bar ?: it.showFilterBar, selectedMailIds = emptySet()) }

    fun updateMailSearchQuery(query: String) {
        _uiState.update { it.copy(mailSearchQuery = query) }
    }

    fun updateAddressSearchQuery(query: String) {
        _uiState.update { it.copy(addressSearchQuery = query) }
    }

    fun executeAddressSearch() {
        refreshAddresses()
    }

    fun refreshAdminStatistics(userInitiated: Boolean = false) {
        if (_uiState.value.session.authMode != AuthMode.ADMIN) return
        if (userInitiated && _uiState.value.adminStatisticsLoading) return
        val epoch = sessionEpoch
        adminStatsJob?.cancel()
        if (userInitiated) _uiState.update { it.copy(adminStatisticsLoading = true) }
        adminStatsJob = viewModelScope.launch {
            try {
                val (sr, st) = coroutineScope { val a = async { repository.fetchAdminStatistics() }; val b = async { repository.fetchAdminStorageInfo() }; a.await() to b.await() }
                if (epoch != sessionEpoch) return@launch
                sr.onSuccess { v -> _uiState.update { it.copy(adminStatistics = v) } }.onFailure { e -> if (userInitiated) _uiState.update { it.toast(e.message ?: "刷新统计失败") } }
                st.onSuccess { v -> _uiState.update { it.copy(adminStorage = v) } }
            } finally {
                if (epoch == sessionEpoch && userInitiated) {
                    _uiState.update { it.copy(adminStatisticsLoading = false) }
                }
            }
        }
    }

    fun refreshFolderCounts(force: Boolean = false) {
        if (!force && isFresh("fc")) return
        val epoch = sessionEpoch; folderCountsJob?.cancel()
        folderCountsJob = viewModelScope.launch {
            val (a, t, s, sb) = coroutineScope {
                val da = if (mailboxCache[ALL_MAILBOX_KEY]?.fromDisk != false) async { repository.fetchMails(1, 0).getOrNull()?.second } else null
                val dt = async { repository.fetchMails(1, 0, state = "trash").getOrNull()?.second }
                val ds = async { repository.fetchMails(1, 0, state = "spam").getOrNull()?.second }
                val dsb = async { repository.fetchSendbox(1, 0).getOrNull()?.second }
                listOf(da?.await(), dt.await(), ds.await(), dsb.await())
            }
            if (epoch != sessionEpoch) return@launch
            if (t != null || s != null || sb != null) markFresh("fc")
            val ptN = pendingTrashAction?.ids?.size ?: 0
            _uiState.update { it.copy(allMailBadgeCount = a?.let { v -> (v - ptN).coerceAtLeast(0) } ?: it.allMailBadgeCount, trashBadgeCount = t?.let { v -> v + ptN } ?: it.trashBadgeCount, spamBadgeCount = s ?: it.spamBadgeCount, sendboxBadgeCount = sb ?: it.sendboxBadgeCount) }
        }
    }

    fun refreshStateFolder(folder: DrawerFolder, isPullRefresh: Boolean = false) {
        val apiState = folderApiState(folder) ?: return
        val ms = folderMailState(folder) ?: return
        val limit = pageSize
        val addr = _uiState.value.activeMailboxFilter
        val addrKey = mailboxKeyOf(addr)
        val bKey = bucketKey(ms, addr)
        val hasCache = mailboxCache.containsKey(bKey)
        val epoch = sessionEpoch
        val seq = cancelStateFolderRequests()
        _uiState.update { st ->
            if (st.drawerFolder != folder || mailboxKeyOf(st.activeMailboxFilter) != addrKey) st
            else st.withStateFolder(folder) { f -> f.copy(loading = !isPullRefresh && !hasCache, refreshing = isPullRefresh, loadingMore = false, error = null, ownerKey = addrKey, loaded = hasCache) }
        }
        stateFolderFetchJob = viewModelScope.launch {
            repository.fetchMails(limit = limit, offset = 0, addressFilter = addr, state = apiState)
                .onSuccess { (items, total) ->
                    if (isStaleStateReq(epoch, seq)) return@onSuccess
                    stateFolderLoadMoreJob?.cancel()
                    val pt = if (ms == MAIL_STATE_TRASH) pendingTrashAction else null
                    val base = mergeHead(mailboxCache[bKey], items, limit, total)
                    val c = if (pt == null) base else insBkt(base.mails, base.hasMore, MAIL_STATE_TRASH, pt.ids, pt.ids.mapNotNull(pt.mails::get), addrKey, null, -1L, pt.fbAddr).let { (nl, d) -> base.copy(mails = nl, total = base.total + d) }
                    markFresh("sf:$bKey"); putMailboxCache(bKey, c); persistMailSnapshot(bKey, c.mails, c.total, c.hasMore)
                    val entry = MailFolderState(c.mails, c.total, hasMore = c.hasMore, ownerKey = addrKey, loaded = true)
                    _uiState.update { st ->
                        if (isStaleStateReq(epoch, seq, folder, addrKey, st)) st else {
                            val next = st.withStateFolder(folder) { entry }
                            if (addr != null) next
                            else if (folder == DrawerFolder.TRASH) next.copy(trashBadgeCount = total)
                            else next.copy(spamBadgeCount = total)
                        }
                    }
                }
                .onFailure { err ->
                    if (isStaleStateReq(epoch, seq)) return@onFailure
                    val fb = if (folder == DrawerFolder.TRASH) "加载垃圾箱失败" else "加载垃圾邮件失败"
                    _uiState.update { st ->
                        if (isStaleStateReq(epoch, seq, folder, addrKey, st)) st
                        else st.withStateFolder(folder) { f -> f.copy(loading = false, refreshing = false, error = if (!hasCache || isPullRefresh) (err.message ?: fb) else f.error) }
                    }
                }
        }
    }

    private fun loadMoreStateFolder(folder: DrawerFolder) {
        val apiState = folderApiState(folder) ?: return
        val ms = folderMailState(folder) ?: return
        val st = _uiState.value
        val addr = st.activeMailboxFilter
        val addrKey = mailboxKeyOf(addr)
        val bKey = bucketKey(ms, addr)
        val cur = if (folder == DrawerFolder.TRASH) st.trashState else st.spamState
        if (cur.loading || cur.refreshing || cur.loadingMore || !cur.hasMore || cur.ownerKey != addrKey) return
        val limit = pageSize
        val epoch = sessionEpoch
        val seq = stateFolderRequestSeq
        _uiState.update { it.withStateFolder(folder) { f -> f.copy(loadingMore = true, error = null) } }
        stateFolderLoadMoreJob?.cancel()
        val off = maxOf(cur.mails.size, mailboxCache[bKey]?.off ?: 0)
        stateFolderLoadMoreJob = viewModelScope.launch {
            repository.fetchMails(limit = limit, offset = off, addressFilter = addr, state = apiState)
                .onSuccess { (more, srvTotal) ->
                    if (isStaleStateReq(epoch, seq)) return@onSuccess
                    var updatedCache: MailboxMailCache? = null
                    _uiState.update { s ->
                        if (isStaleStateReq(epoch, seq, folder, addrKey, s)) s else s.withStateFolder(folder) { f ->
                            val merged = appendTail(f.mails, more) { it.id }
                            val total = if (srvTotal > 0) srvTotal else f.total
                            val hasMore = more.size >= limit && merged.size < total
                            val gen = mailboxCache[bKey]?.gen ?: ++cacheGen
                            updatedCache = MailboxMailCache(merged, total, hasMore, gen, off = off + more.size)
                            f.copy(mails = merged, total = total, hasMore = hasMore, loadingMore = false, loaded = true)
                        }
                    }
                    updatedCache?.let { putMailboxCache(bKey, it); syncSnapshotsSoon() }
                }
                .onFailure { err ->
                    if (isStaleStateReq(epoch, seq)) return@onFailure
                    _uiState.update { s ->
                        if (isStaleStateReq(epoch, seq, folder, addrKey, s)) s
                        else s.withStateFolder(folder) { f -> f.copy(loadingMore = false, error = err.message ?: "加载更多失败") }
                    }
                }
        }
    }

    fun refreshMails(isPullRefresh: Boolean = false) {
        val addressFilter = _uiState.value.activeMailboxFilter
        val key = mailboxKeyOf(addressFilter)
        val hasCache = mailboxCache.containsKey(key)
        val limit = pageSize
        val seq = cancelMailRequests()
        val epoch = sessionEpoch
        _uiState.update { st ->
            if (mailboxKeyOf(st.activeMailboxFilter) != key) st else st.copy(
                mailsOwnerKey = key,
                mailsLoading = !isPullRefresh && !hasCache,
                mailsRefreshing = isPullRefresh,
                mailsLoadingMore = false,
                mailError = null
            ).syncAllMail()
        }
        mailsFetchJob = viewModelScope.launch {
            repository.fetchMails(limit = limit, offset = 0, addressFilter = addressFilter)
                .onSuccess { (items, total) ->
                    if (isStaleMailReq(epoch, seq)) return@onSuccess
                    val ptIds = pendingTrashAction?.ids.orEmpty()
                    val filt = if (ptIds.isEmpty()) items else items.filterNot { it.id in ptIds }
                    val adjTot = if (ptIds.isEmpty()) total else (total - (items.size - filt.size)).coerceAtLeast(filt.size)
                    val c = mergeHead(mailboxCache[key], filt, limit, adjTot)
                    markFresh("m:$key"); putMailboxCache(key, c); persistMailSnapshot(key, c.mails, c.total, c.hasMore)
                    if (_uiState.value.openSettings?.enableMailReadStatus == true) dismissNotifs(items.filterNot { it.isUnread }.map { it.id }.toSet())
                    if (key == ALL_MAILBOX_KEY) recordInboxWm(_uiState.value.session, items, true)
                    _uiState.update { st ->
                        if (isStaleMailReq(epoch, seq, key, st)) st else st.copy(
                            mailsOwnerKey = key,
                            mails = c.mails,
                            mailsTotal = c.total,
                            allMailBadgeCount = if (key == ALL_MAILBOX_KEY) c.total else st.allMailBadgeCount,
                            mailsHasMore = c.hasMore,
                            mailsLoading = false,
                            mailsRefreshing = false,
                            mailsLoadingMore = false,
                            mailError = null,
                            addresses = if (key.isNotEmpty() && st.addresses.any { mailboxKeyOf(it.name) == key && it.mailCount != total }) {
                                st.addresses.map { if (mailboxKeyOf(it.name) == key) it.copy(mailCount = total) else it }
                            } else st.addresses
                        ).syncAllMail()
                    }
                }
                .onFailure { err ->
                    if (isStaleMailReq(epoch, seq)) return@onFailure
                    val msg = err.message ?: "加载邮件失败"
                    _uiState.update { st ->
                        if (isStaleMailReq(epoch, seq, key, st)) st else st.copy(
                            mailsLoading = false,
                            mailsRefreshing = false,
                            mailsLoadingMore = false,
                            mailError = if (!hasCache) msg else st.mailError
                        ).syncAllMail().let { if (hasCache && isPullRefresh) it.toast(msg) else it }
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
        if (state.drawerFolder == DrawerFolder.TRASH || state.drawerFolder == DrawerFolder.SPAM) {
            loadMoreStateFolder(state.drawerFolder)
            return
        }
        val addressFilter = state.activeMailboxFilter
        val key = mailboxKeyOf(addressFilter)
        if (state.mailsLoading || state.mailsLoadingMore || !state.mailsHasMore || state.mailsOwnerKey != key) return
        val limit = pageSize
        val seq = mailsRequestSeq
        val epoch = sessionEpoch
        val off = maxOf(state.mails.size, mailboxCache[key]?.off ?: 0)
        _uiState.update { it.copy(mailsLoadingMore = true, mailError = null).syncAllMail() }
        mailsLoadMoreJob?.cancel()
        mailsLoadMoreJob = viewModelScope.launch {
            repository.fetchMails(limit = limit, offset = off, addressFilter = addressFilter)
                .onSuccess { (moreItems, serverTotal) ->
                    if (isStaleMailReq(epoch, seq)) return@onSuccess
                    var updated: MailboxMailCache? = null
                    _uiState.update { st ->
                        if (isStaleMailReq(epoch, seq, key, st)) st else {
                            val merged = appendTail(st.mails, moreItems) { it.id }
                            val total = if (serverTotal > 0) serverTotal else st.mailsTotal
                            val hasMore = moreItems.size >= limit && merged.size < total
                            updated = MailboxMailCache(merged, total, hasMore, mailboxCache[key]?.gen ?: ++cacheGen, off = off + moreItems.size)
                            st.copy(mails = merged, mailsTotal = total, allMailBadgeCount = if (key == ALL_MAILBOX_KEY) total else st.allMailBadgeCount, mailsHasMore = hasMore, mailsLoadingMore = false).syncAllMail()
                        }
                    }
                    updated?.let { putMailboxCache(key, it); syncSnapshotsSoon() }
                }
                .onFailure { err ->
                    if (isStaleMailReq(epoch, seq)) return@onFailure
                    _uiState.update { st ->
                        if (isStaleMailReq(epoch, seq, key, st)) st else st.copy(
                            mailsLoadingMore = false,
                            mailError = err.message ?: "加载更多失败"
                        ).syncAllMail()
                    }
                }
        }
    }

    fun refreshUnknownMails(isPullRefresh: Boolean = false) {
        if (_uiState.value.session.authMode != AuthMode.ADMIN) return
        val lim = pageSize; val ep = sessionEpoch; val seq = unkReq.reset()
        _uiState.update { it.copy(unknownMailsLoading = !isPullRefresh && it.unknownMails.isEmpty(), unknownMailsRefreshing = isPullRefresh, unknownMailsLoadingMore = false, unknownMailsError = null) }
        unkReq.f = viewModelScope.launch {
            repository.fetchUnknownMails(limit = lim, offset = 0)
                .onSuccess { (items, total) ->
                    if (ep != sessionEpoch || seq != unkReq.seq) return@onSuccess
                    markFresh("unk")
                    _uiState.update { if (ep != sessionEpoch || seq != unkReq.seq) it else it.copy(unknownMails = items, unknownMailsTotal = total, unknownMailsHasMore = items.size >= lim && items.size < total, unknownMailsLoading = false, unknownMailsRefreshing = false, unknownMailsLoadingMore = false, unknownMailsError = null) }
                }
                .onFailure { err -> _uiState.update { if (ep != sessionEpoch || seq != unkReq.seq) it else it.copy(unknownMailsLoading = false, unknownMailsRefreshing = false, unknownMailsLoadingMore = false, unknownMailsError = err.message ?: "加载未知邮件失败") } }
        }
    }

    fun loadMoreUnknownMails() {
        val s = _uiState.value
        if (s.unknownMailsLoading || s.unknownMailsLoadingMore || !s.unknownMailsHasMore) return
        val lim = pageSize; val ep = sessionEpoch; val seq = unkReq.seq; val off = s.unknownMails.size
        _uiState.update { it.copy(unknownMailsLoadingMore = true, unknownMailsError = null) }
        unkReq.m?.cancel()
        unkReq.m = viewModelScope.launch {
            repository.fetchUnknownMails(limit = lim, offset = off)
                .onSuccess { (more, _) ->
                    _uiState.update { st ->
                        if (ep != sessionEpoch || seq != unkReq.seq) st else {
                            val m = appendTail(st.unknownMails, more) { it.id }
                            st.copy(unknownMails = m, unknownMailsHasMore = more.size >= lim && m.size < st.unknownMailsTotal, unknownMailsLoadingMore = false)
                        }
                    }
                }
                .onFailure { err -> _uiState.update { if (ep != sessionEpoch || seq != unkReq.seq) it else it.copy(unknownMailsLoadingMore = false, unknownMailsError = err.message ?: "加载更多未知邮件失败") } }
        }
    }

    fun refreshSendbox(isPullRefresh: Boolean = false) {
        val lim = pageSize; val af = _uiState.value.activeMailboxFilter; val fk = mailboxKeyOf(af)
        val ep = sessionEpoch; val seq = sbReq.reset()
        val ok = { st: JmailUiState -> ep == sessionEpoch && seq == sbReq.seq && mailboxKeyOf(st.activeMailboxFilter) == fk }
        _uiState.update { it.copy(sendboxLoading = !isPullRefresh && it.sendboxMails.isEmpty(), sendboxRefreshing = isPullRefresh, sendboxLoadingMore = false, sendboxError = null) }
        sbReq.f = viewModelScope.launch {
            repository.fetchSendbox(limit = lim, offset = 0, addressFilter = af)
                .onSuccess { (items, total) ->
                    if (!ok(_uiState.value)) return@onSuccess
                    if (af == null) markFresh("sb")
                    _uiState.update { st -> if (!ok(st)) st else st.copy(sendboxMails = items, sendboxTotal = total, sendboxBadgeCount = if (af == null) total else st.sendboxBadgeCount, sendboxHasMore = items.size >= lim && items.size < total, sendboxLoading = false, sendboxRefreshing = false, sendboxLoadingMore = false, sendboxError = null) }
                }
                .onFailure { err -> _uiState.update { st -> if (!ok(st)) st else st.copy(sendboxLoading = false, sendboxRefreshing = false, sendboxLoadingMore = false, sendboxError = err.message ?: "加载服务端发件箱失败") } }
        }
    }

    fun loadMoreSendbox() {
        val s = _uiState.value
        if (s.sendboxLoading || s.sendboxLoadingMore || !s.sendboxHasMore) return
        val lim = pageSize; val af = s.activeMailboxFilter; val fk = mailboxKeyOf(af)
        val ep = sessionEpoch; val seq = sbReq.seq; val off = s.sendboxMails.size
        val ok = { st: JmailUiState -> ep == sessionEpoch && seq == sbReq.seq && mailboxKeyOf(st.activeMailboxFilter) == fk }
        _uiState.update { it.copy(sendboxLoadingMore = true, sendboxError = null) }
        sbReq.m?.cancel()
        sbReq.m = viewModelScope.launch {
            repository.fetchSendbox(limit = lim, offset = off, addressFilter = af)
                .onSuccess { (more, _) ->
                    _uiState.update { st ->
                        if (!ok(st)) st else {
                            val m = appendTail(st.sendboxMails, more) { it.id }
                            st.copy(sendboxMails = m, sendboxHasMore = more.size >= lim && m.size < st.sendboxTotal, sendboxLoadingMore = false)
                        }
                    }
                }
                .onFailure { err -> _uiState.update { st -> if (!ok(st)) st else st.copy(sendboxLoadingMore = false, sendboxError = err.message ?: "加载更多已发邮件失败") } }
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
                            sendboxBadgeCount = (st.sendboxBadgeCount - 1).coerceAtLeast(0),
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
        val q = _uiState.value.addressSearchQuery; val lim = pageSize
        val ep = sessionEpoch; val seq = addrReq.reset(); addrLoadedQuery = q
        val ok = { st: JmailUiState -> ep == sessionEpoch && seq == addrReq.seq && st.addressSearchQuery == q }
        _uiState.update { it.copy(addressesLoading = !isPullRefresh && it.addresses.isEmpty(), addressesRefreshing = isPullRefresh, addressesLoadingMore = false, addressError = null) }
        addrReq.f = viewModelScope.launch {
            repository.fetchAddresses(limit = lim, offset = 0, query = q)
                .onSuccess { (items, total) ->
                    if (!ok(_uiState.value)) return@onSuccess
                    val hm = items.size >= lim && items.size < total
                    _uiState.update { st -> if (!ok(st)) st else st.copy(addresses = items, addressesTotal = total, addressesHasMore = hm, addressesLoading = false, addressesRefreshing = false, addressesLoadingMore = false, addressError = null) }
                    if (q.isBlank() && ok(_uiState.value)) {
                        markFresh("addr")
                        canonicalKey()?.let { ak -> JmSettingsStore.io.execute { if (ep == sessionEpoch) sessionStore.saveAddressBook(ak, items, total, hm) } }
                        preheatAddressBuckets(items)
                    }
                }
                .onFailure { err -> _uiState.update { st -> if (!ok(st)) st else st.copy(addressesLoading = false, addressesRefreshing = false, addressesLoadingMore = false, addressError = err.message ?: "加载邮箱列表失败") } }
        }
    }

    fun loadMoreAddresses() {
        val s = _uiState.value
        if (s.addressesLoading || s.addressesLoadingMore || !s.addressesHasMore) return
        val lim = pageSize; val q = addrLoadedQuery; val ep = sessionEpoch; val seq = addrReq.seq; val off = s.addresses.size
        val ok = { st: JmailUiState -> ep == sessionEpoch && seq == addrReq.seq && addrLoadedQuery == q }
        _uiState.update { it.copy(addressesLoadingMore = true, addressError = null) }
        addrReq.m?.cancel()
        addrReq.m = viewModelScope.launch {
            repository.fetchAddresses(limit = lim, offset = off, query = q)
                .onSuccess { (more, _) ->
                    _uiState.update { st ->
                        if (!ok(st)) st else {
                            val m = appendTail(st.addresses, more) { it.id }
                            st.copy(addresses = m, addressesHasMore = more.size >= lim && m.size < st.addressesTotal, addressesLoadingMore = false)
                        }
                    }
                }
                .onFailure { err -> _uiState.update { st -> if (!ok(st)) st else st.copy(addressesLoadingMore = false, addressError = err.message ?: "加载更多邮箱失败") } }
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
                    clearAddressInCache(item.name, keepEmpty = false)
                    val targetKey = mailboxKeyOf(item.name)
                    val wasViewing = mailboxKeyOf(_uiState.value.activeMailboxFilter) == targetKey
                    if (wasViewing) { cancelMailRequests(); cancelStateFolderRequests() }
                    senderBalancesJob?.cancel()
                    senderBalancesJob = null
                    senderBalancesRequestSeq++
                    _uiState.update { st ->
                        syncAfterAddressMutation(st, targetKey, deleted = true).copy(
                            addresses = st.addresses.filterNot { it.id == item.id },
                            addressesTotal = (st.addressesTotal - 1).coerceAtLeast(0),
                            senderBalances = st.senderBalances.filterNot {
                                it.address.trim().equals(item.name.trim(), ignoreCase = true)
                            },
                            senderBalancesLoading = false,
                            senderBalancesRefreshing = false,
                            snackbarMessage = "已删除邮箱 ${item.name}",
                            snackbarActionLabel = null
                        )
                    }
                    if (_uiState.value.senderBalances.isNotEmpty() || senderBalancesLoaded) persistSenderBalances(_uiState.value.senderBalances)
                    if (wasViewing) {
                        val cf = _uiState.value.drawerFolder
                        if (cf == DrawerFolder.TRASH || cf == DrawerFolder.SPAM) refreshStateFolder(cf) else refreshMails()
                    }
                    refreshFolderCounts(true)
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
                    clearAddressInCache(item.name, keepEmpty = true)
                    val targetKey = mailboxKeyOf(item.name)
                    _uiState.update { st ->
                        syncAfterAddressMutation(st, targetKey, deleted = false).copy(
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

    fun openSenderConfig(address: String, preloaded: AddressSenderDto? = null) {
        senderConfigFetchJob?.cancel()
        senderConfigFetchJob = null
        val seq = ++senderConfigRequestSeq
        if (preloaded != null) {
            _uiState.update {
                it.copy(
                    senderConfigAddress = address,
                    senderConfigLoading = false,
                    senderConfigSaving = false,
                    senderConfigCurrent = preloaded
                )
            }
            return
        }
        val epoch = sessionEpoch
        _uiState.update {
            it.copy(
                senderConfigAddress = address,
                senderConfigLoading = true,
                senderConfigSaving = false,
                senderConfigCurrent = null
            )
        }
        senderConfigFetchJob = viewModelScope.launch {
            repository.fetchAddressSender(address)
                .onSuccess { dto ->
                    if (epoch != sessionEpoch || seq != senderConfigRequestSeq) return@onSuccess
                    _uiState.update {
                        it.copy(
                            senderConfigLoading = false,
                            senderConfigCurrent = dto ?: AddressSenderDto(address = address, balance = 0, enabled = 0)
                        )
                    }
                }
                .onFailure { err ->
                    if (epoch != sessionEpoch || seq != senderConfigRequestSeq) return@onFailure
                    _uiState.update {
                        it.copy(
                            senderConfigAddress = null,
                            senderConfigLoading = false,
                            snackbarMessage = err.message ?: "获取发信权限失败",
                            snackbarActionLabel = null,
                            snackbarSeq = it.snackbarSeq + 1
                        )
                    }
                }
        }
    }

    fun saveSenderConfig(address: String, balance: Int, enabled: Boolean) {
        if (_uiState.value.senderConfigSaving) return
        val epoch = sessionEpoch
        val trimmed = address.trim()
        val safeBalance = balance.coerceAtLeast(0)
        val enabledInt = if (enabled) 1 else 0
        viewModelScope.launch {
            _uiState.update { it.copy(senderConfigSaving = true) }
            repository.updateAddressSender(_uiState.value.senderConfigCurrent?.id ?: 0L, trimmed, safeBalance, enabled)
                .onSuccess {
                    if (epoch != sessionEpoch) return@onSuccess
                    senderBalancesJob?.cancel()
                    senderBalancesJob = null
                    senderBalancesRequestSeq++
                    _uiState.update { st ->
                        val exists = st.senderBalances.any {
                            it.address.trim().equals(trimmed, ignoreCase = true)
                        }
                        val nextBalances = when {
                            exists -> st.senderBalances.map { row ->
                                if (row.address.trim().equals(trimmed, ignoreCase = true)) {
                                    row.copy(balance = safeBalance, enabled = enabledInt)
                                } else row
                            }
                            senderBalancesLoaded -> listOf(
                                AddressSenderDto(id = 0L, address = trimmed, balance = safeBalance, enabled = enabledInt)
                            ) + st.senderBalances
                            else -> st.senderBalances
                        }
                        st.copy(
                            senderConfigSaving = false,
                            senderConfigAddress = null,
                            senderConfigCurrent = null,
                            senderBalances = nextBalances,
                            senderBalancesLoading = false,
                            senderBalancesRefreshing = false,
                            snackbarMessage = "已更新 $trimmed 的发信权限（余额 $safeBalance）",
                            snackbarActionLabel = null,
                            snackbarSeq = st.snackbarSeq + 1
                        )
                    }
                    if (_uiState.value.senderBalances.isNotEmpty() || senderBalancesLoaded) persistSenderBalances(_uiState.value.senderBalances)
                }
                .onFailure { err ->
                    if (epoch != sessionEpoch) return@onFailure
                    _uiState.update {
                        it.copy(
                            senderConfigSaving = false,
                            snackbarMessage = err.message ?: "更新发信权限失败",
                            snackbarActionLabel = null,
                            snackbarSeq = it.snackbarSeq + 1
                        )
                    }
                }
        }
    }

    fun dismissSenderConfig() {
        senderConfigFetchJob?.cancel()
        senderConfigFetchJob = null
        senderConfigRequestSeq++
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
        dismissNotifs(setOf(mail.id))
        _uiState.update { it.copy(selectedMail = mail) }
        if (mail.isListStub()) reloadSelectedMail()
        val state = _uiState.value
        if (
            mail.isUnread &&
            state.openSettings?.enableMailReadStatus == true
        ) {
            toggleMailReadStatus(mail, markUnread = false, silent = true)
        }
    }

    fun reloadSelectedMail() {
        val current = _uiState.value.selectedMail ?: return
        if (_uiState.value.reloadingMailDetail) return
        val ep = sessionEpoch
        _uiState.update { it.copy(reloadingMailDetail = true) }
        viewModelScope.launch {
            repository.fetchSingleMail(current.id)
                .onSuccess { fresh ->
                    if (ep != sessionEpoch) return@launch
                    mapCachedMails { if (it.id == fresh.id) fresh else it }
                    _uiState.update { st ->
                        val keep = st.selectedMail?.id == fresh.id
                        st.mapMail { if (it.id == fresh.id) fresh else it }.copy(
                            reloadingMailDetail = false,
                            selectedMail = if (keep) fresh else st.selectedMail,
                            unknownMails = st.unknownMails.map { if (it.id == fresh.id) fresh else it },
                            trashState = st.trashState.mapMails { if (it.id == fresh.id) fresh else it },
                            spamState = st.spamState.mapMails { if (it.id == fresh.id) fresh else it },
                            snackbarMessage = if (keep) "已从服务器重新加载邮件" else st.snackbarMessage,
                            snackbarActionLabel = if (keep) null else st.snackbarActionLabel
                        )
                    }
                }
                .onFailure { err ->
                    if (ep != sessionEpoch) return@launch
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

    fun deleteMail(mail: ParsedMail) = permanentlyDeleteIds(setOf(mail.id), "已删除邮件", failMsg = "删除邮件失败")

    fun toggleMailReadStatus(mail: ParsedMail, markUnread: Boolean, silent: Boolean = false) {
        if (_uiState.value.openSettings?.enableMailReadStatus != true) {
            if (!silent) {
                _uiState.update {
                    it.copy(snackbarMessage = "后端未开启服务端已读状态同步", snackbarActionLabel = null)
                }
            }
            return
        }
        viewModelScope.launch {
            repository.updateMailReadStatus(mail.id, markUnread)
                .onSuccess {
                    mapCachedMails { if (it.id == mail.id) it.copy(isUnread = markUnread) else it }
                    if (!markUnread) dismissNotifs(setOf(mail.id))
                    _uiState.update { st ->
                        st.mapMail { if (it.id == mail.id) it.copy(isUnread = markUnread) else it }.copy(
                            unknownMails = st.unknownMails.map { if (it.id == mail.id) it.copy(isUnread = markUnread) else it },
                            trashState = st.trashState.mapMails { if (it.id == mail.id) it.copy(isUnread = markUnread) else it },
                            spamState = st.spamState.mapMails { if (it.id == mail.id) it.copy(isUnread = markUnread) else it },
                            selectedMail = st.selectedMail?.let { if (it.id == mail.id) it.copy(isUnread = markUnread) else it },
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
        val ep = sessionEpoch
        _uiState.update { it.copy(sendingMail = true) }
        viewModelScope.launch {
            repository.sendMailReserved(req, fromAddress = from, addressId = matchedId)
                .onSuccess {
                    if (ep != sessionEpoch) return@onSuccess
                    freshAt.remove("$ep:fc"); repository.clearDraft()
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
                    if (st.session.authMode == AuthMode.ADDRESS_JWT) syncAddrSettings() else {
                        refreshAdminStatistics()
                    }
                    if (_uiState.value.drawerFolder == DrawerFolder.SENT) {
                        refreshSendbox()
                    }
                }
                .onFailure { err ->
                    if (ep != sessionEpoch) return@onFailure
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
        flushPendingTrash()
        lastUndoStateAction = null
        _uiState.update { it.copy(snackbarMessage = null, snackbarActionLabel = null) }
    }
}

internal fun validateVerifyMailSender(enabled: Boolean, raw: String, domains: List<String>): String? {
    if (!enabled) return null
    val s = raw.trim(); val al = domains.map { it.trim().lowercase() }.filter { it.isNotEmpty() }
    if (s.isEmpty()) return "启用邮箱验证时必填"
    val at = s.indexOf('@')
    val ok = s.count { it == '@' } == 1 && !s.any { it.isWhitespace() } && at in 1 until s.lastIndex
    val dom = if (ok) s.substring(at + 1).lowercase() else ""
    if (!dom.contains('.') || dom.startsWith('.') || dom.endsWith('.')) return "请输入完整地址（如 noreply@${al.firstOrNull() ?: "jpedu.asia"}）"
    return if (al.isNotEmpty() && dom !in al) "发件人域名须在本域列表内：${al.joinToString("、")}" else null
}
