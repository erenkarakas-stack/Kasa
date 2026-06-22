package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.ui.KasaViewModel
import com.example.ui.KasaViewModelFactory
import com.example.ui.screens.MainDashboard
import com.example.ui.screens.SecurityGate
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val viewModel: KasaViewModel by viewModels {
        KasaViewModelFactory(
            application = this.application,
            repository = (this.application as KasaApplication).repository
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val isUnlocked by viewModel.isUnlocked.collectAsState()

                    if (isUnlocked) {
                        MainDashboard(viewModel = viewModel)
                    } else {
                        SecurityGate(viewModel = viewModel)
                    }
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        // Lock the safe as soon as the app goes to background for ultimate security!
        viewModel.lockApp()
    }
}
