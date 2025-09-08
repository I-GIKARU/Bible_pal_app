package com.example.bible_pal_app.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bible_pal_app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EditProfileUiState(
    val isLoading: Boolean = false,
    val firstName: String = "",
    val lastName: String = "",
    val username: String = "",
    val email: String = "",
    val bio: String = "",
    val profileImageUrl: String? = null,
    val selectedImageUri: String? = null,
    val showImagePicker: Boolean = false,
    val isUpdateSuccessful: Boolean = false,
    val error: String? = null
)

class EditProfileViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()
    
    fun loadCurrentUser() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            authRepository.getCurrentUser()
                .onSuccess { user ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        firstName = user.firstName ?: "",
                        lastName = user.lastName ?: "",
                        username = user.username ?: "",
                        email = user.email ?: "",
                        bio = user.bio ?: "",
                        profileImageUrl = user.profileImageUrl
                    )
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message
                    )
                }
        }
    }
    
    fun updateFirstName(firstName: String) {
        _uiState.value = _uiState.value.copy(firstName = firstName)
    }
    
    fun updateLastName(lastName: String) {
        _uiState.value = _uiState.value.copy(lastName = lastName)
    }
    
    fun updateUsername(username: String) {
        _uiState.value = _uiState.value.copy(username = username)
    }
    
    fun updateEmail(email: String) {
        _uiState.value = _uiState.value.copy(email = email)
    }
    
    fun updateBio(bio: String) {
        _uiState.value = _uiState.value.copy(bio = bio)
    }
    
    fun selectProfileImage() {
        _uiState.value = _uiState.value.copy(showImagePicker = true)
    }
    
    fun dismissImagePicker() {
        _uiState.value = _uiState.value.copy(showImagePicker = false)
    }
    
    fun onImageSelected(imageUri: String) {
        _uiState.value = _uiState.value.copy(
            selectedImageUri = imageUri,
            showImagePicker = false
        )
    }
    
    fun deleteAccount() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            authRepository.deleteAccount()
                .onSuccess {
                    // Account deleted successfully
                    // The repository will clear local data
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isUpdateSuccessful = true // This will trigger navigation back
                    )
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to delete account"
                    )
                }
        }
    }
    
    fun updateProfile() {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                
                val currentState = _uiState.value
                
                // Validate input
                if (currentState.firstName.isBlank()) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "First name is required"
                    )
                    return@launch
                }
                
                if (currentState.username.isBlank()) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Username is required"
                    )
                    return@launch
                }
                
                if (currentState.email.isBlank() || !isValidEmail(currentState.email)) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Valid email is required"
                    )
                    return@launch
                }
                
                android.util.Log.d("EditProfileViewModel", "🔄 Starting profile update...")
                
                authRepository.updateProfile(
                    firstName = currentState.firstName.trim(),
                    lastName = currentState.lastName.trim(),
                    bio = currentState.bio.trim(),
                    avatarUri = currentState.selectedImageUri
                )
                    .onSuccess { updatedUser ->
                        android.util.Log.d("EditProfileViewModel", "✅ Profile update successful")
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isUpdateSuccessful = true
                        )
                    }
                    .onFailure { exception ->
                        android.util.Log.e("EditProfileViewModel", "❌ Profile update failed: ${exception.message}")
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = exception.message ?: "Failed to update profile"
                        )
                    }
            } catch (e: Exception) {
                android.util.Log.e("EditProfileViewModel", "💥 Unexpected error in updateProfile: ${e.message}", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "An unexpected error occurred. Please try again."
                )
            }
        }
    }
    
    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}
