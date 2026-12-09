package com.shary.app.ui.screens.user.variants.harness

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.ComposeTestRule
import com.shary.app.core.variants.UiVariant
import com.shary.app.ui.screens.user.contract.ContactsAction
import com.shary.app.ui.screens.user.contract.ContactsUiState
import com.shary.app.ui.screens.user.variants.baseline.BaselineContactsScreen
import com.shary.app.ui.screens.user.variants.canvas.CanvasContactsScreen
import com.shary.app.ui.screens.user.variants.console.ConsoleContactsScreen
import com.shary.app.ui.screens.user.variants.ledger.LedgerContactsScreen
import com.shary.app.ui.screens.variants.harness.captureVariantFrame
import com.shary.app.ui.screens.variants.harness.variantScreenshotRoot
import com.shary.app.ui.theme.SharyTheme
import com.shary.app.ui.theme.VariantTheme
import java.io.File
import org.junit.Assert.assertEquals

/** The four Contacts variants, kept in the order used by reports. */
internal enum class ContactsVariantId(val dirName: String, val displayName: String) {
    BASELINE("baseline", "Baseline"),
    LEDGER("ledger", "Ledger"),
    CANVAS("canvas", "Canvas"),
    CONSOLE("console", "Console")
}

internal const val CONTACTS_HARNESS_ROOT_TAG = "contacts-variant-harness-root"

/**
 * Renders one Contacts variant through a small state holder so a single test
 * can walk every fixture state without calling `setContent` twice.
 */
@Composable
internal fun ContactsVariantHost(
    variant: ContactsVariantId,
    state: ContactsUiState,
    onAction: (ContactsAction) -> Unit
) {
    VariantTheme(variant = UiVariant.valueOf(variant.name)) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag(CONTACTS_HARNESS_ROOT_TAG)
    ) {
        val snackbarHost: @Composable () -> Unit = {}
        when (variant) {
            ContactsVariantId.BASELINE -> BaselineContactsScreen(
                state = state,
                onAction = onAction,
                snackbarHost = snackbarHost
            )

            ContactsVariantId.LEDGER -> LedgerContactsScreen(
                state = state,
                onAction = onAction,
                snackbarHost = snackbarHost
            )

            ContactsVariantId.CANVAS -> CanvasContactsScreen(
                state = state,
                onAction = onAction,
                snackbarHost = snackbarHost
            )

            ContactsVariantId.CONSOLE -> ConsoleContactsScreen(
                state = state,
                onAction = onAction,
                snackbarHost = snackbarHost
            )
        }
    }
    }
}

/**
 * Renders [initialState] for [variant] with the real [SharyTheme], exactly as
 * the host does, and returns a setter used by screenshot tests to swap states.
 *
 * Screenshot tests should pause the test clock before calling this so the
 * loading shimmer cannot stall `waitForIdle`.
 */
internal fun ComposeContentTestRule.renderContactsVariant(
    variant: ContactsVariantId,
    initialState: ContactsUiState,
    onAction: (ContactsAction) -> Unit = {}
): (ContactsUiState) -> Unit {
    var state by mutableStateOf(initialState)
    setContent {
        SharyTheme {
            ContactsVariantHost(
                variant = variant,
                state = state,
                onAction = onAction
            )
        }
    }
    return { next -> state = next }
}

/** Directory that receives generated PNGs; never committed (under `build/`). */
internal fun contactsScreenshotRoot(): File = variantScreenshotRoot("contacts")

/**
 * Captures the harness root and writes a PNG under
 * `build/reports/screenshots/contacts/<variant>/<state>.png`.
 */
internal fun ComposeTestRule.captureContactsVariant(
    variant: ContactsVariantId,
    stateId: String
): File = captureVariantFrame(
    section = "contacts",
    rootTag = CONTACTS_HARNESS_ROOT_TAG,
    variantDir = variant.dirName,
    stateId = stateId,
    label = "${variant.displayName}/$stateId"
)

/** Asserts the single action a Contacts control dispatched. */
internal fun assertContactsAction(
    actions: List<ContactsAction>,
    expected: ContactsAction,
    control: String
) {
    assertEquals(
        "$control should dispatch $expected exactly once, got $actions",
        listOf(expected),
        actions
    )
}