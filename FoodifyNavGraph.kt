package com.foodify.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.foodify.app.ui.FoodifyViewModel
import com.foodify.app.ui.admin.ManageMenuScreen
import com.foodify.app.ui.cart.CartScreen
import com.foodify.app.ui.checkout.CheckoutConfirmationScreen
import com.foodify.app.ui.components.FoodifyBottomBar
import com.foodify.app.ui.menu.MenuScreen
import com.foodify.app.ui.orders.OrderHistoryScreen

@Composable
fun FoodifyNavGraph(viewModel: FoodifyViewModel) {
    val navController: NavHostController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val cart by viewModel.cart.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Foodify") }) },
        bottomBar = {
            FoodifyBottomBar(
                currentRoute = currentRoute,
                cartCount = cart.sumOf { it.quantity },
                onTabSelected = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(navController = navController, startDestination = "menu") {
            composable("menu") { MenuScreen(viewModel, innerPadding) }
            composable("cart") {
                CartScreen(viewModel, innerPadding) {
                    navController.navigate("checkout/${viewModel.lastOrderId.value ?: 0}")
                }
            }
            composable(
                route = "checkout/{orderId}",
                arguments = listOf(navArgument("orderId") { type = NavType.LongType })
            ) { backStack ->
                val orderId = backStack.arguments?.getLong("orderId") ?: 0L
                CheckoutConfirmationScreen(orderId, innerPadding) {
                    navController.navigate("menu") {
                        popUpTo(navController.graph.startDestinationId) { inclusive = false }
                    }
                }
            }
            composable("orders") { OrderHistoryScreen(viewModel, innerPadding) }
            composable("admin") { ManageMenuScreen(viewModel, innerPadding) }
        }
    }
}
