package com.example.bible_pal_app.di

import com.example.bible_pal_app.config.ApiConfig
import com.example.bible_pal_app.data.api.ApiService
import com.example.bible_pal_app.data.local.AuthManager
import com.example.bible_pal_app.data.repository.AuthRepository
import com.example.bible_pal_app.data.repository.AuthRepositoryImpl
import com.example.bible_pal_app.data.repository.ContentRepository
import com.example.bible_pal_app.data.repository.ContentRepositoryImpl
import com.example.bible_pal_app.data.repository.PrayerRepository
import com.example.bible_pal_app.data.repository.PrayerRepositoryImpl
import com.example.bible_pal_app.data.repository.GroupRepository
import com.example.bible_pal_app.data.repository.GroupRepositoryImpl
import com.example.bible_pal_app.data.repository.DonationRepository
import com.example.bible_pal_app.data.repository.DonationRepositoryImpl
import com.example.bible_pal_app.data.repository.ProductRepository
import com.example.bible_pal_app.data.repository.ProductRepositoryImpl
import com.example.bible_pal_app.data.local.CartManager
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

val networkModule = module {
    
    // AuthManager
    single { AuthManager(get()) }
    
    // OkHttp client with auth interceptor
    single {
        val builder = OkHttpClient.Builder()
        
        // Add logging interceptor only in debug builds
        if (ApiConfig.ENABLE_LOGGING) {
            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            builder.addInterceptor(loggingInterceptor)
        }
        
        builder
            .addInterceptor { chain ->
                val originalRequest = chain.request()
                android.util.Log.d("NetworkModule", "🌐 HTTP Request: ${originalRequest.method} ${originalRequest.url}")
                
                val request = originalRequest.newBuilder()
                
                // Add auth token if available
                try {
                    val authManager = get<AuthManager>()
                    val authHeader = runBlocking { authManager.getAuthorizationHeader() }
                    if (authHeader != null) {
                        android.util.Log.d("NetworkModule", "🎫 Adding auth header: ${authHeader.take(20)}...")
                        request.addHeader("Authorization", authHeader)
                    } else {
                        android.util.Log.d("NetworkModule", "🚫 No auth token available")
                    }
                } catch (e: Exception) {
                    android.util.Log.w("NetworkModule", "⚠️ Failed to get auth token: ${e.message}")
                }
                
                // Add security headers
                request.addHeader("Content-Type", ApiConfig.CONTENT_TYPE)
                request.addHeader("Accept", ApiConfig.ACCEPT_TYPE)
                request.addHeader("User-Agent", ApiConfig.USER_AGENT)
                
                val finalRequest = request.build()
                android.util.Log.d("NetworkModule", "📤 Final request headers: ${finalRequest.headers}")
                
                val response = chain.proceed(finalRequest)
                android.util.Log.d("NetworkModule", "📥 Response: ${response.code} ${response.message}")
                
                // Handle 401 Unauthorized - could trigger logout
                if (response.code == 401) {
                    android.util.Log.w("NetworkModule", "🚨 Received 401 Unauthorized - token may be expired")
                    // TODO: Could trigger automatic logout here
                }
                
                response
            }
            .connectTimeout(ApiConfig.CONNECT_TIMEOUT, TimeUnit.SECONDS)
            .readTimeout(ApiConfig.READ_TIMEOUT, TimeUnit.SECONDS)
            .writeTimeout(ApiConfig.WRITE_TIMEOUT, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }
    
    // Retrofit
    single {
        Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    // API Service
    single<ApiService> {
        get<Retrofit>().create(ApiService::class.java)
    }
    
    // Repositories
    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    single<ContentRepository> { ContentRepositoryImpl(get()) }
    single<PrayerRepository> { PrayerRepositoryImpl(get()) }
    single<GroupRepository> { GroupRepositoryImpl(get()) }
    single<DonationRepository> { DonationRepositoryImpl(get()) }
    single<ProductRepository> { ProductRepositoryImpl(get(), get()) }
    
    // Local managers
    single { CartManager(get()) }
}
