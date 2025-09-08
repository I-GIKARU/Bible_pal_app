package com.example.bible_pal_app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// White Theme - Always use white backgrounds with black accents
private val WhiteColorScheme = lightColorScheme(
    primary = BiblePalColors.Black,           // Black for primary elements
    onPrimary = BiblePalColors.White,
    primaryContainer = BiblePalColors.SoftWhite,
    onPrimaryContainer = BiblePalColors.Black,
    
    secondary = BiblePalColors.Black,         // Black for buttons and secondary elements
    onSecondary = BiblePalColors.White,
    secondaryContainer = BiblePalColors.Black.copy(alpha = 0.1f),
    onSecondaryContainer = BiblePalColors.Black,
    
    tertiary = BiblePalColors.AccentGold,
    onTertiary = BiblePalColors.Black,
    
    background = BiblePalColors.White,        // White background
    onBackground = BiblePalColors.Black,      // Black text on white
    
    surface = BiblePalColors.White,           // White surfaces
    onSurface = BiblePalColors.Black,         // Black text on white surfaces
    surfaceVariant = BiblePalColors.LightWhite,
    onSurfaceVariant = BiblePalColors.TextSecondary,
    
    surfaceTint = BiblePalColors.Black,
    inverseSurface = BiblePalColors.Black,
    inverseOnSurface = BiblePalColors.White,
    
    error = BiblePalColors.AccentRed,
    onError = BiblePalColors.White,
    errorContainer = BiblePalColors.AccentRed.copy(alpha = 0.1f),
    onErrorContainer = BiblePalColors.AccentRed,
    
    outline = BiblePalColors.BorderGray,
    outlineVariant = BiblePalColors.SoftWhite,
    scrim = BiblePalColors.Black.copy(alpha = 0.5f)
)

// Dark Theme - Also use white with black accents (consistent theme)
private val DarkWhiteColorScheme = darkColorScheme(
    primary = BiblePalColors.Black,           // Black for primary elements
    onPrimary = BiblePalColors.White,
    primaryContainer = BiblePalColors.SoftWhite,
    onPrimaryContainer = BiblePalColors.Black,
    
    secondary = BiblePalColors.Black,         // Black for buttons
    onSecondary = BiblePalColors.White,
    secondaryContainer = BiblePalColors.Black.copy(alpha = 0.1f),
    onSecondaryContainer = BiblePalColors.Black,
    
    tertiary = BiblePalColors.AccentGold,
    onTertiary = BiblePalColors.Black,
    
    background = BiblePalColors.White,        // White background even in dark mode
    onBackground = BiblePalColors.Black,      // Black text
    
    surface = BiblePalColors.White,           // White surfaces
    onSurface = BiblePalColors.Black,         // Black text
    surfaceVariant = BiblePalColors.LightWhite,
    onSurfaceVariant = BiblePalColors.TextSecondary,
    
    surfaceTint = BiblePalColors.Black,
    inverseSurface = BiblePalColors.Black,
    inverseOnSurface = BiblePalColors.White,
    
    error = BiblePalColors.AccentRed,
    onError = BiblePalColors.White,
    errorContainer = BiblePalColors.AccentRed.copy(alpha = 0.1f),
    onErrorContainer = BiblePalColors.AccentRed,
    
    outline = BiblePalColors.BorderGray,
    outlineVariant = BiblePalColors.SoftWhite,
    scrim = BiblePalColors.Black.copy(alpha = 0.5f)
)

@Composable
fun BiblePalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false, // Disabled to maintain our white/black theme
    content: @Composable () -> Unit
) {
    // Always use white theme regardless of system preference
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkWhiteColorScheme  // Even dark mode uses white backgrounds
        else -> WhiteColorScheme
    }
    
    // Status bar is now handled in MainActivity with transparent background
    // TopBar components will draw their own black background extending into status bar area

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

// Legacy theme name for compatibility
@Composable
fun Bible_pal_appTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    BiblePalTheme(
        darkTheme = darkTheme,
        dynamicColor = dynamicColor,
        content = content
    )
}
