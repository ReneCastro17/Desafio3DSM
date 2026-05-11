package com.example.desafio3.repository

import com.example.desafio3.data.local.UserDao
import com.example.desafio3.models.User
import com.google.firebase.auth.FirebaseAuth

import kotlinx.coroutines.tasks.await

class AuthRepository(private val auth: FirebaseAuth, private val userDao: UserDao) {

    fun isUserLoggedIn(): Boolean = auth.currentUser != null

    suspend fun registerUser(
        email: String,
        pass: String,
        nombre: String,
        apellido: String,
        rol: String,
        aniosExperiencia: Int,
        tituloAcademico: String
    ): Result<User> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email, pass).await()
            val firebaseUser = authResult.user

            if (firebaseUser != null) {
                val newUser = User(
                    id = firebaseUser.uid,
                    nombre = nombre,
                    apellido = apellido,
                    correo = email,
                    rol = rol,
                    aniosExperiencia = aniosExperiencia,
                    tituloAcademico = tituloAcademico
                )
                userDao.insertUser(newUser) // Guardamos el perfil en SQLite
                Result.success(newUser)
            } else {
                Result.failure(Exception("Error al crear usuario en Firebase"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginUser(email: String, pass: String): Result<User?> {
        return try {
            val authResult = auth.signInWithEmailAndPassword(email, pass).await()
            val firebaseUser = authResult.user
            if (firebaseUser != null) {
                // Recuperamos el perfil guardado localmente
                val localUser = userDao.getUserById(firebaseUser.uid)
                Result.success(localUser)
            } else {
                Result.failure(Exception("Usuario no encontrado"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        auth.signOut()
    }
}
