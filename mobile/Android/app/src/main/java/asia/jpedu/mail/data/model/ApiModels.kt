package asia.jpedu.mail.data.model

import com.google.gson.annotations.SerializedName

enum class AuthMode {
    ADMIN,
    ADDRESS_JWT
}

data class OpenSettingsResponse(
    val title: String? = null,
    val prefix: String? = null,
    val domains: List<String> = emptyList(),
    @SerializedName("defaultDomains")
    val defaultDomains: List<String> = emptyList(),
    @SerializedName("enableMailReadStatus")
    val enableMailReadStatus: Boolean = false,
    @SerializedName("enableUserCreateEmail")
    val enableUserCreateEmail: Boolean = false,
    @SerializedName("enableUserDeleteEmail")
    val enableUserDeleteEmail: Boolean = false,
    val needAuth: Boolean = false
)

data class AddressSettingsResponse(
    val address: String? = null,
    @SerializedName("send_balance")
    val sendBalance: Int? = null,
    @SerializedName("new_address_token")
    val newAddressToken: String? = null
)

data class AddressListResponse(
    val results: List<AddressItemDto> = emptyList(),
    val count: Int = 0
)

data class AddressItemDto(
    val id: Long = 0L,
    val name: String = "",
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null,
    @SerializedName("mail_count")
    val mailCount: Int = 0,
    @SerializedName("send_count")
    val sendCount: Int = 0,
    val source: String? = null
)

data class NewAddressRequest(
    val enablePrefix: Boolean = true,
    val name: String,
    val domain: String
)

data class NewAddressResponse(
    val jwt: String? = null,
    val address: String? = null,
    @SerializedName("address_id")
    val addressId: Long? = null
)

data class ShowPasswordResponse(
    val jwt: String? = null
)

data class MailListResponse(
    val results: List<MailItemDto> = emptyList(),
    val count: Int = 0
)

data class MailItemDto(
    val id: Long = 0L,
    @SerializedName("message_id")
    val messageId: String? = null,
    val source: String? = null,
    val address: String? = null,
    val raw: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("is_unread")
    val isUnread: Int? = null
)

data class ReadStatusRequest(
    val isUnread: Boolean
)

data class SendMailRequest(
    @SerializedName("from_name")
    val fromName: String = "",
    @SerializedName("to_name")
    val toName: String = "",
    @SerializedName("to_mail")
    val toMail: String,
    val subject: String,
    @SerializedName("is_html")
    val isHtml: Boolean = false,
    val content: String
)

data class GenericSuccessResponse(
    val success: Boolean = true,
    val message: String? = null
)

data class MailAttachment(
    val filename: String,
    val mimeType: String,
    val sizeBytes: Int,
    val data: ByteArray
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is MailAttachment) return false
        return filename == other.filename && mimeType == other.mimeType && sizeBytes == other.sizeBytes
    }

    override fun hashCode(): Int {
        var result = filename.hashCode()
        result = 31 * result + mimeType.hashCode()
        result = 31 * result + sizeBytes
        return result
    }
}

data class ParsedMail(
    val id: Long,
    val recipientAddress: String,
    val senderName: String,
    val senderEmail: String,
    val toHeader: String,
    val ccHeader: String,
    val subject: String,
    val snippet: String,
    val textBody: String,
    val htmlBody: String?,
    val dateDisplay: String,
    val fullDateDisplay: String,
    val createdAtRaw: String,
    val isUnread: Boolean,
    val rawMime: String,
    val attachments: List<MailAttachment> = emptyList()
)

data class LocalDraft(
    val fromAddress: String = "",
    val toAddress: String = "",
    val subject: String = "",
    val body: String = "",
    val updatedAtMillis: Long = 0L
)
