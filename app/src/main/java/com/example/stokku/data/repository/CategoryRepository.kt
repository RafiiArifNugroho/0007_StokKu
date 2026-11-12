package com.example.stokku.data.repository

import com.example.stokku.data.model.Category
import com.example.stokku.data.model.CategoryRequest
import com.example.stokku.data.remote.ApiService

class CategoryRepository(private val apiService: ApiService) {
    suspend fun getCategories(search: String? = null): Result<List<Category>> {
        return try {
            val response = apiService.getCategories(search)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.data ?: emptyList())
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memuat kategori"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createCategory(name: String, description: String?): Result<Unit> {
        return try {
            val response = apiService.createCategory(CategoryRequest(name, description))
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal menambah kategori"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateCategory(id: Int, name: String, description: String?): Result<Unit> {
        return try {
            val response = apiService.updateCategory(id, CategoryRequest(name, description))
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal mengubah kategori"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteCategory(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal menghapus kategori"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
