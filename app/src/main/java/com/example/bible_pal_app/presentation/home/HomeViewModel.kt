package com.example.bible_pal_app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bible_pal_app.data.model.*
import com.example.bible_pal_app.data.repository.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = false,
    val allContent: List<Content> = emptyList(), // For status display
    val featuredContent: List<Content> = emptyList(),
    val featuredProducts: List<Product> = emptyList(),
    val categories: List<ContentCategory> = emptyList(),
    val recentPrayers: List<Prayer> = emptyList(),
    val error: String? = null
)

class HomeViewModel(
    private val contentRepository: ContentRepository,
    private val productRepository: ProductRepository,
    private val prayerRepository: PrayerRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    init {
        loadHomeData()
    }
    
    fun loadHomeData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                // Load all content for status display
                android.util.Log.d("HomeViewModel", "Loading all content...")
                contentRepository.getAllContent()
                    .onSuccess { content ->
                        android.util.Log.d("HomeViewModel", "Loaded ${content.size} content items")
                        content.forEach { item ->
                            android.util.Log.d("HomeViewModel", "Content: id=${item.id}, title=${item.title}, type=${item.contentType}")
                        }
                        _uiState.value = _uiState.value.copy(allContent = content)
                    }
                    .onFailure { exception ->
                        android.util.Log.e("HomeViewModel", "Failed to load all content: ${exception.message}", exception)
                        // Don't set error for content loading failure, just log it
                    }
                
                // Load featured content
                contentRepository.getFeaturedContent()
                    .onSuccess { content ->
                        _uiState.value = _uiState.value.copy(featuredContent = content)
                    }
                
                // Load featured products
                productRepository.getFeaturedProducts()
                    .onSuccess { products ->
                        _uiState.value = _uiState.value.copy(featuredProducts = products)
                    }
                
                // Load recent prayers
                prayerRepository.getPrayers()
                    .onSuccess { paginatedPrayers ->
                        _uiState.value = _uiState.value.copy(recentPrayers = paginatedPrayers.items.take(5))
                    }
                
                _uiState.value = _uiState.value.copy(isLoading = false)
                
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load home data"
                )
            }
        }
    }
    
    fun refresh() {
        loadHomeData()
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
