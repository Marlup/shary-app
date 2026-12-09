package com.shary.app.ui.screens.settings.variants.canvas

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
import androidx.compose.ui.text.font.FontFamily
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

private val Ivory = Color(0xFFFBF7F0)
private val Card = Color(0xFFFFFDF9)
private val Ink = Color(0xFF26201B)
private val Muted = Color(0xFF7A6F63)
private val Faint = Color(0xFFA79C8E)
private val Line = Color(0xFFE7DED2)
private val Terracotta = Color(0xFFB4522F)
private val TerracottaSoft = Color(0xFFF7E9E1)
private val Teal = Color(0xFF2F6F68)
private val Danger = Color(0xFFA33126)

private val serif = FontFamily.Serif

private val mono = TextStyle(
    fontFamily = JetBrainsMonoFamily,
    fontSize = 9.5.sp,
    letterSpacing = 0.5.sp
)

/**
 * Warm record-style settings layout: ivory surfaces, serif group headings, and
 * a single terracotta action. Destructive work is isolated in its own card.
 */
@Composable
fun CanvasSettingsScreen(
    state: SettingsUiState,
    onAction: (SettingsAction) -> Unit,
    labSlot: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Ivory)
    ) {
        CanvasHead(state = state, onAction = onAction)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            state.sections.forEach { section ->
                CanvasSection(section = section, onAction = onAction)
                if (state.labSlotAfterSectionId == section.id) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "UI variant lab",
                            style = TextStyle(
                                fontFamily = serif,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Ink
                            )
                        )
                        Spacer(Modifier.height(8.dp))
                        labSlot()
                    }
                }
            }
            Text(
                text = state.footerNote,
                style = TextStyle(
                    fontFamily = serif,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = Faint
                ),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CanvasHead(state: SettingsUiState, onAction: (SettingsAction) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp)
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
                    tint = Ink,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Back",
                    style = TextStyle(
                        fontFamily = OutfitFamily,
                        fontSize = 12.sp,
                        color = Muted
                    )
                )
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = state.title,
            style = TextStyle(
                fontFamily = serif,
                fontSize = 30.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.SemiBold,
                color = Ink
            )
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = state.accountEmail,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 12.sp,
                color = Muted
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CanvasSection(
    section: SettingsSectionUi,
    onAction: (SettingsAction) -> Unit
) {
    val danger = section.tone == SettingsSectionTone.DANGER
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = canvasSectionTitle(section),
            style = TextStyle(
                fontFamily = serif,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (danger) Danger else Ink
            )
        )
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Card, RoundedCornerShape(16.dp))
                .border(
                    width = 1.dp,
                    color = if (danger) Danger.copy(alpha = 0.45f) else Line,
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            section.description?.let { description ->
                Text(
                    text = description,
                    style = TextStyle(
                        fontFamily = OutfitFamily,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = Muted
                    )
                )
                Spacer(Modifier.height(4.dp))
            }
            section.rows.forEachIndexed { index, row ->
                CanvasRow(row = row, onAction = onAction)
                if (index != section.rows.lastIndex) {
                    HorizontalDivider(color = Line, thickness = 1.dp)
                }
            }
        }
    }
}

@Composable
private fun CanvasRow(row: SettingsRowUi, onAction: (SettingsAction) -> Unit) {
    when (row) {
        is SettingsToggleRowUi -> CanvasToggleRow(row = row, onAction = onAction)
        is SettingsChoiceRowUi -> CanvasChoiceRow(row = row, onAction = onAction)
        is SettingsSecretRowUi -> Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(TerracottaSoft, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Recovery secret",
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 10.sp,
                    letterSpacing = 0.8.sp,
                    color = Terracotta
                )
            )
            Spacer(Modifier.height(4.dp))
            SelectionContainer {
                Text(
                    text = row.value,
                    style = mono.copy(fontSize = 10.sp),
                    color = Ink
                )
            }
        }
        is SettingsActionsRowUi -> CanvasActionsRow(row = row, onAction = onAction)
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
private fun CanvasToggleRow(
    row: SettingsToggleRowUi,
    onAction: (SettingsAction) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = row.title,
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Ink
                )
            )
            if (row.subtitle.isNotBlank()) {
                Text(
                    text = row.subtitle,
                    style = TextStyle(
                        fontFamily = OutfitFamily,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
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
                    style = mono,
                    color = Teal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = row.checked,
            onCheckedChange = { checked ->
                onAction(SettingsAction.SetToggle(row.toggle, checked))
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Terracotta,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Faint
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CanvasChoiceRow(
    row: SettingsChoiceRowUi,
    onAction: (SettingsAction) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
    ) {
        Text(
            text = row.title,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Ink
            )
        )
        Text(
            text = row.subtitle,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = Muted
            )
        )
        Spacer(Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            row.options.forEach { option ->
                CanvasChip(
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
private fun CanvasChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .background(
                color = if (selected) TerracottaSoft else Card,
                shape = RoundedCornerShape(24.dp)
            )
            .border(
                width = 1.dp,
                color = if (selected) Terracotta else Line,
                shape = RoundedCornerShape(24.dp)
            )
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick
            )
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (selected) "✓ $label" else label,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) Terracotta else Muted
            )
        )
    }
}

@Composable
private fun CanvasActionsRow(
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
                CanvasActionButton(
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
                CanvasActionButton(action = action, onAction = onAction)
            }
        }
    }
}

@Composable
private fun CanvasActionButton(
    action: SettingsActionUi,
    onAction: (SettingsAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (action.destructive) Danger else Terracotta
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .background(
                color = if (action.destructive) Card else TerracottaSoft,
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.dp,
                color = if (action.destructive) Danger else Terracotta.copy(alpha = 0.35f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(enabled = action.enabled, role = Role.Button) {
                onAction(action.action)
            }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = action.label,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = tint,
                textAlign = TextAlign.Center
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun canvasSectionTitle(section: SettingsSectionUi): String =
    when {
        section.title.isNotBlank() -> section.title
        section.tone == SettingsSectionTone.DANGER -> "Danger zone"
        else -> "Preferences"
    }
