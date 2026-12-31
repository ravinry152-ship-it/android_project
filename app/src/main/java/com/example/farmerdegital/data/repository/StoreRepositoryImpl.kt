package com.example.farmerdegital.data.repository

import com.example.farmerdegital.data.models.FarmerShop
import com.example.farmerdegital.data.models.FarmerStoreRequest
import com.example.farmerdegital.data.remote.RetrofitClient.farmerApi
import com.google.gson.JsonParser
import retrofit2.Response

class StoreRepositoryImpl {

    suspend fun getStores(): Result<List<FarmerShop>> = runCatching {
        val response = farmerApi.getStores()
        if (response.isSuccessful) {
            response.body().orEmpty()
        } else {
            throw Exception(readError(response))
        }
    }

    suspend fun createStore(
        farmName: String,
        storeName: String,
        address: String,
        linkContect: String
    ): Result<FarmerShop> = runCatching {
        val response = farmerApi.createStore(
            FarmerStoreRequest(
                farmName = farmName,
                storeName = storeName,
                address = address,
                linkContect = linkContect
            )
        )
        if (response.isSuccessful) {
            response.body()?.store ?: throw Exception("Store not found in response")
        } else {
            throw Exception(readError(response))
        }
    }

    suspend fun updateStore(
        id: Int,
        farmName: String,
        storeName: String,
        address: String,
        linkContect: String
    ): Result<FarmerShop> = runCatching {
        val response = farmerApi.updateStore(
            id = id,
            request = FarmerStoreRequest(
                farmName = farmName,
                storeName = storeName,
                address = address,
                linkContect = linkContect
            )
        )
        if (response.isSuccessful) {
            response.body() ?: throw Exception("Store not found in response")
        } else {
            throw Exception(readError(response))
        }
    }

    suspend fun deleteStore(id: Int): Result<Unit> = runCatching {
        val response = farmerApi.deleteStore(id)
        if (!response.isSuccessful) {
            throw Exception(readError(response))
        }
    }

    private fun readError(response: Response<*>): String {
        val body = response.errorBody()?.string()?.takeIf { it.isNotBlank() }
            ?: return "Request failed (${response.code()})"

        return try {
            val json = JsonParser.parseString(body).asJsonObject
            val message = json.entrySet().firstNotNullOfOrNull { (_, value) ->
                when {
                    value.isJsonArray ->
                        value.asJsonArray.firstOrNull()
                            ?.takeIf { it.isJsonPrimitive }?.asString
                    value.isJsonPrimitive -> value.asString
                    else -> null
                }
            }
            message ?: "Request failed (${response.code()})"
        } catch (e: Exception) {
            body
        }
    }
}