package com.example.stokku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stokku.data.model.Category
import com.example.stokku.data.model.Item
import com.example.stokku.data.model.ItemRequest
import com.example.stokku.data.model.Supplier
import com.example.stokku.data.repository.CategoryRepository
import com.example.stokku.data.repository.ItemRepository
import com.example.stokku.data.repository.SupplierRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ItemViewModel(
    private val itemRepository: ItemRepository,
    private val categoryRepository: CategoryRepository,
    private val supplierRepository: SupplierRepository
) : ViewModel() {
    private val _items = MutableStateFlow<List<Item>>(emptyList())
    val items: StateFlow<List<Item>> = _items.asStateFlow()

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    private val _suppliers = MutableStateFlow<List<Supplier>>(emptyList())
    val suppliers: StateFlow<List<Supplier>> = _suppliers.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadItems()
        loadDropdowns()
    }

    fun loadItems(search: String? = null, categoryId: Int? = null, status: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            val result = itemRepository.getItems(search, categoryId, status)
            if (result.isSuccess) {
                _items.value = result.getOrDefault(emptyList())
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal memuat barang"
            }
            _isLoading.value = false
        }
    }

    fun loadDropdowns() {
        viewModelScope.launch(Dispatchers.IO) {
            val catRes = categoryRepository.getCategories()
            if (catRes.isSuccess) _categories.value = catRes.getOrDefault(emptyList())

            val supRes = supplierRepository.getSuppliers()
            if (supRes.isSuccess) _suppliers.value = supRes.getOrDefault(emptyList())
        }
    }

    fun createItem(request: ItemRequest, onSuccess: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = itemRepository.createItem(request)
            if (result.isSuccess) {
                loadItems()
                onSuccess()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal menambah barang"
            }
        }
    }

    fun updateItem(id: Int, request: ItemRequest, onSuccess: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = itemRepository.updateItem(id, request)
            if (result.isSuccess) {
                loadItems()
                onSuccess()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal mengubah barang"
            }
        }
    }

    fun deleteItem(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = itemRepository.deleteItem(id)
            if (result.isSuccess) {
                loadItems()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal menghapus barang"
            }
        }
    }
}
