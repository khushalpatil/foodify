package com.foodify.app

import android.app.Application
import com.foodify.app.data.FoodifyDatabase
import com.foodify.app.data.MenuRepository

class FoodifyApplication : Application() {

    val repository: MenuRepository by lazy {
        MenuRepository(FoodifyDatabase.getInstance(this).dao())
    }
}
