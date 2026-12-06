package asia.jpedu.mail.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import asia.jpedu.mail.data.local.SessionStore
import asia.jpedu.mail.data.model.AuthMode
import asia.jpedu.mail.data.model.MAIL_STATE_NORMAL
import asia.jpedu.mail.data.parser.MimeMailParser
import asia.jpedu.mail.data.remote.ApiClientFactory
import kotlinx.coroutines.CancellationException

class MailPollWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        return try {
        val store = SessionStore(applicationContext)
        var s = store.loadSession()
        if (!s.isLoggedIn || (SessionStore.hasCanonicalAccountKey(s) && !store.isAccountNotifEnabled(SessionStore.accountKey(s)))) {
            MailPollScheduler.cancel(applicationContext)
            return Result.success()
        }
        val api = ApiClientFactory.create { s }
        if (s.authMode == AuthMode.ADDRESS_JWT && s.currentAddress.isBlank()) {
            val origJwt = s.addressJwt
            val cfg = api.getAddressSettings()
            if (cfg.code() in 401..403) return Result.success()
                if (!cfg.isSuccessful) return retry()
            val addr = cfg.body()?.address?.trim().orEmpty().ifBlank { return Result.success() }
            val cur = store.loadSession()
            if (cur.authMode != AuthMode.ADDRESS_JWT || cur.addressJwt != origJwt) return Result.success()
            s = cur.copy(currentAddress = addr, addressJwt = cfg.body()?.newAddressToken?.trim()?.ifBlank { null } ?: cur.addressJwt)
            store.saveSession(s); store.upsertSavedAccount(s)
        }
        val key = SessionStore.accountKey(s)
        if (!store.isAccountNotifEnabled(key)) { MailPollScheduler.cancel(applicationContext); return Result.success() }
        val res = if (s.authMode == AuthMode.ADMIN) api.getAdminMails(20, 0) else api.getAddressMails(20, 0)
        if (res.code() in 401..403) return Result.success()
        val body = res.body()
        if (!res.isSuccessful || body == null) return retry()
        val valid = body.results.filter { it.id > 0L && (it.mailState ?: MAIL_STATE_NORMAL) == MAIL_STATE_NORMAL }
        val maxId = valid.maxOfOrNull { it.id } ?: 0L
        val wm = store.getMailWatermark(key)
        if (wm < 0L) { store.setMailWatermark(key, maxId); return Result.success() }
        MailNotificationDispatcher.dismissForReadMails(applicationContext, key, valid.filter { it.isUnread == 0 }.map { it.id }.toSet())
        val fresh = valid.filter { it.id > wm && (it.isUnread == null || it.isUnread == 1) }
        if (fresh.isEmpty()) { if (maxId > wm) store.setMailWatermark(key, maxId); return Result.success() }
        val ovf = valid.size >= 20 && (valid.minOfOrNull { it.id } ?: 0L) > wm + 1 && (body.count == 0 || valid.size < body.count)
        val notices = fresh.map { d ->
            val p = MimeMailParser.parse(d)
            IncomingMailNotice(d.id, d.address?.trim()?.ifBlank { null } ?: p.recipientAddress.ifBlank { s.currentAddress }, p.senderName.ifBlank { p.senderEmail }, p.subject)
        }
        MailNotificationDispatcher.dispatchIncoming(applicationContext, key, notices, NoticeSource.POLL, maxId, ovf)
        Result.success()
    } catch (e: CancellationException) {
        throw e
        } catch (t: Throwable) {
            retry()
        }
    }
    private fun retry() = if (runAttemptCount < 3) Result.retry() else Result.failure()
}
