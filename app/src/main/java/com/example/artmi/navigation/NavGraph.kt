package com.example.artmi.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.artmi.ui.screens.EditArtworkScreen
import com.example.artmi.ui.screens.ForgotPasswordScreen
import com.example.artmi.ui.screens.LoginScreen
import com.example.artmi.ui.screens.RegisterScreen
import com.example.artmi.ui.screens.SplashScreen
import com.example.artmi.ui.screens.DashboardScreen
import com.example.artmi.ui.screens.UploadArtworkScreen
import com.example.artmi.ui.screens.ArtworkDetailScreen
import com.example.artmi.ui.screens.ProfileScreen
import com.example.artmi.ui.screens.ChatListScreen
import com.example.artmi.ui.screens.ChatDetailScreen
import com.example.artmi.ui.screens.MyArtworksScreen
import com.example.artmi.ui.screens.EditProfileScreen
import com.example.artmi.ui.screens.PurchasedArtScreen
import com.example.artmi.ui.screens.SettingsScreen
import com.example.artmi.ui.screens.MpesaPaymentScreen


import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.artmi.viewmodel.AuthViewModel
import com.example.artmi.viewmodel.MediaViewModel

@Composable
fun ArtmiNavGraph(navController: NavHostController) {
    // Create shared ViewModels scoped to the NavGraph
    val authViewModel: AuthViewModel = viewModel()
    val mediaViewModel: MediaViewModel = viewModel()

    // Navigation Container
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {

        // Splash Screen
        composable(route = Screen.Splash.route) {
            SplashScreen(navController)
        }

        // Login Screen
        composable(route = Screen.Login.route) {
            LoginScreen(navController, authViewModel)
        }

        // Register Screen
        composable(route = Screen.Register.route) {
            RegisterScreen(navController, authViewModel)
        }

        // Forgot Password Screen
        composable(route = Screen.ForgotPassword.route) {
            ForgotPasswordScreen(navController, authViewModel)
        }

        // Dashboard Screen
        composable(route = Screen.Dashboard.route) {
            DashboardScreen(navController, authViewModel, mediaViewModel)
        }

        // Profile Screen
        composable(route = Screen.Profile.route) {
            ProfileScreen(navController, authViewModel)
        }

        // Upload Artwork Screen
        composable(route = Screen.UploadArtwork.route) {
            UploadArtworkScreen(navController, authViewModel, mediaViewModel)
        }

        // Artwork Detail Screen with ID
        composable(
            route = Screen.ArtworkDetail.route,
            arguments = listOf(
                navArgument("artworkId") {
                    type = NavType.StringType
                }
            )
        ) { backStack ->
            val artworkId = backStack.arguments?.getString("artworkId") ?: ""
            ArtworkDetailScreen(navController, artworkId, authViewModel, mediaViewModel)
        }

        // Edit Artwork Screen with ID
        composable(
            route = Screen.EditArtwork.route,
            arguments = listOf(
                navArgument("artworkId") {
                    type = NavType.StringType
                }
            )
        ) { backStack ->
            val artworkId = backStack.arguments?.getString("artworkId") ?: ""
            EditArtworkScreen(navController, artworkId, authViewModel, mediaViewModel)
        }

        // Chat List Screen
        composable(route = Screen.ChatList.route) {
            ChatListScreen(navController, authViewModel)
        }

        // Chat Detail Screen
        composable(
            route = Screen.ChatDetail.route,
            arguments = listOf(
                navArgument("chatId") { type = NavType.StringType },
                navArgument("otherUserName") { type = NavType.StringType }
            )
        ) { backStack ->
            val chatId = backStack.arguments?.getString("chatId") ?: ""
            val otherUserName = backStack.arguments?.getString("otherUserName") ?: ""
            ChatDetailScreen(navController, chatId, otherUserName, authViewModel)
        }

        // My Artworks Screen
        composable(route = Screen.MyArtworks.route) {
            MyArtworksScreen(navController, authViewModel, mediaViewModel)
        }

        // Edit Profile Screen
        composable(route = Screen.EditProfile.route) {
            EditProfileScreen(navController, authViewModel)
        }

        // Purchased Art Screen
        composable(route = Screen.PurchasedArt.route) {
            PurchasedArtScreen(navController)
        }

        // Settings Screen
        composable(route = Screen.Settings.route) {
            SettingsScreen(navController)
        }

        // M-Pesa Payment Screen
        composable(
            route = Screen.MpesaPayment.route,
            arguments = listOf(
                navArgument("artworkId") { type = NavType.StringType },
                navArgument("amount") { type = NavType.StringType }
            )
        ) { backStack ->
            val artworkId = backStack.arguments?.getString("artworkId") ?: ""
            val amount = backStack.arguments?.getString("amount") ?: "0"
            MpesaPaymentScreen(navController, artworkId, amount)
        }
    }
}



