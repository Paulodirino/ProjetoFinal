package com.example.projetofinal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.projetofinal.ui.AppNavigation
import com.example.projetofinal.ui.theme.ProjetoFinalTheme
import com.example.projetofinal.viewmodel.VehicleViewModel
import com.example.projetofinal.viewmodel.VehicleViewModelFactory

class MainActivity : ComponentActivity() {

    private val vehicleViewModel: VehicleViewModel by viewModels {
        VehicleViewModelFactory((application as VehiclesApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ProjetoFinalTheme {
                AppNavigation(vehicleViewModel = vehicleViewModel)
            }
        }
    }
}
