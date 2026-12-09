package com.shary.app.ui.screens.user.variants.console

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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shary.app.core.designsystem.SharyStatusBadge
import com.shary.app.core.designsystem.SharySurfaceCard
import com.shary.app.core.designsystem.displayColor
import com.shary.app.core.designsystem.displayName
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

/** Action-first dark Contacts layout: command search, mode filters, lime actions. */
@Composable
fun ConsoleContactsScreen(
    state: ContactsUiState,
    onAction: (ContactsAction) -> Unit,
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
                val send = state.sendCta
                if (send != null) {
                    ConsoleSelectionBar(state, send, onAction)
                } else {
                    ConsoleDock(onAction)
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
            when {
                state.loading && !state.isFiltering -> ConsoleSkeleton()
                state.rows.isEmpty() -> ConsoleEmpty(state, onAction)
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 18.dp,
                        end = 18.dp,
                        top = 2.dp,
                        bottom = 12.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(items = state.rows, key = { it.key }) { row ->
                        ConsoleContactRow(row = row, onAction = onAction)
                    }
                }
            }
        }
    }
}

@Composable
private fun ConsoleStatusRow(state: ContactsUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "RECIPIENTS · ${state.totalCount}",
            style = mono.copy(fontSize = 8.5.sp, letterSpacing = 1.1.sp),
            color = Faint
        )
        Text(
            text = "${state.tagFilterCount()} TAGS",
            style = mono.copy(fontSize = 8.5.sp, letterSpacing = 1.1.sp),
            color = Faint
        )
    }
}

@Composable
private fun ConsoleTitleRow(state: ContactsUiState, onAction: (ContactsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            text = "Contacts",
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
                text = "${state.visibleCount}/${state.totalCount}",
                style = mono.copy(fontSize = 9.sp, letterSpacing = 0.9.sp),
                color = Faint
            )
            ConsoleOverflow(onAction)
        }
    }
}

@Composable
private fun ConsoleOverflow(onAction: (ContactsAction) -> Unit) {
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
private fun ConsoleCommand(state: ContactsUiState, onAction: (ContactsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp)
            .heightIn(min = 46.dp)
            .background(Panel, RoundedCornerShape(9.dp))
            .border(1.dp, Line, RoundedCornerShape(9.dp))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "/",
            style = mono.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
            color = Cyan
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
                    style = mono.copy(fontSize = 11.sp, letterSpacing = 0.3.sp),
                    color = Faint
                )
            }
            BasicTextField(
                value = state.query,
                onValueChange = { onAction(ContactsAction.QueryChanged(it)) },
                singleLine = true,
                textStyle = mono.copy(
                    fontSize = 11.5.sp,
                    letterSpacing = 0.2.sp,
                    color = TextMain
                ),
                cursorBrush = SolidColor(Cyan),
                modifier = Modifier.fillMaxWidth()
            )
        }
        ConsoleSortControl(state, onAction)
    }
}

@Composable
private fun ConsoleSortControl(state: ContactsUiState, onAction: (ContactsAction) -> Unit) {
    Box {
        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .background(Panel2, RoundedCornerShape(5.dp))
                .border(1.dp, Line, RoundedCornerShape(5.dp))
                .clickable { onAction(ContactsAction.SortMenuToggled) }
                .padding(horizontal = 7.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = state.sort.selectedLabel.uppercase(),
                style = mono.copy(fontSize = 8.sp, letterSpacing = 0.8.sp),
                color = Muted
            )
            Text(
                text = " ${state.sortArrow()}",
                style = mono.copy(fontSize = 8.sp, letterSpacing = 0.sp),
                color = Cyan
            )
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
                            style = mono.copy(fontSize = 11.sp),
                            color = if (option.isSelected) Lime else TextMain
                        )
                    },
                    onClick = { onAction(ContactsAction.SortOptionSelected(option.parameterName)) }
                )
            }
        }
    }
}

@Composable
private fun ConsoleModes(state: ContactsUiState, onAction: (ContactsAction) -> Unit) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        items(state.filters) { filter ->
            val selected = filter == state.activeFilter
            val dotColor = state.tagColorArgbFor(filter)?.let(::Color)
            Column(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onAction(ContactsAction.TagFilterChanged(filter)) }
                    .padding(top = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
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
                        style = mono.copy(fontSize = 9.sp, letterSpacing = 1.0.sp),
                        color = if (selected) TextMain else Faint
                    )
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
private fun ConsoleListHead(state: ContactsUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (state.query.isBlank() && state.activeFilter == CONTACTS_FILTER_ALL) {
                "CONTACT / EMAIL"
            } else {
                "${state.visibleCount} MATCHES"
            },
            style = mono.copy(fontSize = 8.sp, letterSpacing = 1.3.sp),
            color = Faint
        )
        Text(
            text = "${state.sort.selectedLabel.uppercase()} ${state.sortArrow()}",
            style = mono.copy(fontSize = 8.sp, letterSpacing = 0.9.sp),
            color = Muted
        )
    }
}

@Composable
private fun ConsoleContactRow(
    row: ContactRowUi,
    onAction: (ContactsAction) -> Unit
) {
    val tag = row.tag.toVariantTagVisual()
    val tagColor = tag.displayColor(TagColor)
    SharySurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp),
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
            modifier = Modifier
                .fillMaxWidth()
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
                    .padding(start = 12.dp)
                    .size(32.dp)
                    .background(Panel2, RoundedCornerShape(8.dp))
                    .border(1.dp, Line, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = contactMonogram(row.name, row.email),
                    style = mono.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.1.sp
                    ),
                    color = TextMain
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp, vertical = 10.dp)
            ) {
                Text(
                    text = row.name,
                    style = TextStyle(
                        fontFamily = OutfitFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TextMain,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = row.email,
                    style = mono.copy(
                        fontSize = 10.sp,
                        letterSpacing = 0.1.sp,
                        color = Color(0xFFB9C4CE)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(end = 6.dp)
                ) {
                    if (row.tag != null && row.tag.name.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .background(tagColor, RoundedCornerShape(50))
                        )
                        Spacer(Modifier.width(5.dp))
                    }
                    SharyStatusBadge(label = tag.displayName())
                }
            }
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
        }
    }
}

@Composable
private fun ConsoleDock(onAction: (ContactsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(50.dp)
                .background(Lime, RoundedCornerShape(9.dp))
                .clickable { onAction(ContactsAction.AddContactRequested) }
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ADD CONTACT",
                style = mono.copy(fontSize = 9.sp, letterSpacing = 0.9.sp),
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
    }
}

@Composable
private fun ConsoleSelectionBar(
    state: ContactsUiState,
    send: ContactsSendCtaUi,
    onAction: (ContactsAction) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (state.showContactSecondaryActions()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ConsoleTextButton(
                    label = "EDIT",
                    onClick = { onAction(ContactsAction.EditSelectedRequested) }
                )
                ConsoleTextButton(
                    label = "DUPLICATE",
                    onClick = { onAction(ContactsAction.DuplicateSelectedRequested) }
                )
            }
        }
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
                    .clickable { onAction(ContactsAction.SelectionCleared) }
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
                    .clickable { onAction(ContactsAction.SendFlowPrimaryClicked) }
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
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = send.contentDescription,
                    tint = LimeInk,
                    modifier = Modifier.size(16.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(Panel, RoundedCornerShape(9.dp))
                    .border(1.dp, Danger.copy(alpha = 0.45f), RoundedCornerShape(9.dp))
                    .clickable { onAction(ContactsAction.DeleteSelectionRequested) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete selected contacts",
                    tint = Danger,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun ConsoleTextButton(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.8.sp),
        color = Cyan,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp)
    )
}

@Composable
private fun ConsoleNavBar(onAction: (ContactsAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0A0C10))
            .height(54.dp)
            .navigationBarsPadding()
    ) {
        ConsoleNavItem(
            label = "FIELDS",
            selected = false,
            icon = { tint -> Icon(Icons.AutoMirrored.Filled.List, null, Modifier.size(16.dp), tint = tint) },
            onClick = { onAction(ContactsAction.SectionSelected(ContactsSectionTab.FIELDS)) },
            modifier = Modifier.weight(1f)
        )
        ConsoleNavItem(
            label = "CONNECT",
            selected = false,
            icon = { tint -> Icon(Icons.Default.Link, null, Modifier.size(16.dp), tint = tint) },
            onClick = { onAction(ContactsAction.SectionSelected(ContactsSectionTab.CONNECT)) },
            modifier = Modifier.weight(1f)
        )
        ConsoleNavItem(
            label = "CONTACTS",
            selected = true,
            icon = { tint -> Icon(Icons.Default.Person, null, Modifier.size(16.dp), tint = tint) },
            onClick = {},
            modifier = Modifier.weight(1f)
        )
        ConsoleNavItem(
            label = "REQUESTS",
            selected = false,
            icon = { tint -> Icon(Icons.Default.Inbox, null, Modifier.size(16.dp), tint = tint) },
            onClick = { onAction(ContactsAction.SectionSelected(ContactsSectionTab.REQUESTS)) },
            modifier = Modifier.weight(1f)
        )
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
                    .height(64.dp)
                    .background(Panel, RoundedCornerShape(9.dp))
                    .shimmer()
            )
        }
    }
}

@Composable
private fun ConsoleEmpty(state: ContactsUiState, onAction: (ContactsAction) -> Unit) {
    val filtering = state.query.isNotBlank() || state.activeFilter != CONTACTS_FILTER_ALL
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (filtering) "NO MATCHES" else "NO RECIPIENTS",
            style = mono.copy(fontSize = 11.sp, letterSpacing = 1.4.sp),
            color = Lime
        )
        Text(
            text = if (filtering) {
                "The current query or tag matches no stored contact. Clear the filters to reset the list."
            } else {
                "Your directory is empty. Add a recipient with an email and a local alias to start sharing."
            },
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = Muted
            ),
            modifier = Modifier.padding(top = 8.dp)
        )
        if (filtering) {
            Text(
                text = "CLEAR FILTERS",
                style = mono.copy(fontSize = 9.sp, letterSpacing = 0.9.sp),
                color = Cyan,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onAction(ContactsAction.FiltersCleared) }
                    .padding(top = 14.dp, bottom = 8.dp)
            )
        } else {
            Row(
                modifier = Modifier
                    .padding(top = 18.dp)
                    .heightIn(min = 48.dp)
                    .background(Lime, RoundedCornerShape(9.dp))
                    .clickable { onAction(ContactsAction.AddContactRequested) }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ADD YOUR FIRST CONTACT",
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
        }
    }
}
