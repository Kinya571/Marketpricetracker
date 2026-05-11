package com.kinya.marketpricetracker.Navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.kinya.marketpricetracker.ui.theme.screens.Compare.ComparePricesScreen
import com.kinya.marketpricetracker.ui.theme.screens.Home.HomeScreen
import com.kinya.marketpricetracker.ui.theme.screens.Login.LoginScreen
import com.kinya.marketpricetracker.ui.theme.screens.PostPrice.PostPriceScreen
import com.kinya.marketpricetracker.ui.theme.screens.Register.RegisterScreen
import com.kinya.marketpricetracker.ui.theme.screens.Splash.SplashScreen
import com.kinya.marketpricetracker.ui.theme.screens.profile.ProfileScreen
import com.kinya.marketpricetracker.ui.theme.screens.chat.ChatScreen
import com.kinya.marketpricetracker.ui.theme.screens.chat.ChatListScreen
import com.kinya.marketpricetracker.ui.theme.screens.ProductDetails.ProductDetailsScreen

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object PostPrice : Screen("post_price")
    object Compare : Screen("compare")
    object Profile : Screen("profile")
    object Chat : Screen("chat/{receiverId}/{receiverName}") {
        fun createRoute(id: String, name: String) = "chat/$id/$name"
    }
    object ChatList : Screen("chat_list")
    object ProductDetails : Screen("product_details/{listingId}") {
        fun createRoute(id: String) = "product_details/$id"
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController)
        }
        composable(Screen.Login.route) {
            LoginScreen(navController)
        }
        composable(Screen.Register.route) {
            RegisterScreen(navController)
        }
        composable(Screen.Home.route) {
            HomeScreen(navController)
        }
        composable(Screen.PostPrice.route) {
            PostPriceScreen(navController)
        }
        composable(Screen.Compare.route) {
            ComparePricesScreen(navController)
        }
        composable(Screen.Profile.route) {
            ProfileScreen(navController)
        }
        composable(
            route = Screen.Chat.route,
            arguments = listOf(
                navArgument("receiverId") { type = NavType.StringType },
                navArgument("receiverName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val receiverId = backStackEntry.arguments?.getString("receiverId") ?: ""
            val receiverName = backStackEntry.arguments?.getString("receiverName") ?: ""
            ChatScreen(navController, receiverId, receiverName)
        }
        composable(Screen.ChatList.route) {
            ChatListScreen(navController)
        }
        composable(
            route = Screen.ProductDetails.route,
            arguments = listOf(navArgument("listingId") { type = NavType.StringType })
        ) { backStackEntry ->
            val listingId = backStackEntry.arguments?.getString("listingId") ?: ""
            // We'll create this screen next
            ProductDetailsScreen(navController, listingId)
        }
    }
}
