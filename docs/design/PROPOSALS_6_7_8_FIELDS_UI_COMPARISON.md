# Fields UI proposals 6–8 — comparison record

- Date: 2026-12-07
- Branch: `frontend-design-proposals-6-7-8`
- Scope: Fields list, empty state, search, selection, Add field sheet, Field detail
- Artifact: `docs/design/proposals/2026-12-07/fields-ui-comparison/`

## Purpose

This record captures three alternative visual directions for the Fields flow and
the evidence used to compare them against the current frontend. It is a design
decision aid, not an implementation specification. Production UI code is not
changed by this work.

The comparison answers one question: which direction should own the next Fields
redesign, judged on visualisation, GUI clarity, UX, and the experience of the
current user.

## How to view

Open any file directly in a browser; no build step or server is required.

- `index.html` — baseline screenshots, side-by-side previews, scoring matrix
- `proposal-6-ledger.html` — density-first register
- `proposal-7-canvas.html` — Soft Spatial evolution
- `proposal-8-console.html` — action-first command surface

Shared scaffold and phone frame live in `assets/mockup.css`. Baseline images of
the current app live in `assets/current/`.

## Shared fixture

All mockups and the baseline use the same ten-field dataset so the comparison is
apples-to-apples:

| # | Key | Value preview | Tag | Type |
|---|---|---|---|---|
| 1 | `passport_number` | X1234567 | Identity | Text |
| 2 | `iban` | ES91 2100 0418 4502 0005 1332 | Finance | Text |
| 3 | `home_address` | Carrer de Mallorca 214, 3-2 · 08008 Barcelona | Home | Text |
| 4 | `emergency_contacts` | Mara Solís · Iker Vidal | Family | List |
| 5 | `health_insurance` | ADESLAS-448-2026 | Health | Text |
| 6 | `known_allergies` | Penicillin · shellfish · pollen | Health | List |
| 7 | `date_of_birth` | 18 April 1991 | Identity | Text |
| 8 | `rental_contract` | rental-contract-2026.pdf · 1.2 MB | Home | File |
| 9 | `driving_licence` | B-4720-9911 | Travel | Text |
| 10 | `work_email` | m.solis@northwind.studio | Work | Email |

The detail mockups use `passport_number` with two tasks and three history
entries. Search uses the query `home` and selection uses `passport_number` plus
`iban`.

## Directions

### Proposal 6 — Ledger

Density-first register. Hairline rules, monospaced values, one deep-green accent,
64 dp rows, and a compact two-action dock. The tag survives as a 3 px colour
rail rather than a chip on every row.

- Best for: 20–40 stored fields, frequent copy/send, power users.
- Cost: colder first run, tighter typography, less room for long values.

### Proposal 7 — Canvas

An evolution of the shipped Soft Spatial language. Serif field names, grouped
sections, quiet cards, floating dark dock, and a warm empty state. Keeps
terracotta for action and teal for selection.

- Best for: first-run confidence, brand cohesion, a curated rather than dumped
  vault.
- Cost: fewer rows per screen, grouping hides cross-tag recency, more chrome.

### Proposal 8 — Console

Action-first command surface. Persistent search-or-run bar, explicit labels for
included/excluded selection sets, high-contrast dark panels, and a three-step add
flow. Lime marks the primary action, cyan marks selection.

- Best for: action clarity, sensitive-value confirmation, technical users.
- Cost: dark-first conflicts with the light default, slower add flow, strong
  accent discipline required.

## Scoring

Scores are 1–5. For implementation cost and accessibility risk, 5 means cheapest
or lowest risk.

| Criterion | Ledger 6 | Canvas 7 | Console 8 |
|---|---:|---:|---:|
| Visual hierarchy | 4 | 5 | 4 |
| Scanability at 30 fields | 5 | 3 | 4 |
| Discoverability of actions | 3 | 5 | 5 |
| First-run confidence | 3 | 5 | 3 |
| Brand differentiation | 3 | 5 | 4 |
| Implementation cost | 4 | 3 | 2 |
| Accessibility risk | 3 | 4 | 3 |
| **Total** | **25** | **30** | **25** |

## Recommendation

Adopt **Canvas (7)** as the base direction for the next Fields redesign, then
borrow two specific mechanics from the other proposals:

1. From Ledger: monospaced values inside cards for IBANs, document numbers, and
   licence codes.
2. From Console: explicit included/excluded labels in multi-selection, and the
   MCP access state shown as a fact rather than a toggle alone.

If the product priority is density over warmth, Ledger becomes the better base.
Console should only be adopted together with an intentional dark-first brand
decision, because a dark-only design would break the current light default.

## Constraints preserved in all three

- Offline-first Fields work; cloud state never gates local add, edit, or delete.
- Selection keeps a single primary forward action and reversible destructive
  actions.
- Disabled or unavailable cloud actions remain visible with a specific reason.
- No security claims beyond the current model: local encryption before storage,
  explicit delivery step, MCP access off unless enabled.
- Touch targets at 48 dp minimum even where visuals are denser.

## Baseline capture note

Baseline images come from the current debug build on a local API 35 emulator at
1080 × 2400, with the device offline so local fields were not replaced by an
empty cloud vault during the session. The capture used a five-field subset of
the fixture and a reusable set of tag chips; the medium and detail shots use
`passport_number`.

Registration requires a Firebase account, and email verification is not
reachable with a demo address, so the capture session used a temporary
debug-only verification bypass in `AuthenticationServiceImpl`. That bypass was
reverted before this branch was committed and is not part of the deliverable.

## Verification performed

- All three proposal pages render six phone frames at 1440 px and at phone
  width; headless Chrome screenshots were reviewed for clipping.
- Baseline images were captured from the real app, not reconstructed.
- The shared fixture, captions, and scoring were checked against the rendered
  index.

## Next step

Pick one direction, then turn it into a Compose implementation plan covering
`FieldScreen.kt`, `FieldCard.kt`, `FieldsToolbar.kt`, `SharyCommandDock.kt`,
`FieldDetailDialog.kt`, `FieldUiManagement.kt`, and the related theme tokens.
