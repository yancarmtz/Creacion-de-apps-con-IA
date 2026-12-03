package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.model.ProspectEntity
import com.example.data.model.ProspectStatus
import com.example.util.FormatUtils

object AppointmentReminderScheduler {
    const val CHANNEL_ID = "citas_recordatorios"
    const val EXTRA_PROSPECT_ID = "extra_prospect_id"
    const val EXTRA_CLIENT_NAME = "extra_client_name"
    const val EXTRA_MOTIVE = "extra_motive"
    const val EXTRA_TIME_LABEL = "extra_time_label"
    const val EXTRA_PROPERTY = "extra_property"

    private const val ONE_HOUR_MILLIS = 60L * 60L * 1000L

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Recordatorios de citas",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Alertas locales 1 hora antes de tus citas con prospectos."
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun scheduleForProspect(context: Context, prospect: ProspectEntity) {
        if (prospect.id <= 0L) return
        ensureNotificationChannel(context)

        val shouldCancel = prospect.status == ProspectStatus.ESCRITURADO ||
            prospect.status == ProspectStatus.NO_VIABLE ||
            prospect.appointmentDate.isNullOrBlank() ||
            prospect.appointmentTime.isNullOrBlank()

        if (shouldCancel) {
            cancelForProspect(context, prospect.id)
            return
        }

        val appointmentMillis = FormatUtils.parseAppointmentDateTimeMillis(
            prospect.appointmentDate,
            prospect.appointmentTime
        ) ?: run {
            cancelForProspect(context, prospect.id)
            return
        }

        val triggerAtMillis = appointmentMillis - ONE_HOUR_MILLIS
        val now = System.currentTimeMillis()
        if (triggerAtMillis <= now) {
            // Si falta menos de 1 hora pero la cita aún no pasa, avisar en 5 segundos si está dentro de los próximos 60 min; si ya pasó, cancelar
            if (appointmentMillis > now) {
                scheduleAlarmInternal(context, prospect, now + 5_000L)
            } else {
                cancelForProspect(context, prospect.id)
            }
            return
        }

        scheduleAlarmInternal(context, prospect, triggerAtMillis)
    }

    private fun scheduleAlarmInternal(
        context: Context,
        prospect: ProspectEntity,
        triggerAtMillis: Long
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildPendingIntent(context, prospect)
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }

    fun cancelForProspect(context: Context, prospectId: Long) {
        if (prospectId <= 0L) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AppointmentReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            prospectId.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    private fun buildPendingIntent(context: Context, prospect: ProspectEntity): PendingIntent {
        val motivesText = if (prospect.appointmentMotives.isNotEmpty()) {
            prospect.appointmentMotives.joinToString(", ") { it.displayName }
        } else {
            "Visita programada"
        }
        val intent = Intent(context, AppointmentReminderReceiver::class.java).apply {
            putExtra(EXTRA_PROSPECT_ID, prospect.id)
            putExtra(EXTRA_CLIENT_NAME, prospect.fullName)
            putExtra(EXTRA_MOTIVE, motivesText)
            putExtra(EXTRA_TIME_LABEL, FormatUtils.formatTimeLabel(prospect.appointmentTime))
            putExtra(EXTRA_PROPERTY, prospect.propertyInterest)
        }
        return PendingIntent.getBroadcast(
            context,
            prospect.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
