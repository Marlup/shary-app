# UI variant architecture — Fields variant layouts

## Scope

Implement the Ledger, Canvas, and Console Fields layouts behind the Phase 2
contract and wire them to `LocalUiVariant`. No business logic or host behavior
changes.

## Change list

1. Extended the neutral contract with layout-required projections:
   - `FieldRowUi.dateAddedEpochMs` for compact recency labels.
   - `FieldsUiState.filterCounts` for tag/filter counts.
   - `FieldsCloudUi.statusLabel` for the Console status row.
2. Added shared variant helpers in `ui/screens/field/variants/`:
   - compact relative-age formatting (`now`, `5m`, `2h`, `3d`, `2w`, `3mo`).
   - tag ARGB projection fallback.
3. Added `variants/ledger/LedgerFieldsScreen.kt`:
   - paper register, hairline rules, monospaced keys/values, tag rails,
     filter chips with counts, recency column, green accent, selection bar.
4. Added `variants/canvas/CanvasFieldsScreen.kt`:
   - ivory surface, serif keys, soft cards, tag pills, selection rings,
     terracotta add action, dark rounded dock, teal selection.
5. Added `variants/console/ConsoleFieldsScreen.kt`:
   - dark panels, terminal status row, `/` command search, mode tabs, tag
     badges, lime action bar, compact nav.
6. Wired all three in `FieldsHost` behind `LocalUiVariant`; BASELINE remains
   unchanged.
7. Added `FieldsVariantSupportTest` and extended `FieldsPresenterStateTest` for
   filter counts, row timestamps, and cloud status label.

## Plan source

[[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 4 — Fields variants]]
Contract source:
[[docs/backlog/works/2026-12-08/ui-variant-phase-2.md]].

## Design decisions

- The variants render the same contract state/actions; no variant calls a
  ViewModel or reads a repository.
- The designs show "updated" recency, but the app only stores `dateAdded`.
  Ledger labels the column from `dateAdded` rather than inventing an update
  timestamp.
- The design mocks use a "More" tab; the app has a real Connect section, so all
  variants keep Fields / Connect / Contacts / Requests navigation to preserve
  behavior.
- Ledger values use JetBrains Mono as specified; Canvas uses the brand Gupter
  serif; Console uses mono keys with Outfit values.
- Tag colours come from the existing tag value object projected as ARGB. Console
  falls back to its lavender badge colour when a tag is too dark for the panel.
- Variants own only local ephemeral UI (open overflow menu, open sort menu);
  screen state stays in the presenter.
- Interaction targets are at least 48 dp for selection, filters, navigation,
  sort, and destructive actions.

## Validation

- `:app:compileDebugKotlin` — **BUILD SUCCESSFUL**.
- `:app:testDebugUnitTest --tests "com.shary.app.ui.screens.field.*"` —
  **BUILD SUCCESSFUL**.
- After Contacts/Requests reconciliation: full
  `:app:assembleDebug :app:testDebugUnitTest` — **BUILD SUCCESSFUL**, 335 tests,
  0 failures, including the variant architecture guardrail.

## Result summary

All four Fields renderers now consume the same contract: BASELINE preserves the
current product UI, and Ledger/Canvas/Console implement the three researched
directions. The debug variant lab switches the whole Fields screen live.

Residual items:

- No device/emulator is attached in this session, so no runtime screenshots or
  visual checks were captured.
- Real-device tuning is still needed for status-bar/navigation-bar insets, font
  scale, and long keys/values.
- The designs' "updated" and "More" concepts are intentionally not fabricated;
  see design decisions.
- Contacts and Requests extractions are running in isolated worktrees and will
  be reconciled separately.
