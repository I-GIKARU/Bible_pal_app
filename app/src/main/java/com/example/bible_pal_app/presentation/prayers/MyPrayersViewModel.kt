package com.example.bible_pal_app.presentation.prayers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bible_pal_app.data.model.AuthState
import com.example.bible_pal_app.data.model.Prayer
import com.example.bible_pal_app.data.repository.AuthRepository
import com.example.bible_pal_app.data.repository.PrayerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MyPrayersUiState(
    val isLoading: Boolean = false,
    val prayers: List<Prayer> = emptyList(),
    val isAuthenticated: Boolean = false,
    val error: String? = null
)

class MyPrayersViewModel(
    private val prayerRepository: PrayerRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(MyPrayersUiState())
    val uiState: StateFlow<MyPrayersUiState> = _uiState.asStateFlow()
    
    init {
        observeAuthState()
        loadPrayers()
    }
    
    private fun observeAuthState() {
        viewModelScope.launch {
            authRepository.authStateFlow.collect { authState ->
                when (authState) {
                    is AuthState.Authenticated -> {
                        _uiState.value = _uiState.value.copy(isAuthenticated = true)
                        loadPrayers()
                    }
                    is AuthState.Unauthenticated -> {
                        _uiState.value = _uiState.value.copy(
                            isAuthenticated = false,
                            prayers = emptyList()
                        )
                    }
                    else -> {
                        // Handle loading and error states if needed
                    }
                }
            }
        }
    }
    
    fun loadPrayers() {
        viewModelScope.launch {
            if (!authRepository.isAuthenticated()) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isAuthenticated = false,
                    prayers = emptyList(),
                    error = "Please log in to view your prayers"
                )
                return@launch
            }
            
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            prayerRepository.getUserPrayers()
                .onSuccess { prayers ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isAuthenticated = true,
                        prayers = prayers
                    )
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isAuthenticated = true,
                        error = exception.message
                    )
                }
        }
    }
    
    fun togglePrayerAnswered(prayerId: String) {
        viewModelScope.launch {
            if (!authRepository.isAuthenticated()) {
                _uiState.value = _uiState.value.copy(error = "Please log in to manage prayers")
                return@launch
            }
            
            prayerRepository.togglePrayerAnswered(prayerId)
                .onSuccess {
                    // Refresh prayers list
                    loadPrayers()
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(error = exception.message)
                }
        }
    }
    
    fun deletePrayer(prayerId: String) {
        viewModelScope.launch {
            if (!authRepository.isAuthenticated()) {
                _uiState.value = _uiState.value.copy(error = "Please log in to delete prayers")
                return@launch
            }
            
            prayerRepository.deletePrayer(prayerId)
                .onSuccess {
                    // Remove prayer from current list
                    val updatedPrayers = _uiState.value.prayers.filter { it.id.toString() != prayerId }
                    _uiState.value = _uiState.value.copy(prayers = updatedPrayers)
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(error = exception.message)
                }
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
