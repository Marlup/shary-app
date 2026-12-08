package com.shary.app.ui.screens.field.presentation

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.shary.app.core.domain.models.FieldDomain
import com.shary.app.core.domain.types.enums.Tag
import com.shary.app.core.domain.types.valueobjects.FieldValueTypes
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FieldUiFormattingTest {
    private val date: Instant = Instant.parse("2026-01-15T10:00:00Z")

    @Test
    fun typedValueLabelFollowsEnvelopeKind() {
        val json = field(
            value = FieldValueTypes.encodeForStorage("""{"a":1}""", "json").getOrThrow()
        )
        val sensitive = field(
            value = FieldValueTypes.encodeForStorage("secret", "sensitive").getOrThrow()
        )

        assertEquals("JSON", json.typedValueLabel())
        assertEquals("Sensitive", sensitive.typedValueLabel())
        assertTrue(sensitive.typedValueItems().isEmpty())
    }

    @Test
    fun tagUiRoundTripsNameAndColor() {
        val tag = Tag.fromString("Work", Color(0xFF3366FF))

        val ui = tag.toFieldTagUi()

        assertEquals("Work", ui.name)
        assertEquals(Color(0xFF3366FF).toArgb(), ui.colorArgb)
        assertEquals(tag, ui.toTag())
    }

    private fun field(value: String): FieldDomain = FieldDomain(
        key = "k",
        value = value,
        dateAdded = date
    )
}
