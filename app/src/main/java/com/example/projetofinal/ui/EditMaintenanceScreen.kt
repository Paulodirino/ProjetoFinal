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
import com.example.projetofinal.data.MaintenanceType
import com.example.projetofinal.viewmodel.VehicleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditMaintenanceScreen(
    vehicleViewModel: VehicleViewModel,
    maintenanceId: String,
    onMaintenanceUpdated: () -> Unit
) {
    val maintenance by vehicleViewModel.getMaintenance(maintenanceId).collectAsState(initial = null)
    val maintenanceTypes = MaintenanceType.values()

    var description by remember { mutableStateOf("") }
    var selectedMaintenanceType by remember { mutableStateOf<MaintenanceType?>(null) }
    var isExpanded by remember { mutableStateOf(false) }
    var kmAtMaintenance by remember { mutableStateOf("") }
    var hoursAtMaintenance by remember { mutableStateOf("") }

    LaunchedEffect(maintenance) {
        maintenance?.let {
            description = it.description
            kmAtMaintenance = it.kmAtMaintenance.toString()
            hoursAtMaintenance = it.hoursAtMaintenance.toString()
            // CORREÇÃO: a comparação agora é direta com o enum
            selectedMaintenanceType = it.type
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Editar Manutenção") })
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
                    // CORREÇÃO: Usando o campo 'displayName' para exibição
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
                            // CORREÇÃO: Usando o campo 'displayName' para exibição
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
                value = kmAtMaintenance,
                onValueChange = { kmAtMaintenance = it },
                label = { Text("KM no Momento do Serviço") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            TextField(
                value = hoursAtMaintenance,
                onValueChange = { hoursAtMaintenance = it },
                label = { Text("Horas de Uso no Momento do Serviço") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    maintenance?.let { currentMaintenance ->
                        selectedMaintenanceType?.let { type ->
                            val updatedMaintenance = currentMaintenance.copy(
                                // CORREÇÃO: o tipo agora é o próprio enum
                                type = type,
                                description = description,
                                kmAtMaintenance = kmAtMaintenance.toFloatOrNull() ?: currentMaintenance.kmAtMaintenance,
                                hoursAtMaintenance = hoursAtMaintenance.toFloatOrNull() ?: currentMaintenance.hoursAtMaintenance
                            )
                            vehicleViewModel.updateMaintenance(updatedMaintenance)
                            onMaintenanceUpdated()
                        }
                    }
                },
                enabled = selectedMaintenanceType != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Salvar Alterações")
            }
        }
    }
}
