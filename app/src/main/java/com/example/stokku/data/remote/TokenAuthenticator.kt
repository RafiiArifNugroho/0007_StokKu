package com.example.stokku.data.remote

import com.example.stokku.BuildConfig
import com.example.stokku.data.local.TokenManager
import com.example.stokku.data.model.ApiResponse
import com.example.stokku.data.model.RefreshData
import com.example.stokku.data.model.RefreshRequest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class TokenAuthenticator(private val tokenManager: TokenManager) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        var count = 0
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        if (count >= 3) {
            runBlocking { tokenManager.clearTokens() }
            return null
        }

        val refreshToken = runBlocking {
            tokenManager.refreshTokenFlow.first()
        }

        if (refreshToken.isNullOrBlank()) {
            runBlocking { tokenManager.clearTokens() }
            return null
        }

        synchronized(this) {
            try {
                val httpClient = OkHttpClient.Builder().build()
                val retrofit = Retrofit.Builder()
                    .baseUrl(BuildConfig.BASE_URL)
                    .client(httpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()

                val service = retrofit.create(ApiService::class.java)
                val refreshResponse: retrofit2.Response<ApiResponse<RefreshData>> = runBlocking {
                    service.refresh(RefreshRequest(refreshToken))
                }

                if (refreshResponse.isSuccessful) {
                    val body = refreshResponse.body()
                    val newAccessToken = body?.data?.accessToken
                    if (!newAccessToken.isNullOrBlank()) {
                        runBlocking {
                            tokenManager.saveAccessToken(newAccessToken)
                        }
                        return response.request.newBuilder()
                            .header("Authorization", "Bearer $newAccessToken")
                            .build()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            runBlocking {
                tokenManager.clearTokens()
            }
            return null
        }
    }
}
