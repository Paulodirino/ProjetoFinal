package com.example.projetofinal.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projetofinal.data.Maintenance
import com.example.projetofinal.data.MaintenanceType
import com.example.projetofinal.data.Vehicle
import com.example.projetofinal.data.VehicleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Nova classe de dados para encapsular o veículo e seu status
data class VehicleWithStatus(
    val vehicle: Vehicle,
    val needsOilChange: Boolean
)

class VehicleViewModel(private val repository: VehicleRepository) : ViewModel() {

    private val TAG = "VehicleViewModel"

    // Combina os fluxos de veículos e manutenções para criar uma lista com status
    val vehiclesWithStatus: StateFlow<List<VehicleWithStatus>> = 
        repository.allVehicles.combine(repository.allMaintenances) { vehicles, maintenances ->
            Log.d(TAG, "Recalculando o status dos veículos...")
            vehicles.map { vehicle ->
                Log.d(TAG, "--- Verificando status para: ${vehicle.name} ---")
                
                // Encontra a última troca de óleo para o veículo atual
                val lastOilChange = maintenances
                    .filter { it.vehicleId == vehicle.id && it.type == MaintenanceType.OLEO_MOTOR }
                    .maxByOrNull { it.date }

                if (lastOilChange == null) {
                    Log.w(TAG, "Nenhuma manutenção 'Troca de Óleo do Motor' encontrada para este veículo.")
                } else {
                    Log.i(TAG, "Última troca de óleo encontrada em: KM=${lastOilChange.kmAtMaintenance}, Horas=${lastOilChange.hoursAtMaintenance}")
                }
                
                Log.d(TAG, "Detalhes do veículo: KM Atual=${vehicle.currentKm}, Horas Atuais=${vehicle.currentHours}")
                Log.d(TAG, "Intervalos de troca: KM=${vehicle.oilChangeIntervalKm}, Horas=${vehicle.oilChangeIntervalHours}")

                val needsChange = vehicle.isOilChangeNeeded(lastOilChange)
                Log.i(TAG, "Resultado da verificação 'isOilChangeNeeded': $needsChange")
                
                VehicleWithStatus(
                    vehicle = vehicle,
                    needsOilChange = needsChange
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun getVehicle(id: String): Flow<Vehicle?> {
        return repository.getVehicle(id)
    }

    fun insertVehicle(vehicle: Vehicle) {
        viewModelScope.launch { repository.insertVehicle(vehicle) }
    }

    fun updateVehicle(vehicle: Vehicle) {
        viewModelScope.launch { repository.updateVehicle(vehicle) }
    }

    fun deleteVehicle(vehicle: Vehicle) {
        viewModelScope.launch { repository.deleteVehicle(vehicle) }
    }

    // Maintenance methods
    fun getMaintenance(maintenanceId: String): Flow<Maintenance?> {
        return repository.getMaintenance(maintenanceId)
    }

    fun getMaintenancesForVehicle(vehicleId: String): Flow<List<Maintenance>> {
        return repository.getMaintenancesForVehicle(vehicleId)
    }

    fun insertMaintenance(maintenance: Maintenance) {
        viewModelScope.launch { repository.insertMaintenance(maintenance) }
    }

    fun updateMaintenance(maintenance: Maintenance) {
        viewModelScope.launch { repository.updateMaintenance(maintenance) }
    }

    fun deleteMaintenance(maintenance: Maintenance) {
        viewModelScope.launch { repository.deleteMaintenance(maintenance) }
    }
}
