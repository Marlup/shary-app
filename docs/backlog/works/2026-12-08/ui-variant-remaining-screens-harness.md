# UI variant architecture — remaining-screens screenshot harness

## Scope

Extend the device-free JVM variant harness from Fields/Contacts/Requests to the
six remaining surfaces: Summary field review, Summary request review, Settings,
Connectors, Login, and Logup. Screenshots and semantics only; no production
behaviour change.

## Change list

1. Summary harness under `ui/screens/summary/variants/harness/`:
   - one variant enum and host shared by both review sections;
   - `SummaryFixtures` (field: cloud-ready, sensitive-locked, delivery-receipt;
     request: request-ready, request-empty, request-partial), using the
     production `reviewPrivacyCopy` so wording cannot drift;
   - `SummaryVariantControls`, plus screenshot/semantics tests for each section
     under the `summary-field` and `summary-request` folders.
2. Settings harness under `ui/screens/settings/variants/harness/`:
   - `SettingsVariantHarness` with a light/dark-surface knob, `SettingsFixtures`
     built from the real `buildSettingsUiState` presenter, and label-based
     controls;
   - screenshot test (light, dark-scheme, recovery-revealed) and Back /
     Open Connect / toggle / choice semantics tests.
3. Connectors harness under `ui/connector/variants/harness/`:
   - `ConnectorsFixtures` (empty, grants, revoked) built with the production
     grant/audit formatters pinned to `UTC` + `Locale.US`, plus a single-grant
     semantics fixture;
   - controls for the capability switch and both revoke actions, with one test
     per action per variant.
4. Login and Logup harnesses under their own `variants/harness/` packages:
   - fixtures `idle`/`loading`/`filled` and `idle`/`loading`/
     `locked-credentials`;
   - semantics for submit, navigation, field updates, password visibility, and
     the disabled loading CTA, with the baseline local-toggle gap asserted.
5. Updated `docs/testing/ui-variant-screenshots.md` with the six matrices,
   semantics tables, gap notes, and refreshed totals.
6. Copied 72 comparison PNGs into
   `docs/design/screenshots/2026-12-08/{summary-field,summary-request,settings,connectors,login,logup}/`
   and refreshed the folder README.

## Plan source

[[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Testing strategy]]
Prior harness:
[[docs/backlog/works/2026-12-08/ui-variant-contacts-requests-harness.md]].

## Design decisions

- Reused `variantScreenshotRoot`, `captureVariantFrame`, and
  `applyVariantState`; no capture logic is duplicated.
- Settings fixtures come from the real presenter instead of hand-copied rows, so
  the matrix also pins presenter ordering. The dark frame is a Material-scheme
  mapping only because the variants hardcode their surfaces and production has
  no dark theme yet; this is documented rather than faked.
- Connectors timestamps are pinned to UTC + `Locale.US` in fixtures, keeping
  the frames deterministic on any machine.
- Login/Logup have no error slot in their contracts; authentication failures
  are host snackbars. The matrices use the in-flight state (and Logup's
  locked-credentials state) instead of inventing an error frame.
- No production test tags were added. Every selector is text, content
  description, or text-field order, with each gap documented in
  `*VariantControls`.

## Validation

- `:app:testDebugUnitTest` — **BUILD SUCCESSFUL**, **665 tests in 110 suites**
  (0 failures, 0 errors, 0 skipped), of which 136 tests are new (24 screenshot
  matrix tests + 112 semantics tests).
- Screenshots: **72 new PNGs**, 12 per section, all 822 x 1782 px, all passing
  the shared non-blank guard and carrying 40+ distinct sampled colours.

## Result summary

Summary field review, Summary request review, Settings, Connectors, Login, and
Logup now have the same screenshot and semantics coverage as
Fields/Contacts/Requests.

Residual items:

- Settings `dark-scheme` is a scheme-mapping check, not a dark design: Baseline
  shifts slightly, Ledger/Canvas are pixel-identical to light, Console shifts by
  a few pixels. A real dark capture needs a production theme.
- Login/Logup error rendering needs a contract slot before it can be captured.
- Baseline Login's password visibility toggle stays component-local; the
  harness asserts that gap instead of forcing a contract action.
- Row taps, long-press copy, and dialog-driven actions remain covered by
  presenter tests and manual device checks.
