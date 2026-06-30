package com.emicalculator.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.emicalculator.presentation.ui.screens.*

sealed class EmiRoute(val route: String, val label: String) {
    data object Calculator : EmiRoute("calculator", "Calculator")
    data object Schedule : EmiRoute("schedule", "Schedule")
    data object Compare : EmiRoute("compare", "Compare")
}

@Composable
fun EmiNavHost() {
    val navController = rememberNavController()
    val items = listOf(EmiRoute.Calculator, EmiRoute.Schedule, EmiRoute.Compare)
    val navBackStack by navController.currentBackStackEntryAsState()
    val current = navBackStack?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                items.forEach { route ->
                    val icon = when (route) {
                        EmiRoute.Calculator -> Icons.Default.Calculate
                        EmiRoute.Schedule -> Icons.Default.TableChart
                        EmiRoute.Compare -> Icons.Default.CompareArrows
                    }
                    NavigationBarItem(
                        selected = current == route.route,
                        onClick = {
                            navController.navigate(route.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(icon, route.label) },
                        label = { Text(route.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController,
            startDestination = EmiRoute.Calculator.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(EmiRoute.Calculator.route) { CalculatorScreen() }
            composable(EmiRoute.Schedule.route) { ScheduleScreen() }
            composable(EmiRoute.Compare.route) { CompareScreen() }
        }
    }
}
