package com.example.bible_pal_app.presentation.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AuthMode {
    LOGIN, REGISTER
}

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit = {},
    initialMode: AuthMode = AuthMode.LOGIN
) {
    var currentMode by remember { mutableStateOf(initialMode) }
    
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        when (currentMode) {
            AuthMode.LOGIN -> {
                LoginScreen(
                    onNavigateToRegister = { 
                        currentMode = AuthMode.REGISTER 
                    },
                    onLoginSuccess = onAuthSuccess
                )
            }
            AuthMode.REGISTER -> {
                RegisterScreen(
                    onNavigateToLogin = { 
                        currentMode = AuthMode.LOGIN 
                    },
                    onRegisterSuccess = onAuthSuccess
                )
            }
        }
    }
}
