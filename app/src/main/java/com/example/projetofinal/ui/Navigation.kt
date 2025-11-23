package com.example.projetofinal.ui

import android.content.Intent
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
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

    NavHost(navController = navController, startDestination = "vehicleList") {
        composable("vehicleList") {
            Log.d(TAG, "Tela: vehicleList. Exibindo lista de veículos.")
            VehicleListScreen(
                vehicleViewModel = vehicleViewModel,
                onAddVehicle = {
                    Log.d(TAG, "Ação: Clique em 'Adicionar Veículo'. Navegando para 'addVehicle'.")
                    navController.navigate("addVehicle")
                },
                onVehicleClick = { vehicleId ->
                    Log.d(TAG, "Ação: Clique em um veículo. Navegando para 'vehicleDetail/$vehicleId'.")
                    navController.navigate("vehicleDetail/$vehicleId")
                }
            )
        }
        composable("addVehicle") {
            Log.d(TAG, "Tela: addVehicle. Exibindo formulário de cadastro.")
            AddVehicleScreen(
                vehicleViewModel = vehicleViewModel,
                onVehicleAdded = {
                    Log.d(TAG, "Ação: Veículo adicionado com sucesso. Retornando para a lista.")
                    navController.popBackStack()
                }
            )
        }
        composable(
            route = "vehicleDetail/{vehicleId}",
            arguments = listOf(navArgument("vehicleId") { type = NavType.StringType })
        ) { backStackEntry ->
            val vehicleId = backStackEntry.arguments?.getString("vehicleId")
            Log.d(TAG, "Tela: vehicleDetail. Tentando carregar com vehicleId: $vehicleId")

            if (!vehicleId.isNullOrBlank()) {
                Log.i(TAG, "vehicleId '$vehicleId' é válido. Carregando VehicleDetailScreen.")
                VehicleDetailScreen(
                    vehicleViewModel = vehicleViewModel,
                    vehicleId = vehicleId,
                    onAddMaintenance = {
                        Log.d(TAG, "Ação: Clique em 'Adicionar Manutenção'. Navegando para 'addMaintenance/$vehicleId'.")
                        navController.navigate("addMaintenance/$vehicleId")
                    },
                    onExport = {
                        Log.d(TAG, "Ação: Clique em 'Exportar' para o vehicleId: $vehicleId.")
                        scope.launch {
                            val vehicle = vehicleViewModel.getVehicle(vehicleId).firstOrNull()
                            val maintenances = vehicleViewModel.getMaintenancesForVehicle(vehicleId).firstOrNull()

                            if (vehicle != null && !maintenances.isNullOrEmpty()) {
                                Log.i(TAG, "Exportação: Dados encontrados. Veículo: '${vehicle.name}', Manutenções: ${maintenances.size}.")
                                val file = CsvExporter().exportMaintenances(context, vehicle.name, maintenances)
                                val uri = FileProvider.getUriForFile(context, context.packageName + ".provider", file)
                                val sendIntent: Intent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    type = "text/csv"
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                val shareIntent = Intent.createChooser(sendIntent, "Exportar Manutenções")
                                context.startActivity(shareIntent)
                            } else {
                                Log.w(TAG, "Exportação falhou: Veículo (encontrado=${vehicle != null}) ou manutenções (encontradas=${maintenances?.size ?: 0}) não encontrados.")
                            }
                        }
                    },
                    onEditVehicle = {
                        Log.d(TAG, "Ação: Clique em 'Editar Veículo'. Navegando para 'editVehicle/$vehicleId'.")
                        navController.navigate("editVehicle/$vehicleId")
                    },
                    onDeleteVehicle = {
                        Log.w(TAG, "Ação: Clique em 'Deletar Veículo' para o vehicleId: $vehicleId.")
                        scope.launch {
                            val vehicleToDelete = vehicleViewModel.getVehicle(vehicleId).firstOrNull()
                            if (vehicleToDelete != null) {
                                vehicleViewModel.deleteVehicle(vehicleToDelete)
                                Log.i(TAG, "Sucesso: Veículo '${vehicleToDelete.name}' deletado. Retornando.")
                                navController.popBackStack()
                            } else {
                                Log.e(TAG, "Erro ao deletar: Veículo com ID '$vehicleId' não encontrado no banco de dados.")
                            }
                        }
                    },
                    onEditMaintenance = { maintenanceId ->
                        Log.d(TAG, "Ação: Clique em 'Editar Manutenção'. Navegando para 'editMaintenance/$maintenanceId'.")
                        navController.navigate("editMaintenance/$maintenanceId")
                    }
                )
            } else {
                Log.e(TAG, "Erro Crítico: vehicleId recebido é nulo ou inválido ($vehicleId). Não é possível carregar a tela de detalhes.")
            }
        }
        composable(
            route = "addMaintenance/{vehicleId}",
            arguments = listOf(navArgument("vehicleId") { type = NavType.StringType })
        ) { backStackEntry ->
            val vehicleId = backStackEntry.arguments?.getString("vehicleId")
            Log.d(TAG, "Tela: addMaintenance. Tentando carregar com vehicleId: $vehicleId")

            if (!vehicleId.isNullOrBlank()) {
                AddMaintenanceScreen(
                    vehicleViewModel = vehicleViewModel,
                    vehicleId = vehicleId, // Passa o String
                    onMaintenanceAdded = { navController.popBackStack() }
                )
            } else {
                Log.e(TAG, "Erro Crítico: vehicleId recebido é nulo ou inválido ($vehicleId). Não é possível carregar a tela de adicionar manutenção.")
            }
        }
        composable(
            route = "editVehicle/{vehicleId}",
            arguments = listOf(navArgument("vehicleId") { type = NavType.StringType })
        ) { backStackEntry ->
            val vehicleId = backStackEntry.arguments?.getString("vehicleId")
            Log.d(TAG, "Tela: editVehicle. Tentando carregar com vehicleId: $vehicleId")

            if (!vehicleId.isNullOrBlank()) {
                EditVehicleScreen(
                    vehicleViewModel = vehicleViewModel,
                    vehicleId = vehicleId, // Passa o String
                    onVehicleUpdated = { navController.popBackStack() }
                )
            } else {
                Log.e(TAG, "Erro Crítico: vehicleId recebido é nulo ou inválido ($vehicleId). Não é possível carregar a tela de edição de veículo.")
            }
        }
        composable(
            route = "editMaintenance/{maintenanceId}",
            arguments = listOf(navArgument("maintenanceId") { type = NavType.StringType })
        ) { backStackEntry ->
            val maintenanceId = backStackEntry.arguments?.getString("maintenanceId")
            Log.d(TAG, "Tela: editMaintenance. Tentando carregar com maintenanceId: $maintenanceId")

            if (!maintenanceId.isNullOrBlank()) {
                EditMaintenanceScreen(
                    vehicleViewModel = vehicleViewModel,
                    maintenanceId = maintenanceId, // Passa o String
                    onMaintenanceUpdated = { navController.popBackStack() }
                )
            } else {
                Log.e(TAG, "Erro Crítico: maintenanceId recebido é nulo ou inválido ($maintenanceId). Não é possível carregar a tela de edição de manutenção.")
            }
        }
    }
}
