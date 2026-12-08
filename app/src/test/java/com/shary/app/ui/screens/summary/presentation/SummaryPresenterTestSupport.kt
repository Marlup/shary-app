package com.shary.app.ui.screens.summary.presentation

import com.shary.app.application.cloud.CloudDeliveryKind
import com.shary.app.application.cloud.CloudDeliveryReceipt
import com.shary.app.application.cloud.CloudDeliveryState
import com.shary.app.application.cloud.CloudDeliverySummary
import com.shary.app.application.cloud.CloudRecipientOutcome
import com.shary.app.application.email.EmailShareState
import com.shary.app.core.domain.interfaces.states.CloudState
import com.shary.app.core.domain.models.FieldDomain
import com.shary.app.core.domain.models.RequestWorkflowState
import com.shary.app.core.domain.models.UserDomain
import com.shary.app.core.domain.types.enums.StatusDataSentDb
import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.core.domain.types.valueobjects.FieldValueTypes
import com.shary.app.ui.screens.summary.contract.SummaryEffect
import java.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

internal class FakeSummaryStateSource : SummaryStateSource {
    override val users = MutableStateFlow<List<UserDomain>>(emptyList())
    override val workflow = MutableStateFlow(RequestWorkflowState())
    override val emailShareState = MutableStateFlow<EmailShareState>(EmailShareState.Idle)
    override val cloudDeliveryState =
        MutableStateFlow<CloudDeliveryState>(CloudDeliveryState.Review)
    override val cloudLoading = MutableStateFlow(false)
    override val cloudState = MutableStateFlow(CloudState(isOnline = true, isUserValidated = true))
    override val settings = MutableStateFlow(AppSettings())
}

internal class FakeSummaryHostGateway : SummaryHostGateway {
    var authorizeOnRequest: Boolean = true
    var errorMessage: String = "Device authentication is unavailable on this screen"
    var calls: Int = 0

    override fun authenticateSensitive(onAuthorized: () -> Unit, onError: (String) -> Unit) {
        calls += 1
        if (authorizeOnRequest) onAuthorized() else onError(errorMessage)
    }
}

internal class SummaryPresenterTestEnv {

    val source = FakeSummaryStateSource()
    val gateway = FakeSummaryHostGateway()
    val fields = MutableStateFlow<List<FieldDomain>>(emptyList())
    val scope = CoroutineScope(Dispatchers.Unconfined + SupervisorJob())
    val effects = mutableListOf<SummaryEffect>()
    lateinit var presenter: SummaryReviewPresenter
        private set

    fun startFieldReview(
        cachedFields: List<FieldDomain> = emptyList(),
        cachedRecipients: List<UserDomain> = emptyList(),
        responseRequestId: String? = null
    ) {
        presenter = summaryFieldReviewPresenter(
            source = source,
            fields = fields,
            gateway = gateway,
            cachedFields = cachedFields,
            cachedRecipients = cachedRecipients,
            responseRequestId = responseRequestId,
            scope = scope
        )
        collectEffects()
    }

    fun startRequestReview(
        draftRequestId: String? = null,
        draftFields: () -> List<FieldDomain> = { emptyList() }
    ) {
        presenter = summaryRequestReviewPresenter(
            source = source,
            gateway = gateway,
            draftRequestId = draftRequestId,
            draftFields = draftFields,
            scope = scope
        )
        collectEffects()
    }

    fun field(
        key: String,
        value: String = "value-$key",
        alias: String = "",
        sensitive: Boolean = false
    ): FieldDomain = FieldDomain(
        key = key,
        value = if (sensitive) {
            FieldValueTypes.encodeForStorage(value, "sensitive").getOrThrow()
        } else {
            value
        },
        keyAlias = alias,
        dateAdded = Instant.parse("2026-01-15T10:00:00Z")
    )

    fun receipt(
        summary: CloudDeliverySummary,
        outcomes: List<Pair<String, StatusDataSentDb>> = listOf(
            "bob@example.com" to StatusDataSentDb.SUCCESS
        )
    ): CloudDeliveryReceipt = CloudDeliveryReceipt(
        kind = CloudDeliveryKind.DATA,
        transactionId = null,
        summary = summary,
        outcomes = outcomes.map { (address, status) -> CloudRecipientOutcome(address, status) }
    )

    fun dispose() {
        scope.cancel()
    }

    private fun collectEffects() {
        scope.launch { presenter.effects.collect { effects += it } }
    }
}

internal fun runSummaryPresenterTest(block: (SummaryPresenterTestEnv) -> Unit) = runBlocking {
    val env = SummaryPresenterTestEnv()
    try {
        block(env)
    } finally {
        env.dispose()
    }
}
