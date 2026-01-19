// File: java/com/example/aismarttracker/ui/habits/HabitLogScreen.kt

package com.example.aismarttracker.ui.habits

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aismarttracker.network.HabitLogResponse
import com.google.gson.Gson
import kotlinx.coroutines.launch

@Composable
fun HabitLogScreen(
    habitJson: String,
    onNavigateBack: () -> Unit,
    onNavigateToEditHabit: (String) -> Unit,
    viewModel: HabitLogViewModel = viewModel()
) {
    val habit = remember { Gson().fromJson(habitJson, com.example.aismarttracker.network.HabitResponse::class.java) }

    val scaffoldState = rememberScaffoldState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(key1 = habit.id) {
        viewModel.fetchLogs(habit.id)
    }

    LaunchedEffect(viewModel.newBadgesEarned) {
        if (viewModel.newBadgesEarned.isNotEmpty()) {
            val badgeNames = viewModel.newBadgesEarned.joinToString { it.name }
            scope.launch {
                scaffoldState.snackbarHostState.showSnackbar(
                    "New Badge Unlocked: $badgeNames!"
                )
            }
            viewModel.clearNewBadgeState()
        }
    }

    Scaffold(
        scaffoldState = scaffoldState,
        topBar = {
            TopAppBar(
                title = { Text(habit.name) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { onNavigateToEditHabit(habitJson) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Habit")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Button(
                onClick = { viewModel.addLog(habit.id, "Completed") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Log Today's Progress as 'Completed'")
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Log History", style = MaterialTheme.typography.h6)
            Divider(modifier = Modifier.padding(vertical = 8.dp))

            if (viewModel.logs.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No logs yet. Tap the button above to start!")
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(viewModel.logs) { log ->
                        LogCard(log = log)
                    }
                }
            }
        }
    }
}

@Composable
fun LogCard(log: HabitLogResponse) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(log.logDate, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(log.status, fontSize = 16.sp)
        }
    }
}