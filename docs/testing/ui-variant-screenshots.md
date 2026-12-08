# Fields variant JVM screenshots and semantics

Test-only harness that renders the four Fields variants on the JVM, writes PNGs
for visual review, and locks the shared action contract with semantics tests.

- Scope: `ui/screens/field/variants/{baseline,ledger,canvas,console}`
- Test sources only; no production dependency, Gradle plugin, or layout change.
- Fixtures: `app/src/test/java/com/shary/app/ui/screens/field/variants/harness/FieldsFixtures.kt`
- Screenshots: `app/src/test/java/com/shary/app/ui/screens/field/variants/FieldsVariantScreenshotTest.kt`
- Semantics: `app/src/test/java/com/shary/app/ui/screens/field/variants/FieldsVariantSemanticsTest.kt`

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
- The same rule instance provides `onNodeWithText`, `onNodeWithContentDescription`,
  and `performClick`, so one fixture set drives both screenshots and semantics.
- Captures write PNGs directly; no golden images are checked in, so the harness
  cannot rot into a hundreds-of-binaries commit.

## Commands

From the repository root (`shary-app`):

```bat
:: everything (same gate as the plan)
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process

:: screenshots only
.\gradlew.bat :app:testDebugUnitTest --tests "*FieldsVariantScreenshotTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process

:: semantics only
.\gradlew.bat :app:testDebugUnitTest --tests "*FieldsVariantSemanticsTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process
```

Output:

```text
app/build/reports/screenshots/fields/
  baseline/{populated,empty,loading,searching,filtered,one-selected,two-fields-nudge}.png
  ledger/...
  canvas/...
  console/...
```

`app/build` is git-ignored. Regenerate on demand; do not commit PNGs.

The device profile used by the tests is `w411dp-h891dp-xhdpi` (822 x 1782 px),
native graphics, API 35, plain `android.app.Application` so Firebase/Hilt from
`com.shary.app.application.App` do not start during rendering.

## Matrix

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

## Semantics coverage

Tests assert the exact `FieldsAction` list produced by one click, per variant.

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

The filter test clicks a chip value (`Unsorted`) that intentionally never
appears as a row tag, so a single text matcher works in all four variants.

### Known selector gaps (documented, not patched)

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

## Rendering limitations

- **Fonts:** `OutfitFamily`, `GupterFamily`, and `JetBrainsMonoFamily` come from
  Google Fonts through `GoogleFont.Provider`. Robolectric has no Play Services
  font provider, so Compose falls back to the platform default sans-serif.
  Text widths, line breaks, and monospace alignment therefore differ from a
  device. Screenshots are for layout/colour comparison, not pixel-exact goldens.
- **Insets:** status bar and navigation bar insets resolve to zero under
  Robolectric. `statusBarsPadding()` / `navigationBarsPadding()` add less space
  than on a device.
- **Graphics:** native Skia rasterization on the JVM differs slightly in
  anti-aliasing and elevation shadows from device rendering.
- **Animations:** screenshot tests pause the test clock, so the infinite
  shimmer is frozen on its first frame and finite transitions do not run.
  Menus/dialogs are closed in the matrix.
- **Time-dependent copy:** `relativeAgeLabel` reads `System.currentTimeMillis()`.
  Matrix rows use `dateAddedEpochMs = 0` so the age chip is blank and pixels
  stay deterministic. `FieldsFixtures.populatedWithRelativeAges` carries a fixed
  non-zero timestamp for ad-hoc checks but is excluded from the matrix.
- **No device UI:** no ripple, IME, system bars, notifications, or real
  selection/clipboard side effects.

## Adding a state or variant

Add a state:

1. Add a `FieldsVariantStateFixture` in `FieldsFixtures` with a stable `id`
   (the id becomes the PNG filename) and fixed values only.
2. Keep timestamps at `NO_AGE_EPOCH_MS` if the state is screenshot-rendered.
3. Use a filter value or sort label that does not collide with row text.
4. Append it to `FieldsFixtures.screenshotMatrix`.

Add a variant:

1. Add an entry to `FieldsVariantId` and a branch in `FieldsVariantHost`.
2. Screenshot tests pick it up from the enum automatically.
3. Add one semantics test per action and, if needed, a selector in
   `FieldsVariantControls` with a comment describing any gap.

## Environment note

The gate was validated as **BUILD SUCCESSFUL** with
`:app:testDebugUnitTest` executing 363 tests in 77 suites (0 failures). APK:
`app/build/outputs/apk/debug/app-debug.apk` (39 MB).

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
