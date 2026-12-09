package com.shary.app.ui.screens.settings.variants.harness

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.ComposeTestRule
import com.shary.app.ui.screens.settings.contract.SettingsAction
import com.shary.app.ui.screens.settings.contract.SettingsUiState
import com.shary.app.ui.screens.settings.variants.baseline.BaselineSettingsScreen
import com.shary.app.ui.screens.settings.variants.canvas.CanvasSettingsScreen
import com.shary.app.ui.screens.settings.variants.console.ConsoleSettingsScreen
import com.shary.app.ui.screens.settings.variants.ledger.LedgerSettingsScreen
import com.shary.app.ui.screens.variants.harness.captureVariantFrame
import com.shary.app.ui.screens.variants.harness.variantScreenshotRoot
import com.shary.app.ui.theme.SharyShapes
import com.shary.app.ui.theme.SharyTheme
import com.shary.app.ui.theme.VariantTheme
import com.shary.app.ui.theme.SharyTypography
import java.io.File
import org.junit.Assert.assertEquals
import com.shary.app.core.variants.UiVariant

/** The four Settings variants, kept in the order used by reports. */
internal enum class SettingsVariantId(val dirName: String, val displayName: String) {
    BASELINE("baseline", "Baseline"),
    LEDGER("ledger", "Ledger"),
    CANVAS("canvas", "Canvas"),
    CONSOLE("console", "Console")
}

/**
 * Material colour scheme used to render the frame.
 *
 * The production [SharyTheme] only exposes a light scheme today and every
 * Settings variant hardcodes its own surface colours, so [DARK] re-colours only
 * the Material-derived parts (switches, chips, `onSurfaceVariant` text). It
 * still proves the layouts do not rely on `MaterialTheme.colorScheme` for their
 * page surface. When the app grows a real dark theme, this knob should switch
 * to that theme instead.
 */
internal enum class SettingsSurfaceTheme { LIGHT, DARK }

/** One renderable Settings frame: contract state plus the scheme to draw it in. */
internal data class SettingsVariantRenderState(
    val ui: SettingsUiState,
    val theme: SettingsSurfaceTheme = SettingsSurfaceTheme.LIGHT
)

internal const val SETTINGS_HARNESS_ROOT_TAG = "settings-variant-harness-root"

/**
 * Renders one Settings variant through a small state holder so a single test can
 * walk every fixture state without calling `setContent` twice.
 */
@Composable
internal fun SettingsVariantHost(
    variant: SettingsVariantId,
    renderState: SettingsVariantRenderState,
    onAction: (SettingsAction) -> Unit,
    labSlot: @Composable () -> Unit = {}
) {
    VariantTheme(variant = UiVariant.valueOf(variant.name)) {
    val content: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag(SETTINGS_HARNESS_ROOT_TAG)
        ) {
            when (variant) {
                SettingsVariantId.BASELINE -> BaselineSettingsScreen(
                    state = renderState.ui,
                    onAction = onAction,
                    labSlot = labSlot
                )

                SettingsVariantId.LEDGER -> LedgerSettingsScreen(
                    state = renderState.ui,
                    onAction = onAction,
                    labSlot = labSlot
                )

                SettingsVariantId.CANVAS -> CanvasSettingsScreen(
                    state = renderState.ui,
                    onAction = onAction,
                    labSlot = labSlot
                )

                SettingsVariantId.CONSOLE -> ConsoleSettingsScreen(
                    state = renderState.ui,
                    onAction = onAction,
                    labSlot = labSlot
                )
            }
        }
    }

    when (renderState.theme) {
        SettingsSurfaceTheme.LIGHT -> SharyTheme(content = content)
        SettingsSurfaceTheme.DARK -> MaterialTheme(
            colorScheme = darkColorScheme(),
            typography = SharyTypography,
            shapes = SharyShapes,
            content = content
        )
    }
    }
}

/**
 * Renders [initialState] for [variant] and returns a setter used by screenshot
 * tests to swap states, including the colour scheme.
 */
internal fun ComposeContentTestRule.renderSettingsVariant(
    variant: SettingsVariantId,
    initialState: SettingsVariantRenderState,
    onAction: (SettingsAction) -> Unit = {},
    labSlot: @Composable () -> Unit = {}
): (SettingsVariantRenderState) -> Unit {
    var renderState by mutableStateOf(initialState)
    setContent {
        SettingsVariantHost(
            variant = variant,
            renderState = renderState,
            onAction = onAction,
            labSlot = labSlot
        )
    }
    return { next -> renderState = next }
}

/** Directory that receives generated PNGs; never committed (under `build/`). */
internal fun settingsScreenshotRoot(): File = variantScreenshotRoot("settings")

/**
 * Captures the harness root and writes a PNG under
 * `build/reports/screenshots/settings/<variant>/<state>.png`.
 */
internal fun ComposeTestRule.captureSettingsVariant(
    variant: SettingsVariantId,
    stateId: String
): File = captureVariantFrame(
    section = "settings",
    rootTag = SETTINGS_HARNESS_ROOT_TAG,
    variantDir = variant.dirName,
    stateId = stateId,
    label = "${variant.displayName}/$stateId"
)

/** Asserts the single action a Settings control dispatched. */
internal fun assertSettingsAction(
    actions: List<SettingsAction>,
    expected: SettingsAction,
    control: String
) {
    assertEquals(
        "$control should dispatch $expected exactly once, got $actions",
        listOf(expected),
        actions
    )
}