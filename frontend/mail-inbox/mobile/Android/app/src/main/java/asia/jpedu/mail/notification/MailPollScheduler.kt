package asia.jpedu.mail.notification

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit

object MailPollScheduler {
    const val UNIQUE_WORK_NAME = "jmail_mail_poll"
    fun sync(ctx: Context, loggedIn: Boolean, enabled: Boolean) {
        val app = ctx.applicationContext
        if (!loggedIn || !enabled) { cancel(app); return }
        val req = PeriodicWorkRequestBuilder<MailPollWorker>(15L, TimeUnit.MINUTES)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setInitialDelay(15L, TimeUnit.MINUTES)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1L, TimeUnit.MINUTES).build()
        runCatching { WorkManager.getInstance(app).enqueueUniquePeriodicWork(UNIQUE_WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, req) }
    }
    fun cancel(ctx: Context) { runCatching { WorkManager.getInstance(ctx.applicationContext).cancelUniqueWork(UNIQUE_WORK_NAME) } }
}
