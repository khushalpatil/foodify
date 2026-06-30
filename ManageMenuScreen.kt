package com.foodify.app.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.foodify.app.data.MenuItemEntity
import com.foodify.app.ui.FoodifyViewModel

/**
 * Lets restaurant staff keep the menu accurate without a developer in the
 * loop, and surfaces a quick sales summary in place of a manual report.
 */
@Composable
fun ManageMenuScreen(viewModel: FoodifyViewModel, contentPadding: PaddingValues) {
    val menuItems by viewModel.menuItems.collectAsState()
    val orders by viewModel.orders.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.padding(contentPadding),
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) { Text("+") }
        }
    ) { innerPadding ->
        LazyColumn(contentPadding = innerPadding, modifier = Modifier.fillMaxWidth()) {
            item {
                SalesSummaryCard(orderCount = orders.size, revenue = orders.sumOf { it.totalPrice })
            }
            items(menuItems) { item ->
                AdminMenuRow(item, onDelete = { viewModel.deleteMenuItem(item) })
            }
        }
    }

    if (showAddDialog) {
        AddMenuItemDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, description, price, category ->
                viewModel.addMenuItem(name, description, price, category)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun SalesSummaryCard(orderCount: Int, revenue: Double) {
    Card(modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Sales Summary", style = MaterialTheme.typography.titleMedium)
            Text("Orders placed: $orderCount")
            Text("Total revenue: $%.2f".format(revenue))
        }
    }
}

@Composable
private fun AdminMenuRow(item: MenuItemEntity, onDelete: () -> Unit) {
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
                Text(item.name, style = MaterialTheme.typography.titleMedium)
                Text("${item.category} • $%.2f".format(item.price), style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete ${item.name}")
            }
        }
    }
}

@Composable
private fun AddMenuItemDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, description: String, price: Double, category: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Menu Item") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") })
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price") })
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") })
            }
        },
        confirmButton = {
            Button(onClick = {
                val parsedPrice = price.toDoubleOrNull() ?: 0.0
                if (name.isNotBlank() && category.isNotBlank()) {
                    onConfirm(name, description, parsedPrice, category)
                }
            }) { Text("Add") }
        },
        dismissButton = {
            Button(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
