package com.foodify.app.ui.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.foodify.app.data.MenuItemEntity
import com.foodify.app.ui.FoodifyViewModel

@Composable
fun MenuScreen(viewModel: FoodifyViewModel, contentPadding: PaddingValues) {
    val items by viewModel.menuItems.collectAsState()
    val grouped = items.filter { it.isAvailable }.groupBy { it.category }

    LazyColumn(contentPadding = contentPadding, modifier = Modifier.fillMaxWidth()) {
        grouped.forEach { (category, categoryItems) ->
            item {
                Text(
                    text = category,
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp)
                )
            }
            items(categoryItems) { menuItem ->
                MenuItemRow(menuItem) { viewModel.addToCart(menuItem) }
            }
        }
    }
}

@Composable
private fun MenuItemRow(item: MenuItemEntity, onAdd: () -> Unit) {
    Card(modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 6.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                Text(item.description, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
                Text("$%.2f".format(item.price), style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = onAdd) {
                Icon(Icons.Filled.AddShoppingCart, contentDescription = "Add ${item.name} to cart")
            }
        }
    }
}
