package com.example.projetofinal.model

enum class MaintenanceType(val displayName: String) {
    PREVENTIVA("Preventiva"),
    CORRETIVA("Corretiva"),
    PNEUS("Pneus"),
    OLEO("Troca de Óleo"), // <-- AQUI ESTÁ A MÁGICA
    OUTRO("Outro")
}
