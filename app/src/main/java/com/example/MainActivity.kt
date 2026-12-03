package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import com.example.notifications.AppointmentReminderScheduler
import com.example.ui.HogarCrmApp
import com.example.ui.theme.HogarEsVivirTheme
import com.example.ui.viewmodel.CrmViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: CrmViewModel by viewModels {
        CrmViewModel.Factory(application as HogarCrmApplication)
    }

    private var deepLinkProspectId by mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#0D2845"))
        )
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false

        extractProspectExtra(intent)

        setContent {
            HogarEsVivirTheme {
                HogarCrmApp(
                    viewModel = viewModel,
                    initialProspectId = deepLinkProspectId
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractProspectExtra(intent)
    }

    private fun extractProspectExtra(intent: Intent?) {
        val id = intent?.getLongExtra(AppointmentReminderScheduler.EXTRA_PROSPECT_ID, -1L) ?: -1L
        if (id > 0L) {
            deepLinkProspectId = id
        }
    }
}
