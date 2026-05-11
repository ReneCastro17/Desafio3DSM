package com.example.desafio3.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.desafio3.data.local.ApplicationDao
import com.example.desafio3.models.JobApplication
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class ApplicationViewModel(private val applicationDao: ApplicationDao) : ViewModel() {

    // --- Funciones para el Candidato ---
    fun applyToJob(candidatoId: String, ofertaId: String, onResult: (String) -> Unit) {
        if (candidatoId.isBlank()) return

        viewModelScope.launch {
            // Verificar si ya existe
            val cantidad = applicationDao.checkApplicationExists(candidatoId, ofertaId)

            if (cantidad == 0) {
                // Guardar si no existe
                val nuevaAplicacion = JobApplication(candidatoId = candidatoId, ofertaId = ofertaId)
                applicationDao.insertApplication(nuevaAplicacion)
                onResult("Aplicación enviada con éxito")
            } else {
                // 3. avisar si ya existe
                onResult("Ya has aplicado a esta oferta")
            }
        }
    }
    // Exponemos la lista conectada directamente al disco duro
    fun getCandidateApplications(candidatoId: String): Flow<List<JobApplication>> {
        return applicationDao.getApplicationsByCandidateFlow(candidatoId)
    }

    // --- Funciones para el Entrevistador ---
    fun getAllApplications(): Flow<List<JobApplication>> {
        return applicationDao.getAllApplicationsFlow()
    }

    fun updateApplicationStatus(application: JobApplication, newStatus: String) {
        viewModelScope.launch {
            val updatedApp = application.copy(resultado = newStatus)
            applicationDao.insertApplication(updatedApp)
        }
    }
}