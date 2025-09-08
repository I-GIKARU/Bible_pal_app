package com.example.bible_pal_app.di

import com.example.bible_pal_app.data.local.PreferencesManager
import com.example.bible_pal_app.data.local.ThemeManager
import org.koin.dsl.module

val appModule = module {
    single { PreferencesManager(get()) }
    single { ThemeManager(get()) }
}
