package com.example.stokku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.stokku.data.repository.AppContainer

class ViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(container.authRepository) as T
            }
            modelClass.isAssignableFrom(DashboardViewModel::class.java) -> {
                DashboardViewModel(container.dashboardRepository) as T
            }
            modelClass.isAssignableFrom(CategoryViewModel::class.java) -> {
                CategoryViewModel(container.categoryRepository) as T
            }
            modelClass.isAssignableFrom(SupplierViewModel::class.java) -> {
                SupplierViewModel(container.supplierRepository) as T
            }
            modelClass.isAssignableFrom(ItemViewModel::class.java) -> {
                ItemViewModel(container.itemRepository, container.categoryRepository, container.supplierRepository) as T
            }
            modelClass.isAssignableFrom(StockInViewModel::class.java) -> {
                StockInViewModel(container.stockInRepository, container.itemRepository) as T
            }
            modelClass.isAssignableFrom(StockOutViewModel::class.java) -> {
                StockOutViewModel(container.stockOutRepository, container.itemRepository) as T
            }
            modelClass.isAssignableFrom(UserViewModel::class.java) -> {
                UserViewModel(container.userRepository) as T
            }
            modelClass.isAssignableFrom(ReportViewModel::class.java) -> {
                ReportViewModel(container.reportRepository) as T
            }
            modelClass.isAssignableFrom(ProfileViewModel::class.java) -> {
                ProfileViewModel(container.profileRepository, container.authRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
