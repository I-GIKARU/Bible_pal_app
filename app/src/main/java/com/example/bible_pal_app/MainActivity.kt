package com.example.bible_pal_app

import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.example.bible_pal_app.data.model.AuthState
import com.example.bible_pal_app.data.repository.AuthRepository
import com.example.bible_pal_app.navigation.BiblePalNavigation
import com.example.bible_pal_app.navigation.Screen
import com.example.bible_pal_app.ui.theme.BiblePalTheme
import com.example.bible_pal_app.ui.theme.BiblePalColors
import org.koin.android.ext.android.inject
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {
    
    private val authRepository: AuthRepository by inject()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable edge-to-edge drawing
        enableEdgeToEdge()
        
        // Configure window to allow app to draw behind system bars
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        // Make status bar transparent, navigation bar transparent
        window.statusBarColor = Color.Transparent.toArgb()
        window.navigationBarColor = Color.Transparent.toArgb() // Make transparent
        
        // Configure system bar icon colors
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false // White icons on status bar (our TopBar is black)
            isAppearanceLightNavigationBars = true // Dark icons on transparent navigation bar
        }
        
        setContent {
            BiblePalApp(authRepository)
        }
    }
}

@Composable
fun BiblePalApp(authRepository: AuthRepository) {
    val authState by authRepository.authStateFlow.collectAsStateWithLifecycle(
        initialValue = AuthState.Loading
    )
    
    BiblePalTheme(
        darkTheme = false,
        dynamicColor = false
    ) {
        when (authState) {
            is AuthState.Loading -> {
                // Show loading screen while checking auth state
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = BiblePalColors.Black
                    )
                }
            }
            
            // Always show main app - users can explore without authentication
            is AuthState.Unauthenticated,
            is AuthState.Authenticated,
            is AuthState.Error -> {
                // Show main app for all states
                BiblePalNavigation(
                    startDestination = Screen.Home.route
                )
            }
        }
    }
}
