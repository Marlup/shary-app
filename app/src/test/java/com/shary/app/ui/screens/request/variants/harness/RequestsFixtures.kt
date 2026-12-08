package com.shary.app.ui.screens.request.variants.harness

import com.shary.app.ui.screens.request.contract.RequestRowUi
import com.shary.app.ui.screens.request.contract.RequestsCloudUi
import com.shary.app.ui.screens.request.contract.RequestsDockDestination
import com.shary.app.ui.screens.request.contract.RequestsDockUi
import com.shary.app.ui.screens.request.contract.RequestsEmptyUi
import com.shary.app.ui.screens.request.contract.RequestsListMode
import com.shary.app.ui.screens.request.contract.RequestsShelfDestination
import com.shary.app.ui.screens.request.contract.RequestsShelfUi
import com.shary.app.ui.screens.request.contract.RequestsStatusTone
import com.shary.app.ui.screens.request.contract.RequestsUiState

/** One named [RequestsUiState] fixture used by the screenshot and semantics tests. */
internal data class RequestsVariantStateFixture(
    val id: String,
    val description: String,
    val state: RequestsUiState
)

/**
 * Deterministic Requests fixtures for the JVM variant harness.
 *
 * Copy, counts, timestamps, and status labels are fixed strings copied from the
 * presenter's projections, so nothing depends on the wall clock, locale, or the
 * production data sources. Received fixtures carry the mode switcher's count;
 * sent fixtures keep it because the switcher shows the received count in both
 * modes.
 */
internal object RequestsFixtures {

    const val FIRST_RECEIVED_ID = "req-received-grace"
    const val SECOND_RECEIVED_ID = "req-received-alan"

    const val DOCK_PRIMARY_DESCRIPTION = "Match selected request fields"
    const val SHELF_PRIMARY_DESCRIPTION = "Select a received request to match"
    const val CLOUD_READY_DESCRIPTION = "Open request cloud inbox"
    const val CLOUD_UNAVAILABLE_DESCRIPTION = "Cloud unavailable"

    /** Canvas and Console prefix their cloud control with a visible label. */
    const val CLOUD_PREFIX = "Cloud inbox. "

    private val receivedShelf = RequestsShelfUi(
        primaryLabel = "Match fields",
        primaryContentDescription = SHELF_PRIMARY_DESCRIPTION,
        primaryDestination = RequestsShelfDestination.MATCH_FIELDS
    )

    private val sentShelf = RequestsShelfUi(
        primaryLabel = "Add requested key",
        primaryContentDescription = "Add request",
        primaryDestination = RequestsShelfDestination.ADD_REQUEST
    )

    private val cloudReady = RequestsCloudUi(
        ready = true,
        contentDescription = CLOUD_READY_DESCRIPTION
    )

    private val cloudUnavailable = RequestsCloudUi(
        ready = false,
        contentDescription = CLOUD_UNAVAILABLE_DESCRIPTION
    )

    private fun receivedRow(
        id: String,
        sender: String,
        timestamp: String,
        keys: List<String>,
        statusLabel: String,
        tone: RequestsStatusTone,
        isActive: Boolean = false
    ) = RequestRowUi(
        id = id,
        senderName = sender,
        timestampLabel = timestamp,
        fieldKeys = keys,
        fieldCount = keys.size,
        statusLabel = statusLabel,
        statusTone = tone,
        isActive = isActive,
        showMatchAction = true
    )

    private fun sentRow(
        id: String,
        sender: String,
        timestamp: String,
        keys: List<String>,
        statusLabel: String,
        tone: RequestsStatusTone
    ) = RequestRowUi(
        id = id,
        senderName = sender,
        timestampLabel = timestamp,
        fieldKeys = keys,
        fieldCount = keys.size,
        statusLabel = statusLabel,
        statusTone = tone,
        isActive = false,
        showMatchAction = false
    )

    private fun receivedRows(activeId: String? = null): List<RequestRowUi> = listOf(
        receivedRow(
            id = FIRST_RECEIVED_ID,
            sender = "Grace Hopper",
            timestamp = "2h ago",
            keys = listOf("Full name", "Email"),
            statusLabel = "RECEIVED",
            tone = RequestsStatusTone.RECEIVED,
            isActive = activeId == FIRST_RECEIVED_ID
        ),
        receivedRow(
            id = SECOND_RECEIVED_ID,
            sender = "Alan Turing",
            timestamp = "1d ago",
            keys = listOf("Company", "Role", "Phone"),
            statusLabel = "PENDING",
            tone = RequestsStatusTone.PENDING
        ),
        receivedRow(
            id = "req-received-barbara",
            sender = "Barbara Liskov",
            timestamp = "3d ago",
            keys = listOf("Home address"),
            statusLabel = "RECEIVED",
            tone = RequestsStatusTone.RECEIVED
        )
    )

    private fun sentRows(): List<RequestRowUi> = listOf(
        sentRow(
            id = "req-sent-ada",
            sender = "Ada Lovelace",
            timestamp = "1h ago",
            keys = listOf("Passport number"),
            statusLabel = "SENT",
            tone = RequestsStatusTone.SENT
        ),
        sentRow(
            id = "req-sent-edsger",
            sender = "Edsger Dijkstra",
            timestamp = "2d ago",
            keys = listOf("Email", "Phone"),
            statusLabel = "PARTIAL",
            tone = RequestsStatusTone.PARTIAL
        ),
        sentRow(
            id = "req-sent-katherine",
            sender = "Katherine Johnson",
            timestamp = "5d ago",
            keys = listOf("IBAN"),
            statusLabel = "FAILED",
            tone = RequestsStatusTone.FAILED
        )
    )

    val receivedPopulated = RequestsVariantStateFixture(
        id = "received-populated",
        description = "Three received requests with received and pending tones",
        state = RequestsUiState(
            mode = RequestsListMode.RECEIVED,
            rows = receivedRows(),
            receivedCount = 3,
            visibleCount = 3,
            shelf = receivedShelf,
            cloud = cloudReady
        )
    )

    val sentPopulated = RequestsVariantStateFixture(
        id = "sent-populated",
        description = "Three sent requests with SENT, PARTIAL, and FAILED tones",
        state = RequestsUiState(
            mode = RequestsListMode.SENT,
            rows = sentRows(),
            receivedCount = 3,
            visibleCount = 3,
            shelf = sentShelf,
            cloud = cloudReady
        )
    )

    val emptyReceived = RequestsVariantStateFixture(
        id = "empty-received",
        description = "No received requests and an unavailable cloud inbox",
        state = RequestsUiState(
            mode = RequestsListMode.RECEIVED,
            rows = emptyList(),
            receivedCount = 0,
            visibleCount = 0,
            empty = RequestsEmptyUi(
                title = "No received requests",
                body = "Incoming requests will appear here",
                actionLabel = "Sync from cloud"
            ),
            shelf = receivedShelf,
            cloud = cloudUnavailable
        )
    )

    val emptySent = RequestsVariantStateFixture(
        id = "empty-sent",
        description = "No sent requests and the add-request-key action",
        state = RequestsUiState(
            mode = RequestsListMode.SENT,
            rows = emptyList(),
            receivedCount = 3,
            visibleCount = 0,
            empty = RequestsEmptyUi(
                title = "No sent requests",
                body = "Define what you need from others and send a request",
                actionLabel = "Add requested key"
            ),
            shelf = sentShelf,
            cloud = cloudReady
        )
    )

    val searching = RequestsVariantStateFixture(
        id = "searching",
        description = "Active query with one matching received request",
        state = RequestsUiState(
            mode = RequestsListMode.RECEIVED,
            query = "grace",
            rows = receivedRows().take(1),
            receivedCount = 3,
            visibleCount = 1,
            shelf = receivedShelf,
            cloud = cloudReady
        )
    )

    val activeReceivedSelection = RequestsVariantStateFixture(
        id = "active-received",
        description = "Active received request with the match-fields dock",
        state = RequestsUiState(
            mode = RequestsListMode.RECEIVED,
            rows = receivedRows(activeId = FIRST_RECEIVED_ID),
            receivedCount = 3,
            visibleCount = 3,
            dock = RequestsDockUi(
                selectedCount = 2,
                primaryLabel = "Match fields",
                primaryContentDescription = DOCK_PRIMARY_DESCRIPTION,
                primaryDestination = RequestsDockDestination.MATCH_FIELDS,
                canDeleteSelection = false
            ),
            shelf = receivedShelf,
            cloud = cloudReady
        )
    )

    val sentDraftSelection = RequestsVariantStateFixture(
        id = "sent-draft",
        description = "Outgoing request draft with add-key and delete dock actions",
        state = RequestsUiState(
            mode = RequestsListMode.SENT,
            rows = sentRows(),
            receivedCount = 3,
            visibleCount = 3,
            dock = RequestsDockUi(
                selectedCount = 2,
                primaryLabel = "Add requested key",
                primaryContentDescription = "Add requested key",
                primaryDestination = RequestsDockDestination.ADD_REQUESTED_KEY,
                canDeleteSelection = true
            ),
            shelf = sentShelf,
            cloud = cloudReady
        )
    )

    /** States rendered by the screenshot matrix, in deterministic order. */
    val screenshotMatrix: List<RequestsVariantStateFixture> = listOf(
        receivedPopulated,
        sentPopulated,
        emptyReceived,
        emptySent,
        searching,
        activeReceivedSelection,
        sentDraftSelection
    )
}
