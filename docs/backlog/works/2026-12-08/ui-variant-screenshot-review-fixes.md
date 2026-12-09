# UI variant architecture — manual screenshot review fixes

## Scope

Address the first manual review of the generated variant screenshots:

1. Canvas showed blank-looking cards while loading, and a filtered-empty state
   could be masked by the skeleton; audit the same behavior on the other lists.
2. Login/Logup showed the input label and value overlapping during loading.
3. Canvas used more vertical space than Ledger/Console; compact it without
   losing the warm-record identity or dropping below 48 dp targets.

## Change list

1. **Skeleton readability.** Canvas Contacts and Fields skeletons now draw an
   avatar block plus two text bars inside each card instead of one flat
   rectangle. The shared shimmer gradient gained slightly more contrast so the
   static capture reads as a loading state.
2. **Filtered-empty guard.** `ContactsUiState` and `FieldsUiState` expose
   `isFiltering`; Contacts variants only show skeletons while not filtering, and
   `FieldsPresenter` only sets `showSkeleton` when no query or tag filter is
   active. A tag or search with zero matches now reaches the real empty state
   even while a load flag is set. Baseline already behaved this way; the three
   research variants now match it.
3. **Auth label overlap.** The overlap was a screenshot-clock artifact: the
   harness paused the clock after three frames, before the Material 3 label
   float animation finished. `advanceVariantFrames` now advances 35 frames
   (~560 ms), so labels float and finite transitions settle while shimmer stays
   deterministic. No production auth code changed.
4. **Canvas density pass.** Reduced page, section, card, chip, and auth spacing
   across Canvas Contacts, Fields, Requests, Settings, Summary, Connectors,
   Login, Logup, and the shared auth components. Contact/request cards use
   smaller avatars and tighter internal gaps; touch targets remain at least
   48 dp. Fields/Requests empty and skeleton blocks were reduced as well.
5. **Screenshots and docs.** Regenerated and committed all 156 PNGs, refreshed
   the animation caveat, and corrected the suite totals.

## Plan source

[[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 6 — Summary, Settings, Connectors, Auth]]
and [[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Testing strategy]].
Prior harness:
[[docs/backlog/works/2026-12-08/ui-variant-remaining-screens-harness.md]].

## Design decisions

- Keep the Canvas card identity (serif names, warm surface, tag pills) and
  compact the rhythm instead of replacing cards with Ledger rows.
- Fix the filtered-empty ordering in the contract/presenter, not per variant, so
  all four renderers stay consistent.
- Treat the label overlap as a capture problem, not a production bug: the same
  overlap appeared in Ledger and Console because every variant uses Material 3
  text fields and the same paused clock.
- Keep the shimmer animation in production; only the static capture phase and
  gradient contrast changed.

## Validation

- `:app:assembleDebug :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin`
  — **BUILD SUCCESSFUL**.
- Full JVM suite: **669 tests, 111 suites, 0 failures**.
- Four new tests: three `ContactsUiStateTest` filtering cases and one
  `FieldsPresenterStateTest` skeleton-suppression case.
- 156 PNGs regenerated; every capture passed the blank guard.

## Result summary

Filtered-empty lists no longer show blank skeleton cards, loading cards look
like skeletons, auth labels no longer overlap in the captures, and Canvas is
noticeably denser while keeping its visual language.

Residual items:

- No device: real shimmer speed, IME, fonts, and exact card heights still need a
  device/emulator pass.
- Canvas density is a judgment call; further reduction should come from a
  device review, not another blind pass.
