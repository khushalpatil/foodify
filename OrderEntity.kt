package com.foodify.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A confirmed order placed by a customer at checkout.
 */
@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val placedAtEpochMillis: Long,
    val totalPrice: Double,
    val status: String = "Confirmed"
)

/**
 * A line item belonging to an order (denormalized snapshot of the menu item
 * at the time of purchase, so historic orders stay accurate even if the
 * menu item is later edited or removed).
 */
@Entity(tableName = "order_items")
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val menuItemName: String,
    val unitPrice: Double,
    val quantity: Int
)
