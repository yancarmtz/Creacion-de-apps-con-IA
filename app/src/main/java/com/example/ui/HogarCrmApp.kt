package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.People
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.ProspectEntity
import com.example.ui.components.WhatsAppTemplatePickerSheet
import com.example.ui.screens.BackupScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.ProspectDetailScreen
import com.example.ui.screens.ProspectFormScreen
import com.example.ui.screens.ProspectsScreen
import com.example.ui.screens.TemplatesScreen
import com.example.ui.viewmodel.CrmViewModel
import com.example.ui.viewmodel.UiEvent
import com.example.util.WhatsAppHelper

object CrmRoutes {
    const val PROSPECTS = "prospects"
    const val CALENDAR = "calendar"
    const val TEMPLATES = "templates"
    const val BACKUP = "backup"
    const val PROSPECT_DETAIL = "prospect_detail/{prospectId}"
    const val PROSPECT_FORM = "prospect_form?prospectId={prospectId}&date={date}"

    fun detailRoute(prospectId: Long): String = "prospect_detail/$prospectId"
    fun formRoute(prospectId: Long? = null, date: String? = null): String {
        val idPart = prospectId?.toString() ?: "-1"
        val datePart = date?.let { Uri.encode(it) } ?: ""
        return "prospect_form?prospectId=$idPart&date=$datePart"
    }
}

private data class TopTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topTabs = listOf(
    TopTabItem(CrmRoutes.PROSPECTS, "Prospectos", Icons.Filled.People, Icons.Outlined.People, "tab_prospects"),
    TopTabItem(CrmRoutes.CALENDAR, "Agenda", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "tab_calendar"),
    TopTabItem(CrmRoutes.TEMPLATES, "Plantillas", Icons.Filled.Chat, Icons.Outlined.Chat, "tab_templates"),
    TopTabItem(CrmRoutes.BACKUP, "Respaldo", Icons.Filled.Backup, Icons.Outlined.Backup, "tab_backup")
)

@Composable
fun HogarCrmApp(
    viewModel: CrmViewModel,
    initialProspectId: Long? = null
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val allProspects by viewModel.allProspects.collectAsStateWithLifecycle()
    val filteredProspects by viewModel.filteredProspects.collectAsStateWithLifecycle()
    val allTemplates by viewModel.allTemplates.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()
    val calendarMode by viewModel.calendarMode.collectAsStateWithLifecycle()
    val selectedDateIso by viewModel.selectedDateIso.collectAsStateWithLifecycle()
    val calendarYear by viewModel.calendarYear.collectAsStateWithLifecycle()
    val calendarMonth by viewModel.calendarMonth.collectAsStateWithLifecycle()
    val appointmentsByDate by viewModel.appointmentsByDate.collectAsStateWithLifecycle()
    val isBusyBackup by viewModel.isBusyBackup.collectAsStateWithLifecycle()

    var whatsAppTargetProspect by remember { mutableStateOf<ProspectEntity?>(null) }

    LaunchedEffect(initialProspectId) {
        if (initialProspectId != null && initialProspectId > 0L) {
            navController.navigate(CrmRoutes.detailRoute(initialProspectId))
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(event.text)
                }
                is UiEvent.ShareCsvFile -> {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/csv"
                        putExtra(Intent.EXTRA_STREAM, event.uri)
                        putExtra(Intent.EXTRA_SUBJECT, "Respaldo Hogar es Vivir CRM")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(
                        Intent.createChooser(shareIntent, "Compartir respaldo CSV")
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            }
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route
    val isTopLevelRoute = topTabs.any { it.route == currentRoute }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (isTopLevelRoute && !useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        topTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (currentRoute == CrmRoutes.PROSPECTS || currentRoute == CrmRoutes.CALENDAR) {
                    FloatingActionButton(
                        onClick = {
                            val dateParam = if (currentRoute == CrmRoutes.CALENDAR) selectedDateIso else null
                            navController.navigate(CrmRoutes.formRoute(date = dateParam))
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        modifier = Modifier.testTag("fab_add_prospect")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Nuevo prospecto")
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevelRoute && useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        topTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = CrmRoutes.PROSPECTS
                    ) {
                        composable(CrmRoutes.PROSPECTS) {
                            ProspectsScreen(
                                allProspects = allProspects,
                                filteredProspects = filteredProspects,
                                searchQuery = searchQuery,
                                selectedFilter = selectedFilter,
                                onSearchChange = viewModel::onSearchQueryChange,
                                onFilterSelect = viewModel::onFilterSelected,
                                onProspectClick = { id ->
                                    navController.navigate(CrmRoutes.detailRoute(id))
                                },
                                onWhatsAppClick = { prospect ->
                                    whatsAppTargetProspect = prospect
                                },
                                onCallClick = { prospect ->
                                    WhatsAppHelper.dialPhone(context, prospect.countryCode, prospect.phoneNumber)
                                },
                                onAddProspectClick = {
                                    navController.navigate(CrmRoutes.formRoute())
                                },
                                modifier = Modifier.windowInsetsPadding(WindowInsets(top = 0))
                            )
                        }

                        composable(CrmRoutes.CALENDAR) {
                            CalendarScreen(
                                calendarMode = calendarMode,
                                selectedDateIso = selectedDateIso,
                                calendarYear = calendarYear,
                                calendarMonth = calendarMonth,
                                appointmentsByDate = appointmentsByDate,
                                onModeChange = viewModel::onCalendarModeChange,
                                onSelectDate = viewModel::onSelectDate,
                                onShiftMonth = viewModel::shiftMonth,
                                onShiftWeek = viewModel::shiftWeek,
                                onJumpToToday = viewModel::jumpToToday,
                                onProspectClick = { id ->
                                    navController.navigate(CrmRoutes.detailRoute(id))
                                },
                                onWhatsAppClick = { prospect ->
                                    whatsAppTargetProspect = prospect
                                },
                                onCallClick = { prospect ->
                                    WhatsAppHelper.dialPhone(context, prospect.countryCode, prospect.phoneNumber)
                                },
                                onScheduleOnDateClick = { dateIso ->
                                    navController.navigate(CrmRoutes.formRoute(date = dateIso))
                                }
                            )
                        }

                        composable(CrmRoutes.TEMPLATES) {
                            TemplatesScreen(
                                templates = allTemplates,
                                onSaveTemplate = viewModel::saveTemplate,
                                onDeleteTemplate = viewModel::deleteTemplate
                            )
                        }

                        composable(CrmRoutes.BACKUP) {
                            BackupScreen(
                                prospects = allProspects,
                                templates = allTemplates,
                                isBusy = isBusyBackup,
                                onExportAndShareCsv = viewModel::exportAndShareCsv,
                                onExportToPickedUri = viewModel::exportToPickedUri,
                                onImportFromPickedUri = viewModel::importFromPickedUri
                            )
                        }

                        composable(
                            route = CrmRoutes.PROSPECT_DETAIL,
                            arguments = listOf(navArgument("prospectId") { type = NavType.LongType })
                        ) { backStackEntry ->
                            val prospectId = backStackEntry.arguments?.getLong("prospectId") ?: -1L
                            val prospect by viewModel.observeProspect(prospectId)
                                .collectAsStateWithLifecycle(initialValue = null)

                            ProspectDetailScreen(
                                prospect = prospect,
                                onNavigateBack = { navController.popBackStack() },
                                onEditClick = { id ->
                                    navController.navigate(CrmRoutes.formRoute(prospectId = id))
                                },
                                onDeleteConfirm = { target ->
                                    viewModel.deleteProspect(target) {
                                        navController.popBackStack()
                                    }
                                },
                                onStatusChange = viewModel::updateProspectStatus,
                                onWhatsAppClick = { target ->
                                    whatsAppTargetProspect = target
                                },
                                onCallClick = { target ->
                                    WhatsAppHelper.dialPhone(context, target.countryCode, target.phoneNumber)
                                }
                            )
                        }

                        composable(
                            route = CrmRoutes.PROSPECT_FORM,
                            arguments = listOf(
                                navArgument("prospectId") {
                                    type = NavType.LongType
                                    defaultValue = -1L
                                },
                                navArgument("date") {
                                    type = NavType.StringType
                                    defaultValue = ""
                                }
                            )
                        ) { backStackEntry ->
                            val prospectId = backStackEntry.arguments?.getLong("prospectId") ?: -1L
                            val dateParam = backStackEntry.arguments?.getString("date")?.takeIf { it.isNotBlank() }

                            val existingProspect by produceState<ProspectEntity?>(initialValue = null, prospectId) {
                                value = if (prospectId > 0L) viewModel.getProspectById(prospectId) else null
                            }

                            ProspectFormScreen(
                                existingProspect = existingProspect,
                                initialAppointmentDate = dateParam,
                                onNavigateBack = { navController.popBackStack() },
                                onSaveProspect = { entity ->
                                    viewModel.saveProspect(entity) {
                                        navController.popBackStack()
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    whatsAppTargetProspect?.let { target ->
        WhatsAppTemplatePickerSheet(
            prospect = target,
            templates = allTemplates,
            onDismiss = { whatsAppTargetProspect = null },
            onSendMessage = { message ->
                whatsAppTargetProspect = null
                WhatsAppHelper.openWhatsApp(
                    context = context,
                    countryCode = target.countryCode,
                    phoneNumber = target.phoneNumber,
                    message = message
                )
            }
        )
    }
}
