package com.example.weeshop.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weeshop.data.services.user.UserService
import kotlinx.coroutines.launch

class LoginViewModel(
    private val userService: UserService = UserService()
): ViewModel() {
    var email by mutableStateOf("")
    var pass by mutableStateOf("")
    var errorMsg by mutableStateOf("")

    var isLoading by mutableStateOf(false)



    fun login(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                userService.login(email, pass)
                onSuccess()
            } catch (e: Exception) {
                errorMsg = "Error al iniciar sesión."
            }
        }
    }
}