package com.example.aismarttracker.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aismarttracker.network.LoginRequest
import com.example.aismarttracker.network.RetrofitClient
import kotlinx.coroutines.launch


sealed class LoginUiState {
    object Idle : LoginUiState()
    object Loading : LoginUiState()
    data class Success(val userId: Int) : LoginUiState()
    data class Error(val message: String) : LoginUiState()
}

class LoginViewModel : ViewModel() {

    var uiState: LoginUiState by mutableStateOf(LoginUiState.Idle)
        private set

    fun loginUser(email: String, password: String) {
        if (uiState is LoginUiState.Loading) return

        viewModelScope.launch {
            uiState = LoginUiState.Loading
            try {
                val request = LoginRequest(email = email, password = password)
                val response = RetrofitClient.instance.login(request)

                if (response.isSuccessful && response.body() != null) {
                    uiState = LoginUiState.Success(response.body()!!.id)
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Unknown error"
                    uiState = LoginUiState.Error("Login failed: $errorBody")
                }
            } catch (e: Exception) {
                uiState = LoginUiState.Error("Network error: ${e.message}")
            }
        }
    }
}