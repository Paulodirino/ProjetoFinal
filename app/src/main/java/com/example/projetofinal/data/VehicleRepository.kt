package com.example.projetofinal.data

import kotlinx.coroutines.flow.Flow

class VehicleRepository(private val vehicleDao: VehicleDao, private val maintenanceDao: MaintenanceDao) {

    // Vehicle methods
    val allVehicles: Flow<List<Vehicle>> = vehicleDao.getAllVehicles()
    fun getVehicle(id: String): Flow<Vehicle?> = vehicleDao.getVehicle(id)
    suspend fun insertVehicle(vehicle: Vehicle) = vehicleDao.insertVehicle(vehicle)
    suspend fun updateVehicle(vehicle: Vehicle) = vehicleDao.updateVehicle(vehicle)
    suspend fun deleteVehicle(vehicle: Vehicle) = vehicleDao.deleteVehicle(vehicle)

    // Maintenance methods
    val allMaintenances: Flow<List<Maintenance>> = maintenanceDao.getAllMaintenances() // NOVO MÉTODO
    fun getMaintenance(maintenanceId: String): Flow<Maintenance?> = maintenanceDao.getMaintenance(maintenanceId)
    fun getMaintenancesForVehicle(vehicleId: String): Flow<List<Maintenance>> = maintenanceDao.getMaintenancesForVehicle(vehicleId)
    suspend fun insertMaintenance(maintenance: Maintenance) = maintenanceDao.insertMaintenance(maintenance)
    suspend fun updateMaintenance(maintenance: Maintenance) = maintenanceDao.updateMaintenance(maintenance)
    suspend fun deleteMaintenance(maintenance: Maintenance) = maintenanceDao.deleteMaintenance(maintenance)
}
