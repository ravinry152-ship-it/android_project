package com.example.farmerdegital.data.remote


import com.google.gson.annotations.SerializedName

data class RefreshRequest(
    @SerializedName("refresh")
    val refresh: String
)

data class TokenResponse(
    @SerializedName("access")
    val access: String,

    @SerializedName("refresh")
    val refresh: String? = null
)
