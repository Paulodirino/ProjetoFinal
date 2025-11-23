package com.example.projetofinal

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.projetofinal.ui.VehicleListScreen
import com.example.projetofinal.viewmodel.VehicleViewModel

@Composable
fun AppNavigation(vehicleViewModel: VehicleViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "vehicleList") {
        composable("vehicleList") {
            VehicleListScreen(
                vehicleViewModel = vehicleViewModel,
                onAddVehicle = { /* TODO */ },
                onVehicleClick = { /* TODO */ }
            )
        }
        // A rota para "maintenanceTypes" foi removida pois a tela se tornou obsoleta.
        
        // Adicionar outras rotas (detalhes do veículo, etc.) aqui
    }
}
