# UI variant architecture — Phase 2 Fields contract and host

## Scope

Extract the Fields screen behind a neutral state/action contract and a host
boundary without changing behavior. Fields is the first feature migrated; the
current production layout becomes the reference `BASELINE` renderer.

## Change list

1. Added `ui/screens/field/contract/`:
   - `FieldsUiState` with display-ready rows, counts, filters, query, sort,
     load progress, cloud availability, send CTA, nudge, and layout flags.
   - `FieldsAction` for every layout interaction.
   - `FieldsEffect` for one-shot messages, undo, navigation, and logout.
2. Added `ui/screens/field/presentation/`:
   - `FieldsPresenter` combines Field/Cloud/Settings flows plus a
     non-flow cached-user probe, owns transient state, maps actions, and
     translates `FieldEvent`s into effects/dialog transitions.
   - `FieldsStateSource`, `FieldsCommandSink`, and `FieldsHostGateway` isolate
     ViewModels and Android capabilities for JVM testing.
   - `FieldsHostUiState` keeps dialog snapshots, stats, cloud inbox, and
     password dialogs on the host side.
   - `FieldUiFormatting` centralizes typed-value labels/items and tag UI
     projection.
3. Added `FieldsHost` and reduced `FieldScreen` to a navigation entry point.
   The host resolves the five Hilt ViewModels, collects settings/users, owns
   snackbar/undo, lifecycle, clipboard, biometrics, navigation, and renders all
   existing dialogs and the shared `FieldUiManagement` editor.
4. Added `variants/baseline/BaselineFieldsScreen`, a behavior-preserving port of
   the current layout that consumes only `FieldsUiState` + `FieldsAction`.
5. Added 24 JVM tests:
   - `FieldsPresenterStateTest` (6): rows/selection/sensitive masks, skeleton vs
     partial banner, filter reset, CTA refresh, stats, detail/editor projection.
   - `FieldsPresenterActionTest` (16): query/filter/sort, selection, biometric
     gate, clipboard, add/update/edit, delete undo, cloud inbox gates, password
     change, navigation, screen-stop cleanup.
   - `FieldUiFormattingTest` (2): typed labels and tag round-trip.
6. Added `ui/screens/field/README.md` and updated the codebase navigation row.

## Plan source

[[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 2 — Fields contract and presenter]]
Raw order:
[[docs/backlog/orders_draft/2026-12-08/raw-order-ui-variant-phase-2.md]].

## Viability and complexity

| Change | Viability | Complexity | Notes |
|---|---|---|---|
| Contract types | High | Low | New files; no runtime behavior. |
| Presenter projection | High | High | 10+ flows, event ordering, transient state, undo, non-flow cache probe. |
| Host extraction | High | Medium-high | Five ViewModels, lifecycle reset, biometrics, clipboard, diagnostics. |
| Baseline layout | High | Low | Markup moved; no visual redesign. |
| JVM tests | High | Medium | Fakes replace ViewModels and Android capabilities. |

## Design decisions

- The contract is pure Kotlin. Rows carry `tagName` + `colorArgb`; variants do
  not receive domain objects. The baseline maps the tag projection back to the
  existing `Tag` for `FieldCard`; replacing that with a neutral tag primitive is
  part of the design-system extraction, not this phase.
- Dialog state stays in `FieldsHostUiState` with immutable domain snapshots, so
  values do not change under an open dialog. This preserves current detail,
  copy, update, and tag-editor behavior.
- The presenter owns transient state (query, filter, sort menu, detail/editor
  targets, undo snapshot, last submitted flow) and exposes host-only state
  separately. Variants never see it.
- Android capabilities are behind `FieldsHostGateway`; this is what makes the
  presenter testable without Robolectric or Hilt.
- Snackbar messages replace each other through a cancellable host job, while
  the undo snackbar runs independently and dismisses the current snackbar, as
  before. Delete ordering remains snapshot → suppression → delete → clear
  selection → undo.
- The cached-user probe is refreshed on `ON_START` instead of being read from a
  non-flow cache during composition.
- When a tag filter disappears, the transient filter resets to `All`, matching
  the previous `LaunchedEffect(searchFilters)` behavior.
- Ledger/Canvas/Console currently resolve to the baseline layout so the debug
  lab never renders a blank screen; their layouts remain the next phase.

## Validation plan

- `:app:assembleDebug` (Hilt/kapt aggregation).
- `:app:testDebugUnitTest` (new presenter tests plus existing suites and the
  architecture guardrail).
- Manual device checks: add, add-copy, update, recover previous value, selection
  delete + undo, detail delete + undo, MCP toggle, tag edit, search/filter/sort,
  cloud inbox Wi-Fi/biometric gates, password change, screen rotation/back
  reset, and debug lab switching (falls back to baseline for now).

## Validation results

- `:app:assembleDebug :app:testDebugUnitTest` — **BUILD SUCCESSFUL** (54s warm).
- Full JVM suite: **270 tests, 0 failures, 0 errors** (69 suites).
- New suites: `FieldsPresenterActionTest` 16/16, `FieldsPresenterStateTest` 6/6,
  `FieldUiFormattingTest` 2/2.
- Existing variant guardrails remain green: `UiVariantArchitectureTest` 5/5
  (now also scanning `ui/screens/field/variants/baseline`), `UiVariantTest` 5/5,
  `UiVariantPolicyTest` 3/3.
- Device manual checks have not been run in this session.

## Result summary

Phase 2 is implemented: Fields business state is untouched, the presenter and
host boundaries exist, the baseline layout consumes only the neutral contract,
and 24 JVM tests cover projection and routing risks. No visual redesign is
intended in this phase.

Residual items:

- The device flow checklist above has not been executed in this session.
- `core/designsystem` and a neutral tag chip do not exist yet; baseline keeps
  the single `Tag` value-object import noted above.
- Contacts and Requests still use their original screens; they follow the same
  contract/presenter/host pattern next.
- Ledger/Canvas/Console Fields layouts are not implemented yet.
