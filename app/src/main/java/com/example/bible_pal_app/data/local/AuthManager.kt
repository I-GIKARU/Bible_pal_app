package com.example.bible_pal_app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.bible_pal_app.data.model.AuthState
import com.example.bible_pal_app.data.model.User
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// DataStore extension
private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

/**
 * Manages authentication state using DataStore for secure, persistent storage
 */
class AuthManager(internal val context: Context) {
    
    private val dataStore = context.authDataStore
    private val gson = Gson()
    
    companion object {
        private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        private val USER_DATA_KEY = stringPreferencesKey("user_data")
        private val TOKEN_TYPE_KEY = stringPreferencesKey("token_type")
    }
    
    /**
     * Reactive auth state flow - single source of truth
     */
    val authState: Flow<AuthState> = combine(
        dataStore.data.map { it[ACCESS_TOKEN_KEY] },
        dataStore.data.map { it[USER_DATA_KEY] },
        dataStore.data.map { it[TOKEN_TYPE_KEY] }
    ) { token, userData, tokenType ->
        android.util.Log.d("AuthManager", "🔄 Auth state evaluation:")
        android.util.Log.d("AuthManager", "  - Token: ${if (token.isNullOrBlank()) "null/empty" else "present (${token.take(20)}...)"}")
        android.util.Log.d("AuthManager", "  - UserData: ${if (userData.isNullOrBlank()) "null/empty" else "present (${userData.take(50)}...)"}")
        android.util.Log.d("AuthManager", "  - TokenType: $tokenType")
        
        when {
            token.isNullOrBlank() -> {
                android.util.Log.d("AuthManager", "❌ Unauthenticated: No token")
                AuthState.Unauthenticated
            }
            userData.isNullOrBlank() -> {
                android.util.Log.d("AuthManager", "❌ Unauthenticated: No user data")
                AuthState.Unauthenticated
            }
            else -> {
                try {
                    val user = gson.fromJson(userData, User::class.java)
                    android.util.Log.d("AuthManager", "✅ Authenticated: ${user.email} (ID: ${user.id})")
                    AuthState.Authenticated(user = user, token = token)
                } catch (e: Exception) {
                    android.util.Log.e("AuthManager", "💥 Failed to parse user data: ${e.message}", e)
                    android.util.Log.e("AuthManager", "Raw user data: $userData")
                    AuthState.Unauthenticated
                }
            }
        }
    }
    
    /**
     * Check if user is currently authenticated
     */
    suspend fun isAuthenticated(): Boolean {
        val token = dataStore.data.first()[ACCESS_TOKEN_KEY]
        val userData = dataStore.data.first()[USER_DATA_KEY]
        return !token.isNullOrBlank() && !userData.isNullOrBlank()
    }
    
    /**
     * Get current access token
     */
    suspend fun getAccessToken(): String? {
        return dataStore.data.first()[ACCESS_TOKEN_KEY]
    }
    
    /**
     * Get current user data
     */
    suspend fun getCurrentUser(): User? {
        return try {
            android.util.Log.d("AuthManager", "📱 Getting current user from DataStore")
            val userData = dataStore.data.first()[USER_DATA_KEY]
            android.util.Log.d("AuthManager", "📱 Raw user data: ${userData?.take(100) ?: "null"}")
            
            if (!userData.isNullOrBlank()) {
                try {
                    val user = gson.fromJson(userData, User::class.java)
                    android.util.Log.d("AuthManager", "✅ User parsed successfully: ${user.email}")
                    user
                } catch (e: Exception) {
                    android.util.Log.e("AuthManager", "❌ Failed to parse stored user data: ${e.message}", e)
                    null
                }
            } else {
                android.util.Log.d("AuthManager", "📱 No user data stored")
                null
            }
        } catch (e: Exception) {
            android.util.Log.e("AuthManager", "❌ Exception getting current user: ${e.message}", e)
            null
        }
    }
    
    /**
     * Save authentication data after successful login
     */
    suspend fun saveAuthData(token: String, user: User, tokenType: String = "bearer") {
        try {
            android.util.Log.d("AuthManager", "💾 Saving auth data for user: ${user.email}")
            
            val userJson = gson.toJson(user)
            android.util.Log.d("AuthManager", "💾 User JSON: ${userJson.take(100)}...")
            
            dataStore.edit { preferences ->
                preferences[ACCESS_TOKEN_KEY] = token
                preferences[USER_DATA_KEY] = userJson
                preferences[TOKEN_TYPE_KEY] = tokenType
            }
            
            android.util.Log.d("AuthManager", "✅ Auth data saved successfully")
        } catch (e: Exception) {
            android.util.Log.e("AuthManager", "❌ Failed to save auth data: ${e.message}", e)
            throw e
        }
    }
    
    /**
     * Update user data (e.g., after profile update)
     */
    suspend fun updateUserData(user: User) {
        try {
            android.util.Log.d("AuthManager", "🔄 Updating user data for: ${user.email}")
            
            val userJson = gson.toJson(user)
            
            dataStore.edit { preferences ->
                preferences[USER_DATA_KEY] = userJson
            }
            
            android.util.Log.d("AuthManager", "✅ User data updated successfully")
        } catch (e: Exception) {
            android.util.Log.e("AuthManager", "❌ Failed to update user data: ${e.message}", e)
            throw e
        }
    }
    
    /**
     * Clear all authentication data (logout)
     */
    suspend fun clearAuthData() {
        try {
            android.util.Log.d("AuthManager", "🗑️ Clearing auth data")
            
            dataStore.edit { preferences ->
                preferences.remove(ACCESS_TOKEN_KEY)
                preferences.remove(USER_DATA_KEY)
                preferences.remove(TOKEN_TYPE_KEY)
            }
            
            android.util.Log.d("AuthManager", "✅ Auth data cleared successfully")
        } catch (e: Exception) {
            android.util.Log.e("AuthManager", "❌ Failed to clear auth data: ${e.message}", e)
            throw e
        }
    }
    
    /**
     * Get authorization header for API calls
     */
    suspend fun getAuthorizationHeader(): String? {
        val token = getAccessToken()
        val tokenType = dataStore.data.first()[TOKEN_TYPE_KEY] ?: "bearer"
        return if (!token.isNullOrBlank()) {
            "${tokenType.replaceFirstChar { it.uppercase() }} $token"
        } else null
    }
}
