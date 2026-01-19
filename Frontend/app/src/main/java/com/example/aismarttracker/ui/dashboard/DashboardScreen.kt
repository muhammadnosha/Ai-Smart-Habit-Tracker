// File: java/com/example/aismarttracker/ui/dashboard/DashboardScreen.kt

package com.example.aismarttracker.ui.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aismarttracker.network.HabitResponse
import com.example.aismarttracker.network.RecommendationResponse

@Composable
fun DashboardScreen(
    userId: Int,
    onNavigateToProfile: () -> Unit,
    onNavigateToCreateHabit: () -> Unit,
    onNavigateToHabitLogs: (HabitResponse) -> Unit,
    onNavigateToEditHabit: (HabitResponse) -> Unit,
    onNavigateToHabitProgress: (HabitResponse) -> Unit,
    viewModel: DashboardViewModel = viewModel()
) {
    LaunchedEffect(key1 = userId) {
        viewModel.fetchDashboardData(userId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard") },
                actions = {
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(Icons.Default.Person, contentDescription = "Profile")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToCreateHabit) {
                Icon(Icons.Default.Add, contentDescription = "Create Habit")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (viewModel.recommendations.isNotEmpty()) {
                item {
                    Text("Recommended For You ✨", style = MaterialTheme.typography.h6)
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(viewModel.recommendations) { recommendation ->
                            RecommendationCard(
                                recommendation = recommendation,
                                onAdd = { viewModel.acceptRecommendation(userId, recommendation) }
                            )
                        }
                    }
                }
                item {
                    Divider(modifier = Modifier.padding(top = 8.dp))
                }
            }

            item {
                Text("My Habits", style = MaterialTheme.typography.h6)
            }

            if (viewModel.habits.isEmpty() && viewModel.recommendations.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillParentMaxSize().padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No habits found. Tap '+' to create one or accept a recommendation!")
                    }
                }
            } else {
                items(viewModel.habits) { habit ->
                    HabitCard(
                        habit = habit,
                        onLogsClick = { onNavigateToHabitLogs(habit) },
                        onEditClick = { onNavigateToEditHabit(habit) },
                        onProgressClick = { onNavigateToHabitProgress(habit) }
                    )
                }
            }
        }
    }
}

@Composable
fun HabitCard(
    habit: HabitResponse,
    onLogsClick: () -> Unit,
    onEditClick: () -> Unit,
    onProgressClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onLogsClick),
        elevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(habit.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Goal: ${habit.goal}", style = MaterialTheme.typography.body2)
            Text("Frequency: ${habit.frequency}", style = MaterialTheme.typography.body2)
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onLogsClick) {
                    Text("Logs", color = Color.Black)
                }
                OutlinedButton(onClick = onEditClick) {
                    Text("Edit", color = Color.Black)
                }

                Button(onClick = onProgressClick) {
                    Text("Progress")
                }
            }
        }
    }
}

@Composable
fun RecommendationCard(recommendation: RecommendationResponse, onAdd: () -> Unit) {
    Card(
        elevation = 4.dp,
        modifier = Modifier.width(220.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(recommendation.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    recommendation.goal,
                    style = MaterialTheme.typography.body2,
                    maxLines = 3,
                    modifier = Modifier.heightIn(min = 40.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) {
                Text("Add Habit")
            }
        }
    }
}