package com.example.aismarttracker.ui.dashboard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aismarttracker.network.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class DashboardViewModel : ViewModel() {
    var habits by mutableStateOf<List<HabitResponse>>(emptyList())
    var errorMessage by mutableStateOf<String?>(null)
    var recommendations by mutableStateOf<List<RecommendationResponse>>(emptyList())
    var intensitySuggestions by mutableStateOf<Map<Int, String>>(emptyMap())

    fun fetchDashboardData(userId: Int) {
        viewModelScope.launch {
            try {
                val habitsResponse = RetrofitClient.instance.getUserHabits(userId)
                val recommendationsResponse = RetrofitClient.instance.getRecommendations(userId)

                if (habitsResponse.isSuccessful) {
                    val userHabits = habitsResponse.body() ?: emptyList()
                    habits = userHabits
                    fetchIntensitySuggestions(userHabits)
                } else {
                    errorMessage = "Failed to load habits."
                }

                if (recommendationsResponse.isSuccessful) {
                    recommendations = recommendationsResponse.body() ?: emptyList()
                }
            } catch (e: Exception) {
                errorMessage = "Network error: ${e.message}"
            }
        }
    }

    fun acceptRecommendation(userId: Int, recommendation: RecommendationResponse) {
        viewModelScope.launch {
            try {
                val formatter = DateTimeFormatter.ISO_LOCAL_DATE
                val startDate = LocalDate.now().format(formatter)
                val endDate = LocalDate.now().plusDays(30).format(formatter)


                val request = HabitCreateRequest(
                    userId = userId,
                    name = recommendation.name,
                    goal = recommendation.goal,
                    category = recommendation.category,
                    frequency = "Daily",
                    startDate = startDate,
                    endDate = endDate,
                    reminderSettings = null,

                    intensity = null,
                    unit = null
                )
                val response = RetrofitClient.instance.createHabit(request)

                if (response.isSuccessful) {
                    fetchDashboardData(userId)
                } else {
                    errorMessage = "Failed to add recommended habit."
                }
            } catch (e: Exception) {
                errorMessage = "Network Error: ${e.message}"
            }
        }
    }

    private fun fetchIntensitySuggestions(habits: List<HabitResponse>) {
        viewModelScope.launch {
            val suggestions = mutableMapOf<Int, String>()
            for (habit in habits) {
                if (!habit.intensity.isNullOrBlank()) {
                    try {
                        val response = RetrofitClient.instance.getSuggestedIntensity(habit.id)
                        if (response.isSuccessful && response.body()?.suggestion != null) {
                            suggestions[habit.id] = response.body()!!.suggestion!!
                        }
                    } catch (e: Exception) { /* Ignore */ }
                }
            }
            intensitySuggestions = suggestions
        }
    }

    fun updateHabitIntensity(habit: HabitResponse, newIntensity: String) {
        viewModelScope.launch {
            try {
                val request = HabitUpdateRequest(
                    name = null, goal = null, frequency = null, startDate = null, endDate = null,
                    reminderSettings = null, category = null, unit = null,
                    intensity = newIntensity
                )
                val response = RetrofitClient.instance.updateHabit(habit.id, request)
                if(response.isSuccessful) {
                    fetchDashboardData(habit.userId)
                } else {
                    errorMessage = "Failed to update intensity."
                }
            } catch (e: Exception) {
                errorMessage = "Network error: ${e.message}"
            }
        }
    }
}
