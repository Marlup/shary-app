package com.shary.app.ui.screens.settings.variants.baseline

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shary.app.ui.components.SharySoftButton
import com.shary.app.ui.components.SharyTopBar
import com.shary.app.ui.screens.settings.contract.SettingsAction
import com.shary.app.ui.screens.settings.contract.SettingsActionLayout
import com.shary.app.ui.screens.settings.contract.SettingsActionUi
import com.shary.app.ui.screens.settings.contract.SettingsActionsRowUi
import com.shary.app.ui.screens.settings.contract.SettingsChoiceRowUi
import com.shary.app.ui.screens.settings.contract.SettingsNoteRowUi
import com.shary.app.ui.screens.settings.contract.SettingsNoteTone
import com.shary.app.ui.screens.settings.contract.SettingsRowUi
import com.shary.app.ui.screens.settings.contract.SettingsSecretRowUi
import com.shary.app.ui.screens.settings.contract.SettingsSectionUi
import com.shary.app.ui.screens.settings.contract.SettingsToggleRowUi
import com.shary.app.ui.screens.settings.contract.SettingsUiState
import com.shary.app.ui.theme.SurfaceMid
import com.shary.app.ui.theme.TextMuted
import com.shary.app.ui.theme.Violet50
import com.shary.app.ui.theme.Violet800

/**
 * The current production Settings layout, now expressed through the neutral
 * contract.
 *
 * Keep this visually and behaviourally identical to the pre-variant screen:
 * same surfaces, spacing, typography, chips, and button order. Only the host
 * slot for the debug variant lab is injected from outside.
 */
@Composable
fun BaselineSettingsScreen(
    state: SettingsUiState,
    onAction: (SettingsAction) -> Unit,
    labSlot: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Violet50)
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            SharyTopBar(
                title = state.title,
                subtitle = state.subtitle,
                navigationIcon = {
                    Box(
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .background(
                                Color.White.copy(alpha = 0.2f),
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onAction(SettingsAction.Back) }
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            state.sections.forEach { section ->
                if (section.id == PREFERENCES_SECTION_ID) {
                    BaselinePreferencesCard(section = section, onAction = onAction)
                } else {
                    BaselineSectionCard(section = section, onAction = onAction)
                }
                if (state.labSlotAfterSectionId == section.id) {
                    Text(
                        text = "UI variant lab",
                        style = MaterialTheme.typography.titleMedium
                    )
                    labSlot()
                }
            }

            Text(
                text = state.footerNote,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}

private const val PREFERENCES_SECTION_ID = "preferences"

@Composable
private fun BaselineSectionCard(
    section: SettingsSectionUi,
    onAction: (SettingsAction) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceMid
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (section.title.isNotBlank()) {
                Text(
                    text = section.title,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            section.description?.let { description ->
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            section.rows.forEach { row ->
                BaselineSectionRow(row = row, onAction = onAction)
            }
        }
    }
}

@Composable
private fun BaselineSectionRow(
    row: SettingsRowUi,
    onAction: (SettingsAction) -> Unit
) {
    when (row) {
        is SettingsActionsRowUi -> BaselineActionsRow(row = row, onAction = onAction)
        is SettingsNoteRowUi -> BaselineNoteRow(row)
        is SettingsSecretRowUi -> SelectionContainer {
            Text(
                text = row.value,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace
            )
        }
        is SettingsToggleRowUi -> BaselineToggleRow(row = row, onAction = onAction)
        is SettingsChoiceRowUi -> BaselineChoiceRow(row = row, onAction = onAction)
    }
}

@Composable
private fun BaselinePreferencesCard(
    section: SettingsSectionUi,
    onAction: (SettingsAction) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceMid
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (section.title.isNotBlank()) {
                Text(
                    text = section.title,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                )
            }
            section.rows.forEachIndexed { index, row ->
                when (row) {
                    is SettingsToggleRowUi -> BaselinePreferenceRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        BaselineToggleRow(row = row, onAction = onAction)
                    }
                    is SettingsChoiceRowUi -> BaselinePreferenceRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        BaselineChoiceRow(row = row, onAction = onAction)
                    }
                    else -> BaselineSectionRow(row = row, onAction = onAction)
                }
                if (index != section.rows.lastIndex) {
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun BaselinePreferenceRow(
    modifier: Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        content()
    }
}

@Composable
private fun BaselineToggleRow(
    row: SettingsToggleRowUi,
    onAction: (SettingsAction) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = row.title,
                style = MaterialTheme.typography.bodyLarge
            )
            if (row.subtitle.isNotBlank()) {
                Text(
                    text = row.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (row.value != null) {
            Column(horizontalAlignment = Alignment.End) {
                SelectionContainer {
                    Text(
                        text = row.value,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Switch(
                    checked = row.checked,
                    onCheckedChange = { checked ->
                        onAction(SettingsAction.SetToggle(row.toggle, checked))
                    }
                )
            }
        } else {
            Switch(
                checked = row.checked,
                onCheckedChange = { checked ->
                    onAction(SettingsAction.SetToggle(row.toggle, checked))
                }
            )
        }
    }
}

@Composable
private fun BaselineChoiceRow(
    row: SettingsChoiceRowUi,
    onAction: (SettingsAction) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = row.title,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = row.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            row.options.forEach { option ->
                FilterChip(
                    selected = option.selected,
                    onClick = {
                        onAction(SettingsAction.SelectChoice(row.group, option.value))
                    },
                    label = { Text(option.label) },
                    modifier = Modifier.semantics {
                        stateDescription = if (option.selected) {
                            "Selected"
                        } else {
                            "Not selected"
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun BaselineActionsRow(
    row: SettingsActionsRowUi,
    onAction: (SettingsAction) -> Unit
) {
    when (row.layout) {
        SettingsActionLayout.ROW -> Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            row.actions.forEach { action ->
                BaselineActionButton(
                    action = action,
                    onAction = onAction,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        SettingsActionLayout.STACK -> Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            row.actions.forEach { action ->
                BaselineActionButton(action = action, onAction = onAction)
            }
        }
    }
}

@Composable
private fun BaselineActionButton(
    action: SettingsActionUi,
    onAction: (SettingsAction) -> Unit,
    modifier: Modifier = Modifier
) {
    SharySoftButton(
        text = action.label,
        onClick = { onAction(action.action) },
        enabled = action.enabled,
        modifier = modifier,
        contentColor = if (action.destructive) {
            MaterialTheme.colorScheme.error
        } else {
            Violet800
        }
    )
}

@Composable
private fun BaselineNoteRow(row: SettingsNoteRowUi) {
    Text(
        text = row.text,
        style = MaterialTheme.typography.bodySmall,
        color = when (row.tone) {
            SettingsNoteTone.ERROR -> MaterialTheme.colorScheme.error
            SettingsNoteTone.MUTED -> MaterialTheme.colorScheme.onSurfaceVariant
        }
    )
}
