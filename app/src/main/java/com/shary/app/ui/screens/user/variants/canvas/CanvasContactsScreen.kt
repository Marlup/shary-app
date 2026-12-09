package com.shary.app.ui.screens.user.variants.canvas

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
import androidx.compose.foundation.layout.widthIn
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
import com.shary.app.ui.screens.user.contract.CONTACTS_FILTER_ALL
import com.shary.app.ui.screens.user.contract.ContactRowUi
import com.shary.app.ui.screens.user.contract.ContactsAction
import com.shary.app.ui.screens.user.contract.ContactsSectionTab
import com.shary.app.ui.screens.user.contract.ContactsSendCtaUi
import com.shary.app.ui.screens.user.contract.ContactsUiState
import com.shary.app.ui.screens.user.variants.contactMonogram
import com.shary.app.ui.screens.user.variants.showContactSecondaryActions
import com.shary.app.ui.screens.user.variants.sortArrow
import com.shary.app.ui.screens.user.variants.tagColorArgbFor
import com.shary.app.ui.screens.user.variants.tagFilterCount
import com.shary.app.ui.screens.user.variants.toVariantTagVisual
import com.shary.app.ui.theme.GupterFamily
import com.shary.app.ui.theme.JetBrainsMonoFamily
import com.shary.app.ui.theme.OutfitFamily

private val Ivory = Color(0xFFFAF7F2)
private val CardColor = Color(0xFFFFFFFF)
private val Ink = Color(0xFF23211C)
private val Muted = Color(0xFF7B756A)
private val Faint = Color(0xFFA39C90)
private val Line = Color(0xFFE7E0D5)
private val Terracotta = Color(0xFFB4552D)
private val TerracottaSoft = Color(0xFFF6E6DE)
private val Teal = Color(0xFF1F5F5B)
private val TealSoft = Color(0xFFE3F0EE)
private val ActionDark = Color(0xFF2A2721)
private val ActionInk = Color(0xFFFFF9F0)

private val micro = TextStyle(
    fontFamily = JetBrainsMonoFamily,
    fontSize = 9.sp,
    letterSpacing = 0.9.sp
)

/** Warm, spatial Contacts layout: serif names, soft cards, terracotta/teal accents. */
@Composable
fun CanvasContactsScreen(
    state: ContactsUiState,
    onAction: (ContactsAction) -> Unit,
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
                val send = state.sendCta
                if (send != null) {
                    CanvasSelectionDock(state, send, onAction)
                } else {
                    CanvasDock(onAction)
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
            when {
                state.loading && !state.isFiltering -> CanvasSkeleton()
                state.rows.isEmpty() -> CanvasEmpty(state, onAction)
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 4.dp,
                        bottom = 12.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items = state.rows, key = { it.key }) { row ->
                        CanvasContactCard(row = row, onAction = onAction)
                    }
                }
            }
        }
    }
}

@Composable
private fun CanvasTopBar(state: ContactsUiState, onAction: (ContactsAction) -> Unit) {
    val tagCount = state.tagFilterCount()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 8.dp, top = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "PERSONAL DIRECTORY",
                style = micro.copy(fontSize = 9.sp, letterSpacing = 1.7.sp),
                color = Faint
            )
            Text(
                text = "Contacts",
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
                text = buildString {
                    append(state.totalCount)
                    append(if (state.totalCount == 1) " recipient · " else " recipients · ")
                    append(tagCount)
                    append(if (tagCount == 1) " tag" else " tags")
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
private fun CanvasOverflow(onAction: (ContactsAction) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Default.MoreVert, contentDescription = "More options", tint = Muted)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("Settings") },
                onClick = {
                    expanded = false
                    onAction(ContactsAction.SettingsRequested)
                }
            )
            DropdownMenuItem(
                text = { Text("Change password") },
                onClick = {
                    expanded = false
                    onAction(ContactsAction.ChangePasswordRequested)
                }
            )
            DropdownMenuItem(
                text = { Text("Log out") },
                onClick = {
                    expanded = false
                    onAction(ContactsAction.LogoutRequested)
                }
            )
        }
    }
}

@Composable
private fun CanvasSearchRow(state: ContactsUiState, onAction: (ContactsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(46.dp)
                .background(CardColor, RoundedCornerShape(50))
                .border(1.dp, Line, RoundedCornerShape(50))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = Faint,
                modifier = Modifier.size(16.dp)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (state.query.isBlank()) {
                    Text(
                        text = "Search contacts",
                        style = TextStyle(fontFamily = OutfitFamily, fontSize = 13.sp),
                        color = Faint
                    )
                }
                BasicTextField(
                    value = state.query,
                    onValueChange = { onAction(ContactsAction.QueryChanged(it)) },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = OutfitFamily,
                        fontSize = 13.sp,
                        color = Ink
                    ),
                    cursorBrush = SolidColor(Teal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        CanvasSortButton(state, onAction)
    }
}

@Composable
private fun CanvasSortButton(state: ContactsUiState, onAction: (ContactsAction) -> Unit) {
    Box {
        Surface(
            onClick = { onAction(ContactsAction.SortMenuToggled) },
            shape = RoundedCornerShape(50),
            color = CardColor,
            border = BorderStroke(1.dp, Line),
            modifier = Modifier.minimumInteractiveComponentSize()
        ) {
            Row(
                modifier = Modifier
                    .heightIn(min = 46.dp)
                    .widthIn(min = 64.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = state.sort.selectedLabel,
                    style = TextStyle(
                        fontFamily = OutfitFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Teal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = " ${state.sortArrow()}",
                    style = micro.copy(fontSize = 9.sp, letterSpacing = 0.sp),
                    color = Teal
                )
            }
        }
        DropdownMenu(
            expanded = state.sort.expanded,
            onDismissRequest = { onAction(ContactsAction.SortMenuToggled) }
        ) {
            state.sort.options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "${option.label} ${if (option.ascending) "↑" else "↓"}",
                            style = TextStyle(fontFamily = OutfitFamily, fontSize = 13.sp),
                            color = if (option.isSelected) Teal else Ink
                        )
                    },
                    onClick = { onAction(ContactsAction.SortOptionSelected(option.parameterName)) }
                )
            }
        }
    }
}

@Composable
private fun CanvasFilterRow(state: ContactsUiState, onAction: (ContactsAction) -> Unit) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        items(state.filters) { filter ->
            val selected = filter == state.activeFilter
            val dotColor = state.tagColorArgbFor(filter)?.let(::Color)
            Surface(
                onClick = { onAction(ContactsAction.TagFilterChanged(filter)) },
                shape = RoundedCornerShape(50),
                color = if (selected) TealSoft else CardColor,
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
                    if (filter != CONTACTS_FILTER_ALL && dotColor != null) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(dotColor, RoundedCornerShape(50))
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
                }
            }
        }
    }
}

@Composable
private fun CanvasContactCard(
    row: ContactRowUi,
    onAction: (ContactsAction) -> Unit
) {
    val tag = row.tag.toVariantTagVisual()
    val tagColor = tag.displayColor(Teal)
    SharySurfaceCard(
        shape = RoundedCornerShape(18.dp),
        containerColor = CardColor,
        borderColor = Line,
        borderWidth = 1.dp,
        selected = row.isSelected,
        selectedContainerColor = CardColor,
        selectedBorderColor = Teal,
        selectedBorderWidth = 1.5.dp,
        shadowElevation = if (row.isSelected) 4.dp else 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box {
            Row(
                modifier = Modifier
                    .pointerInput(row.key) {
                        detectTapGestures(
                            onTap = { onAction(ContactsAction.CardTapped(row.key)) },
                            onLongPress = { onAction(ContactsAction.CopyRequested(row.key)) }
                        )
                    }
                    .padding(12.dp)
                    .padding(end = 44.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(tagColor.copy(alpha = 0.14f), RoundedCornerShape(50))
                        .border(1.dp, tagColor.copy(alpha = 0.35f), RoundedCornerShape(50)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = contactMonogram(row.name, row.email),
                        style = TextStyle(
                            fontFamily = GupterFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = readableTagInk(tagColor)
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {
                    Text(
                        text = row.name,
                        style = TextStyle(
                            fontFamily = GupterFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.1).sp
                        ),
                        color = Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = row.email,
                        style = TextStyle(
                            fontFamily = OutfitFamily,
                            fontSize = 12.sp,
                            color = Muted
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    CanvasTagPill(row)
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(48.dp)
                    .toggleable(
                        value = row.isSelected,
                        role = Role.Checkbox,
                        onValueChange = { onAction(ContactsAction.SelectionToggled(row.key)) }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(
                            color = if (row.isSelected) Teal else CardColor,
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

@Composable
private fun CanvasTagPill(row: ContactRowUi) {
    val tagName = row.tag?.name.orEmpty()
    val hasTag = tagName.isNotBlank()
    val tagColor = row.tag.toVariantTagVisual().displayColor(Teal)
    Surface(
        shape = RoundedCornerShape(50),
        color = if (hasTag) tagColor.copy(alpha = 0.13f) else Line.copy(alpha = 0.45f),
        modifier = Modifier.padding(top = 5.dp)
    ) {
        Text(
            text = if (hasTag) tagName else "No group",
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium
            ),
            color = if (hasTag) readableTagInk(tagColor) else Faint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

private fun readableTagInk(color: Color): Color =
    if (color.luminance() > 0.6f) Color(0xFF4F4A41) else color

@Composable
private fun CanvasDock(onAction: (ContactsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(58.dp)
                .background(ActionDark, RoundedCornerShape(18.dp))
                .clickable { onAction(ContactsAction.AddContactRequested) }
                .padding(start = 18.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Add contact",
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.1.sp
                ),
                color = ActionInk,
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
    }
}

@Composable
private fun CanvasSelectionDock(
    state: ContactsUiState,
    send: ContactsSendCtaUi,
    onAction: (ContactsAction) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (state.showContactSecondaryActions()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CanvasMiniAction(
                    label = "Edit",
                    onClick = { onAction(ContactsAction.EditSelectedRequested) }
                )
                CanvasMiniAction(
                    label = "Duplicate",
                    onClick = { onAction(ContactsAction.DuplicateSelectedRequested) }
                )
            }
        }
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
                    .clickable { onAction(ContactsAction.SelectionCleared) }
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
                    .background(ActionDark, RoundedCornerShape(18.dp))
                    .clickable { onAction(ContactsAction.SendFlowPrimaryClicked) }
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
                    color = ActionInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = send.contentDescription,
                    tint = ActionInk,
                    modifier = Modifier.size(15.dp)
                )
            }
            Surface(
                onClick = { onAction(ContactsAction.DeleteSelectionRequested) },
                shape = RoundedCornerShape(18.dp),
                color = CardColor,
                border = BorderStroke(1.dp, Terracotta.copy(alpha = 0.35f)),
                modifier = Modifier.size(58.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete selected contacts",
                        tint = Terracotta,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CanvasMiniAction(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = CardColor,
        border = BorderStroke(1.dp, Line)
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium
            ),
            color = Teal,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        )
    }
}

@Composable
private fun CanvasNavBar(onAction: (ContactsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Ivory)
            .height(56.dp)
            .navigationBarsPadding()
    ) {
        CanvasNavItem(
            label = "Fields",
            selected = false,
            icon = { tint -> Icon(Icons.AutoMirrored.Filled.List, null, Modifier.size(17.dp), tint = tint) },
            onClick = { onAction(ContactsAction.SectionSelected(ContactsSectionTab.FIELDS)) },
            modifier = Modifier.weight(1f)
        )
        CanvasNavItem(
            label = "Connect",
            selected = false,
            icon = { tint -> Icon(Icons.Default.Link, null, Modifier.size(17.dp), tint = tint) },
            onClick = { onAction(ContactsAction.SectionSelected(ContactsSectionTab.CONNECT)) },
            modifier = Modifier.weight(1f)
        )
        CanvasNavItem(
            label = "Contacts",
            selected = true,
            icon = { tint -> Icon(Icons.Default.Person, null, Modifier.size(17.dp), tint = tint) },
            onClick = {},
            modifier = Modifier.weight(1f)
        )
        CanvasNavItem(
            label = "Requests",
            selected = false,
            icon = { tint -> Icon(Icons.Default.Inbox, null, Modifier.size(17.dp), tint = tint) },
            onClick = { onAction(ContactsAction.SectionSelected(ContactsSectionTab.REQUESTS)) },
            modifier = Modifier.weight(1f)
        )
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
                    .background(CardColor, RoundedCornerShape(16.dp))
                    .border(1.dp, Line, RoundedCornerShape(16.dp))
                    .shimmer()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(Line.copy(alpha = 0.6f), RoundedCornerShape(50))
                )
                Column(
                    modifier = Modifier.padding(start = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(118.dp)
                            .height(11.dp)
                            .background(Line.copy(alpha = 0.65f), RoundedCornerShape(50))
                    )
                    Box(
                        modifier = Modifier
                            .width(176.dp)
                            .height(9.dp)
                            .background(Line.copy(alpha = 0.4f), RoundedCornerShape(50))
                    )
                }
            }
        }
    }
}

@Composable
private fun CanvasEmpty(state: ContactsUiState, onAction: (ContactsAction) -> Unit) {
    val filtering = state.query.isNotBlank() || state.activeFilter != CONTACTS_FILTER_ALL
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CardColor,
            border = BorderStroke(1.dp, Line),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = if (filtering) "No matches" else "Your directory is quiet",
                    style = TextStyle(
                        fontFamily = GupterFamily,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.3).sp
                    ),
                    color = Ink
                )
                Text(
                    text = if (filtering) {
                        "No stored contact matches this search or tag. Clear the filters to see everyone again."
                    } else {
                        "Add a recipient with an email and a local alias. Their tag keeps the directory easy to scan."
                    },
                    style = TextStyle(
                        fontFamily = OutfitFamily,
                        fontSize = 12.5.sp,
                        lineHeight = 19.sp,
                        color = Muted
                    ),
                    modifier = Modifier.padding(top = 6.dp)
                )
                if (filtering) {
                    Text(
                        text = "Clear filters",
                        style = TextStyle(
                            fontFamily = OutfitFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = Terracotta,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onAction(ContactsAction.FiltersCleared) }
                            .padding(top = 10.dp, bottom = 2.dp)
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .padding(top = 14.dp)
                            .heightIn(min = 48.dp)
                            .background(Terracotta, RoundedCornerShape(14.dp))
                            .clickable { onAction(ContactsAction.AddContactRequested) }
                            .padding(horizontal = 16.dp),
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
                            text = "Add your first contact",
                            style = TextStyle(
                                fontFamily = OutfitFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
