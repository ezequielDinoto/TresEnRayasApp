package com.example.tresenrayas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

import com.example.tresenrayas.ui.presentation.navigation.TresEnRayasNavigation
import com.example.tresenrayas.ui.presentation.theme.TresEnRayasTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TresEnRayasTheme {
                TresEnRayasNavigation(onCloseApp = { finish() })
            }
        }

    }
}