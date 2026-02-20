package com.example.vempinkai.ui.auth

import androidx.compose.runtime.compositionLocalOf

val LocalAuthViewModel = compositionLocalOf<AuthViewModel> {
    error("No AuthViewModel provided")
}