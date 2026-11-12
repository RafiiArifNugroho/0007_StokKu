package com.example.stokku.data.repository

import com.example.stokku.data.model.StockIn
import com.example.stokku.data.model.StockInRequest
import com.example.stokku.data.remote.ApiService
import com.google.gson.JsonParser
import retrofit2.Response

class StockInRepository(private val apiService: ApiService) {

    private fun getErrorMessage(response: Response<*>, fallback: String): String {
        return try {
            val errorJson = response.errorBody()?.string()
            if (!errorJson.isNullOrBlank()) {
                val jsonObject = JsonParser.parseString(errorJson).asJsonObject
                if (jsonObject.has("message")) {
                    jsonObject.get("message").asString.ifBlank { fallback }
                } else {
                    fallback
                }
            } else {
                response.message().ifBlank { fallback }
            }
        } catch (e: Exception) {
            fallback
        }
    }

    suspend fun getStockIns(startDate: String? = null, endDate: String? = null): Result<List<StockIn>> {
        return try {
            val response = apiService.getStockIns(startDate, endDate)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.data ?: emptyList())
            } else {
                Result.failure(Exception(getErrorMessage(response, "Gagal memuat barang masuk")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createStockIn(request: StockInRequest): Result<Unit> {
        return try {
            val response = apiService.createStockIn(request)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(getErrorMessage(response, "Gagal mencatat barang masuk")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteStockIn(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteStockIn(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(getErrorMessage(response, "Gagal menghapus barang masuk").let { Exception(it) })
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
