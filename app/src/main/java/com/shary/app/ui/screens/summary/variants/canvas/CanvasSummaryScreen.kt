package com.shary.app.ui.screens.summary.variants.canvas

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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shary.app.ui.screens.summary.contract.SummaryAction
import com.shary.app.ui.screens.summary.contract.SummaryMethodUi
import com.shary.app.ui.screens.summary.contract.SummaryTone
import com.shary.app.ui.screens.summary.contract.SummaryUiState
import com.shary.app.ui.screens.summary.variants.summaryRecipientMonogram
import com.shary.app.ui.screens.summary.variants.summaryToneGlyph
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

/**
 * Warm record-style review layout: ivory cards, serif headings, and a single
 * terracotta action. Channels are compared as facts taken from the contract.
 */
@Composable
fun CanvasSummaryScreen(
    state: SummaryUiState,
    onAction: (SummaryAction) -> Unit,
    snackbarHost: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Ivory,
        topBar = { CanvasHead(state, onAction) },
        bottomBar = {
            CanvasSendBar(
                label = state.primaryAction.label,
                enabled = state.primaryAction.enabled,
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
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CanvasRecipients(state)
            CanvasFields(state, onAction)
            CanvasDelivery(state, onAction)
            state.delivery?.let { delivery ->
                CanvasPanel(
                    title = delivery.sectionLabel,
                    accent = delivery.tone.canvasInk()
                ) {
                    Text(
                        text = "${summaryToneGlyph(delivery.tone)} ${delivery.statusLabel}",
                        style = TextStyle(
                            fontFamily = OutfitFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = delivery.tone.canvasInk()
                        )
                    )
                    delivery.outcomes.forEach { outcome ->
                        CanvasRow(
                            label = outcome.address,
                            value = outcome.label,
                            valueColor = outcome.tone.canvasInk()
                        )
                    }
                }
            }
            state.handoff?.let { handoff ->
                CanvasPanel(
                    title = handoff.sectionLabel,
                    accent = handoff.tone.canvasInk()
                ) {
                    Text(
                        text = "${summaryToneGlyph(handoff.tone)} ${handoff.statusLabel}",
                        style = TextStyle(
                            fontFamily = OutfitFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = handoff.tone.canvasInk()
                        )
                    )
                    Text(
                        text = handoff.message,
                        style = TextStyle(
                            fontFamily = OutfitFamily,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = Muted
                        )
                    )
                }
            }
            Text(
                text = state.privacy.methodDescription,
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 12.sp,
                    color = Faint
                ),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CanvasHead(state: SummaryUiState, onAction: (SummaryAction) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Ivory)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp)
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
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Back",
                    style = TextStyle(fontFamily = OutfitFamily, fontSize = 13.sp, color = Muted)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "REVIEW",
            style = TextStyle(
                fontFamily = JetBrainsMonoFamily,
                fontSize = 9.sp,
                letterSpacing = 1.4.sp,
                color = Terracotta
            )
        )
        Spacer(Modifier.height(4.dp))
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
            text = state.subtitle,
            style = TextStyle(fontFamily = OutfitFamily, fontSize = 12.5.sp, color = Muted)
        )
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = Line, thickness = 1.dp)
    }
}

@Composable
private fun CanvasRecipients(state: SummaryUiState) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = state.recipientsLabel,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Muted
            )
        )
        Spacer(Modifier.height(8.dp))
        if (!state.hasRecipients) {
            Text(
                text = state.emptyRecipientsLabel,
                style = TextStyle(fontFamily = OutfitFamily, fontSize = 13.sp, color = Muted)
            )
            return
        }
        state.recipients.forEach { recipient ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .background(Card, RoundedCornerShape(16.dp))
                    .border(1.dp, Line, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .size(34.dp)
                        .background(TerracottaSoft, RoundedCornerShape(17.dp)),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = summaryRecipientMonogram(recipient.name, recipient.address),
                        style = TextStyle(
                            fontFamily = OutfitFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Terracotta
                        )
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = recipient.name,
                        style = TextStyle(
                            fontFamily = OutfitFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Ink
                        )
                    )
                    Text(
                        text = recipient.address,
                        style = TextStyle(fontFamily = OutfitFamily, fontSize = 12.sp, color = Muted)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun CanvasFields(state: SummaryUiState, onAction: (SummaryAction) -> Unit) {
    CanvasPanel(title = state.fieldsLabel) {
        if (!state.hasRows) {
            Text(
                text = state.emptyFieldsLabel,
                style = TextStyle(fontFamily = OutfitFamily, fontSize = 13.sp, color = Muted)
            )
        } else {
            state.rows.forEachIndexed { index, row ->
                Column {
                    CanvasRow(
                        label = row.key,
                        value = row.valueDisplay,
                        mono = true,
                        badge = if (row.isSensitive) "Sensitive" else null
                    )
                    if (index != state.rows.lastIndex) {
                        HorizontalDivider(color = Line.copy(alpha = 0.7f), thickness = 1.dp)
                    }
                }
            }
        }
        if (state.sensitive.locked) {
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .border(1.dp, Terracotta, RoundedCornerShape(14.dp))
                    .clickable { onAction(SummaryAction.UnlockSensitiveRequested) }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = state.sensitive.unlockLabel,
                    style = TextStyle(
                        fontFamily = OutfitFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Terracotta
                    )
                )
                Text(
                    text = "Locked",
                    style = TextStyle(fontFamily = OutfitFamily, fontSize = 11.sp, color = Faint)
                )
            }
        }
    }
}

@Composable
private fun CanvasDelivery(state: SummaryUiState, onAction: (SummaryAction) -> Unit) {
    CanvasPanel(title = "Delivery") {
        state.methods.forEachIndexed { index, method ->
            CanvasMethod(method = method, onAction = onAction)
            if (index != state.methods.lastIndex) {
                Spacer(Modifier.height(8.dp))
            }
        }
        state.cloudNotice?.let { notice ->
            Spacer(Modifier.height(8.dp))
            Text(
                text = notice,
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 12.sp,
                    color = Terracotta
                )
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = state.privacy.disclosure,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = Muted
            )
        )
        state.privacy.sensitiveWarning?.let { warning ->
            Spacer(Modifier.height(8.dp))
            Text(
                text = "${summaryToneGlyph(SummaryTone.DANGER)} $warning",
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Danger
                )
            )
        }
    }
}

@Composable
private fun CanvasMethod(method: SummaryMethodUi, onAction: (SummaryAction) -> Unit) {
    val border = if (method.selected) Terracotta else Line
    val container = if (method.selected) TerracottaSoft else Card
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .background(container, RoundedCornerShape(14.dp))
            .border(if (method.selected) 1.5.dp else 1.dp, border, RoundedCornerShape(14.dp))
            .clickable {
                if (method.enabled) {
                    onAction(SummaryAction.MethodSelected(method.kind))
                } else {
                    onAction(SummaryAction.DisabledMethodClicked(method.kind))
                }
            }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = method.title,
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (method.enabled) Ink else Faint
                )
            )
            Text(
                text = method.description,
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 12.sp,
                    color = if (method.enabled) Muted else Faint
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = when {
                method.selected -> "Selected"
                !method.enabled -> "Blocked"
                else -> "Choose"
            },
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = when {
                    method.selected -> Terracotta
                    !method.enabled -> Danger
                    else -> Faint
                }
            )
        )
    }
}

@Composable
private fun CanvasSendBar(label: String, enabled: Boolean, onSend: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Ivory)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .background(
                    if (enabled) Terracotta else Terracotta.copy(alpha = 0.35f),
                    RoundedCornerShape(16.dp)
                )
                .clickable(enabled = enabled, role = Role.Button, onClick = onSend)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CanvasPanel(
    title: String,
    accent: Color = Teal,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Card, RoundedCornerShape(18.dp))
            .border(1.dp, Line, RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                fontWeight = FontWeight.Medium,
                color = accent
            )
        )
        content()
    }
}

@Composable
private fun CanvasRow(
    label: String,
    value: String,
    mono: Boolean = false,
    valueColor: Color = Ink,
    badge: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 34.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(0.9f)) {
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = if (mono) JetBrainsMonoFamily else OutfitFamily,
                    fontSize = if (mono) 10.5.sp else 13.sp,
                    color = Muted
                )
            )
            badge?.let {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = it,
                    style = TextStyle(
                        fontFamily = OutfitFamily,
                        fontSize = 10.sp,
                        color = Terracotta
                    )
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = value,
            style = TextStyle(
                fontFamily = if (mono) JetBrainsMonoFamily else OutfitFamily,
                fontSize = if (mono) 11.sp else 13.sp,
                color = valueColor,
                textAlign = TextAlign.End
            ),
            modifier = Modifier.weight(1.5f)
        )
    }
}

private fun SummaryTone.canvasInk(): Color = when (this) {
    SummaryTone.SUCCESS -> Teal
    SummaryTone.WARNING -> Color(0xFF8A6414)
    SummaryTone.DANGER -> Danger
    SummaryTone.INFO -> Color(0xFF3A5E78)
    SummaryTone.NEUTRAL -> Muted
}
