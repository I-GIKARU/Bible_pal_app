package com.example.bible_pal_app.presentation.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.bible_pal_app.data.model.Content
import com.example.bible_pal_app.data.model.ContentType
import kotlinx.coroutines.delay

@Composable
fun ContentStatusViewer(
    contentList: List<Content>,
    initialIndex: Int = 0,
    onDismiss: () -> Unit
) {
    var currentIndex by remember { mutableIntStateOf(initialIndex) }
    var progress by remember { mutableFloatStateOf(0f) }
    var isPaused by remember { mutableStateOf(false) }
    
    val currentContent = contentList.getOrNull(currentIndex)
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp
    
    // Auto-progress timer
    LaunchedEffect(currentIndex, isPaused) {
        if (!isPaused && currentContent != null) {
            val duration = 5000L // 5 seconds per status
            val steps = 100
            val stepDuration = duration / steps
            
            for (i in 0..steps) {
                if (!isPaused) {
                    progress = i / steps.toFloat()
                    delay(stepDuration)
                }
            }
            
            // Move to next content or dismiss
            if (currentIndex < contentList.size - 1) {
                currentIndex++
                progress = 0f
            } else {
                onDismiss()
            }
        }
    }
    
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { offset ->
                            val screenWidth = size.width
                            when {
                                offset.x < screenWidth / 3 -> {
                                    // Left tap - previous
                                    if (currentIndex > 0) {
                                        currentIndex--
                                        progress = 0f
                                    } else {
                                        onDismiss()
                                    }
                                }
                                offset.x > screenWidth * 2 / 3 -> {
                                    // Right tap - next
                                    if (currentIndex < contentList.size - 1) {
                                        currentIndex++
                                        progress = 0f
                                    } else {
                                        onDismiss()
                                    }
                                }
                                else -> {
                                    // Center tap - pause/resume
                                    isPaused = !isPaused
                                }
                            }
                        }
                    )
                }
        ) {
            currentContent?.let { content ->
                // Background content
                ContentBackground(
                    content = content,
                    modifier = Modifier.fillMaxSize()
                )
                
                // Progress indicators at top
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    repeat(contentList.size) { index ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(1.5.dp))
                                .background(
                                    when {
                                        index < currentIndex -> Color.White
                                        index == currentIndex -> Color.White.copy(alpha = progress)
                                        else -> Color.White.copy(alpha = 0.3f)
                                    }
                                )
                        )
                    }
                }
                
                // Close button
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .background(
                            Color.Black.copy(alpha = 0.5f),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White
                    )
                }
                
                // Content overlay
                ContentOverlay(
                    content = content,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(16.dp)
                )
                
                // Pause indicator
                if (isPaused) {
                    Icon(
                        imageVector = Icons.Default.Pause,
                        contentDescription = "Paused",
                        tint = Color.White,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(64.dp)
                            .background(
                                Color.Black.copy(alpha = 0.5f),
                                CircleShape
                            )
                            .padding(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ContentBackground(
    content: Content,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        if (!content.videoUrl.isNullOrBlank()) {
            // For video content, show a placeholder with play icon
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = getContentTypeGradient(content.type)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Video",
                        tint = Color.White,
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Video Content",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        } else if (content.imageUrl != null) {
            AsyncImage(
                model = content.imageUrl,
                contentDescription = content.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            // Gradient background with content type icon
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = getContentTypeGradient(content.type)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = content.typeIcon,
                    fontSize = 120.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
        
        // Gradient overlay for better text readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.7f)
                        ),
                        startY = 0.5f
                    )
                )
        )
    }
}

@Composable
private fun ContentOverlay(
    content: Content,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Content type badge
        Surface(
            color = MaterialTheme.colorScheme.primary,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.wrapContentSize()
        ) {
            Text(
                text = content.contentType.uppercase(),
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
        
        // Title
        Text(
            text = content.title,
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 28.sp
        )
        
        // Body/Description
        if (content.body.isNotBlank()) {
            Text(
                text = content.body,
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 16.sp,
                lineHeight = 20.sp,
                maxLines = 3
            )
        }
        
        // Category
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Category,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = (content.category ?: "General").uppercase(),
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
        
        // Video URL if available
        if (!content.videoUrl.isNullOrBlank()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .clickable { /* Handle video play */ }
                    .background(
                        Color.White.copy(alpha = 0.2f),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Play Video",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Watch Video",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun getContentTypeGradient(type: ContentType): List<Color> {
    return when (type) {
        ContentType.ARTICLE -> listOf(
            Color(0xFF4CAF50), // Green
            Color(0xFF2E7D32)
        )
        ContentType.VIDEO -> listOf(
            Color(0xFFE91E63), // Pink
            Color(0xFFAD1457)
        )
        ContentType.AUDIO -> listOf(
            Color(0xFF9C27B0), // Purple
            Color(0xFF6A1B9A)
        )
        ContentType.DEVOTIONAL -> listOf(
            Color(0xFF2196F3), // Blue
            Color(0xFF1565C0)
        )
        ContentType.SERMON -> listOf(
            Color(0xFFFF9800), // Orange
            Color(0xFFE65100)
        )
        ContentType.BIBLE_STUDY -> listOf(
            Color(0xFF795548), // Brown
            Color(0xFF5D4037)
        )
    }
}
