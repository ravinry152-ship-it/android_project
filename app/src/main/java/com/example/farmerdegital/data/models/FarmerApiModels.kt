package com.example.farmerdegital.data.models
import com.google.gson.annotations.SerializedName

data class FarmerShop(
    @SerializedName("id")
    val id: Int = 0,

    @SerializedName("farm_name")
    val farmName: String = "",

    @SerializedName("store_name")
    val storeName: String = "",

    @SerializedName("address")
    val address: String = "",

    @SerializedName("created_at")
    val createdAt: String = "",

    @SerializedName("telegram_connect_token")
    val telegramConnectToken: String = "",

    @SerializedName("telegram_chat_id")
    val telegramChatId: String? = null,

    @SerializedName("telegram_connected")
    val telegramConnected: Boolean = false,
    @SerializedName("link_contect")
    val linkContect: String? = null,

    @SerializedName("user")
    val userId: Int = 0
)

data class FarmerStoreRequest(
    @SerializedName("farm_name")
    val farmName: String,

    @SerializedName("store_name")
    val storeName: String,

    @SerializedName("address")
    val address: String,

    @SerializedName("link_contect")
    val linkContect: String = ""
)

data class FarmerStoreResponse(
    @SerializedName("message")
    val message: String? = null,

    @SerializedName("store")
    val store: FarmerShop? = null
)

data class MessageResponse(
    @SerializedName("message")
    val message: String? = null
)