package com.example.bible_pal_app.config

import com.example.bible_pal_app.BuildConfig

object ApiConfig {
    // Production API URL
    const val BASE_URL = "https://bible-pal-api-840370620772.us-central1.run.app/api/"
    
    // API version

    // Timeout configurations
    const val CONNECT_TIMEOUT = 30L
    const val READ_TIMEOUT = 30L
    const val WRITE_TIMEOUT = 30L
    
    // Security configurations
    val ENABLE_LOGGING: Boolean = BuildConfig.DEBUG // Only enable logging in debug builds

    // Security headers
    const val CONTENT_TYPE = "application/json"
    const val ACCEPT_TYPE = "application/json"
    const val USER_AGENT = "BiblePal-Android/1.0"
}
