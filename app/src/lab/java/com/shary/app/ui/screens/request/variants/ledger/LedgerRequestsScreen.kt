package com.shary.app.ui.screens.request.variants.ledger

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import com.shary.app.ui.screens.request.contract.RequestsStatusTone
import com.shary.app.ui.screens.request.contract.RequestsUiState
import com.shary.app.ui.screens.request.variants.fieldCountLabel
import com.shary.app.ui.screens.request.variants.navigationLabel
import com.shary.app.ui.screens.request.variants.receivedModeLabel
import com.shary.app.ui.screens.request.variants.toSharyStatusTone
import com.shary.app.ui.theme.JetBrainsMonoFamily
import com.shary.app.ui.theme.OutfitFamily

private val Paper = Color(0xFFF7F6F2)
private val PaperPure = Color(0xFFFFFFFF)
private val Ink = Color(0xFF131619)
private val Muted = Color(0xFF6E6C64)
private val Faint = Color(0xFF98958C)
private val Line = Color(0xFFDDD9CF)
private val LineStrong = Color(0xFFC8C3B6)
private val Accent = Color(0xFF0F5C4A)
private val AccentSoft = Color(0xFFE4F0EA)
private val Amber = Color(0xFF8A5A12)
private val Danger = Color(0xFF9A3C1C)
private val DangerLine = Color(0xFFE4C3B6)

private val mono = TextStyle(
    fontFamily = JetBrainsMonoFamily,
    fontSize = 10.sp,
    letterSpacing = 0.6.sp
)

/**
 * Ledger Requests layout: a paper register of hairlines, monospaced facts, and
 * one green accent. Status is carried by the rail, the word, and the match
 * count, never by colour alone.
 */
@Composable
fun LedgerRequestsScreen(
    state: RequestsUiState,
    onAction: (RequestsAction) -> Unit,
    snackbarHost: @Composable () -> Unit
) {
    val dock = state.dock

    Scaffold(
        containerColor = Paper,
        topBar = {
            Column(modifier = Modifier.statusBarsPadding()) {
                LedgerHeader(state, onAction)
                LedgerSearchRow(state, onAction)
                LedgerModeRow(state, onAction)
                LedgerListHead(state)
            }
        },
        bottomBar = {
            Column {
                if (dock != null) {
                    LedgerDockBar(dock = dock, onAction = onAction)
                } else {
                    LedgerShelfBar(state = state, onAction = onAction)
                }
                LedgerNavigationBar(onAction = onAction)
            }
        },
        snackbarHost = snackbarHost
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Paper)
        ) {
            if (state.rows.isEmpty()) {
                LedgerEmpty(state = state, onAction = onAction)
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(
                        items = state.rows,
                        key = { row -> "${state.mode.name}:${row.id}" }
                    ) { row ->
                        LedgerRow(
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
private fun LedgerHeader(state: RequestsUiState, onAction: (RequestsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 8.dp, top = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "SHARY / EXCHANGE",
                style = mono.copy(fontSize = 9.sp, letterSpacing = 1.6.sp),
                color = Muted
            )
            Text(
                text = "Requests",
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 30.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.6).sp
                ),
                color = Ink
            )
            Text(
                text = "${state.receivedCount} received · ${state.visibleCount} in view",
                style = mono.copy(fontSize = 10.sp, letterSpacing = 0.2.sp),
                color = Muted,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        LedgerOverflowMenu(onAction)
    }
}

@Composable
private fun LedgerOverflowMenu(onAction: (RequestsAction) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "More options",
                tint = Ink
            )
        }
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
private fun LedgerSearchRow(state: RequestsUiState, onAction: (RequestsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 14.dp)
            .heightIn(min = 48.dp)
            .drawBehind {
                drawLine(
                    color = Ink,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.5.dp.toPx()
                )
            }
            .padding(bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            tint = Muted,
            modifier = Modifier.size(15.dp)
        )
        BasicTextField(
            value = state.query,
            onValueChange = { onAction(RequestsAction.QueryChanged(it)) },
            singleLine = true,
            textStyle = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 14.sp,
                color = Ink
            ),
            cursorBrush = SolidColor(Accent),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 9.dp),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (state.query.isBlank()) {
                        Text(
                            text = "Search requests",
                            style = TextStyle(fontFamily = OutfitFamily, fontSize = 14.sp),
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
                style = mono.copy(fontSize = 9.sp, letterSpacing = 0.8.sp),
                color = Accent,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable { onAction(RequestsAction.QueryChanged("")) }
                    .padding(horizontal = 8.dp, vertical = 15.dp)
            )
        }
    }
}

@Composable
private fun LedgerModeRow(state: RequestsUiState, onAction: (RequestsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(26.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LedgerModeTab(
            label = receivedModeLabel(state.receivedCount, RequestsListMode.RECEIVED).uppercase(),
            selected = state.mode == RequestsListMode.RECEIVED,
            onClick = { onAction(RequestsAction.ModeSelected(RequestsListMode.RECEIVED)) }
        )
        LedgerModeTab(
            label = "SENT",
            selected = state.mode == RequestsListMode.SENT,
            onClick = { onAction(RequestsAction.ModeSelected(RequestsListMode.SENT)) }
        )
    }
}

@Composable
private fun LedgerModeTab(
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
                fontSize = 9.5.sp,
                letterSpacing = 0.9.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) Ink else Muted
        )
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .fillMaxWidth()
                .height(2.dp)
                .background(if (selected) Accent else Color.Transparent)
        )
    }
}

@Composable
private fun LedgerListHead(state: RequestsUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (state.query.isBlank()) "ALL REQUESTS" else "${state.visibleCount} RESULTS",
            style = mono.copy(fontSize = 9.sp, letterSpacing = 1.4.sp),
            color = Faint
        )
        Text(
            text = "${state.visibleCount} IN VIEW",
            style = mono.copy(fontSize = 9.sp, letterSpacing = 0.8.sp),
            color = Faint
        )
    }
}

@Composable
private fun LedgerRow(
    row: RequestRowUi,
    mode: RequestsListMode,
    compact: Boolean,
    onAction: (RequestsAction) -> Unit
) {
    val received = mode == RequestsListMode.RECEIVED
    val statusColor = row.statusTone.railColor()
    val verticalPadding = if (compact) 8.dp else 12.dp

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (row.isActive) AccentSoft else Color.Transparent)
                .drawBehind {
                    drawRect(
                        color = if (row.isActive) Accent else statusColor,
                        size = Size(3.dp.toPx(), size.height)
                    )
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 72.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onAction(RequestsAction.CardTapped(row.id)) }
                        .padding(
                            start = 14.dp,
                            end = 8.dp,
                            top = verticalPadding,
                            bottom = verticalPadding
                        )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = row.senderName,
                            style = mono.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.1).sp
                            ),
                            color = Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = row.timestampLabel,
                            style = mono.copy(fontSize = 9.sp),
                            color = Faint,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = fieldCountLabel(row.fieldCount),
                        style = TextStyle(
                            fontFamily = OutfitFamily,
                            fontSize = 11.5.sp,
                            color = Muted
                        ),
                        modifier = Modifier.padding(top = 3.dp)
                    )
                    if (row.fieldKeys.isNotEmpty()) {
                        Text(
                            text = row.fieldKeys.joinToString("   ·   "),
                            style = mono.copy(fontSize = 10.sp, letterSpacing = 0.1.sp),
                            color = Color(0xFF3D3B36),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SharyStatusBadge(
                            label = row.statusLabel,
                            tone = row.statusTone.toSharyStatusTone()
                        )
                        if (row.showMatchAction) {
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "MATCH FIELDS →",
                                style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.8.sp),
                                color = Accent,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable {
                                        onAction(RequestsAction.MatchRequested(row.id))
                                    }
                                    .padding(vertical = 15.dp)
                            )
                        }
                    }
                }
                if (received) {
                    LedgerSelectionToggle(
                        selected = row.isActive,
                        onToggle = { onAction(RequestsAction.SelectionToggled(row.id)) }
                    )
                }
            }
        }
        HorizontalDivider(color = Line, thickness = 1.dp)
    }
}

@Composable
private fun LedgerSelectionToggle(selected: Boolean, onToggle: () -> Unit) {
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
                    color = if (selected) Accent else Color.Transparent,
                    shape = RoundedCornerShape(4.dp)
                )
                .border(
                    width = 1.5.dp,
                    color = if (selected) Accent else LineStrong,
                    shape = RoundedCornerShape(4.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = PaperPure,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun LedgerDockBar(dock: RequestsDockUi, onAction: (RequestsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PaperPure)
            .border(width = 1.dp, color = LineStrong)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clickable { onAction(RequestsAction.ClearSelectionClicked) },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Clear selection",
                tint = Muted,
                modifier = Modifier.size(18.dp)
            )
        }
        if (dock.canDeleteSelection) {
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .border(1.dp, DangerLine, RoundedCornerShape(8.dp))
                    .clickable { onAction(RequestsAction.DeleteDraftFieldsRequested) }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DELETE ${dock.selectedCount}",
                    style = mono.copy(fontSize = 9.5.sp, letterSpacing = 0.5.sp),
                    color = Danger
                )
            }
            Spacer(Modifier.width(10.dp))
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .background(Accent, RoundedCornerShape(8.dp))
                .clickable { onAction(RequestsAction.DockPrimaryClicked) }
                .semantics(mergeDescendants = true) {
                    contentDescription = dock.primaryContentDescription
                }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = dock.primaryLabel,
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = PaperPure
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = dock.primaryDestination.icon(),
                contentDescription = null,
                tint = PaperPure,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun LedgerShelfBar(state: RequestsUiState, onAction: (RequestsAction) -> Unit) {
    val cloud = state.cloud
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Paper)
            .border(width = 1.dp, color = LineStrong)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 52.dp)
                .border(
                    width = 1.dp,
                    color = if (cloud.ready) LineStrong else Line,
                    shape = RoundedCornerShape(8.dp)
                )
                .clickable { onAction(RequestsAction.CloudInboxClicked) }
                .semantics(mergeDescendants = true) {
                    contentDescription = cloud.contentDescription
                }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(
                        if (cloud.ready) Color(0xFF2E8A66) else Faint,
                        RoundedCornerShape(50)
                    )
            )
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = "Cloud inbox",
                    style = TextStyle(
                        fontFamily = OutfitFamily,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = if (cloud.ready) Ink else Muted
                )
                Text(
                    text = if (cloud.ready) "Ready" else "Unavailable",
                    style = mono.copy(fontSize = 8.sp, letterSpacing = 0.6.sp),
                    color = Faint
                )
            }
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 52.dp)
                .background(Accent, RoundedCornerShape(8.dp))
                .clickable { onAction(RequestsAction.ShelfPrimaryClicked) }
                .semantics(mergeDescendants = true) {
                    contentDescription = state.shelf.primaryContentDescription
                }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = state.shelf.primaryDestination.icon(),
                contentDescription = null,
                tint = PaperPure,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = state.shelf.primaryLabel,
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = PaperPure,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LedgerNavigationBar(onAction: (RequestsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Paper)
            .navigationBarsPadding()
            .height(56.dp)
            .drawBehind {
                drawLine(
                    color = LineStrong,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx()
                )
            }
    ) {
        LedgerNavItem(
            label = "Fields",
            selected = false,
            icon = Icons.AutoMirrored.Filled.List,
            onClick = { onAction(RequestsAction.SectionSelected(RequestsSectionTab.FIELDS)) },
            modifier = Modifier.weight(1f)
        )
        LedgerNavItem(
            label = "Connect",
            selected = false,
            icon = Icons.Default.Link,
            onClick = { onAction(RequestsAction.SectionSelected(RequestsSectionTab.CONNECT)) },
            modifier = Modifier.weight(1f)
        )
        LedgerNavItem(
            label = "Contacts",
            selected = false,
            icon = Icons.Default.Person,
            onClick = { onAction(RequestsAction.SectionSelected(RequestsSectionTab.CONTACTS)) },
            modifier = Modifier.weight(1f)
        )
        LedgerNavItem(
            label = RequestsSectionTab.REQUESTS.navigationLabel(),
            selected = true,
            icon = Icons.Default.Description,
            onClick = { onAction(RequestsAction.SectionSelected(RequestsSectionTab.REQUESTS)) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun LedgerNavItem(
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
            tint = if (selected) Accent else Muted,
            modifier = Modifier.size(17.dp)
        )
        Text(
            text = label,
            style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.3.sp),
            color = if (selected) Accent else Muted,
            modifier = Modifier.padding(top = 1.dp)
        )
    }
}

@Composable
private fun LedgerEmpty(state: RequestsUiState, onAction: (RequestsAction) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        SharySurfaceCard(
            shape = RoundedCornerShape(6.dp),
            containerColor = PaperPure,
            borderColor = LineStrong,
            borderWidth = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text(
                    text = if (state.query.isBlank()) "REGISTER EMPTY" else "NO MATCHES",
                    style = mono.copy(fontSize = 9.sp, letterSpacing = 1.4.sp),
                    color = Accent
                )
                Text(
                    text = state.empty.title.ifBlank { "No requests" },
                    style = TextStyle(
                        fontFamily = OutfitFamily,
                        fontSize = 24.sp,
                        lineHeight = 28.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.4).sp
                    ),
                    color = Ink,
                    modifier = Modifier.padding(top = 10.dp)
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
                            .background(Accent, RoundedCornerShape(8.dp))
                            .clickable { onAction(RequestsAction.EmptyActionClicked) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.empty.actionLabel,
                            style = TextStyle(
                                fontFamily = OutfitFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = PaperPure
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = PaperPure,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun RequestsStatusTone.railColor(): Color = when (this) {
    RequestsStatusTone.RECEIVED -> Accent
    RequestsStatusTone.PENDING -> Amber
    RequestsStatusTone.SENT -> Accent
    RequestsStatusTone.PARTIAL -> Amber
    RequestsStatusTone.FAILED -> Danger
}

private fun RequestsDockDestination.icon(): ImageVector = when (this) {
    RequestsDockDestination.MATCH_FIELDS -> Icons.Default.Compare
    RequestsDockDestination.ADD_REQUESTED_KEY -> Icons.Default.Add
}

private fun RequestsShelfDestination.icon(): ImageVector = when (this) {
    RequestsShelfDestination.ADD_REQUEST -> Icons.Default.Add
    RequestsShelfDestination.MATCH_FIELDS -> Icons.Default.Compare
}
