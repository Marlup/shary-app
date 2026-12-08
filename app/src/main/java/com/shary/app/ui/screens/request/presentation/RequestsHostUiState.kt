package com.shary.app.ui.screens.request.presentation

import com.shary.app.application.request.RequestInboxDecisionState
import com.shary.app.core.domain.models.FieldDomain
import com.shary.app.core.domain.models.RequestDomain
import com.shary.app.core.domain.types.enums.RequestListMode
import com.shary.app.core.domain.types.valueobjects.CloudInboxItem

/**
 * Host-only dialog state. Variants never receive this type; it exists so the
 * shared dialogs keep using domain snapshots exactly as before.
 */
data class RequestsHostUiState(
    val detail: RequestDetailUi? = null,
    val addRequestVisible: Boolean = false,
    val match: RequestsMatchUi? = null,
    val inboxVisible: Boolean = false,
    val inboxLoading: Boolean = false,
    val inboxItems: List<CloudInboxItem> = emptyList(),
    val inboxDecisionState: RequestInboxDecisionState = RequestInboxDecisionState.Idle,
    val changePasswordVisible: Boolean = false,
    val changePasswordBusy: Boolean = false
)

/**
 * Immutable detail snapshot. [primaryActionLabel] is null when the current mode
 * or response state does not offer a match action.
 */
data class RequestDetailUi(
    val request: RequestDomain,
    val mode: RequestListMode,
    val matchedFieldCount: Int?,
    val primaryActionLabel: String?
)

/** State for the shared field-matching dialog. */
data class RequestsMatchUi(
    val storedFields: List<FieldDomain>,
    val requestFields: List<FieldDomain>
)
