
package com.example.farmerdegital.data.remote

import com.example.farmerdegital.data.models.AuthResponse
import com.example.farmerdegital.data.models.LoginRequest
import com.example.farmerdegital.data.models.RefreshTokenRequest
import com.example.farmerdegital.data.models.RefreshTokenResponse
import com.example.farmerdegital.data.models.SendOtpRequest
import com.example.farmerdegital.data.models.SendOtpResponse
import com.example.farmerdegital.data.models.SignupRequest
import com.example.farmerdegital.data.models.User
import com.example.farmerdegital.data.models.VerifyOtpRequest
import com.example.farmerdegital.data.models.VerifyResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApiService {

    @POST("login/")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @POST("signup/")
    suspend fun signup(
        @Body request: SignupRequest
    ): Response<AuthResponse>

    // Refresh Access Token
    @POST("token/refresh/")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequest
    ): Response<RefreshTokenResponse>


    @POST("send_otp/")
    suspend fun sendOtp(
        @Body request: SendOtpRequest
    ): Response<SendOtpResponse>

    @POST("verify_otp/")
    suspend fun verifyOtp(
        @Body request: VerifyOtpRequest
    ): Response<VerifyResponse>



    interface UserApiService {
        @GET("profile/") // កែតាម endpoint ពិតរបស់អ្នក
        suspend fun getCurrentUser(
            @Header("Authorization") token: String? = null
        ): User
    }




}
