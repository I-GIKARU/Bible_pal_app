package com.example.bible_pal_app.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.bible_pal_app.presentation.components.BottomNavItem
import com.example.bible_pal_app.presentation.components.BottomNavigation
import com.example.bible_pal_app.presentation.home.HomeScreen
import com.example.bible_pal_app.presentation.prayers.MyPrayersScreen
import com.example.bible_pal_app.presentation.community.CommunityScreen
import com.example.bible_pal_app.presentation.pastors.PastorsScreen
import com.example.bible_pal_app.presentation.shop.ShopScreen
import com.example.bible_pal_app.presentation.profile.ProfileScreen

sealed class MainNavRoute(val route: String) {
    object Home : MainNavRoute("main_home")
    object Pastors : MainNavRoute("main_pastors") // Changed from Prayers to Pastors
    object Community : MainNavRoute("main_community") // Community will include prayers
    object Shop : MainNavRoute("main_shop")
    object Profile : MainNavRoute("main_profile")
}

@Composable
fun MainScreen(
    navController: NavHostController,
    onNavigateToAuth: () -> Unit = {},
    onNavigateToContent: (String) -> Unit = {},
    onNavigateToProduct: (String) -> Unit = {},
    onNavigateToAddPrayer: () -> Unit = {},
    onNavigateToCart: () -> Unit = {},
    onNavigateToEditProfile: () -> Unit = {},
    onNavigateToMyGroups: () -> Unit = {}
) {
    val mainNavController = rememberNavController()
    val navBackStackEntry by mainNavController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    
    val bottomNavItems = listOf(
        BottomNavItem(
            label = "Home",
            icon = Icons.Outlined.Home,
            selectedIcon = Icons.Filled.Home,
            route = MainNavRoute.Home.route
        ),
        BottomNavItem(
            label = "Shop",
            icon = Icons.Outlined.ShoppingCart,
            selectedIcon = Icons.Filled.ShoppingCart,
            route = MainNavRoute.Shop.route
        ),
        BottomNavItem(
            label = "", // No label for Community - just icon
            icon = Icons.Outlined.People,
            selectedIcon = Icons.Filled.People,
            route = MainNavRoute.Community.route
        ),
        BottomNavItem(
            label = "Pastors",
            icon = Icons.Outlined.Person,
            selectedIcon = Icons.Filled.Person,
            route = MainNavRoute.Pastors.route
        ),
        BottomNavItem(
            label = "Profile",
            icon = Icons.Outlined.AccountCircle,
            selectedIcon = Icons.Filled.AccountCircle,
            route = MainNavRoute.Profile.route
        )
    )
    
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            BottomNavigation(
                items = bottomNavItems,
                selectedRoute = currentDestination?.route ?: MainNavRoute.Home.route,
                onItemClick = { route ->
                    mainNavController.navigate(route) {
                        popUpTo(mainNavController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                modifier = Modifier.navigationBarsPadding() // Add padding to move it above system nav
            )
        }
    ) { paddingValues ->
        NavHost(
            navController = mainNavController,
            startDestination = MainNavRoute.Home.route,
            modifier = Modifier
                .fillMaxSize()
                // Apply bottom padding to account for our bottom nav + system nav bar
                .padding(bottom = paddingValues.calculateBottomPadding())
        ) {
            composable(MainNavRoute.Home.route) {
                HomeScreen(
                    onNavigateToContent = onNavigateToContent,
                    onNavigateToProduct = onNavigateToProduct,
                    onNavigateToPrayers = {
                        mainNavController.navigate(MainNavRoute.Community.route) // Prayers moved to community
                    },
                    onNavigateToPastors = {
                        mainNavController.navigate(MainNavRoute.Pastors.route) // Navigate to pastors
                    },
                    onNavigateToShop = {
                        mainNavController.navigate(MainNavRoute.Shop.route)
                    },
                    onNavigateToCommunity = {
                        mainNavController.navigate(MainNavRoute.Community.route)
                    },
                    onNavigateToProfile = {
                        mainNavController.navigate(MainNavRoute.Profile.route)
                    }
                )
            }
            
            composable(MainNavRoute.Pastors.route) {
                PastorsScreen() // New Pastors screen
            }
            
            composable(MainNavRoute.Community.route) {
                CommunityScreen(
                    onNavigateToAddPrayer = onNavigateToAddPrayer,
                    onNavigateToLogin = onNavigateToAuth
                )
            }
            
            composable(MainNavRoute.Shop.route) {
                ShopScreen(
                    onProductClick = { product -> onNavigateToProduct(product.id) },
                    onCartClick = onNavigateToCart
                )
            }
            
            composable(MainNavRoute.Profile.route) {
                ProfileScreen(
                    onNavigateToEditProfile = onNavigateToEditProfile,
                    onNavigateToLogin = onNavigateToAuth,
                    onNavigateToMyGroups = onNavigateToMyGroups
                )
            }
        }
    }
}
