package com.example.vempinkai.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

val LocalNavController = compositionLocalOf<NavController> {
    error("No NavController provided")
}

@Composable
fun rememberCurrentRoute(): String? {
    val navController = LocalNavController.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    return navBackStackEntry?.destination?.route
}

/**
 * Override a navigation stack and make
 * the destination route as the top of the stack
 */
@Composable
fun rememberResetNavigation(): (String) -> Unit {
    val navController = LocalNavController.current
    val currentRoute = rememberCurrentRoute()
    return  { route ->
        if (currentRoute != route) {
            navController.navigate(route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }
}