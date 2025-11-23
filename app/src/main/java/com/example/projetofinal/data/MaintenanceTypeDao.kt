package com.example.projetofinal.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.projetofinal.model.MaintenanceType
import kotlinx.coroutines.flow.Flow

@Dao
interface MaintenanceTypeDao {
    @Query("SELECT * FROM maintenance_types ORDER BY name ASC")
    fun getAll(): Flow<List<MaintenanceType>>

    @Insert
    suspend fun insert(maintenanceType: MaintenanceType)

    @Update
    suspend fun update(maintenanceType: MaintenanceType)

    @Delete
    suspend fun delete(maintenanceType: MaintenanceType)
}
