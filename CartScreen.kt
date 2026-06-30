package com.foodify.app.ui.cart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.foodify.app.data.CartItem
import com.foodify.app.ui.FoodifyViewModel

@Composable
fun CartScreen(viewModel: FoodifyViewModel, contentPadding: PaddingValues, onCheckedOut: () -> Unit) {
    val cart by viewModel.cart.collectAsState()
    val total by viewModel.cartTotal.collectAsState()

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(contentPadding)) {
        if (cart.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Your cart is empty. Add something tasty from the menu!")
            }
            return@Column
        }

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(cart) { cartItem ->
                CartRow(
                    cartItem = cartItem,
                    onIncrease = { viewModel.addToCart(cartItem.menuItem) },
                    onDecrease = { viewModel.decreaseQuantity(cartItem.menuItem) },
                    onRemove = { viewModel.removeFromCart(cartItem.menuItem) }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Total: $%.2f".format(total), style = MaterialTheme.typography.titleMedium)
            Button(onClick = { viewModel.checkout { onCheckedOut() } }) {
                Text("Checkout")
            }
        }
    }
}

@Composable
private fun CartRow(cartItem: CartItem, onIncrease: () -> Unit, onDecrease: () -> Unit, onRemove: () -> Unit) {
    Card(modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 6.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(cartItem.menuItem.name, style = MaterialTheme.typography.titleMedium)
                Text("$%.2f each".format(cartItem.menuItem.price), style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = onDecrease) { Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity") }
            Text("${cartItem.quantity}")
            IconButton(onClick = onIncrease) { Icon(Icons.Filled.Add, contentDescription = "Increase quantity") }
            IconButton(onClick = onRemove) { Icon(Icons.Filled.Delete, contentDescription = "Remove item") }
        }
    }
}
