package com.example.bible_pal_app.navigation

import androidx.compose.runtime.*
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.bible_pal_app.presentation.MainScreen
import com.example.bible_pal_app.presentation.auth.AuthScreen
import com.example.bible_pal_app.presentation.auth.AuthMode
import com.example.bible_pal_app.presentation.profile.EditProfileScreen
import com.example.bible_pal_app.presentation.content.ContentScreen
import com.example.bible_pal_app.presentation.content.ContentDetailScreen
import com.example.bible_pal_app.presentation.shop.CartScreen
import com.example.bible_pal_app.presentation.shop.ProductDetailScreen
import com.example.bible_pal_app.presentation.prayers.AddPrayerScreen
import com.example.bible_pal_app.presentation.profile.MyGroupsScreen

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Auth : Screen("auth")
    object Home : Screen("home")
    object EditProfile : Screen("edit_profile")
    object MyGroups : Screen("my_groups")
    object Content : Screen("content")
    object ContentDetail : Screen("content_detail/{contentId}") {
        fun createRoute(contentId: String) = "content_detail/$contentId"
    }
    object Cart : Screen("cart")
    object ProductDetail : Screen("product_detail/{productId}") {
        fun createRoute(productId: String) = "product_detail/$productId"
    }
    object AddPrayer : Screen("add_prayer")
}

@Composable
fun BiblePalNavigation(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Home.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        addAllScreens(navController)
    }
}

fun NavGraphBuilder.addAllScreens(navController: NavHostController) {
    // Main app screen with bottom navigation
    composable(Screen.Home.route) {
        MainScreen(
            navController = navController,
            onNavigateToAuth = {
                navController.navigate(Screen.Auth.route)
            },
            onNavigateToContent = { contentId ->
                navController.navigate(Screen.ContentDetail.createRoute(contentId))
            },
            onNavigateToProduct = { productId ->
                navController.navigate(Screen.ProductDetail.createRoute(productId))
            },
            onNavigateToAddPrayer = {
                navController.navigate(Screen.AddPrayer.route)
            },
            onNavigateToCart = {
                navController.navigate(Screen.Cart.route)
            },
            onNavigateToEditProfile = {
                navController.navigate(Screen.EditProfile.route)
            },
            onNavigateToMyGroups = {
                navController.navigate(Screen.MyGroups.route)
            }
        )
    }

    // Authentication Screen
    composable(Screen.Auth.route) {
        AuthScreen(
            onAuthSuccess = {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Auth.route) { inclusive = true }
                }
            }
        )
    }

    // Detail screens
    composable(Screen.ContentDetail.route) { backStackEntry ->
        val contentId = backStackEntry.arguments?.getString("contentId") ?: ""
        ContentDetailScreen(
            contentId = contentId,
            onNavigateBack = {
                navController.popBackStack()
            }
        )
    }

    composable(Screen.ProductDetail.route) { backStackEntry ->
        val productId = backStackEntry.arguments?.getString("productId") ?: ""
        ProductDetailScreen(
            productId = productId,
            onNavigateBack = {
                navController.popBackStack()
            },
            onNavigateToCart = {
                navController.navigate(Screen.Cart.route)
            }
        )
    }

    composable(Screen.Cart.route) {
        CartScreen(
            onNavigateBack = {
                navController.popBackStack()
            },
            onNavigateToCheckout = {
                // Handle checkout navigation
                navController.popBackStack()
            }
        )
    }

    composable(Screen.AddPrayer.route) {
        AddPrayerScreen(
            onNavigateBack = {
                navController.popBackStack()
            }
        )
    }

    composable(Screen.EditProfile.route) {
        EditProfileScreen(
            onNavigateBack = {
                navController.popBackStack()
            }
        )
    }

    composable(Screen.MyGroups.route) {
        MyGroupsScreen(
            onNavigateBack = {
                navController.popBackStack()
            },
            onNavigateToLogin = {
                navController.navigate(Screen.Auth.route)
            }
        )
    }

    composable(Screen.Content.route) {
        ContentScreen(
            onContentClick = { content ->
                navController.navigate(Screen.ContentDetail.createRoute(content.id))
            }
        )
    }
}
