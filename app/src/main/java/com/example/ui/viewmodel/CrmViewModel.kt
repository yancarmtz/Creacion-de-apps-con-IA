package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.HogarCrmApplication
import com.example.data.model.ProspectEntity
import com.example.data.model.ProspectStatus
import com.example.data.model.WhatsAppTemplateEntity
import com.example.data.repository.CrmRepository
import com.example.notifications.AppointmentReminderScheduler
import com.example.util.CsvBackupManager
import com.example.util.FormatUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

enum class ProspectFilter(val label: String) {
    ALL("Todos"),
    TODAY("Cita hoy"),
    NUEVO("Nuevo"),
    CONTACTADO("En seguimiento"),
    CITA_AGENDADA("Cita agendada"),
    EN_TRAMITE("Perfilado / Trámite"),
    ESCRITURADO("Escriturado"),
    NO_VIABLE("Descartado")
}

enum class CalendarViewMode(val label: String) {
    MONTHLY("Mensual"),
    WEEKLY("Semanal")
}

sealed interface UiEvent {
    data class ShowMessage(val text: String) : UiEvent
    data class ShareCsvFile(val uri: Uri) : UiEvent
}

class CrmViewModel(
    application: Application,
    private val repository: CrmRepository
) : AndroidViewModel(application) {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedFilter = MutableStateFlow(ProspectFilter.ALL)
    val selectedFilter: StateFlow<ProspectFilter> = _selectedFilter.asStateFlow()

    private val _calendarMode = MutableStateFlow(CalendarViewMode.MONTHLY)
    val calendarMode: StateFlow<CalendarViewMode> = _calendarMode.asStateFlow()

    private val _selectedDateIso = MutableStateFlow(FormatUtils.todayIsoDate())
    val selectedDateIso: StateFlow<String> = _selectedDateIso.asStateFlow()

    private val initialCal = Calendar.getInstance()
    private val _calendarYear = MutableStateFlow(initialCal.get(Calendar.YEAR))
    val calendarYear: StateFlow<Int> = _calendarYear.asStateFlow()

    private val _calendarMonth = MutableStateFlow(initialCal.get(Calendar.MONTH))
    val calendarMonth: StateFlow<Int> = _calendarMonth.asStateFlow()

    private val _isBusyBackup = MutableStateFlow(false)
    val isBusyBackup: StateFlow<Boolean> = _isBusyBackup.asStateFlow()

    private val _uiEvents = MutableSharedFlow<UiEvent>()
    val uiEvents = _uiEvents.asSharedFlow()

    val allProspects: StateFlow<List<ProspectEntity>> = repository.allProspects
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allTemplates: StateFlow<List<WhatsAppTemplateEntity>> = repository.allTemplates
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val filteredProspects: StateFlow<List<ProspectEntity>> = combine(
        allProspects,
        _searchQuery,
        _selectedFilter
    ) { prospects, query, filter ->
        val today = FormatUtils.todayIsoDate()
        val q = query.trim().lowercase()
        prospects.filter { p ->
            val matchesFilter = when (filter) {
                ProspectFilter.ALL -> true
                ProspectFilter.TODAY -> p.appointmentDate == today
                ProspectFilter.NUEVO -> p.status == ProspectStatus.NUEVO
                ProspectFilter.CONTACTADO -> p.status == ProspectStatus.CONTACTADO
                ProspectFilter.CITA_AGENDADA -> p.status == ProspectStatus.CITA_AGENDADA
                ProspectFilter.EN_TRAMITE -> p.status == ProspectStatus.EN_TRAMITE
                ProspectFilter.ESCRITURADO -> p.status == ProspectStatus.ESCRITURADO
                ProspectFilter.NO_VIABLE -> p.status == ProspectStatus.NO_VIABLE
            }
            val matchesSearch = if (q.isEmpty()) {
                true
            } else {
                p.fullName.lowercase().contains(q) ||
                    p.phoneNumber.contains(q) ||
                    p.propertyInterest.lowercase().contains(q)
            }
            matchesFilter && matchesSearch
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val appointmentsByDate: StateFlow<Map<String, List<ProspectEntity>>> = allProspects
        .combine(_selectedDateIso) { prospects, _ ->
            prospects
                .filter { !it.appointmentDate.isNullOrBlank() }
                .groupBy { it.appointmentDate!! }
                .mapValues { (_, list) ->
                    list.sortedBy { it.appointmentTime ?: "99:99" }
                }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    fun observeProspect(id: Long): Flow<ProspectEntity?> = repository.observeProspect(id)

    suspend fun getProspectById(id: Long): ProspectEntity? = repository.getProspectById(id)

    fun onSearchQueryChange(value: String) {
        _searchQuery.value = value
    }

    fun onFilterSelected(filter: ProspectFilter) {
        _selectedFilter.value = filter
    }

    fun onCalendarModeChange(mode: CalendarViewMode) {
        _calendarMode.value = mode
    }

    fun onSelectDate(isoDate: String) {
        _selectedDateIso.value = isoDate
        val parts = isoDate.split("-")
        if (parts.size == 3) {
            parts[0].toIntOrNull()?.let { _calendarYear.value = it }
            parts[1].toIntOrNull()?.let { _calendarMonth.value = it - 1 }
        }
    }

    fun shiftMonth(delta: Int) {
        val cal = Calendar.getInstance().apply {
            clear()
            set(_calendarYear.value, _calendarMonth.value, 1)
            add(Calendar.MONTH, delta)
        }
        _calendarYear.value = cal.get(Calendar.YEAR)
        _calendarMonth.value = cal.get(Calendar.MONTH)
    }

    fun shiftWeek(deltaDays: Int) {
        onSelectDate(FormatUtils.shiftIsoDateDays(_selectedDateIso.value, deltaDays))
    }

    fun jumpToToday() {
        onSelectDate(FormatUtils.todayIsoDate())
    }

    fun saveProspect(prospect: ProspectEntity, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val savedId = repository.saveProspect(prospect)
            val finalId = if (prospect.id == 0L) savedId else prospect.id
            val updated = prospect.copy(id = finalId)
            AppointmentReminderScheduler.scheduleForProspect(getApplication(), updated)

            val hasAppointment = !updated.appointmentDate.isNullOrBlank() &&
                !updated.appointmentTime.isNullOrBlank() &&
                updated.status != ProspectStatus.ESCRITURADO &&
                updated.status != ProspectStatus.NO_VIABLE

            val msg = if (hasAppointment) {
                "Prospecto guardado y recordatorio programado 1 h antes."
            } else {
                "Prospecto guardado correctamente."
            }
            _uiEvents.emit(UiEvent.ShowMessage(msg))
            onSaved(finalId)
        }
    }

    fun updateProspectStatus(prospect: ProspectEntity, newStatus: ProspectStatus) {
        viewModelScope.launch {
            repository.updateStatus(prospect, newStatus)
            AppointmentReminderScheduler.scheduleForProspect(
                getApplication(),
                prospect.copy(status = newStatus)
            )
            _uiEvents.emit(UiEvent.ShowMessage("Estatus actualizado a ${newStatus.displayName}"))
        }
    }

    fun deleteProspect(prospect: ProspectEntity, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            AppointmentReminderScheduler.cancelForProspect(getApplication(), prospect.id)
            repository.deleteProspect(prospect)
            _uiEvents.emit(UiEvent.ShowMessage("Prospecto eliminado."))
            onDeleted()
        }
    }

    fun saveTemplate(template: WhatsAppTemplateEntity) {
        viewModelScope.launch {
            repository.saveTemplate(template)
            _uiEvents.emit(UiEvent.ShowMessage("Plantilla guardada."))
        }
    }

    fun deleteTemplate(template: WhatsAppTemplateEntity) {
        viewModelScope.launch {
            repository.deleteTemplate(template)
            _uiEvents.emit(UiEvent.ShowMessage("Plantilla eliminada."))
        }
    }

    fun exportAndShareCsv() {
        viewModelScope.launch {
            _isBusyBackup.value = true
            try {
                val prospects = repository.getAllProspectsSnapshot()
                if (prospects.isEmpty()) {
                    _uiEvents.emit(UiEvent.ShowMessage("No hay prospectos registrados para exportar."))
                    return@launch
                }
                val uri = withContext(Dispatchers.IO) {
                    CsvBackupManager.exportToCacheAndGetUri(getApplication(), prospects)
                }
                _uiEvents.emit(UiEvent.ShareCsvFile(uri))
            } catch (e: Exception) {
                _uiEvents.emit(UiEvent.ShowMessage("Error al exportar CSV: ${e.localizedMessage ?: "intenta de nuevo"}"))
            } finally {
                _isBusyBackup.value = false
            }
        }
    }

    fun exportToPickedUri(uri: Uri) {
        viewModelScope.launch {
            _isBusyBackup.value = true
            try {
                val prospects = repository.getAllProspectsSnapshot()
                withContext(Dispatchers.IO) {
                    CsvBackupManager.exportToUri(getApplication(), uri, prospects)
                }
                _uiEvents.emit(UiEvent.ShowMessage("Respaldo CSV guardado (${prospects.size} prospectos)."))
            } catch (e: Exception) {
                _uiEvents.emit(UiEvent.ShowMessage("No se pudo guardar el archivo: ${e.localizedMessage ?: "error"}"))
            } finally {
                _isBusyBackup.value = false
            }
        }
    }

    fun importFromPickedUri(uri: Uri) {
        viewModelScope.launch {
            _isBusyBackup.value = true
            try {
                val parsed = withContext(Dispatchers.IO) {
                    CsvBackupManager.importFromUri(getApplication(), uri)
                }
                if (parsed.isEmpty()) {
                    _uiEvents.emit(UiEvent.ShowMessage("El archivo CSV no contiene prospectos válidos."))
                    return@launch
                }
                val count = repository.importProspects(parsed)
                val allSaved = repository.getProspectsWithAppointments()
                allSaved.forEach {
                    AppointmentReminderScheduler.scheduleForProspect(getApplication(), it)
                }
                _uiEvents.emit(UiEvent.ShowMessage("Respaldo restaurado: $count prospectos importados."))
            } catch (e: Exception) {
                _uiEvents.emit(UiEvent.ShowMessage("Error al importar CSV: ${e.localizedMessage ?: "formato inválido"}"))
            } finally {
                _isBusyBackup.value = false
            }
        }
    }

    class Factory(private val application: HogarCrmApplication) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CrmViewModel(application, application.repository) as T
        }
    }
}
