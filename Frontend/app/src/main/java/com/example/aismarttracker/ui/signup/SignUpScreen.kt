package com.example.aismarttracker.ui.signup

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aismarttracker.ui.theme.AISmartHabitTrackerTheme
import com.example.aismarttracker.ui.theme.PrimaryBlue
import com.example.aismarttracker.ui.theme.PrimaryLightBlue
import com.example.aismarttracker.ui.theme.SurfaceWhite
import com.example.aismarttracker.ui.login.LoginActivity

class SignUpActivity : ComponentActivity() {

    private val signUpViewModel: SignUpViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AISmartHabitTrackerTheme {
                SignUpScreen(
                    viewModel = signUpViewModel,
                    onNavigateToLogin = {
                        startActivity(Intent(this, LoginActivity::class.java))
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun SignUpScreen(viewModel: SignUpViewModel, onNavigateToLogin: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    val uiState = viewModel.uiState
    val context = LocalContext.current

    LaunchedEffect(uiState) {
        when (uiState) {
            is SignUpUiState.Success -> {
                Toast.makeText(context, "Sign Up Successful!", Toast.LENGTH_LONG).show()
                onNavigateToLogin()
            }
            is SignUpUiState.Error -> {
                Toast.makeText(context, uiState.message, Toast.LENGTH_LONG).show()
            }
            else -> { /* Do nothing for Idle or Loading */ }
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
                    text = "Create Account",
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
                            colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = PrimaryBlue, focusedLabelColor = PrimaryBlue)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = PrimaryBlue, focusedLabelColor = PrimaryBlue)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = { Text("Confirm Password") },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = PrimaryBlue, focusedLabelColor = PrimaryBlue)
                        )
                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                if (password != confirmPassword) {
                                    Toast.makeText(context, "Passwords do not match!", Toast.LENGTH_SHORT).show()
                                } else if (email.isBlank() || password.isBlank()) {
                                    Toast.makeText(context, "Email and password cannot be empty!", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.signUpUser(email, password)
                                }
                            },
                            enabled = uiState !is SignUpUiState.Loading,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(backgroundColor = PrimaryBlue, contentColor = SurfaceWhite)
                        ) {
                            Text("Sign Up", style = MaterialTheme.typography.button)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                val annotatedText = buildAnnotatedString {
                    append("Already have an account? ")
                    withStyle(style = SpanStyle(color = SurfaceWhite)) {
                        append("Login")
                    }
                }

                ClickableText(
                    text = annotatedText,
                    onClick = { onNavigateToLogin() },
                    style = MaterialTheme.typography.body2.copy(textAlign = TextAlign.Center, color = SurfaceWhite),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (uiState is SignUpUiState.Loading) {
                CircularProgressIndicator(color = SurfaceWhite)
            }
        }
    }
}