package com.example.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.model.AppointmentMotive
import com.example.data.model.CoBorrowerCreditType
import com.example.data.model.CoBorrowerRelation
import com.example.data.model.CreditSufficiency
import com.example.data.model.CreditType
import com.example.data.model.LeadSource
import com.example.data.model.ProspectEntity
import com.example.data.model.ProspectStatus
import java.io.File
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvBackupManager {

    private val headers = listOf(
        "id",
        "nombre_completo",
        "lada",
        "telefono",
        "fraccionamiento_modelo",
        "origen",
        "tipo_credito",
        "credito_suficiente",
        "presupuesto_mxn",
        "credito_compartido",
        "parentesco_segundo_credito",
        "tipo_segundo_credito",
        "nss_curp",
        "fecha_cita",
        "hora_cita",
        "motivos_visita",
        "estatus",
        "notas",
        "creado_en",
        "actualizado_en"
    )

    fun defaultBackupFileName(): String {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        return "HogarEsVivir_Respaldo_$stamp.csv"
    }

    fun exportToCacheAndGetUri(context: Context, prospects: List<ProspectEntity>): Uri {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, defaultBackupFileName())
        file.outputStream().use { out ->
            writeCsv(out, prospects)
        }
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun exportToUri(context: Context, uri: Uri, prospects: List<ProspectEntity>) {
        context.contentResolver.openOutputStream(uri)?.use { out ->
            writeCsv(out, prospects)
        } ?: error("No se pudo abrir el archivo de destino para guardar el respaldo.")
    }

    fun importFromUri(context: Context, uri: Uri): List<ProspectEntity> {
        val rawText = context.contentResolver.openInputStream(uri)?.use { input ->
            input.bufferedReader(Charsets.UTF_8).readText()
        } ?: error("No se pudo leer el archivo seleccionado.")

        val cleanText = rawText.removePrefix("\uFEFF")
        val rows = parseCsvRows(cleanText)
        if (rows.size <= 1) return emptyList()

        val headerIndex = rows.first().mapIndexed { idx, col -> col.trim().lowercase() to idx }.toMap()
        val dataRows = rows.drop(1)

        return dataRows.mapNotNull { row ->
            if (row.all { it.isBlank() }) return@mapNotNull null

            fun col(name: String, fallbackIdx: Int): String {
                val idx = headerIndex[name] ?: fallbackIdx
                return row.getOrNull(idx)?.trim() ?: ""
            }

            val fullName = col("nombre_completo", 1)
            val phone = col("telefono", 3).filter(Char::isDigit)
            if (fullName.isBlank() || phone.isBlank()) return@mapNotNull null

            val isJoint = col("credito_compartido", 9).let {
                it.equals("si", ignoreCase = true) ||
                    it.equals("sí", ignoreCase = true) ||
                    it.equals("true", ignoreCase = true) ||
                    it == "1"
            }

            val motivesRaw = col("motivos_visita", 15)
            val motives = motivesRaw.split("|", ";")
                .mapNotNull { token ->
                    val cleaned = token.trim()
                    if (cleaned.isEmpty()) null
                    else AppointmentMotive.entries.firstOrNull {
                        it.name.equals(cleaned, ignoreCase = true) ||
                            it.displayName.equals(cleaned, ignoreCase = true)
                    }
                }

            val lada = col("lada", 2).ifBlank { "+52" }
            val budget = col("presupuesto_mxn", 8).replace(",", "").replace("$", "").toDoubleOrNull() ?: 0.0

            ProspectEntity(
                id = 0L,
                fullName = fullName,
                countryCode = if (lada.startsWith("+")) lada else "+$lada",
                phoneNumber = phone,
                propertyInterest = col("fraccionamiento_modelo", 4),
                leadSource = parseEnum(col("origen", 5), LeadSource.entries, { it.displayName }, LeadSource.WHATSAPP),
                creditType = parseEnum(col("tipo_credito", 6), CreditType.entries, { it.displayName }, CreditType.INFONAVIT),
                creditSufficiency = parseEnum(col("credito_suficiente", 7), CreditSufficiency.entries, { it.displayName }, CreditSufficiency.TO_VERIFY),
                budgetAmountMxn = budget,
                isJointCredit = isJoint,
                coBorrowerRelation = if (isJoint) {
                    parseNullableEnum(col("parentesco_segundo_credito", 10), CoBorrowerRelation.entries) { it.displayName }
                } else null,
                coBorrowerCreditType = if (isJoint) {
                    parseNullableEnum(col("tipo_segundo_credito", 11), CoBorrowerCreditType.entries) { it.displayName }
                } else null,
                nssOrCurp = col("nss_curp", 12),
                appointmentDate = col("fecha_cita", 13).ifBlank { null },
                appointmentTime = col("hora_cita", 14).ifBlank { null },
                appointmentMotives = motives,
                status = parseEnum(col("estatus", 16), ProspectStatus.entries, { it.displayName }, ProspectStatus.NUEVO),
                notes = col("notas", 17),
                createdAt = col("creado_en", 18).toLongOrNull() ?: System.currentTimeMillis(),
                updatedAt = col("actualizado_en", 19).toLongOrNull() ?: System.currentTimeMillis()
            )
        }
    }

    private fun <T : Enum<T>> parseEnum(
        raw: String,
        entries: List<T>,
        label: (T) -> String,
        defaultValue: T
    ): T {
        val cleaned = raw.trim()
        return entries.firstOrNull {
            it.name.equals(cleaned, ignoreCase = true) || label(it).equals(cleaned, ignoreCase = true)
        } ?: defaultValue
    }

    private fun <T : Enum<T>> parseNullableEnum(
        raw: String,
        entries: List<T>,
        label: (T) -> String
    ): T? {
        val cleaned = raw.trim()
        if (cleaned.isEmpty()) return null
        return entries.firstOrNull {
            it.name.equals(cleaned, ignoreCase = true) || label(it).equals(cleaned, ignoreCase = true)
        }
    }

    private fun writeCsv(outputStream: OutputStream, prospects: List<ProspectEntity>) {
        outputStream.bufferedWriter(Charsets.UTF_8).use { writer ->
            // UTF-8 BOM for Microsoft Excel compatibility with Spanish characters
            writer.write("\uFEFF")
            writer.write(headers.joinToString(",") { escapeCsv(it) })
            writer.newLine()

            for (p in prospects) {
                val values = listOf(
                    p.id.toString(),
                    p.fullName,
                    p.countryCode,
                    p.phoneNumber,
                    p.propertyInterest,
                    p.leadSource.displayName,
                    p.creditType.displayName,
                    p.creditSufficiency.displayName,
                    p.budgetAmountMxn.toLong().toString(),
                    if (p.isJointCredit) "SI" else "NO",
                    p.coBorrowerRelation?.displayName ?: "",
                    p.coBorrowerCreditType?.displayName ?: "",
                    p.nssOrCurp,
                    p.appointmentDate ?: "",
                    p.appointmentTime ?: "",
                    p.appointmentMotives.joinToString("|") { it.displayName },
                    p.status.displayName,
                    p.notes,
                    p.createdAt.toString(),
                    p.updatedAt.toString()
                )
                writer.write(values.joinToString(",") { escapeCsv(it) })
                writer.newLine()
            }
        }
    }

    private fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        return if (needsQuotes) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }

    private fun parseCsvRows(input: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        var currentRow = mutableListOf<String>()
        val currentField = StringBuilder()
        var inQuotes = false
        var i = 0

        while (i < input.length) {
            val ch = input[i]
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < input.length && input[i + 1] == '"') {
                        currentField.append('"')
                        i++
                    } else {
                        inQuotes = false
                    }
                } else {
                    currentField.append(ch)
                }
            } else {
                when (ch) {
                    '"' -> inQuotes = true
                    ',' -> {
                        currentRow.add(currentField.toString())
                        currentField.clear()
                    }
                    '\r' -> {
                        // ignore CR, handle LF
                    }
                    '\n' -> {
                        currentRow.add(currentField.toString())
                        currentField.clear()
                        rows.add(currentRow)
                        currentRow = mutableListOf()
                    }
                    else -> currentField.append(ch)
                }
            }
            i++
        }
        if (currentField.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(currentField.toString())
            rows.add(currentRow)
        }
        return rows
    }
}
