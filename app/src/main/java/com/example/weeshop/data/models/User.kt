package com.example.weeshop.data.models

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String? = null,
    val name: String,
    val email: String? = null,
    val role: Boolean = false,
)

