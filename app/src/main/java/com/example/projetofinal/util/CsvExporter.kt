package com.example.projetofinal.util

import android.content.Context
// CORREÇÃO: Importando a classe de dados correta
import com.example.projetofinal.data.Maintenance
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CsvExporter {

    fun exportMaintenances(context: Context, vehicleName: String, maintenances: List<Maintenance>): File {
        // Usa um nome de arquivo seguro, substituindo espaços e caracteres inválidos
        val safeVehicleName = vehicleName.replace(Regex("[^a-zA-Z0-9_]"), "_")
        val fileName = "maintenances_${safeVehicleName}.csv"
        val file = File(context.cacheDir, fileName)
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

        FileWriter(file).use { writer ->
            // Cabeçalho do CSV
            writer.append("Data,Tipo,Descrição,KM,Horas\n")

            // Corpo do CSV
            maintenances.forEach { maintenance ->
                val description = maintenance.description.replace("\"", "\"\"") // Escapa aspas
                // CORREÇÃO: Usa maintenance.type.displayName para o tipo
                writer.append("\"${dateFormat.format(Date(maintenance.date))}\",\"${maintenance.type.displayName}\",\"$description\",\"${maintenance.kmAtMaintenance}\",\"${maintenance.hoursAtMaintenance}\"\n")
            }
        }

        return file
    }
}
