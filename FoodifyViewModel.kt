package com.foodify.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.foodify.app.data.CartItem
import com.foodify.app.data.MenuItemEntity
import com.foodify.app.data.MenuRepository
import com.foodify.app.data.OrderEntity
import com.foodify.app.data.OrderItemEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * One shared ViewModel for the whole app. The cart is small, ephemeral
 * state that does not need its own Room table, so it lives here as a
 * StateFlow and is only written to the database at checkout time, which
 * keeps the checkout flow fast and simple.
 */
class FoodifyViewModel(private val repository: MenuRepository) : ViewModel() {

    val menuItems: StateFlow<List<MenuItemEntity>> = repository.menuItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val orders: StateFlow<List<OrderEntity>> = repository.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    val cart: StateFlow<List<CartItem>> = _cart.asStateFlow()

    val cartTotal: StateFlow<Double> = _cart
        .map { items -> items.sumOf { it.lineTotal } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0.0)

    private val _lastOrderId = MutableStateFlow<Long?>(null)
    val lastOrderId: StateFlow<Long?> = _lastOrderId.asStateFlow()

    init {
        viewModelScope.launch { repository.seedIfEmpty() }
    }

    // ---- Cart actions ----
    fun addToCart(item: MenuItemEntity) {
        _cart.update { current ->
            val existing = current.find { it.menuItem.id == item.id }
            if (existing != null) {
                current.map { if (it.menuItem.id == item.id) it.copy(quantity = it.quantity + 1) else it }
            } else {
                current + CartItem(item, 1)
            }
        }
    }

    fun decreaseQuantity(item: MenuItemEntity) {
        _cart.update { current ->
            current.mapNotNull {
                if (it.menuItem.id == item.id) {
                    if (it.quantity > 1) it.copy(quantity = it.quantity - 1) else null
                } else it
            }
        }
    }

    fun removeFromCart(item: MenuItemEntity) {
        _cart.update { current -> current.filterNot { it.menuItem.id == item.id } }
    }

    fun clearCart() {
        _cart.value = emptyList()
    }

    /** Persists the current cart as an order, then clears the cart. */
    fun checkout(onComplete: (Long) -> Unit) {
        val snapshot = _cart.value
        if (snapshot.isEmpty()) return
        viewModelScope.launch {
            val orderId = repository.checkout(snapshot)
            _lastOrderId.value = orderId
            clearCart()
            onComplete(orderId)
        }
    }

    suspend fun getOrderItems(orderId: Long): List<OrderItemEntity> = repository.getOrderItems(orderId)

    // ---- Menu management (admin) actions ----
    fun addMenuItem(name: String, description: String, price: Double, category: String) {
        viewModelScope.launch { repository.addMenuItem(name, description, price, category) }
    }

    fun updateMenuItem(item: MenuItemEntity) {
        viewModelScope.launch { repository.updateMenuItem(item) }
    }

    fun deleteMenuItem(item: MenuItemEntity) {
        viewModelScope.launch { repository.deleteMenuItem(item) }
    }

    companion object {
        fun factory(repository: MenuRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                FoodifyViewModel(repository) as T
        }
    }
}
