package com.shary.app.ui.screens.summary.variants.ledger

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
import androidx.compose.material3.HorizontalDivider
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
import com.shary.app.ui.screens.summary.contract.SummaryTone
import com.shary.app.ui.screens.summary.contract.SummaryUiState
import com.shary.app.ui.screens.summary.variants.summaryMethodGlyph
import com.shary.app.ui.screens.summary.variants.summaryRecipientMonogram
import com.shary.app.ui.screens.summary.variants.summaryToneGlyph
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
    fontSize = 10.sp,
    letterSpacing = 0.8.sp
)

/**
 * Density-first review layout: a receipt written before the fact. Recipient,
 * channel, exact fields, and an honest disclosure sit above a sticky send bar.
 */
@Composable
fun LedgerSummaryScreen(
    state: SummaryUiState,
    onAction: (SummaryAction) -> Unit,
    snackbarHost: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Paper,
        topBar = { LedgerHead(state, onAction) },
        bottomBar = {
            LedgerSendBar(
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LedgerRecipients(state)
            LedgerFields(state, onAction)
            LedgerChannels(state, onAction)
            state.delivery?.let { delivery ->
                LedgerPanel(
                    label = delivery.sectionLabel.uppercase(),
                    borderColor = when (delivery.tone) {
                        SummaryTone.SUCCESS -> Accent
                        SummaryTone.WARNING -> LineStrong
                        SummaryTone.DANGER -> Danger
                        else -> Line
                    }
                ) {
                    Text(
                        text = "${summaryToneGlyph(delivery.tone)} ${delivery.statusLabel.uppercase()}",
                        style = mono.copy(color = delivery.tone.ink(), fontSize = 11.sp),
                        fontWeight = FontWeight.SemiBold
                    )
                    delivery.outcomes.forEach { outcome ->
                        LedgerKvRow(
                            key = outcome.address,
                            value = outcome.label,
                            valueColor = outcome.tone.ink()
                        )
                    }
                }
            }
            state.handoff?.let { handoff ->
                LedgerPanel(
                    label = handoff.sectionLabel.uppercase(),
                    borderColor = if (handoff.tone == SummaryTone.DANGER) Danger else Line
                ) {
                    Text(
                        text = "${summaryToneGlyph(handoff.tone)} ${handoff.statusLabel.uppercase()}",
                        style = mono.copy(color = handoff.tone.ink(), fontSize = 11.sp),
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = handoff.message,
                        style = TextStyle(
                            fontFamily = OutfitFamily,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = Muted
                        )
                    )
                }
            }
            Text(
                text = state.privacy.methodDescription.uppercase(),
                style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.5.sp),
                color = Faint,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun LedgerHead(state: SummaryUiState, onAction: (SummaryAction) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Paper)
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp)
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
                    tint = Ink,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("BACK", style = mono.copy(fontSize = 9.sp), color = Muted)
            }
            Spacer(Modifier.weight(1f))
            Text("REVIEW", style = mono, color = Faint)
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
        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = LineStrong, thickness = 1.dp)
    }
}

@Composable
private fun LedgerRecipients(state: SummaryUiState) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(state.recipientsLabel.uppercase(), style = mono, color = Faint)
        Spacer(Modifier.height(6.dp))
        if (!state.hasRecipients) {
            Text(state.emptyRecipientsLabel, style = bodyText(), color = Muted)
        } else {
            state.recipients.forEachIndexed { index, recipient ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = summaryRecipientMonogram(recipient.name, recipient.address),
                        style = mono.copy(fontSize = 11.sp, color = Accent),
                        modifier = Modifier
                            .background(AccentSoft, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = recipient.name,
                            style = bodyText().copy(fontWeight = FontWeight.Medium),
                            color = Ink
                        )
                        Text(text = recipient.address, style = mono, color = Muted)
                    }
                }
                if (index != state.recipients.lastIndex) {
                    HorizontalDivider(color = Line, thickness = 1.dp)
                }
            }
        }
    }
}

@Composable
private fun LedgerFields(state: SummaryUiState, onAction: (SummaryAction) -> Unit) {
    LedgerPanel(label = state.fieldsLabel.uppercase()) {
        if (!state.hasRows) {
            Text(state.emptyFieldsLabel, style = bodyText(), color = Muted)
        } else {
            state.rows.forEachIndexed { index, row ->
                LedgerKvRow(
                    key = row.key,
                    value = row.valueDisplay,
                    valueColor = Ink,
                    keySuffix = if (row.isSensitive) " · SENSITIVE" else ""
                )
                if (index != state.rows.lastIndex) {
                    HorizontalDivider(color = Line, thickness = 1.dp)
                }
            }
        }
        if (state.sensitive.locked) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .border(1.dp, Accent, RoundedCornerShape(8.dp))
                    .clickable { onAction(SummaryAction.UnlockSensitiveRequested) }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = state.sensitive.unlockLabel.uppercase(),
                    style = mono.copy(fontSize = 9.sp),
                    color = Accent,
                    modifier = Modifier.weight(1f)
                )
                Text("LOCKED", style = mono.copy(fontSize = 8.sp), color = Faint)
            }
        }
    }
}

@Composable
private fun LedgerChannels(state: SummaryUiState, onAction: (SummaryAction) -> Unit) {
    LedgerPanel(label = "CHANNEL") {
        state.methods.forEachIndexed { index, method ->
            LedgerMethodRow(method = method, onAction = onAction)
            if (index != state.methods.lastIndex) {
                HorizontalDivider(color = Line, thickness = 1.dp)
            }
        }
        state.cloudNotice?.let { notice ->
            Spacer(Modifier.height(8.dp))
            Text(
                text = notice.uppercase(),
                style = mono.copy(fontSize = 9.sp),
                color = Faint
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = state.privacy.disclosure,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = Muted
            )
        )
        state.privacy.sensitiveWarning?.let { warning ->
            Spacer(Modifier.height(8.dp))
            Text(
                text = "${summaryToneGlyph(SummaryTone.DANGER)} $warning",
                style = mono.copy(fontSize = 9.sp),
                color = Danger
            )
        }
    }
}

@Composable
private fun LedgerMethodRow(method: SummaryMethodUi, onAction: (SummaryAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable {
                if (method.enabled) {
                    onAction(SummaryAction.MethodSelected(method.kind))
                } else {
                    onAction(SummaryAction.DisabledMethodClicked(method.kind))
                }
            }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = summaryMethodGlyph(method.kind),
            style = mono.copy(fontSize = 13.sp),
            color = if (method.selected) Accent else Muted
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = method.title.uppercase(),
                style = mono.copy(fontSize = 10.sp),
                color = if (method.enabled) Ink else Faint
            )
            Text(
                text = method.description,
                style = bodyText(fontSize = 11.5.sp),
                color = if (method.enabled) Muted else Faint,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = when {
                method.selected -> "● SELECTED"
                !method.enabled -> "BLOCKED"
                else -> "○"
            },
            style = mono.copy(fontSize = 8.5.sp),
            color = when {
                method.selected -> Accent
                !method.enabled -> Danger
                else -> Faint
            }
        )
    }
}

@Composable
private fun LedgerSendBar(
    label: String,
    enabled: Boolean,
    onBack: () -> Unit,
    onSend: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Paper)
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        HorizontalDivider(color = LineStrong, thickness = 1.dp)
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(0.34f)
                    .heightIn(min = 52.dp)
                    .border(1.dp, LineStrong, RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button, onClick = onBack),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("BACK", style = mono.copy(fontSize = 9.sp), color = Muted)
            }
            Row(
                modifier = Modifier
                    .weight(0.66f)
                    .heightIn(min = 52.dp)
                    .background(
                        if (enabled) Accent else Accent.copy(alpha = 0.35f),
                        RoundedCornerShape(8.dp)
                    )
                    .clickable(enabled = enabled, role = Role.Button, onClick = onSend)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label.uppercase(),
                    style = mono.copy(fontSize = 9.5.sp),
                    color = Color.White,
                    maxLines = 2,
                    textAlign = TextAlign.Center,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun LedgerPanel(
    label: String,
    borderColor: Color = Line,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = mono, color = Faint)
        Spacer(Modifier.height(6.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(8.dp))
                .border(1.dp, borderColor, RoundedCornerShape(8.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            content = content
        )
    }
}

@Composable
private fun LedgerKvRow(
    key: String,
    value: String,
    valueColor: Color,
    keySuffix: String = ""
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 34.dp)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = key.uppercase() + keySuffix,
            style = mono.copy(fontSize = 9.sp),
            color = Muted,
            modifier = Modifier.weight(0.9f)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = value,
            style = mono.copy(fontSize = 10.sp, letterSpacing = 0.3.sp),
            color = valueColor,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.4f)
        )
    }
}

private fun bodyText(fontSize: androidx.compose.ui.unit.TextUnit = 13.sp) = TextStyle(
    fontFamily = OutfitFamily,
    fontSize = fontSize,
    lineHeight = fontSize * 1.35f,
    color = Ink
)

private fun SummaryTone.ink(): Color = when (this) {
    SummaryTone.SUCCESS -> Accent
    SummaryTone.WARNING -> Color(0xFF7A5A12)
    SummaryTone.DANGER -> Danger
    SummaryTone.INFO -> Color(0xFF2B4E6B)
    SummaryTone.NEUTRAL -> Muted
}
