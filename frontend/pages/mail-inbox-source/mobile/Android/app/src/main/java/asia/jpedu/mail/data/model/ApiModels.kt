package asia.jpedu.mail.data.model

import androidx.compose.runtime.Immutable
import com.google.gson.annotations.SerializedName

enum class AuthMode {
    ADMIN,
    ADDRESS_JWT,
    USER
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    PURE_BLACK
}

enum class DefaultMailView {
    HTML,
    TEXT
}

data class AppPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val defaultMailView: DefaultMailView = DefaultMailView.HTML,
    val pageSize: Int = 20
)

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
    val announcement: String? = null,
    @SerializedName("adminContact")
    val adminContact: String? = null,
    @SerializedName("minAddressLen")
    val minAddressLen: Int = 1,
    @SerializedName("maxAddressLen")
    val maxAddressLen: Int = 30,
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

data class NewAddressPublicRequest(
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
    val isUnread: Int? = null,
    @SerializedName("mail_state")
    val mailState: Int? = null
)

data class SendboxListResponse(
    val results: List<SendboxItemDto> = emptyList(),
    val count: Int = 0
)

data class SendboxItemDto(
    val id: Long = 0L,
    val address: String? = null,
    val raw: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null
)

data class SentMailItem(
    val id: Long,
    val fromAddress: String,
    val fromName: String = "",
    val toAddress: String,
    val toName: String = "",
    val subject: String,
    val snippet: String,
    val body: String,
    val isHtml: Boolean = false,
    val dateDisplay: String,
    val fullDateDisplay: String,
    val createdAtRaw: String,
    val rawContent: String,
    val isLocalOnly: Boolean = false
)

data class AdminStatisticsResponse(
    @SerializedName(value = "mailCount", alternate = ["mail_count"])
    val mailCount: Int = 0,
    @SerializedName(value = "addressCount", alternate = ["address_count"])
    val addressCount: Int = 0,
    @SerializedName(value = "sendMailCount", alternate = ["send_mail_count", "sendboxCount"])
    val sendMailCount: Int = 0,
    @SerializedName(value = "userCount", alternate = ["user_count"])
    val userCount: Int = 0,
    @SerializedName(value = "activeAddressCount7d", alternate = ["active_address_count_7d"])
    val activeAddressCount7d: Int? = null,
    @SerializedName(value = "activeAddressCount30d", alternate = ["active_address_count_30d"])
    val activeAddressCount30d: Int? = null
)
data class AdminStorageInfo(val used: Long, val limit: Long?, val plan: String?)

data class AddressSenderListResponse(
    val results: List<AddressSenderDto> = emptyList(),
    val count: Int = 0
)

data class AddressSenderDto(
    val id: Long = 0L,
    val address: String = "",
    val balance: Int = 0,
    val enabled: Int = 0
)

data class AddressSenderUpdateRequest(
    val address: String,
    val balance: Int,
    val enabled: Int,
    val address_id: Long
)

const val MAIL_STATE_NORMAL = 0
const val MAIL_STATE_TRASH = 1
const val MAIL_STATE_SPAM = 2

data class ReadStatusRequest(
    val isUnread: Boolean
)

data class MailStateRequest(
    val state: Int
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

data class DeviceRegisterRequest(val token: String, val platform: String = "android")
data class DeviceUnregisterRequest(val token: String)

data class GenericSuccessResponse(
    val success: Boolean = true,
    val status: String? = null,
    val message: String? = null
)

@Immutable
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

@Immutable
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
    val attachments: List<MailAttachment> = emptyList(),
    val mailState: Int = MAIL_STATE_NORMAL
)

data class LocalDraft(
    val fromAddress: String = "",
    val fromName: String = "",
    val toAddress: String = "",
    val toName: String = "",
    val subject: String = "",
    val body: String = "",
    val isHtml: Boolean = false,
    val updatedAtMillis: Long = 0L
)

data class AdminSettingsSlot<T>(
    val form: T? = null, val rawJson: String? = null, val revision: Long = 0L,
    val loading: Boolean = false, val refreshing: Boolean = false,
    val saving: Boolean = false, val error: String? = null
) {
    val loaded: Boolean get() = form != null && rawJson != null
    val busy: Boolean get() = loading || refreshing || saving
}

data class AdminUserSettingsForm(
    val enable: Boolean = false, val enableMailVerify: Boolean = false,
    val verifyMailSender: String = "", val enableMailAllowList: Boolean = false,
    val mailAllowList: List<String> = emptyList(), val maxAddressCount: Int = 5,
    val enableEmailCheckRegex: Boolean = false, val emailCheckRegex: String = ""
)

data class AdminAccountSettingsForm(
    val blockList: List<String> = emptyList(), val sendBlockList: List<String> = emptyList(),
    val verifiedAddressList: List<String> = emptyList(), val fromBlockList: List<String> = emptyList(),
    val noLimitSendAddressList: List<String> = emptyList(),
    val enableSubdomainMatch: Boolean = false, val passthroughKeys: List<String> = emptyList()
)

data class AdminIpBlacklistForm(
    val enabled: Boolean = false,
    val blacklist: List<String> = emptyList(),
    val asnBlacklist: List<String> = emptyList(),
    val fingerprintBlacklist: List<String> = emptyList(),
    val enableWhitelist: Boolean = false,
    val whitelist: List<String> = emptyList(),
    val enableDailyLimit: Boolean = false,
    val dailyRequestLimit: Int = 1000
)

data class AdminUserItemDto(
    val id: Long = 0L,
    val user_email: String? = null,
    val created_at: String? = null,
    val updated_at: String? = null,
    val role_text: String? = null,
    val address_count: Int = 0
)

data class AdminUsersPageResponse(
    val results: List<AdminUserItemDto> = emptyList(),
    val count: Int = 0
)

data class AdminCreateUserRequest(
    val email: String,
    val password: String
)

data class AdminResetUserPasswordRequest(
    val password: String
)

data class AdminBindUserAddressRequest(
    val user_id: Long,
    val address: String
)

data class AdminUserBoundAddressDto(
    val id: Long = 0L,
    val name: String = "",
    val mail_count: Int = 0,
    val send_count: Int = 0,
    val created_at: String? = null,
    val updated_at: String? = null
)

data class AdminUserBoundAddressesResponse(
    val results: List<AdminUserBoundAddressDto> = emptyList()
)

data class UserOpenSettingsResponse(
    val enable: Boolean = false,
    val enableMailVerify: Boolean = false
)

data class UserAuthRequest(
    val email: String,
    val password: String
)
