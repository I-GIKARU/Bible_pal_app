package com.example.bible_pal_app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import coil.compose.AsyncImage
import com.example.bible_pal_app.data.model.Content
import com.example.bible_pal_app.data.model.ContentType

@Composable
fun ContentStatusRow(
    content: List<Content>,
    onContentClick: (Content) -> Unit,
    modifier: Modifier = Modifier
) {
    if (content.isEmpty()) {
        // Don't show anything if no content
        return
    }
    
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(content) { contentItem ->
            ContentStatusItem(
                content = contentItem,
                onClick = { onContentClick(contentItem) }
            )
        }
    }
}

@Composable
private fun ContentStatusItem(
    content: Content,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier.size(64.dp)
        ) {
            // Status ring with gradient based on content type
            val gradientColors = getContentTypeGradient(content.type)
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(
                        width = 3.dp,
                        brush = Brush.linearGradient(gradientColors),
                        shape = CircleShape
                    )
                    .padding(3.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                if (content.imageUrl != null) {
                    AsyncImage(
                        model = content.imageUrl,
                        contentDescription = content.title,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                } else {
                    // Show content type icon
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.radialGradient(gradientColors),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = content.typeIcon,
                            fontSize = 24.sp,
                            color = Color.White
                        )
                    }
                }
            }
            
            // Content type indicator
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .align(Alignment.BottomEnd)
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape
                    )
                    .border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.surface,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getContentTypeIcon(content.type),
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = Color.White
                )
            }
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = content.title.takeIf { it.isNotBlank() } ?: "Untitled",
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
private fun getContentTypeGradient(type: ContentType): List<Color> {
    return when (type) {
        ContentType.ARTICLE -> listOf(
            Color(0xFF4CAF50), // Green
            Color(0xFF8BC34A)
        )
        ContentType.VIDEO -> listOf(
            Color(0xFFE91E63), // Pink
            Color(0xFFFF5722)  // Deep Orange
        )
        ContentType.AUDIO -> listOf(
            Color(0xFF9C27B0), // Purple
            Color(0xFF673AB7)  // Deep Purple
        )
        ContentType.DEVOTIONAL -> listOf(
            Color(0xFF2196F3), // Blue
            Color(0xFF03A9F4)  // Light Blue
        )
        ContentType.SERMON -> listOf(
            Color(0xFFFF9800), // Orange
            Color(0xFFFFC107)  // Amber
        )
        ContentType.BIBLE_STUDY -> listOf(
            Color(0xFF795548), // Brown
            Color(0xFF8D6E63)  // Light Brown
        )
    }
}

private fun getContentTypeIcon(type: ContentType): androidx.compose.ui.graphics.vector.ImageVector {
    return when (type) {
        ContentType.ARTICLE -> Icons.Default.Article
        ContentType.VIDEO -> Icons.Default.PlayArrow
        ContentType.AUDIO -> Icons.Default.VolumeUp // Changed from Headphones
        ContentType.DEVOTIONAL -> Icons.Default.Favorite // Changed from FavoriteBorder
        ContentType.SERMON -> Icons.Default.Place // Changed from Church (not available)
        ContentType.BIBLE_STUDY -> Icons.Default.Book // Changed from MenuBook
    }
}
