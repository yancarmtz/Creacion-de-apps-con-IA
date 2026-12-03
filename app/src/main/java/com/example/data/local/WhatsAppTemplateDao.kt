package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.WhatsAppTemplateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WhatsAppTemplateDao {
    @Query("SELECT * FROM whatsapp_templates ORDER BY isDefault DESC, updatedAt DESC")
    fun observeAllTemplates(): Flow<List<WhatsAppTemplateEntity>>

    @Query("SELECT COUNT(*) FROM whatsapp_templates")
    suspend fun countTemplates(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplate(template: WhatsAppTemplateEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplates(templates: List<WhatsAppTemplateEntity>)

    @Update
    suspend fun updateTemplate(template: WhatsAppTemplateEntity)

    @Delete
    suspend fun deleteTemplate(template: WhatsAppTemplateEntity)

    @Query("DELETE FROM whatsapp_templates WHERE id = :id")
    suspend fun deleteTemplateById(id: Long)
}
