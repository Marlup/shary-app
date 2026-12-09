# UI variant architecture — Phase 7 release isolation

## Scope

Make the production binary contain only the baseline UI while keeping every
research variant available in the lab build, without moving business logic or
changing runtime selection behavior.

## Change list

1. Added `standard` and `lab` product flavors (`channel` dimension).
   `labRelease` is disabled; `assembleDebug` builds both debug flavors.
2. Added a neutral `VariantRenderers` interface and `LocalVariantRenderers`
   composition local in `ui/variants/`, plus `BaselineRenderers` for the
   production layouts.
3. Replaced every host `when (LocalUiVariant.current)` with a renderer call, so
   main sources never reference Ledger/Canvas/Console screens.
4. Added flavor Hilt bindings under `src/{standard,lab}/java/.../di/`:
   standard returns `BaselineRenderers`, lab returns `LabVariantRenderers`.
   `MainActivity` injects the binding and provides the composition local next
   to `LocalUiVariant`.
5. Moved all Ledger/Canvas/Console screens and the shared auth primitives to
   `src/lab/java/...`; moved the variant screenshot/semantics/support tests and
   the capture core to `src/testLab/java/...`. Baseline screens and the pure
   variant support helpers stay in main.
6. Updated the architecture guardrail to scan main and lab, and added a check
   that standard sources never import research variant screens.
7. Added flavor-independent aliases for `compileDebugKotlin`,
   `compileDebugAndroidTestKotlin`, and `lintDebug`. There is deliberately no
   `testDebugUnitTest` alias because Gradle cannot forward `--tests` through a
   non-Test lifecycle task.
8. Updated `AGENTS.md`, `CODEBASE_NAVIGATION.md`, the harness docs, and the
   module READMEs to use `testStandardDebugUnitTest` or
   `testLabDebugUnitTest`.

## Plan source

[[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 7 — Release isolation and modularization (2–4 days)]]
Design:
[[docs/backlog/works/2026-12-08/ui-variant-release-isolation-design.md]].

## Design decisions

- Flavors, not a debug source set: mutually exclusive flavor source sets allow
  one Hilt binding per build and give a real `standardRelease` artifact.
- Hosts depend on a renderer interface instead of the selector, so the selector
  remains a debug-only state input while the binary composition is a build-time
  concern.
- Research tests live in `testLab`; `testLabDebugUnitTest` still runs the whole
  670-test suite because test source sets are additive. `standardDebugUnitTest`
  runs the 442 shared tests and proves the standard sources compile without lab
  classes.
- Pure variant formatting helpers stay in main: they have no research-screen
  imports and are used by baseline or contract tests.

## Validation

- `:app:testStandardDebugUnitTest` — **442 tests, 89 suites, 0 failures**.
- `:app:testLabDebugUnitTest` — **670 tests, 111 suites, 0 failures**.
- `:app:compileStandardDebugKotlin`, `:app:compileLabDebugKotlin` — success.
- `:app:compileStandardDebugAndroidTestKotlin`,
  `:app:compileLabDebugAndroidTestKotlin` — success.
- `:app:assembleStandardDebug`, `:app:assembleLabDebug`,
  `:app:assembleStandardRelease` — success.
- `assembleLabRelease` is absent from the task graph.
- Standard release Kotlin output contains **0** research-variant classes; lab
  debug output contains **146**.

## Size measurements

| Artifact | Size |
|---|---:|
| `standard` debug APK | 38.82 MB |
| `lab` debug APK | 39.75 MB |
| `standard` release APK (unsigned) | 28.42 MB |

Research variants cost about **0.93 MB** in the debug APK. The release artifact
is smaller because it excludes debug tooling as well as the research layouts.
`isMinifyEnabled` remains false, so R8 is not yet contributing to the reduction.

## Result summary

`standardRelease` now contains only `BaselineRenderers`; the lab keeps all four
variants and the debug selector. The architecture guardrail fails if main or
standard starts importing research layouts again.

Residual items:

- Cold-start measurement and Baseline Profiles/Macrobenchmark need a device or
  emulator; none is attached.
- R8 remains disabled. Enabling minify is a separate change with its own
  keep-rule and startup validation.
- Gradle module extraction (`core:designsystem`, feature contracts/variants)
  remains optional and deferred.
- The old `app/build/outputs/apk/debug/app-debug.apk` path is pre-flavor and
  should not be used; flavor-specific paths are authoritative.
