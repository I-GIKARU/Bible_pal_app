package com.example.bible_pal_app.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bible_pal_app.data.model.AuthState
import com.example.bible_pal_app.data.model.Group
import com.example.bible_pal_app.data.repository.AuthRepository
import com.example.bible_pal_app.data.repository.GroupRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MyGroupsUiState(
    val isLoading: Boolean = false,
    val groups: List<Group> = emptyList(),
    val error: String? = null,
    val isLoggedIn: Boolean = false,
    val leavingGroupId: String? = null
)

class MyGroupsViewModel(
    private val groupRepository: GroupRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(MyGroupsUiState())
    val uiState: StateFlow<MyGroupsUiState> = _uiState.asStateFlow()
    
    init {
        observeAuthState()
        loadMyGroups()
    }
    
    private fun observeAuthState() {
        viewModelScope.launch {
            authRepository.authStateFlow.collect { authState ->
                when (authState) {
                    is AuthState.Authenticated -> {
                        _uiState.value = _uiState.value.copy(isLoggedIn = true)
                        loadMyGroups()
                    }
                    is AuthState.Unauthenticated -> {
                        _uiState.value = _uiState.value.copy(
                            isLoggedIn = false,
                            groups = emptyList()
                        )
                    }
                    else -> {
                        // Handle loading and error states if needed
                    }
                }
            }
        }
    }
    
    fun loadMyGroups() {
        viewModelScope.launch {
            if (!authRepository.isAuthenticated()) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isLoggedIn = false,
                    error = "Please log in to view your groups"
                )
                return@launch
            }
            
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            groupRepository.getUserGroups()
                .onSuccess { groups ->
                    android.util.Log.d("MyGroupsViewModel", "Loaded ${groups.size} user groups")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        groups = groups
                    )
                }
                .onFailure { exception ->
                    android.util.Log.e("MyGroupsViewModel", "Failed to load user groups: ${exception.message}")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Failed to load your groups: ${exception.message}"
                    )
                }
        }
    }
    
    fun leaveGroup(groupId: String) {
        viewModelScope.launch {
            if (!authRepository.isAuthenticated()) {
                _uiState.value = _uiState.value.copy(error = "Please log in to leave groups")
                return@launch
            }
            
            _uiState.value = _uiState.value.copy(
                leavingGroupId = groupId,
                error = null
            )
            
            android.util.Log.d("MyGroupsViewModel", "Attempting to leave group $groupId")
            
            groupRepository.leaveGroup(groupId.toString())
                .onSuccess {
                    android.util.Log.d("MyGroupsViewModel", "Successfully left group $groupId")
                    _uiState.value = _uiState.value.copy(leavingGroupId = null)
                    // Refresh groups after leaving
                    loadMyGroups()
                }
                .onFailure { exception ->
                    android.util.Log.e("MyGroupsViewModel", "Failed to leave group: ${exception.message}")
                    _uiState.value = _uiState.value.copy(
                        leavingGroupId = null,
                        error = "Failed to leave group: ${exception.message}"
                    )
                }
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
