package com.example.stokku.data.repository

import com.example.stokku.data.model.StockOut
import com.example.stokku.data.model.StockOutRequest
import com.example.stokku.data.remote.ApiService
import com.google.gson.JsonParser
import retrofit2.Response

class StockOutRepository(private val apiService: ApiService) {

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

    suspend fun getStockOuts(startDate: String? = null, endDate: String? = null): Result<List<StockOut>> {
        return try {
            val response = apiService.getStockOuts(startDate, endDate)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.data ?: emptyList())
            } else {
                Result.failure(Exception(getErrorMessage(response, "Gagal memuat barang keluar")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createStockOut(request: StockOutRequest): Result<Unit> {
        return try {
            val response = apiService.createStockOut(request)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(getErrorMessage(response, "Gagal mencatat barang keluar")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteStockOut(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteStockOut(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(getErrorMessage(response, "Gagal menghapus barang keluar")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
