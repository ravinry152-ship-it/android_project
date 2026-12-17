package com.example.farmerdegital.data.repository

import com.example.farmerdegital.data.models.Product
import com.example.farmerdegital.data.models.MessageResponse
import com.example.farmerdegital.data.remote.RetrofitClient.productApi
import okhttp3.MultipartBody
import okhttp3.RequestBody

import retrofit2.Response

class ProductRepository {

    // GET
    suspend fun getProducts(): Result<List<Product>> {
        return try {
            Result.success(productApi.getProducts())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMyProduct(): Result<List<Product>> = runCatching {
        productApi.getMyProduct()
    }

    suspend fun getProductById(id: Int): Result<Product> = runCatching {
        productApi.getProductById(id)
    }

    // POST
    suspend fun postProduct(product: Product): Result<Response<Product>> {
        return try {
            Result.success(productApi.postProduct(product))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // PUT
    suspend fun updateProduct(
        id: Int,
        product: Product
    ): Result<Response<Product>> {
        return try {
            Result.success(productApi.updateProduct(id, product))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // DELETE
    suspend fun deleteProduct(
        id: Int
    ): Result<Response<MessageResponse>> {
        return try {
            Result.success(productApi.deleteProduct(id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    suspend fun postProductMultipart(
        productName: RequestBody,
        farmerId: RequestBody,
        category: RequestBody,
        productPrice: RequestBody,
        productDescription: RequestBody,
        location: RequestBody,
        phoneNumber: RequestBody,
        quantity: RequestBody,
        productImage: MultipartBody.Part? = null
    ): Response<Product> {
        return productApi.postProductMultipart(
            productName = productName,
            farmerId = farmerId,
            category = category,
            productPrice = productPrice,
            productDescription = productDescription,
            location = location,
            phoneNumber = phoneNumber,
            quantity = quantity,
            productImage = productImage
        )
    }
}