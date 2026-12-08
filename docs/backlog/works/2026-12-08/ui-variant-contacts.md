# UI variant architecture — Contacts extraction

## Scope

Extract the Contacts screen (legacy `user` package and `User` type naming)
behind a neutral contract + presenter + host, preserving current behavior. The
current layout becomes the BASELINE renderer.

## Change list

1. Added `ui/screens/user/contract/`:
   - `ContactsUiState`, `ContactsAction`, `ContactsEffect`.
   - Display-ready rows/tags, sort options, send CTA, layout flags, and
     navigation targets.
2. Added `ui/screens/user/presentation/`:
   - `ContactsPresenter` combines User/Settings flows plus non-flow send probes,
     owns transient state, and routes actions.
   - `ContactsStateSource`, `ContactsCommandSink`, and `ContactsHostGateway`
     isolate ViewModels, the two selection handoffs, and Android capabilities.
   - `ContactsHostUiState` keeps detail/editor/tag/password dialog state host-side.
   - `ContactsFormatting` projects tags and rows.
3. Added `ContactsHost` and reduced `UserScreen.kt` to a thin `UsersScreen`
   entry point. The host resolves User, ContactTag, Field, Request, Settings, and
   Clipboard ViewModels.
4. Added `variants/baseline/BaselineContactsScreen`, a behavior-preserving port
   of the current layout consuming only the contract.
5. Added 29 JVM tests:
   - State projection: rows, tags, selection, single-selection flag, sort,
     loading, CTA, layout.
   - Action routing: search/filter/clear, sort, selection, detail, copy, add,
     edit/duplicate single selection, delete/undo, send flow, password change,
     navigation, stop-time persistence.
   - Formatting: tag projection (including `Unknown` -> null) and row mapping.
6. Added a Contacts boundary README and updated the codebase navigation row.

## Plan source

[[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 5 — Contacts and Requests]]
Raw order:
[[docs/backlog/orders_draft/2026-12-08/raw-order-ui-variant-phase-2.md]].

## Design decisions

- The presenter keeps `cacheUsers` and `persistSelectedUsers` as separate
  commands because the original screen used them for different handoffs.
- Tag display projects `Tag.Unknown` to `null`, matching the legacy cards that
  hid the chip for the no-group sentinel.
- Detail state is an email key resolved against the current user list, matching
  the original `remember(userList, detailUserEmail)` behavior.
- The send CTA uses non-flow cache probes refreshed at presenter init,
  `ON_START`, and send time. This mirrors the original live probes closely while
  keeping the projection testable.
- The baseline dock now shows Edit/Duplicate only for exactly one selected
  contact and only when the destination is not Fields. The original passed
  actions that became no-ops with multi-selection; this is the intended
  single-selection behavior.
- All variants currently render BASELINE; Ledger/Canvas/Console Contacts
  layouts remain future work.

## Validation

- `:app:compileDebugKotlin` — **BUILD SUCCESSFUL**.
- Contacts presentation tests — **29 tests, 0 failures**.
- `UiVariantArchitectureTest` — 5/5 in the isolated worktree; the main tree
  guardrail is re-run with the full suite before commit.

## Result summary

Contacts now has the same contract/presenter/host boundary as Fields. Business
state and the existing dialogs/editor are untouched, and the baseline layout
consumes only display-ready state.

Residual items:

- No device/emulator is attached; manual checks remain for single-selection
  Edit/Duplicate visibility, empty-state clear filters, long-press copy,
  detail-delete selection clearing, and request-review navigation.
- Send probes can lag if caches change while Contacts stays resumed; they
  refresh on start and send.
- Rapid snackbar messages replace the visible message rather than queueing.
