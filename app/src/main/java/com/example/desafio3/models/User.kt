package com.example.desafio3.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: String, // Usaremos el UID de Firebase
    val nombre: String,
    val apellido: String,
    val correo: String,
    val rol: String, // "CANDIDATO" o "ENTREVISTADOR"
    val aniosExperiencia: Int = 0,
    val tituloAcademico: String = ""
)