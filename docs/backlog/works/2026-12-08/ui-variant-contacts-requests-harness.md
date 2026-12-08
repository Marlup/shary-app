# UI variant architecture — Contacts/Requests screenshot harness

## Scope

Extend the existing device-free Fields harness to Contacts and Requests, and
fix the shared capture determinism issue found while building the new matrices.

## Change list

1. Added `ui/screens/variants/harness/VariantCapture.kt` shared by all feature
   harnesses:
   - output-path resolution and PNG writing;
   - blank-capture guard;
   - clock/state-swap helpers;
   - `applyVariantState` now calls `waitForIdle()` before capture.
2. Added Contacts harness:
   - `ContactsFixtures` (populated, empty, loading, searching, filtered,
     single-selected, multi-selected);
   - `ContactsVariantHarness`, `ContactsVariantControls`;
   - screenshot test (4 variants × 7 states) and 20 semantics tests.
3. Added Requests harness:
   - `RequestsFixtures` (received, sent, empty received, empty sent, searching,
     active received, sent draft);
   - `RequestsVariantHarness`, `RequestsVariantControls`;
   - screenshot test (4 × 7) and 20 semantics tests.
4. Refactored the Fields harness to delegate to `VariantCapture` without
   changing its API.
5. Extended `docs/testing/ui-variant-screenshots.md` with all three matrices,
   commands, selector gaps, and rendering limits.
6. Fixed a real production bug found by the harness: the Console Requests
   `SENT` tab collapsed to zero touch bounds because its underline used
   `fillMaxWidth()` without an intrinsic tab width. `ConsoleModeTab` now uses
   `width(IntrinsicSize.Min)`.
7. Committed comparison captures under
   `docs/design/screenshots/2026-12-08/{contacts,requests}/`.

## Plan source

[[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Testing strategy]]
Prior harness:
[[docs/backlog/works/2026-12-08/ui-variant-screenshot-harness.md]].

## Design decisions

- Reused one capture core instead of duplicating bitmap ownership per feature.
- Fixtures are deterministic; relative-age rows stay out of the screenshot
  matrix because they read the wall clock.
- No production test tags were added; text/content-description selectors are
  documented with their gaps.
- Screenshots stay layout/colour references, not pixel goldens, because Google
  Fonts fall back under Robolectric and insets resolve to zero.

## Validation

- `:app:assembleDebug :app:testDebugUnitTest` — **BUILD SUCCESSFUL**.
- Full suite: **472 tests, 0 failures** (88 suites).
- New harness tests: Contacts 4 screenshot + 20 semantics; Requests 4 + 20.
- Screenshots: 28 per feature × 3 features = 84 PNGs.

## Result summary

Fields, Contacts, and Requests now have matching screenshot and semantics
coverage, and the Console Requests mode switch is touchable again.

Residual items:

- Google Font fallback, zero insets, frozen shimmer, and Skia differences mean
  device captures are still required for visual sign-off.
- Selector gaps: row tap/long-press are pointer gestures; Contacts clear-
  selection labels differ; Requests row tap/Match lack cross-variant selectors.
- Summary/review screens are not yet in the harness.
