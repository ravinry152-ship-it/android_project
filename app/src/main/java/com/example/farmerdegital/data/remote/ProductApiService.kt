package com.example.farmerdegital.data.remote

import com.example.farmerdegital.data.models.CategoryItem
import com.example.farmerdegital.data.models.MessageResponse
import com.example.farmerdegital.data.models.Product
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ProductApiService {

    @GET("product/")
    suspend fun getProducts(): List<Product>

    @GET("my-product/")
    suspend fun getMyProduct(): List<Product>

    @GET("product/{id}/")
    suspend fun getProductById(
        @Path("id") id: Int
    ): Product

    @POST("product/")
    suspend fun postProduct(
        @Body product: Product
    ): Response<Product>

    @Multipart
    @POST("product/")
    suspend fun postProductMultipart(
        @Part("product_name") productName: RequestBody,
        @Part("farmer_id") farmerId: RequestBody,
        @Part("category") category: RequestBody,
        @Part("product_price") productPrice: RequestBody,
        @Part("product_description") productDescription: RequestBody,
        @Part("location") location: RequestBody,
        @Part("phone_number") phoneNumber: RequestBody,
        @Part("quantity") quantity: RequestBody,
        @Part productImage: MultipartBody.Part? = null
    ): Response<Product>

    @PUT("product/{id}/")
    suspend fun updateProduct(
        @Path("id") id: Int,
        @Body product: Product
    ): Response<Product>

    @DELETE("product/{id}/")
    suspend fun deleteProduct(
        @Path("id") id: Int
    ): Response<MessageResponse>


    @GET("category/")
    suspend fun getCategories(): List<CategoryItem>

    @GET("categories/")
    suspend fun getCategoriesPlural(): List<CategoryItem>
}

