package com.shary.app.ui.screens.user.presentation

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.shary.app.core.domain.types.enums.Tag
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ContactsFormattingTest {
    @Test
    fun tagUiRoundTripsNameAndColor() {
        val tag = Tag.fromString("Work", Color(0xFF3366FF))

        val ui = tag.toContactTagUi()

        assertEquals("Work", ui?.name)
        assertEquals(Color(0xFF3366FF).toArgb(), ui?.colorArgb)
        assertEquals(tag, ui?.toTag())
    }

    @Test
    fun unknownTagProjectsAsNoGroup() {
        assertNull(Tag.Unknown.toContactTagUi())
        assertNull(null.toContactTagUi())
    }

    @Test
    fun rowProjectionKeepsEmailIdentityAndSelection() {
        val user = UserDomainFixture.contact("ada@example.com", username = "Ada", tag = workTag())

        val row = user.toRowUi(isSelected = true)

        assertEquals("ada@example.com", row.key)
        assertEquals("ada@example.com", row.email)
        assertEquals("Ada", row.name)
        assertEquals("Work", row.tag?.name)
        assertEquals(true, row.isSelected)
    }
}

private object UserDomainFixture {
    fun contact(email: String, username: String, tag: Tag) =
        com.shary.app.core.domain.models.UserDomain(
            username = username,
            email = email,
            tag = tag
        )
}
