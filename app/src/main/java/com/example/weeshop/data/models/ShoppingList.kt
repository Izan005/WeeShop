package com.example.weeshop.data.models

import kotlinx.serialization.Serializable

@Serializable
data class ShoppingList(
    val id: Long = 0,
    val name: String,
    val family: Long,
)
