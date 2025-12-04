package com.example.projetofinal.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.projetofinal.viewmodel.VehicleViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleDetailScreen(
    vehicleViewModel: VehicleViewModel,
    vehicleId: String,
    onAddMaintenance: (String) -> Unit,
    onEditMaintenance: (String) -> Unit,
    onEditVehicle: () -> Unit,
    onDeleteVehicle: () -> Unit,
    onExport: () -> Unit
) {
    // CORREÇÃO: Usando a nova função para obter o veículo com seu status
    val vehicleWithStatus by vehicleViewModel.getVehicleWithStatus(vehicleId).collectAsState(initial = null)
    val maintenances by vehicleViewModel.getMaintenancesForVehicle(vehicleId).collectAsState(initial = emptyList())

    var showMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val vehicle = vehicleWithStatus?.vehicle

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(vehicle?.name ?: "Detalhes do Veículo") },
                actions = {
                    IconButton(onClick = { showMenu = !showMenu }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Mais opções")
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Editar Veículo") },
                            onClick = { showMenu = false; onEditVehicle() },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Exportar CSV") },
                            onClick = { showMenu = false; onExport() },
                            leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) }
                        )
                        Divider()
                        DropdownMenuItem(
                            text = { Text("Deletar Veículo") },
                            onClick = { showMenu = false; showDeleteDialog = true },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) }
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onAddMaintenance(vehicleId) }) {
                Icon(Icons.Filled.Add, contentDescription = "Adicionar Manutenção")
            }
        }
    ) { innerPadding ->
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Confirmar Exclusão") },
                text = { Text("Tem certeza de que deseja deletar este veículo? Todas as suas manutenções também serão apagadas. Esta ação não pode ser desfeita.") },
                confirmButton = {
                    Button(
                        onClick = { showDeleteDialog = false; onDeleteVehicle() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) { Text("Deletar") }
                },
                dismissButton = {
                    Button(onClick = { showDeleteDialog = false }) { Text("Cancelar") }
                }
            )
        }

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            vehicle?.let {
                Text("Placa: ${it.licensePlate}", style = MaterialTheme.typography.bodyLarge)
                Text("KM Atual: ${it.currentKm}", style = MaterialTheme.typography.bodyLarge)
                Text("Horas de Uso: ${it.currentHours}", style = MaterialTheme.typography.bodyLarge)
                
                // --- CARD DE ALERTA ADICIONADO ---
                if (vehicleWithStatus?.needsOilChange == true) {
                    Card(
                        modifier = Modifier.padding(vertical = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = "Alerta", tint = MaterialTheme.colorScheme.onErrorContainer)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Manutenção de óleo vencida!",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(16.dp))
                }
                
                Divider(modifier = Modifier.padding(bottom = 16.dp))
            }

            Text("Histórico de Manutenção", style = MaterialTheme.typography.titleMedium)

            LazyColumn {
                items(maintenances) { maintenance ->
                    Card(
                        modifier = Modifier
                            .padding(vertical = 8.dp)
                            .fillMaxWidth()
                            .clickable { onEditMaintenance(maintenance.id) },
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "Data: ${formatDate(maintenance.date)}", style = MaterialTheme.typography.bodyLarge)
                            Text(text = "Tipo: ${maintenance.type.displayName}", style = MaterialTheme.typography.bodyLarge)
                            Text(text = "Descrição: ${maintenance.description}", style = MaterialTheme.typography.bodyLarge)
                            Text(text = "KM: ${maintenance.kmAtMaintenance}", style = MaterialTheme.typography.bodyLarge)
                            Text(text = "Horas: ${maintenance.hoursAtMaintenance}", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
    }
}
