# UI variant architecture — Release isolation design (Phase 7)

## Goal

Ship one production UI in the release binary while keeping all four variants
available for the lab. Today the release APK contains every research variant;
`UiVariantPolicy` only forces `BASELINE` at runtime.

## Options

### A. Product flavors `standard` / `lab` (recommended)

- `standard` exists in debug and release and contains only `BASELINE`.
- `lab` contains all variants and the debug switcher; `labRelease` is disabled.
- Research variants move to `src/lab/java`; `standard` gets only a small Hilt
  binding that returns the baseline renderer set.

Why: flavor source sets are mutually exclusive per build variant, so the same
`VariantRenderers` interface can have one implementation per flavor without
duplicate Hilt bindings. It also gives a real `standardRelease` APK to measure
and a `labDebug` APK for comparison.

### B. Debug source set only

- Research variants move to `src/debug/java`; release keeps baseline.
- Cheaper build config (no flavor dimension) and `:app:testDebugUnitTest` keeps
  working.
- But main code cannot reference a debug-only renderer provider without
  reflection or a Hilt binding that only exists in debug. Avoiding reflection
  still needs a provider indirection, and there is no `standardDebug` build for
  side-by-side size comparison.

Verdict: B is simpler on paper but the provider wiring is uglier. Use A.

## Recommended shape

### Renderer registry (main)

```kotlin
interface VariantRenderers {
    @Composable fun fields(state: FieldsUiState, actions: FieldsActions)
    @Composable fun contacts(state: ContactsUiState, onAction: (ContactsAction) -> Unit)
    // … one method per extracted screen
}

val LocalVariantRenderers = staticCompositionLocalOf<VariantRenderers> {
    BaselineRenderers
}
```

- `BaselineRenderers` lives in main and calls the baseline composables.
- Hosts replace their `when (LocalUiVariant.current)` block with
  `LocalVariantRenderers.current.<screen>(...)`. `LocalUiVariant` stays for the
  debug lab and for renderers that still need the current selection.
- `MainActivity` injects a `VariantRenderers` binding and provides the
  CompositionLocal next to `LocalUiVariant`.

### Source sets

| Source set | Contents |
|---|---|
| `src/main` | contracts, presenters, hosts, baseline screens, `VariantRenderers`, `BaselineRenderers`, selection/repository/policy, debug lab slot |
| `src/standard` | Hilt module returning `BaselineRenderers` |
| `src/lab` | Ledger/Canvas/Console screens, per-variant support files, `LabRenderers`, Hilt module returning `LabRenderers` |
| `src/test` | contract/presenter/policy/guardrail tests that do not reference research variants |
| `src/testLab` | variant support, semantics, screenshot harness, and any test importing research variant composables |

Instrumented tests stay in `androidTest` unless they reference research variants.

### Gradle

- Add `flavorDimensions += "channel"`, `productFlavors { standard; lab }`.
- Disable `labRelease` with `androidComponents.beforeVariants`.
- Add a compatibility lifecycle task `testDebugUnitTest` that depends on
  `testStandardDebugUnitTest` and `testLabDebugUnitTest`, so existing docs and
  scripts keep working. Document the flavor-specific tasks as the precise form.
- No `applicationIdSuffix`: changing the package would invalidate Firebase
  configuration and signing. Side-by-side installs are not required.

### Guardrail and docs

- `UiVariantArchitectureTest` must scan `src/main`, `src/standard`, `src/lab`,
  and the matching test source sets.
- Update `docs/ai/CODEBASE_NAVIGATION.md`, `docs/testing/ui-variant-screenshots.md`,
  and the plan status.
- Record `standardRelease` vs `labDebug` APK size and startup before/after.

## Risks

- Moving ~40–60 variant files can break package-private helpers and test tags.
  Move by feature, compile after each feature, and keep the final gate full.
- Screenshot tests must live in `testLab`; their PNG paths do not change.
- The `testDebugUnitTest` alias cannot forward `--tests` filters. Use the
  flavor-specific task for focused runs.
- Robolectric under `testLab` needs the same dependency configuration as
  `test`; add `testLabImplementation` only where required.
- Baseline Profiles/Macrobenchmark remain optional until the flavor split is
  green and measured.

## Validation plan

1. `:app:assembleStandardDebug :app:assembleStandardRelease :app:assembleLabDebug`
   — all succeed; `labRelease` is absent.
2. `:app:testStandardDebugUnitTest` — contract/presenter/policy/guardrail green.
3. `:app:testLabDebugUnitTest` — full 529-test suite plus any moved tests green.
4. `:app:compileStandardDebugAndroidTestKotlin` and
   `:app:compileLabDebugAndroidTestKotlin` — both compile.
5. Inspect `standardRelease` DEX for research variant class names; expect none.
6. Record APK sizes and a cold-start measurement, then update the work note.
