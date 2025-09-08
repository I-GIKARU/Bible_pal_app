package com.example.bible_pal_app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(name = "theme_preferences")

class ThemeManager(private val context: Context) {
    
    companion object {
        private val DARK_THEME_KEY = booleanPreferencesKey("dark_theme")
        private val DYNAMIC_COLOR_KEY = booleanPreferencesKey("dynamic_color")
    }
    
    val isDarkTheme: Flow<Boolean> = context.themeDataStore.data
        .map { preferences ->
            preferences[DARK_THEME_KEY] ?: false
        }
    
    val isDynamicColorEnabled: Flow<Boolean> = context.themeDataStore.data
        .map { preferences ->
            preferences[DYNAMIC_COLOR_KEY] ?: false
        }
    
    suspend fun setDarkTheme(isDark: Boolean) {
        context.themeDataStore.edit { preferences ->
            preferences[DARK_THEME_KEY] = isDark
        }
    }
    
    suspend fun setDynamicColor(isEnabled: Boolean) {
        context.themeDataStore.edit { preferences ->
            preferences[DYNAMIC_COLOR_KEY] = isEnabled
        }
    }
    
    suspend fun toggleTheme() {
        context.themeDataStore.edit { preferences ->
            val currentTheme = preferences[DARK_THEME_KEY] ?: false
            preferences[DARK_THEME_KEY] = !currentTheme
        }
    }
}
