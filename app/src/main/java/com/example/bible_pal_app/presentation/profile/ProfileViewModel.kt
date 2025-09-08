package com.example.bible_pal_app.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bible_pal_app.data.model.AuthState
import com.example.bible_pal_app.data.model.User
import com.example.bible_pal_app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val error: String? = null,
    val isLoggedIn: Boolean = false
)

class ProfileViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()
    
    // Remove the incorrect StateFlow cast - just expose the Flow directly
    val authState = authRepository.authStateFlow
    
    init {
        android.util.Log.d("ProfileViewModel", "🚀 ProfileViewModel initialized")
        observeAuthState()
    }
    
    private fun observeAuthState() {
        android.util.Log.d("ProfileViewModel", "📡 Starting to observe auth state")
        viewModelScope.launch {
            try {
                authRepository.authStateFlow.collect { authState ->
                    android.util.Log.d("ProfileViewModel", "🔄 Auth state changed: ${authState::class.simpleName}")
                    
                    when (authState) {
                        is AuthState.Authenticated -> {
                            android.util.Log.d("ProfileViewModel", "✅ User authenticated: ${authState.user.email}")
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                isLoggedIn = true,
                                user = authState.user,
                                error = null
                            )
                        }
                        is AuthState.Unauthenticated -> {
                            android.util.Log.d("ProfileViewModel", "❌ User unauthenticated")
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                isLoggedIn = false,
                                user = null,
                                error = null
                            )
                        }
                        is AuthState.Loading -> {
                            android.util.Log.d("ProfileViewModel", "⏳ Auth state loading")
                            _uiState.value = _uiState.value.copy(isLoading = true)
                        }
                        is AuthState.Error -> {
                            android.util.Log.e("ProfileViewModel", "💥 Auth state error: ${authState.message}")
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                error = authState.message
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("ProfileViewModel", "💥 Exception in observeAuthState: ${e.message}", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to observe auth state: ${e.message}"
                )
            }
        }
    }
    
    fun loadProfile() {
        android.util.Log.d("ProfileViewModel", "📥 loadProfile() called")
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                android.util.Log.d("ProfileViewModel", "🔄 Loading profile from repository...")
                
                authRepository.getCurrentUser()
                    .onSuccess { user ->
                        android.util.Log.d("ProfileViewModel", "✅ Profile loaded successfully: ${user.email}")
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            user = user
                        )
                    }
                    .onFailure { exception ->
                        android.util.Log.e("ProfileViewModel", "❌ Failed to load profile: ${exception.message}", exception)
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = exception.message
                        )
                    }
            } catch (e: Exception) {
                android.util.Log.e("ProfileViewModel", "💥 Exception in loadProfile: ${e.message}", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load profile: ${e.message}"
                )
            }
        }
    }
    
    fun logout() {
        android.util.Log.d("ProfileViewModel", "🚪 logout() called")
        viewModelScope.launch {
            try {
                authRepository.logout()
                android.util.Log.d("ProfileViewModel", "✅ Logout completed")
            } catch (e: Exception) {
                android.util.Log.e("ProfileViewModel", "💥 Exception in logout: ${e.message}", e)
            }
        }
    }
    
    fun clearError() {
        android.util.Log.d("ProfileViewModel", "🧹 clearError() called")
        _uiState.value = _uiState.value.copy(error = null)
    }
}
