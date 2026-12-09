# UI variant architecture — phased plan

- Status: proposed
- Date: 2026-12-07
- Epic branch: `feature/ui-variant-architecture` (from `feature/full-app-designs`)
- Related designs: `docs/design/proposals/2026-12-07/fields-ui-comparison/`
- Related decision record: `docs/design/PROPOSALS_6_7_8_FIELDS_UI_COMPARISON.md`

## Goal

Allow the app to switch between complete frontend variants (baseline, Ledger,
Canvas, Console) at runtime for research and user testing, without duplicating
business logic and without coupling UI variants to ViewModels, repositories, or
the variant-selection mechanism.

## Non-goals

- Rewriting ViewModels, domain models, or persistence.
- Adding new production UI libraries.
- Shipping multiple prototype variants in the release APK.
- Changing navigation, security, or delivery behavior.

## Target architecture

```text
Navigation host
  └── resolves UiVariant once, provides LocalUiVariant
        └── FeatureRoute (Hilt ViewModels)
              ├── FeaturePresenter -> FeatureUiState
              ├── FeatureActions   -> ViewModel calls
              └── FeatureHost (dialogs, snackbars, launchers)
                    └── Variant layouts:
                        Baseline / Ledger / Canvas / Console
```

### Package and module boundaries

Start with package boundaries inside `:app`; extract Gradle modules after the
contracts stabilize.

```text
core/designsystem/                 tokens, typography, spacing, atoms
core/variants/                     UiVariant, UiVariantRepository, UiVariantPolicy (pure Kotlin)
feature/fields/contract/           FieldsUiState, FieldsAction, UI models
feature/fields/presentation/       Route, Presenter, Host, shared dialogs/editor
feature/fields/variants/
  baseline/                        current UI, unchanged
  ledger/
  canvas/
  console/
```

If compile-time independence becomes mandatory, promote to:

```text
:core:designsystem
:feature:fields:contract
:feature:fields:presentation
:feature:fields:variant-baseline
:feature:fields:variant-ledger
:feature:fields:variant-canvas
:feature:fields:variant-console
```

Do not start with three variant modules; that multiplies build wiring before the
contract is stable.

### Dependency rules

1. Variants may import only: contract, design system, Compose, and UI utilities.
2. Variants must not import `viewmodels`, `infrastructure`, `core.domain`,
   repositories, or Hilt.
3. The host owns ViewModels, transient UI state, dialogs, snackbars, clipboard,
   permission launchers, and the shared field editor.
4. The contract is pure Kotlin: no Android, Compose, Hilt, or DataStore types.
   `core/variants` is neutral: it holds the enum, repository interface, and
   release policy, with no UI or infrastructure imports.
5. Variant selection is resolved once above the screens; features receive the
   variant as a parameter.
6. `UiVariantPolicy.activeVariant(isDebug, stored)` forces `BASELINE` outside
   debug builds; this is unit-tested rather than relying on a missing provider.
7. Enforce rules with Konsist tests in CI, not convention alone.

## Phase 0 — Baseline and guardrails (0.5–1 day)

Deliverables:

- `UiVariant` enum with `BASELINE`, `LEDGER`, `CANVAS`, `CONSOLE` in the neutral
  `core/variants` package.
- `UiVariantRepository` interface and `UiVariantPolicy` in the same neutral
  package.
- `LocalUiVariant` composition local and a navigation-boundary provider.
- Konsist dependency rules: no variant imports of ViewModels/infrastructure/
  domain; no feature imports inside the design system; `core/variants` stays
  pure Kotlin.
- Shared fixture provider for screenshot and Compose tests.
- Architecture decision record and this plan linked from the indexes.

Acceptance:

- A deliberate forbidden import fails the guardrail test.
- `UiVariantPolicy` returns `BASELINE` outside debug and the stored variant in
  debug, with unit tests.
- The current UI is registered as `BASELINE`; no visual change.
- Existing build and JVM tests remain green.

Risks: the codebase is a single module, so rules are package-level until modules
are extracted.

## Phase 1 — Design system boundary (1–2 days)

Deliverables:

- Extract tokens, typography, spacing, shape, and shared atoms from the current
  theme/component packages into `core/designsystem`.
- Define variant-neutral primitives: row/card shell, status badge, action dock,
  dialog scaffold, match row, delivery panel, policy row.
- Remove feature-specific knowledge from design-system components.

Acceptance:

- Baseline screens render without visual diff.
- No design-system file imports a feature screen, ViewModel, or repository.
- Component previews/tests cover each shared primitive.

Risks: the current `ui/components` folder mixes shared atoms with feature-aware
cards; move incrementally, keeping compatibility wrappers.

Status (2026-12-08): core boundary extracted — tokens, `TagVisual`/chip, status
badge, and surface card — and all Fields variants migrated; the guardrail now
forbids `core.domain` in variants. Dialog scaffold, match row, delivery panel,
and policy row are deferred to the phases that consume them. Compose
previews/screenshots are handled by the separate screenshot-harness work. See
[[docs/backlog/works/2026-12-08/ui-variant-design-system.md]].

## Phase 2 — Fields contract and presenter (2–3 days)

Deliverables:

- `FieldsUiState`, `FieldsAction`, and UI-only models in
  `feature/fields/contract`.
- `FieldsPresenter` that combines the current Field/User/Cloud/Settings/
  Clipboard StateFlows into one screen state and maps actions to ViewModel
  calls.
- Transient UI state (search query, filter, dialog visibility, editing field,
  snackbar message) moved into the presenter or a screen state holder.
- `FieldsHost` owns dialogs, snackbars, editor, and the shared
  `FieldUiManagement` editor.
- `BaselineFieldsScreen(state, actions)` renders the current layout.

Acceptance:

- Behavior parity with today: add, copy, edit, delete, undo, selection, search,
  filter, sort, cloud inbox, send CTA.
- Variant code imports no ViewModel.
- Presenter unit tests cover state projection and action routing.
- Existing Field tests and manual flow checks pass.

Risks:

- `FieldsScreen` currently resolves five ViewModels and collects over ten flows.
- `FieldUiManagement.kt` is 62 KB; do not fork it into variants.
- Progressive decryption and undo timing must remain unchanged.

Status (2026-12-08): implemented in
`ui/screens/field/{contract,presentation,variants/baseline}` plus `FieldsHost`,
keeping the existing module/package convention instead of introducing
`feature/fields` before Gradle modules are extracted. Baseline is wired to
`LocalUiVariant`; Ledger/Canvas/Console layouts remain for the variant phase.
Presenter/formatting tests are green. See
[[docs/backlog/works/2026-12-08/ui-variant-phase-2.md]].

## Phase 3 — Variant selection infrastructure (1–2 days)

Deliverables:

- `UiVariantRepository` backed by DataStore; persists the selected variant.
- Debug-only Lab entry (Settings section or long-press wordmark) to switch live.
- Optional per-screen override map with a global default.
- `BuildConfig.DEBUG` gating; release builds expose no Lab entry.
- Local session record with `ui_variant` for moderated tests; no PII, no
  Firebase event until privacy review approves it.

Acceptance:

- Switching between Baseline/Ledger/Canvas/Console recomposes without restart.
- Selection survives process death and app restart.
- Release build contains no visible switcher.
- Variant choice never reaches a ViewModel or repository.

Risks: all variants remain in one binary unless Phase 7 isolates them.

## Phase 4 — Fields variants (4–6 days)

Deliverables:

- Ledger, Canvas, and Console Fields layouts consuming the same state/actions.
- Shared dialogs/editor and semantics contract across variants.
- Screenshot tests for list, empty, search, selection, add, and detail.
- Accessibility checks: contrast, 48 dp targets, font scale, status not by
  colour alone.

Acceptance:

- The same action produces the same business outcome in every variant.
- No duplicated filtering, sorting, selection, or persistence logic.
- Screenshot diffs are reviewed per variant.

Risks: visual drift; lock variant-specific behavior with tests and shared
actions.

Status (2026-12-08): Ledger/Canvas/Console Fields layouts implemented behind the
Phase 2 contract and wired to `LocalUiVariant`; baseline remains the production
reference. No device/emulator was attached, so screenshot diffs and font-scale
device checks remain. See
[[docs/backlog/works/2026-12-08/ui-variant-fields-layouts.md]].

## Phase 5 — Contacts and Requests (5–8 days)

Deliverables:

- Repeat contract/presenter/host for Contacts and Requests.
- Variants for list, detail, editor, request composer, matching dialog, and
  inbox review.
- Shared tag management, cloud inbox, and request workflow logic.

Acceptance:

- Same actions and state semantics across variants.
- No variant imports ViewModels or repositories.
- Existing JVM and device tests remain green.

Status (2026-12-08): Contacts extraction is complete and green (29 presentation
tests). Requests extraction is complete and green (34 presentation tests). Both
features now have Ledger/Canvas/Console layouts, so Phase 5's renderers are
complete; screenshot/semantics coverage for Contacts/Requests and device checks
remain. See [[docs/backlog/works/2026-12-08/ui-variant-contacts.md]],
[[docs/backlog/works/2026-12-08/ui-variant-contacts-layouts.md]],
[[docs/backlog/works/2026-12-08/ui-variant-requests.md]], and
[[docs/backlog/works/2026-12-08/ui-variant-requests-layouts.md]].

## Phase 6 — Summary, Settings, Connectors, Auth (4–6 days)

Deliverables:

- Variants for field/request review, send receipt, settings, connectors, and
  auth.
- Contract extraction only where screen state is complex (review and delivery).
- Settings/auth mostly token and composition changes; no logic duplication.

Acceptance:

- Channel disclosures and delivery claims match the real transport.
- Connector policy/audit states match the actual model.
- Auth logic untouched; only visuals and layout vary.

Status (2026-12-08): Phase 6 is complete. Summary/review, Settings, Connectors,
Login, and Logup all have contract/host boundaries plus Ledger/Canvas/Console
layouts; Baseline stays the production reference. Full suite currently 529
tests. See [[docs/backlog/works/2026-12-08/ui-variant-summary.md]],
[[docs/backlog/works/2026-12-08/ui-variant-settings.md]],
[[docs/backlog/works/2026-12-08/ui-variant-connectors.md]], and
[[docs/backlog/works/2026-12-08/ui-variant-auth.md]].

## Phase 7 — Release isolation and modularization (2–4 days)

Deliverables:

- `standard` and `lab` product flavors (or debug source set) so release ships one
  variant and lab ships all.
- Optional Gradle module extraction: `core:designsystem`, feature contracts,
  feature presentation, variants.
- Binary size and startup comparison between standard and lab.
- Baseline profiles and Macrobenchmark smoke test.

Acceptance:

- `standard` APK contains only the chosen variant UI.
- `lab` APK contains all variants and the debug selector.
- R8/build time impact is measured and documented.

Status (2026-12-09): implemented with `standard`/`lab` flavors. `labRelease` is
disabled; standard release contains zero research classes; lab debug is the
comparison build. Sizes: standard debug 38.82 MB, lab debug 39.75 MB, standard
release 28.42 MB. Standard tests 442, lab tests 670. R8 is still disabled, and
cold-start/Baseline Profiles need a device. See
[[docs/backlog/works/2026-12-09/ui-variant-release-isolation.md]].

## Phase 8 — Evaluation and decision (continuous)

Deliverables:

- Moderated user-test script with task timing, completion, preference, SUS/SEQ.
- Variant-tagged session records.
- Decision record selecting the production variant.
- Removal plan for losing variants.

Acceptance:

- Decision is based on task metrics and qualitative feedback, not aesthetics
  alone.
- Losing variants are archived or deleted cleanly.

## Testing strategy

| Layer | Tooling | What it proves |
|---|---|---|
| Contract/presenter | JVM unit tests | State projection and action routing |
| Variant layouts | Compose screenshot tests (Roborazzi/Paparazzi, test-only) | Visual parity and regression |
| Semantics | Compose UI tests | Same testTags, actions, and outcomes |
| Device flows | Instrumentation/UI Automator | Dialogs, IME, rotation, back |
| Performance | Macrobenchmark + Baseline Profiles | Startup, jank, binary cost |
| Architecture | Konsist | Forbidden dependencies |

Status (2026-12-08): JVM contract/presenter tests and a self-written
architecture guardrail are active. The Robolectric + Compose harness covers all
nine surfaces — Fields, Contacts, Requests, Summary field/request review,
Settings, Connectors, Login, and Logup — with 156 screenshots plus semantics
tests; device flows remain. Konsist is still replaced by the source-scanning
test.

## Risks and mitigations

| Risk | Mitigation |
|---|---|
| Five ViewModels couple the Fields host | Presenter boundary; variants see one contract |
| State projection becomes a god-object | UI-only fields; split sub-states per surface |
| Variants drift in behavior | Shared actions, shared overlays, semantics tests |
| All variants in release | Product flavors/debug source set in Phase 7 |
| Switcher leaks to production | `BuildConfig.DEBUG` + flavor isolation |
| Test explosion | One fixture, screenshot matrix, shared semantics contract |
| Scope creep | Fields first; feature-by-feature; no domain rewrites |
| Analytics/privacy | Local variant tag first; Firebase only after review |
| Binary/build-time growth | Measure in Phase 7; keep only chosen variant in standard |

## Definition of done

- One source of truth per screen: `UiState` + `Actions`.
- Every variant consumes that contract and imports no ViewModel/repository.
- Variant selection is resolved once at the navigation boundary.
- Shared dialogs/editor are owned by the host, not variants.
- Live switching works in debug without restart and persists.
- Release contains one variant; lab contains all.
- Screenshot, semantics, accessibility, and performance gates pass.
- Architecture rules are enforced in CI.

## Estimates

| Phase | Effort |
|---|---|
| 0. Guardrails | 0.5–1 day |
| 1. Design system | 1–2 days |
| 2. Fields contract/presenter | 2–3 days |
| 3. Selection infrastructure | 1–2 days |
| 4. Fields variants | 4–6 days |
| 5. Contacts/Requests | 5–8 days |
| 6. Summary/Settings/Connectors/Auth | 4–6 days |
| 7. Release isolation/modules | 2–4 days |
| 8. Evaluation | continuous |

Total: roughly 20–32 development days, excluding user-test recruitment.

## Branch and commit strategy

- One epic branch: `feature/ui-variant-architecture`.
- Phase commits or short phase branches merged into the epic.
- Each phase must keep `:app:assembleDebug` and `:app:testDebugUnitTest` green.
- No direct work on `main`; release isolation is a separate phase.
