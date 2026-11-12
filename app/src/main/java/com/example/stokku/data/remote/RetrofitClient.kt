package com.example.stokku.data.remote

import android.content.Context
import com.example.stokku.BuildConfig
import com.example.stokku.data.local.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private var apiService: ApiService? = null

    fun getInstance(context: Context, tokenManager: TokenManager): ApiService {
        if (apiService == null) {
            synchronized(this) {
                if (apiService == null) {
                    val loggingInterceptor = HttpLoggingInterceptor().apply {
                        level = if (BuildConfig.DEBUG) {
                            HttpLoggingInterceptor.Level.BODY
                        } else {
                            HttpLoggingInterceptor.Level.NONE
                        }
                    }

                    val okHttpClient = OkHttpClient.Builder()
                        .connectTimeout(30, TimeUnit.SECONDS)
                        .readTimeout(30, TimeUnit.SECONDS)
                        .writeTimeout(30, TimeUnit.SECONDS)
                        .addInterceptor(AuthInterceptor(tokenManager))
                        .authenticator(TokenAuthenticator(tokenManager))
                        .addInterceptor(loggingInterceptor)
                        .build()

                    val retrofit = Retrofit.Builder()
                        .baseUrl(BuildConfig.BASE_URL)
                        .client(okHttpClient)
                        .addConverterFactory(GsonConverterFactory.create())
                        .build()

                    apiService = retrofit.create(ApiService::class.java)
                }
            }
        }
        return apiService!!
    }
}
