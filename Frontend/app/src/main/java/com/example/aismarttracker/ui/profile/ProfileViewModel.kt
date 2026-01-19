package com.example.aismarttracker.ui.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aismarttracker.network.ProfileUpdateRequest
import com.example.aismarttracker.network.RetrofitClient
// --- ⬇️ IMPORT NEW DTO ⬇️ ---
import com.example.aismarttracker.network.UserBadgeResponse
import kotlinx.coroutines.launch

sealed class ProfileUiState {
    object Loading : ProfileUiState()
    data class Success(
        val name: String,
        val age: String,
        val preferences: String,
        val points: Int,
        val badges: List<UserBadgeResponse>
    ) : ProfileUiState()
    data class Error(val message: String) : ProfileUiState()
}

class ProfileViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    var uiState: ProfileUiState by mutableStateOf(ProfileUiState.Loading)
        private set

    private val userId: Int = savedStateHandle.get<Int>("userId") ?: -1

    init {
        loadUserProfile()
    }

    fun loadUserProfile() {
        if (userId == -1) {
            uiState = ProfileUiState.Error("User ID not found.")
            return
        }

        viewModelScope.launch {
            uiState = ProfileUiState.Loading
            try {
                val profileResponse = RetrofitClient.instance.getProfile(userId)
                val badgesResponse = RetrofitClient.instance.getUserBadges(userId)

                if (profileResponse.isSuccessful && profileResponse.body() != null && badgesResponse.isSuccessful) {
                    val profile = profileResponse.body()!!
                    val badges = badgesResponse.body() ?: emptyList()
                    uiState = ProfileUiState.Success(
                        name = profile.name ?: "",
                        age = profile.age?.toString() ?: "",
                        preferences = profile.preferences ?: "",
                        points = profile.points,
                        badges = badges
                    )
                } else {
                    uiState = ProfileUiState.Error("Failed to load profile or badges.")
                }
            } catch (e: Exception) {
                uiState = ProfileUiState.Error("Network error: ${e.message}")
            }
        }
    }

    fun updateUserProfile(name: String, age: String, preferences: String) {
        if (userId == -1) return

        val currentState = uiState
        if (currentState !is ProfileUiState.Success) return

        viewModelScope.launch {
            uiState = currentState.copy(name = name, age = age, preferences = preferences)
            try {
                val ageInt = age.toIntOrNull()
                val request = ProfileUpdateRequest(name, ageInt, preferences)
                val response = RetrofitClient.instance.updateProfile(userId, request)

                if (!response.isSuccessful) {
                    loadUserProfile()
                }
            } catch (e: Exception) {
                uiState = ProfileUiState.Error("Update failed: ${e.message}")
                loadUserProfile()
            }
        }
    }
}