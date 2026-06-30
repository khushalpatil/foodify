package com.foodify.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a single item on the restaurant's menu.
 * Managed by restaurant staff via the Manage Menu screen.
 */
@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val price: Double,
    val category: String,
    val isAvailable: Boolean = true
)
