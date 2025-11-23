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
// CORREÇÃO: Importando do pacote 'data'
import com.example.projetofinal.data.Vehicle
import com.example.projetofinal.viewmodel.VehicleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditVehicleScreen(
    vehicleViewModel: VehicleViewModel,
    vehicleId: String,
    onVehicleUpdated: () -> Unit
) {
    val vehicle by vehicleViewModel.getVehicle(vehicleId).collectAsState(initial = null)

    var name by remember { mutableStateOf("") }
    var licensePlate by remember { mutableStateOf("") }
    var currentKm by remember { mutableStateOf("") }
    var currentHours by remember { mutableStateOf("") }
    var oilChangeIntervalKm by remember { mutableStateOf("") }
    var oilChangeIntervalHours by remember { mutableStateOf("") }

    LaunchedEffect(vehicle) {
        vehicle?.let {
            name = it.name
            licensePlate = it.licensePlate
            currentKm = it.currentKm.toString()
            currentHours = it.currentHours.toString()
            oilChangeIntervalKm = it.oilChangeIntervalKm?.toString() ?: ""
            oilChangeIntervalHours = it.oilChangeIntervalHours?.toString() ?: ""
        }
    }

    val isLicensePlateValid = licensePlate.isEmpty() || licensePlate.length == 7

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Editar Veículo") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nome do Veículo") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            TextField(
                value = licensePlate,
                onValueChange = { if (it.length <= 7) licensePlate = it.uppercase() },
                label = { Text("Placa (Opcional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = !isLicensePlateValid,
                supportingText = {
                    if (!isLicensePlateValid) {
                        Text("A placa deve ter 7 caracteres.")
                    }
                }
            )

            TextField(
                value = currentKm,
                onValueChange = { currentKm = it },
                label = { Text("Quilometragem Atual") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            TextField(
                value = currentHours,
                onValueChange = { currentHours = it },
                label = { Text("Horas de Uso Atuais") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            TextField(
                value = oilChangeIntervalKm,
                onValueChange = { oilChangeIntervalKm = it },
                label = { Text("Intervalo de Troca de Óleo (KM)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            TextField(
                value = oilChangeIntervalHours,
                onValueChange = { oilChangeIntervalHours = it },
                label = { Text("Intervalo de Troca de Óleo (Horas)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    vehicle?.let {
                        val updatedVehicle = it.copy(
                            name = name,
                            licensePlate = licensePlate,
                            currentKm = currentKm.toFloatOrNull() ?: it.currentKm,
                            currentHours = currentHours.toFloatOrNull() ?: it.currentHours,
                            oilChangeIntervalKm = oilChangeIntervalKm.toFloatOrNull(),
                            oilChangeIntervalHours = oilChangeIntervalHours.toFloatOrNull()
                        )
                        vehicleViewModel.updateVehicle(updatedVehicle)
                        onVehicleUpdated()
                    }
                },
                enabled = name.isNotBlank() && isLicensePlateValid,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Salvar Alterações")
            }
        }
    }
}
