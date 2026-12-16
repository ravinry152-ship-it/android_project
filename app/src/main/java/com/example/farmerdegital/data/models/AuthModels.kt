package com.example.farmerdegital.data.models

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String, // បើ Login ប្រើ email ឱ្យកែជា val email: String
    val password: String
)

data class SignupRequest(
    val username: String,
    val email: String,
    val password: String
)

data class User(
    val id: String = "",
    val username: String = "",
    val location: String = "",
    val isVerified: Boolean = false
) {
//    val avatarUrl: Nothing?
}

data class AuthResponse(
    @SerializedName("access") val accessToken: String? = null,
    @SerializedName("refresh") val refreshToken: String? = null,
    @SerializedName("token") val token: String? = null,
    val message: String? = null
) {
    fun resolveToken(): String? = accessToken ?: token
}