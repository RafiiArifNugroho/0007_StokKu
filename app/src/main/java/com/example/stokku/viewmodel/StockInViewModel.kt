package com.example.stokku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stokku.data.model.Item
import com.example.stokku.data.model.StockIn
import com.example.stokku.data.model.StockInRequest
import com.example.stokku.data.repository.ItemRepository
import com.example.stokku.data.repository.StockInRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StockInViewModel(
    private val stockInRepository: StockInRepository,
    private val itemRepository: ItemRepository
) : ViewModel() {
    private val _stockIns = MutableStateFlow<List<StockIn>>(emptyList())
    val stockIns: StateFlow<List<StockIn>> = _stockIns.asStateFlow()

    private val _items = MutableStateFlow<List<Item>>(emptyList())
    val items: StateFlow<List<Item>> = _items.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadStockIns()
        loadItems()
    }

    fun loadStockIns(startDate: String? = null, endDate: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            val result = stockInRepository.getStockIns(startDate, endDate)
            if (result.isSuccess) {
                _stockIns.value = result.getOrDefault(emptyList())
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal memuat barang masuk"
            }
            _isLoading.value = false
        }
    }

    fun loadItems() {
        viewModelScope.launch(Dispatchers.IO) {
            val result = itemRepository.getItems()
            if (result.isSuccess) {
                _items.value = result.getOrDefault(emptyList())
            }
        }
    }

    fun addStockIn(request: StockInRequest, onSuccess: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = stockInRepository.createStockIn(request)
            if (result.isSuccess) {
                loadStockIns()
                onSuccess()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal mencatat barang masuk"
            }
        }
    }

    fun deleteStockIn(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = stockInRepository.deleteStockIn(id)
            if (result.isSuccess) {
                loadStockIns()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal menghapus barang masuk"
            }
        }
    }
}
