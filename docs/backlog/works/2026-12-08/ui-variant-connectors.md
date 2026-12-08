# UI variant architecture — Connectors variants

## Scope

Add Ledger, Canvas, and Console Connectors layouts while preserving connector
policy, grant/session state, audit behavior, and MCP dialogs.

## Change list

1. `ConnectorsScreen.kt` is now a thin entry with the unchanged public
   signature. It keeps an `internal ConnectorsContent(...)` compatibility shim
   with the exact old signature for the existing instrumented test.
2. `ConnectorsHost.kt` resolves `ConnectorSettingsViewModel` + `FieldViewModel`,
   owns the scaffold/chrome, section nav, snackbar, password dialog, and field
   password events; binds presenters and switches variants.
3. `contract/ConnectorsUiState` + `ConnectorsAction` define neutral capability,
   grants, audit rows, policy rows, counts, and messages.
4. `presentation/` adds bindings, presenter, formatting, and
   `ConnectorsPolicyProjection`; the projection is pure and unit-tested.
5. Added `variants/{baseline,ledger,canvas,console}/…ConnectorsScreen.kt` plus
   `ConnectorsVariantSupport`.
6. Added 24 tests (state 3, presenter 7, formatting 8, policy 2, variant support
   4).

## Plan source

[[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 6 — Summary, Settings, Connectors, Auth]]
Settings:
[[docs/backlog/works/2026-12-08/ui-variant-settings.md]].

## Design decisions

- This surface needs a contract: four layouts must render identical grant
  summaries, policy claims, counts, and audit strings.
- No `ConnectorsEffect`; every outcome lands in `ConnectorsUiState` via the
  ViewModel (inline message, revoke result, capability copy). Navigation,
  password, and OAuth dialogs stay host-side.
- Grant selection preserves the legacy rule: `grant_` prefix, non-revoked,
  newest first. Audit keeps the last five events, newest first.
- Policy rows are deliberately conservative and match the enforced model:
  sensitive fields blocked unless individually shareable, writes policy-gated,
  local authentication required to approve/renew. No encryption/anonymity/
  absolute-approval claims.
- Status is always label + glyph, never colour alone; revocation remains
  available when the capability is off.

## Validation

- `:app:assembleDebug :app:testDebugUnitTest` — **BUILD SUCCESSFUL**.
- Full JVM suite: **514 tests, 0 failures** (95 suites).
- `:app:compileDebugAndroidTestKotlin` — **BUILD SUCCESSFUL**, so the
  `ConnectorsContent` shim keeps the instrumented test compiling.

## Result summary

Connectors now has all four renderers behind one contract, with MCP transport,
OAuth, pairing, policy, and `RemoteMcpDialogs` untouched.

Residual items:

- No device: OAuth approve/renew dialogs, biometric pending-operation
  approve/reject, revoke failure messaging, toggle hitting the backend,
  TalkBack order, and narrow/font-scale grant rows need manual checks.
- Connectors is not yet in the screenshot harness.
