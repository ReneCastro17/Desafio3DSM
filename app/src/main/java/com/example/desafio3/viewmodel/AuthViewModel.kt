package com.example.desafio3.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.desafio3.models.User
import com.example.desafio3.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    // Manejo de estados de la UI (Cargando, Éxito, Error)
    sealed class AuthState {
        object Idle : AuthState()
        object Loading : AuthState()
        data class Success(val user: User?) : AuthState()
        data class Error(val message: String) : AuthState()
    }

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    fun register(
        email: String,
        pass: String,
        nombre: String,
        apellido: String,
        rol: String,
        aniosExperiencia: Int,
        tituloAcademico: String
    ) {
        if (email.isBlank() || pass.length < 6) {
            _authState.value = AuthState.Error("Datos inválidos. La contraseña debe tener al menos 6 caracteres.")
            return
        }

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val result = repository.registerUser(email, pass, nombre, apellido, rol, aniosExperiencia, tituloAcademico)
            if (result.isSuccess) {
                _authState.value = AuthState.Success(result.getOrNull())
            } else {
                _authState.value = AuthState.Error(result.exceptionOrNull()?.message ?: "Error desconocido")
            }
        }
    }

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _authState.value = AuthState.Error("Por favor, llena todos los campos.")
            return
        }

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val result = repository.loginUser(email, pass)
            if (result.isSuccess) {
                _authState.value = AuthState.Success(result.getOrNull())
            } else {
                _authState.value = AuthState.Error("Credenciales incorrectas")
            }
        }
    }
    fun logout() {
        repository.logout() // Cierra la sesión en Firebase
        _authState.value = AuthState.Idle // Resetea el estado de la pantalla
    }
}
