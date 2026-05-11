package com.example.desafio3.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "applications")
data class JobApplication(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val candidatoId: String,
    val ofertaId: String,
    val resultado: String = "PENDIENTE", // PENDIENTE, APROBADA, RECHAZADA
    val fechaAplicacion: Long = System.currentTimeMillis(),
    val observaciones: String = ""
)