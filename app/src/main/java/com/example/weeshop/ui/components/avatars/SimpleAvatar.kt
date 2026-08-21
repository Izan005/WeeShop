package com.example.weeshop.ui.components.avatars

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.random.Random

fun randomColor(): Color {
    val random = Random.Default
    return Color(
        red = random.nextInt(100, 200),
        green = random.nextInt(100, 200),
        blue = random.nextInt(100, 200)
    )
}


@Composable
fun SimpleAvatar(
    isUser: Boolean,
    //onClickAction: () -> Unit
) {
    Box(
        modifier = Modifier.clip(shape = CircleShape)
            .border(width = 0.5.dp, color = Color.LightGray, shape = CircleShape)
            .background(color = randomColor()),
        contentAlignment = Alignment.Center
    ) {
        if (isUser) {
            Icon(Icons.Outlined.AccountCircle, contentDescription = "")
        } else {
            Icon(Icons.Outlined.Group, contentDescription = "")
        }
    }
}