package com.example.farmerdegital.data.remote

import com.example.farmerdegital.data.models.Product
import retrofit2.http.GET

interface ProductApiService {

    // Authorization header is attached by RetrofitClient's authInterceptor.
    @GET("product/")
    suspend fun getProducts(): List<Product>
}