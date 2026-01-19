// File: java/com/example/aismarttracker/ui/habits/CreateHabitScreen.kt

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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aismarttracker.utils.ExactAlarmPermissionCard
import com.example.aismarttracker.utils.NotificationScheduler

@Composable
fun CreateHabitScreen(
    userId: Int,
    onNavigateBack: () -> Unit,
    viewModel: CreateHabitViewModel = viewModel()
) {
    val scaffoldState = rememberScaffoldState()
    val context = LocalContext.current

    var startYear by remember { mutableStateOf("") }
    var startMonth by remember { mutableStateOf("") }
    var startDay by remember { mutableStateOf("") }
    var endYear by remember { mutableStateOf("") }
    var endMonth by remember { mutableStateOf("") }
    var endDay by remember { mutableStateOf("") }
    var reminderHour by remember { mutableStateOf("") }
    var reminderMinute by remember { mutableStateOf("") }

    val hasAlarmPermission by remember {
        mutableStateOf(NotificationScheduler.hasExactAlarmPermission(context))
    }

    LaunchedEffect(viewModel.errorMessage) {
        viewModel.errorMessage?.let {
            scaffoldState.snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(viewModel.creationSuccess) {
        viewModel.creationSuccess?.let { createdHabit ->
            scaffoldState.snackbarHostState.showSnackbar("Habit '${createdHabit.name}' created!")
            if (!createdHabit.reminderSettings.isNullOrBlank()) {
                NotificationScheduler.scheduleHabitReminder(context, createdHabit)
                Toast.makeText(context, "Reminder set for ${createdHabit.reminderSettings}", Toast.LENGTH_SHORT).show()
            }
            viewModel.clearMessages()
            onNavigateBack()
        }
    }

    Scaffold(
        scaffoldState = scaffoldState,
        topBar = {
            TopAppBar(
                title = { Text("Create New Habit") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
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
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(value = viewModel.habitName, onValueChange = { viewModel.habitName = it }, label = { Text("Habit Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = viewModel.goal, onValueChange = { viewModel.goal = it }, label = { Text("Goal") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = viewModel.frequency, onValueChange = { viewModel.frequency = it }, label = { Text("Frequency (e.g., Daily)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = viewModel.category, onValueChange = { viewModel.category = it }, label = { Text("Category (e.g., Fitness)") }, modifier = Modifier.fillMaxWidth())

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = viewModel.intensity,
                    onValueChange = { viewModel.intensity = it },
                    label = { Text("Intensity (e.g., 15)") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    placeholder = { Text("Optional") }
                )
                OutlinedTextField(
                    value = viewModel.unit,
                    onValueChange = { viewModel.unit = it },
                    label = { Text("Unit (e.g., minutes)") },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Optional") }
                )
            }

            Text("Start Date", modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = startYear, onValueChange = { if (it.length <= 4) startYear = it }, placeholder = { Text("YYYY") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1.2f))
                OutlinedTextField(value = startMonth, onValueChange = { if (it.length <= 2) startMonth = it }, placeholder = { Text("MM") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                OutlinedTextField(value = startDay, onValueChange = { if (it.length <= 2) startDay = it }, placeholder = { Text("DD") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
            }

            Text("End Date", modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = endYear, onValueChange = { if (it.length <= 4) endYear = it }, placeholder = { Text("YYYY") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1.2f))
                OutlinedTextField(value = endMonth, onValueChange = { if (it.length <= 2) endMonth = it }, placeholder = { Text("MM") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                OutlinedTextField(value = endDay, onValueChange = { if (it.length <= 2) endDay = it }, placeholder = { Text("DD") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
            }

            if (hasAlarmPermission) {
                Text("Set Reminder Time (Optional)", modifier = Modifier.fillMaxWidth())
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
                    val datesValid = validateAndSetDates(context, startYear, startMonth, startDay, endYear, endMonth, endDay, viewModel)
                    if (datesValid) {
                        val reminderValid = validateAndSetReminder(context, reminderHour, reminderMinute, viewModel)
                        if (reminderValid) {
                            viewModel.createHabit(userId)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Save Habit")
            }
        }
    }
}

private fun validateAndSetDates(context: Context, startYear: String, startMonth: String, startDay: String, endYear: String, endMonth: String, endDay: String, viewModel: CreateHabitViewModel): Boolean {
    if (startYear.isBlank() || startMonth.isBlank() || startDay.isBlank() || endYear.isBlank() || endMonth.isBlank() || endDay.isBlank()) {
        Toast.makeText(context, "Please fill in all date fields.", Toast.LENGTH_SHORT).show()
        return false
    }
    viewModel.startDate = "$startYear-${startMonth.padStart(2, '0')}-${startDay.padStart(2, '0')}"
    viewModel.endDate = "$endYear-${endMonth.padStart(2, '0')}-${endDay.padStart(2, '0')}"
    return true
}

private fun validateAndSetReminder(context: Context, hour: String, minute: String, viewModel: CreateHabitViewModel): Boolean {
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