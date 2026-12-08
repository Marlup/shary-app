package com.shary.app.ui.screens.request.variants.canvas

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.shary.app.ui.screens.request.variants.fieldCountLabel
import com.shary.app.ui.screens.request.variants.navigationLabel
import com.shary.app.ui.screens.request.variants.receivedModeLabel
import com.shary.app.ui.screens.request.variants.senderInitials
import com.shary.app.ui.screens.request.variants.titleLabel
import com.shary.app.ui.screens.request.variants.toSharyStatusTone
import com.shary.app.ui.theme.GupterFamily
import com.shary.app.ui.theme.JetBrainsMonoFamily
import com.shary.app.ui.theme.OutfitFamily

private val Ivory = Color(0xFFFAF7F2)
private val Card = Color(0xFFFFFFFF)
private val Ink = Color(0xFF23211C)
private val Muted = Color(0xFF7B756A)
private val Faint = Color(0xFFA39C90)
private val Line = Color(0xFFE7E0D5)
private val Terracotta = Color(0xFFB4552D)
private val TerracottaSoft = Color(0xFFF6E6DE)
private val Teal = Color(0xFF1F5F5B)
private val TealSoft = Color(0xFFE3F0EE)
private val Dark = Color(0xFF2A2721)
private val Cream = Color(0xFFFFF9F0)
private val KeySurface = Color(0xFFF4EFE7)

private val micro = TextStyle(
    fontFamily = JetBrainsMonoFamily,
    fontSize = 9.sp,
    letterSpacing = 0.9.sp
)

/**
 * Canvas Requests layout: an ivory surface of soft cards, serif sender names,
 * and terracotta/teal accents. Status keeps the shared badge vocabulary so the
 * words, not the tint, carry the meaning.
 */
@Composable
fun CanvasRequestsScreen(
    state: RequestsUiState,
    onAction: (RequestsAction) -> Unit,
    snackbarHost: @Composable () -> Unit
) {
    val dock = state.dock

    Scaffold(
        containerColor = Ivory,
        topBar = {
            Column(modifier = Modifier.statusBarsPadding()) {
                CanvasHeader(state, onAction)
                CanvasSearchRow(state, onAction)
                CanvasModeRow(state, onAction)
            }
        },
        bottomBar = {
            Column {
                if (dock != null) {
                    CanvasDockBar(dock = dock, onAction = onAction)
                } else {
                    CanvasShelfBar(state = state, onAction = onAction)
                }
                CanvasNavigationBar(onAction = onAction)
            }
        },
        snackbarHost = snackbarHost
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Ivory)
        ) {
            if (state.rows.isEmpty()) {
                CanvasEmpty(state = state, onAction = onAction)
            } else {
                CanvasGroupHead(state)
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 2.dp,
                        bottom = 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    items(
                        items = state.rows,
                        key = { row -> "${state.mode.name}:${row.id}" }
                    ) { row ->
                        CanvasRequestCard(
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
private fun CanvasHeader(state: RequestsUiState, onAction: (RequestsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 8.dp, top = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "PERSONAL VAULT",
                style = micro.copy(fontSize = 9.sp, letterSpacing = 1.7.sp),
                color = Faint
            )
            Text(
                text = "Requests",
                style = TextStyle(
                    fontFamily = GupterFamily,
                    fontSize = 34.sp,
                    lineHeight = 38.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.6).sp
                ),
                color = Ink,
                modifier = Modifier.padding(top = 2.dp)
            )
            Text(
                text = "${state.receivedCount} received · ${state.visibleCount} in view",
                style = TextStyle(fontFamily = OutfitFamily, fontSize = 12.sp),
                color = Muted,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        CanvasOverflowMenu(onAction)
    }
}

@Composable
private fun CanvasOverflowMenu(onAction: (RequestsAction) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "More options",
                tint = Muted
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
private fun CanvasSearchRow(state: RequestsUiState, onAction: (RequestsAction) -> Unit) {
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = Card,
        border = BorderStroke(1.dp, Line),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp)
            .heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(horizontal = 13.dp, vertical = 12.dp),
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
                    fontSize = 13.5.sp,
                    color = Ink
                ),
                cursorBrush = SolidColor(Terracotta),
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 9.dp),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (state.query.isBlank()) {
                            Text(
                                text = "Search requests",
                                style = TextStyle(
                                    fontFamily = OutfitFamily,
                                    fontSize = 13.5.sp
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
                    text = "Clear",
                    style = TextStyle(
                        fontFamily = OutfitFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Terracotta,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable { onAction(RequestsAction.QueryChanged("")) }
                        .padding(horizontal = 8.dp, vertical = 15.dp)
                )
            }
        }
    }
}

@Composable
private fun CanvasModeRow(state: RequestsUiState, onAction: (RequestsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CanvasModePill(
            label = receivedModeLabel(state.receivedCount, RequestsListMode.RECEIVED),
            selected = state.mode == RequestsListMode.RECEIVED,
            onClick = { onAction(RequestsAction.ModeSelected(RequestsListMode.RECEIVED)) },
            modifier = Modifier.weight(1f)
        )
        CanvasModePill(
            label = receivedModeLabel(state.receivedCount, RequestsListMode.SENT),
            selected = state.mode == RequestsListMode.SENT,
            onClick = { onAction(RequestsAction.ModeSelected(RequestsListMode.SENT)) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CanvasModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .background(
                color = if (selected) TealSoft else Card,
                shape = RoundedCornerShape(13.dp)
            )
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) Teal else Line,
                shape = RoundedCornerShape(13.dp)
            )
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Teal,
                modifier = Modifier
                    .padding(end = 6.dp)
                    .size(14.dp)
            )
        }
        Text(
            text = label,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 12.5.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = if (selected) Teal else Muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CanvasGroupHead(state: RequestsUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 22.dp, end = 22.dp, top = 2.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            text = state.mode.titleLabel(),
            style = TextStyle(
                fontFamily = GupterFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.2).sp
            ),
            color = Ink
        )
        Text(
            text = if (state.visibleCount == 1) "01" else state.visibleCount.toString().padStart(2, '0'),
            style = micro.copy(fontSize = 9.sp, letterSpacing = 1.2.sp),
            color = Faint
        )
    }
}

@Composable
private fun CanvasRequestCard(
    row: RequestRowUi,
    mode: RequestsListMode,
    compact: Boolean,
    onAction: (RequestsAction) -> Unit
) {
    val received = mode == RequestsListMode.RECEIVED
    val avatarBg = if (received) TerracottaSoft else TealSoft
    val avatarFg = if (received) Terracotta else Teal
    val verticalPadding = if (compact) 11.dp else 14.dp

    SharySurfaceCard(
        shape = RoundedCornerShape(16.dp),
        containerColor = Card,
        borderColor = Line,
        borderWidth = 1.dp,
        selected = row.isActive,
        selectedContainerColor = Card,
        selectedBorderColor = Teal,
        selectedBorderWidth = 1.5.dp,
        shadowElevation = if (row.isActive) 3.dp else 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAction(RequestsAction.CardTapped(row.id)) }
                    .padding(verticalPadding)
                    .padding(start = 14.dp, end = if (received) 48.dp else 14.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(avatarBg, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = senderInitials(row.senderName),
                            style = TextStyle(
                                fontFamily = GupterFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = avatarFg
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = row.senderName,
                            style = TextStyle(
                                fontFamily = GupterFamily,
                                fontSize = 18.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = (-0.1).sp
                            ),
                            color = Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = fieldCountLabel(row.fieldCount),
                            style = TextStyle(
                                fontFamily = OutfitFamily,
                                fontSize = 11.5.sp
                            ),
                            color = Muted,
                            modifier = Modifier.padding(top = 1.dp)
                        )
                    }
                    Text(
                        text = row.timestampLabel,
                        style = micro.copy(fontSize = 9.sp, letterSpacing = 0.3.sp),
                        color = Faint,
                        maxLines = 1
                    )
                }
                if (row.fieldKeys.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = KeySurface,
                        modifier = Modifier.padding(top = 10.dp)
                    ) {
                        Text(
                            text = row.fieldKeys.joinToString("  ·  "),
                            style = TextStyle(
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 9.5.sp,
                                letterSpacing = 0.2.sp
                            ),
                            color = Muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SharyStatusBadge(
                        label = row.statusLabel,
                        tone = row.statusTone.toSharyStatusTone()
                    )
                    if (row.showMatchAction) {
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Match →",
                            style = TextStyle(
                                fontFamily = OutfitFamily,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = Terracotta,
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
                CanvasSelectionToggle(
                    selected = row.isActive,
                    onToggle = { onAction(RequestsAction.SelectionToggled(row.id)) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                )
            }
        }
    }
}

@Composable
private fun CanvasSelectionToggle(
    selected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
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
                .size(22.dp)
                .background(
                    color = if (selected) Teal else Card,
                    shape = CircleShape
                )
                .border(
                    width = 1.5.dp,
                    color = if (selected) Teal else Line,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun CanvasDockBar(dock: RequestsDockUi, onAction: (RequestsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 52.dp)
                .background(TerracottaSoft, RoundedCornerShape(16.dp))
                .clickable { onAction(RequestsAction.ClearSelectionClicked) }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${dock.selectedCount} selected",
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = Terracotta
            )
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 52.dp)
                .background(Dark, RoundedCornerShape(16.dp))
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
                    fontWeight = FontWeight.SemiBold
                ),
                color = Cream,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = dock.primaryDestination.icon(),
                contentDescription = null,
                tint = Cream,
                modifier = Modifier.size(15.dp)
            )
        }
        if (dock.canDeleteSelection) {
            Surface(
                onClick = { onAction(RequestsAction.DeleteDraftFieldsRequested) },
                shape = RoundedCornerShape(16.dp),
                color = Card,
                border = BorderStroke(1.dp, Terracotta.copy(alpha = 0.35f)),
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete selected requested keys",
                        tint = Terracotta,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CanvasShelfBar(state: RequestsUiState, onAction: (RequestsAction) -> Unit) {
    val cloud = state.cloud
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 56.dp)
                .background(Dark, RoundedCornerShape(18.dp))
                .clickable { onAction(RequestsAction.ShelfPrimaryClicked) }
                .semantics(mergeDescendants = true) {
                    contentDescription = state.shelf.primaryContentDescription
                }
                .padding(start = 18.dp, end = 10.dp, top = 9.dp, bottom = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = state.shelf.primaryLabel,
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.1.sp
                ),
                color = Cream,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(Terracotta, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = state.shelf.primaryDestination.icon(),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        Surface(
            onClick = { onAction(RequestsAction.CloudInboxClicked) },
            shape = RoundedCornerShape(18.dp),
            color = Card,
            border = BorderStroke(1.dp, Line),
            modifier = Modifier.size(56.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .semantics {
                        contentDescription = "Cloud inbox. ${cloud.contentDescription}"
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CloudDownload,
                    contentDescription = null,
                    tint = if (cloud.ready) Teal else Faint,
                    modifier = Modifier.size(20.dp)
                )
                if (cloud.ready) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(11.dp)
                            .size(7.dp)
                            .background(Color(0xFF2E8A66), CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
private fun CanvasNavigationBar(onAction: (RequestsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Ivory)
            .navigationBarsPadding()
            .height(56.dp)
    ) {
        CanvasNavItem(
            label = "Fields",
            selected = false,
            icon = Icons.AutoMirrored.Filled.List,
            onClick = { onAction(RequestsAction.SectionSelected(RequestsSectionTab.FIELDS)) },
            modifier = Modifier.weight(1f)
        )
        CanvasNavItem(
            label = "Connect",
            selected = false,
            icon = Icons.Default.Link,
            onClick = { onAction(RequestsAction.SectionSelected(RequestsSectionTab.CONNECT)) },
            modifier = Modifier.weight(1f)
        )
        CanvasNavItem(
            label = "Contacts",
            selected = false,
            icon = Icons.Default.Person,
            onClick = { onAction(RequestsAction.SectionSelected(RequestsSectionTab.CONTACTS)) },
            modifier = Modifier.weight(1f)
        )
        CanvasNavItem(
            label = RequestsSectionTab.REQUESTS.navigationLabel(),
            selected = true,
            icon = Icons.Default.Description,
            onClick = { onAction(RequestsAction.SectionSelected(RequestsSectionTab.REQUESTS)) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CanvasNavItem(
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
            tint = if (selected) Teal else Faint,
            modifier = Modifier.size(17.dp)
        )
        Text(
            text = label,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 9.5.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = if (selected) Teal else Muted,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
private fun CanvasEmpty(state: RequestsUiState, onAction: (RequestsAction) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Card,
            border = BorderStroke(1.dp, Line),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text(
                    text = state.empty.title.ifBlank { "No requests" },
                    style = TextStyle(
                        fontFamily = GupterFamily,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.3).sp
                    ),
                    color = Ink
                )
                Text(
                    text = state.empty.body,
                    style = TextStyle(
                        fontFamily = OutfitFamily,
                        fontSize = 12.5.sp,
                        lineHeight = 19.sp,
                        color = Muted
                    ),
                    modifier = Modifier.padding(top = 6.dp)
                )
                if (state.empty.actionLabel.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .padding(top = 18.dp)
                            .heightIn(min = 48.dp)
                            .background(Terracotta, RoundedCornerShape(13.dp))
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
                            color = Color.White
                        )
                        Spacer(Modifier.width(7.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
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
