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

data class VehicleWithStatus(
    val vehicle: Vehicle,
    val needsOilChange: Boolean
)

class VehicleViewModel(private val repository: VehicleRepository) : ViewModel() {

    private val TAG = "VehicleViewModel"

    val vehiclesWithStatus: StateFlow<List<VehicleWithStatus>> = 
        repository.allVehicles.combine(repository.allMaintenances) { vehicles, maintenances ->
            vehicles.map { vehicle ->
                val lastOilChange = maintenances
                    .filter { it.vehicleId == vehicle.id && it.type == MaintenanceType.OLEO_MOTOR }
                    .maxByOrNull { it.date }
                
                val needsChange = vehicle.isOilChangeNeeded(lastOilChange)
                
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

    // FUNÇÃO ANTIGA (ainda usada para edições)
    fun getVehicle(id: String): Flow<Vehicle?> {
        return repository.getVehicle(id)
    }

    // NOVA FUNÇÃO: Retorna um único veículo com seu status de manutenção
    fun getVehicleWithStatus(id: String): Flow<VehicleWithStatus?> {
        return repository.getVehicle(id).combine(repository.allMaintenances) { vehicle, maintenances ->
            vehicle?.let { v ->
                val lastOilChange = maintenances
                    .filter { it.vehicleId == v.id && it.type == MaintenanceType.OLEO_MOTOR }
                    .maxByOrNull { it.date }
                
                val needsChange = v.isOilChangeNeeded(lastOilChange)
                
                VehicleWithStatus(
                    vehicle = v,
                    needsOilChange = needsChange
                )
            }
        }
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

    // Métodos de Manutenção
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
