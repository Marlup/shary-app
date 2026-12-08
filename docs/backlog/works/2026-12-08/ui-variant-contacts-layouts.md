# UI variant architecture — Contacts variant layouts

## Scope

Implement Ledger, Canvas, and Console Contacts layouts behind the existing
`ContactsUiState` + `ContactsAction` contract and wire them in `ContactsHost`.
No business logic, presenter, or dialog changes.

## Change list

1. Added `variants/ContactsVariantSupport.kt`:
   - tag display projection, tag-filter count, tag-colour lookup;
   - contact monogram, sort arrow, and the baseline parity rule for
     Edit/Duplicate visibility.
2. Added `variants/ledger/LedgerContactsScreen.kt`:
   - paper register, hairline rows, mono emails, tag rail/chip, filter chips,
     compact selection checkboxes, green accent.
3. Added `variants/canvas/CanvasContactsScreen.kt`:
   - ivory surface, Gupter serif names, soft cards, monograms, tag pills,
     selection rings, terracotta/teal accents.
4. Added `variants/console/ConsoleContactsScreen.kt`:
   - dark panels, mono command/search header, tag badges, selection checks,
     lime actions.
5. Updated `ContactsHost` variant routing only; BASELINE call is unchanged.
6. Added `ContactsVariantSupportTest` (6 pure JVM tests).

## Plan source

[[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 5 — Contacts and Requests]]
Extraction:
[[docs/backlog/works/2026-12-08/ui-variant-contacts.md]].

## Design decisions

- All variants consume only the contract; the two selection handoffs and the
  contact-tag ViewModel stay host-side.
- Rows always expose a selection control, matching the baseline behavior where
  selection can be started from any row.
- Edit/Duplicate are shown only when `sendCta.destination != FIELDS` and exactly
  one contact is selected, matching the baseline rule extracted into a tested
  helper.
- Empty state distinguishes "Clear filters" from "Add first contact"; a loading
  state renders skeletons instead of flashing the empty view.
- Long-press copy uses Compose's default threshold in the new variants; the
  baseline setting-aware threshold remains a parity gap.
- Tag chips/status badges come from `core/designsystem`; dialogs stay host-side.

## Validation

- `:app:assembleDebug :app:testDebugUnitTest` — **BUILD SUCCESSFUL** (1m 06s).
- Full JVM suite: **357 tests, 0 failures** (78 suites).
- `UiVariantArchitectureTest` green: no ViewModel/infrastructure/domain/Hilt
  imports in variant sources.

## Result summary

Contacts now has all four renderers behind one contract: BASELINE plus Ledger,
Canvas, and Console. The debug lab switches the full Contacts screen live.

Residual items:

- No device/emulator: TalkBack, font scale, rotation, contrast, and IME remain
  unverified.
- Ledger/Console mono labels are small at default scale (7.5–9.5 sp) and may
  wrap on narrow screens.
- Long-press copy ignores `layout.copyLongPressMillis` in the new variants.
- The screenshot harness currently covers Fields only; Contacts needs the same
  fixture matrix.
