package com.shary.app.ui.screens.settings.variants.ledger

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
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

private val Paper = Color(0xFFF7F6F2)
private val Ink = Color(0xFF131619)
private val Muted = Color(0xFF6E6C64)
private val Faint = Color(0xFF98958C)
private val Line = Color(0xFFDDD9CF)
private val LineStrong = Color(0xFFC8C3B6)
private val Accent = Color(0xFF0F5C4A)
private val AccentSoft = Color(0xFFE4F0EA)
private val Danger = Color(0xFF9A3C1C)

private val mono = TextStyle(
    fontFamily = JetBrainsMonoFamily,
    fontSize = 9.5.sp,
    letterSpacing = 0.7.sp
)

/**
 * Density-first settings index: labelled groups, key/value rows, and a single
 * green accent for the active state. Destructive work is isolated last and uses
 * a red border plus an explicit DANGER ZONE label.
 */
@Composable
fun LedgerSettingsScreen(
    state: SettingsUiState,
    onAction: (SettingsAction) -> Unit,
    labSlot: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Paper)
    ) {
        LedgerHead(state = state, onAction = onAction)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            state.sections.forEachIndexed { index, section ->
                LedgerSection(
                    index = index,
                    section = section,
                    onAction = onAction
                )
                if (state.labSlotAfterSectionId == section.id) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "UI VARIANT LAB",
                            style = mono.copy(fontSize = 9.sp),
                            color = Faint
                        )
                        Spacer(Modifier.height(6.dp))
                        labSlot()
                    }
                }
            }
            Text(
                text = state.footerNote.uppercase(),
                style = mono.copy(fontSize = 8.sp, letterSpacing = 0.5.sp),
                color = Faint,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun LedgerHead(state: SettingsUiState, onAction: (SettingsAction) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable(role = Role.Button) { onAction(SettingsAction.Back) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Ink,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("BACK", style = mono, color = Muted)
            }
            Spacer(Modifier.weight(1f))
            Text("SETTINGS", style = mono, color = Faint)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = state.title,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 26.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.SemiBold,
                color = Ink
            )
        )
        Spacer(Modifier.height(4.dp))
        Text(text = state.subtitle.uppercase(), style = mono, color = Muted)
        Spacer(Modifier.height(4.dp))
        Text(
            text = state.accountEmail,
            style = mono.copy(fontSize = 9.sp),
            color = Accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = LineStrong, thickness = 1.dp)
    }
}

@Composable
private fun LedgerSection(
    index: Int,
    section: SettingsSectionUi,
    onAction: (SettingsAction) -> Unit
) {
    val danger = section.tone == SettingsSectionTone.DANGER
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = (index + 1).toString().padStart(2, '0'),
                style = mono.copy(fontSize = 8.5.sp),
                color = if (danger) Danger else Faint
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = ledgerSectionTitle(section),
                style = mono.copy(fontSize = 9.sp),
                color = if (danger) Danger else Faint,
                modifier = Modifier.weight(1f)
            )
            if (danger) {
                Text("DANGER ZONE", style = mono.copy(fontSize = 8.sp), color = Danger)
            }
        }
        Spacer(Modifier.height(6.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(8.dp))
                .border(
                    width = 1.dp,
                    color = if (danger) Danger else Line,
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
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
                Spacer(Modifier.height(6.dp))
            }
            section.rows.forEachIndexed { rowIndex, row ->
                LedgerRow(row = row, onAction = onAction)
                if (rowIndex != section.rows.lastIndex) {
                    HorizontalDivider(color = Line, thickness = 1.dp)
                }
            }
        }
    }
}

@Composable
private fun LedgerRow(row: SettingsRowUi, onAction: (SettingsAction) -> Unit) {
    when (row) {
        is SettingsToggleRowUi -> LedgerToggleRow(row = row, onAction = onAction)
        is SettingsChoiceRowUi -> LedgerChoiceRow(row = row, onAction = onAction)
        is SettingsSecretRowUi -> Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AccentSoft, RoundedCornerShape(6.dp))
                .border(1.dp, Accent, RoundedCornerShape(6.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text("SECRET", style = mono.copy(fontSize = 8.sp), color = Accent)
            Spacer(Modifier.height(4.dp))
            SelectionContainer {
                Text(
                    text = row.value,
                    style = mono.copy(fontSize = 10.sp, letterSpacing = 0.3.sp),
                    color = Ink
                )
            }
        }
        is SettingsActionsRowUi -> LedgerActionsRow(row = row, onAction = onAction)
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
private fun LedgerToggleRow(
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
                    style = mono.copy(fontSize = 9.5.sp),
                    color = Ink,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (row.checked) "ON" else "OFF",
                    style = mono.copy(fontSize = 8.sp),
                    color = if (row.checked) Accent else Faint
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
                    style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.4.sp),
                    color = Accent,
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
                checkedThumbColor = Color.White,
                checkedTrackColor = Accent,
                uncheckedThumbColor = Faint,
                uncheckedTrackColor = Line
            )
        )
    }
}

@Composable
private fun LedgerChoiceRow(
    row: SettingsChoiceRowUi,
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
            Text(
                text = row.title.uppercase(),
                style = mono.copy(fontSize = 9.5.sp),
                color = Ink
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
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            row.options.forEach { option ->
                Row(
                    modifier = Modifier
                        .widthIn(min = 96.dp)
                        .heightIn(min = 48.dp)
                        .selectable(
                            selected = option.selected,
                            role = Role.RadioButton,
                            onClick = {
                                onAction(
                                    SettingsAction.SelectChoice(row.group, option.value)
                                )
                            }
                        )
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (option.selected) "●" else "○",
                        style = mono.copy(fontSize = 9.sp),
                        color = if (option.selected) Accent else Faint
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = option.label.uppercase(),
                        style = mono.copy(fontSize = 9.sp),
                        color = if (option.selected) Ink else Muted
                    )
                }
            }
        }
    }
}

@Composable
private fun LedgerActionsRow(
    row: SettingsActionsRowUi,
    onAction: (SettingsAction) -> Unit
) {
    when (row.layout) {
        SettingsActionLayout.ROW -> Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            row.actions.forEach { action ->
                LedgerActionButton(
                    action = action,
                    onAction = onAction,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        SettingsActionLayout.STACK -> Column(
            modifier = Modifier.padding(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            row.actions.forEach { action ->
                LedgerActionButton(action = action, onAction = onAction)
            }
        }
    }
}

@Composable
private fun LedgerActionButton(
    action: SettingsActionUi,
    onAction: (SettingsAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (action.destructive) Danger else Accent
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .border(1.dp, if (action.destructive) Danger else LineStrong, RoundedCornerShape(8.dp))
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

private fun ledgerSectionTitle(section: SettingsSectionUi): String =
    section.title.ifBlank { "PREFERENCES" }.uppercase()
