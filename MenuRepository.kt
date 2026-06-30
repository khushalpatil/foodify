package com.foodify.app.data

import kotlinx.coroutines.flow.Flow

/**
 * Single source of truth for menu and order data. Keeping this layer separate
 * from the DAO means the UI/ViewModels never talk to Room directly, which
 * makes the app easier to test and to later point at a real backend.
 */
class MenuRepository(private val dao: FoodifyDao) {

    val menuItems: Flow<List<MenuItemEntity>> = dao.observeMenuItems()
    val orders: Flow<List<OrderEntity>> = dao.observeOrders()

    suspend fun seedIfEmpty() {
        if (dao.menuItemCount() == 0) {
            SEED_MENU.forEach { dao.insertMenuItem(it) }
        }
    }

    suspend fun addMenuItem(name: String, description: String, price: Double, category: String) {
        dao.insertMenuItem(MenuItemEntity(name = name, description = description, price = price, category = category))
    }

    suspend fun updateMenuItem(item: MenuItemEntity) = dao.updateMenuItem(item)

    suspend fun deleteMenuItem(item: MenuItemEntity) = dao.deleteMenuItem(item)

    /**
     * Persists the cart as a confirmed order with a snapshot of each line
     * item, then returns the new order id.
     */
    suspend fun checkout(cart: List<CartItem>): Long {
        val total = cart.sumOf { it.lineTotal }
        val orderId = dao.insertOrder(
            OrderEntity(placedAtEpochMillis = System.currentTimeMillis(), totalPrice = total)
        )
        dao.insertOrderItems(
            cart.map {
                OrderItemEntity(
                    orderId = orderId,
                    menuItemName = it.menuItem.name,
                    unitPrice = it.menuItem.price,
                    quantity = it.quantity
                )
            }
        )
        return orderId
    }

    suspend fun getOrderItems(orderId: Long): List<OrderItemEntity> = dao.getOrderItems(orderId)

    companion object {
        private val SEED_MENU = listOf(
            MenuItemEntity(name = "Margherita Pizza", description = "Tomato, mozzarella, basil", price = 9.99, category = "Mains"),
            MenuItemEntity(name = "Cheeseburger", description = "Beef patty, cheddar, lettuce, bun", price = 8.49, category = "Mains"),
            MenuItemEntity(name = "Caesar Salad", description = "Romaine, parmesan, croutons", price = 6.99, category = "Starters"),
            MenuItemEntity(name = "Garlic Bread", description = "Toasted baguette, garlic butter", price = 3.99, category = "Starters"),
            MenuItemEntity(name = "Chocolate Lava Cake", description = "Warm cake, molten center", price = 5.49, category = "Desserts"),
            MenuItemEntity(name = "Iced Tea", description = "Freshly brewed, served cold", price = 2.49, category = "Drinks")
        )
    }
}
