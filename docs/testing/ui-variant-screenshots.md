# UI variant JVM screenshots and semantics

Test-only harness that renders the four layout variants of Fields, Contacts,
Requests, Summary (field and request review), Settings, Connectors, Login, and
Logup on the JVM, writes PNGs for visual review, and locks the shared action
contracts with semantics tests. Captures use the current shared bottom-bar order
(Fields, Contacts, Requests, Connect) and the shared primary-tab overflow menu
items with leading icons.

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
blank-capture guard, and the clock helpers so the harnesses cannot drift:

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
.\gradlew.bat :app:assembleDebug :app:testLabDebugUnitTest --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process

:: Fields screenshots / semantics
.\gradlew.bat :app:testLabDebugUnitTest --tests "*FieldsVariantScreenshotTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process
.\gradlew.bat :app:testLabDebugUnitTest --tests "*FieldsVariantSemanticsTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process

:: Contacts screenshots / semantics
.\gradlew.bat :app:testLabDebugUnitTest --tests "*ContactsVariantScreenshotTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process
.\gradlew.bat :app:testLabDebugUnitTest --tests "*ContactsVariantSemanticsTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process

:: Requests screenshots / semantics
.\gradlew.bat :app:testLabDebugUnitTest --tests "*RequestsVariantScreenshotTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process
.\gradlew.bat :app:testLabDebugUnitTest --tests "*RequestsVariantSemanticsTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process
:: Summary field review screenshots / semantics
.\gradlew.bat :app:testLabDebugUnitTest --tests "*SummaryFieldVariantScreenshotTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process
.\gradlew.bat :app:testLabDebugUnitTest --tests "*SummaryFieldVariantSemanticsTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process
:: Summary request review screenshots / semantics
.\gradlew.bat :app:testLabDebugUnitTest --tests "*SummaryRequestVariantScreenshotTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process
.\gradlew.bat :app:testLabDebugUnitTest --tests "*SummaryRequestVariantSemanticsTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process
:: Settings screenshots / semantics
.\gradlew.bat :app:testLabDebugUnitTest --tests "*SettingsVariantScreenshotTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process
.\gradlew.bat :app:testLabDebugUnitTest --tests "*SettingsVariantSemanticsTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process
:: Connectors screenshots / semantics
.\gradlew.bat :app:testLabDebugUnitTest --tests "*ConnectorsVariantScreenshotTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process
.\gradlew.bat :app:testLabDebugUnitTest --tests "*ConnectorsVariantSemanticsTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process
:: Login screenshots / semantics
.\gradlew.bat :app:testLabDebugUnitTest --tests "*LoginVariantScreenshotTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process
.\gradlew.bat :app:testLabDebugUnitTest --tests "*LoginVariantSemanticsTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process
:: Logup screenshots / semantics
.\gradlew.bat :app:testLabDebugUnitTest --tests "*LogupVariantScreenshotTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process
.\gradlew.bat :app:testLabDebugUnitTest --tests "*LogupVariantSemanticsTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process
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
  summary-field/
    baseline/{cloud-ready,sensitive-locked,delivery-receipt}.png
    ledger/...
    canvas/...
    console/...
  summary-request/
    baseline/{request-ready,request-empty,request-partial}.png
    ledger/...
    canvas/...
    console/...
  settings/
    baseline/{light,dark-scheme,recovery-revealed}.png
    ledger/...
    canvas/...
    console/...
  connectors/
    baseline/{empty,grants,revoked}.png
    ledger/...
    canvas/...
    console/...
  login/
    baseline/{idle,loading,filled}.png
    ledger/...
    canvas/...
    console/...
  logup/
    baseline/{idle,loading,locked-credentials}.png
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

## Summary field matrix
Three deterministic states per variant (12 images). Field-value review and
requested-keys review share one contract and one set of layouts, so both
sections use the same harness and variant enum.
| State | What it proves |
|---|---|
| `cloud-ready` | Three field values, two recipients, cloud channel selected and enabled |
| `sensitive-locked` | Masked sensitive values, the unlock affordance, and a disabled primary action |
| `delivery-receipt` | Per-recipient cloud receipt, `Done` primary action, both channels disabled |
## Summary request matrix
Three deterministic states per variant (12 images). Requested-keys review sends
key names, not values, so the row values are aliases or `-`.
| State | What it proves |
|---|---|
| `request-ready` | Three requested keys, one recipient, cloud channel ready |
| `request-empty` | No recipient and no keys, cloud channel blocked with an explicit notice |
| `request-partial` | Partial receipt with one failed recipient and a retry action |
## Settings matrix
Three states per variant (12 images). Real presenter output drives every row, so
labels and selections match production wording exactly.
| State | What it proves |
|---|---|
| `light` | All five sections with default preferences in the production light theme |
| `dark-scheme` | Same state rendered through a dark Material colour scheme (see the gap note) |
| `recovery-revealed` | Recovery secret, copy/hide actions, and the rotate action |
## Connectors matrix
Three deterministic states per variant (12 images). Grant and audit strings come
from the production formatters with a pinned UTC zone and `Locale.US`.
| State | What it proves |
|---|---|
| `empty` | MCP disabled with no grants and an empty audit trail |
| `grants` | MCP enabled with two active grants, audit activity, and pending/renewal counts |
| `revoked` | All grants revoked with the inline result message |
## Login matrix
Three deterministic states per variant (12 images).
| State | What it proves |
|---|---|
| `idle` | Empty credentials with the ready-to-submit label |
| `loading` | In-flight sign-in with `Checking...`, disabled fields, and a disabled CTA |
| `filled` | Filled credentials with the passphrase revealed |
The contract has no error slot: authentication failures are host-chrome
snackbars, so there is no layout error frame to capture (gap 1).
## Logup matrix
Three deterministic states per variant (12 images).
| State | What it proves |
|---|---|
| `idle` | Empty form with the ready-to-submit label |
| `loading` | In-flight creation with `Creating...`, disabled email/username, editable passphrases |
| `locked-credentials` | Locked device credentials with the retry-unlock action |
Authentication errors are host-chrome snackbars, so `locked-credentials` is the
only layout-visible failure state.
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

### Summary (field and request)
| Action | Baseline | Ledger | Canvas | Console |
|---|---|---|---|---|
| Back | content description `Back` | same | same | same |
| Method selection | card title `Email`/`Cloud` + click | same, uppercase title | same | same, uppercase title |
| Disabled method | same card with `enabled=false` | same | same | same |
| Unlock sensitive | label `Unlock sensitive fields` | uppercase label | label | uppercase label |
| Primary action | state label `Send encrypted via cloud` | uppercase label | label | uppercase label |
The requested-keys projection never carries sensitive values, so that section
asserts Back, method selection, disabled method, and the primary action only.
### Settings
| Action | Baseline | Ledger | Canvas | Console |
|---|---|---|---|---|
| Back | content description `Back` | same | same | same |
| Open connectors | button `Open Connect` | uppercase label | label | uppercase label |
| Toggle | first `Role.Switch` node | same | same | same |
| Choice | chip `14d` | uppercase `14D` chip | `14d` chip | uppercase `14D` chip |
Every test renders real presenter output; the selectors therefore also lock the
presenter row ids and ordering they depend on.
### Connectors
| Action | Baseline | Ledger | Canvas | Console |
|---|---|---|---|---|
| Capability switch | content description `Enable MCP capability switch` | same | same | same |
| Revoke one grant | text `Revoke` | text `Revoke` | text `Revoke` | text `REVOKE` (case-insensitive) |
| Revoke all | text `Revoke all` | uppercase link | text `Revoke all` | uppercase action |
### Login
| Action | Baseline | Ledger | Canvas | Console |
|---|---|---|---|---|
| Submit | text `Sign in` + click | uppercase label | label | uppercase label |
| Open signup | text `Create account` | uppercase label | label | uppercase label |
| Email / password | first/second `SetText` field | same | same | same |
| Password visibility | component-local only (see gap 2) | `Show password` icon | same | same |
| Loading CTA | state label `Checking...` is disabled | same | same | same |
### Logup
| Action | Baseline | Ledger | Canvas | Console |
|---|---|---|---|---|
| Submit | text `Create Account` + click | uppercase label | label | uppercase label |
| Back to sign-in | text `Already have an account? Sign in` | uppercase label | label | uppercase label |
| Email | first `SetText` field | same | same | same |
| Retry unlock | text `Retry unlock` | uppercase label | label | uppercase label |
| Password visibility | `Show password` icon | same | same | same |
| Confirmation visibility | last `Show password` icon | same | same | same |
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

### Summary
1. No layout exposes a test tag. Method cards are matched by contract title
   plus a click action: Console repeats the selected method title in its
   non-clickable `CHANNEL` cell, so title alone is ambiguous.
2. Ledger and Console uppercase method titles, unlock labels, and the primary
   label; every label selector matches case-insensitively.
3. Requested-keys review never renders the unlock affordance, so no unlock test
   exists for that section by design.
4. Delivery and handoff tones are paired with text labels; the tests assert the
   shared actions, not colours. Colour-only regressions are a manual review
   item.
### Settings
1. Only Back exposes a content description. Every other control is matched by
   its state-derived label.
2. Switches and chips expose no id. The harness assumes the first
   `Role.Switch` is `Remember email at login` and that `14d` is unique across
   the three choice groups; reordering presenter rows or choice options moves
   those selectors.
3. Ledger and Console uppercase action and chip labels, so selectors match
   case-insensitively.
4. Preferences render below the fold inside a `verticalScroll` column, so
   selectors `performScrollTo()` before clicking.
5. **The dark frame is only a scheme mapping.** Every Settings variant hardcodes
   its page and card colours, so a dark Material scheme re-tones only
   Material-derived pieces (switches, chips, `onSurfaceVariant` text). Baseline
   changes slightly; Ledger and Canvas are pixel-identical between `light` and
   `dark-scheme`; Console changes by a few pixels. Production `SharyTheme` has
   no dark scheme yet (`AppOptionalTheme` delegates to it unchanged), so a real
   dark-mode capture needs a production theme first.
### Connectors
1. Per-grant Revoke renders as `Revoke` in Baseline/Ledger/Canvas and `REVOKE`
   in Console; the selector matches case-insensitively and needs a single-grant
   fixture so exactly one node matches.
2. `Revoke all` is title case in Baseline/Canvas and uppercase elsewhere.
3. Baseline renders no page title, status line, policy section, or grant badges,
   so parity assertions stay on the switch and the two revoke actions.
4. Grant and audit rows sit below the fold in the longer layouts, so selectors
   `performScrollTo()` before clicking.
5. The grant/audit formatters default to the device zone and locale. Fixtures
   pin `UTC` + `Locale.US`; screenshots generated in another locale would still
   be deterministic because the harness passes both explicitly.
### Login
1. `LoginUiState` has no error slot: authentication failures are host-chrome
   snackbars. The matrix therefore has no error frame; `loading` is the only
   non-idle layout state, and an error-state capture needs a contract change.
2. **Baseline password visibility is component-local.** Its password component
   owns a `remember` flag and never dispatches `TogglePasswordVisibility`. The
   harness asserts that gap explicitly (the tap must not reach the contract) and
   asserts the action for Ledger/Canvas/Console only.
3. Fields expose no tags and their labels differ (`Passphrase` vs the baseline
   component's `Password`), so fields are addressed by `hasSetTextAction()`
   order: email then password.
4. Submit and signup labels are state-derived and uppercased in Ledger/Console;
   the submit selector also requires a click action to stay unambiguous.
### Logup
1. `LogupUiState` has no error slot; authentication failures are host-chrome
   snackbars. `locked-credentials` is the only layout-visible failure state.
2. Field labels differ (`Password`/`Confirm Password` in Baseline,
   `Passphrase`/`Repeat passphrase` elsewhere), so fields are addressed by
   `hasSetTextAction()` order: email, username, password, confirmation.
3. Both passphrase fields expose the same `Show password` content description;
   the harness uses the first node for the passphrase and the last for the
   confirmation.
4. Canvas/Ledger/Console render a `Create your account` header that matches the
   submit label case-insensitively, so the submit selector requires a click
   action.
5. Passphrase fields stay enabled while the email/username/submit controls
   disable; the harness does not assert that split, so it remains a manual
   review item (matching production).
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
- **Animations:** screenshot tests pause the test clock and advance 35 frames
  (~560 ms) before each capture, so text-field labels float and skeleton
  placeholders settle while the infinite shimmer stops at a deterministic
  phase. Menus/dialogs are closed in every matrix.
- **Time-dependent copy:** Fields' `relativeAgeLabel` reads
  `System.currentTimeMillis()`, so matrix rows use `dateAddedEpochMs = 0` and
  the age chip stays blank. Contacts, Summary, Settings, Login, and Logup have
  no clock-derived copy. Requests timestamps are plain state strings supplied by
  the fixture. Connectors formats epoch seconds, so its fixtures pin `UTC` and
  `Locale.US` to stay identical on every machine.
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
`:app:testLabDebugUnitTest` executing **671 tests in 111 suites (0 failures,
0 errors, 0 skipped)**, of which **136 tests** belong to the six new harness
sections (24 screenshot matrix walks that cut 72 PNGs, plus 112 semantics
tests). This pass ran the unit-test gate only; build the APK separately with
`:app:assembleDebug` when needed. Screenshot output:
**156 PNGs** (28 Fields + 28 Contacts + 28 Requests + 12 Summary field +
12 Summary request + 12 Settings + 12 Connectors + 12 Login + 12 Logup), each
frame 822 x 1782 px and verified non-blank by the shared capture guard plus a
distinct-colour sample (every new frame carries more than 40 distinct sampled
colours).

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
