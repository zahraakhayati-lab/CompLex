package com.example.complex.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.complex.data.remote.ChangePasswordRequest
import com.example.complex.data.remote.LoginUser
import com.example.complex.data.remote.RetrofitClient
import com.example.complex.data.remote.UpdateNameRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DashboardViewModel : ViewModel() {

    private val _user = MutableStateFlow<LoginUser?>(null)
    val user: StateFlow<LoginUser?> = _user

    private var authToken: String = ""
    private var userId: String = ""
    private val _selectedAvatar = MutableStateFlow<Int?>(null)
    val selectedAvatar: StateFlow<Int?> = _selectedAvatar

    fun setAvatar(index: Int) {
        _selectedAvatar.value = index
    }

    fun setUserData(token: String, user: LoginUser) {
        authToken = token
        userId = user.id
        _user.value = user
    }

    fun updateName(newName: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (userId.isEmpty()) return
        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.updateName(
                    UpdateNameRequest(userId, newName)
                )
                _user.value = _user.value?.copy(name = response.name)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "خطا در تغییر نام")
            }
        }
    }

    fun changePassword(
        currentPass: String,
        newPass: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (userId.isEmpty()) return
        viewModelScope.launch {
            try {
                RetrofitClient.apiService.changePassword(
                    ChangePasswordRequest(userId, currentPass, newPass)
                )
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "خطا در تغییر رمز")
            }
        }
    }
}