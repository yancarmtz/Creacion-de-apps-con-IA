package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ProspectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProspectDao {
    @Query("SELECT * FROM prospects ORDER BY updatedAt DESC")
    fun observeAllProspects(): Flow<List<ProspectEntity>>

    @Query("SELECT * FROM prospects WHERE id = :id")
    fun observeProspectById(id: Long): Flow<ProspectEntity?>

    @Query("SELECT * FROM prospects WHERE id = :id")
    suspend fun getProspectById(id: Long): ProspectEntity?

    @Query("SELECT * FROM prospects ORDER BY updatedAt DESC")
    suspend fun getAllProspectsSnapshot(): List<ProspectEntity>

    @Query("SELECT * FROM prospects WHERE appointmentDate IS NOT NULL AND appointmentDate != '' AND appointmentTime IS NOT NULL AND appointmentTime != ''")
    suspend fun getProspectsWithAppointments(): List<ProspectEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProspect(prospect: ProspectEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProspects(prospects: List<ProspectEntity>): List<Long>

    @Update
    suspend fun updateProspect(prospect: ProspectEntity)

    @Delete
    suspend fun deleteProspect(prospect: ProspectEntity)

    @Query("DELETE FROM prospects WHERE id = :id")
    suspend fun deleteProspectById(id: Long)
}
