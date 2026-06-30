package com.foodify.app.data

/** A menu item plus a chosen quantity, held in memory until checkout. */
data class CartItem(
    val menuItem: MenuItemEntity,
    val quantity: Int
) {
    val lineTotal: Double get() = menuItem.price * quantity
}

/** An order joined with its line items, used for the order history screen. */
data class OrderWithItems(
    val order: OrderEntity,
    val items: List<OrderItemEntity>
)
