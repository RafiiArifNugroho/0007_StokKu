package com.example.stokku.data.repository

import com.example.stokku.data.local.ReportFileManager
import com.example.stokku.data.model.ReportResponse
import com.example.stokku.data.remote.ApiService
import java.io.File

class ReportRepository(private val apiService: ApiService, private val reportFileManager: ReportFileManager) {
    suspend fun getReport(type: String, startDate: String? = null, endDate: String? = null): Result<ReportResponse> {
        return try {
            val response = apiService.getReport(type, startDate, endDate)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.data ?: throw Exception("Data kosong"))
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memuat laporan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun exportReportToCsv(reportResponse: ReportResponse): Result<File> {
        return try {
            val headers = when (reportResponse.reportType) {
                "stock" -> listOf("ID", "SKU", "Nama Barang", "Kategori", "Supplier", "Satuan", "Stok", "Min Stok", "Harga Jual")
                "stock-in", "stock-out" -> listOf("ID", "Nama Barang", "Jumlah", "Satuan", "Tanggal", "Catatan", "Pengguna")
                "valuation" -> listOf("ID", "SKU", "Nama Barang", "Kategori", "Satuan", "Stok", "Harga Jual", "Total Nilai")
                else -> listOf("ID", "Nama", "Jumlah", "Satuan", "Tanggal")
            }

            val rows: List<List<Any>> = reportResponse.items.map { item ->
                when (reportResponse.reportType) {
                    "stock" -> listOf<Any>(
                        item.id,
                        item.sku ?: "",
                        item.displayName,
                        item.categoryName ?: "",
                        item.supplierName ?: "",
                        item.unit ?: "",
                        item.stock ?: 0.0,
                        item.minStock ?: 0.0,
                        item.price ?: 0.0
                    )
                    "stock-in", "stock-out" -> listOf<Any>(
                        item.id,
                        item.displayName,
                        item.quantity ?: 0.0,
                        item.unit ?: "",
                        item.date ?: "",
                        item.note ?: "",
                        item.userName ?: ""
                    )
                    "valuation" -> listOf<Any>(
                        item.id,
                        item.sku ?: "",
                        item.displayName,
                        item.categoryName ?: "",
                        item.unit ?: "",
                        item.stock ?: 0.0,
                        item.price ?: 0.0,
                        item.totalValue ?: ((item.stock ?: 0.0) * (item.price ?: 0.0))
                    )
                    else -> listOf<Any>(item.id, item.displayName, item.quantity ?: 0.0, item.unit ?: "", item.date ?: "")
                }
            }

            val file = reportFileManager.saveReportCsv(reportResponse.reportType, headers, rows)
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getExportedReports(): List<File> {
        return reportFileManager.getReportsList()
    }
}
