package com.example.farmerdegital.data.remote

import com.example.farmerdegital.data.models.AuthResponse
import com.example.farmerdegital.data.models.LoginRequest
import com.example.farmerdegital.data.models.SignupRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {

    @POST("login/")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("signup/")
    suspend fun signup(@Body request: SignupRequest): Response<AuthResponse>
}