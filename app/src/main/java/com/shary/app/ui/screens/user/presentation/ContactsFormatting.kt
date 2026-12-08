package com.shary.app.ui.screens.user.presentation

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.shary.app.core.domain.models.UserDomain
import com.shary.app.core.domain.types.enums.Tag
import com.shary.app.core.domain.types.enums.safeTagString
import com.shary.app.ui.screens.user.contract.ContactRowUi
import com.shary.app.ui.screens.user.contract.ContactTagUi

/**
 * Maps the domain tag to a display-ready projection. "Unknown" is the domain's
 * no-group sentinel and is intentionally projected as null so cards keep
 * hiding the chip exactly like the legacy layout.
 */
internal fun Tag?.toContactTagUi(): ContactTagUi? {
    if (this == null || this == Tag.Unknown) return null
    return ContactTagUi(
        name = safeTagString(),
        colorArgb = color?.toArgb()
    )
}

internal fun ContactTagUi.toTag(): Tag? =
    if (name.isBlank()) null else Tag.fromString(name, colorArgb?.let { Color(it) })

internal fun UserDomain.toRowUi(isSelected: Boolean): ContactRowUi = ContactRowUi(
    key = email,
    name = username,
    email = email,
    tag = tag.toContactTagUi(),
    isSelected = isSelected
)
