package com.example.weeshop.data.models

import kotlinx.serialization.Serializable

@Serializable
data class UserListMembers(
    var id: Long = 0,
    var family: Long,
    var user: String?,
)
