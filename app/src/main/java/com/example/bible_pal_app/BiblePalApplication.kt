package com.example.bible_pal_app

import android.app.Application
import com.example.bible_pal_app.di.appModule
import com.example.bible_pal_app.di.networkModule
import com.example.bible_pal_app.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class BiblePalApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        startKoin {
            androidLogger()
            androidContext(this@BiblePalApplication)
            modules(
                appModule,
                networkModule,
                viewModelModule
            )
        }
    }
}
