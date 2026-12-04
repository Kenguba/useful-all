package asia.jpedu.mail.data.remote

import asia.jpedu.mail.data.model.AddressListResponse
import asia.jpedu.mail.data.model.AddressSettingsResponse
import asia.jpedu.mail.data.model.GenericSuccessResponse
import asia.jpedu.mail.data.model.MailItemDto
import asia.jpedu.mail.data.model.MailListResponse
import asia.jpedu.mail.data.model.NewAddressRequest
import asia.jpedu.mail.data.model.NewAddressResponse
import asia.jpedu.mail.data.model.OpenSettingsResponse
import asia.jpedu.mail.data.model.ReadStatusRequest
import asia.jpedu.mail.data.model.SendMailRequest
import asia.jpedu.mail.data.model.ShowPasswordResponse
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

    @GET("admin/show_password/{id}")
    suspend fun getAddressCredential(
        @Path("id") id: Long
    ): Response<ShowPasswordResponse>

    @GET("admin/mails")
    suspend fun getAdminMails(
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0,
        @Query("address") address: String? = null
    ): Response<MailListResponse>

    @GET("admin/mails/{id}")
    suspend fun getAdminMailDetail(
        @Path("id") id: Long
    ): Response<MailItemDto>

    @DELETE("admin/mails/{id}")
    suspend fun deleteAdminMail(
        @Path("id") id: Long
    ): Response<GenericSuccessResponse>

    // --- Address JWT APIs (Authorization: Bearer <jwt>) ---

    @GET("api/settings")
    suspend fun getAddressSettings(): Response<AddressSettingsResponse>

    @GET("api/mails")
    suspend fun getAddressMails(
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): Response<MailListResponse>

    @PATCH("api/mails/{id}/read")
    suspend fun updateMailReadStatus(
        @Path("id") id: Long,
        @Body request: ReadStatusRequest
    ): Response<GenericSuccessResponse>

    @DELETE("api/mails/{id}")
    suspend fun deleteAddressMail(
        @Path("id") id: Long
    ): Response<GenericSuccessResponse>

    @POST("api/send_mail")
    suspend fun sendMail(
        @Body request: SendMailRequest,
        @Header("Authorization") authorization: String? = null
    ): Response<GenericSuccessResponse>
}
