package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.AppointmentMotive
import com.example.data.model.CoBorrowerCreditType
import com.example.data.model.CoBorrowerRelation
import com.example.data.model.CreditSufficiency
import com.example.data.model.CreditType
import com.example.data.model.LadaOptions
import com.example.data.model.LeadSource
import com.example.data.model.PropertySuggestions
import com.example.data.model.ProspectEntity
import com.example.data.model.ProspectStatus
import com.example.util.FormatUtils
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProspectFormScreen(
    existingProspect: ProspectEntity?,
    initialAppointmentDate: String?,
    onNavigateBack: () -> Unit,
    onSaveProspect: (ProspectEntity) -> Unit
) {
    val context = LocalContext.current
    val isEditing = existingProspect != null

    var fullName by remember(existingProspect) { mutableStateOf(existingProspect?.fullName ?: "") }
    var countryCode by remember(existingProspect) { mutableStateOf(existingProspect?.countryCode ?: "+52") }
    var phoneNumber by remember(existingProspect) { mutableStateOf(existingProspect?.phoneNumber ?: "") }
    var propertyInterest by remember(existingProspect) { mutableStateOf(existingProspect?.propertyInterest ?: "") }
    var leadSource by remember(existingProspect) { mutableStateOf(existingProspect?.leadSource ?: LeadSource.WHATSAPP) }

    var creditType by remember(existingProspect) { mutableStateOf(existingProspect?.creditType ?: CreditType.INFONAVIT) }
    var creditSufficiency by remember(existingProspect) { mutableStateOf(existingProspect?.creditSufficiency ?: CreditSufficiency.TO_VERIFY) }
    var budgetText by remember(existingProspect) {
        mutableStateOf(
            if ((existingProspect?.budgetAmountMxn ?: 0.0) > 0.0) {
                existingProspect!!.budgetAmountMxn.toLong().toString()
            } else ""
        )
    }
    var isJointCredit by remember(existingProspect) { mutableStateOf(existingProspect?.isJointCredit ?: false) }
    var coBorrowerRelation by remember(existingProspect) {
        mutableStateOf(existingProspect?.coBorrowerRelation ?: CoBorrowerRelation.CONYUGE)
    }
    var coBorrowerCreditType by remember(existingProspect) {
        mutableStateOf(existingProspect?.coBorrowerCreditType ?: CoBorrowerCreditType.INFONAVIT)
    }
    var nssOrCurp by remember(existingProspect) { mutableStateOf(existingProspect?.nssOrCurp ?: "") }

    var appointmentDate by remember(existingProspect, initialAppointmentDate) {
        mutableStateOf(existingProspect?.appointmentDate ?: initialAppointmentDate)
    }
    var appointmentTime by remember(existingProspect) { mutableStateOf(existingProspect?.appointmentTime) }
    var appointmentMotives by remember(existingProspect) {
        mutableStateOf(existingProspect?.appointmentMotives ?: emptyList())
    }
    var status by remember(existingProspect) {
        mutableStateOf(
            existingProspect?.status ?: if (!initialAppointmentDate.isNullOrBlank()) {
                ProspectStatus.CITA_AGENDADA
            } else {
                ProspectStatus.NUEVO
            }
        )
    }
    var notes by remember(existingProspect) { mutableStateOf(existingProspect?.notes ?: "") }

    var nameError by remember { mutableStateOf(false) }
    var phoneError by remember { mutableStateOf(false) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var ladaExpanded by remember { mutableStateOf(false) }
    var propertyExpanded by remember { mutableStateOf(false) }
    var creditExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    var pendingSaveAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        pendingSaveAction?.invoke()
        pendingSaveAction = null
    }

    fun submitForm() {
        val cleanName = fullName.trim()
        val cleanPhone = phoneNumber.filter(Char::isDigit)
        nameError = cleanName.isEmpty()
        phoneError = cleanPhone.length < 8
        if (nameError || phoneError) return

        val budget = budgetText.filter { it.isDigit() || it == '.' }.toDoubleOrNull() ?: 0.0
        val effectiveStatus = if (!appointmentDate.isNullOrBlank() && status == ProspectStatus.NUEVO) {
            ProspectStatus.CITA_AGENDADA
        } else {
            status
        }

        val entity = ProspectEntity(
            id = existingProspect?.id ?: 0L,
            fullName = cleanName,
            countryCode = countryCode,
            phoneNumber = cleanPhone,
            propertyInterest = propertyInterest.trim(),
            leadSource = leadSource,
            creditType = creditType,
            creditSufficiency = creditSufficiency,
            budgetAmountMxn = budget,
            isJointCredit = isJointCredit,
            coBorrowerRelation = if (isJointCredit) coBorrowerRelation else null,
            coBorrowerCreditType = if (isJointCredit) coBorrowerCreditType else null,
            nssOrCurp = nssOrCurp.trim().uppercase(),
            appointmentDate = appointmentDate,
            appointmentTime = appointmentTime,
            appointmentMotives = appointmentMotives,
            status = effectiveStatus,
            notes = notes.trim(),
            createdAt = existingProspect?.createdAt ?: System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )

        val needsNotificationPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !appointmentDate.isNullOrBlank() &&
            !appointmentTime.isNullOrBlank() &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED

        if (needsNotificationPermission) {
            pendingSaveAction = { onSaveProspect(entity) }
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onSaveProspect(entity)
        }
    }

    LaunchedEffect(appointmentDate, appointmentTime) {
        if (!appointmentDate.isNullOrBlank() && appointmentTime.isNullOrBlank()) {
            appointmentTime = "11:00"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (isEditing) "Editar prospecto" else "Nuevo prospecto")
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.widthIn(max = 720.dp)
            ) {
                // 1. DATOS DE CONTACTO
                FormSectionCard(
                    title = "Datos de contacto",
                    icon = Icons.Default.Person
                ) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            nameError = false
                        },
                        label = { Text("Nombre completo *") },
                        isError = nameError,
                        supportingText = if (nameError) {
                            { Text("Ingresa el nombre del prospecto") }
                        } else null,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("form_full_name_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ExposedDropdownMenuBox(
                            expanded = ladaExpanded,
                            onExpandedChange = { ladaExpanded = !ladaExpanded },
                            modifier = Modifier.width(126.dp)
                        ) {
                            OutlinedTextField(
                                value = countryCode,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Lada") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = ladaExpanded) },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = ladaExpanded,
                                onDismissRequest = { ladaExpanded = false }
                            ) {
                                LadaOptions.items.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option.label) },
                                        onClick = {
                                            countryCode = option.code
                                            ladaExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = phoneNumber,
                            onValueChange = { raw ->
                                phoneNumber = raw.filter(Char::isDigit).take(15)
                                phoneError = false
                            },
                            label = { Text("WhatsApp (10 dígitos) *") },
                            isError = phoneError,
                            supportingText = if (phoneError) {
                                { Text("Mínimo 8 dígitos") }
                            } else null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("form_phone_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    ExposedDropdownMenuBox(
                        expanded = propertyExpanded,
                        onExpandedChange = { propertyExpanded = !propertyExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = propertyInterest,
                            onValueChange = { propertyInterest = it },
                            label = { Text("Fraccionamiento o modelo de interés") },
                            placeholder = { Text("Escribe o elige un modelo") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = propertyExpanded) },
                            singleLine = true,
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryEditable)
                                .fillMaxWidth()
                                .testTag("form_property_input")
                        )
                        ExposedDropdownMenu(
                            expanded = propertyExpanded,
                            onDismissRequest = { propertyExpanded = false }
                        ) {
                            PropertySuggestions.defaultOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        propertyInterest = option
                                        propertyExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Origen del contacto",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        LeadSource.entries.forEach { source ->
                            FilterChip(
                                selected = leadSource == source,
                                onClick = { leadSource = source },
                                label = { Text(source.displayName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                }

                // 2. PERFIL FINANCIERO Y CRÉDITO
                FormSectionCard(
                    title = "Perfil financiero y crédito",
                    icon = Icons.Default.AccountBalance
                ) {
                    ExposedDropdownMenuBox(
                        expanded = creditExpanded,
                        onExpandedChange = { creditExpanded = !creditExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = creditType.displayName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tipo de crédito") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = creditExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = creditExpanded,
                            onDismissRequest = { creditExpanded = false }
                        ) {
                            CreditType.entries.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item.displayName) },
                                    onClick = {
                                        creditType = item
                                        creditExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "¿El crédito es suficiente para el valor de la vivienda?",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        CreditSufficiency.entries.forEach { item ->
                            FilterChip(
                                selected = creditSufficiency == item,
                                onClick = { creditSufficiency = item },
                                label = { Text(item.displayName) },
                                modifier = Modifier.testTag("form_sufficiency_${item.name}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    val budgetPreview = budgetText.toDoubleOrNull()?.let { FormatUtils.formatMxn(it) }
                    OutlinedTextField(
                        value = budgetText,
                        onValueChange = { raw -> budgetText = raw.filter(Char::isDigit).take(10) },
                        label = { Text("Monto aproximado de crédito / presupuesto (MXN)") },
                        prefix = { Text("$") },
                        suffix = { Text("MXN") },
                        supportingText = if (!budgetPreview.isNullOrBlank() && budgetPreview != "Sin monto") {
                            { Text("Equivalente: $budgetPreview") }
                        } else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("form_budget_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "¿Compartirá crédito con alguien más?",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Crédito mancomunado / Unamos Créditos",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = isJointCredit,
                                    onCheckedChange = { isJointCredit = it },
                                    modifier = Modifier.testTag("form_joint_credit_switch")
                                )
                            }

                            AnimatedVisibility(visible = isJointCredit) {
                                Column(modifier = Modifier.padding(top = 12.dp)) {
                                    Text(
                                        text = "Parentesco / Relación",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CoBorrowerRelation.entries.forEach { rel ->
                                            FilterChip(
                                                selected = coBorrowerRelation == rel,
                                                onClick = { coBorrowerRelation = rel },
                                                label = { Text(rel.displayName) }
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Tipo de segundo crédito",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CoBorrowerCreditType.entries.forEach { type ->
                                            FilterChip(
                                                selected = coBorrowerCreditType == type,
                                                onClick = { coBorrowerCreditType = type },
                                                label = { Text(type.displayName) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = nssOrCurp,
                        onValueChange = { nssOrCurp = it.uppercase().take(18) },
                        label = { Text("NSS o CURP (opcional para precalificación)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // 3. GESTIÓN DE CITA Y SEGUIMIENTO
                FormSectionCard(
                    title = "Gestión de cita y seguimiento",
                    icon = Icons.Default.CalendarMonth
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("form_pick_date_button")
                        ) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = appointmentDate?.let { FormatUtils.formatShortDate(it) } ?: "Fecha cita",
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = { showTimePicker = true },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("form_pick_time_button")
                        ) {
                            Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = appointmentTime?.let { FormatUtils.formatTimeLabel(it) } ?: "Hora cita",
                                maxLines = 1
                            )
                        }
                    }

                    if (!appointmentDate.isNullOrBlank() || !appointmentTime.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Alerta automática 1 h antes de la cita",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            TextButton(onClick = {
                                appointmentDate = null
                                appointmentTime = null
                            }) {
                                Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Quitar cita")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Motivo de la visita (selección múltiple)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AppointmentMotive.entries.forEach { motive ->
                            val selected = appointmentMotives.contains(motive)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    appointmentMotives = if (selected) {
                                        appointmentMotives - motive
                                    } else {
                                        appointmentMotives + motive
                                    }
                                },
                                label = { Text(motive.displayName) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    ExposedDropdownMenuBox(
                        expanded = statusExpanded,
                        onExpandedChange = { statusExpanded = !statusExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = status.displayName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Estatus del cliente") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = statusExpanded,
                            onDismissRequest = { statusExpanded = false }
                        ) {
                            ProspectStatus.entries.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item.displayName) },
                                    onClick = {
                                        status = item
                                        statusExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notas adicionales") },
                        placeholder = { Text("Observaciones sobre ingresos, enganche, horarios o preferencias...") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("form_notes_input")
                    )
                }

                Button(
                    onClick = ::submitForm,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("form_save_prospect_button")
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isEditing) "Guardar cambios" else "Registrar prospecto",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = FormatUtils.utcMillisFromIsoDate(appointmentDate) ?: System.currentTimeMillis()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        appointmentDate = FormatUtils.isoDateFromMillis(millis)
                    }
                    showDatePicker = false
                }) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val parts = appointmentTime?.split(":")
        val initHour = parts?.getOrNull(0)?.toIntOrNull() ?: 11
        val initMinute = parts?.getOrNull(1)?.toIntOrNull() ?: 0
        val timePickerState = rememberTimePickerState(
            initialHour = initHour,
            initialMinute = initMinute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Selecciona la hora de la cita") },
            text = {
                TimePicker(state = timePickerState)
            },
            confirmButton = {
                TextButton(onClick = {
                    appointmentTime = String.format(
                        Locale.US,
                        "%02d:%02d",
                        timePickerState.hour,
                        timePickerState.minute
                    )
                    if (appointmentDate.isNullOrBlank()) {
                        appointmentDate = FormatUtils.todayIsoDate()
                    }
                    showTimePicker = false
                }) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun FormSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}
