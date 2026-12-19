package com.example.farmerdegital.data.models

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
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
)

data class AuthResponse(
    @SerializedName("access") val accessToken: String? = null,
    @SerializedName("refresh") val refreshToken: String? = null,
    @SerializedName("token") val token: String? = null,
    val message: String? = null
) {
    fun resolveToken(): String? = accessToken ?: token
}

data class SendOtpRequest(
    @SerializedName("email")
    val email: String
)

data class SendOtpResponse(
    @SerializedName("message")
    val message: String? = null
)

data class VerifyOtpRequest(
    @SerializedName("otp")
    val otp: String,
    @SerializedName("email")
    val email: String? = null
)

data class TokenPayload(
    @SerializedName(value = "access", alternate = ["access_token", "token", "jwt"])
    val accessToken: String? = null,
    @SerializedName(value = "refresh", alternate = ["refresh_token"])
    val refreshToken: String? = null
)

data class VerifyResponse(
    @SerializedName("message")
    val message: String? = null,
    @SerializedName(value = "access", alternate = ["access_token", "jwt"])
    val accessToken: String? = null,
    @SerializedName(value = "refresh", alternate = ["refresh_token"])
    val refreshToken: String? = null,
    @SerializedName("token")
    val token: String? = null,
    @SerializedName("tokens")
    val tokens: TokenPayload? = null,
    @SerializedName("data")
    val data: TokenPayload? = null
) {
    fun resolveToken(): String? =
        accessToken
            ?: token
            ?: tokens?.accessToken
            ?: data?.accessToken

    fun resolveRefreshToken(): String? =
        refreshToken
            ?: tokens?.refreshToken
            ?: data?.refreshToken
}