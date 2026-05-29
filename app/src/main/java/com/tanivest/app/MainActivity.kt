package com.tanivest.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.rememberNavController
import com.tanivest.app.ui.navigation.TanivestNavGraph
import com.tanivest.app.ui.theme.TanivestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TanivestTheme {
                val navController = rememberNavController()
                TanivestNavGraph(navController = navController)
            }
        }
    }
}
