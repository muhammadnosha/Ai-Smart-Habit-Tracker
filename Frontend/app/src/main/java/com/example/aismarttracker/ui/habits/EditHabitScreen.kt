
package com.example.aismarttracker.ui.habits

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aismarttracker.network.HabitResponse
import com.example.aismarttracker.utils.ExactAlarmPermissionCard
import com.example.aismarttracker.utils.NotificationScheduler

@Composable
fun EditHabitScreen(
    habit: HabitResponse,
    onNavigateBack: () -> Unit,
    viewModel: EditHabitViewModel = viewModel()
) {
    val scaffoldState = rememberScaffoldState()
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    var reminderHour by remember { mutableStateOf("") }
    var reminderMinute by remember { mutableStateOf("") }

    val hasAlarmPermission by remember {
        mutableStateOf(NotificationScheduler.hasExactAlarmPermission(context))
    }

    LaunchedEffect(key1 = habit) {
        viewModel.initializeHabit(habit)
        habit.reminderSettings?.split(":")?.let {
            if (it.size == 2) {
                reminderHour = it[0]
                reminderMinute = it[1]
            }
        }
    }

    LaunchedEffect(viewModel.successMessage) {
        viewModel.successMessage?.let { message ->
            scaffoldState.snackbarHostState.showSnackbar(message)
            if (message.contains("updated")) {
                NotificationScheduler.cancelHabitReminder(context, habit.id)
                viewModel.getUpdatedHabit()?.let { updatedHabit ->
                    if (!updatedHabit.reminderSettings.isNullOrBlank()) {
                        NotificationScheduler.scheduleHabitReminder(context, updatedHabit)
                        Toast.makeText(context, "Reminder updated for ${updatedHabit.reminderSettings}", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Reminder removed.", Toast.LENGTH_SHORT).show()
                    }
                }
                onNavigateBack()
            }
            if (message.contains("deleted")) {
                NotificationScheduler.cancelHabitReminder(context, habit.id)
                Toast.makeText(context, "Reminder cancelled.", Toast.LENGTH_SHORT).show()
                onNavigateBack()
            }
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(viewModel.errorMessage) {
        viewModel.errorMessage?.let {
            scaffoldState.snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        scaffoldState = scaffoldState,
        topBar = {
            TopAppBar(
                title = { Text("Edit Habit") },
                navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back") } },
                actions = { IconButton(onClick = { showDeleteDialog = true }) { Icon(Icons.Filled.Delete, contentDescription = "Delete Habit", tint = Color.White) } }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(value = viewModel.habitName, onValueChange = { viewModel.habitName = it }, label = { Text("Habit Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = viewModel.goal, onValueChange = { viewModel.goal = it }, label = { Text("Goal") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = viewModel.frequency, onValueChange = { viewModel.frequency = it }, label = { Text("Frequency") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = viewModel.startDate, onValueChange = { viewModel.startDate = it }, label = { Text("Start Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = viewModel.endDate, onValueChange = { viewModel.endDate = it }, label = { Text("End Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())

            if (hasAlarmPermission) {
                Text("Reminder Time (Optional)", modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = reminderHour, onValueChange = { if (it.length <= 2) reminderHour = it }, placeholder = { Text("Hour (0-23)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = reminderMinute, onValueChange = { if (it.length <= 2) reminderMinute = it }, placeholder = { Text("Minute (0-59)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
            } else {
                ExactAlarmPermissionCard()
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val reminderValid = validateAndSetReminderForEdit(context, reminderHour, reminderMinute, viewModel)
                    if(reminderValid) {
                        viewModel.updateHabit()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Save Changes")
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Habit") },
            text = { Text("Are you sure you want to delete this habit? This action cannot be undone.") },
            confirmButton = { Button(onClick = { viewModel.deleteHabit(); showDeleteDialog = false }, colors = ButtonDefaults.buttonColors(backgroundColor = Color.Red)) { Text("Delete", color = Color.White) } },
            dismissButton = { Button(onClick = { showDeleteDialog = false }) { Text("Cancel") } }
        )
    }
}

private fun validateAndSetReminderForEdit(context: Context, hour: String, minute: String, viewModel: EditHabitViewModel): Boolean {
    if (hour.isBlank() && minute.isBlank()) {
        viewModel.reminder = ""
        return true
    }
    if (hour.isNotBlank() && minute.isNotBlank()) {
        val hourInt = hour.toIntOrNull()
        val minuteInt = minute.toIntOrNull()
        if (hourInt in 0..23 && minuteInt in 0..59) {
            viewModel.reminder = "${hourInt.toString().padStart(2, '0')}:${minuteInt.toString().padStart(2, '0')}"
            return true
        }
    }
    Toast.makeText(context, "Invalid time. Please enter Hour (0-23) and Minute (0-59).", Toast.LENGTH_LONG).show()
    return false
}