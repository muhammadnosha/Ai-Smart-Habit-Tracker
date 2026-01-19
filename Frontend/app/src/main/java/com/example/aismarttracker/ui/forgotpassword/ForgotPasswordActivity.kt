
package com.example.aismarttracker.ui.forgotpassword

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aismarttracker.ui.theme.AISmartHabitTrackerTheme
import com.example.aismarttracker.ui.theme.PrimaryBlue
import com.example.aismarttracker.ui.theme.PrimaryLightBlue
import com.example.aismarttracker.ui.theme.SurfaceWhite

class ForgotPasswordActivity : ComponentActivity() {

    private val viewModel: ForgotPasswordViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AISmartHabitTrackerTheme {
                ForgotPasswordScreen(
                    viewModel = viewModel,
                    onPasswordResetSuccess = {
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    viewModel: ForgotPasswordViewModel,
    onPasswordResetSuccess: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    val uiState = viewModel.uiState
    val context = LocalContext.current

    LaunchedEffect(uiState) {
        when (uiState) {
            is ForgotPasswordUiState.Success -> {
                Toast.makeText(context, "Password Reset Successfully!", Toast.LENGTH_LONG).show()
                onPasswordResetSuccess()
            }
            is ForgotPasswordUiState.Error -> {
                Toast.makeText(context, uiState.message, Toast.LENGTH_LONG).show()
            }
            else -> {} // Idle or Loading
        }
    }

    val gradient = Brush.verticalGradient(colors = listOf(PrimaryLightBlue, PrimaryBlue))

    Scaffold(
        modifier = Modifier.fillMaxSize().background(gradient),
        backgroundColor = Color.Transparent
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier.padding(paddingValues).fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Reset Password",
                    style = MaterialTheme.typography.h4.copy(color = SurfaceWhite, fontSize = 28.sp),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(32.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 8.dp,
                    shape = RoundedCornerShape(16.dp),
                    backgroundColor = SurfaceWhite
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = PrimaryBlue, focusedLabelColor = PrimaryBlue)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it },
                            label = { Text("New Password") },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = PrimaryBlue, focusedLabelColor = PrimaryBlue)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = { Text("Confirm New Password") },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = PrimaryBlue, focusedLabelColor = PrimaryBlue)
                        )
                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                if (newPassword != confirmPassword) {
                                    Toast.makeText(context, "Passwords do not match.", Toast.LENGTH_SHORT).show()
                                } else if (email.isBlank() || newPassword.isBlank()) {
                                    Toast.makeText(context, "All fields are required.", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.resetPassword(email, newPassword)
                                }
                            },
                            enabled = uiState !is ForgotPasswordUiState.Loading,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(backgroundColor = PrimaryBlue, contentColor = SurfaceWhite)
                        ) {
                            Text("Update Password", style = MaterialTheme.typography.button)
                        }
                    }
                }
            }
            if (uiState is ForgotPasswordUiState.Loading) {
                CircularProgressIndicator(color = SurfaceWhite)
            }
        }
    }
}