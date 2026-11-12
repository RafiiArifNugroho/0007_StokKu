package com.example.stokku.data.repository

import android.content.Context
import com.example.stokku.data.local.ReportFileManager
import com.example.stokku.data.local.TokenManager
import com.example.stokku.data.remote.RetrofitClient

class AppContainer(context: Context) {
    val tokenManager: TokenManager = TokenManager(context)
    val reportFileManager: ReportFileManager = ReportFileManager(context)
    val apiService = RetrofitClient.getInstance(context, tokenManager)

    val authRepository = AuthRepository(apiService, tokenManager)
    val dashboardRepository = DashboardRepository(apiService)
    val categoryRepository = CategoryRepository(apiService)
    val supplierRepository = SupplierRepository(apiService)
    val itemRepository = ItemRepository(apiService)
    val stockInRepository = StockInRepository(apiService)
    val stockOutRepository = StockOutRepository(apiService)
    val userRepository = UserRepository(apiService)
    val reportRepository = ReportRepository(apiService, reportFileManager)
    val profileRepository = ProfileRepository(apiService)
}
