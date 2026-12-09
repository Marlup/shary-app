# Settings screen boundary

Settings is mostly a composition of persisted preferences, so it uses a
**host + immutable state** boundary instead of a presenter/effect pipeline.

| Path | Responsibility |
|---|---|
| `SettingsScreen.kt` | Navigation entry point; signature unchanged. Delegates to `SettingsHost`. |
| `SettingsHost.kt` | Resolves the Hilt ViewModels, owns the export/import launchers, clipboard, navigation, dialogs, and the debug variant lab. Projects ViewModel state into the contract and routes `SettingsAction` back to the ViewModels. |
| `SettingsDialogs.kt` | Host-owned passphrase, import-preview, delete-account, and recovery-rotation dialogs. Text, validation, busy states, and destructive confirmations are shared by every layout. |
| `contract/` | Pure variant-facing `SettingsUiState`, `SettingsAction`, and display models. No Android, Compose, Hilt, ViewModel, or domain imports. |
| `presentation/SettingsPresenter.kt` | `buildSettingsUiState(input)` maps `AppSettings` + transient host state into the contract. Pure and unit-tested. |
| `presentation/SettingsFormatting.kt` | Account-email fallback, copy/clipboard subtitles, and the expiry footer note. |
| `variants/baseline/` | The current production layout, expressed through the contract. Visually and behaviourally unchanged. |
| `variants/ledger/` | Paper register: numbered groups, mono key/value rows, green active state. |
| `variants/canvas/` | Warm record: ivory cards, serif headings, terracotta accent. |
| `variants/console/` | Dark console: numbered panels, lime active state, isolated red danger zone. |
| `VariantLabSection.kt` | Debug-only switcher. Rendered by the host as a slot in every layout. |

## Why no effect channel

Dialogs, inline messages, and busy states are already driven by ViewModel state
(`VaultTransferUiState`, `AccountDeletionUiState`, `RecoveryRotationUiState`).
There is nothing one-shot to emit, so the contract ends at state + actions. The
host keeps the dialogs and launchers; variants only render the settings list.

## Why the variant lab is a slot

The lab is the only control that must never appear in release builds. The host
passes a `labSlot` composable, gated by `BuildConfig.DEBUG`, and the presenter
marks the section after which it belongs. Layouts only invoke the slot, so they
cannot accidentally render the lab in release and the four layouts do not
duplicate the switcher.

## Rules

1. A variant imports only `contract/`, `core/designsystem`, Compose, existing
   `ui/components`, theme tokens, and pure helpers. It must not import
   `viewmodels`, `infrastructure`, `core.domain`, or Hilt.
2. Every setting, dialog, validation message, and disabled reason stays
   host-owned. Layouts receive display-ready rows and dispatch neutral actions.
3. `BASELINE` must remain visually and behaviourally identical; the layout is
   only re-expressed through the contract, not redesigned.
4. Interactive rows keep at least 48 dp targets and pair colour with text or a
   marker (for example `ON`/`OFF`, `●`, or `DANGER ZONE`).

## Verification

- Contract/presenter/formatting tests:
  `.\gradlew.bat :app:testLabDebugUnitTest --tests "com.shary.app.ui.screens.settings.*"`
- Full gate:
  `.\gradlew.bat :app:assembleDebug :app:testLabDebugUnitTest --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process`

Manual device checks still required: export/import file pickers, passphrase
validation, recovery-secret copy, rotation and deletion confirmations, biometric
availability messaging, font scale, and live variant switching.
