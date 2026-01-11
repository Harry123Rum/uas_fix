package com.stis.learninghub.data.api

import android.content.Context
import com.stis.learninghub.utils.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    
    // Change this based on your setup:
    // - Emulator: http://10.0.2.2:8080/api/
    // - Physical device on same network: http://192.168.x.x:8080/api/
    private const val BASE_URL = "http://192.168.1.3:8080/api/"
    
    @Volatile
    private var apiService: ApiService? = null
    
    fun getInstance(context: Context): ApiService {
        return apiService ?: synchronized(this) {
            apiService ?: createApiService(context).also { apiService = it }
        }
    }
    
    private fun createApiService(context: Context): ApiService {
        val tokenManager = TokenManager(context)
        
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
        
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
    
    fun resetInstance() {
        apiService = null
    }
}
