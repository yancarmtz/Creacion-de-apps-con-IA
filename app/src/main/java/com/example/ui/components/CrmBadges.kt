package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CreditSufficiency
import com.example.data.model.ProspectEntity
import com.example.data.model.ProspectStatus
import com.example.data.model.WhatsAppTemplateEntity
import com.example.ui.theme.BadgeDangerBg
import com.example.ui.theme.BadgeDangerFg
import com.example.ui.theme.BadgeInfoBg
import com.example.ui.theme.BadgeInfoFg
import com.example.ui.theme.BadgeNeutralBg
import com.example.ui.theme.BadgeNeutralFg
import com.example.ui.theme.BadgePurpleBg
import com.example.ui.theme.BadgePurpleFg
import com.example.ui.theme.BadgeSuccessBg
import com.example.ui.theme.BadgeSuccessFg
import com.example.ui.theme.BadgeWarningBg
import com.example.ui.theme.BadgeWarningFg
import com.example.ui.theme.WhatsAppGreen
import com.example.util.WhatsAppHelper

@Composable
fun StatusBadge(status: ProspectStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        ProspectStatus.NUEVO -> BadgeInfoBg to BadgeInfoFg
        ProspectStatus.CONTACTADO -> BadgePurpleBg to BadgePurpleFg
        ProspectStatus.CITA_AGENDADA -> BadgeWarningBg to BadgeWarningFg
        ProspectStatus.EN_TRAMITE -> Color(0xFFE0F2FE) to Color(0xFF0369A1)
        ProspectStatus.ESCRITURADO -> BadgeSuccessBg to BadgeSuccessFg
        ProspectStatus.NO_VIABLE -> BadgeNeutralBg to BadgeNeutralFg
    }
    CrmPillBadge(text = status.displayName, bgColor = bg, fgColor = fg, modifier = modifier)
}

@Composable
fun CreditSufficiencyBadge(sufficiency: CreditSufficiency, modifier: Modifier = Modifier) {
    val (bg, fg, icon) = when (sufficiency) {
        CreditSufficiency.SUFFICIENT -> Triple(BadgeSuccessBg, BadgeSuccessFg, Icons.Default.CheckCircle)
        CreditSufficiency.INSUFFICIENT -> Triple(BadgeDangerBg, BadgeDangerFg, Icons.Default.ErrorOutline)
        CreditSufficiency.TO_VERIFY -> Triple(BadgeWarningBg, BadgeWarningFg, Icons.Default.HelpOutline)
    }
    CrmPillBadge(
        text = sufficiency.shortLabel,
        bgColor = bg,
        fgColor = fg,
        icon = icon,
        modifier = modifier
    )
}

@Composable
fun TodayAppointmentBadge(modifier: Modifier = Modifier) {
    CrmPillBadge(
        text = "Cita hoy",
        bgColor = BadgeDangerBg,
        fgColor = BadgeDangerFg,
        icon = Icons.Default.CalendarToday,
        modifier = modifier
    )
}

@Composable
fun JointCreditBadge(modifier: Modifier = Modifier) {
    CrmPillBadge(
        text = "Mancomunado",
        bgColor = BadgeInfoBg,
        fgColor = BadgeInfoFg,
        icon = Icons.Default.People,
        modifier = modifier
    )
}

@Composable
fun CrmPillBadge(
    text: String,
    bgColor: Color,
    fgColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = fgColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatsAppTemplatePickerSheet(
    prospect: ProspectEntity,
    templates: List<WhatsAppTemplateEntity>,
    onDismiss: () -> Unit,
    onSendMessage: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTemplateId by remember { mutableStateOf<Long?>(templates.firstOrNull()?.id) }
    var messageText by remember {
        mutableStateOf(
            templates.firstOrNull()?.let { WhatsAppHelper.resolveTemplateVariables(it.messageBody, prospect) }
                ?: "Hola ${prospect.fullName}, te saluda tu asesor de Hogar es Vivir."
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(WhatsAppGreen.copy(alpha = 0.14f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = null,
                        tint = WhatsAppGreen
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Enviar WhatsApp",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${prospect.fullName} (${prospect.countryCode} ${prospect.phoneNumber})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Elige una plantilla rápida o redacta tu mensaje:",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (templates.isNotEmpty()) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 190.dp)
                ) {
                    items(templates, key = { it.id }) { template ->
                        val isSelected = selectedTemplateId == template.id
                        val resolved = WhatsAppHelper.resolveTemplateVariables(template.messageBody, prospect)
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) {
                                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                }
                            ),
                            border = if (isSelected) BorderStroke(1.5.dp, WhatsAppGreen) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedTemplateId = template.id
                                    messageText = resolved
                                }
                                .testTag("wa_template_option_${template.id}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = template.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = template.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WhatsAppGreen
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = resolved,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = messageText,
                onValueChange = {
                    messageText = it
                    selectedTemplateId = null
                },
                label = { Text("Mensaje a enviar") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("whatsapp_message_input")
            )

            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = { onSendMessage(messageText) },
                enabled = messageText.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WhatsAppGreen,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("confirm_send_whatsapp_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Abrir WhatsApp y enviar")
            }
        }
    }
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.testTag("confirm_delete_button")
            ) {
                Text("Eliminar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
