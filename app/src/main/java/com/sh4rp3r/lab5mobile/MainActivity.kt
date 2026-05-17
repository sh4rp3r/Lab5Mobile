package com.sh4rp3r.lab5mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.sh4rp3r.lab5mobile.ui.screen.FlightSearchRoute
import com.sh4rp3r.lab5mobile.ui.theme.Lab5MobileTheme
import com.sh4rp3r.lab5mobile.ui.viewmodel.FlightSearchViewModel
import com.sh4rp3r.lab5mobile.ui.viewmodel.FlightSearchViewModelFactory

class MainActivity : ComponentActivity() {
    private val viewModel: FlightSearchViewModel by viewModels {
        FlightSearchViewModelFactory((application as FlightSearchApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab5MobileTheme {
                FlightSearchRoute(viewModel = viewModel)
            }
        }
    }
}
