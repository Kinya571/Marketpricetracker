package com.kinya.marketpricetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kinya.marketpricetracker.Navigation.AppNavigation
import com.kinya.marketpricetracker.ui.theme.MarketPriceTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MarketPriceTrackerTheme {
                AppNavigation()
            }
        }
    }
}
