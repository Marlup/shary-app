package com.shary.app.ui.screens.request.variants.console

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shary.app.core.designsystem.SharyStatusBadge
import com.shary.app.core.designsystem.SharySurfaceCard
import com.shary.app.ui.screens.request.contract.RequestRowUi
import com.shary.app.ui.screens.request.contract.RequestsAction
import com.shary.app.ui.screens.request.contract.RequestsDockDestination
import com.shary.app.ui.screens.request.contract.RequestsDockUi
import com.shary.app.ui.screens.request.contract.RequestsListMode
import com.shary.app.ui.screens.request.contract.RequestsSectionTab
import com.shary.app.ui.screens.request.contract.RequestsShelfDestination
import com.shary.app.ui.screens.request.contract.RequestsUiState
import com.shary.app.ui.screens.request.variants.compactFieldCountLabel
import com.shary.app.ui.screens.request.variants.navigationLabel
import com.shary.app.ui.screens.request.variants.receivedModeLabel
import com.shary.app.ui.screens.request.variants.senderInitials
import com.shary.app.ui.screens.request.variants.titleLabel
import com.shary.app.ui.screens.request.variants.toSharyStatusTone
import com.shary.app.ui.theme.JetBrainsMonoFamily
import com.shary.app.ui.theme.OutfitFamily

private val Bg = Color(0xFF0E1116)
private val Panel = Color(0xFF151A20)
private val Panel2 = Color(0xFF1B222B)
private val Line = Color(0xFF262F3A)
private val TextMain = Color(0xFFE9EEF3)
private val Muted = Color(0xFF94A1AE)
private val Faint = Color(0xFF6D7A87)
private val Lime = Color(0xFFC8F24E)
private val LimeInk = Color(0xFF16210A)
private val Cyan = Color(0xFF5AD7E8)
private val Danger = Color(0xFFFF7A6B)
private val SelectedPanel = Color(0xFF1E2A22)

private val mono = TextStyle(
    fontFamily = JetBrainsMonoFamily,
    fontSize = 10.sp,
    letterSpacing = 0.5.sp
)

/**
 * Console Requests layout: dark panels, a monospaced command header, explicit
 * inbox/sent modes, and lime actions. Status words and match counts carry the
 * meaning; failure states are never hidden behind a generic row.
 */
@Composable
fun ConsoleRequestsScreen(
    state: RequestsUiState,
    onAction: (RequestsAction) -> Unit,
    snackbarHost: @Composable () -> Unit
) {
    val dock = state.dock

    Scaffold(
        containerColor = Bg,
        topBar = {
            Column(modifier = Modifier.statusBarsPadding()) {
                ConsoleStatusRow(state)
                ConsoleTitleRow(state, onAction)
                ConsoleCommandRow(state, onAction)
                ConsoleModeRow(state, onAction)
                ConsoleListHead(state)
            }
        },
        bottomBar = {
            Column {
                if (dock != null) {
                    ConsoleDockBar(dock = dock, onAction = onAction)
                } else {
                    ConsoleShelfBar(state = state, onAction = onAction)
                }
                ConsoleNavigationBar(onAction = onAction)
            }
        },
        snackbarHost = snackbarHost
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Bg)
        ) {
            if (state.rows.isEmpty()) {
                ConsoleEmpty(state = state, onAction = onAction)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 18.dp,
                        end = 18.dp,
                        top = 2.dp,
                        bottom = 12.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(
                        items = state.rows,
                        key = { row -> "${state.mode.name}:${row.id}" }
                    ) { row ->
                        ConsoleRow(
                            row = row,
                            mode = state.mode,
                            compact = state.layout.compactList,
                            onAction = onAction
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConsoleStatusRow(state: RequestsUiState) {
    val cloud = state.cloud
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "EXCHANGE · ${state.receivedCount}",
            style = mono.copy(fontSize = 8.5.sp, letterSpacing = 1.1.sp),
            color = Faint
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.semantics(mergeDescendants = true) {
                contentDescription = cloud.contentDescription
            }
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(
                        if (cloud.ready) Color(0xFF57C58F) else Faint,
                        RoundedCornerShape(50)
                    )
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = if (cloud.ready) "CLOUD READY" else "LOCAL ONLY",
                style = mono.copy(fontSize = 8.5.sp, letterSpacing = 1.1.sp),
                color = if (cloud.ready) Color(0xFF8FCBB2) else Faint
            )
        }
    }
}

@Composable
private fun ConsoleTitleRow(state: RequestsUiState, onAction: (RequestsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            text = "Requests",
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.7).sp
            ),
            color = TextMain
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${state.visibleCount} IN VIEW",
                style = mono.copy(fontSize = 9.sp, letterSpacing = 0.9.sp),
                color = Faint
            )
            ConsoleOverflowMenu(onAction)
        }
    }
}

@Composable
private fun ConsoleOverflowMenu(onAction: (RequestsAction) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Text(
            text = "···",
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            ),
            color = Muted,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable { expanded = true }
                .padding(start = 10.dp, top = 4.dp, bottom = 4.dp)
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("Settings") },
                onClick = {
                    expanded = false
                    onAction(RequestsAction.SettingsRequested)
                }
            )
            DropdownMenuItem(
                text = { Text("Change password") },
                onClick = {
                    expanded = false
                    onAction(RequestsAction.ChangePasswordRequested)
                }
            )
            DropdownMenuItem(
                text = { Text("Log out") },
                onClick = {
                    expanded = false
                    onAction(RequestsAction.LogoutRequested)
                }
            )
        }
    }
}

@Composable
private fun ConsoleCommandRow(state: RequestsUiState, onAction: (RequestsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp)
            .background(Panel, RoundedCornerShape(10.dp))
            .border(1.dp, Line, RoundedCornerShape(10.dp))
            .heightIn(min = 48.dp)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .background(Color(0xFF10161C), RoundedCornerShape(5.dp))
                .border(1.dp, Color(0xFF2C3A46), RoundedCornerShape(5.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "/", style = mono.copy(fontSize = 10.sp), color = Cyan)
        }
        BasicTextField(
            value = state.query,
            onValueChange = { onAction(RequestsAction.QueryChanged(it)) },
            singleLine = true,
            textStyle = TextStyle(
                fontFamily = JetBrainsMonoFamily,
                fontSize = 12.sp,
                color = TextMain
            ),
            cursorBrush = SolidColor(Lime),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 9.dp),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (state.query.isBlank()) {
                        Text(
                            text = "Search requests…",
                            style = TextStyle(
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp
                            ),
                            color = Faint
                        )
                    }
                    inner()
                }
            }
        )
        if (state.query.isNotBlank()) {
            Text(
                text = "CLEAR",
                style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.8.sp),
                color = Cyan,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable { onAction(RequestsAction.QueryChanged("")) }
                    .padding(horizontal = 6.dp, vertical = 16.dp)
            )
        }
    }
}

@Composable
private fun ConsoleModeRow(state: RequestsUiState, onAction: (RequestsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        ConsoleModeTab(
            label = receivedModeLabel(state.receivedCount, RequestsListMode.RECEIVED)
                .uppercase(),
            selected = state.mode == RequestsListMode.RECEIVED,
            onClick = { onAction(RequestsAction.ModeSelected(RequestsListMode.RECEIVED)) }
        )
        ConsoleModeTab(
            label = receivedModeLabel(state.receivedCount, RequestsListMode.SENT)
                .uppercase(),
            selected = state.mode == RequestsListMode.SENT,
            onClick = { onAction(RequestsAction.ModeSelected(RequestsListMode.SENT)) }
        )
    }
}

@Composable
private fun ConsoleModeTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(IntrinsicSize.Min)
            .heightIn(min = 48.dp)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            style = mono.copy(
                fontSize = 9.sp,
                letterSpacing = 1.0.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            ),
            color = if (selected) TextMain else Faint
        )
        Box(
            modifier = Modifier
                .padding(top = 7.dp)
                .fillMaxWidth()
                .height(2.dp)
                .background(if (selected) Lime else Color.Transparent)
        )
    }
}

@Composable
private fun ConsoleListHead(state: RequestsUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (state.query.isBlank()) "REQUEST / STATUS" else "${state.visibleCount} MATCHES",
            style = mono.copy(fontSize = 8.sp, letterSpacing = 1.3.sp),
            color = Faint
        )
        Text(
            text = state.mode.titleLabel().uppercase(),
            style = mono.copy(fontSize = 8.sp, letterSpacing = 0.9.sp),
            color = Muted
        )
    }
}

@Composable
private fun ConsoleRow(
    row: RequestRowUi,
    mode: RequestsListMode,
    compact: Boolean,
    onAction: (RequestsAction) -> Unit
) {
    val received = mode == RequestsListMode.RECEIVED
    val verticalPadding = if (compact) 8.dp else 10.dp

    SharySurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 62.dp),
        shape = RoundedCornerShape(9.dp),
        containerColor = Panel,
        borderColor = Line,
        borderWidth = 1.dp,
        selected = row.isActive,
        selectedContainerColor = SelectedPanel,
        selectedBorderColor = Lime.copy(alpha = 0.55f),
        selectedBorderWidth = 1.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .padding(start = 10.dp)
                    .size(34.dp)
                    .background(Panel2, RoundedCornerShape(7.dp))
                    .border(1.dp, Line, RoundedCornerShape(7.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = senderInitials(row.senderName),
                    style = mono.copy(
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp
                    ),
                    color = Cyan
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onAction(RequestsAction.CardTapped(row.id)) }
                    .padding(horizontal = 10.dp, vertical = verticalPadding)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = row.senderName,
                        style = mono.copy(
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.1).sp
                        ),
                        color = TextMain,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = row.timestampLabel,
                        style = mono.copy(fontSize = 8.sp, letterSpacing = 0.4.sp),
                        color = Faint,
                        maxLines = 1
                    )
                }
                Text(
                    text = compactFieldCountLabel(row.fieldCount) +
                        if (row.fieldKeys.isEmpty()) {
                            ""
                        } else {
                            " · " + row.fieldKeys.joinToString(" · ")
                        },
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 9.sp,
                        letterSpacing = 0.1.sp,
                        color = Muted
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 3.dp)
                )
                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SharyStatusBadge(
                        label = row.statusLabel,
                        tone = row.statusTone.toSharyStatusTone()
                    )
                    if (row.showMatchAction) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "MATCH →",
                            style = mono.copy(fontSize = 8.sp, letterSpacing = 0.8.sp),
                            color = Lime,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable {
                                    onAction(RequestsAction.MatchRequested(row.id))
                                }
                                .padding(vertical = 16.dp)
                        )
                    }
                }
            }
            if (received) {
                ConsoleSelectionToggle(
                    selected = row.isActive,
                    onToggle = { onAction(RequestsAction.SelectionToggled(row.id)) }
                )
            } else {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color(0xFF4A5764),
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun ConsoleSelectionToggle(selected: Boolean, onToggle: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .toggleable(
                value = selected,
                role = Role.Checkbox,
                onValueChange = { onToggle() }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(19.dp)
                .background(
                    color = if (selected) Lime else Color.Transparent,
                    shape = RoundedCornerShape(4.dp)
                )
                .border(
                    width = 1.5.dp,
                    color = if (selected) Lime else Color(0xFF3A4654),
                    shape = RoundedCornerShape(4.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = LimeInk,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun ConsoleDockBar(dock: RequestsDockUi, onAction: (RequestsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 50.dp)
                .border(1.dp, Line, RoundedCornerShape(9.dp))
                .clickable { onAction(RequestsAction.ClearSelectionClicked) }
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${dock.selectedCount} SEL",
                style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.8.sp),
                color = Muted
            )
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 50.dp)
                .background(Lime, RoundedCornerShape(9.dp))
                .clickable { onAction(RequestsAction.DockPrimaryClicked) }
                .semantics(mergeDescendants = true) {
                    contentDescription = dock.primaryContentDescription
                }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = dock.primaryLabel,
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = LimeInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = dock.primaryDestination.icon(),
                contentDescription = null,
                tint = LimeInk,
                modifier = Modifier.size(16.dp)
            )
        }
        if (dock.canDeleteSelection) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(Panel, RoundedCornerShape(9.dp))
                    .border(1.dp, Danger.copy(alpha = 0.45f), RoundedCornerShape(9.dp))
                    .clickable { onAction(RequestsAction.DeleteDraftFieldsRequested) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete selected requested keys",
                    tint = Danger,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun ConsoleShelfBar(state: RequestsUiState, onAction: (RequestsAction) -> Unit) {
    val cloud = state.cloud
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 50.dp)
                .background(Lime, RoundedCornerShape(9.dp))
                .clickable { onAction(RequestsAction.ShelfPrimaryClicked) }
                .semantics(mergeDescendants = true) {
                    contentDescription = state.shelf.primaryContentDescription
                }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = state.shelf.primaryLabel,
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = LimeInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = state.shelf.primaryDestination.icon(),
                contentDescription = null,
                tint = LimeInk,
                modifier = Modifier.size(18.dp)
            )
        }
        Surface(
            onClick = { onAction(RequestsAction.CloudInboxClicked) },
            shape = RoundedCornerShape(9.dp),
            color = Panel,
            border = BorderStroke(1.dp, Line)
        ) {
            Row(
                modifier = Modifier
                    .heightIn(min = 50.dp)
                    .semantics {
                        contentDescription = "Cloud inbox. ${cloud.contentDescription}"
                    }
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CloudDownload,
                    contentDescription = null,
                    tint = if (cloud.ready) Cyan else Faint,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (cloud.ready) "CLOUD" else "OFFLINE",
                    style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.8.sp),
                    color = if (cloud.ready) Muted else Faint
                )
            }
        }
    }
}

@Composable
private fun ConsoleNavigationBar(onAction: (RequestsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0A0C10))
            .navigationBarsPadding()
            .height(54.dp)
    ) {
        ConsoleNavItem(
            label = "FIELDS",
            selected = false,
            icon = Icons.AutoMirrored.Filled.List,
            onClick = { onAction(RequestsAction.SectionSelected(RequestsSectionTab.FIELDS)) },
            modifier = Modifier.weight(1f)
        )
        ConsoleNavItem(
            label = "CONNECT",
            selected = false,
            icon = Icons.Default.Link,
            onClick = { onAction(RequestsAction.SectionSelected(RequestsSectionTab.CONNECT)) },
            modifier = Modifier.weight(1f)
        )
        ConsoleNavItem(
            label = "CONTACTS",
            selected = false,
            icon = Icons.Default.Person,
            onClick = { onAction(RequestsAction.SectionSelected(RequestsSectionTab.CONTACTS)) },
            modifier = Modifier.weight(1f)
        )
        ConsoleNavItem(
            label = RequestsSectionTab.REQUESTS.navigationLabel().uppercase(),
            selected = true,
            icon = Icons.Default.Description,
            onClick = { onAction(RequestsAction.SectionSelected(RequestsSectionTab.REQUESTS)) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ConsoleNavItem(
    label: String,
    selected: Boolean,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .selectable(selected = selected, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) Lime else Faint,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = mono.copy(fontSize = 7.5.sp, letterSpacing = 0.8.sp),
            color = if (selected) Lime else Faint,
            modifier = Modifier.padding(top = 1.dp)
        )
    }
}

@Composable
private fun ConsoleEmpty(state: RequestsUiState, onAction: (RequestsAction) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (state.query.isBlank()) "NO REQUESTS" else "NO MATCHES",
            style = mono.copy(fontSize = 11.sp, letterSpacing = 1.4.sp),
            color = Lime
        )
        Text(
            text = state.empty.title.ifBlank { "No requests" },
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp
            ),
            color = TextMain,
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(
            text = state.empty.body,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = Muted
            ),
            modifier = Modifier.padding(top = 6.dp)
        )
        if (state.empty.actionLabel.isNotBlank()) {
            Row(
                modifier = Modifier
                    .padding(top = 18.dp)
                    .heightIn(min = 48.dp)
                    .background(Lime, RoundedCornerShape(9.dp))
                    .clickable { onAction(RequestsAction.EmptyActionClicked) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = state.empty.actionLabel.uppercase(),
                    style = mono.copy(fontSize = 9.sp, letterSpacing = 0.9.sp),
                    color = LimeInk
                )
                Spacer(Modifier.width(7.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = LimeInk,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private fun RequestsDockDestination.icon(): ImageVector = when (this) {
    RequestsDockDestination.MATCH_FIELDS -> Icons.Default.Compare
    RequestsDockDestination.ADD_REQUESTED_KEY -> Icons.Default.Add
}

private fun RequestsShelfDestination.icon(): ImageVector = when (this) {
    RequestsShelfDestination.ADD_REQUEST -> Icons.Default.Add
    RequestsShelfDestination.MATCH_FIELDS -> Icons.Default.Compare
}
