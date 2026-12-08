# Fields UI proposals 6–8 — full comparison record

- Date: 2026-12-07
- Branch: `feature/full-app-designs` (from `frontend-design-proposals-6-7-8`)
- Scope: 18 states per direction — six Fields states plus twelve full-app screens
- Artifact: `docs/design/proposals/2026-12-07/fields-ui-comparison/`

## Purpose

This record captures three alternative visual directions for the whole Shary
app: Fields, authentication, contacts, requests, review and delivery, settings,
connectors, and the workflow dialogs. It is a design decision aid, not an
implementation specification. Production UI code is not changed by this work.

The comparison answers one question: which direction should own the next
frontend redesign, judged on visualisation, GUI clarity, UX, and the experience
of the current user.

## How to view

Open any file directly in a browser; no build step or server is required.

- `index.html` — baseline screenshots, direction previews, coverage, scoring
- `proposal-6-ledger.html` — Fields deep dive (six states)
- `proposal-6-ledger-app.html` — full app (twelve screens)
- `proposal-7-canvas.html` / `proposal-7-canvas-app.html`
- `proposal-8-console.html` / `proposal-8-console-app.html`

Shared scaffold and phone frame live in `assets/mockup.css`. Each direction has
its own extracted stylesheet (`ledger.css`, `canvas.css`, `console.css`) shared
by its two pages. Baseline images of the current app live in
`assets/current/`.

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

The full-app pages add a shared people and request fixture:

| Contact | Tag | Channel | Shared fields |
|---|---|---|---|
| Mara Solís | Family | mara.solis@northwind.studio · +34 611 224 889 | 3 |
| Iker Vidal | Work | iker@northwind.studio · +34 622 908 113 | 1 |
| Dr. Riera | Health | clinic@riera.es · +34 933 110 220 | 0 |
| Lucía Ferrer | Home | lucia.ferrer@mail.es · +34 655 901 774 | 2 |
| Northwind Studio | Work | billing@northwind.studio | 1 |

| Request | Counterpart | Direction | Status | Fields |
|---|---|---|---|---|
| Visa application | Mara Solís | Received | Pending | 3 requested · 2 matched |
| Clinic registration | Dr. Riera | Received | Completed | 2 |
| Rental agency verification | Lucía Ferrer | Sent | Waiting | 2 |
| Payroll update | Northwind Studio | Sent | Needs attention | 1 |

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

Adopt **Canvas (7)** as the base direction for the whole frontend, then borrow
specific mechanics from the other proposals:

1. From Ledger: monospaced values inside cards for IBANs, document numbers, and
   licence codes; dense definition tables for settings and audit history.
2. From Console: explicit status badges and included/excluded selection labels;
   the MCP policy shown as factual rows rather than a security badge.
3. From both: receipt-style delivery confirmation with real transport steps.

If the product priority is density over warmth, Ledger becomes the better base.
Console should only be adopted together with an intentional dark-first brand
decision, because a dark-only design would break the current light default.

## Full app coverage

Every direction covers the same twelve screens beyond the Fields deep dive:

| Surface | Ledger 6 | Canvas 7 | Console 8 |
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

Cross-screen rules that all three keep:

- One primary accent role per direction; status colours never become actions.
- Every status is a word plus a colour, never colour alone.
- No encryption or delivery claim beyond what the transport actually confirms.
- Long values truncate in the same place on every screen.
- Destructive actions stay isolated from the forward action.

## Compose implementation order

The full-app designs are intended to be replicated in this order, keeping risk
low and validation narrow:

1. **Theme and shell** — tokens, typography, one shared top bar, bottom nav, and
   button/row contracts. This is the highest-leverage step and makes every later
   screen cheaper.
2. **Auth** — reuse the existing login/signup logic; replace visuals only.
3. **Fields** — apply the chosen deep-dive direction to the existing screen,
   cards, toolbar, dock, editor, and detail.
4. **Contacts** — list, contact card, editor, detail, and tag management.
5. **Requests** — inbox/sent modes, request card, detail, composer, and matching
   dialog.
6. **Review and delivery** — field and request summaries, channel choice, and the
   delivery receipt.
7. **Settings, connectors, and cloud inbox** — grouped settings, connector
   policy/audit, inbound field review.
8. **Quality gates** — screenshot tests for the six key states, accessibility
   pass (contrast, 48 dp targets, font scale), and a Macrobenchmark smoke run.

Reuse the installed stack: Material 3 **1.5.0** (Expressive components and
motion), Material 3 Adaptive **1.3.0** for list-detail on tablets, and Kotlin
**2.4.21**/Compose **1.13.1**. Add Coil only where real image or file previews
are needed; Lottie only for empty/success motion; Haze only if a single glass
surface is worth the API 31+ fallback cost.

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

- All six proposal pages (three Fields deep dives, three full-app sets) render at
  1440 px; headless Chrome screenshots were reviewed for clipping, broken
  assets, and overflow.
- The Fields pages still render after their inline styles were extracted into
  `assets/ledger.css`, `assets/canvas.css`, and `assets/console.css`.
- Baseline images were captured from the real app, not reconstructed.
- The shared fixture, captions, coverage list, and scoring were checked against
  the rendered index.

## Next step

Pick one direction, then implement it in the phased order above. Start with the
theme and shell, because every screen in all three directions depends on the
same token and component contracts. The current Compose files to touch are
`FieldScreen.kt`, `FieldCard.kt`, `FieldsToolbar.kt`, `SharyCommandDock.kt`,
`FieldDetailDialog.kt`, `FieldUiManagement.kt`, `UserScreen.kt`,
`RequestScreen.kt`, `SummaryFieldScreen.kt`, `SummaryRequestScreen.kt`,
`SettingsScreen.kt`, the connector UI, and the login/signup screens.
