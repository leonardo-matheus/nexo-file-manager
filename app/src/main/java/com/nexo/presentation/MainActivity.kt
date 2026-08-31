package com.nexo.presentation

import android.os.Bundle
import android.content.res.Configuration
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import android.graphics.Color
import dagger.hilt.android.AndroidEntryPoint
import com.nexo.ui.theme.NexoTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Set window background to match Compose theme (dark = black, light = white)
        val isNight = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        window.decorView.setBackgroundColor(if (isNight) Color.BLACK else Color.WHITE)

        setContent {
            NexoTheme {
                NexoApp()
            }
        }
    }
}
