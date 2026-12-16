
package com.example.farmerdegital.data.repository

import com.example.farmerdegital.data.local.TokenManager
import com.example.farmerdegital.data.models.AuthResponse
import com.example.farmerdegital.data.models.LoginRequest
import com.example.farmerdegital.data.models.SignupRequest
import com.example.farmerdegital.data.models.RefreshTokenRequest
import com.example.farmerdegital.data.remote.AuthApiService
import com.example.farmerdegital.data.remote.RetrofitClient

class AuthRepositoryImpl(
    private val authApi: AuthApiService = RetrofitClient.authApi,
    private val tokenManager: TokenManager
) {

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
                RetrofitClient.updateToken(accessToken)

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

                RetrofitClient.updateToken(accessToken)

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
                    RetrofitClient.updateToken(result.access)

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
