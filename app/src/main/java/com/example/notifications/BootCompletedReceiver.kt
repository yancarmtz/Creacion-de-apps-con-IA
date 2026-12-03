package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.HogarCrmDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = HogarCrmDatabase.getInstance(context).prospectDao()
                val prospects = dao.getProspectsWithAppointments()
                prospects.forEach { prospect ->
                    AppointmentReminderScheduler.scheduleForProspect(context, prospect)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
