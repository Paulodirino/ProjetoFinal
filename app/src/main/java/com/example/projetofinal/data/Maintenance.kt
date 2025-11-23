package com.example.projetofinal.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "maintenances",
    foreignKeys = [
        ForeignKey(
            entity = Vehicle::class,
            parentColumns = ["id"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["vehicleId"])]
)
data class Maintenance(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val vehicleId: String,
    val date: Long, // Usaremos Long para armazenar o timestamp da data
    val type: MaintenanceType, // <- CAMPO ADICIONADO
    val description: String,
    val kmAtMaintenance: Float,
    val hoursAtMaintenance: Float
)
