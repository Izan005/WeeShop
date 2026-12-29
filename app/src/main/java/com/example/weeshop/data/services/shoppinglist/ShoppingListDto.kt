package com.example.weeshop.data.services.shoppinglist

import com.example.weeshop.data.models.ListMembers
import kotlinx.serialization.Serializable

@Serializable
data class ShoppingListDto(
    val id: Long,
    val name: String,
    val family: ListMembers,
    val items: Int
)