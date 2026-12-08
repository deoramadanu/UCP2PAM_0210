package com.ternakku.app.data.remote

import com.ternakku.app.data.local.SessionManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class RetrofitClient(private val sessionManager: SessionManager) {

    @Volatile
    private var cachedBaseUrl: String? = null

    @Volatile
    private var cachedService: TernakApiService? = null

    private val okHttpClient: OkHttpClient by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionManager))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    fun getService(): TernakApiService {
        val currentBaseUrl = sessionManager.getBaseUrl()
        val existing = cachedService
        if (existing != null && cachedBaseUrl == currentBaseUrl) {
            return existing
        }

        synchronized(this) {
            val recheck = cachedService
            if (recheck != null && cachedBaseUrl == currentBaseUrl) {
                return recheck
            }
            val retrofit = Retrofit.Builder()
                .baseUrl(currentBaseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            val service = retrofit.create(TernakApiService::class.java)
            cachedBaseUrl = currentBaseUrl
            cachedService = service
            return service
        }
    }
}
