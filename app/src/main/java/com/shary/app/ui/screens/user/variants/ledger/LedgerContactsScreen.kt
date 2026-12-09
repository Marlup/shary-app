package com.shary.app.ui.screens.user.variants.ledger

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
import com.shary.app.core.designsystem.SharyTagChip
import com.shary.app.core.designsystem.displayColor
import com.shary.app.ui.components.shimmer
import com.shary.app.ui.screens.user.contract.CONTACTS_FILTER_ALL
import com.shary.app.ui.screens.user.contract.ContactRowUi
import com.shary.app.ui.screens.user.contract.ContactsAction
import com.shary.app.ui.screens.user.contract.ContactsSectionTab
import com.shary.app.ui.screens.user.contract.ContactsSendCtaUi
import com.shary.app.ui.screens.user.contract.ContactsUiState
import com.shary.app.ui.screens.user.variants.showContactSecondaryActions
import com.shary.app.ui.screens.user.variants.sortArrow
import com.shary.app.ui.screens.user.variants.tagColorArgbFor
import com.shary.app.ui.screens.user.variants.tagFilterCount
import com.shary.app.ui.screens.user.variants.toVariantTagVisual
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

/** Paper register Contacts layout: hairline rules, mono emails, one green accent. */
@Composable
fun LedgerContactsScreen(
    state: ContactsUiState,
    onAction: (ContactsAction) -> Unit,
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
                val send = state.sendCta
                if (send != null) {
                    LedgerSelectionBar(state, send, onAction)
                } else {
                    LedgerDock(onAction)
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
            when {
                state.loading && !state.isFiltering -> LedgerSkeleton()
                state.rows.isEmpty() -> LedgerEmpty(state, onAction)
                else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(items = state.rows, key = { it.key }) { row ->
                        LedgerContactRow(row = row, onAction = onAction)
                    }
                }
            }
        }
    }
}

@Composable
private fun LedgerTopBar(state: ContactsUiState, onAction: (ContactsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 8.dp, top = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "SHARY / CONTACTS",
                style = mono.copy(fontSize = 9.sp, letterSpacing = 1.6.sp),
                color = Muted
            )
            Text(
                text = "Contacts",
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
                text = countLine(state),
                style = mono.copy(fontSize = 10.sp, letterSpacing = 0.2.sp),
                color = Muted,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        LedgerOverflow(onAction)
    }
}

private fun countLine(state: ContactsUiState): String {
    val recipients = state.totalCount
    val tags = state.tagFilterCount()
    return buildString {
        append(recipients)
        append(if (recipients == 1) " recipient · " else " recipients · ")
        append(tags)
        append(if (tags == 1) " tag" else " tags")
    }
}

@Composable
private fun LedgerOverflow(onAction: (ContactsAction) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Default.MoreVert, contentDescription = "More options", tint = Ink)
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
private fun LedgerSearchRow(state: ContactsUiState, onAction: (ContactsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 14.dp)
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
            onValueChange = { onAction(ContactsAction.QueryChanged(it)) },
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
                            text = "Search contacts",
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
private fun LedgerSortControl(state: ContactsUiState, onAction: (ContactsAction) -> Unit) {
    Box {
        Text(
            text = "${state.sort.selectedLabel.uppercase()} ${state.sortArrow()}",
            style = mono.copy(fontSize = 9.5.sp, letterSpacing = 0.6.sp),
            color = Muted,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable { onAction(ContactsAction.SortMenuToggled) }
                .padding(horizontal = 6.dp, vertical = 8.dp)
        )
        DropdownMenu(
            expanded = state.sort.expanded,
            onDismissRequest = { onAction(ContactsAction.SortMenuToggled) }
        ) {
            state.sort.options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "${option.label} ${if (option.ascending) "↑" else "↓"}",
                            style = mono.copy(fontSize = 11.sp),
                            color = if (option.isSelected) Accent else Ink
                        )
                    },
                    onClick = { onAction(ContactsAction.SortOptionSelected(option.parameterName)) }
                )
            }
        }
    }
}

@Composable
private fun LedgerFilterRow(state: ContactsUiState, onAction: (ContactsAction) -> Unit) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(state.filters) { filter ->
            val selected = filter == state.activeFilter
            val dotColor = state.tagColorArgbFor(filter)?.let(::Color)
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
                    .clickable { onAction(ContactsAction.TagFilterChanged(filter)) }
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (filter != CONTACTS_FILTER_ALL && dotColor != null) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .background(dotColor, RoundedCornerShape(50))
                    )
                    Spacer(Modifier.width(5.dp))
                }
                Text(
                    text = filter.uppercase(),
                    style = mono.copy(
                        fontSize = 9.5.sp,
                        letterSpacing = 0.5.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = if (selected) Paper else Muted
                )
            }
        }
    }
}

@Composable
private fun LedgerSectionLine(state: ContactsUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            text = if (state.query.isBlank() && state.activeFilter == CONTACTS_FILTER_ALL) {
                "ALL CONTACTS"
            } else {
                "${state.visibleCount} RESULTS"
            },
            style = mono.copy(fontSize = 9.sp, letterSpacing = 1.4.sp),
            color = Faint
        )
        Text(
            text = "${state.sort.selectedLabel.uppercase()} ${state.sortArrow()}",
            style = mono.copy(fontSize = 9.sp, letterSpacing = 0.8.sp),
            color = Faint
        )
    }
}

@Composable
private fun LedgerContactRow(
    row: ContactRowUi,
    onAction: (ContactsAction) -> Unit
) {
    val tag = row.tag.toVariantTagVisual()
    val tagColor = tag.displayColor(LineStrong)
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (row.isSelected) AccentSoft else Color.Transparent)
                .drawBehind {
                    drawRect(
                        color = tagColor.copy(alpha = if (row.isSelected) 1f else 0.5f),
                        size = Size(3.dp.toPx(), size.height)
                    )
                }
                .heightIn(min = 68.dp)
                .pointerInput(row.key) {
                    detectTapGestures(
                        onTap = { onAction(ContactsAction.CardTapped(row.key)) },
                        onLongPress = { onAction(ContactsAction.CopyRequested(row.key)) }
                    )
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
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
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 12.dp, bottom = 12.dp)
            ) {
                Text(
                    text = row.name,
                    style = TextStyle(
                        fontFamily = OutfitFamily,
                        fontSize = 14.5.sp,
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
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        color = Color(0xFF3D3B36)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
            if (row.tag != null && row.tag.name.isNotBlank()) {
                SharyTagChip(tag = tag)
            }
            Spacer(Modifier.width(16.dp))
        }
        HorizontalDivider(color = Line, thickness = 1.dp)
    }
}

@Composable
private fun LedgerSelectionBar(
    state: ContactsUiState,
    send: ContactsSendCtaUi,
    onAction: (ContactsAction) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .border(width = 1.dp, color = LineStrong)
    ) {
        if (state.showContactSecondaryActions()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LedgerTextButton(
                    label = "EDIT",
                    onClick = { onAction(ContactsAction.EditSelectedRequested) }
                )
                LedgerTextButton(
                    label = "DUPLICATE",
                    onClick = { onAction(ContactsAction.DuplicateSelectedRequested) }
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onAction(ContactsAction.SelectionCleared) },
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
                    .minimumInteractiveComponentSize()
                    .border(1.dp, Color(0xFFE4C3B6), RoundedCornerShape(8.dp))
                    .clickable { onAction(ContactsAction.DeleteSelectionRequested) }
                    .padding(horizontal = 13.dp, vertical = 12.dp),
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
                    .heightIn(min = 48.dp)
                    .background(Accent, RoundedCornerShape(8.dp))
                    .clickable { onAction(ContactsAction.SendFlowPrimaryClicked) }
                    .padding(horizontal = 14.dp),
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
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = send.contentDescription,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun LedgerTextButton(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        style = mono.copy(fontSize = 9.sp, letterSpacing = 0.6.sp),
        color = Accent,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp)
    )
}

@Composable
private fun LedgerDock(onAction: (ContactsAction) -> Unit) {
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
                .clickable { onAction(ContactsAction.AddContactRequested) }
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
                text = "Add contact",
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = Accent
            )
        }
        Text(
            text = "SELECT TO SEND",
            style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.5.sp),
            color = Faint
        )
    }
}

@Composable
private fun LedgerNavBar(onAction: (ContactsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Paper)
            .height(56.dp)
            .navigationBarsPadding()
    ) {
        LedgerNavItem(
            label = "Fields",
            selected = false,
            icon = { tint -> Icon(Icons.AutoMirrored.Filled.List, null, Modifier.size(17.dp), tint = tint) },
            onClick = { onAction(ContactsAction.SectionSelected(ContactsSectionTab.FIELDS)) },
            modifier = Modifier.weight(1f)
        )
        LedgerNavItem(
            label = "Connect",
            selected = false,
            icon = { tint -> Icon(Icons.Default.Link, null, Modifier.size(17.dp), tint = tint) },
            onClick = { onAction(ContactsAction.SectionSelected(ContactsSectionTab.CONNECT)) },
            modifier = Modifier.weight(1f)
        )
        LedgerNavItem(
            label = "Contacts",
            selected = true,
            icon = { tint -> Icon(Icons.Default.Person, null, Modifier.size(17.dp), tint = tint) },
            onClick = {},
            modifier = Modifier.weight(1f)
        )
        LedgerNavItem(
            label = "Requests",
            selected = false,
            icon = { tint -> Icon(Icons.Default.Inbox, null, Modifier.size(17.dp), tint = tint) },
            onClick = { onAction(ContactsAction.SectionSelected(ContactsSectionTab.REQUESTS)) },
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
                    .height(68.dp)
                    .shimmer()
            )
        }
    }
}

@Composable
private fun LedgerEmpty(state: ContactsUiState, onAction: (ContactsAction) -> Unit) {
    val filtering = state.query.isNotBlank() || state.activeFilter != CONTACTS_FILTER_ALL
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
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = Accent,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = if (filtering) "No matches" else "No contacts yet",
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.4).sp
            ),
            color = Ink,
            modifier = Modifier.padding(top = 18.dp)
        )
        Text(
            text = if (filtering) {
                "No stored contact matches this query or tag. Clear the filters to see the register again."
            } else {
                "Add a recipient with an email and a local alias. Their tag groups them and keeps this register easy to scan."
            },
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 13.5.sp,
                lineHeight = 21.sp,
                color = Muted
            ),
            modifier = Modifier.padding(top = 8.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp)
                .background(Accent, RoundedCornerShape(8.dp))
                .clickable {
                    if (filtering) {
                        onAction(ContactsAction.FiltersCleared)
                    } else {
                        onAction(ContactsAction.AddContactRequested)
                    }
                }
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (filtering) "Clear filters" else "Add your first contact",
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = Color.White
            )
        }
        if (!filtering) {
            Text(
                text = "NOTHING IS SENT UNTIL YOU START A SHARE",
                style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.5.sp),
                color = Faint,
                modifier = Modifier.padding(top = 14.dp)
            )
        }
    }
}
