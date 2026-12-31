package com.example.farmerdegital.data.models

import com.google.gson.annotations.SerializedName

data class Product(
    val id: Int,

    @SerializedName("product_name")
    val productName: String,

    @SerializedName("product_price")
    val productPrice: String,

    @SerializedName("product_description")
    val productDescription: String,

    val quantity: Int,

    @SerializedName("product_image")
    val productImage: String?,

    @SerializedName("farmer_id")
    val farmerId: Int,

    @SerializedName("store_name")
    val storeName: String? = null,

    val category: Int,


    @SerializedName("location")
    val location: String,

    @SerializedName("phone_number")
    val phoneNumber: String,

    @SerializedName("link_contect")
    val linkContect: String? = null
) {

}

data class CategoryItem(
    @SerializedName(value = "id", alternate = ["pk", "category_id"])
    val id: Int = 0,

    @SerializedName(value = "name_kh", alternate = ["nameKh", "name_khmer", "kh_name", "name"])
    val nameKh: String? = null,

    @SerializedName(value = "name_en", alternate = ["nameEn", "english_name", "en_name"])
    val nameEn: String? = null
)