package com.example.bible_pal_app.presentation.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bible_pal_app.presentation.components.Card
import com.example.bible_pal_app.presentation.components.TopBar
import com.example.bible_pal_app.ui.theme.BiblePalColors

data class SettingsItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

data class SettingsToggleItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val isChecked: Boolean,
    val onToggle: (Boolean) -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onThemeToggle: (Boolean) -> Unit,
    isDarkTheme: Boolean = false
) {
    val settingsItems = listOf(
        SettingsItem(
            title = "Notifications",
            description = "Manage prayer reminders and updates",
            icon = Icons.Default.Notifications,
            onClick = { /* Handle notifications settings */ }
        ),
        SettingsItem(
            title = "Privacy",
            description = "Control your data and privacy settings",
            icon = Icons.Default.Security,
            onClick = { /* Handle privacy settings */ }
        ),
        SettingsItem(
            title = "About",
            description = "App version and information",
            icon = Icons.Default.Info,
            onClick = { /* Handle about */ }
        ),
        SettingsItem(
            title = "Help & Support",
            description = "Get help and contact support",
            icon = Icons.Default.Help,
            onClick = { /* Handle help */ }
        )
    )
    
    val toggleItems = listOf(
        SettingsToggleItem(
            title = "Dark Theme",
            description = "Switch between light and dark themes",
            icon = Icons.Default.DarkMode,
            isChecked = isDarkTheme,
            onToggle = onThemeToggle
        ),
        SettingsToggleItem(
            title = "Push Notifications",
            description = "Receive prayer updates and reminders",
            icon = Icons.Default.NotificationsActive,
            isChecked = true,
            onToggle = { /* Handle notification toggle */ }
        ),
        SettingsToggleItem(
            title = "Auto-sync",
            description = "Automatically sync your data",
            icon = Icons.Default.Sync,
            isChecked = true,
            onToggle = { /* Handle sync toggle */ }
        )
    )

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TopBar(
            title = "Settings",
            navigationIcon = Icons.Default.ArrowBack,
            onNavigationClick = onNavigateBack
        )
        
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Theme Section
            item {
                SectionHeader(title = "Appearance")
            }
            
            items(toggleItems.size) { index ->
                val item = toggleItems[index]
                SettingsToggleCard(
                    item = item,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            // General Section
            item {
                SectionHeader(title = "General")
            }
            
            items(settingsItems.size) { index ->
                val item = settingsItems[index]
                SettingsCard(
                    item = item,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            // Account Section
            item {
                SectionHeader(title = "Account")
            }
            
            item {
                SettingsCard(
                    item = SettingsItem(
                        title = "Sign Out",
                        description = "Sign out of your account",
                        icon = Icons.Default.Logout,
                        onClick = { /* Handle sign out */ }
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    isDestructive = true
                )
            }
            
            // Bottom spacing
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = BiblePalColors.Black, // Always black section headers
        modifier = modifier.padding(vertical = 8.dp)
    )
}

@Composable
private fun SettingsCard(
    item: SettingsItem,
    modifier: Modifier = Modifier,
    isDestructive: Boolean = false
) {
    Card(
        onClick = item.onClick,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                modifier = Modifier.size(24.dp),
                tint = if (isDestructive) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = if (isDestructive) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Navigate",
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsToggleCard(
    item: SettingsToggleItem,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Switch(
                checked = item.isChecked,
                onCheckedChange = item.onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.primary,
                    checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                    uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }
    }
}
