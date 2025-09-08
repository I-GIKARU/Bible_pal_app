package com.example.bible_pal_app.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bible_pal_app.data.model.AuthState
import com.example.bible_pal_app.data.model.User
import com.example.bible_pal_app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()
    
    // Remove the incorrect StateFlow cast - just expose the Flow directly
    val authState = authRepository.authStateFlow
    
    /**
     * Login with email and password
     */
    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Email and password are required")
            return
        }
        
        if (!isValidEmail(email)) {
            _uiState.value = _uiState.value.copy(error = "Please enter a valid email address")
            return
        }
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            authRepository.login(email, password)
                .onSuccess { authResponse ->
                    android.util.Log.d("AuthViewModel", "✅ Login successful for: ${authResponse.user.email}")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Welcome back, ${authResponse.user.firstName ?: authResponse.user.username}!"
                    )
                }
                .onFailure { exception ->
                    android.util.Log.e("AuthViewModel", "❌ Login failed: ${exception.message}")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Login failed. Please try again."
                    )
                }
        }
    }
    
    /**
     * Register new user account
     */
    fun register(username: String, email: String, password: String, confirmPassword: String) {
        // Validation
        when {
            username.isBlank() -> {
                _uiState.value = _uiState.value.copy(error = "Username is required")
                return
            }
            email.isBlank() -> {
                _uiState.value = _uiState.value.copy(error = "Email is required")
                return
            }
            !isValidEmail(email) -> {
                _uiState.value = _uiState.value.copy(error = "Please enter a valid email address")
                return
            }
            password.isBlank() -> {
                _uiState.value = _uiState.value.copy(error = "Password is required")
                return
            }
            password.length < 6 -> {
                _uiState.value = _uiState.value.copy(error = "Password must be at least 6 characters")
                return
            }
            password != confirmPassword -> {
                _uiState.value = _uiState.value.copy(error = "Passwords do not match")
                return
            }
        }
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            authRepository.register(username, email, password)
                .onSuccess { authResponse ->
                    android.util.Log.d("AuthViewModel", "✅ Registration successful for: ${authResponse.user.email}")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Welcome to Bible Pal, ${authResponse.user.firstName ?: authResponse.user.username}!"
                    )
                }
                .onFailure { exception ->
                    android.util.Log.e("AuthViewModel", "❌ Registration failed: ${exception.message}")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Registration failed. Please try again."
                    )
                }
        }
    }
    
    /**
     * Logout current user
     */
    fun logout() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            authRepository.logout()
                .onSuccess {
                    android.util.Log.d("AuthViewModel", "✅ Logout successful")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "You have been logged out successfully"
                    )
                }
                .onFailure { exception ->
                    android.util.Log.e("AuthViewModel", "❌ Logout failed: ${exception.message}")
                    // Even if logout fails on server, we still clear local data
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "You have been logged out"
                    )
                }
        }
    }
    
    /**
     * Get current user from local storage
     */
    suspend fun getCurrentUser(): User? {
        return authRepository.getLocalUser()
    }
    
    /**
     * Check if user is authenticated
     */
    suspend fun isAuthenticated(): Boolean {
        return authRepository.isAuthenticated()
    }
    
    /**
     * Clear error message
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    /**
     * Clear success message
     */
    fun clearSuccessMessage() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }
    
    /**
     * Clear all messages
     */
    fun clearMessages() {
        _uiState.value = _uiState.value.copy(error = null, successMessage = null)
    }
    
    /**
     * Validate email format
     */
    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}
