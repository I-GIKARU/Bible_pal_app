package com.example.bible_pal_app.presentation.community

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bible_pal_app.data.model.AuthState
import com.example.bible_pal_app.data.model.Group
import com.example.bible_pal_app.data.model.Prayer
import com.example.bible_pal_app.data.model.User
import com.example.bible_pal_app.data.model.Charity
import com.example.bible_pal_app.data.repository.AuthRepository
import com.example.bible_pal_app.data.repository.GroupRepository
import com.example.bible_pal_app.data.repository.PrayerRepository
import com.example.bible_pal_app.data.repository.DonationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class CommunityUiState(
    val isLoading: Boolean = false,
    val charities: List<Charity> = emptyList(),
    val discoverGroups: List<Group> = emptyList(),
    val pastors: List<User> = emptyList(),
    val communityPrayers: List<Prayer> = emptyList(),
    val error: String? = null,
    val successMessage: String? = null,
    val isLoggedIn: Boolean = false,
    val joiningGroupId: String? = null // Track which group is being joined
)

class CommunityViewModel(
    private val groupRepository: GroupRepository,
    private val prayerRepository: PrayerRepository,
    private val donationRepository: DonationRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(CommunityUiState())
    val uiState: StateFlow<CommunityUiState> = _uiState.asStateFlow()
    
    init {
        observeAuthState()
        loadData()
    }
    
    private fun observeAuthState() {
        viewModelScope.launch {
            authRepository.authStateFlow.collect { authState ->
                when (authState) {
                    is AuthState.Authenticated -> {
                        _uiState.value = _uiState.value.copy(isLoggedIn = true)
                        android.util.Log.d("CommunityViewModel", "User authenticated - reloading data")
                        loadData()
                    }
                    is AuthState.Unauthenticated -> {
                        _uiState.value = _uiState.value.copy(isLoggedIn = false)
                        android.util.Log.d("CommunityViewModel", "User unauthenticated")
                    }
                    else -> {
                        // Handle loading and error states if needed
                    }
                }
            }
        }
    }
    
    fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null, successMessage = null)
            
            try {
                android.util.Log.d("CommunityViewModel", "Starting to load community data...")
                
                // Load charities
                android.util.Log.d("CommunityViewModel", "Loading charities...")
                donationRepository.getCommunityCharities()
                    .onSuccess { charities ->
                        android.util.Log.d("CommunityViewModel", "Loaded ${charities.size} charities")
                        _uiState.value = _uiState.value.copy(charities = charities)
                    }
                    .onFailure { exception ->
                        android.util.Log.e("CommunityViewModel", "Failed to load charities: ${exception.message}", exception)
                        _uiState.value = _uiState.value.copy(error = "Failed to load charities: ${exception.message}")
                    }
                
                // Load community groups from the API
                android.util.Log.d("CommunityViewModel", "Loading community groups...")
                groupRepository.getCommunityGroups()
                    .onSuccess { communityGroups ->
                        android.util.Log.d("CommunityViewModel", "Loaded ${communityGroups.size} community groups")
                        _uiState.value = _uiState.value.copy(discoverGroups = communityGroups)
                    }
                    .onFailure { exception ->
                        android.util.Log.e("CommunityViewModel", "Failed to load community groups: ${exception.message}", exception)
                        _uiState.value = _uiState.value.copy(error = "Failed to load groups: ${exception.message}")
                    }
                
                // Load pastors (only if logged in)
                if (_uiState.value.isLoggedIn) {
                    groupRepository.getPastors()
                        .onSuccess { pastors ->
                            android.util.Log.d("CommunityViewModel", "Loaded ${pastors.size} pastors")
                            _uiState.value = _uiState.value.copy(pastors = pastors)
                        }
                        .onFailure { exception ->
                            android.util.Log.e("CommunityViewModel", "Failed to load pastors: ${exception.message}", exception)
                            // Continue even if pastors fail to load
                        }
                }
                
                // Always set loading to false at the end
                _uiState.value = _uiState.value.copy(isLoading = false)
                android.util.Log.d("CommunityViewModel", "Finished loading community data")
                
            } catch (e: Exception) {
                android.util.Log.e("CommunityViewModel", "Unexpected error in loadData: ${e.message}", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Unexpected error: ${e.message}"
                )
            }
        }
    }
    
    fun loadCommunityPrayers() {
        viewModelScope.launch {
            try {
                prayerRepository.getCommunityPrayers()
                    .onSuccess { prayers ->
                        android.util.Log.d("CommunityViewModel", "Loaded ${prayers.size} community prayers")
                        _uiState.value = _uiState.value.copy(communityPrayers = prayers)
                    }
                    .onFailure { exception ->
                        android.util.Log.e("CommunityViewModel", "Failed to load community prayers: ${exception.message}")
                        _uiState.value = _uiState.value.copy(error = exception.message)
                    }
            } catch (e: Exception) {
                android.util.Log.e("CommunityViewModel", "Exception in loadCommunityPrayers: ${e.message}", e)
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
    
    fun joinGroup(groupId: String) {
        viewModelScope.launch {
            // Check if user is logged in
            if (!_uiState.value.isLoggedIn) {
                _uiState.value = _uiState.value.copy(error = "Please log in to join groups")
                return@launch
            }
            
            // Set joining state
            _uiState.value = _uiState.value.copy(
                joiningGroupId = groupId,
                error = null,
                successMessage = null
            )
            
            android.util.Log.d("CommunityViewModel", "Attempting to join group $groupId")
            
            groupRepository.joinGroup(groupId.toString())
                .onSuccess {
                    android.util.Log.d("CommunityViewModel", "Successfully joined group")
                    _uiState.value = _uiState.value.copy(
                        joiningGroupId = null,
                        successMessage = "Successfully joined group!"
                    )
                    // Refresh data after joining
                    loadData()
                }
                .onFailure { exception ->
                    android.util.Log.e("CommunityViewModel", "Failed to join group: ${exception.message}", exception)
                    
                    val errorMessage = when {
                        exception.message?.contains("Already a member", ignoreCase = true) == true -> 
                            "You are already a member of this group"
                        exception.message?.contains("Not found", ignoreCase = true) == true -> 
                            "Group not found"
                        exception.message?.contains("Unauthorized", ignoreCase = true) == true -> 
                            "Please log in to join groups"
                        else -> "Failed to join group: ${exception.message}"
                    }
                    
                    _uiState.value = _uiState.value.copy(
                        joiningGroupId = null,
                        error = errorMessage
                    )
                }
        }
    }
    
    fun leaveGroup(groupId: Int) {
        viewModelScope.launch {
            // Check if user is logged in
            if (!_uiState.value.isLoggedIn) {
                _uiState.value = _uiState.value.copy(error = "Please log in to leave groups")
                return@launch
            }
            
            android.util.Log.d("CommunityViewModel", "Attempting to leave group $groupId")
            
            groupRepository.leaveGroup(groupId.toString())
                .onSuccess {
                    android.util.Log.d("CommunityViewModel", "Successfully left group $groupId")
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Successfully left the group"
                    )
                    // Refresh data after leaving
                    loadData()
                }
                .onFailure { exception ->
                    android.util.Log.e("CommunityViewModel", "Failed to leave group: ${exception.message}", exception)
                    _uiState.value = _uiState.value.copy(error = "Failed to leave group: ${exception.message}")
                }
        }
    }
    
    fun prayForRequest(prayerId: Int) {
        viewModelScope.launch {
            try {
                // TODO: Implement API call to track prayer interaction
                android.util.Log.d("CommunityViewModel", "User prayed for prayer request: $prayerId")
                _uiState.value = _uiState.value.copy(
                    successMessage = "Thank you for praying! 🙏"
                )
                
                // Clear success message after 3 seconds
                delay(3000)
                if (_uiState.value.successMessage == "Thank you for praying! 🙏") {
                    _uiState.value = _uiState.value.copy(successMessage = null)
                }
            } catch (e: Exception) {
                android.util.Log.e("CommunityViewModel", "Error in prayForRequest: ${e.message}", e)
                _uiState.value = _uiState.value.copy(error = "Failed to record prayer")
            }
        }
    }
    
    fun clearMessages() {
        _uiState.value = _uiState.value.copy(error = null, successMessage = null)
    }
    
    private fun formatTimeAgo(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS", Locale.getDefault())
            val date = inputFormat.parse(dateString)
            val now = Date()
            val diffInMillis = now.time - (date?.time ?: 0)
            
            val minutes = diffInMillis / (1000 * 60)
            val hours = diffInMillis / (1000 * 60 * 60)
            val days = diffInMillis / (1000 * 60 * 60 * 24)
            
            when {
                minutes < 60 -> "${minutes}m ago"
                hours < 24 -> "${hours}h ago"
                days < 7 -> "${days}d ago"
                else -> {
                    val outputFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
                    outputFormat.format(date ?: Date())
                }
            }
        } catch (e: Exception) {
            "Recently"
        }
    }
}
