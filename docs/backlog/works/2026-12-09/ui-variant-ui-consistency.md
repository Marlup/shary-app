# UI variant architecture — chrome, dialogs, and header consistency

## Scope

Address the second screenshot/device review:

1. the bottom tab bar changed size and style between tabs;
2. shared sub-surfaces (dialogs, menus, snackbars, top bars) still looked like
   the baseline UI;
3. Fields, Contacts, and Requests carried repeated screen kickers;
4. Connect repeated its title/status and changed several paragraphs when MCP
   was toggled;
5. repeated labels and duplicate information across screens.

## Change list

1. **One bottom bar for every variant.** `SharySectionNavigationBar` now uses a
   fixed 60 dp row, one icon set (Fields list, Connect link, Contacts person,
   Requests inbox), one label size, and `selectable` semantics. It reads
   `MaterialTheme` for palette and font, so all tabs and variants keep the same
   geometry while Ledger/Canvas/Console keep their own colour language.
   Per-screen nav bars and their helpers were removed.
2. **Variant Material theme.** Added `ui/theme/VariantTheme.kt` with Ledger,
   Canvas, and Console colour schemes, typography, shapes, and surface-container
   roles. `MainActivity` wraps the app in it; `BASELINE` is a no-op. This makes
   Material dialogs, bottom sheets, dropdown menus, snackbars, switches, and
   generic top bars inherit the selected variant, including
   `surfaceContainer*` roles used by popups and dialogs.
3. **Theme-aware shared chrome.** `SharyTopBar`, `SharyIconButton`,
   `SharySoftButton`, `SharyModalScaffold`, and `VariantLabSection` now use
   `MaterialTheme` tokens instead of baseline violet constants. Destructive
   modal actions use the theme error container, and tag/group soft buttons use
   the variant primary container.
4. **Theme-aware explicit dialogs.** Add/Update tag, Change password, and field
   matching dialogs now use theme surface, outline, primary, and shape tokens.
5. **Kicker removal.** Removed “PERSONAL VAULT”, “PERSONAL DIRECTORY”,
   “SHARY / VAULT”, “SHARY / CONTACTS”, and “SHARY / EXCHANGE” from
   Fields/Contacts/Requests and Canvas Settings. Console’s duplicate status row
   was removed from all three primary tabs.
6. **Connect simplification.** The host top bar now owns one “Connect” title and
   one short status. Variant-local heads were removed. The capability card uses
   a fixed one-line description; the toggle no longer swaps paragraphs. Pending
   approvals/renewals appear only when non-zero, grants have one short empty
   text, and the footnote is one line.
7. **Harness parity.** Every screenshot host is wrapped in the same
   `VariantTheme`, so captures show the real variant menu/nav/dialog colours.

## Plan source

[[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Testing strategy]]
and [[docs/backlog/works/2026-12-09/ui-variant-release-isolation.md]].

## Validation

- `:app:testStandardDebugUnitTest` — **443 tests, 0 failures**.
- `:app:testLabDebugUnitTest` — **671 tests, 0 failures**.
- 156 screenshots regenerated and copied under
  `docs/design/screenshots/2026-12-08/`.
- Emulator checks on the `labDebug` build (Ledger selected):
  - bottom tab bounds were identical on Fields and Contacts
    (`[0,2179][270,2337]`, `[270,2179][540,2337]`, …);
  - the three-dot menu rendered with the Ledger surface, not lavender;
  - the Add Contact sheet used the Ledger surface, green action, mono labels,
    and theme-aware group button;
  - Connect showed one “Connect” title, one status, a fixed capability
    description, and no toggle-dependent paragraph.

## Result summary

Bottom navigation is stable and homogeneous, shared Material surfaces follow
the selected variant, Fields/Contacts/Requests no longer repeat their kickers,
and Connect is compact with a single header/status.

Residual items:

- Baseline soft-button colours now come from `primaryContainer`, which is very
  close to the previous violet but not byte-identical; compare on device.
- Tag colours inside dialogs remain content-level colours, not variant chrome.
- Canvas and Console dialogs/menus were checked by code and harness theme, not
  yet by a full device pass.
- Empty states still contain a primary CTA that duplicates the bottom dock
  action; deduplicating those is a separate UX decision.
