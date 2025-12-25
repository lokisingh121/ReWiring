package com.example.rewiring

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rewiring.screens.dashboard.DashboardScreen
import com.example.rewiring.ui.theme.ReWiringTheme
import com.example.rewiring.viewmodel.DashboardViewmodel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

            //here the actual instance of viewmodel is created
            val viewModel: DashboardViewmodel = viewModel()
            DashboardScreen(viewModel)

        }
    }
}

