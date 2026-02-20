package com.example.vempinkai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.vempinkai.navigation.LocalNavController
import com.example.vempinkai.navigation.Screen
import com.example.vempinkai.navigation.rememberCurrentRoute
import com.example.vempinkai.navigation.rememberResetNavigation
import com.example.vempinkai.ui.auth.AuthViewModel
import com.example.vempinkai.ui.auth.LocalAuthViewModel
import com.example.vempinkai.ui.auth.LoginScreen
import com.example.vempinkai.ui.auth.SignUpScreen
import com.example.vempinkai.ui.gallery.GalleryScreen
import com.example.vempinkai.ui.home.HomeScreen
import com.example.vempinkai.ui.profile.ProfileScreen
import com.example.vempinkai.ui.theme.VEmpinkAITheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VEmpinkAITheme {
                val navController = rememberNavController()
                val authViewModel: AuthViewModel = viewModel()
                val authState by authViewModel.uiState.collectAsState()


                CompositionLocalProvider(
                    LocalNavController provides navController,
                    LocalAuthViewModel provides authViewModel
                ) {
                    val currentRoute = rememberCurrentRoute()
                    val navigateAndResetTo = rememberResetNavigation()

                    LaunchedEffect(authState.isLoggedIn) {
                        if (authState.isLoggedIn) {
                            navigateAndResetTo(Screen.Home.route)
                        } else {
                            navigateAndResetTo(Screen.Login.route)
                        }
                    }

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        bottomBar = if (authState.isLoggedIn) {
                            {
                                NavigationBar {
                                    NavigationBarItem(
                                        selected = currentRoute == Screen.Home.route,
                                        onClick = { navigateAndResetTo(Screen.Home.route) },
                                        icon = {
                                            Icon(
                                                imageVector = Icons.Filled.Home,
                                                contentDescription = "Home"
                                            )
                                        },
                                        label = { Text(text = "Home") }
                                    )

                                    NavigationBarItem(
                                        selected = currentRoute == Screen.Gallery.route,
                                        onClick = { navigateAndResetTo(Screen.Gallery.route) },
                                        icon = {
                                            Icon(
                                                imageVector = Icons.Filled.PhotoLibrary,
                                                contentDescription = "Gallery"
                                            )
                                        },
                                        label = { Text(text = "Gallery") }
                                    )

                                    NavigationBarItem(
                                        selected = currentRoute == Screen.Profile.route,
                                        onClick = { navigateAndResetTo(Screen.Profile.route) },
                                        icon = {
                                            Icon(
                                                imageVector = Icons.Filled.AccountCircle,
                                                contentDescription = "Profile"
                                            )
                                        },
                                        label = { Text(text = "Profile") }
                                    )
                                }
                            }
                        } else {
                            { null }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = "LoginScreen",
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            composable(Screen.Login.route) {
                                LoginScreen()
                            }
                            composable(Screen.SignUp.route) {
                                SignUpScreen()
                            }
                            composable(Screen.Home.route) {
                                HomeScreen()
                            }
                            composable(Screen.Gallery.route) {
                                GalleryScreen()
                            }
                            composable(Screen.Profile.route) {
                                ProfileScreen()
                            }
                        }
                    }
                }
            }
        }
    }
}