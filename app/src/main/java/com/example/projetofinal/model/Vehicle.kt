package com.example.projetofinal.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "vehicles")
data class Vehicle(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val licensePlate: String,
    val currentKm: Float,
    val currentHours: Float,
    val oilChangeIntervalKm: Float?,
    val oilChangeIntervalHours: Float?
)
