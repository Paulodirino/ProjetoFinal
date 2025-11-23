package com.example.projetofinal.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.projetofinal.data.Vehicle
import com.example.projetofinal.viewmodel.VehicleViewModel
import com.example.projetofinal.viewmodel.VehicleWithStatus

// Helper para formatar números Float, removendo o '.0' de inteiros.
private fun formatNumber(value: Float): String {
    return if (value == value.toInt().toFloat()) {
        value.toInt().toString()
    } else {
        value.toString()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleListScreen(
    vehicleViewModel: VehicleViewModel,
    onAddVehicle: () -> Unit,
    onVehicleClick: (String) -> Unit
) {
    // CORREÇÃO: Observando a nova lista com status
    val vehiclesWithStatus by vehicleViewModel.vehiclesWithStatus.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var vehicleToUpdate by remember { mutableStateOf<Vehicle?>(null) }

    if (showDialog && vehicleToUpdate != null) {
        UpdateVehicleDialog(
            vehicle = vehicleToUpdate!!,
            onDismiss = { showDialog = false },
            onConfirm = { updatedVehicle ->
                vehicleViewModel.updateVehicle(updatedVehicle)
                showDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Frota") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddVehicle) {
                Icon(Icons.Filled.Add, contentDescription = "Adicionar Veículo")
            }
        }
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.padding(innerPadding)) {
            items(vehiclesWithStatus) { vehicleWithStatus ->
                val vehicle = vehicleWithStatus.vehicle
                Card(
                    modifier = Modifier
                        .padding(8.dp)
                        .fillMaxWidth()
                        .clickable { onVehicleClick(vehicle.id) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Nome: ${vehicle.name}", style = MaterialTheme.typography.titleMedium)
                            // ADIÇÃO: Exibe o ícone de aviso se necessário
                            if (vehicleWithStatus.needsOilChange) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Troca de óleo necessária",
                                    tint = Color.Red,
                                    modifier = Modifier.padding(start = 8.dp).size(20.dp)
                                )
                            }
                        }
                        Text(text = "Placa: ${vehicle.licensePlate}", style = MaterialTheme.typography.bodyMedium)
                        Text(text = "KM Atual: ${formatNumber(vehicle.currentKm)}", style = MaterialTheme.typography.bodyMedium)
                        Text(text = "Horas de Uso: ${formatNumber(vehicle.currentHours)}", style = MaterialTheme.typography.bodyMedium)
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(onClick = {
                                vehicleToUpdate = vehicle
                                showDialog = true
                            }) {
                                Text("Atualizar KM/Horas")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UpdateVehicleDialog(
    vehicle: Vehicle,
    onDismiss: () -> Unit,
    onConfirm: (Vehicle) -> Unit
) {
    var km by remember { mutableStateOf(vehicle.currentKm.toString()) }
    var hours by remember { mutableStateOf(vehicle.currentHours.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Atualizar ${vehicle.name}") },
        text = {
            Column {
                TextField(
                    value = km,
                    onValueChange = { km = it },
                    label = { Text("KM Atual") }
                )
                TextField(
                    value = hours,
                    onValueChange = { hours = it },
                    label = { Text("Horas de Uso Atuais") }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val updatedVehicle = vehicle.copy(
                        currentKm = km.toFloatOrNull() ?: vehicle.currentKm,
                        currentHours = hours.toFloatOrNull() ?: vehicle.currentHours
                    )
                    onConfirm(updatedVehicle)
                }
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
