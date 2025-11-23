package com.example.projetofinal

import android.app.Application
import android.util.Log
import com.example.projetofinal.data.AppDatabase
import com.example.projetofinal.data.VehicleRepository

class VehiclesApplication : Application() {

    private val TAG = "VehiclesApplication"

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate: A classe Application foi criada.")
    }

    val database by lazy { 
        Log.d(TAG, "DATABASE: Tentando obter a instância do AppDatabase...")
        val db = AppDatabase.getDatabase(this)
        Log.i(TAG, "DATABASE: Instância do AppDatabase obtida com sucesso.")
        db
    }
    
    val repository by lazy { 
        Log.d(TAG, "REPOSITORY: Tentando criar a instância do VehicleRepository...")
        val repo = VehicleRepository(database.vehicleDao(), database.maintenanceDao())
        Log.i(TAG, "REPOSITORY: Instância do VehicleRepository criada com sucesso.")
        repo 
    }
}
