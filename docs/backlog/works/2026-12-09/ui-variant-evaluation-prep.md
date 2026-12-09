# UI variant architecture — Phase 8 evaluation preparation

## Scope

Prepare the moderated evaluation and decision process for the four UI variants.
This is preparation only: no participants, telemetry, or production behavior
changed.

## Change list

1. Added `docs/testing/ui-variant-moderated-evaluation.md` with:
   - a within-subject, counterbalanced session design;
   - five seeded tasks covering scanning, creation, review/send, connector
     grants, and empty-filter recovery;
   - completion/time/error/SEQ/SUS/preference metrics;
   - a local session-record schema with no PII;
   - analysis rules and hard privacy/accessibility gates;
   - a decision-record template and losing-variant removal plan.
2. Documented the current blockers: participant recruitment, consent, and a
   device/emulator for representative timing.

## Plan source

[[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 8 — Evaluation and decision (continuous)]].
Phase 7 evidence:
[[docs/backlog/works/2026-12-09/ui-variant-release-isolation.md]].

## Design decisions

- Use the `labDebug` build for sessions; `standard` stays baseline until a
  decision is recorded.
- Keep records local and minimal. No participant, contact, field, or message
  content; no Firebase analytics.
- Treat privacy-copy correctness and accessibility as hard gates rather than
  weighted preferences.
- Keep the decision record and removal plan in the repository so losing
  variants can be deleted without losing the rationale.

## Validation

- Documentation only; no build impact.
- Cross-checked the task list against the current shipped flows and the
  screenshot matrices for Fields, Contacts, Summary, Connectors, and the
  filtered-empty state.

## Result summary

The evaluation can start as soon as participants and a device are available.
Until then, the variant work remains in the lab flavor and the production
binary ships baseline only.
