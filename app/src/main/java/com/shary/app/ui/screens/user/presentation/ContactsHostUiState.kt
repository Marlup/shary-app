package com.shary.app.ui.screens.user.presentation

import com.shary.app.core.domain.models.UserDomain
import com.shary.app.ui.screens.user.contract.ContactsSendCtaUi

/**
 * Host-only dialog state. Variants never receive this type; it exists so the
 * shared dialogs keep using domain snapshots exactly as before.
 */
data class ContactsHostUiState(
    val detailUser: UserDomain? = null,
    val detailFlowCta: ContactsSendCtaUi? = null,
    val editor: ContactsEditorTarget? = null,
    val editorSaving: Boolean = false,
    val editorError: String? = null,
    val tagEditorUser: UserDomain? = null,
    val changePasswordVisible: Boolean = false,
    val changePasswordBusy: Boolean = false
)

/** Which shared contact editor dialog is open. Targets are immutable domain snapshots. */
sealed interface ContactsEditorTarget {
    data object Add : ContactsEditorTarget
    data class Copy(val source: UserDomain) : ContactsEditorTarget
    data class Update(val target: UserDomain) : ContactsEditorTarget
}
