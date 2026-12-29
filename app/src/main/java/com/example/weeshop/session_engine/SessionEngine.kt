package com.example.weeshop.session_engine

import com.example.weeshop.data.services.user.UserService

class SessionEngine(
    private val userService: UserService = UserService()
) {

    suspend fun getStoredLocalUsers() {

    }

}