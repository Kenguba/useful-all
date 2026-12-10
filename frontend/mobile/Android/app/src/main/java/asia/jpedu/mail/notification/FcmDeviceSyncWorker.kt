package asia.jpedu.mail.notification
import android.content.Context
import androidx.work.*
import kotlinx.coroutines.CancellationException
class FcmDeviceSyncWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
  override suspend fun doWork(): Result = try { FcmDeviceSyncManager.runWork(applicationContext, runAttemptCount) } catch (e: CancellationException) { throw e } catch (_: Throwable) { if (runAttemptCount < 5) Result.retry() else Result.success() }
}
