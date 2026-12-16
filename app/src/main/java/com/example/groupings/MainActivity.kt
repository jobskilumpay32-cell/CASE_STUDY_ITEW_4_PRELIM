package com.example.groupings

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.groupings.feature.auth.presentation.AuthAndProfileScreen
import com.example.groupings.ui.theme.PresyoGasTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PresyoGasTheme {
                AuthAndProfileScreen(
                    webClientId = ""
                )
            }
        }
    }
}
