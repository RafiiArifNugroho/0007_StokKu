package com.example.stokku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stokku.data.model.CreateUserRequest
import com.example.stokku.data.model.UpdateUserRequest
import com.example.stokku.data.model.User
import com.example.stokku.data.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UserViewModel(private val userRepository: UserRepository) : ViewModel() {
    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadUsers()
    }

    fun loadUsers() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            val result = userRepository.getUsers()
            if (result.isSuccess) {
                _users.value = result.getOrDefault(emptyList())
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal memuat daftar pengguna"
            }
            _isLoading.value = false
        }
    }

    fun createUser(request: CreateUserRequest, onSuccess: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = userRepository.createUser(request)
            if (result.isSuccess) {
                loadUsers()
                onSuccess()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal menambah pengguna"
            }
        }
    }

    fun updateUser(id: Int, request: UpdateUserRequest, onSuccess: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = userRepository.updateUser(id, request)
            if (result.isSuccess) {
                loadUsers()
                onSuccess()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal mengubah pengguna"
            }
        }
    }

    fun deleteUser(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = userRepository.deleteUser(id)
            if (result.isSuccess) {
                loadUsers()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal menghapus pengguna"
            }
        }
    }
}
