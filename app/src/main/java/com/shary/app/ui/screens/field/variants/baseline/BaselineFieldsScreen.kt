package com.shary.app.ui.screens.field.variants.baseline

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.shary.app.core.domain.types.enums.Tag
import com.shary.app.ui.components.BuildVaultNudge
import com.shary.app.ui.components.DockAction
import com.shary.app.ui.components.DockVisualStyle
import com.shary.app.ui.components.EmptyState
import com.shary.app.ui.components.FieldCard
import com.shary.app.ui.components.FieldsToolbar
import com.shary.app.ui.components.PrimaryTabOverflowMenu
import com.shary.app.ui.components.SectionTab
import com.shary.app.ui.components.SharyBottomActionShelf
import com.shary.app.ui.components.SharyCommandDock
import com.shary.app.ui.components.SharySectionNavigationBar
import com.shary.app.ui.components.SharySoftButton
import com.shary.app.ui.components.shimmer
import com.shary.app.ui.screens.field.contract.FieldTagUi
import com.shary.app.ui.screens.field.contract.FieldsAction
import com.shary.app.ui.screens.field.contract.FieldsSectionTab
import com.shary.app.ui.screens.field.contract.FieldsSendDestination
import com.shary.app.ui.screens.field.contract.FieldsUiState
import com.shary.app.ui.theme.DestructiveText
import com.shary.app.ui.theme.SharyRadius
import com.shary.app.ui.theme.TagMintText
import com.shary.app.ui.theme.Violet50
import com.shary.app.ui.theme.Violet600
import com.shary.app.ui.theme.Violet800

/**
 * The current production Fields layout, expressed only through [FieldsUiState]
 * and [FieldsAction]. This is the reference behavior every future variant must
 * match.
 */
@Composable
fun BaselineFieldsScreen(
    state: FieldsUiState,
    onAction: (FieldsAction) -> Unit,
    snackbarHost: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardVerticalPadding = if (state.layout.compactList) 2.dp else 4.dp
    val skeletonHeight = if (state.layout.compactList) 80.dp else 96.dp

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(Violet50),
        topBar = {
            Column(modifier = Modifier.statusBarsPadding()) {
                FieldsToolbar(
                    query = state.query,
                    onQueryChange = { onAction(FieldsAction.QueryChanged(it)) },
                    filters = state.filters,
                    activeFilter = state.activeFilter,
                    onFilterChange = { onAction(FieldsAction.TagFilterChanged(it)) },
                    sortAction = {
                        Box {
                            SharySoftButton(
                                text = state.sort.selectedLabel,
                                icon = Icons.Default.SwapVert,
                                modifier = Modifier
                                    .width(54.dp)
                                    .border(1.5.dp, Violet600, SharyRadius.input),
                                minHeight = 40.dp,
                                iconSize = 13.dp,
                                iconSpacing = 2.dp,
                                contentPadding = PaddingValues(horizontal = 5.dp, vertical = 0.dp),
                                containerColor = Color.White,
                                contentColor = Violet800,
                                onClick = { onAction(FieldsAction.SortMenuToggled) }
                            )
                            DropdownMenu(
                                expanded = state.sort.expanded,
                                onDismissRequest = { onAction(FieldsAction.SortMenuToggled) }
                            ) {
                                state.sort.options.forEach { option ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "${option.label} ${if (option.ascending) "↑" else "↓"}"
                                            )
                                        },
                                        onClick = {
                                            onAction(
                                                FieldsAction.SortOptionSelected(option.parameterName)
                                            )
                                        },
                                        leadingIcon = if (option.isSelected) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null
                                                )
                                            }
                                        } else {
                                            null
                                        }
                                    )
                                }
                            }
                        }
                    },
                    overflowAction = {
                        PrimaryTabOverflowMenu(
                            onOpenSettings = { onAction(FieldsAction.SettingsRequested) },
                            onChangePassword = { onAction(FieldsAction.ChangePasswordRequested) },
                            onLogout = { onAction(FieldsAction.LogoutRequested) },
                            extraItems = { dismissMenu ->
                                DropdownMenuItem(
                                    text = { Text("Fields info") },
                                    onClick = {
                                        dismissMenu()
                                        onAction(FieldsAction.StatsRequested)
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = null
                                        )
                                    }
                                )
                            }
                        )
                    }
                )
            }
        },
        bottomBar = {
            Column {
                val sendCta = state.sendCta
                if (sendCta != null) {
                    SharyCommandDock(
                        selectedCount = state.selectedCount,
                        onClearSelection = { onAction(FieldsAction.SelectionCleared) },
                        primaryAction = DockAction(
                            label = sendCta.label,
                            icon = when (sendCta.destination) {
                                FieldsSendDestination.CONTACTS -> Icons.Default.Person
                                FieldsSendDestination.FIELD_REVIEW ->
                                    Icons.AutoMirrored.Filled.ArrowForward
                            },
                            contentDescription = sendCta.contentDescription
                        ),
                        secondaryActions = emptyList(),
                        destructiveAction = DockAction(
                            label = "",
                            icon = Icons.Default.Delete,
                            enabled = state.hasSelection,
                            contentDescription = "Delete selected fields",
                            onClick = { onAction(FieldsAction.DeleteSelectionRequested) }
                        ),
                        visualStyle = DockVisualStyle.FullWidth,
                        onPrimaryClick = { onAction(FieldsAction.SendFlowPrimaryClicked) }
                    )
                }
                if (!state.hasSelection) {
                    val cloudContainerColor = if (state.cloud.ready) TagMintText else DestructiveText
                    SharyBottomActionShelf {
                        SharySoftButton(
                            text = "Cloud inbox",
                            icon = Icons.Default.CloudDownload,
                            contentDescription = state.cloud.accessibilityLabel,
                            enabled = state.cloud.ready,
                            onDisabledClick = { onAction(FieldsAction.CloudInboxRequested) },
                            modifier = Modifier.weight(1f),
                            minHeight = 52.dp,
                            containerColor = cloudContainerColor,
                            contentColor = Color.White,
                            onClick = { onAction(FieldsAction.CloudInboxRequested) }
                        )
                        SharySoftButton(
                            text = "Add field",
                            icon = Icons.Default.Add,
                            contentDescription = "Add a new field",
                            modifier = Modifier.weight(1f),
                            minHeight = 52.dp,
                            containerColor = Violet600,
                            contentColor = Color.White,
                            onClick = { onAction(FieldsAction.AddFieldRequested) }
                        )
                    }
                }
                SharySectionNavigationBar(
                    currentTab = SectionTab.FIELDS,
                    onTabSelected = { tab ->
                        onAction(FieldsAction.SectionSelected(tab.toContractTab()))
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
        ) {
            if (state.load.showPartialBanner) {
                Text(
                    text = "First fields are ready. Decrypting remaining fields in the background...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
                )
            }
            when {
                state.load.showSkeleton -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                    ) {
                        items(3) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = cardVerticalPadding)
                                    .height(skeletonHeight)
                                    .clip(RoundedCornerShape(18.dp))
                                    .shimmer()
                            )
                        }
                    }
                }

                state.rows.isEmpty() -> {
                    EmptyState(
                        title = "No fields yet",
                        body = "Store your first piece of personal data",
                        primaryAction = "Create your first field",
                        onPrimaryAction = { onAction(FieldsAction.AddFieldRequested) },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                    ) {
                        items(
                            items = state.rows,
                            key = { it.key }
                        ) { row ->
                            FieldCard(
                                fieldKey = row.key,
                                fieldValue = row.valueDisplay,
                                tag = row.tag.asTag(),
                                typedValueLabel = row.typedValueLabel,
                                alias = row.alias,
                                isSelected = row.isSelected,
                                onCardTap = { onAction(FieldsAction.CardTapped(row.key)) },
                                onToggleSelection = {
                                    onAction(FieldsAction.SelectionToggled(row.key))
                                },
                                onLongPressCopy = {
                                    onAction(FieldsAction.CopyRequested(row.key))
                                },
                                copyLongPressMillis = state.layout.copyLongPressMillis,
                                modifier = Modifier.padding(vertical = cardVerticalPadding)
                            )
                        }
                        if (state.showBuildVaultNudge) {
                            item(key = "build-vault-nudge") {
                                BuildVaultNudge(
                                    onClick = { onAction(FieldsAction.AddFieldRequested) },
                                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun SectionTab.toContractTab(): FieldsSectionTab = when (this) {
    SectionTab.FIELDS -> FieldsSectionTab.FIELDS
    SectionTab.CONNECT -> FieldsSectionTab.CONNECT
    SectionTab.USERS -> FieldsSectionTab.CONTACTS
    SectionTab.REQUESTS -> FieldsSectionTab.REQUESTS
}

private fun FieldTagUi.asTag(): Tag? =
    if (name.isBlank()) null else Tag.fromString(name, colorArgb?.let { Color(it) })
