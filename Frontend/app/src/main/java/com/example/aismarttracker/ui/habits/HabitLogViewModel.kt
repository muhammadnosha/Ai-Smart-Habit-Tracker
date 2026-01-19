// File: java/com/example/aismarttracker/ui/habits/HabitLogViewModel.kt

package com.example.aismarttracker.ui.habits

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aismarttracker.network.HabitLogCreateRequest
import com.example.aismarttracker.network.HabitLogResponse
import com.example.aismarttracker.network.RetrofitClient
import com.example.aismarttracker.network.BadgeResponse
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HabitLogViewModel : ViewModel() {
    var logs by mutableStateOf<List<HabitLogResponse>>(emptyList())
    var errorMessage by mutableStateOf<String?>(null)

    var newBadgesEarned by mutableStateOf<List<BadgeResponse>>(emptyList())

    fun fetchLogs(habitId: Int) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getHabitLogs(habitId)
                if (response.isSuccessful) {
                    logs = response.body()?.sortedByDescending { it.logDate } ?: emptyList()
                } else {
                    errorMessage = "Failed to load logs."
                }
            } catch (e: Exception) {
                errorMessage = "Network error: ${e.message}"
            }
        }
    }

    fun addLog(habitId: Int, status: String) {
        viewModelScope.launch {
            try {
                val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                val request = HabitLogCreateRequest(logDate = currentDate, status = status)

                val response = RetrofitClient.instance.createHabitLog(habitId, request)
                if (response.isSuccessful && response.body() != null) {
                    // Update new badges state to trigger UI
                    newBadgesEarned = response.body()!!.newBadges
                    fetchLogs(habitId)
                } else {
                    errorMessage = "Failed to add log."
                }
            } catch (e: Exception) {
                errorMessage = "Network error: ${e.message}"
            }
        }
    }

    fun clearNewBadgeState() {
        newBadgesEarned = emptyList()
    }
}