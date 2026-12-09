package com.shary.app.ui.screens.field.variants.console

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Inbox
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shary.app.core.designsystem.SharySurfaceCard
import com.shary.app.core.designsystem.displayColor
import com.shary.app.ui.components.shimmer
import com.shary.app.ui.screens.field.contract.FIELDS_FILTER_ALL
import com.shary.app.ui.screens.field.contract.FieldRowUi
import com.shary.app.ui.screens.field.contract.FieldsAction
import com.shary.app.ui.screens.field.contract.FieldsSectionTab
import com.shary.app.ui.screens.field.contract.FieldsUiState
import com.shary.app.ui.screens.field.variants.relativeAgeLabel
import com.shary.app.ui.screens.field.variants.toVariantTagVisual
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
private val TagColor = Color(0xFFB9A8FF)

private val mono = TextStyle(
    fontFamily = JetBrainsMonoFamily,
    fontSize = 10.sp,
    letterSpacing = 0.5.sp
)

/** Action-first dark Fields layout: command search, status switches, dense panels. */
@Composable
fun ConsoleFieldsScreen(
    state: FieldsUiState,
    onAction: (FieldsAction) -> Unit,
    snackbarHost: @Composable () -> Unit
) {
    Scaffold(
        containerColor = Bg,
        topBar = {
            Column(modifier = Modifier.statusBarsPadding()) {
                ConsoleStatusRow(state)
                ConsoleTitleRow(state, onAction)
                ConsoleCommand(state, onAction)
                ConsoleModes(state, onAction)
                ConsoleListHead(state)
            }
        },
        bottomBar = {
            Column {
                if (state.hasSelection) {
                    ConsoleSelectionBar(state, onAction)
                } else {
                    ConsoleDock(state, onAction)
                }
                ConsoleNavBar(onAction)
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
            if (state.load.showPartialBanner) {
                Text(
                    text = "PARTIAL DECRYPT · FIRST BATCH READY",
                    style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.9.sp),
                    color = Cyan,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                )
            }
            when {
                state.load.showSkeleton -> ConsoleSkeleton()
                state.rows.isEmpty() -> ConsoleEmpty(state, onAction)
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(items = state.rows, key = { it.key }) { row ->
                        ConsoleRow(row = row, selecting = state.hasSelection, onAction = onAction)
                    }
                    if (state.showBuildVaultNudge) {
                        item(key = "console-nudge") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Line, RoundedCornerShape(9.dp))
                                    .clickable { onAction(FieldsAction.AddFieldRequested) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "VAULT ALMOST EMPTY · ADD ANOTHER FIELD",
                                    style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.8.sp),
                                    color = Muted,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = Lime,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConsoleStatusRow(state: FieldsUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(
                        if (state.cloud.ready) Color(0xFF57C58F) else Faint,
                        RoundedCornerShape(50)
                    )
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = if (state.cloud.ready) {
                    "CLOUD ${state.cloud.statusLabel.uppercase()}"
                } else {
                    "LOCAL ONLY"
                },
                style = mono.copy(fontSize = 8.5.sp, letterSpacing = 1.1.sp),
                color = if (state.cloud.ready) Color(0xFF8FCBB2) else Faint
            )
        }
        Text(
            text = "AES · LOCAL",
            style = mono.copy(fontSize = 8.5.sp, letterSpacing = 1.1.sp),
            color = Faint
        )
    }
}

@Composable
private fun ConsoleTitleRow(state: FieldsUiState, onAction: (FieldsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            text = "Fields",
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
                text = "${state.totalCount} KEYS",
                style = mono.copy(fontSize = 9.sp, letterSpacing = 0.9.sp),
                color = Faint
            )
            ConsoleOverflow(onAction)
        }
    }
}

@Composable
private fun ConsoleOverflow(onAction: (FieldsAction) -> Unit) {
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
                text = { Text("Fields info") },
                onClick = {
                    expanded = false
                    onAction(FieldsAction.StatsRequested)
                }
            )
            DropdownMenuItem(
                text = { Text("Settings") },
                onClick = {
                    expanded = false
                    onAction(FieldsAction.SettingsRequested)
                }
            )
            DropdownMenuItem(
                text = { Text("Change password") },
                onClick = {
                    expanded = false
                    onAction(FieldsAction.ChangePasswordRequested)
                }
            )
            DropdownMenuItem(
                text = { Text("Log out") },
                onClick = {
                    expanded = false
                    onAction(FieldsAction.LogoutRequested)
                }
            )
        }
    }
}

@Composable
private fun ConsoleCommand(state: FieldsUiState, onAction: (FieldsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp)
            .background(Panel, RoundedCornerShape(10.dp))
            .border(1.dp, Line, RoundedCornerShape(10.dp))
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
            onValueChange = { onAction(FieldsAction.QueryChanged(it)) },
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
                            text = "Search fields…",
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
        ConsoleSortControl(state, onAction)
    }
}

@Composable
private fun ConsoleSortControl(state: FieldsUiState, onAction: (FieldsAction) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Text(
            text = state.sort.selectedLabel.uppercase(),
            style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.7.sp),
            color = Muted,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable { expanded = true }
                .padding(horizontal = 6.dp, vertical = 4.dp)
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            state.sort.options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            "${option.label} ${if (option.ascending) "↑" else "↓"}",
                            style = TextStyle(fontFamily = JetBrainsMonoFamily, fontSize = 11.sp)
                        )
                    },
                    onClick = {
                        expanded = false
                        onAction(FieldsAction.SortOptionSelected(option.parameterName))
                    }
                )
            }
        }
    }
}

@Composable
private fun ConsoleModes(state: FieldsUiState, onAction: (FieldsAction) -> Unit) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        items(state.filters) { filter ->
            val selected = filter == state.activeFilter
            val count = state.filterCounts[filter] ?: 0
            Column(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onAction(FieldsAction.TagFilterChanged(filter)) }
                    .padding(top = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = filter.uppercase(),
                        style = mono.copy(fontSize = 9.sp, letterSpacing = 1.0.sp),
                        color = if (selected) TextMain else Faint
                    )
                    if (count > 0) {
                        Text(
                            text = " $count",
                            style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.4.sp),
                            color = Faint
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .padding(top = 7.dp)
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(if (selected) Lime else Color.Transparent)
                )
            }
        }
    }
}

@Composable
private fun ConsoleListHead(state: FieldsUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (state.query.isBlank()) "KEY / VALUE" else "${state.visibleCount} MATCHES",
            style = mono.copy(fontSize = 8.sp, letterSpacing = 1.3.sp),
            color = Faint
        )
        Text(
            text = state.sort.selectedLabel.uppercase(),
            style = mono.copy(fontSize = 8.sp, letterSpacing = 0.9.sp),
            color = Muted
        )
    }
}

@Composable
private fun ConsoleRow(row: FieldRowUi, selecting: Boolean, onAction: (FieldsAction) -> Unit) {
    val tag = row.tag.toVariantTagVisual()
    SharySurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 62.dp),
        shape = RoundedCornerShape(9.dp),
        containerColor = Panel,
        borderColor = Line,
        borderWidth = 1.dp,
        selected = row.isSelected,
        selectedContainerColor = Color(0xFF1E2A22),
        selectedBorderColor = Lime.copy(alpha = 0.55f),
        selectedBorderWidth = 1.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .pointerInput(row.key) {
                        detectTapGestures(
                            onTap = { onAction(FieldsAction.CardTapped(row.key)) },
                            onLongPress = { onAction(FieldsAction.CopyRequested(row.key)) }
                        )
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = row.key,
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
                    row.alias?.let { alias ->
                        if (!row.isSensitive) {
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = alias,
                                style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.3.sp),
                                color = Faint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Text(
                    text = row.valueDisplay,
                    style = TextStyle(
                        fontFamily = OutfitFamily,
                        fontSize = 12.5.sp,
                        color = Color(0xFFB9C4CE)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = relativeAgeLabel(row.dateAddedEpochMs),
                        style = mono.copy(fontSize = 8.sp, letterSpacing = 0.4.sp),
                        color = Faint
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = tag.name.uppercase(),
                        style = mono.copy(fontSize = 8.sp, letterSpacing = 0.6.sp),
                        color = if (tag.name.isBlank()) {
                            Muted
                        } else {
                            tag.displayColor(TagColor).let { color ->
                                if (color.luminance() < 0.25f) TagColor else color
                            }
                        },
                        modifier = Modifier
                            .background(Panel2, RoundedCornerShape(4.dp))
                            .border(1.dp, Line, RoundedCornerShape(4.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
                if (row.typedValueLabel != null) {
                    Text(
                        text = row.typedValueLabel.uppercase(),
                        style = mono.copy(fontSize = 7.5.sp, letterSpacing = 0.6.sp),
                        color = Faint,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }
            }
            if (selecting) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .toggleable(
                            value = row.isSelected,
                            role = Role.Checkbox,
                            onValueChange = { onAction(FieldsAction.SelectionToggled(row.key)) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(19.dp)
                            .background(
                                color = if (row.isSelected) Lime else Color.Transparent,
                                shape = RoundedCornerShape(4.dp)
                            )
                            .border(
                                width = 1.5.dp,
                                color = if (row.isSelected) Lime else Color(0xFF3A4654),
                                shape = RoundedCornerShape(4.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (row.isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = LimeInk,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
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
private fun ConsoleDock(state: FieldsUiState, onAction: (FieldsAction) -> Unit) {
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
                .height(50.dp)
                .background(Lime, RoundedCornerShape(9.dp))
                .clickable { onAction(FieldsAction.AddFieldRequested) }
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Add field",
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = LimeInk,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = LimeInk,
                modifier = Modifier.size(18.dp)
            )
        }
        Surface(
            onClick = { onAction(FieldsAction.CloudInboxRequested) },
            shape = RoundedCornerShape(9.dp),
            color = Panel,
            border = androidx.compose.foundation.BorderStroke(1.dp, Line)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CloudDownload,
                    contentDescription = state.cloud.accessibilityLabel,
                    tint = if (state.cloud.ready) Cyan else Faint,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (state.cloud.ready) {
                        "CLOUD"
                    } else {
                        state.cloud.statusLabel.uppercase().ifBlank { "OFFLINE" }
                    },
                    style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.8.sp),
                    color = if (state.cloud.ready) Muted else Faint
                )
            }
        }
    }
}

@Composable
private fun ConsoleSelectionBar(state: FieldsUiState, onAction: (FieldsAction) -> Unit) {
    val send = state.sendCta ?: return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .height(50.dp)
                .border(1.dp, Line, RoundedCornerShape(9.dp))
                .clickable { onAction(FieldsAction.SelectionCleared) }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${state.selectedCount} SEL",
                style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.8.sp),
                color = Muted
            )
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .height(50.dp)
                .background(Lime, RoundedCornerShape(9.dp))
                .clickable { onAction(FieldsAction.SendFlowPrimaryClicked) }
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = send.label,
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = LimeInk,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = LimeInk,
                modifier = Modifier.size(16.dp)
            )
        }
        Box(
            modifier = Modifier
                .size(50.dp)
                .background(Panel, RoundedCornerShape(9.dp))
                .border(1.dp, Danger.copy(alpha = 0.45f), RoundedCornerShape(9.dp))
                .clickable { onAction(FieldsAction.DeleteSelectionRequested) },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete selected fields",
                tint = Danger,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ConsoleNavBar(onAction: (FieldsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0A0C10))
            .height(54.dp)
            .navigationBarsPadding()
    ) {
        ConsoleNavItem("FIELDS", true, { tint ->
            Icon(Icons.AutoMirrored.Filled.List, null, Modifier.size(16.dp), tint = tint)
        }, {}, Modifier.weight(1f))
        ConsoleNavItem("CONNECT", false, { tint ->
            Icon(Icons.Default.Link, null, Modifier.size(16.dp), tint = tint)
        }, { onAction(FieldsAction.SectionSelected(FieldsSectionTab.CONNECT)) }, Modifier.weight(1f))
        ConsoleNavItem("CONTACTS", false, { tint ->
            Icon(Icons.Default.Person, null, Modifier.size(16.dp), tint = tint)
        }, { onAction(FieldsAction.SectionSelected(FieldsSectionTab.CONTACTS)) }, Modifier.weight(1f))
        ConsoleNavItem("REQUESTS", false, { tint ->
            Icon(Icons.Default.Inbox, null, Modifier.size(16.dp), tint = tint)
        }, { onAction(FieldsAction.SectionSelected(FieldsSectionTab.REQUESTS)) }, Modifier.weight(1f))
    }
}

@Composable
private fun ConsoleNavItem(
    label: String,
    selected: Boolean,
    icon: @Composable (Color) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        icon(if (selected) Lime else Faint)
        Text(
            text = label,
            style = mono.copy(fontSize = 7.5.sp, letterSpacing = 0.8.sp),
            color = if (selected) Lime else Faint,
            modifier = Modifier.padding(top = 1.dp)
        )
    }
}

@Composable
private fun ConsoleSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        repeat(5) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .background(Panel, RoundedCornerShape(9.dp))
                    .shimmer()
            )
        }
    }
}

@Composable
private fun ConsoleEmpty(state: FieldsUiState, onAction: (FieldsAction) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (state.query.isBlank()) "NO KEYS STORED" else "NO MATCHES",
            style = mono.copy(fontSize = 11.sp, letterSpacing = 1.4.sp),
            color = Lime
        )
        Text(
            text = if (state.query.isBlank()) {
                "Your vault is empty. Add a field; it is encrypted locally before it is stored."
            } else {
                "The current query matches no stored key. Clear it or switch mode."
            },
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = Muted
            ),
            modifier = Modifier.padding(top = 8.dp)
        )
        if (state.query.isBlank()) {
            Row(
                modifier = Modifier
                    .padding(top = 18.dp)
                    .background(Lime, RoundedCornerShape(9.dp))
                    .clickable { onAction(FieldsAction.AddFieldRequested) }
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ADD FIELD",
                    style = mono.copy(fontSize = 9.sp, letterSpacing = 0.9.sp),
                    color = LimeInk
                )
                Spacer(Modifier.width(7.dp))
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = LimeInk,
                    modifier = Modifier.size(16.dp)
                )
            }
        } else {
            Text(
                text = "CLEAR QUERY",
                style = mono.copy(fontSize = 9.sp, letterSpacing = 0.9.sp),
                color = Cyan,
                modifier = Modifier
                    .clickable { onAction(FieldsAction.QueryChanged("")) }
                    .padding(top = 16.dp, bottom = 8.dp)
            )
        }
    }
}
