package com.example.stokku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stokku.data.model.User
import com.example.stokku.data.repository.AuthRepository
import com.example.stokku.data.repository.ProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val profileRepository: ProfileRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            val result = profileRepository.getProfile()
            if (result.isSuccess) {
                _user.value = result.getOrNull()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal memuat profil"
            }
            _isLoading.value = false
        }
    }

    fun updateProfile(name: String, email: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            val result = profileRepository.updateProfile(name, email)
            if (result.isSuccess) {
                _user.value = result.getOrNull()
                _successMessage.value = "Profil berhasil diperbarui"
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal memperbarui profil"
            }
            _isLoading.value = false
        }
    }

    fun changePassword(oldPass: String?, newPass: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            val result = profileRepository.changePassword(oldPass, newPass)
            if (result.isSuccess) {
                _successMessage.value = "Password berhasil diubah"
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal mengubah password"
            }
            _isLoading.value = false
        }
    }

    fun logout() {
        viewModelScope.launch(Dispatchers.IO) {
            val rt = authRepository.refreshTokenFlow.first()
            authRepository.logout(rt)
        }
    }
}
