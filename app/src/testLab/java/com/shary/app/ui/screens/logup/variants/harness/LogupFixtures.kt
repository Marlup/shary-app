package com.shary.app.ui.screens.logup.variants.harness

import com.shary.app.ui.screens.logup.contract.LogupUiState

/** One named [LogupUiState] fixture used by the screenshot and semantics tests. */
internal data class LogupVariantStateFixture(
    val id: String,
    val description: String,
    val state: LogupUiState
)

/**
 * Deterministic Create-account fixtures.
 *
 * Auth failures are host-chrome snackbars, not layout state, so the matrix has
 * no error frame. `locked` covers the one layout-visible failure shape:
 * credentials that exist on the device but cannot be unlocked.
 */
internal object LogupFixtures {

    const val EMAIL = "ada@example.com"
    const val USERNAME = "ada"
    const val PASSPHRASE = "correct horse battery"
    const val LOADING_LABEL = "Creating..."

    val idle = LogupVariantStateFixture(
        id = "idle",
        description = "Empty form, ready to create an account",
        state = LogupUiState()
    )

    val loading = LogupVariantStateFixture(
        id = "loading",
        description = "Account creation in flight: email and username disabled",
        state = LogupUiState(
            email = EMAIL,
            username = USERNAME,
            password = PASSPHRASE,
            passwordConfirm = PASSPHRASE,
            isLoading = true,
            fieldsEnabled = false,
            submitLabel = LOADING_LABEL
        )
    )

    /** Locked device credentials, the only layout-rendered failure state. */
    val locked = LogupVariantStateFixture(
        id = "locked-credentials",
        description = "Locked device credentials with the retry-unlock action",
        state = LogupUiState(
            email = EMAIL,
            username = USERNAME,
            credentialsLocked = true
        )
    )

    /** States rendered by the screenshot matrix, in deterministic order. */
    val screenshotMatrix: List<LogupVariantStateFixture> = listOf(idle, loading, locked)
}
