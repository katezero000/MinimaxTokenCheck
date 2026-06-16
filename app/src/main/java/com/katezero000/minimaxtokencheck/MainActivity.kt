package com.katezero000.minimaxtokencheck

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.katezero000.minimaxtokencheck.ui.TokenMonitorScreen
import com.katezero000.minimaxtokencheck.ui.TokenMonitorViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TokenMonitorScreen(viewModel<TokenMonitorViewModel>())
        }
    }
}
