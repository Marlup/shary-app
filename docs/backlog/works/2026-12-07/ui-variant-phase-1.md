# UI variant architecture — Phase 1 foundation

## Scope

Implement Phase 0/1 of the UI variant architecture: neutralize the variant
contract, add the persisted selector, expose it at the app boundary, and pin the
architecture guardrails. No feature screen changes yet.

## Change list

1. Added neutral `core/variants` types: `UiVariant` (BASELINE, LEDGER, CANVAS,
   CONSOLE), `UiVariantRepository`, and `UiVariantPolicy`.
2. Added `UiVariantRepositoryImpl` backed by `preferencesDataStore("ui_variant_prefs")`
   and a dedicated `UiVariantModule` Hilt provider.
3. Added `UiVariantViewModel` and a debug-only `VariantLabSection` in Settings.
4. Provided `LocalUiVariant` at the `MainActivity` boundary through
   `UiVariantPolicy.activeVariant(BuildConfig.DEBUG, stored)`.
5. Added `UiVariantTest`, `UiVariantPolicyTest`, and the source-scanning
   `UiVariantArchitectureTest` guardrail.
6. Recorded the Fields/Contacts/Requests contract inventory for Phase 2 and
   updated the architecture plan with the neutral package and tested release
   policy.

## Plan source

[[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md]] — Phase 0/1.
Raw order:
[[docs/backlog/orders_draft/2026-12-07/raw-order-ui-variant-architecture.md]].

## Design decisions

- Variant types live in `core/variants`, not `ui` or `domain`, so UI,
  infrastructure, and tests can depend inward without a cycle.
- Release resolution is a pure tested policy (`BASELINE` outside debug), not a
  missing-provider accident.
- The debug switcher is visual-only and never reaches feature ViewModels.
- A dedicated Hilt module keeps the selector independently removable from the
  catch-all `DependenciesContainer`.
- Guardrails are self-written because no Konsist/ArchUnit dependency is allowed;
  the scanner is scoped to variant/design-system paths so existing screens are
  not false positives.

## Validation

- `:app:assembleDebug` — **BUILD SUCCESSFUL** (1m 39s; Hilt and kapt pass).
- `:app:testDebugUnitTest` — **BUILD SUCCESSFUL** (46s); the new suites ran:
  `UiVariantTest` 5/5, `UiVariantPolicyTest` 3/3, and
  `UiVariantArchitectureTest` 5/5.
- Guardrail test was pre-verified against deliberate violations before
  integration.

## Result summary

Phase 1 is implemented: a persisted, debug-only variant selector is available at
the app boundary and the architectural rules are enforced by tests. The current
UI remains `BASELINE`; no visual change is intended until Phase 2.

Residual notes:

- Selecting a variant currently recomposes the whole subtree but changes no
  screen yet; that is expected until `FieldsHost` consumes `LocalUiVariant`.
- The lab switcher needs a device check for spacing in Settings.
- `core/designsystem` does not exist yet; its guardrail rule is dormant.
