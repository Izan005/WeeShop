package com.example.weeshop.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ProductionQuantityLimits
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavBarObjects(val route: String, val title: String, val icon: ImageVector) {
    object Home : BottomNavBarObjects("home", "Mis Listas", Icons.Filled.Checklist)
    object Products : BottomNavBarObjects("products", "Productos", Icons.Filled.ProductionQuantityLimits)
    object Family : BottomNavBarObjects("family", "Familia", Icons.Filled.Group)
    object User : BottomNavBarObjects("user_screen", "Mi Perfil", Icons.Filled.Person)


}