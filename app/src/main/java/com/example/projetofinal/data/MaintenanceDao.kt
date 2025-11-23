package com.example.projetofinal.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MaintenanceDao {

    @Query("SELECT * FROM maintenances ORDER BY date DESC")
    fun getAllMaintenances(): Flow<List<Maintenance>>

    @Query("SELECT * FROM maintenances WHERE vehicleId = :vehicleId ORDER BY date DESC")
    fun getMaintenancesForVehicle(vehicleId: String): Flow<List<Maintenance>>

    @Query("SELECT * FROM maintenances WHERE id = :maintenanceId")
    fun getMaintenance(maintenanceId: String): Flow<Maintenance?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaintenance(maintenance: Maintenance)

    @Update
    suspend fun updateMaintenance(maintenance: Maintenance)

    @Delete
    suspend fun deleteMaintenance(maintenance: Maintenance)
}
