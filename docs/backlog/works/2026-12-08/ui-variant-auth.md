# UI variant architecture — Auth variants (Login + Logup)

## Scope

Add Ledger, Canvas, and Console layouts for Login and Logup while keeping every
authentication call, validation rule, error string, credential-unlock decision,
and navigation path in the existing host/ViewModel layer. Auth changes are
visuals and composition only.

## Change list

1. `LoginScreen.kt` and `LogupScreen.kt` keep their public signatures and now
   delegate to new hosts.
2. `LoginHost.kt` resolves `AuthenticationViewModel` and the auth services,
   prefills the remembered email, owns snackbars/navigation/loading, applies
   variant-aware window chrome, and projects form state into `LoginUiState`.
3. `LogupHost.kt` resolves the ViewModels and credential/crypto entry points,
   owns the locked-credentials retry, toasts, snackbars, navigation, loading,
   `ON_STOP` form reset, and window chrome.
4. Neutral `LoginUiState`/`LoginAction` and `LogupUiState`/`LogupAction`
   contracts; pure presenters plus unit-tested `AuthWindowChrome`.
5. Added `variants/{baseline,ledger,canvas,console}/…LoginScreen.kt` and
   `…LogupScreen.kt`. Baseline preserves the original hero, spacing, surfaces,
   and snackbar placement.
6. Consolidated the duplicated per-feature auth visual primitives into one
   neutral package, `ui/screens/auth/variants/<variant>/`. Login and Logup now
   share the same Ledger/Canvas/Console field, action, link, and lock components,
   so a palette change cannot drift between the two screens.
7. Added 15 tests (6 Login presenter, 5 Logup presenter, 4 window chrome).

## Plan source

[[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 6 — Summary, Settings, Connectors, Auth]]
Prior slices:
[[docs/backlog/works/2026-12-08/ui-variant-summary.md]],
[[docs/backlog/works/2026-12-08/ui-variant-settings.md]],
[[docs/backlog/works/2026-12-08/ui-variant-connectors.md]].

## Design decisions

- Host + immutable state + neutral actions, matching Settings/Contacts. No
  presenter/effect pipeline is needed: auth outcomes are already ViewModel state
  and snackbar/toast events consumed by the host.
- Variants never see ViewModels, services, or credential types; they receive
  display-ready strings and dispatch neutral actions.
- Shared auth primitives live in `ui/screens/auth/variants/`, not in a feature
  package, so both auth screens use one implementation per variant while the
  architecture guardrail still forbids ViewModel/Hilt/domain imports.
- No inline passphrase-policy hint was added; the production screen has none and
  policy messaging still arrives only from the existing submit-time path.
- Status-bar colouring keeps the existing `window.statusBarColor` path, now
  mapped per variant in one tested helper.

## Validation

- `:app:assembleDebug :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin`
  — **BUILD SUCCESSFUL**.
- Full JVM suite: **529 tests, 0 failures** (98 suites).
- Architecture guardrail passed for the new nested variant packages.

## Result summary

Login and Logup now have all four renderers behind one neutral boundary each,
with authentication, credential unlock, validation, and navigation behavior
unchanged.

Residual items:

- No device: IME behavior, keyguard/biometric retry, rotation, TalkBack order,
  snackbar placement, font scale, and live variant switching remain manual.
- Baseline password visibility stays component-local as before; research
  variants keep it in host state, so it survives rotation there. Confirm this
  difference is acceptable in the visual review.
- The deprecated `window.statusBarColor` path may be ignored on newer
  edge-to-edge Android versions; behavior matches baseline.
- Auth is not yet in the screenshot harness.
