package com.example.ptsolusitigabersama.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Favourite : Screen("favourite")
    object Detail : Screen("detail/{deviceId}") {
        fun createRoute(deviceId: Int) = "detail/$deviceId"
    }
}