package com.example.vempinkai.navigation

sealed class Screen(val route: String) {
    object Login : Screen("LoginScreen")
    object SignUp : Screen("SignUpScreen")
    object Home : Screen("HomeScreen")
    object Profile : Screen("ProfileScreen")
    object Gallery : Screen("GalleryScreen")
}