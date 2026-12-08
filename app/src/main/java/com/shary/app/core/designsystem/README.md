# Design system boundary

Variant-neutral tokens and atoms for Shary UI variants.

## Why this package exists

UI variants (Baseline, Ledger, Canvas, Console) must be able to share visual
building blocks without importing business state. This package is the only
sanctioned place for cross-variant UI primitives. It deliberately contains no
feature knowledge: no Fields/Contacts/Requests screens, no ViewModels, no
repositories, no Hilt, and no domain models.

The architecture test
`app/src/test/java/com/shary/app/architecture/UiVariantArchitectureTest.kt`
enforces the boundary by scanning imports.

## Allowed dependencies

- Compose UI / Material 3.
- `ui/theme` values only, through the token aliases in `Tokens.kt`. The theme
  remains the single palette, type scale, spacing scale, and radius source.
- Kotlin standard library.

## Forbidden dependencies

- `com.shary.app.ui.screens` (feature screens, contracts, presenters).
- `com.shary.app.ui.components` (feature-aware shared widgets).
- `com.shary.app.application`.
- `com.shary.app.core.domain`.
- `com.shary.app.viewmodels`, `com.shary.app.infrastructure`.
- `dagger.hilt`, `androidx.hilt`.

Domain-to-visual adapters belong in host-side or shared UI code, never here.
`ui/components/TagVisualAdapter.kt` is the current example.

## Contents

| File | Responsibility |
|---|---|
| `Tokens.kt` | `SharyDesignTokens` colour/type/shape/spacing/size aliases over the existing `ui/theme` values. No parallel palette. |
| `TagVisual.kt` | `TagVisual(name, colorArgb)` plus display-name and display-colour policies. |
| `SharyTagChip.kt` | Neutral tag chip with the exact metrics and colours of the legacy `ui/components/TagChip`. |
| `SharyStatusBadge.kt` | Badge for RECEIVED/PENDING/SENT/PARTIAL/FAILED and sensitivity/typed-value labels, with a pure label-to-tone policy. |
| `SharySurfaceCard.kt` | Row/card shell: shape, surface colour, border, selection state, optional elevation. Behaviour stays in the caller. |

## Migration notes

- `ui/components/TagChip` delegates to `SharyTagChip` through the domain adapter,
  so existing Contacts/Requests/dialog callers keep working unchanged.
- `ui/components/FieldCard` exposes a `TagVisual` overload for variants and keeps
  its domain `Tag` overload for compatibility.
- Fields variants consume `TagVisual` only. `variants/FieldsVariantSupport.kt`
  provides `toVariantTagVisual()` (raw contrast-preserving projection) and
  `toBaselineTagVisual()` (legacy "Unknown" fallback for blank/colourless tags).
- Ledger, Canvas, and Console keep their own typography and surfaces; they use
  `displayColor` from this package instead of a feature-local colour helper.
