package com.shary.app.ui.screens.settings.variants.console

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shary.app.ui.screens.settings.contract.SettingsAction
import com.shary.app.ui.screens.settings.contract.SettingsActionLayout
import com.shary.app.ui.screens.settings.contract.SettingsActionUi
import com.shary.app.ui.screens.settings.contract.SettingsActionsRowUi
import com.shary.app.ui.screens.settings.contract.SettingsChoiceRowUi
import com.shary.app.ui.screens.settings.contract.SettingsNoteRowUi
import com.shary.app.ui.screens.settings.contract.SettingsNoteTone
import com.shary.app.ui.screens.settings.contract.SettingsRowUi
import com.shary.app.ui.screens.settings.contract.SettingsSecretRowUi
import com.shary.app.ui.screens.settings.contract.SettingsSectionTone
import com.shary.app.ui.screens.settings.contract.SettingsSectionUi
import com.shary.app.ui.screens.settings.contract.SettingsToggleRowUi
import com.shary.app.ui.screens.settings.contract.SettingsUiState
import com.shary.app.ui.theme.JetBrainsMonoFamily
import com.shary.app.ui.theme.OutfitFamily

private val Background = Color(0xFF0E1116)
private val Panel = Color(0xFF151A20)
private val Line = Color(0xFF262F3A)
private val TextPrimary = Color(0xFFE9EEF3)
private val Muted = Color(0xFF94A1AE)
private val Faint = Color(0xFF6D7A87)
private val Lime = Color(0xFFC8F24E)
private val LimeInk = Color(0xFF16210A)
private val Cyan = Color(0xFF5AD7E8)
private val Danger = Color(0xFFFF7A6B)

private val mono = TextStyle(
    fontFamily = JetBrainsMonoFamily,
    fontSize = 9.sp,
    letterSpacing = 0.9.sp
)

/**
 * Dark action-first settings console: numbered panels, explicit ON/OFF values,
 * and a single lime accent. The danger zone is isolated and always red, never
 * lime.
 */
@Composable
fun ConsoleSettingsScreen(
    state: SettingsUiState,
    onAction: (SettingsAction) -> Unit,
    labSlot: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
    ) {
        ConsoleHead(state = state, onAction = onAction)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            state.sections.forEachIndexed { index, section ->
                ConsoleSection(index = index, section = section, onAction = onAction)
                if (state.labSlotAfterSectionId == section.id) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "UI VARIANT LAB",
                            style = mono.copy(fontSize = 8.sp, letterSpacing = 0.8.sp),
                            color = Cyan
                        )
                        Spacer(Modifier.height(6.dp))
                        labSlot()
                    }
                }
            }
            Text(
                text = state.footerNote.uppercase(),
                style = mono.copy(fontSize = 8.sp, letterSpacing = 0.6.sp),
                color = Faint,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ConsoleHead(state: SettingsUiState, onAction: (SettingsAction) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable(role = Role.Button) { onAction(SettingsAction.Back) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Cyan,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("BACK", style = mono, color = Muted)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("LOCAL VAULT", style = mono.copy(fontSize = 8.sp), color = Cyan)
            Spacer(Modifier.width(6.dp))
            Text("·", style = mono.copy(fontSize = 8.sp), color = Faint)
            Spacer(Modifier.width(6.dp))
            Text(
                text = state.accountEmail.uppercase(),
                style = mono.copy(fontSize = 8.sp),
                color = Faint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = state.title,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 28.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        )
        Spacer(Modifier.height(2.dp))
        Text(text = state.subtitle.uppercase(), style = mono, color = Faint)
    }
}

@Composable
private fun ConsoleSection(
    index: Int,
    section: SettingsSectionUi,
    onAction: (SettingsAction) -> Unit
) {
    val danger = section.tone == SettingsSectionTone.DANGER
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = (index + 1).toString().padStart(2, '0'),
                style = mono.copy(fontSize = 8.sp),
                color = if (danger) Danger else Faint
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = consoleSectionTitle(section),
                style = mono.copy(fontSize = 8.sp),
                color = if (danger) Danger else Cyan,
                modifier = Modifier.weight(1f)
            )
            if (danger) {
                Text("DANGER ZONE", style = mono.copy(fontSize = 7.5.sp), color = Danger)
            }
        }
        Spacer(Modifier.height(6.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Panel, RoundedCornerShape(9.dp))
                .border(
                    width = 1.dp,
                    color = if (danger) Danger.copy(alpha = 0.5f) else Line,
                    shape = RoundedCornerShape(9.dp)
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            section.description?.let { description ->
                Text(
                    text = description,
                    style = TextStyle(
                        fontFamily = OutfitFamily,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = Muted
                    )
                )
                Spacer(Modifier.height(4.dp))
            }
            section.rows.forEachIndexed { rowIndex, row ->
                ConsoleRow(row = row, onAction = onAction)
                if (rowIndex != section.rows.lastIndex) {
                    HorizontalDivider(color = Line, thickness = 1.dp)
                }
            }
        }
    }
}

@Composable
private fun ConsoleRow(row: SettingsRowUi, onAction: (SettingsAction) -> Unit) {
    when (row) {
        is SettingsToggleRowUi -> ConsoleToggleRow(row = row, onAction = onAction)
        is SettingsChoiceRowUi -> ConsoleChoiceRow(row = row, onAction = onAction)
        is SettingsSecretRowUi -> Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Background, RoundedCornerShape(6.dp))
                .border(1.dp, Line, RoundedCornerShape(6.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text("SECRET", style = mono.copy(fontSize = 7.5.sp), color = Cyan)
            Spacer(Modifier.height(4.dp))
            SelectionContainer {
                Text(
                    text = row.value,
                    style = mono.copy(fontSize = 9.5.sp, letterSpacing = 0.3.sp),
                    color = Lime
                )
            }
        }
        is SettingsActionsRowUi -> ConsoleActionsRow(row = row, onAction = onAction)
        is SettingsNoteRowUi -> Text(
            text = row.text,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = if (row.tone == SettingsNoteTone.ERROR) Danger else Muted
            )
        )
    }
}

@Composable
private fun ConsoleToggleRow(
    row: SettingsToggleRowUi,
    onAction: (SettingsAction) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = row.title.uppercase(),
                    style = mono.copy(fontSize = 9.sp),
                    color = TextPrimary,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (row.checked) "ON" else "OFF",
                    style = mono.copy(fontSize = 8.sp),
                    color = if (row.checked) Lime else Faint
                )
            }
            if (row.subtitle.isNotBlank()) {
                Text(
                    text = row.subtitle,
                    style = TextStyle(
                        fontFamily = OutfitFamily,
                        fontSize = 11.5.sp,
                        lineHeight = 15.5.sp,
                        color = Muted
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            row.value?.let { value ->
                Spacer(Modifier.height(2.dp))
                Text(
                    text = value,
                    style = mono.copy(fontSize = 8.sp, letterSpacing = 0.4.sp),
                    color = Cyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Switch(
            checked = row.checked,
            onCheckedChange = { checked ->
                onAction(SettingsAction.SetToggle(row.toggle, checked))
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = LimeInk,
                checkedTrackColor = Lime,
                uncheckedThumbColor = Faint,
                uncheckedTrackColor = Line
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConsoleChoiceRow(
    row: SettingsChoiceRowUi,
    onAction: (SettingsAction) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = row.title.uppercase(),
            style = mono.copy(fontSize = 9.sp),
            color = TextPrimary
        )
        Text(
            text = row.subtitle,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 11.5.sp,
                lineHeight = 15.5.sp,
                color = Muted
            )
        )
        Spacer(Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            row.options.forEach { option ->
                ConsoleChip(
                    label = option.label,
                    selected = option.selected,
                    onClick = {
                        onAction(SettingsAction.SelectChoice(row.group, option.value))
                    }
                )
            }
        }
    }
}

@Composable
private fun ConsoleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .background(
                color = if (selected) Lime else Background,
                shape = RoundedCornerShape(7.dp)
            )
            .border(
                width = 1.dp,
                color = if (selected) Lime else Line,
                shape = RoundedCornerShape(7.dp)
            )
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick
            )
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (selected) "$label ●" else label,
            style = mono.copy(fontSize = 8.5.sp),
            color = if (selected) LimeInk else Muted
        )
    }
}

@Composable
private fun ConsoleActionsRow(
    row: SettingsActionsRowUi,
    onAction: (SettingsAction) -> Unit
) {
    when (row.layout) {
        SettingsActionLayout.ROW -> Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            row.actions.forEach { action ->
                ConsoleActionButton(
                    action = action,
                    onAction = onAction,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        SettingsActionLayout.STACK -> Column(
            modifier = Modifier.padding(vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            row.actions.forEach { action ->
                ConsoleActionButton(action = action, onAction = onAction)
            }
        }
    }
}

@Composable
private fun ConsoleActionButton(
    action: SettingsActionUi,
    onAction: (SettingsAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (action.destructive) Danger else Lime
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .background(
                color = if (action.destructive) Background else Panel,
                shape = RoundedCornerShape(8.dp)
            )
            .border(
                width = 1.dp,
                color = if (action.destructive) Danger else Lime.copy(alpha = 0.5f),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(enabled = action.enabled, role = Role.Button) {
                onAction(action.action)
            }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = action.label.uppercase(),
            style = mono.copy(fontSize = 8.5.sp),
            color = tint,
            maxLines = 2,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun consoleSectionTitle(section: SettingsSectionUi): String =
    section.title.ifBlank { "PREFERENCES" }.uppercase()
