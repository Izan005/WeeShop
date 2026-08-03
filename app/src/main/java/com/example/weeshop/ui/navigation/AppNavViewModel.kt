package com.example.weeshop.ui.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weeshop.data.AuthState
import com.example.weeshop.data.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch

class AppNavViewModel : ViewModel() {
    var authState : AuthState by mutableStateOf(AuthState.Loading)

    init {
        checkActiveSession()
    }

    fun checkActiveSession(){
        viewModelScope.launch {
            try {
                val session = SupabaseClient.supabase.auth.currentSessionOrNull()

                if (session != null) {
                    authState = AuthState.Authenticated
                } else {
                    authState = AuthState.Unauthenticated
                }
            } catch (e: Exception) {
                authState = AuthState.Unauthenticated
            }
        }
    }
}