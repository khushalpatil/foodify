package com.foodify.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [MenuItemEntity::class, OrderEntity::class, OrderItemEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FoodifyDatabase : RoomDatabase() {

    abstract fun dao(): FoodifyDao

    companion object {
        @Volatile private var INSTANCE: FoodifyDatabase? = null

        fun getInstance(context: Context): FoodifyDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FoodifyDatabase::class.java,
                    "foodify.db"
                ).build().also { INSTANCE = it }
            }
    }
}
