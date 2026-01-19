package com.example.aismarttracker.ui.habits

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aismarttracker.network.HabitResponse
import com.google.gson.Gson
import java.time.LocalDate

@Composable
fun HabitProgressScreen(
    habitJson: String,
    onNavigateBack: () -> Unit,
    viewModel: HabitProgressViewModel = viewModel()
) {
    val habit = remember { Gson().fromJson(habitJson, HabitResponse::class.java) }

    LaunchedEffect(key1 = habit.id) {
        viewModel.loadProgress(habit)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${habit.name} - Progress") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (viewModel.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (viewModel.errorMessage != null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = viewModel.errorMessage ?: "An error occurred.",
                    color = MaterialTheme.colors.error,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                viewModel.progressStats?.let { stats ->
                    ProgressStatsCard(stats = stats)
                    ActivityHeatmap(heatmapData = stats.heatmapData)
                }
            }
        }
    }
}

@Composable
fun ProgressStatsCard(stats: HabitProgressStats) {
    Card(elevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Statistics", style = MaterialTheme.typography.h6)
            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Overall Completion", modifier = Modifier.weight(1f))
                LinearProgressIndicator(
                    progress = stats.completionPercentage / 100f,
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                )
                Text(
                    "${"%.1f".format(stats.completionPercentage)}%",
                    modifier = Modifier
                        .weight(0.5f)
                        .padding(start = 8.dp),
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                StatItem(title = "Current Streak", value = "${stats.currentStreak} Days")
                StatItem(title = "Longest Streak", value = "${stats.longestStreak} Days")
            }
        }
    }
}

@Composable
fun StatItem(title: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = title, style = MaterialTheme.typography.caption)
        Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ActivityHeatmap(heatmapData: Map<LocalDate, Boolean>) {
    Card(elevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Activity Heatmap", style = MaterialTheme.typography.h6)
            Spacer(modifier = Modifier.height(12.dp))

            val sortedDays = heatmapData.keys.toList().sorted()
            if (sortedDays.isNotEmpty()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    listOf("S", "M", "T", "W", "T", "F", "S").forEach { day ->
                        Text(day, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))

                val firstDayOfWeek = sortedDays.first().dayOfWeek.value % 7
                val paddedDays = List(firstDayOfWeek) { null } + sortedDays
                val weeks = paddedDays.chunked(7)

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    weeks.forEach { week ->
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            week.forEach { day ->
                                val color = if (day != null) {
                                    if (heatmapData[day] == true) Color(0xFF4CAF50) else Color.LightGray.copy(alpha = 0.5f)
                                } else {
                                    Color.Transparent
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(color)
                                )
                            }
                            // Add spacers if the last week is not full
                            if (week.size < 7) {
                                for (i in 0 until (7 - week.size)) {
                                    Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                }
                            }
                        }
                    }
                }
            } else {
                Text("No data available for heatmap.")
            }
        }
    }
}