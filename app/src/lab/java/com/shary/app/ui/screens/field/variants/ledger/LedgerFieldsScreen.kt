package com.shary.app.ui.screens.field.variants.ledger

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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

/** Density-first Fields layout: register rows, monospaced values, one green accent. */
@Composable
fun LedgerFieldsScreen(
    state: FieldsUiState,
    onAction: (FieldsAction) -> Unit,
    snackbarHost: @Composable () -> Unit
) {
    Scaffold(
        containerColor = Paper,
        topBar = {
            Column(modifier = Modifier.statusBarsPadding()) {
                LedgerTopBar(state, onAction)
                LedgerSearchRow(state, onAction)
                LedgerFilterRow(state, onAction)
                LedgerSectionLine(state)
            }
        },
        bottomBar = {
            Column {
                if (state.hasSelection) {
                    LedgerSelectionBar(state, onAction)
                } else {
                    LedgerDock(state, onAction)
                }
                LedgerNavBar(onAction)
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
            if (state.load.showPartialBanner) {
                Text(
                    text = "FIRST FIELDS READY · DECRYPTING REMAINDER IN BACKGROUND",
                    style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.5.sp),
                    color = Faint,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }
            when {
                state.load.showSkeleton -> LedgerSkeleton()
                state.rows.isEmpty() -> LedgerEmpty(state, onAction)
                else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(items = state.rows, key = { it.key }) { row ->
                        LedgerRow(row = row, selecting = state.hasSelection, onAction = onAction)
                    }
                    if (state.showBuildVaultNudge) {
                        item(key = "ledger-nudge") {
                            Text(
                                text = "TIP · STORE ONE MORE FIELD TO BUILD YOUR VAULT",
                                style = mono.copy(fontSize = 9.sp),
                                color = Faint,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onAction(FieldsAction.AddFieldRequested) }
                                    .padding(horizontal = 20.dp, vertical = 18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LedgerTopBar(state: FieldsUiState, onAction: (FieldsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 8.dp, top = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "SHARY / VAULT",
                style = mono.copy(fontSize = 9.sp, letterSpacing = 1.6.sp),
                color = Muted
            )
            Text(
                text = "Fields",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = OutfitFamily,
                    fontSize = 30.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.6).sp
                ),
                color = Ink
            )
            Text(
                text = countLine(state),
                style = mono.copy(fontSize = 10.sp, letterSpacing = 0.2.sp),
                color = Muted,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        IconButton(onClick = { onAction(FieldsAction.StatsRequested) }) {
            Icon(Icons.Default.Info, contentDescription = "Fields info", tint = Muted)
        }
        LedgerOverflow(onAction)
    }
}

private fun countLine(state: FieldsUiState): String {
    val records = state.totalCount
    val tags = state.filters.count { it != FIELDS_FILTER_ALL }
    return buildString {
        append(records)
        append(if (records == 1) " record · " else " records · ")
        if (tags > 0) {
            append(tags)
            append(if (tags == 1) " tag · " else " tags · ")
        }
        append("encrypted locally")
    }
}

@Composable
private fun LedgerOverflow(onAction: (FieldsAction) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Default.MoreVert, contentDescription = "More options", tint = Ink)
        }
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
private fun LedgerSearchRow(state: FieldsUiState, onAction: (FieldsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 14.dp)
            .drawBehind {
                val stroke = 1.5.dp.toPx()
                drawLine(
                    color = Ink,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = stroke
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
            onValueChange = { onAction(FieldsAction.QueryChanged(it)) },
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
                            text = "Search fields",
                            style = TextStyle(fontFamily = OutfitFamily, fontSize = 14.sp),
                            color = Faint
                        )
                    }
                    inner()
                }
            }
        )
        LedgerSortControl(state, onAction)
    }
}

@Composable
private fun LedgerSortControl(state: FieldsUiState, onAction: (FieldsAction) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Text(
            text = state.sort.selectedLabel.uppercase(),
            style = mono.copy(fontSize = 9.5.sp, letterSpacing = 0.6.sp),
            color = Muted,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable { expanded = true }
                .padding(horizontal = 6.dp, vertical = 8.dp)
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            state.sort.options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            "${option.label} ${if (option.ascending) "↑" else "↓"}",
                            style = mono.copy(fontSize = 11.sp)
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
private fun LedgerFilterRow(state: FieldsUiState, onAction: (FieldsAction) -> Unit) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(state.filters) { filter ->
            val selected = filter == state.activeFilter
            val count = state.filterCounts[filter] ?: 0
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .background(
                        color = if (selected) Ink else Color.Transparent,
                        shape = RoundedCornerShape(5.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = if (selected) Ink else LineStrong,
                        shape = RoundedCornerShape(5.dp)
                    )
                    .clickable { onAction(FieldsAction.TagFilterChanged(filter)) }
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = filter.uppercase(),
                    style = mono.copy(
                        fontSize = 9.5.sp,
                        letterSpacing = 0.5.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = if (selected) Paper else Muted
                )
                if (count > 0) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = count.toString(),
                        style = mono.copy(fontSize = 9.sp),
                        color = if (selected) Color(0xFFB9C4BE) else Faint
                    )
                }
            }
        }
    }
}

@Composable
private fun LedgerSectionLine(state: FieldsUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            text = if (state.query.isBlank()) {
                "ALL FIELDS"
            } else {
                "${state.visibleCount} RESULTS"
            },
            style = mono.copy(fontSize = 9.sp, letterSpacing = 1.4.sp),
            color = Faint
        )
        Text(
            text = "${state.sort.selectedLabel.uppercase()} ${if (state.sort.options.firstOrNull { it.isSelected }?.ascending == true) "↑" else "↓"}",
            style = mono.copy(fontSize = 9.sp, letterSpacing = 0.8.sp),
            color = Faint
        )
    }
}

@Composable
private fun LedgerRow(row: FieldRowUi, selecting: Boolean, onAction: (FieldsAction) -> Unit) {
    val tag = row.tag.toVariantTagVisual()
    val tagColor = tag.displayColor(LineStrong)
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (row.isSelected) AccentSoft else Color.Transparent)
                .drawBehind {
                    drawRect(
                        color = tagColor.copy(alpha = if (row.isSelected) 1f else 0.55f),
                        size = Size(3.dp.toPx(), size.height)
                    )
                }
                .heightIn(min = 64.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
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
                                color = if (row.isSelected) Accent else Color.Transparent,
                                shape = RoundedCornerShape(4.dp)
                            )
                            .border(
                                width = 1.5.dp,
                                color = if (row.isSelected) Accent else LineStrong,
                                shape = RoundedCornerShape(4.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (row.isSelected) {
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
            Column(
                modifier = Modifier
                    .weight(1f)
                    .pointerInput(row.key) {
                        detectTapGestures(
                            onTap = { onAction(FieldsAction.CardTapped(row.key)) },
                            onLongPress = { onAction(FieldsAction.CopyRequested(row.key)) }
                        )
                    }
                    .padding(start = if (selecting) 0.dp else 12.dp, top = 10.dp, bottom = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = row.key,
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
                    row.alias?.let { alias ->
                        if (!row.isSensitive) {
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = alias,
                                style = mono.copy(fontSize = 9.sp, letterSpacing = 0.2.sp),
                                color = Faint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (row.isSensitive) {
                        Spacer(Modifier.width(7.dp))
                        Text(text = "LOCKED", style = mono.copy(fontSize = 8.sp), color = Faint)
                    }
                }
                Text(
                    text = row.valueDisplay,
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.5.sp,
                        color = Color(0xFF3D3B36)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 3.dp)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .background(tagColor, RoundedCornerShape(50))
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = tag.name.uppercase(),
                        style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.7.sp),
                        color = Faint
                    )
                    Text(
                        text = "  ·  ",
                        style = mono.copy(fontSize = 8.5.sp),
                        color = Faint
                    )
                    Text(
                        text = (row.typedValueLabel ?: if (row.isSensitive) {
                            "Sensitive"
                        } else {
                            "Text"
                        }).uppercase(),
                        style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.7.sp),
                        color = Faint
                    )
                }
            }
            Text(
                text = relativeAgeLabel(row.dateAddedEpochMs),
                style = mono.copy(fontSize = 9.sp),
                color = Faint,
                modifier = Modifier.padding(top = 13.dp, end = 20.dp, start = 8.dp)
            )
        }
        HorizontalDivider(color = Line, thickness = 1.dp)
    }
}

@Composable
private fun LedgerSelectionBar(state: FieldsUiState, onAction: (FieldsAction) -> Unit) {
    val send = state.sendCta ?: return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .border(width = 1.dp, color = LineStrong)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clickable { onAction(FieldsAction.SelectionCleared) },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Clear selection",
                tint = Muted,
                modifier = Modifier.size(18.dp)
            )
        }
        Row(
            modifier = Modifier
                .border(1.dp, Color(0xFFE4C3B6), RoundedCornerShape(8.dp))
                .clickable { onAction(FieldsAction.DeleteSelectionRequested) }
                .padding(horizontal = 13.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "DELETE ${state.selectedCount}",
                style = mono.copy(fontSize = 9.5.sp, letterSpacing = 0.5.sp),
                color = Danger
            )
        }
        Spacer(Modifier.width(10.dp))
        Row(
            modifier = Modifier
                .weight(1f)
                .background(Accent, RoundedCornerShape(8.dp))
                .clickable { onAction(FieldsAction.SendFlowPrimaryClicked) }
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = send.label,
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = Color.White
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun LedgerDock(state: FieldsUiState, onAction: (FieldsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Paper)
            .border(width = 1.dp, color = LineStrong)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clickable { onAction(FieldsAction.AddFieldRequested) }
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .background(Accent, RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Add field",
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = Accent
            )
        }
        Row(
            modifier = Modifier
                .border(1.dp, LineStrong, RoundedCornerShape(6.dp))
                .clickable { onAction(FieldsAction.CloudInboxRequested) }
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(
                        if (state.cloud.ready) Color(0xFF2E8A66) else Faint,
                        RoundedCornerShape(50)
                    )
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "Cloud",
                style = mono.copy(fontSize = 9.5.sp, letterSpacing = 0.6.sp),
                color = if (state.cloud.ready) Muted else Faint
            )
        }
    }
}

@Composable
private fun LedgerNavBar(onAction: (FieldsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Paper)
            .height(56.dp)
            .navigationBarsPadding()
    ) {
        LedgerNavItem(
            label = "Fields",
            selected = true,
            icon = { tint -> Icon(Icons.AutoMirrored.Filled.List, null, Modifier.size(17.dp), tint = tint) },
            onClick = {},
            modifier = Modifier.weight(1f)
        )
        LedgerNavItem(
            label = "Connect",
            selected = false,
            icon = { tint -> Icon(Icons.Default.Link, null, Modifier.size(17.dp), tint = tint) },
            onClick = { onAction(FieldsAction.SectionSelected(FieldsSectionTab.CONNECT)) },
            modifier = Modifier.weight(1f)
        )
        LedgerNavItem(
            label = "Contacts",
            selected = false,
            icon = { tint -> Icon(Icons.Default.Person, null, Modifier.size(17.dp), tint = tint) },
            onClick = { onAction(FieldsAction.SectionSelected(FieldsSectionTab.CONTACTS)) },
            modifier = Modifier.weight(1f)
        )
        LedgerNavItem(
            label = "Requests",
            selected = false,
            icon = { tint -> Icon(Icons.Default.Inbox, null, Modifier.size(17.dp), tint = tint) },
            onClick = { onAction(FieldsAction.SectionSelected(FieldsSectionTab.REQUESTS)) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun LedgerNavItem(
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
        icon(if (selected) Accent else Muted)
        Text(
            text = label,
            style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.3.sp),
            color = if (selected) Accent else Muted,
            modifier = Modifier.padding(top = 1.dp)
        )
    }
}

@Composable
private fun LedgerSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        repeat(5) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .height(64.dp)
                    .shimmer()
            )
        }
    }
}

@Composable
private fun LedgerEmpty(state: FieldsUiState, onAction: (FieldsAction) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 34.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .border(1.5.dp, LineStrong, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Filled.List, contentDescription = null, tint = Accent, modifier = Modifier.size(18.dp))
        }
        Text(
            text = if (state.query.isBlank()) "No fields yet" else "No matches",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontFamily = OutfitFamily,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.4).sp
            ),
            color = Ink,
            modifier = Modifier.padding(top = 18.dp)
        )
        Text(
            text = if (state.query.isBlank()) {
                "Your vault starts empty. Add a field, name it, and it is encrypted on this device before it is stored."
            } else {
                "No stored field matches this query. Clear the search or choose another tag."
            },
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 13.5.sp,
                lineHeight = 21.sp,
                color = Muted
            ),
            modifier = Modifier.padding(top = 8.dp)
        )
        if (state.query.isBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp)
                    .background(Accent, RoundedCornerShape(8.dp))
                    .clickable { onAction(FieldsAction.AddFieldRequested) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Add field",
                    style = TextStyle(
                        fontFamily = OutfitFamily,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Color.White
                )
            }
            Text(
                text = "NOTHING IS SENT ANYWHERE BY ADDING A FIELD",
                style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.5.sp),
                color = Faint,
                modifier = Modifier.padding(top = 14.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onAction(FieldsAction.QueryChanged("")) }
                    .padding(top = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = "CLEAR SEARCH",
                    style = mono.copy(fontSize = 9.sp, letterSpacing = 0.8.sp),
                    color = Accent
                )
            }
        }
    }
}
