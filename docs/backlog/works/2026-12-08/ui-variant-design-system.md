# UI variant architecture — Design system boundary

## Scope

Create the first real variant-neutral design-system boundary and remove domain
dependencies from the Fields layouts, without visual redesign or business-logic
changes.

## Change list

1. Added `core/designsystem/`:
   - `Tokens.kt` aliasing the existing Shary palette, typography, spacing,
     shapes, and chip metrics.
   - `TagVisual` and `displayName`/`displayColor` helpers.
   - `SharyTagChip` with the exact legacy chip metrics and luminance rule.
   - `SharyStatusBadge` plus a pure `SharyStatusPolicy` for
     RECEIVED/PENDING/SENT/PARTIAL/FAILED tones.
   - `SharySurfaceCard` as a neutral row/card shell.
   - Package README.
2. Added `ui/components/TagVisualAdapter.kt` as the single domain↔neutral
   adapter (`Tag` → `TagVisual`), plus contract-tag helpers that preserve the
   intentionally different Fields/Contacts fallback semantics.
3. Kept compatibility wrappers:
   - `TagChip(tag: Tag?)` delegates to `SharyTagChip`.
   - `FieldCard` keeps the domain-tag overload and adds a neutral overload.
   - `UserCard` keeps its domain tag and adds optional `tagVisual`.
4. Migrated all four Fields variants to `TagVisual`/`SharySurfaceCard`; no
   Fields variant imports `com.shary.app.core.domain` anymore.
5. Applied the minimal Contacts baseline boundary fix (neutral tag visual only).
6. Hardened `UiVariantArchitectureTest`:
   - nested variants forbid the whole `core.domain` package;
   - design system forbids feature screens, `ui.components`, application,
     `core.domain`, ViewModels, infrastructure, and Hilt.
7. Added `DesignSystemPolicyTest` (8) and `TagVisualAdapterTest` (8).

## Plan source

[[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 1 — Design system boundary]]
Related:
[[docs/backlog/works/2026-12-08/ui-variant-fields-layouts.md]].

## Design decisions

- Tokens alias `ui/theme` values instead of duplicating them, so there is one
  palette and one type scale.
- The adapter lives in `ui/components`, not the design system, because it is the
  only place allowed to know both the domain `Tag` and `TagVisual`.
- Legacy chip fallbacks are locked by tests: Fields shows the neutral "Unknown"
  chip for null/colourless tags, Contacts hides the chip for `Tag.Unknown`.
- `SharySurfaceCard` owns presentation only (shape, surface, border, selection,
  elevation); gestures and actions stay in the variants.
- Console/Canvas now render row chrome through `Surface`. Colours, border
  widths, radii, selection tones, and min height are preserved, but `Surface`
  clips content to the shape where the old Console `Row` did not.
- `SharyStatusBadge` is intentionally unused by screens in this phase so it
  cannot introduce baseline drift; its tone policy is unit-tested.

## Validation

- `:app:assembleDebug :app:testDebugUnitTest` — **BUILD SUCCESSFUL** (2m 23s).
- Full JVM suite: **351 tests, 0 failures**.
- `UiVariantArchitectureTest` 5/5 with the stricter rules.
- New design-system tests: 16.

## Result summary

The Fields variants and the design-system primitives now share one neutral
boundary. Domain `Tag` no longer leaks into variant code, and the guardrail
enforces that for future Contacts/Requests/Summary variants.

Residual items:

- Phase 1 is partially complete: dialog scaffold, match row, delivery panel, and
  policy row primitives are deferred to the phases that actually consume them.
- No Compose previews or screenshots yet; visual parity is code-level only (the
  screenshot harness is running separately).
- Console `Surface` clipping is the only known chrome-level difference.
- Google-font rendering in JVM screenshots may fall back to system fonts.
