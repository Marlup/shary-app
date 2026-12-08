package com.shary.app.ui.screens.settings.contract

/**
 * Variant-facing state for the Settings screen.
 *
 * The screen is mostly a composition of persisted preferences, so the host
 * projects the existing ViewModel state into this immutable, display-ready
 * shape. Layouts read only titles, labels, values, and selections; they never
 * touch `AppSettings`, ViewModels, repositories, or Hilt.
 *
 * This contract is pure Kotlin: no Android, Compose, Hilt, ViewModel, or domain
 * types.
 */
data class SettingsUiState(
    val title: String = "Settings",
    val subtitle: String = "Privacy, cloud and local preferences",
    val accountEmail: String = "",
    val sections: List<SettingsSectionUi> = emptyList(),
    val footerNote: String = "",
    /**
     * Section id after which the host renders the debug variant lab, or null
     * when the lab must stay hidden (release builds).
     *
     * The lab is a host slot rather than contract rows because it is the only
     * control that must never become reachable in release builds.
     */
    val labSlotAfterSectionId: String? = null
)

/** Stable section identifiers used by hosts and layouts. */
object SettingsSectionIds {
    const val CONNECTORS = "connectors"
    const val VAULT = "vault"
    const val RECOVERY = "recovery"
    const val DANGER = "danger"
    const val PREFERENCES = "preferences"
}

enum class SettingsSectionTone {
    STANDARD,

    /** Destructive work; layouts isolate it and pair the tone with colour. */
    DANGER
}

data class SettingsSectionUi(
    val id: String,
    /**
     * Section heading. Empty for the preferences block, which the current
     * production layout renders as an unlabelled list card.
     */
    val title: String,
    val description: String? = null,
    val tone: SettingsSectionTone = SettingsSectionTone.STANDARD,
    val rows: List<SettingsRowUi> = emptyList()
)

/**
 * One row inside a section. Layouts render these in order; the host decides
 * which rows exist and what they contain.
 */
sealed interface SettingsRowUi {
    val id: String
}

data class SettingsToggleRowUi(
    override val id: String,
    val title: String,
    val subtitle: String,
    val checked: Boolean,
    val toggle: SettingsToggle,
    /** Optional value shown next to the switch, such as the remembered email. */
    val value: String? = null
) : SettingsRowUi

data class SettingsChoiceRowUi(
    override val id: String,
    val title: String,
    val subtitle: String,
    val group: SettingsChoiceGroup,
    val options: List<SettingsChoiceOptionUi>
) : SettingsRowUi

/** The revealed recovery secret, rendered as selectable monospace text. */
data class SettingsSecretRowUi(
    override val id: String,
    val value: String
) : SettingsRowUi

data class SettingsActionsRowUi(
    override val id: String,
    val actions: List<SettingsActionUi>,
    val layout: SettingsActionLayout = SettingsActionLayout.STACK
) : SettingsRowUi

/** Inline message or validation error owned by the host. */
data class SettingsNoteRowUi(
    override val id: String,
    val text: String,
    val tone: SettingsNoteTone = SettingsNoteTone.MUTED
) : SettingsRowUi

enum class SettingsNoteTone {
    MUTED,
    ERROR
}
