package com.suplz.velbovapp.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.suplz.velbovapp.presentation.navigation.AppNavigation
import com.suplz.velbovapp.presentation.ui.theme.VelbovAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VelbovAppTheme {
                AppNavigation()
            }
        }
    }
}

