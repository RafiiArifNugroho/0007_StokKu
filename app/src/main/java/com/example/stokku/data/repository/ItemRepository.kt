package com.example.stokku.data.repository

import com.example.stokku.data.model.Item
import com.example.stokku.data.model.ItemRequest
import com.example.stokku.data.remote.ApiService

class ItemRepository(private val apiService: ApiService) {
    suspend fun getItems(search: String? = null, categoryId: Int? = null, status: String? = null): Result<List<Item>> {
        return try {
            val response = apiService.getItems(search, categoryId, status)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.data ?: emptyList())
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memuat barang"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getItemById(id: Int): Result<Item> {
        return try {
            val response = apiService.getItemById(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.data ?: throw Exception("Data kosong"))
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memuat detail barang"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createItem(request: ItemRequest): Result<Unit> {
        return try {
            val response = apiService.createItem(request)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal menambah barang"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateItem(id: Int, request: ItemRequest): Result<Unit> {
        return try {
            val response = apiService.updateItem(id, request)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal mengubah barang"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteItem(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteItem(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal menghapus barang"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
