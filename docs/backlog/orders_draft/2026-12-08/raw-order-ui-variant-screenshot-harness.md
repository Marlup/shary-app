# Raw order backup — UI variant JVM screenshot harness

Date: 2026-12-08
Source: subagent task order from the UI-variant epic session.

---

You are a subagent spawned by another session.
Set up a JVM screenshot + semantics harness for the Fields variants. Work EXCLUSIVELY in this isolated worktree:

C:\Users\marsu\.local\share\opencode\worktree\f5bb29\screenshot-harness

Never edit anything under the main repository path C:\Users\marsu\workspace-repos\main_work\shary-project\shary-app. Use absolute paths rooted at the worktree, or set shell workdir to the worktree. If `local.properties` is missing, copy it from the main repository (gitignored) so Gradle can find the SDK.

READ FIRST (inside the worktree):
1. docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md — Phase 1/4 testing strategy and definition of done.
2. app/src/main/java/com/shary/app/ui/screens/field/contract/FieldsUiState.kt and FieldsAction.kt.
3. app/src/main/java/com/shary/app/ui/screens/field/variants/{baseline,ledger,canvas,console}/.
4. app/src/test/java/com/shary/app/ui/screens/field/ presenters/formatting tests.
5. gradle/libs.versions.toml and app/build.gradle.kts test configuration.

GOAL
Make it possible to render and compare the four Fields variants without a device, and lock their semantics with JVM tests. This is test infrastructure only; do not redesign or change production behavior.

DELIVERABLES
1. Choose a viable JVM rendering stack compatible with AGP 9.2.1, Kotlin 2.4.21, and Compose BOM 2026.12. Prefer Robolectric + Compose UI test with manual PNG capture; Roborazzi is acceptable; Paparazzi only if it actually works with this AGP. Do NOT add production dependencies or Gradle plugins unless the plugin is strictly test-only and compatible.
2. Add test-only dependencies/configuration:
   - Robolectric and Compose UI test artifacts as needed.
   - `testOptions.unitTests.isIncludeAndroidResources = true` if required.
   - Keep existing unit tests green.
3. Create a shared fixture provider for Fields state:
   - populated list with several tags including sensitive and typed values.
   - empty list.
   - loading skeleton.
   - active search/filter state.
   - one-item-selected selection state.
   - 2-field nudge state.
   Fixture must be deterministic (fixed timestamps) and live in test sources.
4. Add Compose screenshot tests for all four variants across the fixture states. Save generated PNGs to a stable build/report path (for example `app/build/reports/screenshots/fields/<variant>/<state>.png`). Do not commit hundreds of binaries; generate on demand and document the command.
5. Add minimal semantics tests that prove the same actions are dispatched from equivalent controls in each variant:
   - Add field.
   - Cloud inbox.
   - Filter/tag selection.
   - Selection toggle or clear selection.
   - Sort option selection where the control is reachable.
   Use text/content descriptions/test tags already present; do NOT modify production layouts to add tags in this phase. If a control cannot be identified reliably, document the gap instead of changing production code.
6. Write a short `docs/testing/ui-variant-screenshots.md` with the exact command, output paths, current font/rendering limitations (Robolectric may fall back from Google Fonts), and how to add states/variants.
7. If the chosen stack cannot work with this project, stop and report the concrete blocker with the error, plus the closest working alternative. Do not fake passing tests.

CONSTRAINTS
- Do NOT edit any file under `app/src/main/java`. This worktree is test-only plus build/test docs.
- Do NOT change ViewModels, contracts, layouts, hosts, or shared UI.
- Do NOT run a device/emulator.
- Do NOT commit or push.

VALIDATION (run from the worktree root)
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process

Capture the screenshot test output in the report. Fix failures until the full JVM suite is green.

REPORT
Provide: chosen stack and why; files created/modified; exact build/test result (counts); generated screenshot directory and a sample of rendered states; semantics coverage/gaps; residual risks (font fallback, rendering differences vs device).
