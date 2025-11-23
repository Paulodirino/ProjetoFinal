package com.example.projetofinal.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.projetofinal.data.Maintenance
import com.example.projetofinal.data.MaintenanceType
import com.example.projetofinal.viewmodel.VehicleViewModel
import java.util.Date
import java.util.UUID

private fun formatNumber(value: Float): String {
    return if (value == value.toInt().toFloat()) {
        value.toInt().toString()
    } else {
        value.toString()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMaintenanceScreen(
    vehicleViewModel: VehicleViewModel,
    vehicleId: String,
    onMaintenanceAdded: () -> Unit
) {
    val vehicle by vehicleViewModel.getVehicle(vehicleId).collectAsState(initial = null)
    val maintenanceTypes = MaintenanceType.values()

    var description by remember { mutableStateOf("") }
    var selectedMaintenanceType by remember { mutableStateOf<MaintenanceType?>(null) }
    var isExpanded by remember { mutableStateOf(false) }

    var currentKm by remember { mutableStateOf("") }
    var currentHours by remember { mutableStateOf("") }

    LaunchedEffect(vehicle) {
        vehicle?.let {
            currentKm = formatNumber(it.currentKm)
            currentHours = formatNumber(it.currentHours)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Adicionar Manutenção") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            ExposedDropdownMenuBox(
                expanded = isExpanded,
                onExpandedChange = { isExpanded = it }
            ) {
                TextField(
                    value = selectedMaintenanceType?.displayName ?: "Selecione um Tipo",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo de Manutenção") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = isExpanded,
                    onDismissRequest = { isExpanded = false }
                ) {
                    maintenanceTypes.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type.displayName) },
                            onClick = {
                                selectedMaintenanceType = type
                                isExpanded = false
                            }
                        )
                    }
                }
            }

            TextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descrição") },
                modifier = Modifier.fillMaxWidth()
            )

            TextField(
                value = currentKm,
                onValueChange = { currentKm = it },
                label = { Text("KM no Momento do Serviço") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            TextField(
                value = currentHours,
                onValueChange = { currentHours = it },
                label = { Text("Horas de Uso no Momento do Serviço") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val kmAtMaint = currentKm.toFloatOrNull() ?: vehicle?.currentKm ?: 0f
                    val hoursAtMaint = currentHours.toFloatOrNull() ?: vehicle?.currentHours ?: 0f

                    selectedMaintenanceType?.let { type ->
                        // CORREÇÃO DEFINITIVA E COMPLETA
                        val newMaintenance = Maintenance(
                            id = UUID.randomUUID().toString(),
                            vehicleId = vehicleId,
                            date = Date().time,
                            type = type, // <-- PARÂMETRO FALTANTE ADICIONADO AQUI
                            description = description, // Descrição corrigida
                            kmAtMaintenance = kmAtMaint,
                            hoursAtMaintenance = hoursAtMaint
                        )
                        vehicleViewModel.insertMaintenance(newMaintenance)

                        vehicle?.let {
                            val updatedVehicle = it.copy(
                                currentKm = kmAtMaint,
                                currentHours = hoursAtMaint
                            )
                            vehicleViewModel.updateVehicle(updatedVehicle)
                        }
                    }

                    onMaintenanceAdded()
                },
                enabled = selectedMaintenanceType != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Salvar")
            }
        }
    }
}
