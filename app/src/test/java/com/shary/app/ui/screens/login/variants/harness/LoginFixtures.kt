package com.shary.app.ui.screens.login.variants.harness

import com.shary.app.ui.screens.login.contract.LoginUiState

/** One named [LoginUiState] fixture used by the screenshot and semantics tests. */
internal data class LoginVariantStateFixture(
    val id: String,
    val description: String,
    val state: LoginUiState
)

/**
 * Deterministic Sign-in fixtures.
 *
 * [LoginUiState] has no error slot: authentication failures are host-chrome
 * snackbars, not layout state. The matrix therefore uses `loaded` for the
 * in-flight/disabled shape instead of an impossible error state; see the
 * selector-gap notes in [LoginVariantControls].
 */
internal object LoginFixtures {

    const val EMAIL = "ada@example.com"
    const val PASSPHRASE = "correct horse battery"
    const val LOADING_LABEL = "Checking..."

    val idle = LoginVariantStateFixture(
        id = "idle",
        description = "Empty credentials, ready to submit",
        state = LoginUiState()
    )

    val loading = LoginVariantStateFixture(
        id = "loading",
        description = "Sign-in in flight: disabled fields and a Checking label",
        state = LoginUiState(
            email = EMAIL,
            password = PASSPHRASE,
            isLoading = true,
            fieldsEnabled = false,
            submitLabel = LOADING_LABEL
        )
    )

    val filled = LoginVariantStateFixture(
        id = "filled",
        description = "Filled credentials with the passphrase revealed",
        state = LoginUiState(
            email = EMAIL,
            password = PASSPHRASE,
            passwordVisible = true
        )
    )

    /** States rendered by the screenshot matrix, in deterministic order. */
    val screenshotMatrix: List<LoginVariantStateFixture> = listOf(idle, loading, filled)
}
