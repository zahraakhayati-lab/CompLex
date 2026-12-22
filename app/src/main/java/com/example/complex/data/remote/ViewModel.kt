package com.example.complex.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.complex.data.local.TokenManager
import com.example.complex.data.remote.LoginRequest
import com.example.complex.data.remote.RetrofitInstance
import kotlinx.coroutines.launch
import android.util.Log

class LoginViewModel : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var isLoginSuccessful by mutableStateOf(false)
        private set

    fun loginUser(email: String, password: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            isLoginSuccessful = false

            try {
                val response = RetrofitInstance.service.login(LoginRequest(email, password))

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    TokenManager.saveToken(body.token)
                    isLoading = false
                    isLoginSuccessful = true
                } else {
                    isLoading = false
                    val errorBody = response.errorBody()?.string() ?: "Unknown error"
                    errorMessage = "Login failed: ${response.code()} - $errorBody"
                    Log.e("LoginError", "Code: ${response.code()}, Body: $errorBody")
                }
            } catch (e: Exception) {
                isLoading = false
                errorMessage = "Network Error: ${e.message}"
                Log.e("LoginError", "Exception: ${e.message}")
            }
        }
    }
}