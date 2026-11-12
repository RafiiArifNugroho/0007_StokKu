package com.example.stokku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stokku.data.model.Supplier
import com.example.stokku.data.repository.SupplierRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SupplierViewModel(private val supplierRepository: SupplierRepository) : ViewModel() {
    private val _suppliers = MutableStateFlow<List<Supplier>>(emptyList())
    val suppliers: StateFlow<List<Supplier>> = _suppliers.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadSuppliers()
    }

    fun loadSuppliers(search: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            val result = supplierRepository.getSuppliers(search)
            if (result.isSuccess) {
                _suppliers.value = result.getOrDefault(emptyList())
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal memuat supplier"
            }
            _isLoading.value = false
        }
    }

    fun addSupplier(name: String, phone: String, email: String?, address: String?, onSuccess: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = supplierRepository.createSupplier(name, phone, email, address)
            if (result.isSuccess) {
                loadSuppliers()
                onSuccess()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal menambah supplier"
            }
        }
    }

    fun updateSupplier(id: Int, name: String, phone: String, email: String?, address: String?, onSuccess: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = supplierRepository.updateSupplier(id, name, phone, email, address)
            if (result.isSuccess) {
                loadSuppliers()
                onSuccess()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal mengubah supplier"
            }
        }
    }

    fun deleteSupplier(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = supplierRepository.deleteSupplier(id)
            if (result.isSuccess) {
                loadSuppliers()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal menghapus supplier"
            }
        }
    }
}
