package com.example.weeshop.ui.create_account

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weeshop.data.services.user.UserService
import kotlinx.coroutines.launch

class NewAccountViewModel(
    private val userService: UserService = UserService()
) : ViewModel() {
    var email by mutableStateOf("")
    var pass by mutableStateOf("")
    var name by mutableStateOf("")
    var errorMsg by mutableStateOf("")

    var isLoading by mutableStateOf(false)



    fun addUser(onSuccess: () -> Unit){
        viewModelScope.launch {
            isLoading = true
            errorMsg = ""
            try {
                userService.addUser(email, pass, name)
                onSuccess()
            } catch (e: Exception) {
                errorMsg = "Error al crear usuario: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
}