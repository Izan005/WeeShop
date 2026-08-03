package com.example.weeshop.data.models

import kotlinx.serialization.Serializable

@Serializable
data class ListItems(
    val id: Long = 0,
    val list: Long,
    val item: Long,
    val quantity: Long,
    val is_bought: Boolean
)
