package com.shary.app.core.variants

/**
 * Selectable frontend directions.
 *
 * [BASELINE] is the current production UI. The other entries are research
 * variants used for moderated tests and design evaluation.
 *
 * This type lives outside both `ui` and `infrastructure` so the selector,
 * feature hosts, and variant layouts can depend on it without creating a
 * UI-to-infrastructure or domain-to-UI dependency.
 */
enum class UiVariant(
    val storageKey: String,
    val label: String
) {
    BASELINE("baseline", "Current"),
    LEDGER("ledger", "Ledger"),
    CANVAS("canvas", "Canvas"),
    CONSOLE("console", "Console");

    companion object {
        fun fromStorage(value: String?): UiVariant =
            entries.firstOrNull { it.storageKey == value } ?: BASELINE
    }
}
