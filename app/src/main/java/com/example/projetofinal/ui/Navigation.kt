package com.example.projetofinal.ui

import android.content.Intent
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.projetofinal.util.CredentialsManager
import com.example.projetofinal.util.CsvExporter
import com.example.projetofinal.viewmodel.VehicleViewModel
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

@Composable
fun AppNavigation(vehicleViewModel: VehicleViewModel) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val TAG = "AppNavigation"

    val credentialsManager = remember { CredentialsManager(context) }

    NavHost(navController = navController, startDestination = "login") {

        composable("login") {
            LoginScreen(
                // CORREÇÃO DEFINITIVA: Recebe os 3 parâmetros da LoginScreen
                onLoginClicked = { email, password, save ->
                    // 1. Salva as credenciais usando o gerenciador
                    credentialsManager.saveCredentials(email, password, save)

                    // 2. Navega para a lista de veículos
                    navController.navigate("vehicleList") {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                },
                onSignUpClicked = { navController.navigate("signUp") }
            )
        }

        composable("signUp") {
            SignUpScreen(
                onSignUpClicked = { navController.popBackStack() }
            )
        }

        composable("vehicleList") {
            VehicleListScreen(
                vehicleViewModel = vehicleViewModel,
                onAddVehicle = { navController.navigate("addVehicle") },
                onVehicleClick = { vehicleId -> navController.navigate("vehicleDetail/$vehicleId") }
            )
        }
        
        composable("addVehicle") {
            AddVehicleScreen(
                vehicleViewModel = vehicleViewModel,
                onVehicleAdded = { navController.popBackStack() }
            )
        }
        
        composable(
            route = "vehicleDetail/{vehicleId}",
            arguments = listOf(navArgument("vehicleId") { type = NavType.StringType })
        ) { backStackEntry ->
            val vehicleId = backStackEntry.arguments?.getString("vehicleId")
            if (!vehicleId.isNullOrBlank()) {
                VehicleDetailScreen(
                    vehicleViewModel = vehicleViewModel,
                    vehicleId = vehicleId,
                    onAddMaintenance = { navController.navigate("addMaintenance/$vehicleId") },
                    onEditMaintenance = { maintenanceId -> navController.navigate("editMaintenance/$maintenanceId") },
                    onEditVehicle = { navController.navigate("editVehicle/$vehicleId") },
                    onDeleteVehicle = { deleteVehicle(scope, vehicleViewModel, vehicleId, navController) },
                    onExport = { exportData(scope, context, vehicleViewModel, vehicleId) }
                )
            } else {
                Log.e(TAG, "Erro Crítico: vehicleId recebido é nulo ou inválido ($vehicleId).")
            }
        }
        
        composable(
            route = "addMaintenance/{vehicleId}",
            arguments = listOf(navArgument("vehicleId") { type = NavType.StringType })
        ) { backStackEntry ->
            val vehicleId = backStackEntry.arguments?.getString("vehicleId")
            if (!vehicleId.isNullOrBlank()) {
                AddMaintenanceScreen(
                    vehicleViewModel = vehicleViewModel,
                    vehicleId = vehicleId,
                    onMaintenanceAdded = { navController.popBackStack() }
                )
            } else {
                Log.e(TAG, "Erro Crítico: vehicleId nulo em addMaintenance.")
            }
        }
        
        composable(
            route = "editVehicle/{vehicleId}",
            arguments = listOf(navArgument("vehicleId") { type = NavType.StringType })
        ) { backStackEntry ->
            val vehicleId = backStackEntry.arguments?.getString("vehicleId")
            if (!vehicleId.isNullOrBlank()) {
                EditVehicleScreen(
                    vehicleViewModel = vehicleViewModel,
                    vehicleId = vehicleId,
                    onVehicleUpdated = { navController.popBackStack() }
                )
            } else {
                Log.e(TAG, "Erro Crítico: vehicleId nulo em editVehicle.")
            }
        }
        
        composable(
            route = "editMaintenance/{maintenanceId}",
            arguments = listOf(navArgument("maintenanceId") { type = NavType.StringType })
        ) { backStackEntry ->
            val maintenanceId = backStackEntry.arguments?.getString("maintenanceId")
            if (!maintenanceId.isNullOrBlank()) {
                EditMaintenanceScreen(
                    vehicleViewModel = vehicleViewModel,
                    maintenanceId = maintenanceId,
                    onMaintenanceUpdated = { navController.popBackStack() },
                    onMaintenanceDeleted = { navController.popBackStack() }
                )
            } else {
                Log.e(TAG, "Erro Crítico: maintenanceId nulo em editMaintenance.")
            }
        }
    }
}

private fun exportData(scope: kotlinx.coroutines.CoroutineScope, context: android.content.Context, vehicleViewModel: VehicleViewModel, vehicleId: String) {
    scope.launch {
        val vehicle = vehicleViewModel.getVehicle(vehicleId).firstOrNull()
        val maintenances = vehicleViewModel.getMaintenancesForVehicle(vehicleId).firstOrNull()
        if (vehicle != null && !maintenances.isNullOrEmpty()) {
            val file = CsvExporter().exportMaintenances(context, vehicle.name, maintenances)
            val uri = FileProvider.getUriForFile(context, context.packageName + ".provider", file)
            val sendIntent: Intent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_STREAM, uri)
                type = "text/csv"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(sendIntent, "Exportar Manutenções"))
        }
    }
}

private fun deleteVehicle(scope: kotlinx.coroutines.CoroutineScope, vehicleViewModel: VehicleViewModel, vehicleId: String, navController: NavHostController) {
    scope.launch {
        val vehicleToDelete = vehicleViewModel.getVehicle(vehicleId).firstOrNull()
        if (vehicleToDelete != null) {
            vehicleViewModel.deleteVehicle(vehicleToDelete)
            navController.popBackStack()
        }
    }
}
