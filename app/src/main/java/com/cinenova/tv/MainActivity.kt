package com.cinenova.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.cinenova.tv.ui.navigation.CineNovaNavHost
import com.cinenova.tv.ui.theme.CineNovaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as CineNovaApp).container
        setContent {
            CineNovaTheme {
                CineNovaNavHost(container = container)
            }
        }
    }
}
