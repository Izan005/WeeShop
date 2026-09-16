package com.example.weeshop.data.models

import kotlinx.serialization.Serializable

@Serializable
data class ShoppingListModel(
    val id: Long = 0,
    val name: String,
    val family: Long,
)
