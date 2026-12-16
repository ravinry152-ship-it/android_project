package com.example.farmerdegital.data.repository

import com.example.farmerdegital.data.models.Product
import com.example.farmerdegital.data.remote.RetrofitClient.productApi


class ProductRepository {

    suspend fun getProducts(): Result<List<Product>> {
        return try {
            Result.success(productApi.getProducts())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
