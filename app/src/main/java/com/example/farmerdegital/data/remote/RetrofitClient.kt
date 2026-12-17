
package com.example.farmerdegital.data.remote

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val BASE_URL = "http://10.0.2.2:8000/api/"

    @Volatile
    var token: String? = null

    // Update Access Token ពេល Login ឬ Refresh ជោគជ័យ
    fun updateToken(newToken: String) {
        token = newToken
    }

    fun clearToken() {
        token = null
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

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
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
