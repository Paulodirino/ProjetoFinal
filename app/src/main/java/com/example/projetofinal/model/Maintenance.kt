package com.example.projetofinal.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "maintenances")
data class Maintenance(
    @PrimaryKey
    val id: String,
    val vehicleId: String,
    val date: Date,
    val type: String, // Alterado de MaintenanceType para String
    val description: String,
    val kmAtMaintenance: Float,
    val hoursAtMaintenance: Float
)
