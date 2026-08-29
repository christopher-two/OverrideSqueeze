package org.override.squeeze

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import org.override.squeeze.core.navigation.SqueezeApp
import org.override.squeeze.ui.theme.OverrideSqueezeTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OverrideSqueezeTheme {
                SqueezeApp()
            }
        }
    }
}
