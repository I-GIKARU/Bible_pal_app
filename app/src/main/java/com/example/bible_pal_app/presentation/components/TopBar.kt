package com.example.bible_pal_app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bible_pal_app.ui.theme.BiblePalColors
import java.util.*

/**
 * Top bar that extends into the status bar area for seamless black top section.
 * This ensures white system icons (time, battery, etc.) are visible on the black background.
 */
@Composable
fun TopBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: ImageVector? = null,
    onNavigationClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    backgroundColor: androidx.compose.ui.graphics.Color = BiblePalColors.Black,
    contentColor: androidx.compose.ui.graphics.Color = BiblePalColors.White
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor)
    ) {
        // Status bar spacer - this area will be black and show white system icons
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(backgroundColor)
        )
        
        // Actual top bar content - reduced height
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp) // Reduced from 64dp to 48dp
                .background(backgroundColor)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Navigation icon
            if (navigationIcon != null && onNavigationClick != null) {
                IconButton(onClick = onNavigationClick) {
                    Icon(
                        imageVector = navigationIcon,
                        contentDescription = "Navigate back",
                        tint = contentColor
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(12.dp))
            }
            
            // Title
            Text(
                text = title,
                fontSize = 18.sp, // Reduced from 20sp
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            
            // Actions
            Row(
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                actions()
            }
        }
    }
}

/**
 * Greeting top bar with status bar integration for the home screen.
 * Extends black background all the way up to cover status bar area.
 */
@Composable
fun GreetingTopBar(
    userName: String = "Friend",
    onNotificationClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val currentTime = Calendar.getInstance()
    val hour = currentTime.get(Calendar.HOUR_OF_DAY)
    
    val greeting = when (hour) {
        in 5..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        in 17..20 -> "Good Evening"
        else -> "Good Night"
    }
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(BiblePalColors.Black)
    ) {
        // Status bar spacer - BLACK background extends up here
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(BiblePalColors.Black)
        )
        
        // Greeting content - reduced padding
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BiblePalColors.Black)
                .padding(horizontal = 16.dp, vertical = 12.dp), // Reduced from 16dp to 12dp
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = greeting,
                    fontSize = 12.sp, // Reduced from 14sp
                    color = BiblePalColors.White.copy(alpha = 0.8f)
                )
                Text(
                    text = userName,
                    fontSize = 18.sp, // Reduced from 20sp
                    fontWeight = FontWeight.Bold,
                    color = BiblePalColors.White
                )
            }
            
            Row {
                IconButton(onClick = onNotificationClick) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notifications",
                        tint = BiblePalColors.White
                    )
                }
            }
        }
    }
}
