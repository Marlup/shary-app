package com.shary.app.ui.screens.user.variants.baseline

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.shary.app.core.domain.types.enums.Tag
import com.shary.app.ui.components.ContactsToolbar
import com.shary.app.ui.components.DockAction
import com.shary.app.ui.components.DockVisualStyle
import com.shary.app.ui.components.EmptyState
import com.shary.app.ui.components.PrimaryTabOverflowMenu
import com.shary.app.ui.components.SectionTab
import com.shary.app.ui.components.SharyBottomActionShelf
import com.shary.app.ui.components.SharyCommandDock
import com.shary.app.ui.components.SharySectionNavigationBar
import com.shary.app.ui.components.SharySoftButton
import com.shary.app.ui.components.UserCard
import com.shary.app.ui.screens.user.contract.CONTACTS_FILTER_ALL
import com.shary.app.ui.screens.user.contract.ContactTagUi
import com.shary.app.ui.screens.user.contract.ContactsAction
import com.shary.app.ui.screens.user.contract.ContactsSectionTab
import com.shary.app.ui.screens.user.contract.ContactsSendDestination
import com.shary.app.ui.screens.user.contract.ContactsUiState
import com.shary.app.ui.theme.SharyRadius
import com.shary.app.ui.theme.Violet50
import com.shary.app.ui.theme.Violet600
import com.shary.app.ui.theme.Violet800

/**
 * The current production Contacts layout, expressed only through
 * [ContactsUiState] and [ContactsAction]. This is the reference behavior every
 * future variant must match.
 */
@Composable
fun BaselineContactsScreen(
    state: ContactsUiState,
    onAction: (ContactsAction) -> Unit,
    snackbarHost: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardVerticalPadding = if (state.layout.compactList) 2.dp else 4.dp

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(Violet50),
        topBar = {
            Column(modifier = Modifier.statusBarsPadding()) {
                ContactsToolbar(
                    query = state.query,
                    onQueryChange = { onAction(ContactsAction.QueryChanged(it)) },
                    filters = state.filters,
                    activeFilter = state.activeFilter,
                    onFilterChange = { onAction(ContactsAction.TagFilterChanged(it)) },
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
                                onClick = { onAction(ContactsAction.SortMenuToggled) }
                            )
                            DropdownMenu(
                                expanded = state.sort.expanded,
                                onDismissRequest = { onAction(ContactsAction.SortMenuToggled) }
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
                                                ContactsAction.SortOptionSelected(option.parameterName)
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
                            onOpenSettings = { onAction(ContactsAction.SettingsRequested) },
                            onChangePassword = { onAction(ContactsAction.ChangePasswordRequested) },
                            onLogout = { onAction(ContactsAction.LogoutRequested) }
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
                        onClearSelection = { onAction(ContactsAction.SelectionCleared) },
                        primaryAction = DockAction(
                            label = sendCta.label,
                            icon = when (sendCta.destination) {
                                ContactsSendDestination.FIELDS -> Icons.Default.TextFields
                                ContactsSendDestination.FIELD_REVIEW,
                                ContactsSendDestination.REQUEST_REVIEW ->
                                    Icons.AutoMirrored.Filled.ArrowForward
                            },
                            contentDescription = sendCta.contentDescription
                        ),
                        secondaryActions = if (
                            sendCta.destination == ContactsSendDestination.FIELDS ||
                            !state.hasSingleSelection
                        ) {
                            emptyList()
                        } else {
                            listOf(
                                DockAction(
                                    label = "Edit",
                                    icon = Icons.Default.Edit,
                                    contentDescription = "Edit selected contact",
                                    onClick = { onAction(ContactsAction.EditSelectedRequested) }
                                ),
                                DockAction(
                                    label = "Duplicate",
                                    icon = Icons.Default.ContentCopy,
                                    contentDescription = "Duplicate selected contact",
                                    onClick = {
                                        onAction(ContactsAction.DuplicateSelectedRequested)
                                    }
                                )
                            )
                        },
                        destructiveAction = DockAction(
                            label = "Delete",
                            icon = Icons.Default.Delete,
                            contentDescription = "Delete selected contacts",
                            onClick = { onAction(ContactsAction.DeleteSelectionRequested) }
                        ),
                        visualStyle = DockVisualStyle.FullWidth,
                        onPrimaryClick = { onAction(ContactsAction.SendFlowPrimaryClicked) }
                    )
                } else {
                    SharyBottomActionShelf {
                        SharySoftButton(
                            text = "Add contact",
                            icon = Icons.Default.Add,
                            contentDescription = "Add contact",
                            modifier = Modifier.weight(1f),
                            minHeight = 52.dp,
                            containerColor = Violet600,
                            contentColor = Color.White,
                            onClick = { onAction(ContactsAction.AddContactRequested) }
                        )
                    }
                }
                SharySectionNavigationBar(
                    currentTab = SectionTab.USERS,
                    onTabSelected = { tab ->
                        onAction(ContactsAction.SectionSelected(tab.toContractTab()))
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
            if (state.rows.isEmpty() && !state.loading) {
                val isFiltering = state.query.isNotBlank() || state.activeFilter != CONTACTS_FILTER_ALL
                EmptyState(
                    title = if (isFiltering) "No matching contacts" else "No contacts yet",
                    body = if (isFiltering) {
                        "Try a different alias, email, or group"
                    } else {
                        "Add your first contact using email and a local alias"
                    },
                    primaryAction = if (isFiltering) "Clear filters" else "Add your first contact",
                    onPrimaryAction = {
                        if (isFiltering) {
                            onAction(ContactsAction.FiltersCleared)
                        } else {
                            onAction(ContactsAction.AddContactRequested)
                        }
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                ) {
                    items(state.rows, key = { it.key }) { row ->
                        UserCard(
                            name = row.name,
                            email = row.email,
                            tag = row.tag?.asTag(),
                            isSelected = row.isSelected,
                            onCardTap = { onAction(ContactsAction.CardTapped(row.key)) },
                            onToggleSelection = {
                                onAction(ContactsAction.SelectionToggled(row.key))
                            },
                            onLongPressCopy = {
                                onAction(ContactsAction.CopyRequested(row.key))
                            },
                            copyLongPressMillis = state.layout.copyLongPressMillis,
                            modifier = Modifier.padding(vertical = cardVerticalPadding)
                        )
                    }
                }
            }
        }
    }
}

private fun SectionTab.toContractTab(): ContactsSectionTab = when (this) {
    SectionTab.FIELDS -> ContactsSectionTab.FIELDS
    SectionTab.CONNECT -> ContactsSectionTab.CONNECT
    SectionTab.USERS -> ContactsSectionTab.CONTACTS
    SectionTab.REQUESTS -> ContactsSectionTab.REQUESTS
}

private fun ContactTagUi.asTag(): Tag? =
    if (name.isBlank()) null else Tag.fromString(name, colorArgb?.let { Color(it) })
