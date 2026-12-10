package asia.jpedu.mail.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.*
import androidx.core.content.ContextCompat
import asia.jpedu.mail.MainActivity
import asia.jpedu.mail.R
import asia.jpedu.mail.data.local.SessionStore
import asia.jpedu.mail.data.model.AuthMode
import java.security.MessageDigest

object MailNotificationDispatcher {
    const val CHANNEL_ID = "jmail_new_mail"
    const val SUMMARY_ID = 1001
    private val lock = Any(); private val seenPush = LinkedHashSet<String>()
    private fun nmc(c: Context) = NotificationManagerCompat.from(c)

    fun ensureChannel(ctx: Context) {
        ctx.getSystemService(NotificationManager::class.java)?.takeIf { it.getNotificationChannel(CHANNEL_ID) == null }
            ?.createNotificationChannel(NotificationChannel(CHANNEL_ID, "新邮件通知", NotificationManager.IMPORTANCE_DEFAULT).apply { setShowBadge(true) })
    }

    fun hasRuntimePostPermission(ctx: Context) = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun hasNotificationPermission(ctx: Context) = hasRuntimePostPermission(ctx) && nmc(ctx).areNotificationsEnabled()

    fun openSystemSettings(ctx: Context) {
        runCatching { ctx.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName)) }
    }

    fun tagForAccount(key: String) = "acct_" + MessageDigest.getInstance("SHA-256").digest(key.toByteArray()).take(6).joinToString("") { "%02x".format(it) }

    fun mailNotificationId(id: Long) = 2000 + ((((id xor (id ushr 31)) and 0x7FFF_FFFFL).toInt()) % (Int.MAX_VALUE - 2000))

    private fun fgKey(st: SessionStore) = st.loadSession().takeIf { it.isLoggedIn && SessionStore.hasCanonicalAccountKey(it) }?.let(SessionStore::accountKey)
    fun dispatchFromPush(ctx: Context, data: Map<String, String>): DispatchResult {
        val p = IncomingMailPushPayload.parseFromDataMap(data) ?: return DispatchResult.NoNewMail
        val app = ctx.applicationContext; val st = SessionStore(app)
        val hit = st.activeSessions().entries.filter { (_, s) -> (p.baseUrl == null || SessionStore.normalizeBaseUrl(s.baseUrl).equals(SessionStore.normalizeBaseUrl(p.baseUrl), true)) && (s.authMode == AuthMode.ADMIN || p.address.isBlank() || s.currentAddress.trim().equals(p.address, true)) }
        if (hit.isEmpty()) return DispatchResult.SkippedAccountMismatch
        val on = hit.filter { st.isAccountNotifEnabled(it.key) }.ifEmpty { return DispatchResult.SkippedDisabled }
        val ck = fgKey(st)
        val tgt = on.firstOrNull { it.key == ck } ?: on.firstOrNull { (_, s) -> p.address.isNotBlank() && s.authMode == AuthMode.ADDRESS_JWT } ?: on.first()
        if (!hasNotificationPermission(app)) return DispatchResult.SkippedNoPermission
        val dk = "${SessionStore.normalizeBaseUrl(p.baseUrl ?: tgt.value.baseUrl).lowercase()}|${p.mailId}"
        synchronized(lock) { if (!seenPush.add(dk)) return DispatchResult.NoNewMail; if (seenPush.size > 64) seenPush.iterator().let { if (it.hasNext()) { it.next(); it.remove() } } }
        return dispatchIncoming(app, tgt.key, listOf(p.toNotice()), NoticeSource.FCM)
    }

    fun dispatchIncoming(ctx: Context, key: String, items: List<IncomingMailNotice>, src: NoticeSource, maxId: Long? = null, ovf: Boolean = false): DispatchResult {
        val app = ctx.applicationContext; val store = SessionStore(app)
        if (!store.isAccountNotifEnabled(key)) return DispatchResult.SkippedDisabled
        if (!hasNotificationPermission(app)) return DispatchResult.SkippedNoPermission
        val ck = fgKey(store); val s = (if (src == NoticeSource.FCM) store.activeSessions()[key] else store.loadSession().takeIf { ck == key }) ?: return DispatchResult.SkippedAccountMismatch
        val isAdmin = s.authMode == AuthMode.ADMIN
        val tag = tagForAccount(key)
        synchronized(lock) {
            val wm = store.getMailWatermark(key)
            val top = maxOf(maxId ?: 0L, items.maxOfOrNull { it.mailId } ?: 0L)
            if (wm < 0L && src == NoticeSource.POLL) { store.setMailWatermark(key, top); return DispatchResult.NoNewMail }
            val fresh = items.filter { it.mailId > 0L && it.mailId > wm }.distinctBy { it.mailId }.sortedByDescending { it.mailId }
            val nextWm = maxOf(wm, top)
            if (fresh.isEmpty()) { if (nextWm > wm && src == NoticeSource.POLL) store.setMailWatermark(key, nextWm); return DispatchResult.NoNewMail }
            store.setMailWatermark(key, nextWm)
            ensureChannel(app)
            val recs = store.loadActiveNotices(key)
            val prevSum = if (isVisible(app, tag, SUMMARY_ID)) recs.firstOrNull { it.isSummary } else null
            if (fresh.size == 1 && !ovf && prevSum == null) {
                val it = fresh[0]
                val nid = mailNotificationId(it.mailId)
                val target = (if (isAdmin) it.mailboxAddress else s.currentAddress).trim().ifBlank { null }
                store.saveActiveNotices(key, (listOf(ActiveNoticeRecord(nid, false, target, setOf(it.mailId))) + recs.filterNot { r -> r.notificationId == nid }).take(50))
                val b = builder(app, key, tag, target, it.mailId, false, nid, it.displaySender, it.displaySubject)
                (if (isAdmin) it.mailboxAddress else if (key != ck) s.currentAddress else "").trim().takeIf(String::isNotEmpty)?.let(b::setSubText)
                it.receivedAtMillis?.takeIf { t -> t > 0L }?.let(b::setWhen)
                notifySafe(app, tag, nid, b.build())
                return DispatchResult.ShownSingle
            }
            val previews = (fresh.map { it.toPreview() } + prevSum?.previews.orEmpty()).distinctBy { it.mailId }.sortedByDescending { it.mailId }.take(50)
            val ids = (fresh.map { it.mailId } + prevSum?.mailIds.orEmpty()).toSet()
            val target = if (isAdmin) addrs(previews).singleOrNull() else s.currentAddress.trim().ifBlank { null }
            val rec = ActiveNoticeRecord(SUMMARY_ID, true, target, ids, previews, ovf || prevSum?.overflow == true)
            store.saveActiveNotices(key, (listOf(rec) + recs.filterNot { it.isSummary }).take(50))
            notifySafe(app, tag, SUMMARY_ID, summaryNotif(app, key, tag, rec, isAdmin, false))
            return DispatchResult.ShownSummary(ids.size)
        }
    }

    fun dismissForReadMails(ctx: Context, key: String, readIds: Set<Long>) {
        if (readIds.isEmpty()) return
        val app = ctx.applicationContext; val store = SessionStore(app); val tag = tagForAccount(key); val nm = nmc(app); val isAdmin = key.startsWith("ADMIN|")
        synchronized(lock) {
            val cur = store.loadActiveNotices(key)
            if (cur.isEmpty()) return
            var changed = false
            val kept = cur.mapNotNull { r ->
                if (r.mailIds.none { it in readIds }) return@mapNotNull r
                changed = true
                if (!r.isSummary) { nm.cancel(tag, r.notificationId); return@mapNotNull null }
                val left = r.mailIds - readIds
                if (left.isEmpty()) { nm.cancel(tag, SUMMARY_ID); return@mapNotNull null }
                val lp = r.previews.filterNot { it.mailId in readIds }
                r.copy(targetAddress = if (isAdmin) addrs(lp).singleOrNull() else r.targetAddress, mailIds = left, previews = lp).also { upd ->
                    if (isVisible(app, tag, SUMMARY_ID) && hasNotificationPermission(app)) notifySafe(app, tag, SUMMARY_ID, summaryNotif(app, key, tag, upd, isAdmin, true))
                }
            }
            if (changed) store.saveActiveNotices(key, kept)
        }
    }

    fun dismissAll(ctx: Context, key: String) {
        val app = ctx.applicationContext; val store = SessionStore(app); val tag = tagForAccount(key); val nm = nmc(app)
        synchronized(lock) { store.loadActiveNotices(key).forEach { nm.cancel(tag, it.notificationId) }; nm.cancel(tag, SUMMARY_ID); store.saveActiveNotices(key, emptyList()) }
    }

    fun extractTapPayload(i: Intent?): NotificationTapPayload? {
        val key = i?.getStringExtra("n_acct")?.takeIf { it.isNotBlank() } ?: return null
        return NotificationTapPayload(key, i.getStringExtra("n_box")?.takeIf { it.isNotBlank() }, i.getLongExtra("n_id", 0L), i.getBooleanExtra("n_sum", false)).also {
            listOf("n_acct", "n_box", "n_id", "n_sum").forEach(i::removeExtra)
        }
    }

    private fun addrs(p: List<NoticePreview>) = p.mapNotNull { it.address.trim().ifBlank { null } }.distinct()

    private fun isVisible(ctx: Context, tag: String, id: Int) = runCatching {
        ctx.getSystemService(NotificationManager::class.java)?.activeNotifications?.any { it.tag == tag && it.id == id } == true
    }.getOrDefault(false)

    private fun summaryNotif(ctx: Context, key: String, tag: String, r: ActiveNoticeRecord, isAdmin: Boolean, silent: Boolean): Notification {
        val n = r.mailIds.size
        val title = "${if (r.overflow) "${n}+" else "$n"} 封新邮件"
        val a = addrs(r.previews)
        val body = when (a.size) {
            1 -> "${a[0]} 收到 $title"
            2 -> "${a[0]}、${a[1]} 共收到 $title"
            0 -> if (!r.targetAddress.isNullOrBlank()) "${r.targetAddress} 收到 $title" else "收到 $title"
            else -> "${a[0]}、${a[1]} 等 ${a.size} 个地址共收到 $title"
        }
        val style = NotificationCompat.InboxStyle().setBigContentTitle(title).setSummaryText(body)
        r.previews.take(5).forEach { p -> style.addLine(if (isAdmin && a.size > 1 && p.address.isNotBlank()) "[${p.address}] ${p.sender}：${p.subject}" else "${p.sender}：${p.subject}") }
        return builder(ctx, key, tag, r.targetAddress, 0L, true, SUMMARY_ID, title, body).setStyle(style).setNumber(n).setSilent(silent).setOnlyAlertOnce(silent).build()
    }

    private fun builder(ctx: Context, key: String, tag: String, target: String?, id: Long, sum: Boolean, nid: Int, title: String, text: String): NotificationCompat.Builder {
        val i = Intent(ctx, MainActivity::class.java).apply {
            setPackage(ctx.packageName)
            data = Uri.parse("jmail://open/$tag/$nid")
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("n_acct", key).putExtra("n_id", id).putExtra("n_sum", sum)
            if (!target.isNullOrBlank()) putExtra("n_box", target)
        }
        val pi = PendingIntent.getActivity(ctx, (tag.hashCode() * 31) xor nid, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        return NotificationCompat.Builder(ctx, CHANNEL_ID).setSmallIcon(R.drawable.ic_stat_mail).setContentTitle(title).setContentText(text)
            .setCategory(NotificationCompat.CATEGORY_EMAIL).setPriority(NotificationCompat.PRIORITY_DEFAULT).setAutoCancel(true).setContentIntent(pi)
    }

    @SuppressLint("MissingPermission")
    private fun notifySafe(ctx: Context, tag: String, id: Int, n: Notification) { runCatching { nmc(ctx).notify(tag, id, n) } }
}
