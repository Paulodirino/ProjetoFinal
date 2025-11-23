package com.example.projetofinal.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromMaintenanceType(value: MaintenanceType?): String? {
        return value?.name
    }

    @TypeConverter
    fun toMaintenanceType(value: String?): MaintenanceType? {
        return value?.let { MaintenanceType.valueOf(it) }
    }
}
