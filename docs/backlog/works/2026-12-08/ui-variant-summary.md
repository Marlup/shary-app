# UI variant architecture — Summary/review extraction and layouts

## Scope

Make the field-value and request-key review/delivery screens variant-ready
without changing transport, privacy, or business behavior.

## Change list

1. Added `ui/screens/summary/contract/`:
   - one `SummaryUiState` for both reviews (kind, recipients, rows, sensitive
     state, methods, cloud notice, privacy, delivery receipt, email handoff,
     primary action);
   - `SummaryAction`, `SummaryEffect` (message, back, submit-primary).
2. Added `ui/screens/summary/presentation/`:
   - `SummaryBindings` with a host-only resolved-review payload/snapshot.
   - `SummaryReviewFormatting` for display rows, CTA label/enablement matrix,
     receipt/handoff tones, and privacy copy wiring.
   - `SummaryReviewResolvers` for field-response and request-draft routing.
   - `SummaryReviewPresenter` plus field/request factories; owns selected
     method, sensitive unlock, request-status retry, and emits submit/back/msg.
3. Added `SummaryFieldHost`, `SummaryRequestHost`, and `SummaryHostBindings`.
   Hosts own snackbars, lifecycle, biometrics, email chooser, transport,
   cleanup, and logging. `SummaryFieldScreen`/`SummaryRequestScreen` are thin
   navigation entries with unchanged signatures.
4. Added `variants/{baseline,ledger,canvas,console}` for the shared review
   structure, plus `SummaryVariantSupport`.
   - Baseline reproduces the current layout through the contract.
   - Ledger is the register/receipt, Canvas the warm serif record, Console the
     dark transport console.
5. Removed `SummaryDeliveryComponents.kt`; its rendering now comes from
   contract models (`SummaryDeliveryUi`/`SummaryHandoffUi`).
6. Added 39 new tests (formatting 12, presenter 17, resolvers 6, variant support
   4), plus the existing privacy/state tests.

## Plan source

[[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 6 — Summary, Settings, Connectors, Auth]]
Review state prior art:
[[docs/backlog/works/2026-12-08/ui-variant-phase-2.md]].

## Design decisions

- One contract serves both screens because recipients/rows/method/receipt/CTA
  are structurally identical; `kind` and flags drive the differences.
- The presenter keeps preconditions and CTA state; transport, sharing,
  clipboard, snackbars, biometrics, and navigation stay host-side.
- Sensitive behavior is preserved: auto-prompt when sensitive fields appear,
  relock on field-set change and `ON_STOP`, unlock button, and primary-click
  re-auth guard.
- Channel disclosures and the “cannot confirm sending or delivery” copy remain
  the existing `ReviewPrivacyCopy` strings.
- Field responses never fall back to contacts; request resolution only uses the
  matching persisted draft.
- Back/HW back dispatches `BackRequested`; the host pops the back stack.

## Validation

- `:app:assembleDebug :app:testDebugUnitTest` — **BUILD SUCCESSFUL**.
- Full JVM suite after harness reconciliation: **472 tests, 0 failures**
  (88 suites).
- Summary package: 45 tests, 39 new.

## Result summary

Field and request review now have all four renderers behind one neutral
contract, with transport and privacy behavior preserved.

Residual items:

- No Compose screenshot/device coverage for Summary yet; baseline parity is
  code-level and the three new layouts need font-scale/long-recipient review.
- Biometric prompt, share-sheet handoff, partial-receipt retry, and
  request-status retry still need emulator/manual verification.
- Ledger/Canvas/Console use their own typographic casing for CTA labels;
  wording is unchanged.
