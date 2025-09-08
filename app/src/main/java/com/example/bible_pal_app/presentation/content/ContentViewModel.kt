package com.example.bible_pal_app.presentation.content

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bible_pal_app.data.model.Content
import com.example.bible_pal_app.data.repository.ContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ContentUiState(
    val isLoading: Boolean = false,
    val content: List<Content> = emptyList(),
    val categories: List<String> = listOf("All", "Devotional", "Bible Study", "Sermon", "Prayer", "Testimony"),
    val error: String? = null
)

class ContentViewModel(
    private val contentRepository: ContentRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ContentUiState())
    val uiState: StateFlow<ContentUiState> = _uiState.asStateFlow()
    
    private var allContent: List<Content> = emptyList()
    
    fun loadContent() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            contentRepository.getContent()
                .onSuccess { paginatedContent ->
                    allContent = paginatedContent.items
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        content = paginatedContent.items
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
    
    fun filterByCategory(category: String) {
        val filteredContent = if (category == "All") {
            allContent
        } else {
            allContent.filter { it.category.equals(category, ignoreCase = true) }
        }
        
        _uiState.value = _uiState.value.copy(content = filteredContent)
    }
    
    fun searchContent(query: String) {
        val filteredContent = if (query.isBlank()) {
            allContent
        } else {
            allContent.filter { content ->
                content.title.contains(query, ignoreCase = true) ||
                content.description?.contains(query, ignoreCase = true) == true ||
                content.author?.displayName?.contains(query, ignoreCase = true) == true
            }
        }
        
        _uiState.value = _uiState.value.copy(content = filteredContent)
    }
}
