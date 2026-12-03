package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.model.ProspectEntity

object WhatsAppHelper {

    val availableVariables = listOf(
        "[NOMBRE]",
        "[FECHA_CITA]",
        "[HORA_CITA]",
        "[FRACCIONAMIENTO]",
        "[TIPO_CREDITO]",
        "[MOTIVO]"
    )

    fun resolveTemplateVariables(templateBody: String, prospect: ProspectEntity): String {
        val nombre = prospect.fullName.trim().ifBlank { "Cliente" }
        val fechaCita = if (!prospect.appointmentDate.isNullOrBlank()) {
            FormatUtils.formatFullSpanishDate(prospect.appointmentDate)
        } else {
            "fecha por confirmar"
        }
        val horaCita = if (!prospect.appointmentTime.isNullOrBlank()) {
            FormatUtils.formatTimeLabel(prospect.appointmentTime)
        } else {
            "hora por confirmar"
        }
        val fraccionamiento = prospect.propertyInterest.trim().ifBlank { "nuestro desarrollo" }
        val tipoCredito = prospect.creditType.displayName
        val motivo = if (prospect.appointmentMotives.isNotEmpty()) {
            prospect.appointmentMotives.joinToString(", ") { it.displayName.lowercase() }
        } else {
            "tu visita"
        }

        return templateBody
            .replace("[NOMBRE]", nombre)
            .replace("[FECHA_CITA]", fechaCita)
            .replace("[HORA_CITA]", horaCita)
            .replace("[FRACCIONAMIENTO]", fraccionamiento)
            .replace("[TIPO_CREDITO]", tipoCredito)
            .replace("[MOTIVO]", motivo)
    }

    fun buildWhatsAppUrl(countryCode: String, phoneNumber: String, message: String): String {
        val ladaDigits = countryCode.filter(Char::isDigit).ifBlank { "52" }
        val phoneDigits = phoneNumber.filter(Char::isDigit)
        val encodedMessage = Uri.encode(message)
        return "https://wa.me/$ladaDigits$phoneDigits?text=$encodedMessage"
    }

    fun openWhatsApp(
        context: Context,
        countryCode: String,
        phoneNumber: String,
        message: String
    ): Boolean {
        val cleanDigits = phoneNumber.filter(Char::isDigit)
        if (cleanDigits.isBlank()) {
            Toast.makeText(context, "El prospecto no tiene un teléfono válido.", Toast.LENGTH_SHORT).show()
            return false
        }
        val url = buildWhatsAppUrl(countryCode, cleanDigits, message)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                context,
                "No se encontró WhatsApp ni navegador para abrir el enlace.",
                Toast.LENGTH_LONG
            ).show()
            false
        }
    }

    fun dialPhone(context: Context, countryCode: String, phoneNumber: String): Boolean {
        val cleanDigits = phoneNumber.filter(Char::isDigit)
        if (cleanDigits.isBlank()) {
            Toast.makeText(context, "Número de teléfono vacío.", Toast.LENGTH_SHORT).show()
            return false
        }
        val lada = if (countryCode.startsWith("+")) countryCode else "+$countryCode"
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$lada$cleanDigits")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "No se encontró aplicación de teléfono.", Toast.LENGTH_SHORT).show()
            false
        }
    }
}
