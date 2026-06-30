package com.foodify.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.foodify.app.ui.FoodifyViewModel
import com.foodify.app.ui.navigation.FoodifyNavGraph
import com.foodify.app.ui.theme.FoodifyTheme

class MainActivity : ComponentActivity() {

    private val viewModel: FoodifyViewModel by viewModels {
        FoodifyViewModel.factory((application as FoodifyApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FoodifyTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    FoodifyNavGraph(viewModel)
                }
            }
        }
    }
}
