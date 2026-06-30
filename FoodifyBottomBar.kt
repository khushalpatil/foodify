package com.foodify.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

data class FoodifyTab(val route: String, val label: String)

val foodifyTabs = listOf(
    FoodifyTab("menu", "Menu"),
    FoodifyTab("cart", "Cart"),
    FoodifyTab("orders", "Orders"),
    FoodifyTab("admin", "Manage")
)

@Composable
fun FoodifyBottomBar(currentRoute: String?, cartCount: Int, onTabSelected: (String) -> Unit) {
    NavigationBar {
        foodifyTabs.forEach { tab ->
            NavigationBarItem(
                selected = currentRoute == tab.route,
                onClick = { onTabSelected(tab.route) },
                icon = {
                    when (tab.route) {
                        "menu" -> Icon(Icons.Filled.RestaurantMenu, contentDescription = tab.label)
                        "cart" -> BadgedBox(badge = {
                            if (cartCount > 0) Badge { Text(cartCount.toString()) }
                        }) {
                            Icon(Icons.Filled.ShoppingCart, contentDescription = tab.label)
                        }
                        "orders" -> Icon(Icons.Filled.History, contentDescription = tab.label)
                        else -> Icon(Icons.Filled.Settings, contentDescription = tab.label)
                    }
                },
                label = { Text(tab.label) }
            )
        }
    }
}
