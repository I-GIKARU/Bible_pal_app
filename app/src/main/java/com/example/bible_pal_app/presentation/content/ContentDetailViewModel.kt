package com.example.bible_pal_app.presentation.content

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bible_pal_app.data.model.Content
import com.example.bible_pal_app.data.repository.ContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ContentDetailUiState(
    val isLoading: Boolean = false,
    val content: Content? = null,
    val error: String? = null
)

class ContentDetailViewModel(
    private val contentRepository: ContentRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ContentDetailUiState())
    val uiState: StateFlow<ContentDetailUiState> = _uiState.asStateFlow()
    
    fun loadContent(contentId: String) {
        android.util.Log.d("ContentDetailViewModel", "Loading content with ID: $contentId")
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            contentRepository.getContentById(contentId)
                .onSuccess { content ->
                    android.util.Log.d("ContentDetailViewModel", "Successfully loaded content: ${content.title}")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        content = content
                    )
                    
                    // Track view
                    trackContentView(contentId)
                }
                .onFailure { exception ->
                    android.util.Log.e("ContentDetailViewModel", "Failed to load content: ${exception.message}", exception)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to load content"
                    )
                }
        }
    }
    
    fun toggleLike() {
        val currentContent = _uiState.value.content ?: return
        
        viewModelScope.launch {
            contentRepository.toggleContentLike(currentContent.id)
                .onSuccess { updatedContent ->
                    _uiState.value = _uiState.value.copy(content = updatedContent)
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(error = exception.message)
                }
        }
    }
    
    fun toggleBookmark() {
        val currentContent = _uiState.value.content ?: return
        
        viewModelScope.launch {
            contentRepository.toggleContentBookmark(currentContent.id)
                .onSuccess {
                    // TODO: Update bookmark status in content model
                    // For now, just show a success message
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(error = exception.message)
                }
        }
    }
    
    fun shareContent() {
        val currentContent = _uiState.value.content ?: return
        
        // TODO: Implement actual sharing functionality
        // For now, just track the share event
        viewModelScope.launch {
            contentRepository.trackContentShare(currentContent.id)
                .onSuccess {
                    // Share tracked successfully
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(error = exception.message)
                }
        }
    }
    
    private fun trackContentView(contentId: String) {
        viewModelScope.launch {
            contentRepository.trackContentView(contentId)
                .onFailure { exception ->
                    // Silently fail view tracking - not critical
                    println("Failed to track content view: ${exception.message}")
                }
        }
    }
}
