package com.example.stokku.data.repository

import com.example.stokku.data.model.Supplier
import com.example.stokku.data.model.SupplierRequest
import com.example.stokku.data.remote.ApiService

class SupplierRepository(private val apiService: ApiService) {
    suspend fun getSuppliers(search: String? = null): Result<List<Supplier>> {
        return try {
            val response = apiService.getSuppliers(search)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.data ?: emptyList())
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memuat supplier"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createSupplier(name: String, phone: String, email: String?, address: String?): Result<Unit> {
        return try {
            val response = apiService.createSupplier(SupplierRequest(name, phone, email, address))
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal menambah supplier"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateSupplier(id: Int, name: String, phone: String, email: String?, address: String?): Result<Unit> {
        return try {
            val response = apiService.updateSupplier(id, SupplierRequest(name, phone, email, address))
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal mengubah supplier"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteSupplier(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteSupplier(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal menghapus supplier"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
