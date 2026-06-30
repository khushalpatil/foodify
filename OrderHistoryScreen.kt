package com.foodify.app.ui.orders

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.foodify.app.data.OrderEntity
import com.foodify.app.data.OrderItemEntity
import com.foodify.app.ui.FoodifyViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrderHistoryScreen(viewModel: FoodifyViewModel, contentPadding: PaddingValues) {
    val orders by viewModel.orders.collectAsState()

    if (orders.isEmpty()) {
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding), contentAlignment = Alignment.Center) {
            Text("No orders yet. Your past orders will show up here.")
        }
        return
    }

    LazyColumn(contentPadding = contentPadding, modifier = Modifier.fillMaxWidth()) {
        items(orders) { order ->
            OrderRow(order, viewModel)
        }
    }
}

@Composable
private fun OrderRow(order: OrderEntity, viewModel: FoodifyViewModel) {
    var expanded by remember { mutableStateOf(false) }
    var lineItems by remember { mutableStateOf<List<OrderItemEntity>>(emptyList()) }
    val coroutineScope = rememberCoroutineScope()
    val dateLabel = remember(order.placedAtEpochMillis) {
        SimpleDateFormat("MMM d, yyyy h:mm a", Locale.getDefault()).format(Date(order.placedAtEpochMillis))
    }

    Card(modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 6.dp)
        .clickable {
            expanded = !expanded
            if (expanded && lineItems.isEmpty()) {
                // Loaded lazily so order history stays cheap to render at scale.
                coroutineScope.launch {
                    lineItems = viewModel.getOrderItems(order.id)
                }
            }
        }) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Order #${order.id}", style = MaterialTheme.typography.titleMedium)
                Text("$%.2f".format(order.totalPrice))
            }
            Text(dateLabel, style = MaterialTheme.typography.bodyMedium)
            Text(order.status, style = MaterialTheme.typography.bodyMedium)

            if (expanded) {
                lineItems.forEach { lineItem ->
                    Text("${lineItem.quantity} x ${lineItem.menuItemName} — $%.2f".format(lineItem.unitPrice * lineItem.quantity))
                }
            }
        }
    }
}
