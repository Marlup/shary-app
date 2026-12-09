package com.shary.app.ui.screens.field.variants.canvas

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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

private val micro = TextStyle(
    fontFamily = JetBrainsMonoFamily,
    fontSize = 9.sp,
    letterSpacing = 0.9.sp
)

/** Warm, spatial Fields layout: serif keys, soft cards, terracotta/teal accents. */
@Composable
fun CanvasFieldsScreen(
    state: FieldsUiState,
    onAction: (FieldsAction) -> Unit,
    snackbarHost: @Composable () -> Unit
) {
    Scaffold(
        containerColor = Ivory,
        topBar = {
            Column(modifier = Modifier.statusBarsPadding()) {
                CanvasTopBar(state, onAction)
                CanvasSearchRow(state, onAction)
                CanvasFilterRow(state, onAction)
            }
        },
        bottomBar = {
            Column {
                if (state.hasSelection) {
                    CanvasSelectionDock(state, onAction)
                } else {
                    CanvasDock(state, onAction)
                }
                CanvasNavBar(onAction)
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
            if (state.load.showPartialBanner) {
                Text(
                    text = "First fields are ready. Decrypting the rest in the background…",
                    style = TextStyle(fontFamily = OutfitFamily, fontSize = 11.5.sp),
                    color = Muted,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }
            when {
                state.load.showSkeleton -> CanvasSkeleton()
                state.rows.isEmpty() -> CanvasEmpty(state, onAction)
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 2.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items = state.rows, key = { it.key }) { row ->
                        CanvasCard(row = row, selecting = state.hasSelection, onAction = onAction)
                    }
                    if (state.showBuildVaultNudge) {
                        item(key = "canvas-nudge") {
                            Surface(
                                onClick = { onAction(FieldsAction.AddFieldRequested) },
                                shape = RoundedCornerShape(15.dp),
                                color = TerracottaSoft,
                                border = BorderStroke(1.dp, Terracotta.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "One more field and your vault starts to feel complete. Add another →",
                                    style = TextStyle(
                                        fontFamily = OutfitFamily,
                                        fontSize = 12.5.sp,
                                        color = Terracotta
                                    ),
                                    modifier = Modifier.padding(14.dp)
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
private fun CanvasTopBar(state: FieldsUiState, onAction: (FieldsAction) -> Unit) {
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
                text = "Fields",
                style = MaterialTheme.typography.displayMedium.copy(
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
                text = buildString {
                    append(state.totalCount)
                    append(if (state.totalCount == 1) " record · " else " records · ")
                    append("encrypted on this device")
                },
                style = TextStyle(fontFamily = OutfitFamily, fontSize = 12.sp),
                color = Muted,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        CanvasOverflow(onAction)
    }
}

@Composable
private fun CanvasOverflow(onAction: (FieldsAction) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Default.MoreVert, contentDescription = "More options", tint = Muted)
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
private fun CanvasSearchRow(state: FieldsUiState, onAction: (FieldsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(13.dp),
            color = Card,
            border = BorderStroke(1.dp, Line),
            shadowElevation = 1.dp,
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 13.dp),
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
                                    text = "Search fields",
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
            }
        }
        CanvasSortButton(state, onAction)
    }
}

@Composable
private fun CanvasSortButton(state: FieldsUiState, onAction: (FieldsAction) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(13.dp),
            color = Card,
            border = BorderStroke(1.dp, Line),
            shadowElevation = 1.dp,
            modifier = Modifier.height(48.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sort",
                    style = TextStyle(fontFamily = OutfitFamily, fontSize = 11.sp),
                    color = Muted
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = state.sort.selectedLabel,
                    style = TextStyle(
                        fontFamily = OutfitFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Teal
                )
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            state.sort.options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            "${option.label} ${if (option.ascending) "↑" else "↓"}",
                            style = TextStyle(fontFamily = OutfitFamily, fontSize = 13.sp)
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
private fun CanvasFilterRow(state: FieldsUiState, onAction: (FieldsAction) -> Unit) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        items(state.filters) { filter ->
            val selected = filter == state.activeFilter
            val count = state.filterCounts[filter] ?: 0
            val tagColor = state.rows.firstOrNull { it.tag.name.equals(filter, true) }
                ?.tag?.toVariantTagVisual()?.displayColor(Teal)
            Surface(
                onClick = { onAction(FieldsAction.TagFilterChanged(filter)) },
                shape = RoundedCornerShape(50),
                color = if (selected) TealSoft else Card,
                border = BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) Teal else Line
                ),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (filter != FIELDS_FILTER_ALL && tagColor != null) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(tagColor, RoundedCornerShape(50))
                        )
                        Spacer(Modifier.width(5.dp))
                    }
                    Text(
                        text = filter,
                        style = TextStyle(
                            fontFamily = OutfitFamily,
                            fontSize = 11.5.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        ),
                        color = if (selected) Teal else Muted
                    )
                    if (count > 0) {
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = count.toString(),
                            style = micro.copy(fontSize = 8.5.sp, letterSpacing = 0.2.sp),
                            color = if (selected) Teal else Faint
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CanvasCard(row: FieldRowUi, selecting: Boolean, onAction: (FieldsAction) -> Unit) {
    val tag = row.tag.toVariantTagVisual()
    val tagColor = tag.displayColor(Teal)
    SharySurfaceCard(
        shape = RoundedCornerShape(15.dp),
        containerColor = Card,
        borderColor = Line,
        borderWidth = 1.dp,
        selected = row.isSelected,
        selectedContainerColor = Card,
        selectedBorderColor = Teal,
        selectedBorderWidth = 1.5.dp,
        shadowElevation = if (row.isSelected) 3.dp else 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box {
            Column(
                modifier = Modifier
                    .pointerInput(row.key) {
                        detectTapGestures(
                            onTap = { onAction(FieldsAction.CardTapped(row.key)) },
                            onLongPress = { onAction(FieldsAction.CopyRequested(row.key)) }
                        )
                    }
                    .padding(11.dp)
                    .padding(end = if (selecting) 44.dp else 0.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = row.key,
                        style = TextStyle(
                            fontFamily = GupterFamily,
                            fontSize = 17.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.1).sp
                        ),
                        color = Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    row.alias?.let { alias ->
                        if (!row.isSensitive) {
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = alias,
                                style = TextStyle(fontFamily = OutfitFamily, fontSize = 10.5.sp),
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
                        fontSize = 12.8.sp,
                        lineHeight = 18.sp,
                        color = Color(0xFF4F4A41)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = tagColor.copy(alpha = 0.13f)
                    ) {
                        Text(
                            text = tag.name,
                            style = TextStyle(
                                fontFamily = OutfitFamily,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = tagColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = (row.typedValueLabel ?: if (row.isSensitive) {
                            "Sensitive"
                        } else {
                            "Text"
                        }).uppercase(),
                        style = micro.copy(fontSize = 8.5.sp, letterSpacing = 0.7.sp),
                        color = Faint
                    )
                    Text(
                        text = relativeAgeLabel(row.dateAddedEpochMs),
                        style = micro.copy(fontSize = 8.5.sp, letterSpacing = 0.3.sp),
                        color = Faint,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp),
                        maxLines = 1,
                        textAlign = TextAlign.End
                    )
                }
            }
            if (selecting) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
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
                            .size(22.dp)
                            .background(
                                color = if (row.isSelected) Teal else Card,
                                shape = RoundedCornerShape(50)
                            )
                            .border(
                                width = 1.5.dp,
                                color = if (row.isSelected) Teal else Line,
                                shape = RoundedCornerShape(50)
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
        }
    }
}

@Composable
private fun CanvasDock(state: FieldsUiState, onAction: (FieldsAction) -> Unit) {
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
                .height(58.dp)
                .background(Color(0xFF2A2721), RoundedCornerShape(18.dp))
                .clickable { onAction(FieldsAction.AddFieldRequested) }
                .padding(start = 18.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Add field",
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.1.sp
                ),
                color = Color(0xFFFFF9F0),
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(Terracotta, RoundedCornerShape(50)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        Surface(
            onClick = { onAction(FieldsAction.CloudInboxRequested) },
            shape = RoundedCornerShape(18.dp),
            color = Card,
            border = BorderStroke(1.dp, Line),
            modifier = Modifier.size(58.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.CloudDownload,
                    contentDescription = state.cloud.accessibilityLabel,
                    tint = if (state.cloud.ready) Teal else Faint,
                    modifier = Modifier.size(20.dp)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(11.dp)
                        .size(7.dp)
                        .background(
                            if (state.cloud.ready) Color(0xFF2E8A66) else Faint,
                            RoundedCornerShape(50)
                        )
                )
            }
        }
    }
}

@Composable
private fun CanvasSelectionDock(state: FieldsUiState, onAction: (FieldsAction) -> Unit) {
    val send = state.sendCta ?: return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .height(58.dp)
                .background(TerracottaSoft, RoundedCornerShape(18.dp))
                .clickable { onAction(FieldsAction.SelectionCleared) }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${state.selectedCount} selected",
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = Terracotta
            )
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .height(58.dp)
                .background(Color(0xFF2A2721), RoundedCornerShape(18.dp))
                .clickable { onAction(FieldsAction.SendFlowPrimaryClicked) }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = send.label,
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = Color(0xFFFFF9F0),
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = Color(0xFFFFF9F0),
                modifier = Modifier.size(15.dp)
            )
        }
        Surface(
            onClick = { onAction(FieldsAction.DeleteSelectionRequested) },
            shape = RoundedCornerShape(18.dp),
            color = Card,
            border = BorderStroke(1.dp, Terracotta.copy(alpha = 0.35f)),
            modifier = Modifier.size(58.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete selected fields",
                    tint = Terracotta,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun CanvasNavBar(onAction: (FieldsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Ivory)
            .height(56.dp)
            .navigationBarsPadding()
    ) {
        CanvasNavItem("Fields", true, { tint ->
            Icon(Icons.AutoMirrored.Filled.List, null, Modifier.size(17.dp), tint = tint)
        }, {}, Modifier.weight(1f))
        CanvasNavItem("Connect", false, { tint ->
            Icon(Icons.Default.Link, null, Modifier.size(17.dp), tint = tint)
        }, { onAction(FieldsAction.SectionSelected(FieldsSectionTab.CONNECT)) }, Modifier.weight(1f))
        CanvasNavItem("Contacts", false, { tint ->
            Icon(Icons.Default.Person, null, Modifier.size(17.dp), tint = tint)
        }, { onAction(FieldsAction.SectionSelected(FieldsSectionTab.CONTACTS)) }, Modifier.weight(1f))
        CanvasNavItem("Requests", false, { tint ->
            Icon(Icons.Default.Inbox, null, Modifier.size(17.dp), tint = tint)
        }, { onAction(FieldsAction.SectionSelected(FieldsSectionTab.REQUESTS)) }, Modifier.weight(1f))
    }
}

@Composable
private fun CanvasNavItem(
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
        icon(if (selected) Teal else Faint)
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
private fun CanvasSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(4) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(78.dp)
                    .background(Card, RoundedCornerShape(15.dp))
                    .border(1.dp, Line, RoundedCornerShape(15.dp))
                    .shimmer()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(Line.copy(alpha = 0.6f), RoundedCornerShape(9.dp))
                )
                Column(
                    modifier = Modifier.padding(start = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(154.dp)
                            .height(11.dp)
                            .background(Line.copy(alpha = 0.65f), RoundedCornerShape(50))
                    )
                    Box(
                        modifier = Modifier
                            .width(104.dp)
                            .height(9.dp)
                            .background(Line.copy(alpha = 0.4f), RoundedCornerShape(50))
                    )
                }
            }
        }
    }
}

@Composable
private fun CanvasEmpty(state: FieldsUiState, onAction: (FieldsAction) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Card,
            border = BorderStroke(1.dp, Line),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = if (state.query.isBlank()) "Your vault is quiet" else "No matches",
                    style = TextStyle(
                        fontFamily = GupterFamily,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.3).sp
                    ),
                    color = Ink
                )
                Text(
                    text = if (state.query.isBlank()) {
                        "Add a field, name it, and it is encrypted on this device before it is stored."
                    } else {
                        "Nothing stored matches this search. Clear it or pick another tag."
                    },
                    style = TextStyle(
                        fontFamily = OutfitFamily,
                        fontSize = 12.5.sp,
                        lineHeight = 19.sp,
                        color = Muted
                    ),
                    modifier = Modifier.padding(top = 6.dp)
                )
                if (state.query.isBlank()) {
                    Row(
                        modifier = Modifier
                            .padding(top = 18.dp)
                            .background(Terracotta, RoundedCornerShape(13.dp))
                            .clickable { onAction(FieldsAction.AddFieldRequested) }
                            .padding(horizontal = 16.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = "Add field",
                            style = TextStyle(
                                fontFamily = OutfitFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = Color.White
                        )
                    }
                } else {
                    Text(
                        text = "Clear search",
                        style = TextStyle(
                            fontFamily = OutfitFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = Terracotta,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onAction(FieldsAction.QueryChanged("")) }
                            .padding(top = 14.dp, bottom = 4.dp)
                    )
                }
            }
        }
    }
}
