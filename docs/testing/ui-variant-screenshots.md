# UI variant JVM screenshots and semantics

Test-only harness that renders the four layout variants of Fields, Contacts, and
Requests on the JVM, writes PNGs for visual review, and locks the shared action
contracts with semantics tests.

- Scope: `ui/screens/{field,user,request}/variants/{baseline,ledger,canvas,console}`
- Test sources only; no production dependency, Gradle plugin, or layout change.
- Shared capture plumbing:
  `app/src/test/java/com/shary/app/ui/screens/variants/harness/VariantCapture.kt`
- Fields:
  - `app/src/test/java/com/shary/app/ui/screens/field/variants/harness/FieldsFixtures.kt`
  - `app/src/test/java/com/shary/app/ui/screens/field/variants/FieldsVariantScreenshotTest.kt`
  - `app/src/test/java/com/shary/app/ui/screens/field/variants/FieldsVariantSemanticsTest.kt`
- Contacts:
  - `app/src/test/java/com/shary/app/ui/screens/user/variants/harness/ContactsFixtures.kt`
  - `app/src/test/java/com/shary/app/ui/screens/user/variants/harness/ContactsVariantHarness.kt`
  - `app/src/test/java/com/shary/app/ui/screens/user/variants/harness/ContactsVariantControls.kt`
  - `app/src/test/java/com/shary/app/ui/screens/user/variants/ContactsVariantScreenshotTest.kt`
  - `app/src/test/java/com/shary/app/ui/screens/user/variants/ContactsVariantSemanticsTest.kt`
- Requests:
  - `app/src/test/java/com/shary/app/ui/screens/request/variants/harness/RequestsFixtures.kt`
  - `app/src/test/java/com/shary/app/ui/screens/request/variants/harness/RequestsVariantHarness.kt`
  - `app/src/test/java/com/shary/app/ui/screens/request/variants/harness/RequestsVariantControls.kt`
  - `app/src/test/java/com/shary/app/ui/screens/request/variants/RequestsVariantScreenshotTest.kt`
  - `app/src/test/java/com/shary/app/ui/screens/request/variants/RequestsVariantSemanticsTest.kt`

## Stack decision

| Option | Verdict |
|---|---|
| Robolectric 4.18.1 + Compose UI test 1.13.1, manual PNG capture | **Chosen** |
| Roborazzi | Not needed: it adds a Gradle plugin for a build already pinned to AGP 9.2.1, and its value (golden diffing) is not required to compare variants by hand. |
| Paparazzi | Rejected: no confirmed support for AGP 9.2.1 / Kotlin 2.4.21 / Compose BOM 2026.12, and it cannot run the same Compose semantics assertions. |

Why the chosen stack works here:

- `androidx.compose.ui:ui-test-junit4` already matches Compose `1.13.1` from the
  BOM; only a `testImplementation` plus Robolectric is added.
- Robolectric native graphics (`@GraphicsMode(NATIVE)`, API 35) rasterizes the
  real Compose hierarchy, so `captureToImage()` returns real pixels rather than
  a blank surface.
- The same rule instance provides `onNodeWithText`,
  `onNodeWithContentDescription`, and `performClick`, so one fixture set drives
  both screenshots and semantics.
- Captures write PNGs directly; no golden images are checked in, so the harness
  cannot rot into a hundreds-of-binaries commit.

### Shared capture core

`VariantCapture.kt` owns the output-path resolution, the PNG writer, the
blank-capture guard, and the clock helpers so the three harnesses cannot drift:

- `variantScreenshotRoot(section)` resolves
  `<module>/build/reports/screenshots/<section>`.
- `captureVariantFrame(...)` captures the tagged harness root, asserts the
  bitmap is non-empty, asserts the sampled frame has at least five distinct
  colours (the Fields blank-capture guard), encodes the PNG, and rejects files
  smaller than 1 KB.
- `pauseVariantClock()` / `advanceVariantFrames()` / `applyVariantState(...)`
  keep matrix walks deterministic.
- `applyVariantState(...)` calls `waitForIdle()` after each state write. This is
  required: without it, Compose under Robolectric consumed only every other
  snapshot change on a paused clock and the capture silently repeated the
  previous fixture. The fix applied to Fields too (its old matrix produced
  duplicate PNGs for alternating states).

## Commands

From the repository root (`shary-app`):

```bat
:: everything (same gate as the plan)
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process

:: Fields screenshots / semantics
.\gradlew.bat :app:testDebugUnitTest --tests "*FieldsVariantScreenshotTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process
.\gradlew.bat :app:testDebugUnitTest --tests "*FieldsVariantSemanticsTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process

:: Contacts screenshots / semantics
.\gradlew.bat :app:testDebugUnitTest --tests "*ContactsVariantScreenshotTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process
.\gradlew.bat :app:testDebugUnitTest --tests "*ContactsVariantSemanticsTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process

:: Requests screenshots / semantics
.\gradlew.bat :app:testDebugUnitTest --tests "*RequestsVariantScreenshotTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process
.\gradlew.bat :app:testDebugUnitTest --tests "*RequestsVariantSemanticsTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process
```

Output:

```text
app/build/reports/screenshots/
  fields/
    baseline/{populated,empty,loading,searching,filtered,one-selected,two-fields-nudge}.png
    ledger/...
    canvas/...
    console/...
  contacts/
    baseline/{populated,empty,loading,searching,filtered,single-selected,multi-selected}.png
    ledger/...
    canvas/...
    console/...
  requests/
    baseline/{received-populated,sent-populated,empty-received,empty-sent,searching,active-received,sent-draft}.png
    ledger/...
    canvas/...
    console/...
```

`app/build` is git-ignored. Regenerate on demand; do not commit PNGs.

The device profile used by the tests is `w411dp-h891dp-xhdpi` (822 x 1782 px),
native graphics, API 35, plain `android.app.Application` so Firebase/Hilt from
`com.shary.app.application.App` do not start during rendering.

## Fields matrix

Seven deterministic states per variant (28 images):

| State | What it proves |
|---|---|
| `populated` | Five rows: sensitive (masked), typed, aliased, and plain values |
| `empty` | Empty state and its primary action |
| `loading` | Skeleton before the first decrypted batch |
| `searching` | Active query with two matches |
| `filtered` | Active tag filter (`Personal`) |
| `one-selected` | Selection command dock with send CTA |
| `two-fields-nudge` | Two stored fields plus the build-the-vault nudge |

## Contacts matrix

Seven deterministic states per variant (28 images). Selections live in
dedicated fixtures so `populated` stays dock-free and shows the Add contact
shelf.

| State | What it proves |
|---|---|
| `populated` | Six contacts across four tags, nothing selected |
| `empty` | Empty directory and its Add-your-first-contact action |
| `loading` | Skeleton before the first contact batch resolves |
| `searching` | Active query with two matching contacts |
| `filtered` | Active `Work` tag filter with two matching contacts |
| `single-selected` | One contact selected; Edit/Duplicate-capable CTA destination (`REQUEST_REVIEW`) |
| `multi-selected` | Two contacts selected; dock without single-selection secondary actions |

## Requests matrix

Seven deterministic states per variant (28 images). Received and Sent are
rendered separately because their dock/shelf/selection semantics differ.

| State | What it proves |
|---|---|
| `received-populated` | Three received requests with `RECEIVED` and `PENDING` tones |
| `sent-populated` | Three sent requests with `SENT`, `PARTIAL`, and `FAILED` tones |
| `empty-received` | Empty received copy and an unavailable cloud inbox |
| `empty-sent` | Empty sent copy with the Add-requested-key shelf |
| `searching` | Active query with one matching received request |
| `active-received` | Active received row highlighted with the match-fields dock |
| `sent-draft` | Outgoing draft dock with Add-requested-key and delete actions |

Requests timestamps are literal state strings (`2h ago`, `1d ago`, ...); the
variants never format a clock value, so these rows are deterministic without an
epoch constant.

## Semantics coverage

Tests assert the exact action list produced by one click, per variant.

### Fields

| Action | Baseline | Ledger | Canvas | Console |
|---|---|---|---|---|
| Add field | text `Add field` | text `Add field` | text `Add field` | text `Add field` |
| Cloud inbox | content description from state | text `Cloud` | content description from state | content description from state |
| Tag filter | chip `Unsorted` | `UNSORTED` chip | `Unsorted` chip | `UNSORTED` chip |
| Selection toggle | `Role.Checkbox` toggleable | `Role.Checkbox` toggleable | `Role.Checkbox` toggleable | `Role.Checkbox` toggleable |
| Clear selection | content description `Deselect all` | content description `Clear selection` | text `1 selected` | text `1 SEL` |
| Sort option | trigger `Key`, option `Updated ↓` | trigger `KEY`, same option | trigger `Key`, same option | trigger `KEY`, same option |

Baseline opens its sort menu through `FieldsAction.SortMenuToggled`; the test
feeds the expanded flag back into state exactly like the presenter. Ledger,
Canvas, and Console keep menu visibility in local layout state and must not
dispatch `SortMenuToggled`.

### Contacts

| Action | Baseline | Ledger | Canvas | Console |
|---|---|---|---|---|
| Add contact | text `Add contact` | text `Add contact` | text `Add contact` | text `ADD CONTACT` (matched case-insensitively) |
| Tag filter | chip `Archive` | `ARCHIVE` chip | `Archive` chip | `ARCHIVE` chip |
| Selection toggle | `Role.Checkbox` toggleable | `Role.Checkbox` toggleable | `Role.Checkbox` toggleable | `Role.Checkbox` toggleable |
| Clear selection | content description `Deselect all` | content description `Clear selection` | text `1 selected` | text `1 SEL` |
| Send primary | text `Review & send` | text `Review & send` | text `Review & send` | text `Review & send` |

`Archive` is a filter-only value that never appears as a row tag, and it is
placed second in the filter list because every variant renders chips in a
`LazyRow`: a last-position chip is never composed off-screen.

Rows in the `single-selected` fixture carry `REQUEST_REVIEW`, which is what
enables Baseline's Edit/Duplicate secondary dock actions.

### Requests

| Action | Baseline | Ledger | Canvas | Console |
|---|---|---|---|---|
| Mode switch | text `Sent` | text `SENT` | text `Sent` | text `SENT` (semantics click; see gap 1) |
| Row selection | `Role.Checkbox` toggleable | `Role.Checkbox` toggleable | `Role.Checkbox` toggleable | `Role.Checkbox` toggleable |
| Dock primary | content description from dock | content description from dock | content description from dock | content description from dock |
| Shelf primary | content description from shelf | content description from shelf | content description from shelf | content description from shelf |
| Cloud inbox | content description from cloud | content description from cloud | `Cloud inbox. <description>` | `Cloud inbox. <description>` |

## Known selector and layout gaps (documented, not patched)

### Fields

1. Ledger's cloud control has no content description; tests use its visible
   `Cloud` label. Adding one would be a production change and is deferred.
2. Clear-selection is not uniform: two variants expose icon content
   descriptions, two expose a count label (`1 selected`, `1 SEL`). The count
   assertions assume the one-selected fixture.
3. Row selection has no test tag or content description. The harness uses the
   `Role.Checkbox` + toggleable semantics instead.
4. Row tap (`CardTapped`) and long-press copy (`CopyRequested`) are wired through
   `pointerInput { detectTapGestures }` with no `onClick` semantics. Compose
   semantics tests cannot reach them without changing production layouts, so
   they remain covered only by presenter tests and manual device checks.
5. Sort options are matched by their label plus arrow (`Updated ↓`). Renaming a
   sort label or its direction glyph breaks the selector; that is intentional
   coupling to user-visible copy.

### Contacts

1. Clear-selection is not uniform: Baseline and Ledger expose icon content
   descriptions, Canvas and Console expose a selected-count label. The count
   assertions assume the `single-selected` fixture.
2. Row selection has no test tag; the harness relies on the shared
   `Role.Checkbox` toggleable semantics.
3. Row tap (`CardTapped`) and long-press copy (`CopyRequested`) use
   `pointerInput { detectTapGestures }` in all four variants, so tap and copy
   stay covered by presenter tests and manual device checks.
4. Edit/Duplicate are icon content descriptions in Baseline and visible text
   (`EDIT`, `Edit`, `DUPLICATE`, `Duplicate`) elsewhere. The harness covers the
   primary send action only; secondary-action parity remains a manual check.

### Requests

1. **Console mode row is broken for touch.** Both tabs share one `Row`, and the
   first tab's underline uses `fillMaxWidth()` without `width(IntrinsicSize.Min)`
   (Ledger does the opposite), so the `SENT` tab collapses to a
   one-character-wide strip and reports zero hit bounds under Robolectric. The
   variant still dispatches `ModeSelected(SENT)` correctly, so
   `RequestsVariantControls.selectModeTab` invokes the tab's semantics `OnClick`
   action for Console instead of injecting a touch. A real user cannot tap that
   tab; fixing it is a production layout change and is deferred.
2. Ledger and Console use uppercase mode labels (`RECEIVED (3)`, `SENT`), so
   mode selectors match case-insensitively.
3. Cloud inbox exposes the raw description in Baseline/Ledger and a
   `Cloud inbox. <description>` prefix in Canvas/Console.
4. Row tap (`CardTapped`) and the row-level `Match` actions are clickable text or
   plain clickable columns without a cross-variant selector, so they stay
   covered by presenter tests and manual device checks.
5. Received rows only expose a selection toggle; Sent rows show a chevron
   instead (Baseline renders its ring in both modes). Row-selection assertions
   therefore use a received fixture.

## Rendering limitations

- **Fonts:** `OutfitFamily`, `GupterFamily`, and `JetBrainsMonoFamily` come from
  Google Fonts through `GoogleFont.Provider`. Robolectric has no Play Services
  font provider, so Compose falls back to the platform default sans-serif.
  Text widths, line breaks, and monospace alignment therefore differ from a
  device. Screenshots are for layout/colour comparison, not pixel-exact
  goldens. This shows up in the Contacts and Requests matrices as narrow
  chips/pills and truncated labels.
- **Insets:** status bar and navigation bar insets resolve to zero under
  Robolectric. `statusBarsPadding()` / `navigationBarsPadding()` add less space
  than on a device.
- **Graphics:** native Skia rasterization on the JVM differs slightly in
  anti-aliasing and elevation shadows from device rendering.
- **Animations:** screenshot tests pause the test clock, so the infinite
  shimmer is frozen on its first frame and finite transitions do not run.
  Menus/dialogs are closed in every matrix.
- **Time-dependent copy:** Fields' `relativeAgeLabel` reads
  `System.currentTimeMillis()`, so matrix rows use `dateAddedEpochMs = 0` and
  the age chip stays blank. Contacts has no clock-derived copy. Requests
  timestamps are plain state strings supplied by the fixture.
- **State swaps:** `applyVariantState` waits for idleness before each capture.
  Do not replace it with a bare `runOnUiThread` + frame advance, or alternating
  fixtures will duplicate the previous frame.
- **No device UI:** no ripple, IME, system bars, notifications, or real
  selection/clipboard side effects.

## Adding a state or variant

Add a state:

1. Add a fixture in the screen's `*Fixtures` object with a stable `id` (the id
   becomes the PNG filename) and fixed values only.
2. Keep clock-derived values constant (Fields uses `NO_AGE_EPOCH_MS`;
   Requests supplies preformatted timestamp labels).
3. Use a filter value or label that does not collide with row text, and place
   `LazyRow` chips where they are actually composed.
4. Append it to that screen's `screenshotMatrix`.

Add a variant:

1. Add an entry to the screen's `*VariantId` enum and a branch in
   `*VariantHost`.
2. Screenshot tests pick it up from the enum automatically.
3. Add one semantics test per action and, if needed, a selector in
   `*VariantControls` with a comment describing any gap.

## Environment note

The gate was validated as **BUILD SUCCESSFUL** with
`:app:testDebugUnitTest` executing **433 tests in 84 suites (0 failures,
0 errors, 0 skipped)**. APK: `app/build/outputs/apk/debug/app-debug.apk`
(~39 MB). Screenshot output: 84 PNGs (28 Fields + 28 Contacts + 28 Requests).

Two things can make the same command fail with a JVM crash rather than a test
failure on a busy machine:

1. **Daemon registry collisions.** `--no-daemon` still starts a single-use
   Gradle daemon. Another Gradle build with different JVM args can stop it
   mid-run (`Gradle build daemon has been stopped: stop command received`).
   Run with an isolated home (`-g <dedicated-dir>`, ideally with junctions to
   the shared `caches/` and `wrapper/` directories so nothing is re-downloaded).
2. **Native/heap exhaustion during dex merge.** Parallel sibling builds have
   exhausted the machine's commit limit (`Chunk::new`, metaspace mmap, or D8
   `OutOfMemoryError`). `gradle.properties` caps workers at 2; if it recurs, run
   with `-Dorg.gradle.jvmargs="-XX:+UseSerialGC -XX:MaxMetaspaceSize=640m
   -Xms256m -Xmx2048m -Dfile.encoding=UTF-8" --max-workers=1` and wait for other
   builds to finish.

Neither condition affects the test code or its results.
