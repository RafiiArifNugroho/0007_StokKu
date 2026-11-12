package com.example.stokku.data.repository

import com.example.stokku.data.model.DashboardData
import com.example.stokku.data.remote.ApiService

class DashboardRepository(private val apiService: ApiService) {
    suspend fun getDashboard(): Result<DashboardData> {
        return try {
            val response = apiService.getDashboard()
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.data ?: throw Exception("Data kosong"))
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memuat dashboard"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
