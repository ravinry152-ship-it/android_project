
package com.example.farmerdegital.data.remote

import com.example.farmerdegital.data.models.RefreshTokenRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val BASE_URL = "http://10.0.2.2:8000/api/"

    @Volatile
    var token: String? = null
        private set

    @Volatile
    private var refreshToken: String? = null

    // ហៅពេល Refresh Token ជោគជ័យ ដើម្បីរក្សាទុក Token ថ្មីចូល DataStore
    @Volatile
    var onTokensRefreshed: (suspend (access: String, refresh: String?) -> Unit)? = null

    private val refreshLock = Any()

    // Update Access Token ពេល Login ឬ Refresh ជោគជ័យ
    fun updateToken(newToken: String) {
        token = newToken
    }

    // Update ទាំង Access និង Refresh Token
    fun updateTokens(access: String, refresh: String?) {
        token = access
        if (!refresh.isNullOrBlank()) {
            refreshToken = refresh
        }
    }

    fun clearToken() {
        token = null
        refreshToken = null
    }

    private val loggingInterceptor =
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
            redactHeader("Authorization")
        }

    private val authInterceptor = Interceptor { chain ->

        val requestBuilder = chain.request().newBuilder()

        token?.takeIf { it.isNotBlank() }?.let { currentToken ->
            requestBuilder.header(
                "Authorization",
                "Bearer $currentToken"
            )
        }

        chain.proceed(requestBuilder.build())
    }

    // Client ដោយឡែកសម្រាប់ Refresh ដើម្បីកុំឱ្យវិលជុំ (recursion) តាម authInterceptor
    private val refreshApi: AuthApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(
                OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build()
            )
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AuthApiService::class.java)
    }

    // ពេលទទួល 401 -> Refresh Token ហើយព្យាយាម Request ម្តងទៀត
    private val tokenAuthenticator = Authenticator { _: Route?, response: Response ->
        val failedRequest = response.request
        val authHeader = failedRequest.header("Authorization")

        // បើគ្មាន Token ឬបាន Retry ច្រើនដងហើយ -> ឈប់ (ការពារ Infinite Loop)
        if (authHeader == null || responseCount(response) >= 2) {
            return@Authenticator null
        }

        synchronized(refreshLock) {
            val requestToken = authHeader.removePrefix("Bearer ").trim()
            val currentToken = token

            // Thread ផ្សេងបាន Refresh រួចហើយ -> ប្រើ Token ថ្មីដោយមិន Refresh ម្តងទៀត
            if (!currentToken.isNullOrBlank() && currentToken != requestToken) {
                return@synchronized failedRequest.newBuilder()
                    .header("Authorization", "Bearer $currentToken")
                    .build()
            }

            val currentRefresh = refreshToken
            if (currentRefresh.isNullOrBlank()) {
                clearToken()
                return@synchronized null
            }

            val newAccess = runBlocking {
                try {
                    val refreshResponse = refreshApi.refreshToken(
                        RefreshTokenRequest(refresh = currentRefresh)
                    )
                    val body = refreshResponse.body()

                    if (refreshResponse.isSuccessful && body != null && body.access.isNotBlank()) {
                        val newRefresh = body.refresh
                            ?.takeIf { it.isNotBlank() }
                            ?: currentRefresh

                        updateTokens(body.access, newRefresh)
                        onTokensRefreshed?.invoke(body.access, newRefresh)

                        body.access
                    } else {
                        // Refresh Token ផុតកំណត់ ឬមិនត្រឹមត្រូវ -> លុបចោល
                        clearToken()
                        null
                    }
                } catch (e: Exception) {
                    // Network error: រក្សា Token ទុក ដើម្បីព្យាយាមម្តងទៀតពេលមាន Network
                    null
                }
            }

            if (newAccess.isNullOrBlank()) {
                null
            } else {
                failedRequest.newBuilder()
                    .header("Authorization", "Bearer $newAccess")
                    .build()
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .authenticator(tokenAuthenticator)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val authApi: AuthApiService by lazy {
        retrofit.create(AuthApiService::class.java)
    }

    val productApi: ProductApiService by lazy {
        retrofit.create(ProductApiService::class.java)
    }

    val farmerApi: FarmerApiService by lazy {
        retrofit.create(FarmerApiService::class.java)
    }
}
