package com.example.bible_pal_app.data.repository

import android.content.Context
import android.net.Uri
import com.example.bible_pal_app.data.api.ApiService
import com.example.bible_pal_app.data.local.AuthManager
import com.example.bible_pal_app.data.model.AuthResponse
import com.example.bible_pal_app.data.model.AuthState
import com.example.bible_pal_app.data.model.LoginRequest
import com.example.bible_pal_app.data.model.RegisterRequest
import com.example.bible_pal_app.data.model.User
import com.example.bible_pal_app.data.model.UpdateProfileRequest
import kotlinx.coroutines.flow.Flow
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream

interface AuthRepository {
    val authStateFlow: Flow<AuthState>
    suspend fun login(email: String, password: String): Result<AuthResponse>
    suspend fun register(username: String, email: String, password: String): Result<AuthResponse>
    suspend fun logout(): Result<Unit>
    suspend fun isAuthenticated(): Boolean
    suspend fun getLocalUser(): User?
    suspend fun getCurrentUser(): Result<User>
    suspend fun updateProfile(firstName: String?, lastName: String?, bio: String?, avatarUri: String? = null): Result<User>
    suspend fun deleteAccount(): Result<Unit>
}

class AuthRepositoryImpl(
    private val apiService: ApiService,
    private val authManager: AuthManager
) : AuthRepository {
    
    private val context: Context get() = authManager.context
    
    override val authStateFlow: Flow<AuthState> = authManager.authState
    
    override suspend fun login(email: String, password: String): Result<AuthResponse> {
        return try {
            android.util.Log.d("AuthRepository", "🔐 Attempting login for: $email")
            
            val loginRequest = LoginRequest(email = email, password = password)
            val response = apiService.login(loginRequest)
            
            if (response.isSuccessful) {
                val loginResponse = response.body()
                if (loginResponse != null) {
                    android.util.Log.d("AuthRepository", "✅ Login successful")
                    
                    // Create a basic user object for now
                    // In a real app, you'd get this from the server
                    val user = User(
                        id = 1, // Temporary ID
                        username = email.substringBefore("@"),
                        email = email,
                        firstName = null,
                        lastName = null,
                        bio = null,
                        avatar = null,
                        profileImageUrl = null,
                        role = "user",
                        isVerified = false,
                        isPastor = false,
                        isTherapist = false,
                        isAdmin = false,
                        isEmailVerified = false,
                        createdAt = ""
                    )
                    
                    val authResponse = AuthResponse(
                        accessToken = loginResponse.accessToken,
                        tokenType = loginResponse.tokenType,
                        user = user
                    )
                    
                    // Save auth data locally
                    authManager.saveAuthData(
                        token = authResponse.accessToken,
                        user = authResponse.user
                    )
                    
                    Result.success(authResponse)
                } else {
                    android.util.Log.e("AuthRepository", "❌ Login failed: Empty response body")
                    Result.failure(Exception("Login failed: Invalid response"))
                }
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Login failed"
                android.util.Log.e("AuthRepository", "❌ Login failed: $errorMessage")
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            android.util.Log.e("AuthRepository", "💥 Login exception: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    override suspend fun register(username: String, email: String, password: String): Result<AuthResponse> {
        return try {
            android.util.Log.d("AuthRepository", "📝 Attempting registration for: $email")
            
            val registerRequest = RegisterRequest(
                username = username,
                email = email,
                password = password
            )
            val response = apiService.register(registerRequest)
            
            if (response.isSuccessful) {
                val registerResponse = response.body()
                if (registerResponse != null) {
                    android.util.Log.d("AuthRepository", "✅ Registration successful, now logging in...")
                    
                    // After successful registration, login to get token and user
                    return login(email, password)
                } else {
                    android.util.Log.e("AuthRepository", "❌ Registration failed: Empty response body")
                    Result.failure(Exception("Registration failed: Invalid response"))
                }
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Registration failed"
                android.util.Log.e("AuthRepository", "❌ Registration failed: $errorMessage")
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            android.util.Log.e("AuthRepository", "💥 Registration exception: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    override suspend fun logout(): Result<Unit> {
        return try {
            android.util.Log.d("AuthRepository", "🚪 Logging out user")
            
            // Call API logout endpoint first (if authenticated)
            if (authManager.isAuthenticated()) {
                try {
                    val response = apiService.logout()
                    if (response.isSuccessful) {
                        android.util.Log.d("AuthRepository", "✅ Server logout successful")
                    } else {
                        android.util.Log.w("AuthRepository", "⚠️ Server logout failed: ${response.message()}")
                        // Continue with local logout even if server logout fails
                    }
                } catch (e: Exception) {
                    android.util.Log.w("AuthRepository", "⚠️ Server logout exception: ${e.message}")
                    // Continue with local logout even if server logout fails
                }
            }
            
            // Clear local auth data
            authManager.clearAuthData()
            
            android.util.Log.d("AuthRepository", "✅ Logout successful")
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("AuthRepository", "💥 Logout exception: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    override suspend fun isAuthenticated(): Boolean {
        return authManager.isAuthenticated()
    }
    
    override suspend fun getLocalUser(): User? {
        return authManager.getCurrentUser()
    }
    
    override suspend fun getCurrentUser(): Result<User> {
        return try {
            android.util.Log.d("AuthRepository", "🔄 Fetching current user from API")
            
            // First try to get from API to get latest data
            val response = apiService.getCurrentUser()
            if (response.isSuccessful) {
                val user = response.body()
                if (user != null) {
                    android.util.Log.d("AuthRepository", "✅ Got user from API: ${user.email}")
                    // Update local storage with latest data
                    authManager.updateUserData(user)
                    Result.success(user)
                } else {
                    android.util.Log.w("AuthRepository", "⚠️ API returned null user")
                    Result.failure(Exception("No user data received"))
                }
            } else {
                android.util.Log.w("AuthRepository", "⚠️ API call failed: ${response.message()}")
                // Fallback to local user if API fails
                val localUser = authManager.getCurrentUser()
                if (localUser != null) {
                    android.util.Log.d("AuthRepository", "📱 Using local user as fallback")
                    Result.success(localUser)
                } else {
                    Result.failure(Exception("No user found locally or on server"))
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("AuthRepository", "💥 getCurrentUser exception: ${e.message}", e)
            // Fallback to local user on exception
            val localUser = authManager.getCurrentUser()
            if (localUser != null) {
                Result.success(localUser)
            } else {
                Result.failure(e)
            }
        }
    }
    
    override suspend fun updateProfile(firstName: String?, lastName: String?, bio: String?, avatarUri: String?): Result<User> {
        return try {
            android.util.Log.d("AuthRepository", "🔄 Updating profile via API")
            android.util.Log.d("AuthRepository", "📝 Profile data: firstName=$firstName, lastName=$lastName, bio=$bio")
            
            // Only create RequestBody for non-null, non-empty values
            val firstNameBody = if (!firstName.isNullOrBlank()) {
                firstName.toRequestBody("text/plain".toMediaTypeOrNull())
            } else null
            
            val lastNameBody = if (!lastName.isNullOrBlank()) {
                lastName.toRequestBody("text/plain".toMediaTypeOrNull())
            } else null
            
            val bioBody = if (!bio.isNullOrBlank()) {
                bio.toRequestBody("text/plain".toMediaTypeOrNull())
            } else null
            
            // Create MultipartBody.Part for avatar if provided
            val avatarPart: okhttp3.MultipartBody.Part? = avatarUri?.let { uri ->
                try {
                    android.util.Log.d("AuthRepository", "📸 Processing avatar URI: $uri")
                    
                    // Skip placeholder URLs
                    if (uri.startsWith("http")) {
                        android.util.Log.d("AuthRepository", "⚠️ Skipping placeholder URI: $uri")
                        return@let null
                    }
                    
                    // Convert Android URI to File for Retrofit upload
                    val file = uriToFile(Uri.parse(uri))
                    if (file != null && file.exists()) {
                        android.util.Log.d("AuthRepository", "✅ File created: ${file.name}, size: ${file.length()} bytes")
                        val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                        okhttp3.MultipartBody.Part.createFormData("avatar", file.name, requestFile)
                    } else {
                        android.util.Log.w("AuthRepository", "⚠️ Could not create file from URI: $uri")
                        null
                    }
                } catch (e: Exception) {
                    android.util.Log.e("AuthRepository", "❌ Error processing avatar: ${e.message}", e)
                    null
                }
            }
            
            android.util.Log.d("AuthRepository", "📤 Sending multipart request...")
            
            val response = apiService.updateProfile(
                firstName = firstNameBody,
                lastName = lastNameBody,
                bio = bioBody,
                avatar = avatarPart
            )
            
            android.util.Log.d("AuthRepository", "📥 Response received: ${response.code()}")
            
            if (response.isSuccessful) {
                val updatedUser = response.body()
                if (updatedUser != null) {
                    android.util.Log.d("AuthRepository", "✅ Profile updated successfully: ${updatedUser.email}")
                    // Update local storage with new data
                    authManager.updateUserData(updatedUser)
                    Result.success(updatedUser)
                } else {
                    android.util.Log.e("AuthRepository", "❌ Response body is null")
                    Result.failure(Exception("No user data received from update"))
                }
            } else {
                val errorBody = response.errorBody()?.string()
                val errorMessage = errorBody ?: "Failed to update profile (${response.code()})"
                android.util.Log.e("AuthRepository", "❌ Profile update failed: $errorMessage")
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            android.util.Log.e("AuthRepository", "💥 updateProfile exception: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    override suspend fun deleteAccount(): Result<Unit> {
        return try {
            android.util.Log.d("AuthRepository", "🗑️ Deleting account via API")
            
            val response = apiService.deleteAccount()
            if (response.isSuccessful) {
                android.util.Log.d("AuthRepository", "✅ Account deleted successfully")
                // Clear all local data after successful deletion
                authManager.clearAuthData()
                Result.success(Unit)
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to delete account"
                android.util.Log.e("AuthRepository", "❌ Account deletion failed: $errorMessage")
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            android.util.Log.e("AuthRepository", "💥 deleteAccount exception: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    /**
     * Convert Android URI to File for Retrofit upload
     */
    private fun uriToFile(uri: Uri): File? {
        return try {
            android.util.Log.d("AuthRepository", "🔄 Converting URI to file: $uri")
            
            val contentResolver = context.contentResolver
            val inputStream = contentResolver.openInputStream(uri)
            
            if (inputStream != null) {
                // Create temporary file
                val tempFile = File(context.cacheDir, "avatar_${System.currentTimeMillis()}.jpg")
                val outputStream = FileOutputStream(tempFile)
                
                // Copy input stream to file
                inputStream.use { input ->
                    outputStream.use { output ->
                        input.copyTo(output)
                    }
                }
                
                android.util.Log.d("AuthRepository", "✅ File created successfully: ${tempFile.absolutePath}")
                tempFile
            } else {
                android.util.Log.e("AuthRepository", "❌ Could not open input stream for URI: $uri")
                null
            }
        } catch (e: Exception) {
            android.util.Log.e("AuthRepository", "❌ Error converting URI to file: ${e.message}", e)
            null
        }
    }
}
