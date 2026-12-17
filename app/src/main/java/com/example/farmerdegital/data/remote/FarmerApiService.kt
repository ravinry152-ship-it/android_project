package com.example.farmerdegital.data.remote

import com.example.farmerdegital.data.models.FarmerShop
import com.example.farmerdegital.data.models.FarmerStoreRequest
import com.example.farmerdegital.data.models.FarmerStoreResponse
import com.example.farmerdegital.data.models.MessageResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface FarmerApiService {

    // Authorization header is attached by RetrofitClient's authInterceptor.
    @GET("store/")
    suspend fun getStores(): Response<List<FarmerShop>>

    @POST("store/")
    suspend fun createStore(
        @Body request: FarmerStoreRequest
    ): Response<FarmerStoreResponse>

    @PUT("store/{id}/")
    suspend fun updateStore(
        @Path("id") id: Int,
        @Body request: FarmerStoreRequest
    ): Response<FarmerShop>

    @DELETE("store/{id}/")
    suspend fun deleteStore(
        @Path("id") id: Int
    ): Response<MessageResponse>
}