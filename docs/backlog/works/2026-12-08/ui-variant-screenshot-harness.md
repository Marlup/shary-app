# UI variant architecture — Fields JVM screenshot and semantics harness

- Date: 2026-12-08
- Worktree: `screenshot-harness` (branch detached from `8d6f026`)
- Status: implemented; screenshot + semantics suites green

## Scope

Render the four Fields variants (Baseline, Ledger, Canvas, Console) on the JVM
without a device or emulator, write PNGs for manual comparison, and lock the
shared `FieldsAction` contract with semantics tests. Test infrastructure only:
no production source, contract, host, ViewModel, or layout file was edited.

## Change list

1. Test-only dependencies and configuration:
   - `gradle/libs.versions.toml`: `robolectric = "4.18.1"` plus a version-catalog
     entry.
   - `app/build.gradle.kts`: `testImplementation` for Compose BOM, Compose UI
     test JUnit4, `androidx.test:core`, and Robolectric;
     `unitTests.isIncludeAndroidResources = true`; test worker capped at
     1536 MB; `robolectric.logging=stdout`.
   - A `org.gradle.workers.max=2` workaround was evaluated for contended
     machines but intentionally not merged; the main tree builds within its
     memory budget.
2. `FieldsFixtures.kt`: deterministic fixture provider with populated, empty,
   loading, searching, filtered, one-selected, and two-field-nudge states, plus
   an age-bearing variant used only outside the screenshot matrix.
3. `FieldsVariantHarness.kt`: variant enum, themed host wrapper with a stable
   root test tag, PNG capture into
   `app/build/reports/screenshots/fields/<variant>/<state>.png`, blank-capture
   guard, and paused-clock helpers for the infinite shimmer.
4. `FieldsVariantScreenshotTest.kt`: four tests (one per variant), each walking
   the seven-state matrix and asserting all PNGs were written.
5. `FieldsVariantControls.kt` + `FieldsVariantSemanticsTest.kt`: 24 tests (6
   actions × 4 variants) proving equivalent controls dispatch the same actions.
6. `docs/testing/ui-variant-screenshots.md`: stack decision, commands, matrix,
   selector gaps, rendering limitations, and extension guide.
7. `docs/testing/TEST_PLAN.md` and `docs/ai/CODEBASE_NAVIGATION.md`: pointers to
   the harness doc.
8. Committed the generated 28 PNG comparison set under
   `docs/design/screenshots/2026-12-08/fields/` with a README describing the
   Robolectric/font-fallback caveats and regeneration command.

## Plan source

[[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Testing strategy]]
plus Phase 4 deliverables (“Screenshot tests for list, empty, search, selection,
add, and detail” and the shared semantics contract).

## Viability / complexity

| Change | Complexity | Risk |
|---|---|---|
| Robolectric + Compose UI test stack | Medium | Dependency/AGP compatibility, Google Font fallback |
| Fixture provider | Low | Wall-clock age labels break pixel determinism |
| Screenshot matrix | Medium | Infinite shimmer stalls idling; blank captures |
| Semantics matrix | Medium | No stable test tags; text selectors couple to copy |

## Design decisions

- **Manual PNG capture over Roborazzi.** No extra Gradle plugin against AGP
  9.2.1; `captureToImage()` on a tagged root already renders the real hierarchy.
  Paparazzi was rejected: no confirmed AGP 9/Kotlin 2.4/Compose 2026.12 support.
- **Plain `Application` under Robolectric.** The production `App` initializes
  Firebase/Hilt and fails without real config; rendering does not need it.
- **Fixture drives both suites.** One state list feeds screenshots and action
  tests so they cannot drift.
- **Determinism over pretty age chips.** Matrix rows use
  `dateAddedEpochMs = 0` because `relativeAgeLabel` reads the wall clock.
- **No production test tags.** Selectors use existing text/content descriptions;
  gaps are documented in `FieldsVariantControls` and the testing doc.
- **Filter-only chip value.** `Unsorted` appears only in the filter row, so one
  text matcher clicks the chip in all four variants.
- **Presenter-like sort wiring in tests.** Baseline sort is state-driven
  (`SortMenuToggled`), so the test feeds the expanded flag back just as the
  presenter does; the other variants keep it local and must not dispatch it.

## Implementation plan (as executed)

1. Add catalog/test dependencies and unit-test resource merging; keep existing
   tests untouched.
2. Add fixture provider and capture harness.
3. Add screenshot matrix tests; validate Robolectric native capture early.
4. Add semantics selectors and the 24-test matrix.
5. Document commands, limits, and extension steps; record backlog entries.

## Validation plan

- `:app:assembleDebug` and `:app:testDebugUnitTest` with the mandated flags.
- Screenshot suite produces 28 PNGs (4 variants × 7 states), each checked for
  non-blank pixel variance and file size.
- Semantics suite asserts exact action lists per control.
- Existing JVM suite remains green.

## Result summary

- Full JVM gate after reconciliation with Contacts/Requests variants:
  `:app:assembleDebug` + `:app:testDebugUnitTest` → **BUILD SUCCESSFUL**,
  80 suites, **385 tests, 0 failures, 0 errors, 0 skipped**. APK produced at
  `app/build/outputs/apk/debug/app-debug.apk`.
- `FieldsVariantScreenshotTest`: 4 tests, 0 failures; 28 PNGs at 822 × 1782 px
  under `app/build/reports/screenshots/fields/`, also committed under
  `docs/design/screenshots/2026-12-08/fields/`.
- `FieldsVariantSemanticsTest`: 24 tests, 0 failures, 0 skipped.
- Rendering: real Compose hierarchy including Scaffold, LazyColumn, dropdowns,
  and selection docks; Google Fonts fall back to the platform sans-serif.
- Environment note: sibling worktrees built concurrently on the same machine and
  repeatedly exhausted native memory (`Chunk::new` / metaspace mmap failures).
  The green gate ran once those builds finished; isolated daemon registries plus
  `-XX:+UseSerialGC -Xmx2048m` were used as a fallback during contention. See
  the harness doc's environment note.
