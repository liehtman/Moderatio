package com.moderatio.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.moderatio.app.ui.navigation.ModeratioNavHost
import com.moderatio.app.ui.theme.ModeratioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ModeratioTheme {
                val navController = rememberNavController()
                ModeratioNavHost(navController = navController)
            }
        }
    }
}
