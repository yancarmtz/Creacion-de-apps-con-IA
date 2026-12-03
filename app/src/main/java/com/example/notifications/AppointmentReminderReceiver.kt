package com.example.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

class AppointmentReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AppointmentReminderScheduler.ensureNotificationChannel(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val prospectId = intent.getLongExtra(AppointmentReminderScheduler.EXTRA_PROSPECT_ID, -1L)
        val clientName = intent.getStringExtra(AppointmentReminderScheduler.EXTRA_CLIENT_NAME)
            ?.takeIf { it.isNotBlank() } ?: "Cliente"
        val motive = intent.getStringExtra(AppointmentReminderScheduler.EXTRA_MOTIVE)
            ?.takeIf { it.isNotBlank() } ?: "Cita inmobiliaria"
        val timeLabel = intent.getStringExtra(AppointmentReminderScheduler.EXTRA_TIME_LABEL)
            ?.takeIf { it.isNotBlank() } ?: ""
        val property = intent.getStringExtra(AppointmentReminderScheduler.EXTRA_PROPERTY)
            ?.takeIf { it.isNotBlank() }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (prospectId > 0L) {
                putExtra(AppointmentReminderScheduler.EXTRA_PROSPECT_ID, prospectId)
            }
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            prospectId.toInt().coerceAtLeast(1),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (timeLabel.isNotBlank()) {
            "Cita en 1 hora ($timeLabel): $clientName"
        } else {
            "Recordatorio de cita: $clientName"
        }
        val body = buildString {
            append("Motivo: ")
            append(motive)
            if (property != null) {
                append("\nDesarrollo: ")
                append(property)
            }
        }

        val notification = NotificationCompat.Builder(context, AppointmentReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText("Motivo: $motive")
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        NotificationManagerCompat.from(context)
            .notify(prospectId.toInt().coerceAtLeast(1000), notification)
    }
}
