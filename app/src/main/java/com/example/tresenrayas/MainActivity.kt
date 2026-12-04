package com.example.tresenrayas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.tresenrayas.ui.presentation.navigation.TresEnRayasNavigation
import com.example.tresenrayas.ui.presentation.theme.TresEnRayasTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TresEnRayasTheme {
                TresEnRayasNavigation()
            }
        }
}



@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    TresEnRayasTheme() {

    }
}
}