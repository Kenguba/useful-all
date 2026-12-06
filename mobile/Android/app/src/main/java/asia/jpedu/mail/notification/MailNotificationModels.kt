package asia.jpedu.mail.notification

enum class NoticeSource { POLL, FCM }

data class NoticePreview(val mailId: Long, val address: String, val sender: String, val subject: String)

data class IncomingMailNotice(val mailId: Long, val mailboxAddress: String, val sender: String, val subject: String, val receivedAtMillis: Long? = null) {
    val displaySender get() = sender.trim().ifBlank { "未知发件人" }.take(80)
    val displaySubject get() = subject.trim().ifBlank { "（无主题）" }.take(120)
    fun toPreview() = NoticePreview(mailId, mailboxAddress.trim(), displaySender, displaySubject)
}

data class ActiveNoticeRecord(val notificationId: Int, val isSummary: Boolean, val targetAddress: String?, val mailIds: Set<Long>, val previews: List<NoticePreview> = emptyList(), val overflow: Boolean = false)

sealed class DispatchResult {
    data object ShownSingle : DispatchResult()
    data class ShownSummary(val count: Int) : DispatchResult()
    data object NoNewMail : DispatchResult()
    data object SkippedDisabled : DispatchResult()
    data object SkippedNoPermission : DispatchResult()
    data object SkippedAccountMismatch : DispatchResult()
}

data class IncomingMailPushPayload(val mailId: Long, val address: String, val sender: String, val subject: String, val receivedAtMillis: Long? = null, val baseUrl: String? = null) {
    fun toNotice() = IncomingMailNotice(mailId, address, sender, subject, receivedAtMillis)
    companion object {
        fun parseFromDataMap(data: Map<String, String>): IncomingMailPushPayload? {
            val id = data["mail_id"]?.trim()?.toLongOrNull()?.takeIf { it > 0L } ?: return null
            return IncomingMailPushPayload(
                id, data["address"]?.trim().orEmpty(), data["sender"]?.trim().orEmpty(),
                data["subject"]?.trim().orEmpty(), data["received_at"]?.trim()?.toLongOrNull(),
                data["base_url"]?.trim()?.takeIf { it.isNotEmpty() }
            )
        }
    }
}

data class NotificationTapPayload(val accountKey: String, val targetMailbox: String?, val mailId: Long, val isSummary: Boolean)
