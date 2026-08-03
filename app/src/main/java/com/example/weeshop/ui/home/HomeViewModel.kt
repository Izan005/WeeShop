package com.example.weeshop.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.weeshop.data.services.user.UserService
import kotlinx.coroutines.launch


class HomeViewModel(
    private val userService: UserService = UserService()
): ViewModel() {

    var userName: String? by mutableStateOf("")
    var email: String? by mutableStateOf("")

    init {
        viewModelScope.launch {
            email = userService.getCurrentProfile()?.email
            userName = userService.getCurrentProfile()?.name
        }

    }

    fun logOut(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                userService.logout()
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}