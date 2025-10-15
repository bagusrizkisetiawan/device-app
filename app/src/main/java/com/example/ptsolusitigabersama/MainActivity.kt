package com.example.ptsolusitigabersama

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ptsolusitigabersama.data.local.AppDatabase
import com.example.ptsolusitigabersama.data.remote.RetrofitInstance
import com.example.ptsolusitigabersama.data.repository.DeviceRepository
import com.example.ptsolusitigabersama.ui.navigation.NavGraph
import com.example.ptsolusitigabersama.ui.navigation.Screen
import com.example.ptsolusitigabersama.ui.navigation.bottomNavItems
import com.example.ptsolusitigabersama.ui.theme.PTSolusiTigaBersamaTheme
import com.example.ptsolusitigabersama.viewmodel.DeviceViewModelFactory

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Setup Repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = DeviceRepository(
            deviceApiService = RetrofitInstance.api,
            deviceDao = database.deviceDao()
        )
        val viewModelFactory = DeviceViewModelFactory(repository)

        setContent {
            PTSolusiTigaBersamaTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                val showBottomBar = currentDestination?.route in listOf(
                    Screen.Home.route,
                    Screen.Favourite.route
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF5F7FA))
                ) {
                    NavGraph(
                        navController = navController,
                        viewModelFactory = viewModelFactory,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Bottom Navigation
                    if (showBottomBar) {
                        Box(
                            modifier = Modifier
                                .align(androidx.compose.ui.Alignment.BottomCenter)
                        ) {
                            NavigationBar(
                                containerColor = Color.White
                            ) {
                                bottomNavItems.forEach { item ->
                                    val selected = currentDestination?.route == item.screen.route

                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            navController.navigate(item.screen.route) {
                                                popUpTo(navController.graph.startDestinationId) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = { Icon(item.icon, item.label) },
                                        label = { Text(item.label) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}