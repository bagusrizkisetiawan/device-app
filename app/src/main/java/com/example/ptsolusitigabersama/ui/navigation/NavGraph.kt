package com.example.ptsolusitigabersama.ui.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.ptsolusitigabersama.ui.detail.DeviceDetailScreen
import com.example.ptsolusitigabersama.ui.favourite.FavouriteScreen
import com.example.ptsolusitigabersama.ui.list.DeviceListScreen
import com.example.ptsolusitigabersama.viewmodel.DeviceViewModelFactory

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NavGraph(
    navController: NavHostController,
    viewModelFactory: DeviceViewModelFactory,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(route = Screen.Home.route) {
            DeviceListScreen(
                onDeviceClick = { deviceId ->
                    navController.navigate(Screen.Detail.createRoute(deviceId))
                },
                viewModel = viewModel(factory = viewModelFactory)
            )
        }

        composable(route = Screen.Favourite.route) {
            FavouriteScreen(
                onDeviceClick = { deviceId ->
                    navController.navigate(Screen.Detail.createRoute(deviceId))
                },
                viewModel = viewModel(factory = viewModelFactory)
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument("deviceId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val deviceId = backStackEntry.arguments?.getInt("deviceId") ?: 0
            DeviceDetailScreen(
                deviceId = deviceId,
                onBack = { navController.navigateUp() },
                viewModel = viewModel(factory = viewModelFactory)
            )
        }
    }
}