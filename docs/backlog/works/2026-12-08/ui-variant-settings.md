# UI variant architecture — Settings variants

## Scope

Add Ledger, Canvas, and Console Settings layouts while preserving every setting,
dialog, and the debug variant lab. Settings is mostly composition of persisted
preferences, so the boundary is a host + pure immutable state rather than a
presenter/effect pipeline.

## Change list

1. `SettingsScreen.kt` is now a thin entry; `SettingsHost.kt` resolves
   `SettingsViewModel`, `UserViewModel`, and `UiVariantViewModel`, owns
   launchers, clipboard, navigation, dialogs, and the debug lab slot.
2. `SettingsDialogs.kt` holds the moved-verbatim passphrase, import preview,
   delete-account, and recovery-rotation dialogs.
3. `contract/SettingsUiState` + `SettingsAction` define neutral sections, rows,
   toggles, choices, and action rows.
4. `presentation/SettingsPresenter` maps `AppSettings` + host UI state into the
   contract; `SettingsFormatting` owns email fallback, copy subtitles, and the
   footer note.
5. Added `variants/{baseline,ledger,canvas,console}/…SettingsScreen.kt`.
   Baseline preserves the current layout/section order; Ledger is the register,
   Canvas the warm record, Console the dark control panel.
6. `VariantLabSection` is passed as a host slot, gated by `BuildConfig.DEBUG`,
   with a presenter marker after the recovery section. No variant duplicates it.
7. Added 18 tests (12 presenter, 6 formatting).

## Plan source

[[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 6 — Summary, Settings, Connectors, Auth]]
Prior summary:
[[docs/backlog/works/2026-12-08/ui-variant-summary.md]].

## Design decisions

- No `SettingsEffect`: every outcome is state-driven by ViewModels; one-shot
  effects would duplicate existing state.
- The host owns all Android/launcher/dialog behavior; variants import only the
  contract, design system, Compose, and theme.
- The debug lab is a host slot so every variant can switch back and the lab is
  never rebuilt or duplicated per layout.
- Preserved: connectors navigation, vault export/import, recovery
  reveal/hide/copy/rotate, delete account, remember email, cloud inbox/expiry,
  friendly sender labels, biometric inbox, compact list, Wi-Fi-only sync,
  long-press/copy timing, clipboard auto-clear, all dialogs/validation/busy
  states, and confirmation wording.
- Current Settings has no theme picker or logout action; none was added or
  removed.

## Validation

- `:app:assembleDebug :app:testDebugUnitTest` — **BUILD SUCCESSFUL**.
- Full JVM suite: **514 tests, 0 failures** (95 suites).
- Settings package: 18 new tests.

## Result summary

Settings now has all four renderers behind one neutral state, with the debug lab
reachable in every variant.

Residual items:

- No device: visual parity, SAF pickers, passphrase dialogs, recovery clipboard,
  and font-scale/dark-theme contrast need manual verification.
- Live lab switching is verified in code, not on-device.
- Settings is not yet in the screenshot harness.
