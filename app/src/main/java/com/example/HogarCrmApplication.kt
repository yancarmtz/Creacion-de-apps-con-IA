package com.example

import android.app.Application
import com.example.data.local.HogarCrmDatabase
import com.example.data.repository.CrmRepository
import com.example.notifications.AppointmentReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class HogarCrmApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: HogarCrmDatabase by lazy {
        HogarCrmDatabase.getInstance(this)
    }

    val repository: CrmRepository by lazy {
        CrmRepository(
            prospectDao = database.prospectDao(),
            templateDao = database.templateDao()
        )
    }

    override fun onCreate() {
        super.onCreate()
        AppointmentReminderScheduler.ensureNotificationChannel(this)
        appScope.launch {
            repository.ensureDefaultTemplates()
        }
    }
}
