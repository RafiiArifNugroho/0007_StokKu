package com.example.stokku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stokku.data.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class AuthState {
    object Initial : AuthState()
    object Loading : AuthState()
    data class Success(val message: String) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {
    val accessToken: StateFlow<String?> = authRepository.accessTokenFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _authState = MutableStateFlow<AuthState>(AuthState.Initial)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    suspend fun checkExistingSession(): Boolean {
        return authRepository.checkExistingSession()
    }

    fun login(email: String, pass: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _authState.value = AuthState.Loading
            val result = authRepository.login(email, pass)
            if (result.isSuccess) {
                _authState.value = AuthState.Success("Login berhasil")
            } else {
                _authState.value = AuthState.Error(result.exceptionOrNull()?.message ?: "Login gagal")
            }
        }
    }

    fun register(name: String, email: String, pass: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _authState.value = AuthState.Loading
            val result = authRepository.register(name, email, pass)
            if (result.isSuccess) {
                _authState.value = AuthState.Success("Registrasi berhasil, silahkan login")
            } else {
                _authState.value = AuthState.Error(result.exceptionOrNull()?.message ?: "Registrasi gagal")
            }
        }
    }

    fun logout() {
        viewModelScope.launch(Dispatchers.IO) {
            val rt = authRepository.refreshTokenFlow.first()
            authRepository.logout(rt)
        }
    }

    fun resetState() {
        _authState.value = AuthState.Initial
    }
}
