package com.shary.app.ui.screens.summary.variants.baseline

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.shary.app.ui.components.RecipientBlob
import com.shary.app.ui.components.ReviewKeyValueRow
import com.shary.app.ui.components.ReviewSectionCard
import com.shary.app.ui.components.SendMethodCard
import com.shary.app.ui.components.SharyPrimaryButton
import com.shary.app.ui.screens.summary.contract.SummaryAction
import com.shary.app.ui.screens.summary.contract.SummaryMethodKind
import com.shary.app.ui.screens.summary.contract.SummaryUiState
import com.shary.app.ui.theme.Violet50
import com.shary.app.ui.theme.Violet500
import com.shary.app.ui.theme.Violet600
import com.shary.app.ui.theme.Violet900

/**
 * The current production review/delivery layout, expressed only through
 * [SummaryUiState] and [SummaryAction]. This is the parity reference for every
 * other variant.
 */
@Composable
fun BaselineSummaryScreen(
    state: SummaryUiState,
    onAction: (SummaryAction) -> Unit,
    snackbarHost: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Violet50)
    ) {
        Column {
            SummaryHero(
                title = state.title,
                subtitle = state.subtitle,
                onBack = { onAction(SummaryAction.BackRequested) }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                RecipientsSection(state)

                ReviewSectionCard(sectionLabel = state.fieldsLabel) {
                    if (!state.hasRows) {
                        Text(state.emptyFieldsLabel, color = Violet500)
                    } else {
                        state.rows.forEachIndexed { index, row ->
                            ReviewKeyValueRow(
                                key = row.key,
                                value = row.valueDisplay,
                                last = index == state.rows.lastIndex
                            )
                        }
                        if (state.sensitive.locked) {
                            Spacer(Modifier.height(8.dp))
                            SharyPrimaryButton(
                                text = state.sensitive.unlockLabel,
                                onClick = { onAction(SummaryAction.UnlockSensitiveRequested) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                ReviewSectionCard(sectionLabel = "Send method") {
                    state.methods.forEachIndexed { index, method ->
                        if (index > 0) Spacer(Modifier.height(8.dp))
                        SendMethodCard(
                            icon = method.kind.icon(),
                            title = method.title,
                            description = method.description,
                            isSelected = method.selected,
                            onClick = { onAction(SummaryAction.MethodSelected(method.kind)) },
                            enabled = method.enabled,
                            onDisabledClick = {
                                onAction(SummaryAction.DisabledMethodClicked(method.kind))
                            }
                        )
                    }
                    state.cloudNotice?.let { notice ->
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = notice,
                            style = MaterialTheme.typography.bodySmall,
                            color = Violet500
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = state.privacy.disclosure,
                        style = MaterialTheme.typography.bodySmall,
                        color = Violet500
                    )
                    state.privacy.sensitiveWarning?.let { warning ->
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = warning,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                state.delivery?.let { delivery ->
                    ReviewSectionCard(sectionLabel = delivery.sectionLabel) {
                        Text(
                            text = delivery.statusLabel,
                            style = MaterialTheme.typography.titleLarge,
                            color = Violet900
                        )
                        Spacer(Modifier.height(6.dp))
                        delivery.outcomes.forEachIndexed { index, outcome ->
                            ReviewKeyValueRow(
                                key = outcome.address,
                                value = outcome.label,
                                last = index == delivery.outcomes.lastIndex
                            )
                        }
                    }
                }

                state.handoff?.let { handoff ->
                    ReviewSectionCard(sectionLabel = handoff.sectionLabel) {
                        Text(
                            text = handoff.statusLabel,
                            style = MaterialTheme.typography.titleLarge,
                            color = Violet900
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = handoff.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = Violet500
                        )
                    }
                }

                SharyPrimaryButton(
                    text = state.primaryAction.label,
                    onClick = { onAction(SummaryAction.PrimaryClicked) },
                    enabled = state.primaryAction.enabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                )

                Text(
                    text = state.privacy.methodDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = Violet500,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            snackbarHost()
        }
    }
}

@Composable
private fun RecipientsSection(state: SummaryUiState) {
    ReviewSectionCard(sectionLabel = state.recipientsLabel) {
        if (!state.hasRecipients) {
            Text(state.emptyRecipientsLabel, color = Violet500)
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.recipients.forEach { recipient ->
                    RecipientBlob(name = recipient.name, email = recipient.address)
                }
            }
        }
    }
}

@Composable
private fun SummaryHero(
    title: String,
    subtitle: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Violet600)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .minimumInteractiveComponentSize()
                    .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Spacer(Modifier.size(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.65f)
        )
    }
}

private fun SummaryMethodKind.icon() = when (this) {
    SummaryMethodKind.EMAIL -> Icons.Default.Email
    SummaryMethodKind.CLOUD -> Icons.Default.Cloud
}
