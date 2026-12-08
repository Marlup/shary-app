package com.shary.app.ui.screens.summary.variants.console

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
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
import com.shary.app.ui.screens.summary.contract.SummaryAction
import com.shary.app.ui.screens.summary.contract.SummaryMethodUi
import com.shary.app.ui.screens.summary.contract.SummaryReviewKind
import com.shary.app.ui.screens.summary.contract.SummaryTone
import com.shary.app.ui.screens.summary.contract.SummaryUiState
import com.shary.app.ui.screens.summary.variants.summaryMethodGlyph
import com.shary.app.ui.screens.summary.variants.summaryToneGlyph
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
 * Dark action-first review layout: transport console with a match matrix, a
 * channel switch, and one lime send action.
 */
@Composable
fun ConsoleSummaryScreen(
    state: SummaryUiState,
    onAction: (SummaryAction) -> Unit,
    snackbarHost: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Background,
        topBar = { ConsoleHead(state, onAction) },
        bottomBar = {
            ConsoleSendBar(
                label = state.primaryAction.label,
                enabled = state.primaryAction.enabled,
                onBack = { onAction(SummaryAction.BackRequested) },
                onSend = { onAction(SummaryAction.PrimaryClicked) }
            )
        },
        snackbarHost = snackbarHost
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ConsoleMatchPanel(state, onAction)
            ConsoleMetaGrid(state)
            ConsoleFlag(state)
            ConsoleChannels(state, onAction)
            state.delivery?.let { delivery ->
                ConsolePanel {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = delivery.sectionLabel.uppercase(),
                            style = mono.copy(color = Faint),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${summaryToneGlyph(delivery.tone)} ${delivery.statusLabel.uppercase()}",
                            style = mono.copy(color = delivery.tone.consoleInk())
                        )
                    }
                    delivery.outcomes.forEach { outcome ->
                        ConsoleKv(
                            key = outcome.address,
                            value = outcome.label,
                            valueColor = outcome.tone.consoleInk()
                        )
                    }
                }
            }
            state.handoff?.let { handoff ->
                ConsolePanel {
                    Text(
                        text = "${handoff.sectionLabel.uppercase()} · ${handoff.statusLabel.uppercase()}",
                        style = mono.copy(color = handoff.tone.consoleInk())
                    )
                    Text(
                        text = handoff.message,
                        style = TextStyle(
                            fontFamily = OutfitFamily,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            color = Muted
                        )
                    )
                }
            }
            Text(
                text = state.privacy.methodDescription.uppercase(),
                style = mono.copy(fontSize = 8.sp, letterSpacing = 0.6.sp),
                color = Faint,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ConsoleHead(state: SummaryUiState, onAction: (SummaryAction) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Background)
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable(role = Role.Button) { onAction(SummaryAction.BackRequested) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Cyan,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("BACK", style = mono.copy(color = Muted))
            }
        }
        Text(
            text = "REVIEW · ${state.kind.consoleLabel()}",
            style = mono.copy(fontSize = 8.sp, color = Cyan)
        )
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
        Text(
            text = state.subtitle.uppercase(),
            style = mono.copy(color = Faint)
        )
    }
}

@Composable
private fun ConsoleMatchPanel(state: SummaryUiState, onAction: (SummaryAction) -> Unit) {
    ConsolePanel {
        if (!state.hasRows) {
            Text(
                text = state.emptyFieldsLabel.uppercase(),
                style = mono.copy(color = Faint)
            )
        } else {
            state.rows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 38.dp)
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = row.key,
                        style = mono.copy(color = Muted),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = row.valueDisplay,
                        style = mono.copy(fontSize = 9.5.sp, color = TextPrimary),
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1.3f)
                    )
                }
            }
        }
        if (state.sensitive.locked) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .border(1.dp, Lime, RoundedCornerShape(9.dp))
                    .clickable { onAction(SummaryAction.UnlockSensitiveRequested) }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = state.sensitive.unlockLabel.uppercase(),
                    style = mono.copy(color = Lime),
                    modifier = Modifier.weight(1f)
                )
                Text("LOCKED", style = mono.copy(fontSize = 8.sp, color = Faint))
            }
        }
    }
}

@Composable
private fun ConsoleMetaGrid(state: SummaryUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ConsoleCell(
            label = "RECIPIENTS",
            value = if (state.hasRecipients) {
                state.recipients.joinToString(", ") { it.name }
            } else {
                state.emptyRecipientsLabel
            },
            modifier = Modifier.weight(1.4f)
        )
        ConsoleCell(
            label = "CHANNEL",
            value = state.methods.firstOrNull { it.selected }?.title?.uppercase().orEmpty(),
            modifier = Modifier.weight(0.8f)
        )
    }
}

@Composable
private fun ConsoleCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(Panel, RoundedCornerShape(9.dp))
            .border(1.dp, Line, RoundedCornerShape(9.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(label, style = mono.copy(fontSize = 8.sp, color = Faint))
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            ),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ConsoleFlag(state: SummaryUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0x14C8F24E), RoundedCornerShape(9.dp))
            .border(1.dp, Color(0xFF46551F), RoundedCornerShape(9.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = state.privacy.disclosure,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = Color(0xFFD6E8A8)
            )
        )
        state.cloudNotice?.let { notice ->
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${summaryToneGlyph(SummaryTone.INFO)} ${notice.uppercase()}",
                style = mono.copy(fontSize = 8.5.sp, color = Cyan)
            )
        }
        state.privacy.sensitiveWarning?.let { warning ->
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${summaryToneGlyph(SummaryTone.DANGER)} ${warning.uppercase()}",
                style = mono.copy(fontSize = 8.5.sp, color = Danger)
            )
        }
    }
}

@Composable
private fun ConsoleChannels(state: SummaryUiState, onAction: (SummaryAction) -> Unit) {
    ConsolePanel {
        Text("DELIVERY", style = mono.copy(color = Faint))
        state.methods.forEach { method ->
            ConsoleMethodRow(method = method, onAction = onAction)
        }
    }
}

@Composable
private fun ConsoleMethodRow(method: SummaryMethodUi, onAction: (SummaryAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable {
                if (method.enabled) {
                    onAction(SummaryAction.MethodSelected(method.kind))
                } else {
                    onAction(SummaryAction.DisabledMethodClicked(method.kind))
                }
            }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = summaryMethodGlyph(method.kind),
            style = mono.copy(fontSize = 13.sp),
            color = if (method.selected) Lime else Faint
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = method.title.uppercase(),
                style = mono.copy(fontSize = 10.sp, color = if (method.enabled) TextPrimary else Faint)
            )
            Text(
                text = method.description,
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 11.5.sp,
                    color = if (method.enabled) Muted else Faint
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = when {
                method.selected -> "● SELECTED"
                !method.enabled -> "BLOCKED"
                else -> "AVAILABLE"
            },
            style = mono.copy(fontSize = 8.sp),
            color = when {
                method.selected -> Lime
                !method.enabled -> Danger
                else -> Faint
            }
        )
    }
}

@Composable
private fun ConsoleSendBar(
    label: String,
    enabled: Boolean,
    onBack: () -> Unit,
    onSend: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Background)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(0.34f)
                .heightIn(min = 52.dp)
                .border(1.dp, Line, RoundedCornerShape(9.dp))
                .clickable(role = Role.Button, onClick = onBack),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("BACK", style = mono.copy(color = Muted))
        }
        Row(
            modifier = Modifier
                .weight(0.66f)
                .heightIn(min = 52.dp)
                .background(
                    if (enabled) Lime else Lime.copy(alpha = 0.35f),
                    RoundedCornerShape(9.dp)
                )
                .clickable(enabled = enabled, role = Role.Button, onClick = onSend)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label.uppercase(),
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = LimeInk,
                    textAlign = TextAlign.Center
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ConsolePanel(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(9.dp))
            .border(1.dp, Line, RoundedCornerShape(9.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        content = content
    )
}

@Composable
private fun ConsoleKv(key: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 30.dp)
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = key,
            style = mono.copy(color = Muted),
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = value.uppercase(),
            style = mono.copy(fontSize = 8.5.sp, color = valueColor),
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

private fun SummaryReviewKind.consoleLabel(): String = when (this) {
    SummaryReviewKind.FIELD_VALUES -> "FIELD VALUES"
    SummaryReviewKind.REQUESTED_KEYS -> "REQUESTED KEYS"
}

private fun SummaryTone.consoleInk(): Color = when (this) {
    SummaryTone.SUCCESS -> Lime
    SummaryTone.WARNING -> Color(0xFFE8C56B)
    SummaryTone.DANGER -> Danger
    SummaryTone.INFO -> Cyan
    SummaryTone.NEUTRAL -> Muted
}
