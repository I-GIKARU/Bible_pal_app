package com.example.bible_pal_app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bible_pal_app.data.model.Prayer

@Composable
fun PrayerStatusRow(
    prayers: List<Prayer>,
    onPrayerClick: (Prayer) -> Unit,
    modifier: Modifier = Modifier
) {
    if (prayers.isEmpty()) {
        return
    }
    
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(prayers) { prayer ->
            PrayerStatusItem(
                prayer = prayer,
                onClick = { onPrayerClick(prayer) }
            )
        }
    }
}

@Composable
private fun PrayerStatusItem(
    prayer: Prayer,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .clickable { onClick() }
            .padding(4.dp)
    ) {
        // Prayer status circle with gradient border
        Box(
            modifier = Modifier
                .size(70.dp)
                .background(
                    brush = getPrayerGradient(),
                    shape = CircleShape
                )
                .padding(3.dp) // Border width
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            // Prayer icon with background
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(
                        brush = getPrayerGradient(),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Prayer",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Prayer title (show actual title instead of anonymous)
        Text(
            text = prayer.title.takeIf { it.isNotBlank() } ?: "Prayer Request",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(70.dp)
        )
    }
}

@Composable
private fun getPrayerGradient(): Brush {
    return Brush.linearGradient(
        colors = listOf(
            Color(0xFF1A237E), // Deep blue
            Color(0xFF3F51B5), // Indigo
            Color(0xFF673AB7), // Deep purple
            Color(0xFF9C27B0)  // Purple
        )
    )
}
