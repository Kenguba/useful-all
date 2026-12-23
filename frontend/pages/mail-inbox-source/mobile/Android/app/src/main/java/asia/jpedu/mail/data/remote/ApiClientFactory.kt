package asia.jpedu.mail.data.remote

import android.util.Log
import asia.jpedu.mail.data.local.SessionData
import asia.jpedu.mail.data.model.AuthMode
import okhttp3.*
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

object ApiClientFactory {
    private val baseClient = OkHttpClient.Builder().connectionPool(ConnectionPool(5, 5, TimeUnit.MINUTES)).retryOnConnectionFailure(true).connectTimeout(20, TimeUnit.SECONDS).readTimeout(30, TimeUnit.SECONDS).writeTimeout(30, TimeUnit.SECONDS).build()
    private val warmed = ConcurrentHashMap.newKeySet<String>()

    fun warmUp(baseUrl: String) {
        val u = baseUrl.trim().trimEnd('/').ifBlank { SessionData.DEFAULT_BASE_URL }
        if (!warmed.add(u)) return
        runCatching { baseClient.newCall(Request.Builder().url("$u/open_api/settings").head().build()).enqueue(object : Callback { override fun onFailure(c: Call, e: IOException) = Unit; override fun onResponse(c: Call, r: Response) { runCatching { r.close() } } }) }
    }

    internal fun mapNetworkError(e: IOException): IOException {
        Log.w("JmailNet", e.message, e)
        return IOException(if (e is SocketTimeoutException) "网络连接超时，请检查网络后重试" else "网络连接失败，请检查网络后重试", e)
    }

    fun create(sessionProvider: () -> SessionData): JmailApiService {
        val currentBase = sessionProvider().baseUrl.trim().trimEnd('/')
            .ifBlank { SessionData.DEFAULT_BASE_URL }
        val normalizedBase = if (currentBase.endsWith("/")) currentBase else "$currentBase/"

        val authInterceptor = Interceptor { chain ->
            val session = sessionProvider()
            val original = chain.request()
            val builder = original.newBuilder()
                .header("x-lang", "zh")
                .header("Accept", "application/json")

            if (session.customAuth.isNotBlank()) {
                builder.header("x-custom-auth", session.customAuth.trim())
            }
            when (session.authMode) {
                AuthMode.ADMIN -> {
                    if (session.adminPassword.isNotBlank()) {
                        builder.header("x-admin-auth", session.adminPassword.trim())
                    }
                }
                AuthMode.ADDRESS_JWT -> {
                    if (session.addressJwt.isNotBlank()) {
                        builder.header("Authorization", "Bearer ${session.addressJwt.trim()}")
                    }
                }
                AuthMode.USER -> Unit
            }
            try {
                chain.proceed(builder.build())
            } catch (e: IOException) {
                if (chain.call().isCanceled()) throw e
                throw mapNetworkError(e)
            }
        }

        val okHttpClient = baseClient.newBuilder().addInterceptor(authInterceptor).build()

        return Retrofit.Builder()
            .baseUrl(normalizedBase)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(JmailApiService::class.java)
    }
}
