# UI variant architecture — Requests extraction

## Scope

Extract the Requests screen behind a neutral contract + presenter + host,
preserving mode-dependent selection, the inbox decision protocol, and the
response-review flow. The current layout becomes the BASELINE renderer.

## Change list

1. Added `ui/screens/request/contract/`:
   - `RequestsUiState`, `RequestsAction`, `RequestsEffect`.
   - Mode (`RECEIVED`/`SENT`), display-ready rows with status tone, active-row
     flag, dock/shelf state, cloud availability, empty copy, layout flags.
2. Added `ui/screens/request/presentation/`:
   - `RequestsPresenter` combines Request/Field/Cloud/Settings flows and the
     request-inbox decision state, owns transient dialogs/undo, and routes
     actions.
   - `RequestsStateSource`, `RequestsCommandSink`, and `RequestsHostGateway`
     isolate ViewModels and Android capabilities.
   - `RequestsHostUiState` keeps detail, add-request, match, inbox, and
     change-password state host-side.
   - `RequestsFormatting` centralizes timestamp and status projections.
3. Added `RequestsHost`; `RequestScreen.kt` is now a thin navigation entry with
   the same `RequestsScreen(navController, onLogout)` signature.
4. Added `variants/baseline/BaselineRequestsScreen`, a behavior-preserving port
   of the current layout consuming only the contract.
5. Added 34 JVM presenter tests (state 9, actions 25). Existing request tests
   (`RequestFilteringTest`, `RequestDetailFormattingTest`) remain green.
6. Added the Requests boundary README and updated the codebase navigation row.

## Plan source

[[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 5 — Contacts and Requests]]
Raw order:
[[docs/backlog/orders_draft/2026-12-08/raw-order-ui-variant-phase-2.md]].

## Design decisions

- Selection is modelled as mode-dependent state, not a key set:
  `RequestRowUi.isActive` carries the active received request, while the dock
  reflects outgoing draft fields in sent mode.
- Search clears the active received request and closes detail, matching the
  legacy query handler.
- The inbox keeps the decision receipt protocol: accept/reject goes through the
  existing ViewModel, and the dialog closes only after the receipt is consumed
  with no pending items.
- `prepareResponse` stays suspend/nullable and runs in the presenter's scope.
  A null result shows the existing message; success closes the match dialog and
  emits a route effect with the persisted response request id.
- Cloud readiness/owner/Wi-Fi/biometric gates keep their original order and
  strings.
- Auto-open inbox remains host-side with `rememberSaveable` reset on `ON_STOP`.
- All variants currently render BASELINE; Ledger/Canvas/Console Requests
  layouts remain future work.

## Validation

- `:app:compileDebugKotlin` — **BUILD SUCCESSFUL** in the main tree.
- Requests presentation tests — **34 tests, 0 failures** (25 action, 9 state).
- Full `:app:assembleDebug :app:testDebugUnitTest` — **BUILD SUCCESSFUL**;
  **335 tests, 0 failures, 0 errors**; `UiVariantArchitectureTest` 5/5.

## Result summary

Requests now follows the same contract/presenter/host boundary as Fields and
Contacts. No reducer, ViewModel, DI, or shared-component behavior changed.

Residual items:

- No device/emulator is attached; manual checks remain for inbox receipt
  auto-close with multiple pending items, biometric/Wi-Fi gates, back
  navigation during `prepareResponse`, sent-mode delete undo, and a detail
  dialog reflecting a request marked responded mid-flow.
- Presenter transient dialog state resets on configuration change, so an open
  detail dialog closes after rotation. The legacy Requests screen saved the
  detail id with `rememberSaveable`; preserving that is a later state-restoration
  improvement.
- Snackbar messages replace the visible message rather than queueing.
- Change-password now uses `LocalContext.current` instead of
  `navController.context`; both resolve to the hosting activity here.
