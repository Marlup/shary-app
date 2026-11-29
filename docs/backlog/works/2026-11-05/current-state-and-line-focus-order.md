# Current State and Line Focus Order

Date: 2026-11-05
Status: Registered
Owner: Founder (single-owner project)
Scope: Record the current state of the Lines and define the focus order,
prioritizing work that can be done now or locally with no third party involved.

## 1. Current state snapshot

- Branch: `feature/vault-export-import`.
- Last pushed commit: `b0c07d2 feat: add encrypted vault export/import and zero-cost hardening`.
- Local L6 commits after that push: `2916c06` (identity/vault hardening) and
  `7329066` (KDF migration and recovery-secret rotation); not yet pushed.
- Branch is `feature/vault-export-import`, targeting
  `github.com/Marlup/shary-app`.
- Generated `.omo/` and `__pycache__/` remain untracked.
- Phase 1 workbooks are complete.
- Encrypted vault export/import is implemented.
- Android backup is fail-closed with a regression test.
- Email-verified erasure, backend concurrency hardening, and the local L6
  hardening batch are implemented locally; none is deployed.
- The local batch includes passphrase policy, KDF v2, HKDF envelope v2,
  recovery-secret registration/storage/rotation, existing-user KDF migration,
  App Check code, erasure retry/outbox, the web deletion page, and policy/Data
  Safety drafts.
- The L6 slices are committed in both repositories; unrelated pre-existing work
  remains uncommitted.
- GCP readiness checker exists; no GCP mutation has run.
- Full JVM suite, lint, and compile pass.
- Backend `pytest` suite passes (60 tests).
- Manual Android SAF export/import, App Check, recovery-secret, KDF migration,
  and web-page verification remain pending.

## 2. Line status

| Line | Current state | Main remaining gap |
|---|---|---|
| L1 Entity & Payments | Phase 1 checklist and asesor brief ready | No S.L., NIF, bank, D-U-N-S, or Play organization account |
| L2 Privacy & Data Governance | Data map/ROPA delta drafted; export/import implemented; erasure path added; backup disabled | DPA, DPIA, published policy, retention sign-off |
| L3 Consumer Contracts & Store Compliance | ToS/store gap review drafted; in-app deletion added | Abogado review, Spanish version, web deletion link, Data Safety, ODR replacement |
| L4 Monetization & Entitlements | Tier/price/economics frozen | No billing code, entitlement service, server quotas, or metering |
| L5 Reliability & Continuity | Runbook and read-only checker ready; TTL policies enabled | PITR, backup schedule, scheduler resume, alerts, drills, trustee |
| L6 Security & Identity | Identity ADR accepted; backup/export, erasure, concurrency hardening, passphrase policy, KDF v2 + migration, HKDF v2, recovery verifier + rotation UI, App Check code, and web deletion page done locally | App Check enforcement, deploy, lost-password reset UX, password-change identity rotation, review |
| L7 Trust, Brand & Risk | Search protocol, insurance RFQ, disclosure/accessibility drafts | Searches, filing, insurance, mailboxes/security.txt, accessibility audit, trust page |
| L8 Support, Growth & Analytics | Support/analytics/growth workbook ready | Mailboxes, SLA page, counters, interviews, dashboard, Spanish review |

## 3. Priority rules

1. **Now/local:** code, tests, docs, or local configuration with no external
   person or paid resource.
2. **Now/local, release later:** work can be completed locally, but publishing or
   enabling it needs a third party (Play, lawyer, reviewer, broker).
3. **Cloud-controlled:** GCP/Firebase mutation is technically under our control,
   but it is deferred by the cost/infrastructure policy.
4. **External/paid:** requires a third party, payment, or legal entity; keep
   deferred until the local queue is exhausted.

## 4. Focus order

| Rank | Line | Why this rank | Third parties now? | Next local action |
|---|---|---|---|---|
| 1 | **L6 Security & Identity** | Highest-risk area; ADR accepted, local hardening done, KDF migration and recovery-secret rotation applied | Console/deploy/reviewer only | Enable App Check; deploy; schedule review; design lost-password reset and password-change rotation |
| 2 | **L4 Monetization & Entitlements** | Revenue path and quota enforcement can be built locally with fake billing | None until Play products | Add entitlement service, server quotas, metering, tests |
| 3 | **L2 Privacy & Data Governance** | Policy/ROPA/DPIA drafting and rights support are local; legal review only at publication | Abogado only at review | Finalize ROPA/DPIA drafts; define rights runbook; retention matrix |
| 4 | **L3 Consumer Contracts & Store Compliance** | Deletion UI/web link, Data Safety draft, and Spanish copy can be prepared locally | Abogado/Play only at submission | Implement deletion UI; draft Data Safety and Spanish terms |
| 5 | **L5 Reliability & Continuity** | Runbooks/scripts are local; GCP activation is deferred by policy | Google only when activated | Write TTL/restore drill scripts and evidence templates |
| 6 | **L8 Support, Growth & Analytics** | Support macros, counters, and dashboard can be prepared locally | Mailboxes/interviews later | Draft SLA page/macros; add local counters and dashboard spec |
| 7 | **L7 Trust, Brand & Risk** | Search is free but external; filing/insurance/review are third-party | OEPM/EUIPO/attorney/broker | Run free searches; prepare filing/RFQ packs |
| 8 | **L1 Entity & Payments** | Entirely external legal/tax/bank work; blocks launch but not local code | Asesor/notary/bank/D&B/Google | Keep deferred; execute when ready to launch |

## 5. Now queue

1. **L6:** identity ADR accepted; erasure, concurrency hardening, passphrase
   policy, KDF v2 plus existing-user migration, HKDF v2, recovery
   verifier/endpoint/rotation UI, App Check code, and the web deletion page are
   done locally. Next: enable App Check in the console, deploy, schedule the
   independent review, and design the destructive lost-password reset and
   password-change identity rotation.
2. **L4:** implement the server entitlement model and quotas with fake billing;
   add bypass, expiry, metering, and refund-revocation tests.
3. **L2:** finalize ROPA/DPIA drafts, define the rights runbook and retention
   matrix, and document the access-export support path.
4. **L3:** implement account deletion UI and the web deletion page; draft Data
   Safety answers and Spanish consumer information.
5. **L5:** write the TTL/restore drill scripts and evidence templates; keep GCP
   mutations deferred.
6. **L8:** draft the SLA page, support macros, server counter schema, and CAC
   dashboard.
7. **L7:** run the free trademark searches and prepare the filing/insurance
   packs without submitting.
8. **L1:** keep deferred until launch/funding; no local code dependency.

## 6. Deferred triggers

Execute these only when the relevant gate is reached:

- **L1:** when ready to incorporate or charge.
- **L3:** when ready for abogado review or Play submission.
- **L4:** when the Play organization account and merchant setup exist.
- **L5:** before public beta or the first paid user.
- **L7:** 8-12 weeks before launch for filing/insurance; reviewer after L6 code.
- **L8:** when the domain/mailboxes exist and 6-8 weeks before launch.
- **L2:** abogado review before publishing the policy/ToS.

## 7. Cost posture

- Current work: **€0**.
- Deferred operating cost: roughly **€105-320/month**.
- Deferred one-time cost: roughly **€5k-15k**, depending on legal, trademark,
  insurance, and review scope.

## 8. Validation

- State matches the repository branch, local commits, and pushed upstream; the
  two post-`b0c07d2` commits are local-only as of 2026-11-29.
- Line status matches the Phase 1 workbooks, the 2026-11-02 continuation, and the
  2026-11-29 L6 close-out.
- Focus order follows the no-third-party/local-first rule.
- No cloud or external action was performed by this registration.

## 9. Plan source

- [[docs/backlog/works/2026-10-31/lines/README.md]]
- [[docs/backlog/works/2026-11-02/vault-export-import.md]]
- [[docs/backlog/works/2026-11-02/phase-1-continuation.md]]
