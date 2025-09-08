package com.example.bible_pal_app.ui.theme

import android.app.Activity
import android.os.Build
import android.view.View
import android.view.WindowInsetsController
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Configures the status bar and navigation bar for the Bible Pal app.
 * Uses black status bar to make white system icons visible.
 */
@Composable
fun ConfigureSystemBars(
    statusBarColor: Color = BiblePalColors.Black,
    navigationBarColor: Color = BiblePalColors.White,
    darkIcons: Boolean = false // White icons on black status bar
) {
    val view = LocalView.current
    
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            
            // Set bar colors - BLACK status bar for white system icons
            window.statusBarColor = statusBarColor.toArgb()
            window.navigationBarColor = navigationBarColor.toArgb()
            
            // Configure icon appearance
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                // Android 11+ (API 30+)
                val controller = window.insetsController
                if (darkIcons) {
                    controller?.setSystemBarsAppearance(
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    )
                    controller?.setSystemBarsAppearance(
                        WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,
                        WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
                    )
                } else {
                    // Clear light appearance flags for white icons on black background
                    controller?.setSystemBarsAppearance(
                        0,
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    )
                    controller?.setSystemBarsAppearance(
                        WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,
                        WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
                    )
                }
            } else {
                // Android 6+ (API 23+) using WindowCompat
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = darkIcons // false = white icons
                insetsController.isAppearanceLightNavigationBars = true // dark nav icons on white
            }
        }
    }
}

/**
 * Configure system bars for Bible Pal theme:
 * - Black status bar with white system icons (time, battery, etc.)
 * - White navigation bar with dark icons
 */
@Composable
fun ConfigureBiblePalSystemBars() {
    ConfigureSystemBars(
        statusBarColor = BiblePalColors.Black,      // Black status bar
        navigationBarColor = BiblePalColors.White,  // White navigation bar
        darkIcons = false                           // White status bar icons, dark nav icons
    )
}

/**
 * Extension function for screens that need full black top area
 */
@Composable
fun ConfigureBlackTopSystemBars() {
    ConfigureSystemBars(
        statusBarColor = BiblePalColors.Black,
        navigationBarColor = BiblePalColors.White,
        darkIcons = false
    )
}
