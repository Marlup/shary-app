# UI variant moderated evaluation

## Purpose

Choose the production UI variant with task evidence, not aesthetics. This pack
covers the moderated sessions, the local session record, the analysis, and the
decision/removal process. It does not contain participant data.

## Variants and build

- Build: `labDebug` (`:app:assembleLabDebug`) so the facilitator can switch
  variants from Settings.
- Variants: `BASELINE`, `LEDGER`, `CANVAS`, `CONSOLE`.
- Production candidate selection happens only after the lab sessions; the
  `standard` flavor remains baseline until a decision is recorded.
- No Firebase or network analytics. Session records stay local and contain no
  email, contact name, field value, tag, or message content.

## Participants and design

- 6–8 participants per variant is the target for directional evidence; fewer
  participants are acceptable for a qualitative first pass but must be labeled
  as such.
- Within-subject design with counterbalanced order (Latin square) so no variant
  always benefits from first-use learning.
- Each session: consent, demographic/experience form, four timed tasks, SEQ
  after each task, final preference ranking, SUS, short interview.
- Facilitator reads the same script for every participant and does not defend a
  variant during tasks.

## Task script

All tasks use seeded local data. Never use a participant's real contacts.

1. **Find a stored value** — “Find the value stored under *Work phone* for the
   contact *Ada Lovelace* and read it back.” Measures scanning, search, and row
   hierarchy.
2. **Add a contact** — “Add a new contact with the alias *Test Person*, the
   email `test.person@example.com`, and the tag *Work*.” Measures the primary
   creation flow, field clarity, and validation.
3. **Review and send** — “Select the field *Home address* for *Grace Hopper*,
   choose the cloud channel, and stop before confirming the send.” Measures
   privacy disclosure, recipient visibility, and disabled reasons.
4. **Inspect connector access** — “Open Connect, find the grant for *Claude
   Desktop*, and tell me whether it is active and when it was last used.”
   Measures status/audit legibility and policy copy.
5. **Recover from an empty result** — “Select the *Research* tag when no
   contact has it, then return to the full directory.” Measures empty-state
   clarity and filter recovery.

If a task cannot be completed, record the failure and move on after 3 minutes.
Do not coach unless the participant is blocked by a facilitator error.

## Metrics

| Metric | Collection |
|---|---|
| Task completion | Yes/no per task, with failure reason |
| Time on task | Milliseconds from “start” to completion/abandon |
| Errors | Wrong action, destructive misclick, or backtrack count |
| SEQ | 1–7 after each task (“How easy was this task?”) |
| SUS | 10-item SUS after all tasks |
| Preference | Rank all four variants after use |
| Qualitative | Short notes on confusion, trust, and density |

Primary decision signal: completion + time on the four core tasks. SEQ/SUS and
preference are secondary. Accessibility and privacy-copy correctness are hard
gates, not preferences.

## Local session record (no PII)

Store a JSON/CSV row in app-private storage or on the facilitator's offline
sheet with these fields only:

```text
session_id            random UUID, not derived from the participant
started_at            ISO-8601 minute precision
app_version           versionName + versionCode
build_flavor          standard | lab
build_type            debug | release
variant               baseline | ledger | canvas | console
task_order            counterbalanced order id (e.g. L-C-B-N)
task_id               1..5
elapsed_ms            integer
completed             true | false
failure_reason        empty | not_found | validation | navigation | other
seq                   1..7
sus_1..sus_10         1..5 or null
preference_rank       comma-separated variant order
device_class          phone | tablet | emulator
font_scale            e.g. 1.0, 1.3, 2.0
dark_mode             true | false
locale_language       e.g. en, es (no region if it identifies a person)
notes                 free text with no names, emails, or values
```

Do not record: participant name, email, phone, contact data, field values,
tokens, IP address, precise location, or free text copied from the vault.

## Analysis

1. Per variant, report completion rate and median time per task.
2. Compare variants pairwise with the same participant set; call out order
   effects and learning.
3. Report SEQ/SUS distributions, not just means.
4. Triage qualitative notes into: comprehension, trust/privacy, density,
   navigation, and visual polish.
5. Reject a variant if it fails a privacy/accessibility gate even when it wins
   on preference.

## Decision record

Create `docs/backlog/works/<date>/ui-variant-decision.md` with:

- chosen variant and date;
- participant count and design;
- per-task completion/time table;
- SEQ/SUS/preference summary;
- accessibility and privacy gate results;
- dissenting evidence and unresolved risks;
- explicit statement of what changes in `standard` and what is archived.

## Losing-variant removal plan

1. Keep the comparison PNGs and research notes under `docs/design/` for history.
2. Remove losing research layouts from `src/lab` only after the decision record
   is merged.
3. Keep `UiVariant` enum values until the selector and stored preferences are
   migrated; do not break existing debug selections.
4. If the winner is not baseline, promote its composables into the standard
   renderer set and move baseline to the lab or archive it.
5. Delete or archive tests, harness fixtures, and selector entries that only
   served losing variants; keep the guardrail and at least one lab variant until
   the next design cycle.
6. Update `docs/ai/CODEBASE_NAVIGATION.md`, the plan status, and the works index
   in the same patch.

## Current blockers

- Human participants and consent are required; none have been recruited.
- No device/emulator is attached, so timings would currently be JVM-only and
  are not representative.
- The local session record is specified but not implemented as a screen; do not
  add telemetry until the privacy review accepts the schema above.
