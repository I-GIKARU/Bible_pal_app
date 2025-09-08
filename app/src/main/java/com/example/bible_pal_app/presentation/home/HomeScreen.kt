package com.example.bible_pal_app.presentation.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bible_pal_app.presentation.components.*
import com.example.bible_pal_app.ui.theme.BiblePalColors
import org.koin.androidx.compose.koinViewModel

data class QuickAction(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToContent: (String) -> Unit,
    onNavigateToProduct: (String) -> Unit,
    onNavigateToPrayers: () -> Unit,
    onNavigateToPastors: () -> Unit, // Added pastors navigation
    onNavigateToShop: () -> Unit,
    onNavigateToCommunity: () -> Unit,
    onNavigateToProfile: () -> Unit,
    viewModel: HomeViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // For now, use a simple greeting - we'll enhance this later
    val userName = "Explorer" // Default greeting for all users
    
    // State for content status viewer
    var showStatusViewer by remember { mutableStateOf(false) }
    var selectedContentIndex by remember { mutableIntStateOf(0) }
    
    val quickActions = remember {
        listOf(
            QuickAction(
                title = "Shop",
                description = "Christian resources",
                icon = Icons.Default.ShoppingCart,
                onClick = onNavigateToShop
            ),
            QuickAction(
                title = "Community",
                description = "Prayers & fellowship",
                icon = Icons.Default.People,
                onClick = onNavigateToCommunity
            ),
            QuickAction(
                title = "Pastors", 
                description = "Connect with pastors",
                icon = Icons.Default.Person,
                onClick = onNavigateToPastors
            ),
            QuickAction(
                title = "Profile",
                description = "Manage your account",
                icon = Icons.Default.AccountCircle,
                onClick = onNavigateToProfile
            )
        )
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Status Bar Aware Greeting Top Bar (extends into status bar area)
        GreetingTopBar(
            userName = userName,
            onNotificationClick = { /* Handle notifications */ }
        )
        
        // Content Status Row (like WhatsApp status)
        if (uiState.allContent.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                ContentStatusRow(
                    content = uiState.allContent,
                    onContentClick = { content ->
                        // Find the index of the clicked content
                        selectedContentIndex = uiState.allContent.indexOf(content)
                        showStatusViewer = true
                    },
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
        
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            if (uiState.isLoading) {
                LoadingScreen()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Quick Actions Grid (moved to top, no welcome section)
                    item {
                        QuickActionsGridSection(quickActions)
                    }
                    
                    // Featured Content
                    if (uiState.featuredContent.isNotEmpty()) {
                        item {
                            FeaturedContentSection(
                                content = uiState.featuredContent,
                                onContentClick = onNavigateToContent
                            )
                        }
                    }
                    
                    // Recent Prayers
                    if (uiState.recentPrayers.isNotEmpty()) {
                        item {
                            RecentPrayersSection(
                                prayers = uiState.recentPrayers,
                                onViewAllClick = onNavigateToPrayers
                            )
                        }
                    }
                    
                    // Featured Products
                    if (uiState.featuredProducts.isNotEmpty()) {
                        item {
                            FeaturedProductsSection(
                                products = uiState.featuredProducts,
                                onProductClick = onNavigateToProduct
                            )
                        }
                    }
                    
                    // Bottom spacing
                    item {
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
            
            // Error handling
            uiState.error?.let { error ->
                LaunchedEffect(error) {
                    viewModel.clearError()
                }
            }
        }
    }
    
    // Content Status Viewer
    if (showStatusViewer && uiState.allContent.isNotEmpty()) {
        ContentStatusViewer(
            contentList = uiState.allContent,
            initialIndex = selectedContentIndex,
            onDismiss = { showStatusViewer = false }
        )
    }
}

@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 4.dp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Loading your spiritual journey...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickActionsGridSection(actions: List<QuickAction>) {
    Column {
        SectionHeader(
            title = "Quick Actions",
            subtitle = "Access your favorite features"
        )
        
        // Grid layout with 2 columns
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // First row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                actions.take(2).forEach { action ->
                    QuickActionGridCard(
                        title = action.title,
                        description = action.description,
                        icon = action.icon,
                        onClick = action.onClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            // Second row
            if (actions.size > 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    actions.drop(2).take(2).forEach { action ->
                        QuickActionGridCard(
                            title = action.title,
                            description = action.description,
                            icon = action.icon,
                            onClick = action.onClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    // Fill remaining space if odd number of items
                    if (actions.size % 2 != 0 && actions.size == 3) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionGridCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(120.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(32.dp),
                tint = BiblePalColors.Black
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun FeaturedContentSection(
    content: List<com.example.bible_pal_app.data.model.Content>,
    onContentClick: (String) -> Unit
) {
    Column {
        SectionHeader(
            title = "Featured Content",
            subtitle = "Discover inspiring articles and devotions"
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(content) { contentItem ->
                ContentCard(
                    content = contentItem,
                    onClick = { onContentClick(contentItem.id) }
                )
            }
        }
    }
}

@Composable
private fun RecentPrayersSection(
    prayers: List<com.example.bible_pal_app.data.model.Prayer>,
    onViewAllClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionHeader(
                title = "Recent Prayer Requests",
                subtitle = "Join others in prayer"
            )
            
            TextButton(onClick = onViewAllClick) {
                Text("View All")
            }
        }
        
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            prayers.take(3).forEach { prayer ->
                PrayerCard(
                    prayer = prayer,
                    onPrayClick = { /* Handle pray action */ }
                )
            }
        }
    }
}

@Composable
private fun FeaturedProductsSection(
    products: List<com.example.bible_pal_app.data.model.Product>,
    onProductClick: (String) -> Unit
) {
    Column {
        SectionHeader(
            title = "Featured Products",
            subtitle = "Christian books, music, and resources"
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(products) { product ->
                ProductCard(
                    product = product,
                    onClick = { onProductClick(product.id) }
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String? = null
) {
    Column(
        modifier = Modifier.padding(bottom = 16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = BiblePalColors.Black // Always black titles
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(160.dp)
            .height(120.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(32.dp),
                tint = BiblePalColors.Black // Always black icons
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
