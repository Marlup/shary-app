# UI variant architecture — Requests variant layouts

## Scope

Implement Ledger, Canvas, and Console Requests layouts behind the existing
`RequestsUiState` + `RequestsAction` contract and wire them in `RequestsHost`.
No business logic, presenter, or dialog changes.

## Change list

1. Added `variants/RequestsVariantSupport.kt`:
   - `RequestsStatusTone` → `SharyStatusTone` mapping.
   - mode/section labels, field-count copy, received-count label, sender initials.
2. Added `variants/ledger/LedgerRequestsScreen.kt`:
   - paper register, hairline rules, mono sender/key rows, status rail,
     underlined received/sent tabs, green accent.
3. Added `variants/canvas/CanvasRequestsScreen.kt`:
   - ivory surface, serif sender names, soft cards, status pills, sender
     monograms, terracotta/teal accents.
4. Added `variants/console/ConsoleRequestsScreen.kt`:
   - dark panels, mono command/search header, received/sent tabs, shared status
     badges, lime actions.
5. Updated `RequestsHost` variant routing only; BASELINE call is unchanged.

## Plan source

[[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 5 — Contacts and Requests]]
Extraction:
[[docs/backlog/works/2026-12-08/ui-variant-requests.md]].

## Design decisions

- All three layouts consume only the contract; mode-dependent selection is
  expressed through `row.isActive` and the dock, never a field-style key set.
- Status text/tone come from the contract; `SharyStatusBadge` is the single
  status vocabulary. Console keeps the shared pastel badge on dark panels for
  consistency rather than inventing a second status palette.
- The contract has no sent-request total or request title, so layouts use the
  sender as the primary line, requested keys as the secondary line, and show
  received/in-view counts instead of inventing data.
- Cloud inbox remains visible even when unavailable; the disabled click still
  dispatches `CloudInboxClicked` so the presenter can show the specific reason.
- Mode and selection are not colour-only: tabs use underline + semantics,
  selection uses check icons plus `Role.Checkbox`.
- Add/detail/match/inbox/password dialogs stay host-side.

## Validation

- `:app:assembleDebug :app:testDebugUnitTest` — **BUILD SUCCESSFUL** (1m 44s).
- Full JVM suite: **351 tests, 0 failures**.
- `UiVariantArchitectureTest` green: no ViewModel/infrastructure/domain/Hilt
  imports in variant sources.

## Result summary

Requests now has all four renderers behind one contract: BASELINE plus Ledger,
Canvas, and Console. The debug lab switches the full Requests screen live.

Residual items:

- No device/emulator: insets, font scale, IME, RTL, and real contrast remain
  unverified.
- Long sender names/keys rely on ellipsis; Contract has no title/sent total.
- The screenshot harness currently covers Fields only; Requests screenshots
  need the same fixture matrix in a later pass.
- Icon-only cloud controls rely on content descriptions; a device/TalkBack pass
  is still needed.
