package com.example.stokku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stokku.data.model.Item
import com.example.stokku.data.model.StockOut
import com.example.stokku.data.model.StockOutRequest
import com.example.stokku.data.repository.ItemRepository
import com.example.stokku.data.repository.StockOutRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StockOutViewModel(
    private val stockOutRepository: StockOutRepository,
    private val itemRepository: ItemRepository
) : ViewModel() {
    private val _stockOuts = MutableStateFlow<List<StockOut>>(emptyList())
    val stockOuts: StateFlow<List<StockOut>> = _stockOuts.asStateFlow()

    private val _items = MutableStateFlow<List<Item>>(emptyList())
    val items: StateFlow<List<Item>> = _items.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadStockOuts()
        loadItems()
    }

    fun loadStockOuts(startDate: String? = null, endDate: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            val result = stockOutRepository.getStockOuts(startDate, endDate)
            if (result.isSuccess) {
                _stockOuts.value = result.getOrDefault(emptyList())
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal memuat barang keluar"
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

    fun addStockOut(request: StockOutRequest, onSuccess: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = stockOutRepository.createStockOut(request)
            if (result.isSuccess) {
                loadStockOuts()
                onSuccess()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal mencatat barang keluar"
            }
        }
    }

    fun deleteStockOut(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = stockOutRepository.deleteStockOut(id)
            if (result.isSuccess) {
                loadStockOuts()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal menghapus barang keluar"
            }
        }
    }
}
