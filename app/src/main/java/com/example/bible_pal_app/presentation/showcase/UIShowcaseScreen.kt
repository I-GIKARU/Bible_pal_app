package com.example.bible_pal_app.presentation.showcase

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bible_pal_app.presentation.components.*
import com.example.bible_pal_app.ui.theme.BiblePalColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UIShowcaseScreen(
    onNavigateBack: () -> Unit
) {
    var textFieldValue by remember { mutableStateOf("") }
    var searchValue by remember { mutableStateOf("") }
    var multilineValue by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TopBar(
            title = "UI Showcase",
            navigationIcon = Icons.Default.ArrowBack,
            onNavigationClick = onNavigateBack,
            actions = {
                IconButton(onClick = { /* Handle action */ }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More")
                }
            }
        )
        
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Cards Section
            item {
                ShowcaseSection(title = "Cards") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card {
                            Text(
                                text = "Card",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "This is an elegant card with subtle shadows and borders.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        
                        MinimalCard {
                            Text(
                                text = "Minimal Card",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "A clean, minimal card design.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        
                        GlassCard {
                            Text(
                                text = "Glass Card",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "A glass-like card with transparency effects.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
            
            // Buttons Section
            item {
                ShowcaseSection(title = "Buttons") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PrimaryButton(
                            text = "Primary Button",
                            onClick = { isLoading = !isLoading },
                            icon = Icons.Default.Star,
                            isLoading = isLoading
                        )
                        
                        SecondaryButton(
                            text = "Secondary Button",
                            onClick = { },
                            icon = Icons.Default.Favorite
                        )
                        
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TextButton(
                                text = "Text Button",
                                onClick = { },
                                modifier = Modifier.weight(1f)
                            )
                            
                            FloatingActionButton(
                                onClick = { },
                                icon = Icons.Default.Add
                            )
                        }
                    }
                }
            }
            
            // Text Fields Section
            item {
                ShowcaseSection(title = "Text Fields") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        TextField(
                            value = textFieldValue,
                            onValueChange = { textFieldValue = it },
                            label = "Email Address",
                            placeholder = "Enter your email",
                            leadingIcon = Icons.Default.Email
                        )
                        
                        SearchTextField(
                            value = searchValue,
                            onValueChange = { searchValue = it },
                            placeholder = "Search for prayers...",
                            leadingIcon = Icons.Default.Search,
                            trailingIcon = if (searchValue.isNotEmpty()) Icons.Default.Clear else null,
                            onTrailingIconClick = { searchValue = "" }
                        )
                        
                        MultilineTextField(
                            value = multilineValue,
                            onValueChange = { multilineValue = it },
                            label = "Prayer Request",
                            placeholder = "Share your prayer request with the community...",
                            minLines = 3
                        )
                    }
                }
            }
            
            // Typography Section
            item {
                ShowcaseSection(title = "Typography") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Display Large",
                            style = MaterialTheme.typography.displayLarge
                        )
                        Text(
                            text = "Headline Medium",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "Title Large",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Body Large - This is the main body text used throughout the app for readable content.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "Body Medium - Secondary text for descriptions and details.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Label Small - Used for captions and small labels.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            // Colors Section
            item {
                ShowcaseSection(title = "Colors") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ColorSwatch("Primary", MaterialTheme.colorScheme.primary)
                        ColorSwatch("Secondary", MaterialTheme.colorScheme.secondary)
                        ColorSwatch("Surface", MaterialTheme.colorScheme.surface)
                        ColorSwatch("Background", MaterialTheme.colorScheme.background)
                        ColorSwatch("Error", MaterialTheme.colorScheme.error)
                    }
                }
            }
            
            // Bottom spacing
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun ShowcaseSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = BiblePalColors.Black, // Always black section headers
            modifier = Modifier.padding(bottom = 12.dp)
        )
        content()
    }
}

@Composable
private fun ColorSwatch(
    name: String,
    color: androidx.compose.ui.graphics.Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .padding(end = 12.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = color,
                shape = MaterialTheme.shapes.small
            ) {}
        }
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
    }
}
