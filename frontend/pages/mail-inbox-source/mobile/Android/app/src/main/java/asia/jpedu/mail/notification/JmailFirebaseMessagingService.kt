package asia.jpedu.mail.notification
import com.google.firebase.messaging.*
class JmailFirebaseMessagingService : FirebaseMessagingService() {
  override fun onMessageReceived(message: RemoteMessage) { if ((message.data["mail_id"]?.trim()?.toLongOrNull() ?: 0L) > 0L) MailNotificationDispatcher.dispatchFromPush(applicationContext, message.data) }
  override fun onNewToken(token: String) { token.trim().ifEmpty { return }.let { FcmDeviceSyncManager.onNewToken(applicationContext, it) } }
}
