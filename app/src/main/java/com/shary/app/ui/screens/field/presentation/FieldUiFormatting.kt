package com.shary.app.ui.screens.field.presentation

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.shary.app.core.domain.models.FieldDomain
import com.shary.app.core.domain.types.enums.Tag
import com.shary.app.core.domain.types.enums.safeTagString
import com.shary.app.core.domain.types.valueobjects.FieldValueContract
import com.shary.app.core.domain.types.valueobjects.TaskValueContract
import com.shary.app.ui.screens.field.contract.FieldTagUi

/** Typed-value metadata used by cards and the detail dialog. */
internal fun FieldDomain.typedValueLabel(): String? {
    val kind = FieldValueContract.parse(value).envelope?.spec?.kind?.trim()?.lowercase()
    return when (kind) {
        "json" -> "JSON"
        "yaml", "yml" -> "YAML"
        "list" -> "List"
        "questionnaire" -> "Questionnaire"
        "file" -> "File"
        "tasks" -> "Tasks"
        "sensitive" -> "Sensitive"
        "link_url", "url", "link" -> "Link"
        else -> null
    }
}

/** Item previews for list/task envelopes in the detail dialog. */
internal fun FieldDomain.typedValueItems(): List<String> {
    val parsed = FieldValueContract.parse(value)
    val spec = parsed.envelope?.spec ?: return emptyList()
    return when (spec.kind.trim().lowercase()) {
        "list" -> {
            val separator = spec.options["separator"].orEmpty().ifBlank { "," }
            parsed.plainData
                .split(separator)
                .map { it.trim() }
                .filter { it.isNotEmpty() }
        }
        "tasks" -> TaskValueContract.decode(parsed.plainData)
            .getOrDefault(emptyList())
            .map { "${it.title} - ${it.status.wireName}" }
        else -> emptyList()
    }
}

internal fun Tag?.toFieldTagUi(): FieldTagUi =
    FieldTagUi(
        name = safeTagString(),
        colorArgb = this?.color?.toArgb()
    )

internal fun FieldTagUi.toTag(): Tag? =
    if (name.isBlank()) null else Tag.fromString(name, colorArgb?.let { Color(it) })
