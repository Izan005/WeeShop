package com.example.weeshop.data.models

import kotlinx.serialization.Serializable

@Serializable
data class ItemModel(
    val id: Long = 0,
    val name: String,
    val image: String?,
    val price: Float,
)
