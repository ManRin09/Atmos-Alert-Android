package com.example.atmosalert

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.atmosalert.navigation.AppNavGraph
import com.example.atmosalert.ui.theme.AtmosAlertTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AtmosAlertTheme {
                AppNavGraph()
            }
        }
    }
}
