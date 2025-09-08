package com.example.bible_pal_app.presentation.pastors

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.bible_pal_app.presentation.components.*
import com.example.bible_pal_app.ui.theme.BiblePalColors

data class Pastor(
    val id: String,
    val name: String,
    val title: String,
    val church: String,
    val bio: String,
    val imageUrl: String? = null,
    val specialties: List<String> = emptyList(),
    val isAvailable: Boolean = true,
    val rating: Double = 0.0
)

@Composable
fun PastorsScreen() {
    // Sample pastors data
    val pastors = remember {
        listOf(
            Pastor(
                id = "1",
                name = "Pastor John Doe",
                title = "Senior Pastor",
                church = "Grace Community Church",
                bio = "Experienced pastor with 15+ years in ministry, specializing in counseling and spiritual guidance.",
                specialties = listOf("Counseling", "Marriage", "Youth Ministry"),
                isAvailable = true,
                rating = 4.8
            ),
            Pastor(
                id = "2",
                name = "Pastor Mary Smith",
                title = "Associate Pastor",
                church = "Faith Baptist Church",
                bio = "Passionate about women's ministry and community outreach programs.",
                specialties = listOf("Women's Ministry", "Community Outreach", "Prayer"),
                isAvailable = true,
                rating = 4.9
            ),
            Pastor(
                id = "3",
                name = "Pastor David Wilson",
                title = "Youth Pastor",
                church = "New Life Church",
                bio = "Dedicated to empowering young people through biblical teachings and mentorship.",
                specialties = listOf("Youth Ministry", "Mentorship", "Bible Study"),
                isAvailable = false,
                rating = 4.7
            )
        )
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Top Bar
        Surface(
            color = BiblePalColors.Black,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Connect with Pastors",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = BiblePalColors.White
                    )
                    
                    IconButton(onClick = { /* Handle search */ }) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = BiblePalColors.White
                        )
                    }
                }
                
                Text(
                    text = "Get spiritual guidance and support",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BiblePalColors.TextInverseSecondary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 0.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
        
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Available Pastors",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = BiblePalColors.Black
                )
            }
            
            items(pastors) { pastor ->
                PastorCard(
                    pastor = pastor,
                    onClick = { /* Handle pastor click */ }
                )
            }
        }
    }
}

@Composable
private fun PastorCard(
    pastor: Pastor,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Pastor Image
            AsyncImage(
                model = pastor.imageUrl,
                contentDescription = pastor.name,
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Name and availability
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = pastor.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BiblePalColors.Black,
                        modifier = Modifier.weight(1f)
                    )
                    
                    Surface(
                        color = if (pastor.isAvailable) 
                            MaterialTheme.colorScheme.primaryContainer 
                        else 
                            MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (pastor.isAvailable) "Available" else "Busy",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 12.sp,
                            color = if (pastor.isAvailable) 
                                MaterialTheme.colorScheme.onPrimaryContainer 
                            else 
                                MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
                
                // Title and Church
                Text(
                    text = "${pastor.title} • ${pastor.church}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
                
                // Bio
                Text(
                    text = pastor.bio,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 8.dp)
                )
                
                // Specialties
                if (pastor.specialties.isNotEmpty()) {
                    Row(
                        modifier = Modifier.padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        pastor.specialties.take(3).forEach { specialty ->
                            Surface(
                                color = BiblePalColors.Black.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = specialty,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 10.sp,
                                    color = BiblePalColors.Black
                                )
                            }
                        }
                    }
                }
                
                // Rating
                if (pastor.rating > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = pastor.rating.toString(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
