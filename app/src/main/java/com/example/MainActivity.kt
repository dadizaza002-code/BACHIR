package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.StationeryHomeScreen
import com.example.ui.theme.StationeryStoreTheme
import com.example.ui.viewmodel.StationeryViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StationeryStoreTheme {
                val viewModel: StationeryViewModel = viewModel()
                StationeryHomeScreen(viewModel = viewModel)
            }
        }
    }
}
