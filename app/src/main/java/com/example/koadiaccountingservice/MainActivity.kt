package com.example.koadiaccountingservice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.koadiaccountingservice.navigation.AppNavHost
import com.example.koadiaccountingservice.ui.theme.KoadiAccountingServiceTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KoadiAccountingServiceTheme {
                AppNavHost()
            }
        }
    }
}