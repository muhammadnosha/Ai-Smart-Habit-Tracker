
package com.example.aismarttracker.ui.forgotpassword

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aismarttracker.network.PasswordResetRequest
import com.example.aismarttracker.network.RetrofitClient
import kotlinx.coroutines.launch

sealed class ForgotPasswordUiState {
    object Idle : ForgotPasswordUiState()
    object Loading : ForgotPasswordUiState()
    object Success : ForgotPasswordUiState()
    data class Error(val message: String) : ForgotPasswordUiState()
}

class ForgotPasswordViewModel : ViewModel() {

    var uiState: ForgotPasswordUiState by mutableStateOf(ForgotPasswordUiState.Idle)
        private set

    fun resetPassword(email: String, newPassword: String) {
        if (uiState is ForgotPasswordUiState.Loading) return

        viewModelScope.launch {
            uiState = ForgotPasswordUiState.Loading
            try {
                val request = PasswordResetRequest(email = email, new_password = newPassword)
                val response = RetrofitClient.instance.resetPassword(request)

                if (response.isSuccessful) {
                    uiState = ForgotPasswordUiState.Success
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Unknown error occurred"
                    uiState = ForgotPasswordUiState.Error("Failed: $errorBody")
                }
            } catch (e: Exception) {
                uiState = ForgotPasswordUiState.Error("Network error: ${e.message}")
            }
        }
    }
}