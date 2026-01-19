package com.example.aismarttracker.ui.habits

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aismarttracker.network.HabitLogResponse
import com.example.aismarttracker.network.HabitResponse
import com.example.aismarttracker.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

data class HabitProgressStats(
    val completionPercentage: Float = 0f,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val heatmapData: Map<LocalDate, Boolean> = emptyMap()
)

class HabitProgressViewModel : ViewModel() {
    var progressStats by mutableStateOf<HabitProgressStats?>(null)
    var errorMessage by mutableStateOf<String?>(null)
    var isLoading by mutableStateOf(false)

    fun loadProgress(habit: HabitResponse) {
        isLoading = true
        errorMessage = null
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getHabitLogs(habit.id)

                if (response.isSuccessful) {
                    val logs = response.body() ?: emptyList()

                    val stats = withContext(Dispatchers.Default) {
                        calculateStats(habit, logs)
                    }
                    progressStats = stats

                } else {
                    errorMessage = "Failed to load habit logs."
                }
            } catch (e: Exception) {
                errorMessage = "Network error: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }


    private fun calculateStats(habit: HabitResponse, logs: List<HabitLogResponse>): HabitProgressStats {
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE
        val startDate = LocalDate.parse(habit.startDate, formatter)
        val endDate = LocalDate.parse(habit.endDate, formatter)
        val today = LocalDate.now()

        val completedDates = logs
            .filter { it.status.equals("Completed", ignoreCase = true) }
            .map { LocalDate.parse(it.logDate, formatter) }
            .toSet()

        val daysPassed = ChronoUnit.DAYS.between(startDate, if (today.isAfter(endDate)) endDate else today) + 1
        val completionPercentage = if (daysPassed > 0) {
            (completedDates.size.toFloat() / daysPassed.toFloat()) * 100
        } else 0f

        val sortedDates = completedDates.toList().sorted()
        var currentStreak = 0
        var longestStreak = 0

        if (sortedDates.isNotEmpty()) {
            var tempStreak = 0
            for (i in sortedDates.indices) {
                tempStreak++
                if (i < sortedDates.size - 1 && ChronoUnit.DAYS.between(sortedDates[i], sortedDates[i + 1]) > 1) {
                    if (tempStreak > longestStreak) {
                        longestStreak = tempStreak
                    }
                    tempStreak = 0
                }
            }
            if (tempStreak > longestStreak) {
                longestStreak = tempStreak
            }

            if (sortedDates.last() == today || sortedDates.last() == today.minusDays(1)) {
                var streakDate = sortedDates.last()
                var streakIndex = sortedDates.size - 1
                while (streakIndex >= 0 && (sortedDates[streakIndex] == streakDate)) {
                    currentStreak++
                    streakIndex--
                    streakDate = streakDate.minusDays(1)
                }
            }
        }

        val heatmapData = mutableMapOf<LocalDate, Boolean>()
        var currentDate = startDate
        val heatmapEndDate = if (endDate.isAfter(today)) today else endDate
        while (!currentDate.isAfter(heatmapEndDate)) {
            heatmapData[currentDate] = completedDates.contains(currentDate)
            currentDate = currentDate.plusDays(1)
        }

        return HabitProgressStats(
            completionPercentage = completionPercentage,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            heatmapData = heatmapData
        )
    }
}