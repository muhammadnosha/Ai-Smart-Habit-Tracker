
package com.example.aismarttracker.ui.habits

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aismarttracker.network.HabitCreateRequest
import com.example.aismarttracker.network.HabitResponse
import com.example.aismarttracker.network.RetrofitClient
import kotlinx.coroutines.launch

class CreateHabitViewModel : ViewModel() {
    var habitName by mutableStateOf("")
    var goal by mutableStateOf("")
    var frequency by mutableStateOf("")
    var category by mutableStateOf("")
    // --- ADD THESE NEW STATES ---
    var intensity by mutableStateOf("")
    var unit by mutableStateOf("")
    var startDate by mutableStateOf("")
    var endDate by mutableStateOf("")
    var reminder by mutableStateOf("")

    var creationSuccess by mutableStateOf<HabitResponse?>(null)
    var errorMessage by mutableStateOf<String?>(null)

    fun createHabit(userId: Int) {
        if (habitName.isBlank() || goal.isBlank() || frequency.isBlank() || startDate.isBlank() || endDate.isBlank()) {
            errorMessage = "Please fill in all required fields."
            return
        }

        viewModelScope.launch {
            try {
                val request = HabitCreateRequest(
                    userId = userId,
                    name = habitName,
                    goal = goal,
                    frequency = frequency,
                    startDate = startDate,
                    endDate = endDate,
                    reminderSettings = reminder.ifBlank { null },
                    category = category.ifBlank { "General" },
                    // --- PASS THE NEW FIELDS ---
                    intensity = intensity.ifBlank { null },
                    unit = unit.ifBlank { null }
                )
                val response = RetrofitClient.instance.createHabit(request)
                if (response.isSuccessful && response.body() != null) {
                    creationSuccess = response.body()
                    clearFields()
                } else {
                    errorMessage = "Error creating habit: ${response.errorBody()?.string()}"
                }
            } catch (e: Exception) {
                errorMessage = "Network error: ${e.message}"
            }
        }
    }

    fun clearMessages() {
        errorMessage = null
        creationSuccess = null
    }

    private fun clearFields() {
        habitName = ""
        goal = ""
        frequency = ""
        category = ""
        intensity = ""
        unit = ""
        startDate = ""
        endDate = ""
        reminder = ""
    }
}