package com.shary.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class SectionTab {
    FIELDS,
    CONNECT,
    USERS,
    REQUESTS
}

/**
 * One bottom navigation for every variant.
 *
 * Geometry, icon set, label size, and height are fixed so switching tabs or
 * variants never changes the bar. Only the theme colours and the label font
 * family vary, through [MaterialTheme].
 */
@Composable
fun SharySectionNavigationBar(
    currentTab: SectionTab,
    onTabSelected: (SectionTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            thickness = 1.dp
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionTabItem(
                label = "Fields",
                icon = Icons.AutoMirrored.Filled.List,
                selected = currentTab == SectionTab.FIELDS,
                onClick = { onTabSelected(SectionTab.FIELDS) },
                modifier = Modifier.weight(1f)
            )
            SectionTabItem(
                label = "Contacts",
                icon = Icons.Default.Person,
                selected = currentTab == SectionTab.USERS,
                onClick = { onTabSelected(SectionTab.USERS) },
                modifier = Modifier.weight(1f)
            )
            SectionTabItem(
                label = "Requests",
                icon = Icons.Default.Inbox,
                selected = currentTab == SectionTab.REQUESTS,
                onClick = { onTabSelected(SectionTab.REQUESTS) },
                modifier = Modifier.weight(1f)
            )
            SectionTabItem(
                label = "Connect",
                icon = Icons.Default.Link,
                selected = currentTab == SectionTab.CONNECT,
                onClick = { onTabSelected(SectionTab.CONNECT) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SectionTabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .selectable(
                selected = selected,
                role = Role.Tab,
                onClick = onClick
            )
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                lineHeight = 12.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}
