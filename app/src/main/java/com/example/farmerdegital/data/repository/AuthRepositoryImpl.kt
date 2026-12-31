
package com.example.farmerdegital.data.repository

import com.example.farmerdegital.data.local.TokenManager
import com.example.farmerdegital.data.models.AuthResponse
import com.example.farmerdegital.data.models.LoginRequest
import com.example.farmerdegital.data.models.SignupRequest
import com.example.farmerdegital.data.models.RefreshTokenRequest
import com.example.farmerdegital.data.models.SendOtpRequest
import com.example.farmerdegital.data.models.SendOtpResponse
import com.example.farmerdegital.data.models.VerifyOtpRequest
import com.example.farmerdegital.data.models.VerifyResponse
import com.example.farmerdegital.data.remote.AuthApiService
import com.example.farmerdegital.data.remote.RetrofitClient

class AuthRepositoryImpl(
    private val authApi: AuthApiService = RetrofitClient.authApi,
    private val tokenManager: TokenManager
) {

    init {
        // ពេល Auto Refresh ជោគជ័យ រក្សាទុក Token ថ្មីចូល DataStore
        RetrofitClient.onTokensRefreshed = { access, refresh ->
            if (!refresh.isNullOrBlank()) {
                tokenManager.saveTokens(
                    access = access,
                    refresh = refresh
                )
            }
        }
    }

    // ================= LOGIN =================

    suspend fun login(
        email: String,
        password: String
    ): Result<AuthResponse> {

        return try {
            val response = authApi.login(
                LoginRequest(
                    email = email,
                    password = password
                )
            )

            val body = response.body()

            if (response.isSuccessful && body != null) {

                val accessToken = body.resolveToken()
                    ?: return Result.failure(
                        Exception("Access token not found")
                    )

                val refreshToken = body.refreshToken
                    ?.takeIf { it.isNotBlank() }
                    ?: return Result.failure(
                        Exception("Refresh token not found")
                    )

                // Save to DataStore
                tokenManager.saveTokens(
                    access = accessToken,
                    refresh = refreshToken
                )

                // Update Retrofit Token
                RetrofitClient.updateTokens(accessToken, refreshToken)

                Result.success(body)

            } else {
                val errMsg = response.errorBody()
                    ?.string()
                    ?.takeIf { it.isNotBlank() }
                    ?: "Login failed (${response.code()})"

                Result.failure(Exception(errMsg))
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ================= SIGNUP =================

    suspend fun signup(
        username: String,
        email: String,
        password: String
    ): Result<AuthResponse> {

        return try {
            val response = authApi.signup(
                SignupRequest(
                    username = username,
                    email = email,
                    password = password
                )
            )

            val body = response.body()

            if (response.isSuccessful && body != null) {

                val accessToken = body.resolveToken()
                    ?: return Result.failure(
                        Exception("Access token not found")
                    )

                val refreshToken = body.refreshToken
                    ?.takeIf { it.isNotBlank() }
                    ?: return Result.failure(
                        Exception("Refresh token not found")
                    )

                tokenManager.saveTokens(
                    access = accessToken,
                    refresh = refreshToken
                )

                RetrofitClient.updateTokens(accessToken, refreshToken)

                Result.success(body)

            } else {
                val errMsg = response.errorBody()
                    ?.string()
                    ?.takeIf { it.isNotBlank() }
                    ?: "Signup failed (${response.code()})"

                Result.failure(Exception(errMsg))
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ================= SEND OTP =================

    suspend fun sendOtp(email: String): Result<SendOtpResponse> {
        return try {
            val response = authApi.sendOtp(SendOtpRequest(email = email))
            val body = response.body()

            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                val errMsg = response.errorBody()
                    ?.string()
                    ?.takeIf { it.isNotBlank() }
                    ?: "Failed to send OTP (${response.code()})"

                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    // ================= VERIFY OTP =================

    suspend fun verifyOtp(email: String, otp: String): Result<VerifyResponse> {
        return try {
            val response = authApi.verifyOtp(
                VerifyOtpRequest(otp = otp, email = email)
            )

            if (!response.isSuccessful) {
                val errMsg = response.errorBody()
                    ?.string()
                    ?.takeIf { it.isNotBlank() }
                    ?: "OTP verification failed (${response.code()})"
                android.util.Log.e("AuthRepo", "verifyOtp failed: $errMsg")
                return Result.failure(Exception(errMsg))
            }

            val body = response.body()
                ?: return Result.failure(Exception("Empty verify_otp response body"))

            val accessToken = body.resolveToken()
                ?.takeIf { it.isNotBlank() }
                ?: return Result.failure(
                    Exception("Access token not found in verify_otp response: $body")
                )

            val refreshToken = body.resolveRefreshToken()
                ?.takeIf { it.isNotBlank() }
                ?: tokenManager.getRefreshToken().orEmpty()

            tokenManager.saveTokens(
                access = accessToken,
                refresh = refreshToken
            )
            RetrofitClient.updateTokens(accessToken, refreshToken)

            android.util.Log.d(
                "AuthRepo",
                "verifyOtp saved tokens: access=${accessToken.take(10)} refresh=${refreshToken.take(10)}"
            )
            Result.success(body)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.e("AuthRepo", "verifyOtp exception", e)
            Result.failure(e)
        }
    }
    // ================= LOGOUT =================

    suspend fun logout() {
        tokenManager.clearTokens()
        RetrofitClient.clearToken()
    }

    // ================= RESTORE SESSION =================

    suspend fun restoreSession(): Boolean {

        return try {

            val refreshToken = tokenManager.getRefreshToken()
                ?.takeIf { it.isNotBlank() }
                ?: return false

            val response = authApi.refreshToken(
                RefreshTokenRequest(
                    refresh = refreshToken
                )
            )

            if (response.isSuccessful) {

                val result = response.body()

                if (result != null && result.access.isNotBlank()) {

                    val newRefresh = result.refresh
                        ?.takeIf { it.isNotBlank() }
                        ?: refreshToken

                    // Save new tokens
                    tokenManager.saveTokens(
                        access = result.access,
                        refresh = newRefresh
                    )

                    // Update Retrofit Token
                    RetrofitClient.updateTokens(result.access, newRefresh)

                    return true
                }
            }

            // Invalid or expired refresh token
            tokenManager.clearTokens()
            RetrofitClient.clearToken()

            false

        } catch (e: Exception) {

            // Network error: keep saved tokens
            // Do not clear tokens when network is unavailable
            false
        }
    }
}
