package asia.jpedu.mail.data.remote

import asia.jpedu.mail.data.model.AddressListResponse
import asia.jpedu.mail.data.model.AddressSenderListResponse
import asia.jpedu.mail.data.model.AddressSenderUpdateRequest
import asia.jpedu.mail.data.model.AdminBindUserAddressRequest
import asia.jpedu.mail.data.model.AdminCreateUserRequest
import asia.jpedu.mail.data.model.AdminResetUserPasswordRequest
import asia.jpedu.mail.data.model.AdminUserBoundAddressesResponse
import asia.jpedu.mail.data.model.AdminUsersPageResponse
import asia.jpedu.mail.data.model.AddressSettingsResponse
import asia.jpedu.mail.data.model.AdminStatisticsResponse
import asia.jpedu.mail.data.model.DeviceRegisterRequest
import asia.jpedu.mail.data.model.DeviceUnregisterRequest
import asia.jpedu.mail.data.model.GenericSuccessResponse
import asia.jpedu.mail.data.model.MailItemDto
import asia.jpedu.mail.data.model.MailListResponse
import asia.jpedu.mail.data.model.MailStateRequest
import asia.jpedu.mail.data.model.NewAddressPublicRequest
import asia.jpedu.mail.data.model.NewAddressRequest
import asia.jpedu.mail.data.model.NewAddressResponse
import asia.jpedu.mail.data.model.OpenSettingsResponse
import asia.jpedu.mail.data.model.ReadStatusRequest
import asia.jpedu.mail.data.model.SendMailRequest
import asia.jpedu.mail.data.model.SendboxListResponse
import asia.jpedu.mail.data.model.ShowPasswordResponse
import asia.jpedu.mail.data.model.UserAuthRequest
import asia.jpedu.mail.data.model.UserOpenSettingsResponse
import com.google.gson.JsonObject
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface JmailApiService {

    @GET("open_api/settings")
    suspend fun getOpenSettings(): Response<OpenSettingsResponse>

    // --- User Account APIs (/user_api) ---

    @GET("user_api/open_settings")
    suspend fun getUserOpenSettings(): Response<UserOpenSettingsResponse>

    @POST("user_api/register")
    suspend fun registerUser(@Body request: UserAuthRequest): Response<GenericSuccessResponse>

    @POST("user_api/login")
    suspend fun loginUser(@Body request: UserAuthRequest): Response<ShowPasswordResponse>

    @GET("user_api/bind_address")
    suspend fun getUserBoundAddresses(
        @Header("Authorization") authorization: String
    ): Response<AdminUserBoundAddressesResponse>

    @GET("user_api/bind_address_jwt/{address_id}")
    suspend fun getUserBoundAddressJwt(
        @Path("address_id") addressId: Long,
        @Header("Authorization") authorization: String
    ): Response<ShowPasswordResponse>

    // --- Admin APIs (x-admin-auth) ---

    @GET("admin/address")
    suspend fun getAdminAddresses(
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0,
        @Query("query") query: String? = null
    ): Response<AddressListResponse>

    @POST("admin/new_address")
    suspend fun createAdminAddress(
        @Body request: NewAddressRequest
    ): Response<NewAddressResponse>

    @DELETE("admin/delete_address/{id}")
    suspend fun deleteAdminAddress(
        @Path("id") id: Long
    ): Response<GenericSuccessResponse>

    @DELETE("admin/clear_inbox/{id}")
    suspend fun clearAdminInbox(
        @Path("id") id: Long
    ): Response<GenericSuccessResponse>

    @DELETE("admin/clear_sent_items/{id}")
    suspend fun clearAdminSentItems(
        @Path("id") id: Long
    ): Response<GenericSuccessResponse>

    @GET("admin/show_password/{id}")
    suspend fun getAddressCredential(
        @Path("id") id: Long
    ): Response<ShowPasswordResponse>

    @GET("admin/mails")
    suspend fun getAdminMails(
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0,
        @Query("address") address: String? = null,
        @Query("state") state: String? = null
    ): Response<MailListResponse>

    @GET("admin/mails/{id}")
    suspend fun getAdminMailDetail(
        @Path("id") id: Long
    ): Response<MailItemDto>

    @DELETE("admin/mails/{id}")
    suspend fun deleteAdminMail(
        @Path("id") id: Long
    ): Response<GenericSuccessResponse>

    @GET("admin/mails_unknow")
    suspend fun getAdminUnknownMails(
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): Response<MailListResponse>

    @GET("admin/sendbox")
    suspend fun getAdminSendbox(
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0,
        @Query("address") address: String? = null
    ): Response<SendboxListResponse>

    @DELETE("admin/sendbox/{id}")
    suspend fun deleteAdminSendboxItem(
        @Path("id") id: Long
    ): Response<GenericSuccessResponse>

    @GET("admin/statistics")
    suspend fun getAdminStatistics(): Response<AdminStatisticsResponse>
    @GET("admin/db_version") suspend fun getAdminDbVersion(): Response<JsonObject>
    @GET("admin/config/d1_storage_plan") suspend fun getAdminStoragePlan(): Response<JsonObject>

    @GET("admin/address_sender")
    suspend fun getAdminAddressSenders(
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0,
        @Query("address") address: String? = null
    ): Response<AddressSenderListResponse>

    @POST("admin/address_sender")
    suspend fun updateAdminAddressSender(
        @Body request: AddressSenderUpdateRequest
    ): Response<GenericSuccessResponse>

    @GET("admin/user_settings") suspend fun getAdminUserSettings(): Response<JsonObject>
    @POST("admin/user_settings") suspend fun updateAdminUserSettings(@Body body: JsonObject): Response<GenericSuccessResponse>
    @GET("admin/account_settings") suspend fun getAdminAccountSettings(): Response<JsonObject>
    @POST("admin/account_settings") suspend fun updateAdminAccountSettings(@Body body: JsonObject): Response<GenericSuccessResponse>
    @GET("admin/ip_blacklist/settings") suspend fun getAdminIpBlacklistSettings(): Response<JsonObject>
    @POST("admin/ip_blacklist/settings") suspend fun updateAdminIpBlacklistSettings(@Body body: JsonObject): Response<GenericSuccessResponse>

    @GET("admin/users")
    suspend fun getAdminUsers(
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0,
        @Query("query") query: String? = null
    ): Response<AdminUsersPageResponse>

    @POST("admin/users")
    suspend fun createAdminUser(@Body body: AdminCreateUserRequest): Response<GenericSuccessResponse>

    @POST("admin/users/{user_id}/reset_password")
    suspend fun resetAdminUserPassword(
        @Path("user_id") userId: Long,
        @Body body: AdminResetUserPasswordRequest
    ): Response<GenericSuccessResponse>

    @GET("admin/users/bind_address/{user_id}")
    suspend fun getAdminUserBoundAddresses(@Path("user_id") userId: Long): Response<AdminUserBoundAddressesResponse>

    @POST("admin/users/bind_address")
    suspend fun bindAdminUserAddress(@Body body: AdminBindUserAddressRequest): Response<GenericSuccessResponse>

    @DELETE("admin/users/{user_id}")
    suspend fun deleteAdminUser(@Path("user_id") userId: Long): Response<GenericSuccessResponse>

    // --- Address JWT / Public APIs (Authorization: Bearer <jwt>) ---

    @POST("api/new_address")
    suspend fun createPublicAddress(
        @Body request: NewAddressPublicRequest
    ): Response<NewAddressResponse>

    @DELETE("api/delete_address")
    suspend fun deleteCurrentAddress(): Response<GenericSuccessResponse>

    @GET("api/settings")
    suspend fun getAddressSettings(): Response<AddressSettingsResponse>

    @GET("api/mails")
    suspend fun getAddressMails(
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0,
        @Query("state") state: String? = null
    ): Response<MailListResponse>

    @GET("api/mail/{id}")
    suspend fun getAddressMailDetail(
        @Path("id") id: Long
    ): Response<MailItemDto>

    @PATCH("api/mails/{id}/read")
    suspend fun updateMailReadStatus(
        @Path("id") id: Long,
        @Body request: ReadStatusRequest
    ): Response<GenericSuccessResponse>

    @PATCH("api/mails/{id}/state")
    suspend fun updateMailState(
        @Path("id") id: Long,
        @Body request: MailStateRequest
    ): Response<GenericSuccessResponse>

    @DELETE("api/mails/{id}")
    suspend fun deleteAddressMail(
        @Path("id") id: Long
    ): Response<GenericSuccessResponse>

    @GET("api/sendbox")
    suspend fun getAddressSendbox(
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): Response<SendboxListResponse>

    @DELETE("api/sendbox/{id}")
    suspend fun deleteAddressSendboxItem(
        @Path("id") id: Long
    ): Response<GenericSuccessResponse>

    @POST("api/request_send_mail_access")
    suspend fun requestSendMailAccess(
        @Body body: Map<String, String> = emptyMap()
    ): Response<GenericSuccessResponse>

    @POST("api/send_mail")
    suspend fun sendMail(
        @Body request: SendMailRequest,
        @Header("Authorization") authorization: String? = null
    ): Response<GenericSuccessResponse>

    @POST("api/devices/register") suspend fun registerDevice(@Body r: DeviceRegisterRequest): Response<ResponseBody>
    @POST("api/devices/unregister") suspend fun unregisterDevice(@Body r: DeviceUnregisterRequest): Response<ResponseBody>
}
