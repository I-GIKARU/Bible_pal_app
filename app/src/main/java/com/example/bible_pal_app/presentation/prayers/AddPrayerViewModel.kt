package com.example.bible_pal_app.presentation.prayers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bible_pal_app.data.repository.PrayerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AddPrayerUiState(
    val isLoading: Boolean = false,
    val title: String = "",
    val content: String = "",
    val category: String = "General",
    val isPrivate: Boolean = false,
    val isAnonymous: Boolean = false,
    val isSubmitSuccessful: Boolean = false,
    val error: String? = null
)

class AddPrayerViewModel(
    private val prayerRepository: PrayerRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AddPrayerUiState())
    val uiState: StateFlow<AddPrayerUiState> = _uiState.asStateFlow()
    
    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(title = title, error = null)
    }
    
    fun updateContent(content: String) {
        _uiState.value = _uiState.value.copy(content = content, error = null)
    }
    
    fun updateCategory(category: String) {
        _uiState.value = _uiState.value.copy(category = category)
    }
    
    fun updateIsPrivate(isPrivate: Boolean) {
        _uiState.value = _uiState.value.copy(
            isPrivate = isPrivate,
            // If making private, also make it non-anonymous
            isAnonymous = if (isPrivate) false else _uiState.value.isAnonymous
        )
    }
    
    fun updateIsAnonymous(isAnonymous: Boolean) {
        _uiState.value = _uiState.value.copy(isAnonymous = isAnonymous)
    }
    
    fun submitPrayer() {
        viewModelScope.launch {
            val currentState = _uiState.value
            
            // Validate input
            if (currentState.title.isBlank()) {
                _uiState.value = _uiState.value.copy(error = "Prayer title is required")
                return@launch
            }
            
            if (currentState.content.isBlank()) {
                _uiState.value = _uiState.value.copy(error = "Prayer content is required")
                return@launch
            }
            
            if (currentState.title.length < 3) {
                _uiState.value = _uiState.value.copy(error = "Prayer title must be at least 3 characters")
                return@launch
            }
            
            if (currentState.content.length < 10) {
                _uiState.value = _uiState.value.copy(error = "Prayer content must be at least 10 characters")
                return@launch
            }
            
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            // Create prayer request
            val prayerData = mapOf(
                "title" to currentState.title.trim(),
                "content" to currentState.content.trim(),
                "category" to currentState.category,
                "is_private" to currentState.isPrivate,
                "is_anonymous" to currentState.isAnonymous
            )
            
            prayerRepository.createPrayer(prayerData)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isSubmitSuccessful = true
                    )
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to submit prayer request"
                    )
                }
        }
    }
    
    fun clearForm() {
        _uiState.value = AddPrayerUiState()
    }
}
