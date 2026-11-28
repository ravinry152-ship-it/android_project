package com.example.farmerdegital.data.repository


import com.example.farmerdegital.data.models.AuthResponse
import com.example.farmerdegital.data.models.LoginRequest
import com.example.farmerdegital.data.models.SignupRequest
import com.example.farmerdegital.data.remote.AuthApiService
import com.example.farmerdegital.data.remote.RetrofitClient

class AuthRepositoryImpl(
    private val authApi: AuthApiService = RetrofitClient.authApi
) {
    suspend fun login(email: String, password: String): Result<AuthResponse> {
        return try {
            val response = authApi.login(
                LoginRequest(
                    email = email,
                    password = password
                )
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                body.resolveToken()?.let { RetrofitClient.token = it }
                Result.success(body)
            } else {
                val errMsg = response.errorBody()?.string()?.takeIf { it.isNotBlank() }
                    ?: "Login failed (${response.code()})"
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signup(username: String, email: String, password: String): Result<AuthResponse> {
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
                body.resolveToken()?.let { RetrofitClient.token = it }
                Result.success(body)
            } else {
                val errMsg = response.errorBody()?.string()?.takeIf { it.isNotBlank() }
                    ?: "Signup failed (${response.code()})"
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}