# Fields UI proposals 6–8 and baseline comparison

## Scope

Create a new branch from the current vault work, capture the current Fields flow
on a real Android build, and produce three alternative UI directions with the
same six states so the current frontend can be compared on visualisation, GUI,
UX, and user experience.

Out of scope: any production UI change. The deliverable is a design comparison
artifact plus its decision record.

## Change list

1. Committed the pending `.idea/kotlinc.xml` cleanup on
   `feature/vault-export-import` (`7b5751a`).
2. Ignored local agent and Python tool directories (`.omo/`, `.swarm/`,
   `__pycache__/`, `*.pyc`) and committed the ignore rule (`6a8df4e`).
3. Created `frontend-design-proposals-6-7-8` from `feature/vault-export-import`.
4. Captured six baseline screens from the current debug build on an API 35
   emulator: populated list, empty state, add sheet, field detail, search, and
   selection.
5. Added three standalone HTML proposals: Ledger (6), Canvas (7), Console (8).
6. Added a comparison index with the baseline, direction previews, scoring, and
   a recommendation.
7. Added the decision record and this work log, plus the raw order backup and
   both backlog index entries.

## Plan source

The direction was agreed in-session and recorded in
[[docs/backlog/orders_draft/2026-12-07/raw-order-fields-ui-comparison.md]].
The resulting design record is
[[docs/design/PROPOSALS_6_7_8_FIELDS_UI_COMPARISON.md]].

No separately saved plan file exists for this task; the order backup captures
the agreed scope and decisions.

## Viability and complexity

| Change | Viability | Complexity | Notes |
|---|---|---|---|
| Branch and ignore hygiene | High | Low | Clean tree required before branching. |
| Baseline capture | Medium | High | Emulator was memory-constrained; required a temporary debug-only verification bypass, later reverted. |
| Proposal 6 Ledger | High | Medium | Most code, lowest visual risk. |
| Proposal 7 Canvas | High | Medium | Reuses the shipped visual language; highest brand fit. |
| Proposal 8 Console | Medium | Medium | Requires a light-theme counterpart before implementation. |
| Comparison index | High | Low | Static HTML, no build step. |

## Design decisions

1. Three directions are genuinely different, not palette swaps: density
   (Ledger), brand and first-run (Canvas), and action clarity (Console).
2. Every proposal covers the same six states so differences come from design,
   not content.
3. The baseline is the real app, captured at 1080 × 2400. The capture session
   ran offline after login to prevent an empty cloud vault from replacing local
   fields mid-session.
4. The baseline used a five-field subset of the ten-field fixture; the
   proposals show the full fixture. This is disclosed in the index footer and
   the decision record.
5. Canvas is the recommended base, with two mechanics borrowed from the other
   directions: monospaced values (Ledger) and explicit included/excluded labels
   in multi-selection (Console).

## Implementation

- `docs/design/proposals/2026-12-07/fields-ui-comparison/`
  - `index.html`
  - `proposal-6-ledger.html`
  - `proposal-7-canvas.html`
  - `proposal-8-console.html`
  - `assets/mockup.css`
  - `assets/current/*.png`
- `docs/design/PROPOSALS_6_7_8_FIELDS_UI_COMPARISON.md`
- `docs/backlog/orders_draft/2026-12-07/raw-order-fields-ui-comparison.md`
- backlog index updates

## Validation

- Each proposal was rendered in headless Chrome at 1440 px and checked for
  clipped frames, broken assets, and layout overflow.
- Baseline PNGs were opened and confirmed to show the real app: populated list
  with tags, empty state, add sheet, detail sheet, search results, and
  two-item selection with the send CTA.
- The temporary `AuthenticationServiceImpl` debug bypass was reverted with
  `git checkout --` before staging; `git status` shows no app-code change.
- Static checks: every proposal has six figures and six captions; all reference
  `assets/mockup.css`; the index references only the six captured baseline
  images.

## Result summary

Delivered three compared directions and a real baseline of the current Fields
frontend. Canvas scores highest overall (30/35 in the recorded matrix) and is
recommended as the base direction, with two specific borrowings from Ledger and
Console.

Residual risk: the baseline is a five-field subset, and the emulator needed a
temporary auth bypass that is not part of the branch. The artifact is a design
record, not an implementation spec; a Compose plan is the next step after a
direction is chosen.

## Branch and commits

- Branch: `frontend-design-proposals-6-7-8`
- Hygiene commits on `feature/vault-export-import`: `7b5751a`, `6a8df4e`
- Deliverable commit on the new branch: adds the mockups, index, design record,
  raw order, work log, and index entries.
