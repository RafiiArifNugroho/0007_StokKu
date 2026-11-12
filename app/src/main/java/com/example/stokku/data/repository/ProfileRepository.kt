package com.example.stokku.data.repository

import com.example.stokku.data.model.ChangePasswordRequest
import com.example.stokku.data.model.UpdateUserRequest
import com.example.stokku.data.model.User
import com.example.stokku.data.remote.ApiService

class ProfileRepository(private val apiService: ApiService) {
    suspend fun getProfile(): Result<User> {
        return try {
            val response = apiService.getProfile()
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.data ?: throw Exception("Data kosong"))
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memuat profil"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProfile(name: String, email: String): Result<User> {
        return try {
            val response = apiService.updateProfile(UpdateUserRequest(name, email, null, null))
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.data ?: throw Exception("Data kosong"))
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memperbarui profil"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun changePassword(oldPassword: String?, newPassword: String): Result<Unit> {
        return try {
            val response = apiService.changePassword(ChangePasswordRequest(oldPassword, newPassword))
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal mengubah password"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
