package com.example.desafio3.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.desafio3.models.JobApplication
import kotlinx.coroutines.flow.Flow
@Dao
interface ApplicationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApplication(application: JobApplication)

    @Query("SELECT * FROM applications WHERE candidatoId = :candidatoId")
    fun getApplicationsByCandidateFlow(candidatoId: String): Flow<List<JobApplication>>

    @Query("SELECT * FROM applications")
    fun getAllApplicationsFlow(): Flow<List<JobApplication>>

    @Query("SELECT COUNT(*) FROM applications WHERE candidatoId = :candidatoId AND ofertaId = :ofertaId")
    suspend fun checkApplicationExists(candidatoId: String, ofertaId: String): Int
}