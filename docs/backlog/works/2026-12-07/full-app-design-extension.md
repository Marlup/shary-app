# Full-app design extension for proposals 6–8

## Scope

Extend the three Fields design directions to the complete product surface, for
each direction, so implementation can start from a full set of screens instead
of a single flow.

Out of scope: production Compose implementation. This work completes the design
artifacts and their implementation order.

## Change list

1. Extracted each proposal's inline stylesheet into a shared asset
   (`ledger.css`, `canvas.css`, `console.css`) so the Fields deep dive and the
   full-app page share one visual source of truth.
2. Added `proposal-6-ledger-app.html`, `proposal-7-canvas-app.html`, and
   `proposal-8-console-app.html`, each with twelve screens:
   sign in, contacts, contact detail, requests, request detail, add request,
   share review, send receipt, settings, connectors, matching dialog, and cloud
   inbox.
3. Updated `index.html` with full-app links per direction, a coverage section,
   the twelve-surface list, and revised recommendation copy.
4. Updated `docs/design/PROPOSALS_6_7_8_FIELDS_UI_COMPARISON.md` with the
   extended scope, people/request fixture, coverage table, cross-screen rules,
   and a phased Compose implementation order.

## Plan source

[[docs/backlog/orders_draft/2026-12-07/raw-order-full-app-design-extension.md]]

The original design record is
[[docs/design/PROPOSALS_6_7_8_FIELDS_UI_COMPARISON.md]].

## Screen coverage

| Surface | Ledger | Canvas | Console |
|---|---|---|---|
| Sign in | yes | yes | yes |
| Contacts list | yes | yes | yes |
| Contact detail | yes | yes | yes |
| Requests inbox | yes | yes | yes |
| Request detail | yes | yes | yes |
| Add request | yes | yes | yes |
| Share review | yes | yes | yes |
| Send receipt | yes | yes | yes |
| Settings | yes | yes | yes |
| Connectors | yes | yes | yes |
| Matching dialog | yes | yes | yes |
| Cloud inbox | yes | yes | yes |

## Viability and complexity

| Change | Viability | Complexity | Notes |
|---|---|---|---|
| Style extraction | High | Low | Verified Fields pages still render. |
| Ledger full app | High | Medium | Reuses register rows and definition tables. |
| Canvas full app | High | Medium | Reuses card, panel, and dock language. |
| Console full app | Medium | Medium | Requires a light counterpart before adoption. |
| Index and decision record | High | Low | Text and coverage matrix only. |

## Design decisions

1. Two pages per direction: Fields is the anchor flow; the full-app page carries
   the remaining twelve surfaces without making one unreadable file.
2. Identical screen set and fixture across directions, so differences stay in
   hierarchy, density, colour, and action framing.
3. Same component contracts across surfaces: rows/cards, status badges, match
   rows, delivery panels, policy rows, and receipts.
4. Cross-screen rules keep status as word plus colour, isolate destructive
   actions, and avoid claims the transport cannot confirm.
5. Implementation order starts with tokens and the shared shell, then auth,
   Fields, contacts, requests, review/delivery, and finally settings,
   connectors, and inbox.

## Implementation

- `docs/design/proposals/2026-12-07/fields-ui-comparison/`
  - `assets/ledger.css`, `assets/canvas.css`, `assets/console.css`
  - `proposal-6-ledger-app.html`, `proposal-7-canvas-app.html`,
    `proposal-8-console-app.html`
  - updated `index.html`
  - Fields pages now link their extracted stylesheet
- `docs/design/PROPOSALS_6_7_8_FIELDS_UI_COMPARISON.md`

## Validation

- Headless Chrome rendered all six proposal pages at 1440 px; screenshots were
  reviewed for clipping, broken assets, and overflow.
- The three Fields deep dives were re-rendered after style extraction and
  confirmed visually unchanged.
- The index was rendered at 1440 px and 800 px; the coverage section and
  direction links render correctly.
- No production code or dependency changes are part of this branch.

## Result summary

Each direction now has eighteen states: six Fields states plus twelve full-app
screens. The set covers the surfaces needed for Compose replication and lists
the exact files to touch.

Residual risks:

- The full-app pages are design artifacts, not a frozen spec; spacing and
  typography must be translated to Material 3 tokens during implementation.
- Console remains dark-first and needs a light counterpart.
- Dialog frames (matching, cloud inbox) need device-level validation for height,
  keyboard behaviour, and scroll.
- The Fields baseline is still a five-field subset; full-app fixtures are
  illustrative, not captured from the app.
