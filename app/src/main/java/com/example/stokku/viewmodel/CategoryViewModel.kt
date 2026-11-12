package com.example.stokku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stokku.data.model.Category
import com.example.stokku.data.repository.CategoryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CategoryViewModel(private val categoryRepository: CategoryRepository) : ViewModel() {
    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadCategories()
    }

    fun loadCategories(search: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            val result = categoryRepository.getCategories(search)
            if (result.isSuccess) {
                _categories.value = result.getOrDefault(emptyList())
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal memuat kategori"
            }
            _isLoading.value = false
        }
    }

    fun addCategory(name: String, desc: String?, onSuccess: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = categoryRepository.createCategory(name, desc)
            if (result.isSuccess) {
                loadCategories()
                onSuccess()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal menambah kategori"
            }
        }
    }

    fun updateCategory(id: Int, name: String, desc: String?, onSuccess: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = categoryRepository.updateCategory(id, name, desc)
            if (result.isSuccess) {
                loadCategories()
                onSuccess()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal mengubah kategori"
            }
        }
    }

    fun deleteCategory(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = categoryRepository.deleteCategory(id)
            if (result.isSuccess) {
                loadCategories()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal menghapus kategori"
            }
        }
    }
}
