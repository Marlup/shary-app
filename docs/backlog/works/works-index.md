# Works Index

## 2026-12-09

1. **UI variant architecture — Phase 7 release isolation**
    Added `standard`/`lab` product flavors, a neutral `VariantRenderers`
    composition local, and per-flavor Hilt bindings. Research screens and their
    harness tests moved to `src/lab` / `src/testLab`; `labRelease` is disabled,
    and the standard release APK contains zero research variant classes.
    Standard tests run 442 cases, the lab suite 670, and the architecture
    guardrail now scans both source sets. Plan source:
    [[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 7 — Release isolation and modularization (2–4 days)]].
    See [[docs/backlog/works/2026-12-09/ui-variant-release-isolation.md]].

2. **UI variant architecture — Phase 8 evaluation preparation**
    Added the moderated evaluation pack: counterbalanced session design, five
    seeded tasks, completion/time/SEQ/SUS/preference metrics, a local no-PII
    session schema, privacy and accessibility hard gates, a decision record
    template, and a losing-variant removal plan. Blocked on participants,
    consent, and a device for representative timings. Plan source:
    [[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 8 — Evaluation and decision (continuous)]].
    See [[docs/backlog/works/2026-12-09/ui-variant-evaluation-prep.md]].

3. **UI variant architecture — chrome, dialogs, and header consistency**
    Replaced per-screen bottom bars with one fixed 60 dp variant-aware bar, added
    `VariantTheme` so Material dialogs, sheets, menus, snackbars, and top bars
    follow the selected palette, and made shared buttons/modal chrome theme-aware.
    Removed repeated Fields/Contacts/Requests kickers, compacted Connect to one
    title/status with a fixed capability description and non-zero attention
    counts, and wrapped the screenshot harness in the same theme. Standard suite
    443 tests, lab suite 671 tests, both green. Plan source:
    [[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Testing strategy]].
    See [[docs/backlog/works/2026-12-09/ui-variant-ui-consistency.md]].

4. **UI variant architecture — third screenshot review**
    Reworked the tag editor into a shared preview-first dialog, moved the Fields
    add/update editors onto `SharyModalScaffold` to match Add Contact, aligned
    Connect's background and borderless overflow trigger, disabled the Fields
    info entry point, moved Connect to the far right of the bottom bar, and gave
    every primary-tab overflow menu the same leading icons. Settings now starts
    with Preferences, places the UI variant lab directly below it as a normal
    section, keeps the remaining sections after it, and ends with Delete cloud
    account. Standard suite 443 tests, lab suite 671 tests, both green; 156
    screenshots regenerated. Plan source:
    [[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Testing strategy]].
    See [[docs/backlog/works/2026-12-09/ui-variant-third-review.md]].

## 2026-12-08

1. **UI variant architecture — Phase 2 Fields contract and host**
   Extracted the Fields screen behind a pure `FieldsUiState`/`FieldsAction`/
   `FieldsEffect` contract, added a presenter that owns transient state and
   routes to the existing ViewModel, and moved dialogs, snackbar/undo,
   biometrics, clipboard, navigation, and lifecycle into `FieldsHost`. The
   current production layout is now `BaselineFieldsScreen`, consuming only the
   contract. Added 24 JVM presenter/formatting tests; no business logic or
   visual redesign changed. Plan source:
   [[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 2 — Fields contract and presenter]].
   See [[docs/backlog/works/2026-12-08/ui-variant-phase-2.md]].

2. **UI variant architecture — Ledger/Canvas/Console Fields layouts**
   Implemented the three researched Fields directions as contract-only layouts:
   Ledger's paper register with monospaced values, Canvas's warm serif cards,
   and Console's dark command/action panels. Extended the contract with filter
   counts, row timestamps, and a cloud status label; wired all variants to
   `LocalUiVariant`. Added relative-age tests and updated state assertions.
   Plan source:
   [[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 4 — Fields variants]].
   See [[docs/backlog/works/2026-12-08/ui-variant-fields-layouts.md]].

3. **UI variant architecture — Contacts extraction**
   Extracted Contacts behind a neutral contract, presenter, and host while
   preserving the legacy double selection handoff (`cacheUsers` vs
   `persistSelectedUsers`), the contact-tag ViewModel, detail-delete selection
   rule, and suspend/nullable request recipients. The current layout is the
   BASELINE variant; added 29 JVM presenter/formatting tests. Plan source:
   [[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 5 — Contacts and Requests]].
   See [[docs/backlog/works/2026-12-08/ui-variant-contacts.md]].

4. **UI variant architecture — Requests extraction**
   Extracted Requests behind a neutral contract, presenter, and host while
   preserving mode-dependent selection (active received request vs outgoing
   draft), search/workflow reset, the inbox decision-receipt protocol, and the
   suspend/nullable response-review flow. The current layout is the BASELINE
   variant; added 34 JVM presenter tests. Plan source:
   [[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 5 — Contacts and Requests]].
   See [[docs/backlog/works/2026-12-08/ui-variant-requests.md]].

5. **UI variant architecture — Design system boundary**
   Added `core/designsystem` tokens, neutral `TagVisual`/chip, status badge, and
   surface-card primitives, with a single host-side domain adapter. Migrated all
   Fields variants off `core.domain` and hardened the guardrail accordingly.
   Compatibility wrappers keep Contacts/Requests/dialogs unchanged. Added 16
   design-system policy/adapter tests. Plan source:
   [[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 1 — Design system boundary]].
   See [[docs/backlog/works/2026-12-08/ui-variant-design-system.md]].

6. **UI variant architecture — Requests Ledger/Canvas/Console layouts**
   Added the three Requests renderers behind the existing contract: Ledger paper
   register, Canvas serif cards, and Console dark command panels, with shared
   status-tone mapping and variant routing in `RequestsHost`. Preserved both
   modes, status vocabulary, dock/shelf, cloud inbox, and match actions. Full
   suite green at 351 tests. Plan source:
   [[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 5 — Contacts and Requests]].
   See [[docs/backlog/works/2026-12-08/ui-variant-requests-layouts.md]].

7. **UI variant architecture — Contacts Ledger/Canvas/Console layouts**
   Added the three Contacts renderers behind the existing contract: paper
   register, serif cards with monograms, and dark command panels, wired through
   `ContactsHost`. Preserved search/filter/sort, selection, Edit/Duplicate
   parity, delete/send actions, and loading/empty behavior. Added 6 pure support
   tests; full suite green at 357 tests. Plan source:
   [[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 5 — Contacts and Requests]].
   See [[docs/backlog/works/2026-12-08/ui-variant-contacts-layouts.md]].

8. **UI variant architecture — Fields JVM screenshot and semantics harness**
   Added a test-only Robolectric 4.18.1 + Compose UI test harness that renders
   Baseline, Ledger, Canvas, and Console across seven deterministic Fields
   states and writes 28 PNGs under `app/build/reports/screenshots/fields/`.
   Added 24 semantics tests proving Add field, Cloud inbox, tag filter,
   selection toggle, clear selection, and sort-option selection dispatch the
   same `FieldsAction`s in every variant, plus a testing doc with commands,
   selector gaps, and Google Font/rendering limitations. No production file was
   edited. Plan source:
   [[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Testing strategy]].
   See [[docs/backlog/works/2026-12-08/ui-variant-screenshot-harness.md]].

9. **UI variant architecture — Summary/review variants**
   Extracted field-value and request-key review behind one neutral
   `SummaryUiState`/`SummaryAction`/`SummaryEffect` contract with presenters,
   hosts, and Ledger/Canvas/Console layouts. Preserved sensitive auto-prompt and
   relock, privacy disclosure, channel/recipient rules, Wi-Fi/owner guards,
   email handoff, cloud receipts/retries, and response routing. Added 39 tests.
   Plan source:
   [[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 6 — Summary, Settings, Connectors, Auth]].
   See [[docs/backlog/works/2026-12-08/ui-variant-summary.md]].

10. **UI variant architecture — Contacts/Requests screenshot harness**
    Extended the JVM harness to Contacts and Requests: 84 deterministic
    screenshots across three features and four variants, 40 new semantics tests,
    shared capture core, and committed comparison PNGs. Also fixed the Console
    Requests `SENT` tab's collapsed touch bounds. Plan source:
    [[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Testing strategy]].
    See [[docs/backlog/works/2026-12-08/ui-variant-contacts-requests-harness.md]].

11. **UI variant architecture — Settings variants**
    Added a host + pure immutable-state boundary for Settings and Ledger/Canvas/
    Console layouts. Preserved every preference, dialog, launcher, and the
    debug variant lab, which is injected as a slot in all variants. Added 18
    presenter/formatting tests. Plan source:
    [[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 6 — Summary, Settings, Connectors, Auth]].
    See [[docs/backlog/works/2026-12-08/ui-variant-settings.md]].

12. **UI variant architecture — Connectors variants**
    Added a neutral connector contract, presenter, policy projection, host, and
    Ledger/Canvas/Console layouts while preserving grant/audit rules, capability
    behavior, and the MCP dialogs. Added 24 tests and kept the legacy
    `ConnectorsContent` instrumented-test shim compiling. Plan source:
    [[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 6 — Summary, Settings, Connectors, Auth]].
    See [[docs/backlog/works/2026-12-08/ui-variant-connectors.md]].

13. **UI variant architecture — Auth variants**
    Added hosts, neutral state/actions, and Ledger/Canvas/Console layouts for
    Login and Logup while leaving authentication, credential unlock, validation,
    and navigation behavior untouched. Consolidated the duplicated auth visual
    primitives into one shared package per variant and added 15 presenter/chrome
    tests. Plan source:
    [[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 6 — Summary, Settings, Connectors, Auth]].
    See [[docs/backlog/works/2026-12-08/ui-variant-auth.md]].

14. **UI variant architecture — remaining-screens screenshot harness**
    Extended the JVM harness to Summary field and request review, Settings,
    Connectors, Login, and Logup: 72 deterministic screenshots across six
    sections and four variants, 24 screenshot matrix tests plus 112 semantics
    tests, and committed comparison PNGs. Fixtures reuse the real Summary
    privacy copy, Settings presenter, and Connector formatters; all selector
    gaps (no error slots, baseline local password toggle, hardcoded Settings
    surfaces under the dark scheme) are documented. Full suite green at 665
    tests. Plan source:
    [[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Testing strategy]].
    See [[docs/backlog/works/2026-12-08/ui-variant-remaining-screens-harness.md]].

15. **UI variant architecture — release isolation design**
    Wrote the Phase 7 options analysis and recommended a `standard`/`lab`
    flavor split with a debug-only lab, a per-screen `VariantRenderers`
    composition local, research variants in `src/lab`, and the variant test
    suites in `testLab`. Documents the file/source-set layout, Gradle changes,
    compatibility task for existing commands, risks, and the binary/startup
    validation plan. Plan source:
    [[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Phase 7 — Release isolation and modularization (2–4 days)]].
    See [[docs/backlog/works/2026-12-08/ui-variant-release-isolation-design.md]].

16. **UI variant architecture — manual screenshot review fixes**
    Fixed the first screenshot review: Canvas skeletons now show placeholder
    rows instead of blank cards, filtered-empty lists bypass the skeleton in
    every variant, auth labels no longer overlap in captures (the clock now
    advances 35 frames), and Canvas spacing was compacted across all screens.
    Added four contract/presenter tests and regenerated all 156 PNGs; suite is
    669 tests green. Plan source:
    [[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Testing strategy]].
    See [[docs/backlog/works/2026-12-08/ui-variant-screenshot-review-fixes.md]].

## 2026-12-07

1. **UI variant architecture — Phase 1 foundation**
   Added the neutral `core/variants` contract (BASELINE/Ledger/Canvas/Console),
   a DataStore-backed selection repository with its own Hilt module, a tested
   release policy that forces BASELINE outside debug, a debug-only Settings
   switcher, and a `LocalUiVariant` provider at the app boundary. Added JVM tests
   for storage/policy and a source-scanning architecture guardrail. Build passes;
   no feature screen changes yet. Plan source:
   [[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md]]. See
   [[docs/backlog/works/2026-12-07/ui-variant-phase-1.md]].

2. **UI variant architecture phased plan**
   Defined a phased architecture for runtime frontend variants without
   duplicating business logic: per-screen state/action contracts, presenter and
   host boundaries, variant layout packages, design-system extraction, Konsist
   dependency rules, debug-only selection, release isolation, and evaluation
   gates. The current UI becomes the baseline alongside Ledger, Canvas, and
   Console. Plan source:
   [[docs/backlog/orders_draft/2026-12-07/raw-order-ui-variant-architecture.md]].
   See
   [[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md]].

3. **Full-app design extension for proposals 6–8**
   Extended Ledger, Canvas, and Console from the six Fields states to eighteen
   states each by adding twelve screens: sign in, contacts, contact detail,
   requests, request detail, add request, share review, send receipt, settings,
   connectors, matching dialog, and cloud inbox. Extracted each direction's
   stylesheet into shared assets, added full-app links and coverage to the index,
   and recorded a phased Compose implementation order. All six pages were
   rendered and checked with headless Chrome. Plan source:
   [[docs/backlog/orders_draft/2026-12-07/raw-order-full-app-design-extension.md]].
   See
   [[docs/backlog/works/2026-12-07/full-app-design-extension.md]].

4. **Dependency updates to the latest compatible stable stack**
   Upgraded Compose BOM 2026.12, Material 3 1.5, Firebase 35.2, Kotlin 2.4.21,
   AndroidX, Hilt 2.61, OkHttp, Ktor, protobuf, and related libraries, and moved
   compileSdk to 37.1. Consolidated Firebase on the BOM, migrated the removed
   Material 3 `ExposedDropdownMenu`, and replaced `kotlinOptions`. Debug build
   and all JVM tests pass. AGP 9.5 and Kotlin 2.5 are blocked by the built-in
   Kotlin migration and Hilt metadata respectively. Plan source:
   [[docs/backlog/orders_draft/2026-12-07/raw-order-update-packages.md]]. See
   [[docs/backlog/works/2026-12-07/dependency-updates.md]].

5. **Fields UI proposals 6–8 and baseline comparison**
   Committed the pending IDE-config cleanup, ignored local agent/Python tool
   folders, and created `frontend-design-proposals-6-7-8`. Captured the current
   Fields flow on a real API 35 build (list, empty, add, detail, search,
   selection) and produced three standalone HTML directions — Ledger, Canvas,
   and Console — plus a scored comparison index. Canvas is the recommended
   base (30/35), with monospaced values and explicit selection labels borrowed
   from the other directions. Plan source:
   [[docs/backlog/orders_draft/2026-12-07/raw-order-fields-ui-comparison.md]].
   See
   [[docs/backlog/works/2026-12-07/fields-ui-comparison-proposals-6-7-8.md]].

## 2026-11-29

1. **L6 local close-out: KDF migration and recovery-secret rotation**
   Committed the accumulated Android and backend L6 slices, added a resumable
   vault KDF v1 → v2 migration that preserves request delivery metadata and
   workflow drafts, and added a Settings recovery-secret rotation flow backed by
   the existing `/v2/identity/recover` endpoint. Added migration and rotation
   tests; Android compile, full JVM tests, and lint pass, and the backend suite
   remains green. Plan source:
   [[docs/backlog/works/2026-11-05/current-state-and-line-focus-order.md]] → now
   queue item 1. See
   [[docs/backlog/works/2026-11-29/l6-finish-local-gaps.md]].

2. **Consolidate Shary repositories under one project container**
   Found the existing `workspace-repos\main_work\shary-project` container with
   the backend, frontend, and web widget, and moved the Android repository into
   it as `shary-app`. Updated the canonical repository paths and regenerated the
   session-init manifest. Verified the moved Git history, the old path removal,
   and `:app:compileDebugKotlin` from the new location. See
   [[docs/backlog/works/2026-11-29/consolidate-shary-repositories.md]].

3. **Budget preview by service and user scale**
   Produced a per-service monthly budget model for the current Cloud Run,
   Firestore, Auth, Hosting, App Check, Scheduler, Logging, Artifact Registry,
   Secret Manager, and Cloud Build stack, with scenarios from local development
   through 250,000 users. Cloud cost stays near EUR 0 through public launch,
   about EUR 39/month at 25,000 users, and about EUR 306/month at 100,000;
   support, legal, and founder time dominate. Added hard-cap ceilings, breakeven
   sensitivity, one-time launch costs, and budget-alert gates. See
   [[docs/backlog/works/2026-11-29/budget-preview-by-service.md]].

## 2026-11-05

1. **Current state registered + local-first Line focus order**
   Recorded the repository state (`feature/vault-export-import`, commit `b0c07d2`, pushed to `shary-app`), the status of all eight Lines, and the remaining gaps. Defined a local-first focus order: L6 Security & Identity, L4 Monetization & Entitlements, L2 Privacy & Data Governance, L3 Consumer Contracts & Store Compliance, L5 Reliability & Continuity, L8 Support/Growth/Analytics, L7 Trust/Brand/Risk, L1 Entity & Payments. Lines that need no third party come first; legal, Play, GCP, trademark, insurance, reviewer, and interview work stays deferred. See [[docs/backlog/works/2026-11-05/current-state-and-line-focus-order.md]].

2. **L6 email-verified account erasure**
   Added backend `POST /v2/identity/erase` requiring a verified-email Firebase token and explicit confirmation; it deletes identity, relay, MCP owner records, and Firebase Auth, with idempotency and a 5/60s rate limit. Added Android Settings → Delete cloud account with destructive confirmation and session clearing. All 24 backend tests and the full Android JVM suite pass; a public web deletion link and offline recovery rotation remain. See [[docs/backlog/works/2026-11-05/l6-account-erasure.md]].

3. **L6 backend concurrency hardening (Option B)**
   Converted rate-limit counters, upload deduplication, identity-rotation nonce consumption, and request-decision finalization to Firestore transactions. Upload dedup now uses a deterministic verification-derived document ID with a legacy live-document compatibility query; expired documents can be replaced. Added an optimistic-conflict fake and two-thread tests for all four paths. Backend suite passes 41 tests; the concurrency suite is stable across five runs. No Android, GCP, or deployment changes. Plan source: [[docs/backlog/works/2026-10-31/lines/L6-security-and-identity/phase-1-identity-adr.md#7.6 Tests]] -> rate-limit/concurrency tests. See [[docs/backlog/works/2026-11-05/l6-backend-concurrency-hardening.md]].

4. **L6 local and ADR-gated hardening batch**
   Added a 12-character passphrase policy, vault KDF versioning with 600k PBKDF2 for new local vaults while freezing identity derivation, HKDF envelope v2 with legacy decrypt, recovery-secret generation/storage/verifier plus a `/v2/identity/recover` endpoint, erasure Auth-delete retry/outbox, App Check client/backend code behind off/monitor/enforce, a public web deletion page with Hosting rewrites, and Privacy Policy/Data Safety deletion drafts. Backend suite passes 60 tests; Android compile, full JVM tests, and lint pass. Existing-user KDF migration, recovery UI, App Check console enforcement, and deployment remain. Plan source: [[docs/backlog/works/2026-10-31/lines/L6-security-and-identity/phase-1-identity-adr.md#7. Implementation outline]] -> sections 7.1–7.6. See [[docs/backlog/works/2026-11-05/l6-local-and-adr-hardening.md]].

## 2026-11-02

1. **Zero-cost continuation: readiness checker, reviewer RFP, trademark record**
   Continued the repo-side zero-cost slice while keeping all GCP and external cost-bearing actions deferred. Added a read-only `tools/ops/verify-gcp-readiness.ps1` checker with a local README and script-catalog entry; it verifies the active gcloud account, Firestore location/edition, PITR, backup schedule and backups, scheduler cleanup state/target, and the seven MCP TTL policies without mutating anything. Added the independent security-review RFP for L6 and the trademark search record template for L7. The read-only check confirms location `europe-southwest1`, edition `STANDARD`, and all seven TTL policies enabled; PITR is disabled, no backup schedule exists, and the cleanup scheduler is paused. No cloud mutation, external contact, or purchase was made. See [[docs/backlog/works/2026-11-02/phase-1-continuation.md]].

2. **Encrypted vault export/import**
   Added a Settings flow to export and import a portable `.sharyvault` file for fields, contacts, requests, tags, and safe preferences. The payload is encrypted with PBKDF2-HMAC-SHA256 at 600k iterations and AES-256-GCM in a versioned authenticated container; import is additive and skips duplicate keys, emails, request IDs, and tag names. Credentials, MCP tokens/grants/devices, connector state, workflow drafts, remembered email, and cloud ciphertext are excluded. Added cipher, payload, and manager tests; the full JVM suite and lint pass. Manual SAF device verification is pending. See [[docs/backlog/works/2026-11-02/vault-export-import.md]].

## 2026-10-31

1. **Lines of refinement: eight independent viability workstreams**
   Split the 13 Section 8 suggestions from the business/monetization draft into eight independently developable Lines: entity/payments, privacy/data governance, consumer contracts/store compliance, monetization/entitlements, reliability/continuity, security/identity, trust/brand/risk transfer, and support/growth/analytics. Each Line has bounded ownership, explicit exclusions, 8-13 evidence-backed validation criteria, a Line Integrity Suite sign-off, and a 3-4 phase plan to an operable launch gate. Added a cross-line register for shared components and the only forced sequencing, and applied the Phase 1 decisions: S.L. in Madrid, Spain-first, MCP included in Plus with a hard cap (overage deferred to v1.1), lean external budget, Android-only MVP, and single-owner adjustments including a named trustee and realistic SLAs. Plan source: [[docs/backlog/works/2026-08-30/business-and-monetization-draft.md#8. Other aspects I suggest you are missing]]. See [[docs/backlog/works/2026-10-31/lines-of-refinement.md]] and [[docs/backlog/works/2026-10-31/lines/README.md]].

2. **Phase 1 execution: code-verified findings and eight workbooks**
   Executed Phase 1 across all eight Lines: produced the entity/tax/merchant checklist, data map and ROPA delta, ToS/store gap review, tier/pricing/economics freeze, backup/TTL/monitoring runbook, identity ADR, trademark/insurance/disclosure/accessibility workbook, and support/SLA/analytics/growth workbook. Code review surfaced material findings: Android Auto Backup is enabled with incomplete exclusions, so vault ciphertext and plaintext contacts/settings can leave the device; there is no in-app account deletion or full vault export; cloud identity deletion still requires the lost signing key; PBKDF2 is 200k with no KDF version; ECDH uses the shared secret without HKDF; rate-limit/dedup checks are non-atomic; backups, PITR, TTL policies, and alerts are console-only; the ToS still references the closed EU ODR platform. Added SC13 and G11 for the Android backup decision. See [[docs/backlog/works/2026-10-31/phase-1-execution.md]] and the Phase 1 workbooks under [[docs/backlog/works/2026-10-31/lines/README.md]].

3. **Deferred infrastructure runbook + Android backup fail-closed**
   Documented every deferred GCP/external action with exact `gcloud` commands, costs, third parties, prerequisites, triggers, and evidence requirements in `deferred-actions.md`. Read-only checks confirmed Firestore is in `europe-southwest1`, no backups are listed, and the `cleanup-expired-payloads` scheduler is paused; no cloud mutation was run. Applied the zero-cost repo-side hardening: `allowBackup="false"`, all-domain exclusions in `backup_rules.xml` and `data_extraction_rules.xml`, and a new `BackupPolicyTest` that passes; the merged manifest reports `allowBackup="false"`. See [[docs/backlog/works/2026-10-31/deferred-actions.md]] and [[docs/backlog/orders_draft/2026-10-31/raw-order-defer-infra-continue-our-side.md]].

## 2026-09-04

1. **Detail-dialog metadata refinement + send-flow workflow fix**
   Added `SharyModalMetaItem`/`SharyModalMetaRow` core components with container + label styling, applied across Field/Contact/Request detail dialogs; fixed the Contact-detail → Fields send-flow cache clobber (`persistSelectedUsers` from the synchronous selection source), renamed the flow wording User → Contact, and turned the icon-only review button into a labeled full-width "Review & send" CTA. See [[docs/backlog/works/2026-09-04/detail-metadata-send-flow-fix.md]].

2. **Unify Contacts/Requests with the Fields aesthetic + Contact grouping tags**
   Brought the Fields revised-prototype treatment to Contacts and Requests (full-width search, labeled full-width idle bottom buttons), and added a dedicated seeded Contact grouping-tag feature (Friends/Colleagues/Family/Vendor/Unknown) with Name/Tag/Added sort, tag chip on the contact card, editor tag selector, and detail quick-edit. Loading skeleton intentionally skipped for Contacts/Requests because they load synchronously from local DataStore. See [[docs/backlog/works/2026-09-04/unify-contacts-requests-fields-aesthetic.md]].

## 2026-08-30

1. **Fundamentals tutorial, legal drafts & account-recovery decision**
   Produced a plain-language tutorial of key audit terms (password-derived identity, Privacy Policy/ToS/ROPA/DPA/DPIA, non-transient backup, erasure-when-keys-lost, rate-limit/dedup atomicity, and the P1–P4 phase terms), drafted working Privacy Policy, ToS, and ROPA templates (marked for lawyer review), and evaluated account-recovery options with scoring — recommending option C (email-verified erase + offline-secret rotate). Recorded decisions: no Madrid asesor retained yet; drafts are working templates. See [[docs/backlog/works/2026-08-30/fundamentals-tutorial.md]], [[docs/backlog/works/2026-08-30/privacy-policy-draft.md]], [[docs/backlog/works/2026-08-30/terms-of-service-draft.md]], [[docs/backlog/works/2026-08-30/ropa-draft.md]], [[docs/backlog/works/2026-08-30/account-recovery-options.md]].
2. **Security & compliance audit (v1) + remediation plan**
   Evidence-based audit of `sharydemo` and `shary-backend` against the business draft as requirements, scored on a 9-point Security & Compliance Readiness scale. Result: overall 4.3/9 (Fragile) — Security 6.0, Compliance 3.25, Reliability 3.4. Top findings: password-derived identity (PBKDF2 200k) is the dominant risk; no privacy/ToS/ROPA/DPA/DPIA artifacts; no backup of non-transient data; no identity erasure when keys are lost; no tier/monetization enforcement. A phased remediation plan (P0 legal floor → P1 reliability → P2 security → P3 monetization → P4 hardening) targets Strong (7+). See [[docs/backlog/works/2026-08-30/security-compliance-audit.md]] and [[docs/backlog/works/2026-08-30/remediation-plan.md]].
2. **Business, monetization & continuity draft (v1)**
   Produced a complete planning draft for Shary: freemium-subscription monetization with a usage-based MCP add-on (anchored to Obsidian, Bitwarden, Standard Notes, 1Password, Proton, Claude/OpenAI), pros/cons of each model, Spain/Madrid legal framework (GDPR, LOPDGDD 3/2018, LSSI-CE 34/2002, TRLGDCU 1/2007, TRLC 1/2020), company-type recommendation (S.L.), minimal vs advanced launch checklist, hard-frozen per-tier limits and data-usage rules, a cost model for 1/100/1k/10k/100k/1M users, critical cloud-infrastructure maintenance items, additional aspects, and five continuity/termination protocols (outage, breach, solvent wind-down, insolvency, key compromise). See [[docs/backlog/works/2026-08-30/business-and-monetization-draft.md]].

## 2026-07-23

1. **UI/UX Phase 2C Request detail and Add Request migration**
   Migrated Request detail and requested-field drafting onto the adaptive modal scaffold; added truthful Received/Sent status, dual timestamps, requester/recipient disclosure, complete fields, match progress, channel and per-recipient outcomes, a pending-received Match action, saveable dirty drafts, typed outcome handling, and IME submission. All 191 JVM tests, lint with zero errors, both APK assemblies, 12 focused device tests, and the complete 50-test API 37 instrumentation suite pass. Plan source: [[docs/backlog/works/2026-07-17/application-ui-ux-deep-sweep-and-rework-plan.md#Recommended implementation plan]] -> Phase 2 item 2, Request detail/Add Request. See [[docs/backlog/works/2026-07-23/ui-ux-phase-2c-request-detail-add-request.md]].
2. **UI/UX Phase 2B Contact detail and editor migration**
   Migrated ordinary Contact detail and add/copy/update editing onto the adaptive modal scaffold; added stable email-keyed detail state, truthful local metadata, Edit/Copy/Create similar/confirmed Delete with Undo, a separate guided send CTA, saveable drafts, IME actions, dirty-dismiss protection, and focused regression coverage. All 188 JVM tests, lint with zero errors, both APK assemblies, 10 focused device tests, and the complete 45-test API 37 instrumentation suite pass. Plan source: [[docs/backlog/works/2026-07-17/application-ui-ux-deep-sweep-and-rework-plan.md#Recommended implementation plan]] -> Phase 2 item 2, Contact detail/editor. See [[docs/backlog/works/2026-07-23/ui-ux-phase-2b-contact-detail-editor.md]].
3. **Checkpoint review policy synchronization**
   Clarified the user-added mandatory index-first checkpoint rule, mirrored it in the AI retrieval guide, refreshed the session-init manifest, and immediately exercised the new retrieval order before continuing Phase 2. Session-init passes. See [[docs/backlog/works/2026-07-23/checkpoint-review-policy-sync.md]].
4. **UI/UX Phase 2A adaptive modal scaffold**
   Added one reusable full-screen/sheet/dialog scaffold with width-and-complexity routing, explicit Close/Back navigation, independent scrolling and sticky actions, typed operation feedback, dirty-dismiss protection, large-font action stacking, and confirmed destructive actions. All 188 JVM tests, Android-test compilation, lint with zero errors, and both APK assemblies pass; device execution is pending because no emulator is connected, and a concurrent unrelated `AGENTS.md` checksum change was left untouched. Plan source: [[docs/backlog/works/2026-07-17/application-ui-ux-deep-sweep-and-rework-plan.md#Recommended implementation plan]] -> Phase 2 item 1. See [[docs/backlog/works/2026-07-23/ui-ux-phase-2a-adaptive-modal-scaffold.md]].

## 2026-07-20

1. **UI/UX Phase 1E Request and response delivery history**
   Persisted cloud channel, timestamp, and per-recipient results for every terminal outgoing-Request and received-response attempt; restored receipts by stable Request ID for failed-only retry after review recreation; and labelled partial/failed history truthfully. All 178 JVM tests, lint with zero errors, both APK assemblies, and the complete 38-test API 37 instrumentation suite pass. Plan source: [[docs/backlog/works/2026-07-17/application-ui-ux-deep-sweep-and-rework-plan.md#Recommended implementation plan]] -> Phase 1 item 4. See [[docs/backlog/works/2026-07-20/ui-ux-phase-1e-request-delivery-history.md]].
2. **UI/UX Phase 1F lifecycle-independent clipboard and draft recovery**
   Moved Field/Contact clipboard expiry to process ownership with sensitive metadata and safe ownership-token clearing, then added encrypted, owner-scoped outgoing/response workflow identity snapshots and stable Request review routing for recovery after process death and re-authentication. All 185 JVM tests, lint with zero errors, both APK assemblies, and the complete 38-test API 37 instrumentation suite pass. Plan source: [[docs/backlog/works/2026-07-17/application-ui-ux-deep-sweep-and-rework-plan.md#Recommended implementation plan]] -> Phase 1 items 2 and 5 plus the process-recreation exit gate. See [[docs/backlog/works/2026-07-20/ui-ux-phase-1f-clipboard-and-draft-recovery.md]].

## 2026-07-19

1. **UI/UX Phase 1A Field editor persistence outcomes**
   Added typed `Idle`/`Saving`/`Saved`/`Failed` editor state, synchronous duplicate-submit protection, owner-controlled dismissal, and failure-preserving drafts for Field add/copy/update/recovery. The complete JVM, lint, package, and 31-test API 37 instrumentation gates pass. Plan source: [[docs/backlog/works/2026-07-17/application-ui-ux-deep-sweep-and-rework-plan.md#Recommended implementation plan]] -> Phase 1 item 3. See [[docs/backlog/works/2026-07-19/ui-ux-phase-1a-field-editor-outcomes.md]].
2. **UI/UX Phase 1B Contact editor identity and outcomes**
   Replaced email-edit upsert with an atomic original-email update contract, added collision/not-found outcomes, and made Contact add/copy/update sheets wait for typed persistence results while preserving failed drafts. The complete JVM, lint, package, and 34-test API 37 instrumentation gates pass. Plan source: [[docs/backlog/works/2026-07-17/application-ui-ux-deep-sweep-and-rework-plan.md#Recommended implementation plan]] -> Phase 1 items 1 and 3. See [[docs/backlog/works/2026-07-19/ui-ux-phase-1b-contact-editor-outcomes.md]].
3. **UI/UX Phase 1C Request draft outcomes and identity**
   Added explicit Added/Duplicate/Invalid requested-key outcomes, retained the editor and draft on rejected input, and replaced filtered-list detail indexes with stable Request IDs and keyed list identity. The complete JVM, lint, package, and 37-test API 37 instrumentation gates pass. Plan source: [[docs/backlog/works/2026-07-17/application-ui-ux-deep-sweep-and-rework-plan.md#Recommended implementation plan]] -> Phase 1 items 1 and 3. See [[docs/backlog/works/2026-07-19/ui-ux-phase-1c-request-draft-outcomes-and-identity.md]].
4. **UI/UX Phase 1D tag operation outcomes**
   Added shared tag-name validation, atomic typed create/rename outcomes, failure-preserving editor state, and persisted-success-only compact selection. The complete JVM, lint, package, and 38-test API 37 instrumentation gates pass. Plan source: [[docs/backlog/works/2026-07-17/application-ui-ux-deep-sweep-and-rework-plan.md#Recommended implementation plan]] -> Phase 1 item 3. See [[docs/backlog/works/2026-07-19/ui-ux-phase-1d-tag-operation-outcomes.md]].

## 2026-07-18

1. **Application UI/UX audit continuation handoff**
   Saved a resume-ready checkpoint with the current dirty-worktree boundary, unresolved P0 findings, exact Slice 0A–0C order, validation baseline, and restart commands. Plan source: [[docs/backlog/works/2026-07-17/application-ui-ux-deep-sweep-and-rework-plan.md#Recommended implementation plan]] -> Phase 0. See [[docs/backlog/works/2026-07-18/application-ui-ux-audit-handoff.md]].
2. **UI/UX Slice 0A progress and agent navigation**
   Completed the Slice 0A code changes: API-safe matching history, typed inline task validation, dependency-free injected tag rendering, a zero-error lint gate, and a debug-only emulator cleartext exception with release disabled. Added a curated task-to-code map plus module and Compose-scoped `AGENTS.md` guidance, and passed the complete 27-test instrumentation suite on API 37; the Slice 0A exit gate remains open only for API 26 execution because that system image is not installed. Plan source: [[docs/backlog/works/2026-07-17/application-ui-ux-deep-sweep-and-rework-plan.md#Recommended implementation plan]] -> Phase 0 items 1 and 5, plus the task-validation part of item 6; [[docs/backlog/works/2026-07-18/application-ui-ux-audit-handoff.md#Slice 0A — restore static and device gates]] -> items 1-5. See [[docs/backlog/works/2026-07-18/ui-ux-slice-0a-and-agent-navigation.md]].
3. **UI/UX Slice 0B session and request-state isolation**
   Added atomic process-local account teardown, stable request identity, authenticated requester binding, and separate received-response/outgoing-request workflows with focused regression coverage. Response routing now fails closed on identity mismatch and immutable same-ID retries cannot reopen completed requests; device-global persisted stores remain an explicit owner-policy migration residual. Plan source: [[docs/backlog/works/2026-07-17/application-ui-ux-deep-sweep-and-rework-plan.md#Recommended implementation plan]] -> Phase 0 items 2-3; [[docs/backlog/works/2026-07-18/application-ui-ux-audit-handoff.md#Slice 0B — isolate session and request-response state]] -> items 1-4. See [[docs/backlog/works/2026-07-18/ui-ux-slice-0b-session-and-request-state.md]].
4. **UI/UX Slice 0C truthful delivery and email cleanup**
   Added complete recipient and channel disclosure, idempotent cloud Send and inbox Accept/Reject claims, terminal per-recipient `Sent`/`Partial`/`Failed` receipts, failed-only retry, and a truthful Android share-sheet handoff with scoped 24-hour attachment cleanup plus next-start sweeping. All available JVM, Android-source, lint, and packaging gates passed; live instrumentation remains pending because no device is connected. Plan source: [[docs/backlog/works/2026-07-17/application-ui-ux-deep-sweep-and-rework-plan.md#Recommended implementation plan]] -> Phase 0 item 4 and Phase 1 items 2, 4, and 5; [[docs/backlog/works/2026-07-18/application-ui-ux-audit-handoff.md#Slice 0C — truthful, idempotent review and send behavior]] -> items 1-4. See [[docs/backlog/works/2026-07-18/ui-ux-slice-0c-truthful-delivery-and-email-cleanup.md]].

## 2026-07-17

1. **Application UI/UX deep sweep and rework plan**
   Audited Fields, Contacts, Requests, details/editors, matching, send review, navigation, accessibility, and performance; separated stop-the-line correctness/privacy defects from visual redesign and defined a phased, testable rework backlog. Plan source: [[docs/backlog/works/2026-07-17/application-ui-ux-deep-sweep-and-rework-plan.md]].

## 2026-07-15

1. **Fields revised prototype implementation**
   Replaced the title band with a search-and-overflow toolbar, made tag filters directly scrollable while sort stays fixed, and brought the field card and bottom actions in line with the approved prototype. See [[docs/backlog/works/2026-07-15/fields-revised-prototype-implementation.md]].
2. **Fields card compaction correction**
   Made key, value, selection, and metadata geometry fixed and ellipsized, while reducing and strengthening the static Key control. See [[docs/backlog/works/2026-07-15/fields-revised-prototype-implementation.md#Follow-up card compaction]].
1. **Compose preview catalog**
   Added live Android Studio previews for the representative Fields, Contacts, Requests, cloud, search, and navigation states. See [[docs/backlog/works/2026-07-15/compose-preview-catalog.md]].

## 2026-07-13

1. **Selection dock icon controls**
   Standardized fixed-size deselect and delete icon buttons for every shared command dock, removing selection counts from the deselect action. See [[docs/backlog/works/2026-07-13/selection-dock-icon-controls.md]].
2. **Field send-flow exit crash fix**
   Removed the invalid non-null CTA assertion during the `Fields` command-dock exit transition, so clearing the final selection no longer crashes. See [[docs/backlog/works/2026-07-13/field-send-flow-exit-crash-fix.md]].
2. **Guided field and user send-flow implementation**
   Implemented visible `Select Users` and `Select Fields` CTAs for the missing selection, preserved the review/send confirmation path once both sides are selected, and added direct CTA-state unit tests. Plan source: `[[docs/backlog/works/2026-07-04/guided-fields-users-review-flow-plan.md#Recommended implementation plan]]`.

## 2026-07-11

1. **Unified primary-screen controls and permanent search**
   Added adaptive permanent-search toolbars, stable ellipsized buttons, right-aligned bottom actions, consistent icon selection docks, request metadata filtering, and compact field-selector tag creation across Fields, Contacts, and Requests. Plan source: `[[docs/backlog/works/2026-07-11/unified-section-controls-plan.md#Implementation plan]]`.

## 2026-07-05

1. **Android native UI testing stack and diagnosis plan**
   Confirmed Compose UI Testing was already installed, added UI Automator plus a launcher smoke test, documented how to use both native Android UI tools, and defined a focused diagnosis-and-test plan for improving Shary UI and UX.
2. **Fields toolbar tuning and cloud-action contrast pass**
   Added tuneable shared button sizing for the compact Fields controls, replaced the cloud inbox affordance with a stronger-contrast CloudDownload action, and separated the bottom controls so the + button stays truly centered.
3. **Field command dock icon buttons**
   Added an icon-only visual mode to the shared dock, switched only FieldScreen to that compact treatment, and removed visible delete text while keeping explicit action semantics.
4. **Secure field types, session timeout, and startup loading**
   Implements task and sensitive field types, protected local/MCP access, five-minute background session closure, progressive post-login loading, and a development-only element/action map.

## 2026-07-04

1. **Connect tab, MCP master toggle, and shared accessibility correction batch**
   Added a dedicated `Connect` tab for assistant connectors, moved MCP management out of Settings, made MCP capability default to disabled with coordinator/work gating, and applied the shared top-bar/action-row/accessibility fixes across Fields, Users, Requests, and Connect. Plan source: `[[docs/backlog/works/2026-07-04/inbox-fromuser-accessibility-ui-correction-plan.md]]`.
2. **Inbox image review and Fields header compaction**
   Reviewed the corrected `inbox-fromuser` mockups, confirmed the implemented `Connect` tab order already matched the requested second-slot placement, then compacted the `Fields` header by moving field counts into overflow statistics and shortening the cloud-status strip. Plan source: `[[docs/backlog/works/2026-07-04/inbox-fromuser-accessibility-ui-correction-plan.md]]`.
3. **Fields single-row controls and compact editor pass**
   Collapsed the `Fields` screen into one compact control row, moved the add action to the bottom center, renamed `Fields info`, and simplified the add/update field sheet around default text fields with compact top-row type/tag selectors. Plan source: `[[docs/backlog/works/2026-07-04/inbox-fromuser-accessibility-ui-correction-plan.md]]`.
4. **Agent spec rework and module/script awareness**
   Reworked the repo's agent-facing documentation by adding a repo-specific retrieval layer, application-module awareness docs, and script contracts that keep general governance in Enhanced-BRAIN while making `sharydemo` easier to operate through direct Markdown retrieval.
5. **Fields bottom-toolbar button reorder**
   Moved the `Fields` cloud action to the left of the bottom add button, moved the search lens to the right, and shortened the add action label to `+`.
6. **Guided Fields and Users review-flow plan**
   Evaluated the current cached-selection review flow, proposed explicit next-step CTA variants for `Fields` and `Users`, and recommended a low-risk guided path that improves first-use clarity without replacing the existing send/review architecture.

## 2026-06-28

1. **Typed email fields and MCP type discovery**
   Added a canonical field-type registry, email field UX, immediate MCP type listing, and typed direct/batch writes with working alias and tag persistence across Android and the remote backend.
2. **Shary app intention and capabilities docs**
   Added executive and technical product overviews that explain Shary's
   purpose, supported capabilities, current architecture, and cloud-first MCP
   product boundary from the main docs tree.

## 2026-06-27

1. **Cloud-only MCP readaptation and legacy local-flow archive**
   Reworked the Android Settings MCP flow around cloud OAuth vault grants,
   auto-revoked deprecated local connectors, archived superseded local/desktop
   MCP docs and protocol assets, and aligned backend public docs to the same
   supported path.
## 2026-06-26

1. **OAuth MCP continuation readiness review**
   Resumed the June 21 public OAuth / multi-vault MCP checkpoint, validated the
   Android and isolated backend MCP worktrees, and reduced the remaining path
   to a single external Play App Signing certificate blocker. Plan source:
   `[[docs/backlog/works/2026-06-21/public-oauth-multi-vault-mcp-implementation.md#Deployment prerequisites]]`.
2. **Debug certificate remote OAuth test path**
   Confirmed the test-only workaround for the public OAuth / MCP flow by
   passing the read-only backend preflight with the explicit debug-certificate
   allowance, avoiding any cloud mutation or deployment. Plan source:
   `[[docs/backlog/works/2026-06-21/public-oauth-multi-vault-mcp-implementation.md#Deployment prerequisites]]`.

## 2026-06-21

1. **Public OAuth multi-vault MCP implementation**
   Implemented the no-ADB production path for Codex and Claude with OAuth
   PKCE, owner-selected vault grants, encrypted cloud operations, Android
   app-link/QR approval, FCM/WorkManager execution, per-write device
   confirmation, renewal/revocation, and multi-owner vault attachment.

## 2026-06-20

1. **Codex-operated MCP Phase 0 live test guide**
   Added a Codex execution contract for real-device dispatcher success,
   signed-out denial, bearer rate limiting, evidence reporting, and cleanup.
2. **Desktop bridge Phase 0 connector boundary**
   Extracted transport-neutral MCP dispatch, added locked/signed-out
   enforcement and bounded bearer-scoped rate limits, and preserved localhost
   MCP compatibility with focused tests.
3. **Agent connection checkpoint consolidation**
   Consolidated the MCP implementation, lifecycle UI, transport hardening, tests, and operator documentation; passed the policy gate and focused Android validation while retaining live device E2E as an explicit pending acceptance step.
4. **Production desktop bridge design**
   Designed an installable loopback MCP bridge with Android-initiated encrypted LAN pairing, capability-scoped agent profiles, lifecycle controls, threat mitigations, implementation phases, and no ADB production dependency.
5. **Repository routing and cloud MCP placement**
   Recorded the Android/backend workspace paths and selected an isolated Firebase MCP codebase inside the existing backend repository, with incremental backend modularization and shared Android connector execution.

## 2026-06-19

1. **Connector and MCP E2E quick-start guide**
   Added a detailed Windows-to-Android validation guide and completed the Settings workflow with command explanations, scrollable controls, a five-active-connector limit, bearer copy, individual revoke, revoke-all, audit-preserving lifecycle behavior, and focused tests.
2. **English-only agent policy and low-risk build warning cleanup**
   Made English mandatory for all agent-authored communication and removed low-risk AGP, Kotlin annotation-target, lifecycle, dropdown-anchor, and tooltip deprecations while preserving higher-risk migration flags.
3. **MCP checkpoint consolidation and fresh validation**
   Recovered the agent-access checkpoint on `connector-details`, passed the mandatory policy gate, rebuilt the Android Kotlin sources, and reran the focused MCP unit suite from scratch before commit.
4. **MCP PowerShell test suite**
   Converted the manual MCP E2E guide into standalone PowerShell scenarios plus an assertion runner, preparation/cleanup scripts, secure token inputs, mutation opt-in, and live public-suite validation.
5. **Real-agent MCP E2E guide**
   Added a local Codex/Claude-focused guide for testing natural-language tool selection, least-privilege reads, truthful denial handling, approval-gated writes, preview/commit, prompt-injection resistance, revocation, expiration, audit correlation, and cross-client consistency.
6. **Command-driven real-agent MCP suite**
   Added an executable Codex agent contract, structured scenarios, evidence recording and validation under `mcp-testing/real`, while preserving the direct PowerShell suite under `mcp-testing/protocol`.
7. **Same-device AI connector design**
   Designed local MCP, Android IPC, Shary-owned assistant, and optional remote-relay paths for connecting AI clients on Android without bypassing connector policy, audit, confirmation, or revocation.
8. **Local-agent MCP transport hardening**
   Narrowed the active architecture to MCP-capable agent tools and implemented case-insensitive headers, negotiation checks, request limits, explicit stateless methods, response security headers, and focused transport tests.

## 2026-06-15

1. **MCP server for agent access**  
   Added a Shary MCP JSON-RPC adapter and localhost `/mcp` HTTP endpoint over the existing connector security path, surfaced start/stop and pairing credentials in Settings, and covered tool discovery plus auth/policy behavior with targeted unit tests.

## 2026-06-14

1. **Cloud inbox review diff and error hardening**  
   Retested the previous cloud-readiness batch, added stronger unit and Compose source coverage, then implemented structured cloud error messaging, schema-aware inbox review dialogs, and local field-import diff planning before accept.

## 2026-06-13

1. **Android Layout Inspector setup**  
   Made the debug build explicitly inspectable and added a repo-local Android Studio Layout Inspector guide for visual UI diagnosis.
2. **Conversation recovery instruction and improvements predesign**  
   Added a reusable instruction for saving the latest two complete user-agent exchange pairs and started a feasibility/difficulty predesign table for visual, backend/cloud, and capability improvements.
3. **Cloud readiness status strip first batch**  
   Implemented the first low-regression improvement slice with qualitative cloud status labels, a visible Fields-screen status strip, disabled cloud-action feedback, clearer progressive loading copy, and cloud-status unit coverage.

## 2026-06-08

1. **List typed-field edit and detail layout fix**  
   Made list typed fields editable element-by-element in add/update dialogs, rendered typed list values vertically in field detail, and aligned detail actions in right-side vertical groups; verified by Kotlin app and Android-test compilation.

## 2026-05-31

1. **AI session-init policy enforcement and checksum gate**  
   Implemented canonical AI-policy loading order (`AGENT.md` first), added `CODEX.md`/`CLAUDE.md` adapters, and introduced manifest-backed startup checks plus prompt payload emission scripts.

## 2026-05-17

1. **Shary LLM/GenAI connector analysis and design evaluation**  
   Defined architecture options and recommended a local loopback connector MVP with capability-scoped auth, consent/policy controls, audit trail, and staged rollout; included optional `agent2user` design for future decision.
2. **MCP feasibility and ecosystem evaluation for Shary connector strategy**  
   Extended the connector design with an MCP-specific feasibility decision, comparative pros/cons against local loopback architecture, and a curated snapshot of available open-source MCP SDK/server tooling as of 2026-05-17.
3. **P0 Option A functional design freeze draft**  
   Added implementation-ready functional design for local connector behavior, capability matrix, consent modes, UX states, error semantics, and acceptance criteria before coding.
4. **P0 Option A technical design freeze draft**  
   Added implementation-ready technical design with architecture layers, module boundaries, local persistence schema, endpoint contracts, security controls, idempotency/concurrency strategy, and rollout gates.
5. **P0 Option A Phase 0 implementation skeleton**  
   Implemented connector core contracts (enums/models/envelopes/errors), repository interface plus DI-wired in-memory scaffold to unblock next-phase pair/preview/commit logic; verified by `:app:compileDebugKotlin`.
6. **P0 Option A Phase 1 and Phase 2 implementation pass**  
   Implemented pair/refresh use-cases and policy evaluator skeleton, then added loopback read-only transport endpoints (`/connector/v1/fields`, `/connector/v1/users`) with bearer auth + policy checks; verified by `:app:compileDebugKotlin`.
7. **P0 Option A Phase 3 and Phase 4 implementation pass**  
   Implemented write endpoints plus preview/commit action orchestration with confirmation gating, and added Settings UI surfaces for assistant connector pairing and recent activity; verified by `:app:compileDebugKotlin`.
8. **P0 Option A completion pass - tests and durable connector persistence**  
   Replaced in-memory connector repository with DataStore-backed durable persistence and added focused unit tests for policy evaluation and preview/commit orchestration behavior; compile and targeted unit tests pass.

## 2026-05-16

1. **Field typed-value UX and interaction redesign impact evaluation**  
   Viability/complexity assessment and implementation design for typed value auto-detection, link/url type support, card selection/detail behavior split, search visibility toggle, and command dock compaction.
2. **Implementation pass - card interaction, typed auto-detection, search toggle, and dock compaction**  
   Applied the evaluated UI/UX changes across Fields/Users shared surfaces, added `link_url` typed support and auto-detection on save, and validated by compiling `:app:compileDebugKotlin`.
3. **Completion pass - Request card interaction parity and typed-contract tests**  
   Extended the new selection/detail interaction model to Request cards and added focused unit tests for `FieldValueContract` `link_url` handling; compile and targeted tests pass.
4. **Selected-card quick action set for fields**  
   Added explicit single-selection icon actions for copy value, duplicate, edit value, edit tag, edit alias, and delete, reusing existing clipboard/update/delete behavior and validating via Kotlin compile.
5. **Field-detail dialog action placement and callback hardening**  
   Relocated field actions into the detail dialog beside their target sections (value/tag/alias) with labeled controls, moved field-level actions to bottom, hardened edit callback state handling, and updated AGENT instructions with mandatory unit-test verification guidance.
6. **Tag-edit crash fix and dialog callback test coverage**  
   Fixed `rememberSaveable` misuse with non-saveable `Tag` state in tag editor flow, renamed dialog action labels for unambiguous UX, and added Android Compose test coverage for detail-dialog action callback wiring.
