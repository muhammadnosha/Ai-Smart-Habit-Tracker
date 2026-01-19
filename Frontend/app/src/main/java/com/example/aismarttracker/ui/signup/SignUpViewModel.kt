
package com.example.aismarttracker.ui.signup

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aismarttracker.network.RetrofitClient
import com.example.aismarttracker.network.SignUpRequest
import kotlinx.coroutines.launch

sealed class SignUpUiState {
    object Idle : SignUpUiState()
    object Loading : SignUpUiState()
    object Success : SignUpUiState()
    data class Error(val message: String) : SignUpUiState()
}

class SignUpViewModel : ViewModel() {

    var uiState: SignUpUiState by mutableStateOf(SignUpUiState.Idle)
        private set

    fun signUpUser(email: String, password: String) {
        viewModelScope.launch {
            uiState = SignUpUiState.Loading
            try {
                val request = SignUpRequest(email = email, password = password)
                val response = RetrofitClient.instance.signUp(request)

                if (response.isSuccessful && response.body() != null) {
                    uiState = SignUpUiState.Success
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Unknown error"
                    uiState = SignUpUiState.Error("Sign up failed: $errorBody")
                }
            } catch (e: Exception) {
                uiState = SignUpUiState.Error("Network error: ${e.message}")
            }
        }
    }
}