package com.example.projetofinal.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vehicles")
data class Vehicle(
    @PrimaryKey
    val id: String,
    val name: String,
    val licensePlate: String,
    val currentKm: Float,
    val currentHours: Float,
    val oilChangeIntervalKm: Float?,
    val oilChangeIntervalHours: Float?
) {
    /**
     * Determina se a troca de óleo é necessária com base na última troca.
     * @param lastOilChange A última manutenção do tipo "Troca de Óleo".
     * @return True se a troca for necessária, false caso contrário.
     */
    fun isOilChangeNeeded(lastOilChange: Maintenance?): Boolean {
        // Se não há um registro da última troca, não há como saber.
        if (lastOilChange == null) return false

        // Verifica se a troca é necessária por KM
        oilChangeIntervalKm?.let { interval ->
            val kmSinceChange = currentKm - lastOilChange.kmAtMaintenance
            if (kmSinceChange >= interval) {
                return true
            }
        }

        // Verifica se a troca é necessária por Horas
        oilChangeIntervalHours?.let { interval ->
            val hoursSinceChange = currentHours - lastOilChange.hoursAtMaintenance
            if (hoursSinceChange >= interval) {
                return true
            }
        }

        // Se nenhuma das condições foi atendida, a troca não é necessária.
        return false
    }
}
