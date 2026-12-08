package com.shary.app.ui.screens.request.variants.baseline

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.shary.app.ui.components.DockAction
import com.shary.app.ui.components.DockVisualStyle
import com.shary.app.ui.components.EmptyState
import com.shary.app.ui.components.PrimaryTabOverflowMenu
import com.shary.app.ui.components.RequestCard
import com.shary.app.ui.components.RequestStatusTone
import com.shary.app.ui.components.SectionTab
import com.shary.app.ui.components.SharyBottomActionShelf
import com.shary.app.ui.components.SharyCommandDock
import com.shary.app.ui.components.SharySectionNavigationBar
import com.shary.app.ui.components.SharySectionToolbar
import com.shary.app.ui.components.SharySoftButton
import com.shary.app.ui.screens.request.contract.RequestsAction
import com.shary.app.ui.screens.request.contract.RequestsDockDestination
import com.shary.app.ui.screens.request.contract.RequestsListMode
import com.shary.app.ui.screens.request.contract.RequestsSectionTab
import com.shary.app.ui.screens.request.contract.RequestsShelfDestination
import com.shary.app.ui.screens.request.contract.RequestsStatusTone
import com.shary.app.ui.screens.request.contract.RequestsUiState
import com.shary.app.ui.theme.DestructiveText
import com.shary.app.ui.theme.SurfaceMid
import com.shary.app.ui.theme.TagMintText
import com.shary.app.ui.theme.TextMuted
import com.shary.app.ui.theme.Violet50
import com.shary.app.ui.theme.Violet600

/**
 * The current production Requests layout, expressed only through
 * [RequestsUiState] and [RequestsAction]. This is the reference behavior every
 * future variant must match.
 */
@Composable
fun BaselineRequestsScreen(
    state: RequestsUiState,
    onAction: (RequestsAction) -> Unit,
    snackbarHost: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardVerticalPadding = if (state.layout.compactList) 2.dp else 4.dp
    val dock = state.dock

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(Violet50),
        topBar = {
            Column(modifier = Modifier.statusBarsPadding()) {
                SharySectionToolbar(
                    query = state.query,
                    onQueryChange = { onAction(RequestsAction.QueryChanged(it)) }
                ) {
                    PrimaryTabOverflowMenu(
                        onOpenSettings = { onAction(RequestsAction.SettingsRequested) },
                        onChangePassword = { onAction(RequestsAction.ChangePasswordRequested) },
                        onLogout = { onAction(RequestsAction.LogoutRequested) }
                    )
                }
                AnimatedContent(targetState = state.mode, label = "requests-mode-switcher") { mode ->
                    RequestsModeSwitcher(
                        listMode = mode,
                        receivedCount = state.receivedCount,
                        onModeChange = { onAction(RequestsAction.ModeSelected(it)) }
                    )
                }
            }
        },
        bottomBar = {
            Column {
                if (dock != null) {
                    SharyCommandDock(
                        selectedCount = dock.selectedCount,
                        onClearSelection = { onAction(RequestsAction.ClearSelectionClicked) },
                        primaryAction = DockAction(
                            label = dock.primaryLabel,
                            icon = when (dock.primaryDestination) {
                                RequestsDockDestination.MATCH_FIELDS -> Icons.Default.Compare
                                RequestsDockDestination.ADD_REQUESTED_KEY -> Icons.Default.Add
                            },
                            contentDescription = dock.primaryContentDescription
                        ),
                        secondaryActions = emptyList(),
                        destructiveAction = if (dock.canDeleteSelection) {
                            DockAction(
                                label = "Delete",
                                icon = Icons.Default.Delete,
                                contentDescription = "Delete selected requested keys"
                            ) {
                                onAction(RequestsAction.DeleteDraftFieldsRequested)
                            }
                        } else {
                            null
                        },
                        visualStyle = DockVisualStyle.IconOnly,
                        onPrimaryClick = { onAction(RequestsAction.DockPrimaryClicked) }
                    )
                } else {
                    val cloudContainerColor = if (state.cloud.ready) {
                        TagMintText
                    } else {
                        DestructiveText
                    }
                    SharyBottomActionShelf {
                        SharySoftButton(
                            text = "Cloud inbox",
                            icon = Icons.Default.CloudDownload,
                            contentDescription = state.cloud.contentDescription,
                            enabled = state.cloud.ready,
                            onDisabledClick = { onAction(RequestsAction.CloudInboxClicked) },
                            modifier = Modifier.weight(1f),
                            minHeight = 52.dp,
                            containerColor = cloudContainerColor,
                            contentColor = Color.White,
                            onClick = { onAction(RequestsAction.CloudInboxClicked) }
                        )
                        SharySoftButton(
                            text = state.shelf.primaryLabel,
                            icon = when (state.shelf.primaryDestination) {
                                RequestsShelfDestination.ADD_REQUEST -> Icons.Default.Add
                                RequestsShelfDestination.MATCH_FIELDS -> Icons.Default.Compare
                            },
                            contentDescription = state.shelf.primaryContentDescription,
                            modifier = Modifier.weight(1f),
                            minHeight = 52.dp,
                            containerColor = Violet600,
                            contentColor = Color.White,
                            onClick = { onAction(RequestsAction.ShelfPrimaryClicked) }
                        )
                    }
                }
                SharySectionNavigationBar(
                    currentTab = SectionTab.REQUESTS,
                    onTabSelected = { tab ->
                        onAction(RequestsAction.SectionSelected(tab.toContractTab()))
                    }
                )
            }
        },
        snackbarHost = snackbarHost
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(Violet50)
                .padding(horizontal = 18.dp)
        ) {
            if (state.rows.isEmpty()) {
                EmptyState(
                    title = state.empty.title,
                    body = state.empty.body,
                    primaryAction = state.empty.actionLabel,
                    onPrimaryAction = { onAction(RequestsAction.EmptyActionClicked) },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(
                        items = state.rows,
                        key = { row -> "${state.mode.name}:${row.id}" }
                    ) { row ->
                        RequestCard(
                            senderName = row.senderName,
                            timestamp = row.timestampLabel,
                            keys = row.fieldKeys,
                            fieldCount = row.fieldCount,
                            statusLabel = row.statusLabel,
                            statusTone = row.statusTone.toCardTone(),
                            isActive = row.isActive,
                            onCardTap = { onAction(RequestsAction.CardTapped(row.id)) },
                            onToggleSelection = {
                                onAction(RequestsAction.SelectionToggled(row.id))
                            },
                            onMatchClick = if (row.showMatchAction) {
                                { onAction(RequestsAction.MatchRequested(row.id)) }
                            } else {
                                null
                            },
                            modifier = Modifier.padding(vertical = cardVerticalPadding)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RequestsModeSwitcher(
    listMode: RequestsListMode,
    receivedCount: Int,
    onModeChange: (RequestsListMode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp)
            .background(SurfaceMid, RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ModeButton(
            text = if (receivedCount > 0) "Received ($receivedCount)" else "Received",
            selected = listMode == RequestsListMode.RECEIVED,
            onClick = { onModeChange(RequestsListMode.RECEIVED) },
            modifier = Modifier.weight(1f)
        )
        ModeButton(
            text = "Sent",
            selected = listMode == RequestsListMode.SENT,
            onClick = { onModeChange(RequestsListMode.SENT) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ModeButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.material3.TextButton(
        onClick = onClick,
        modifier = modifier.background(
            if (selected) Violet600 else androidx.compose.ui.graphics.Color.Transparent,
            RoundedCornerShape(12.dp)
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) androidx.compose.ui.graphics.Color.White else TextMuted
        )
    }
}

private fun SectionTab.toContractTab(): RequestsSectionTab = when (this) {
    SectionTab.FIELDS -> RequestsSectionTab.FIELDS
    SectionTab.CONNECT -> RequestsSectionTab.CONNECT
    SectionTab.USERS -> RequestsSectionTab.CONTACTS
    SectionTab.REQUESTS -> RequestsSectionTab.REQUESTS
}

private fun RequestsStatusTone.toCardTone(): RequestStatusTone = when (this) {
    RequestsStatusTone.RECEIVED -> RequestStatusTone.RECEIVED
    RequestsStatusTone.PENDING -> RequestStatusTone.PENDING
    RequestsStatusTone.SENT -> RequestStatusTone.SENT
    RequestsStatusTone.PARTIAL -> RequestStatusTone.PARTIAL
    RequestsStatusTone.FAILED -> RequestStatusTone.FAILED
}
