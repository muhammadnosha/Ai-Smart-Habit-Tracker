package com.example.aismarttracker.ui.habits

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aismarttracker.network.HabitResponse
import com.example.aismarttracker.network.HabitUpdateRequest
import com.example.aismarttracker.network.RetrofitClient
import kotlinx.coroutines.launch

class EditHabitViewModel : ViewModel() {

    var successMessage by mutableStateOf<String?>(null)
    var errorMessage by mutableStateOf<String?>(null)

    private var originalHabit by mutableStateOf<HabitResponse?>(null)
    var habitName by mutableStateOf("")
    var goal by mutableStateOf("")
    var frequency by mutableStateOf("")
    var category by mutableStateOf("")
    // --- ⬇️ ADD THESE NEW STATES ⬇️ ---
    var intensity by mutableStateOf("")
    var unit by mutableStateOf("")
    var startDate by mutableStateOf("")
    var endDate by mutableStateOf("")
    var reminder by mutableStateOf("")

    fun initializeHabit(habitToEdit: HabitResponse) {
        originalHabit = habitToEdit
        habitName = habitToEdit.name
        goal = habitToEdit.goal
        frequency = habitToEdit.frequency
        category = habitToEdit.category ?: ""
        // --- ⬇️ INITIALIZE THE NEW FIELDS ⬇️ ---
        intensity = habitToEdit.intensity ?: ""
        unit = habitToEdit.unit ?: ""
        startDate = habitToEdit.startDate
        endDate = habitToEdit.endDate
        reminder = habitToEdit.reminderSettings ?: ""
    }

    fun getUpdatedHabit(): HabitResponse? {
        return originalHabit?.copy(
            name = habitName,
            goal = goal,
            frequency = frequency,
            category = category,
            // --- ⬇️ INCLUDE NEW FIELDS IN THE COPY ⬇️ ---
            intensity = intensity,
            unit = unit,
            startDate = startDate,
            endDate = endDate,
            reminderSettings = reminder.ifBlank { null }
        )
    }

    fun updateHabit() {
        val currentHabit = originalHabit ?: return
        if (habitName.isBlank() || goal.isBlank() || frequency.isBlank() || startDate.isBlank() || endDate.isBlank()) {
            errorMessage = "Please fill in all required fields."
            return
        }

        viewModelScope.launch {
            try {
                val request = HabitUpdateRequest(
                    name = habitName,
                    goal = goal,
                    frequency = frequency,
                    startDate = startDate,
                    endDate = endDate,
                    reminderSettings = reminder.ifBlank { null },
                    category = category.ifBlank { "General" },
                    intensity = intensity.ifBlank { null },
                    unit = unit.ifBlank { null }
                )
                val response = RetrofitClient.instance.updateHabit(currentHabit.id, request)
                if (response.isSuccessful) {
                    originalHabit = response.body() // Update local state with response
                    successMessage = "Habit updated successfully!"
                } else {
                    errorMessage = "Error updating habit: ${response.errorBody()?.string()}"
                }
            } catch (e: Exception) {
                errorMessage = "Network error: ${e.message}"
            }
        }
    }

    fun deleteHabit() {
        val habitId = originalHabit?.id ?: return
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.deleteHabit(habitId)
                if (response.isSuccessful) {
                    successMessage = "Habit deleted successfully!"
                } else {
                    errorMessage = "Error deleting habit: ${response.errorBody()?.string()}"
                }
            } catch (e: Exception) {
                errorMessage = "Network error: ${e.message}"
            }
        }
    }

    fun clearMessages() {
        successMessage = null
        errorMessage = null
    }
}
