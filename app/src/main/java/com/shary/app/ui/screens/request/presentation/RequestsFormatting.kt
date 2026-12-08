package com.shary.app.ui.screens.request.presentation

import com.shary.app.core.domain.models.RequestDeliverySummary
import com.shary.app.core.domain.models.RequestDomain
import com.shary.app.core.domain.models.deliverySummaryOrNull
import com.shary.app.core.domain.types.enums.RequestListMode
import com.shary.app.ui.screens.request.contract.RequestsListMode
import com.shary.app.ui.screens.request.contract.RequestsStatusTone
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Compact card timestamp, matching the pre-extraction Requests list. */
internal fun Instant.toRequestTimestampLabel(): String =
    DateTimeFormatter.ofPattern("dd MMM yyyy")
        .withZone(ZoneId.systemDefault())
        .format(this)

internal fun RequestDomain.cardStatusLabel(mode: RequestListMode): String = when (mode) {
    RequestListMode.RECEIVED -> if (responded) "Responded" else "Pending"
    RequestListMode.SENT -> when (deliverySummaryOrNull()) {
        RequestDeliverySummary.SENT -> "Sent"
        RequestDeliverySummary.PARTIAL -> "Partial"
        RequestDeliverySummary.FAILED -> "Failed"
        null -> "Sent"
    }
}

internal fun RequestDomain.cardStatusTone(mode: RequestListMode): RequestsStatusTone = when (mode) {
    RequestListMode.RECEIVED ->
        if (responded) RequestsStatusTone.RECEIVED else RequestsStatusTone.PENDING
    RequestListMode.SENT -> when (deliverySummaryOrNull()) {
        RequestDeliverySummary.SENT -> RequestsStatusTone.SENT
        RequestDeliverySummary.PARTIAL -> RequestsStatusTone.PARTIAL
        RequestDeliverySummary.FAILED -> RequestsStatusTone.FAILED
        null -> RequestsStatusTone.SENT
    }
}

internal fun RequestListMode.toContractMode(): RequestsListMode = when (this) {
    RequestListMode.RECEIVED -> RequestsListMode.RECEIVED
    RequestListMode.SENT -> RequestsListMode.SENT
}

internal fun RequestsListMode.toDomainMode(): RequestListMode = when (this) {
    RequestsListMode.RECEIVED -> RequestListMode.RECEIVED
    RequestsListMode.SENT -> RequestListMode.SENT
}
