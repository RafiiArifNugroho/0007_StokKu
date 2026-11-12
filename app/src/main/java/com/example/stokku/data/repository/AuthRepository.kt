package com.example.stokku.data.repository

import com.example.stokku.data.local.TokenManager
import com.example.stokku.data.model.*
import com.example.stokku.data.remote.ApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class AuthRepository(private val apiService: ApiService, private val tokenManager: TokenManager) {
    val accessTokenFlow: Flow<String?> = tokenManager.accessTokenFlow
    val refreshTokenFlow: Flow<String?> = tokenManager.refreshTokenFlow
    val userRoleFlow: Flow<String?> = tokenManager.userRoleFlow

    suspend fun checkExistingSession(): Boolean {
        val token = tokenManager.accessTokenFlow.first()
        return !token.isNullOrEmpty()
    }

    suspend fun login(email: String, password: String): Result<LoginData> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                if (data != null) {
                    tokenManager.saveTokens(data.accessToken, data.refreshToken, data.user.role)
                    Result.success(data)
                } else {
                    Result.failure(Exception("Data kosong"))
                }
            } else {
                Result.failure(Exception(response.body()?.message ?: "Login gagal"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(name: String, email: String, password: String): Result<User> {
        return try {
            val response = apiService.register(RegisterRequest(name, email, password))
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.data ?: throw Exception("Data kosong"))
            } else {
                Result.failure(Exception(response.body()?.message ?: "Registrasi gagal"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout(refreshToken: String?): Result<Unit> {
        return try {
            apiService.logout(LogoutRequest(refreshToken))
            tokenManager.clearTokens()
            Result.success(Unit)
        } catch (e: Exception) {
            tokenManager.clearTokens()
            Result.failure(e)
        }
    }
}
