package com.example.data.repository

import com.example.data.local.ProspectDao
import com.example.data.local.WhatsAppTemplateDao
import com.example.data.model.ProspectEntity
import com.example.data.model.ProspectStatus
import com.example.data.model.WhatsAppTemplateEntity
import kotlinx.coroutines.flow.Flow

class CrmRepository(
    private val prospectDao: ProspectDao,
    private val templateDao: WhatsAppTemplateDao
) {
    val allProspects: Flow<List<ProspectEntity>> = prospectDao.observeAllProspects()
    val allTemplates: Flow<List<WhatsAppTemplateEntity>> = templateDao.observeAllTemplates()

    fun observeProspect(id: Long): Flow<ProspectEntity?> = prospectDao.observeProspectById(id)

    suspend fun getProspectById(id: Long): ProspectEntity? = prospectDao.getProspectById(id)

    suspend fun getAllProspectsSnapshot(): List<ProspectEntity> = prospectDao.getAllProspectsSnapshot()

    suspend fun getProspectsWithAppointments(): List<ProspectEntity> =
        prospectDao.getProspectsWithAppointments()

    suspend fun saveProspect(prospect: ProspectEntity): Long {
        val now = System.currentTimeMillis()
        val toSave = if (prospect.id == 0L) {
            prospect.copy(createdAt = now, updatedAt = now)
        } else {
            prospect.copy(updatedAt = now)
        }
        return prospectDao.insertProspect(toSave)
    }

    suspend fun updateStatus(prospect: ProspectEntity, newStatus: ProspectStatus) {
        prospectDao.updateProspect(
            prospect.copy(
                status = newStatus,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteProspect(prospect: ProspectEntity) {
        prospectDao.deleteProspect(prospect)
    }

    suspend fun importProspects(prospects: List<ProspectEntity>): Int {
        if (prospects.isEmpty()) return 0
        val existing = prospectDao.getAllProspectsSnapshot()
        val existingByPhoneAndName = existing.associateBy {
            "${it.countryCode}${it.phoneNumber.filter(Char::isDigit)}|${it.fullName.trim().lowercase()}"
        }
        var importedCount = 0
        val toInsert = mutableListOf<ProspectEntity>()
        for (item in prospects) {
            val key = "${item.countryCode}${item.phoneNumber.filter(Char::isDigit)}|${item.fullName.trim().lowercase()}"
            val matched = existingByPhoneAndName[key]
            val normalized = if (matched != null) {
                item.copy(id = matched.id, createdAt = matched.createdAt, updatedAt = System.currentTimeMillis())
            } else {
                item.copy(id = 0L, updatedAt = System.currentTimeMillis())
            }
            toInsert.add(normalized)
            importedCount++
        }
        prospectDao.insertProspects(toInsert)
        return importedCount
    }

    suspend fun saveTemplate(template: WhatsAppTemplateEntity): Long {
        return templateDao.insertTemplate(
            template.copy(updatedAt = System.currentTimeMillis())
        )
    }

    suspend fun deleteTemplate(template: WhatsAppTemplateEntity) {
        templateDao.deleteTemplate(template)
    }

    suspend fun ensureDefaultTemplates() {
        if (templateDao.countTemplates() == 0) {
            val now = System.currentTimeMillis()
            val defaults = listOf(
                WhatsAppTemplateEntity(
                    title = "Bienvenida y primer contacto",
                    category = "Primer contacto",
                    messageBody = "¡Hola [NOMBRE]! Mucho gusto, te saluda tu asesor de Hogar es Vivir. Recibí tu solicitud de información sobre [FRACCIONAMIENTO]. ¿Te gustaría agendar una visita para conocer las casas muestra o revisar cuánto alcanza tu crédito [TIPO_CREDITO]?",
                    isDefault = true,
                    updatedAt = now
                ),
                WhatsAppTemplateEntity(
                    title = "Recordatorio de cita",
                    category = "Citas",
                    messageBody = "¡Hola [NOMBRE]! Te recuerdo con mucho gusto nuestra cita el día [FECHA_CITA] a las [HORA_CITA] para [MOTIVO] en [FRACCIONAMIENTO]. ¿Confirmamos tu asistencia?",
                    isDefault = true,
                    updatedAt = now - 1000
                ),
                WhatsAppTemplateEntity(
                    title = "Envío de ubicación",
                    category = "Ubicación",
                    messageBody = "¡Hola [NOMBRE]! Te comparto los detalles para llegar a [FRACCIONAMIENTO] el día [FECHA_CITA] a las [HORA_CITA]. Avísame cuando vayas en camino para recibirte personalmente en caseta.",
                    isDefault = true,
                    updatedAt = now - 2000
                ),
                WhatsAppTemplateEntity(
                    title = "Requisitos de crédito",
                    category = "Crédito",
                    messageBody = "Hola [NOMBRE], para avanzar con tu precalificación de crédito [TIPO_CREDITO] y revisar tu mejor opción en [FRACCIONAMIENTO], solo necesitamos:\n1. CURP o NSS\n2. Identificación oficial vigente\n3. Comprobante de domicilio reciente\n\n¿Me los puedes compartir por aquí para revisarlo hoy mismo?",
                    isDefault = true,
                    updatedAt = now - 3000
                )
            )
            templateDao.insertTemplates(defaults)
        }
    }
}
