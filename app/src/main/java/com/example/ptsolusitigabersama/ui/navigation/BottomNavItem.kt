package com.example.ptsolusitigabersama.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector

data class BottomNavItem(
    val screen: Screen,
    val icon: ImageVector,
    val label: String
)

val bottomNavItems = listOf(
    BottomNavItem(
        screen = Screen.Home,
        icon = Icons.Default.Home,
        label = "Home"
    ),
    BottomNavItem(
        screen = Screen.Favourite,
        icon = Icons.Default.Star,
        label = "Favourite"
    )
)