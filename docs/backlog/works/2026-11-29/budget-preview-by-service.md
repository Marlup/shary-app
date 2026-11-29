# Shary budget preview by service and user scale

Date: 2026-11-29
Status: Planning estimate; no deployment or spend
Owner: Founder (single-owner project)
Scope: Monthly cloud and operating budget for the current Shary architecture,
from local development through 250,000 users.

## 1. Executive summary

Shary's cloud bill is **not** the main budget risk at any realistic launch
scale. The current architecture is a thin relay/MCP layer on Cloud Run
(Firebase Functions 2nd gen), Firestore, Firebase Auth, Hosting, App Check, and
one cleanup scheduler. At 5,000 users the modelled cloud bill is about
**EUR 1/month**; at 25,000 users about **EUR 39/month**; at 100,000 users about
**EUR 306/month**. Even the hard-cap ceiling for a Plus user is roughly
**EUR 0.10/month** of variable cloud cost.

The budget is dominated by:

1. founder time and support;
2. accounting, insurance, and legal/compliance;
3. one-time launch costs (S.L., trademark, review);
4. the Play subscription fee, which is a revenue share rather than a bill.

The practical launch budget is **EUR 500/month cash** at 500 users, rising to
about **EUR 1,000-1,200/month** at 5,000 users, **EUR 3,500-4,000/month** at
25,000 users, and **EUR 12,000-13,000/month** at 100,000 users. Revenue at the
frozen Plus price and 5% conversion does not cover those steps until roughly
100,000 users on a cash basis, or roughly 28,000 users if founder opportunity
cost is included.

## 2. What was recycled

This report reuses:

- the frozen tier limits and price in
  [[docs/backlog/works/2026-10-31/lines/L4-monetization-and-entitlements/phase-1-tier-pricing-and-economics.md]];
- the earlier scale model and fixed-cost assumptions in
  [[docs/backlog/works/2026-08-30/business-and-monetization-draft.md#6. Cost model by scale]];
- the deferred GCP and external cost register in
  [[docs/backlog/works/2026-10-31/deferred-actions.md]];
- the actual service inventory in the backend (`v2`, legacy relay functions,
  `mcp`, `mcp_health`, `clean_expired_docs`) and the Android client;
- the 7-day default / 14-day maximum retention and the free/Plus caps in L4.

## 3. Current service inventory

| Service | Role in Shary | Scales with users? | Current state |
|---|---|---|---|
| Cloud Run / Firebase Functions 2nd gen | `v2` identity and relay API, legacy relay endpoints, cleanup | Yes, per request | Code present; not deployed for this budget |
| Cloud Run / Functions (MCP codebase) | `mcp` gateway and `mcp_health` | Yes, per MCP call | Code present; not deployed |
| Firestore | identities, nonces, rate limits, relay payloads, decisions, MCP grants/devices | Yes, reads/writes/storage | Code present; not deployed |
| Firebase Authentication | email/password accounts and ID tokens | Yes, MAU | Code present |
| Firebase Hosting | public deletion page and `/v2/**`, `/mcp/**` rewrites | No, static plus proxy | Code present; not deployed |
| Firebase App Check | abuse attestation | No, free | Code present, mode `off` |
| Cloud Scheduler | `clean_expired_docs` | No, one job | Existing job paused |
| Cloud Logging | function and error logs | Weakly, volume | Default |
| Artifact Registry | function container images | No, deploy count | Default |
| Secret Manager | runtime secrets | No, a few versions | Default |
| Cloud Build | deploys | No, build minutes | Default |
| Domain and support email | web deletion page, support | No | Deferred |
| Play Console | distribution | No | Deferred |

## 4. Pricing basis

All prices are **USD list prices** from the official pages on 2026-11-29,
converted at **USD 1 = EUR 0.92**. They exclude VAT. Google Cloud prices in
Spain may include 21% IVA depending on the billing profile; confirm with the
asesor and the first invoice. A new Google Cloud billing account may include a
USD 300 / 90-day trial; treat it as a temporary buffer, not as the steady-state
budget.

| Item | List price | Free allowance | Source |
|---|---|---|---|
| Cloud Run CPU | USD 0.0000336 per vCPU-second (Europe) | 180,000 vCPU-seconds/month | Cloud Run pricing |
| Cloud Run memory | USD 0.0000025 per GiB-second (Europe) | 360,000 GiB-seconds/month | Cloud Run pricing |
| Cloud Run requests | USD 0.40 per million | 2 million requests/month | Cloud Run pricing |
| Firestore reads | USD 0.035 per 100,000 (Madrid, standard) | 50,000/day | Firestore pricing |
| Firestore writes | USD 0.106 per 100,000 (Madrid, standard) | 20,000/day | Firestore pricing |
| Firestore deletes | USD 0.012 per 100,000 (Madrid, standard) | 20,000/day | Firestore pricing |
| Firestore storage | USD 0.18 per GiB-month | 1 GiB | Firestore pricing |
| Network egress | About USD 0.12 per GiB (assumption) | 10 GiB/month | Firestore/network pricing |
| Firebase Auth email/password | USD 0 | Free | Firebase pricing |
| Identity Platform MAU (if enabled) | USD 0.0055/MAU after 50,000 | 50,000 MAU | Identity Platform pricing |
| Hosting storage | USD 0.026/GB after 10 GB | 10 GB | Firebase pricing |
| Hosting transfer | USD 0.15/GB after 360 MB/day | 360 MB/day | Firebase pricing |
| Cloud Scheduler | USD 0.10/job/month after 3 | 3 jobs | Scheduler pricing |
| Cloud Logging | USD 0.50/GiB after 50 GiB | 50 GiB/month | Observability pricing |
| Artifact Registry | USD 0.10/GB-month after 0.5 GB | 0.5 GB | Artifact Registry pricing |
| Secret Manager | USD 0.06/active version-month after 6 | 6 versions; 10k accesses | Secret Manager pricing |
| Cloud Build | USD 0.003/build-minute (e2-medium) | 2,500 minutes/month | Cloud Build pricing |
| App Check | USD 0 | Free | Firebase pricing |

The model uses Cloud Run's **request-based billing** with 0.5 vCPU, 256 MiB
memory, and 250 ms average request time. Firebase Functions 2nd gen runs on
Cloud Run. A conservative sensitivity with 1 vCPU doubles the CPU component,
which is still small.

## 5. Workload model

### 5.1 Unit assumptions

| Unit | Function invocations | Firestore reads | Firestore writes | Firestore deletes | Stored bytes | Egress |
|---|---:|---:|---:|---:|---:|---:|
| One cloud send (upload + fetch + decision) | 4 | 15 | 8 | 2 | 12 KB for 7-14 days | 12 KB |
| One MCP call | 1.2 | 6 | 3 | 1 | negligible | 4 KB |
| One free user at cap (15 sends) | 60 | 225 | 120 | 30 | 180 KB | 180 KB |
| One Plus user at cap (1,500 sends + 5,000 MCP) | 12,000 | 52,500 | 27,000 | 8,000 | 6.3 MB | 38 MB |

The send unit includes identity verification, rate-limit counters, upload
deduplication, recipient fetch, and decision finalization. The MCP unit includes
the gateway call, grant/device checks, and operation state.

### 5.2 Scenario definitions

| Scenario | Users | Plus share | Free sends/user/month | Plus sends/month | Plus MCP calls/month | Retention |
|---|---:|---:|---:|---:|---:|---:|
| S0 Local/dogfood | 1 | 0% | 100 | 0 | 0 | 7 days |
| S1 Private beta | 50 | 10% | 3 | 100 | 300 | 7 days |
| S2 Public launch | 500 | 5% | 4 | 150 | 500 | 7 days |
| S3 Early traction | 5,000 | 5% | 5 | 200 | 1,000 | 10 days |
| S4 Growth | 25,000 | 6% | 6 | 250 | 2,000 | 10 days |
| S5 Scale | 100,000 | 7% | 8 | 300 | 3,000 | 12 days |
| S6 Large scale | 250,000 | 8% | 10 | 400 | 4,000 | 12 days |

These are planning averages, not observed usage. Free users stay well below
the 15-send cap; Plus users stay below the 1,500-send and 5,000-call caps.

## 6. Cloud cost by scenario

| Scenario | Sends/month | MCP calls/month | Invocations/month | Firestore reads/month | Firestore writes/month | Cloud USD/month | Cloud EUR/month |
|---|---:|---:|---:|---:|---:|---:|---:|
| S0 Local/dogfood | 100 | 0 | 400 | 1,500 | 800 | 0.00 | 0.00 |
| S1 Private beta | 635 | 1,500 | 4,340 | 18,525 | 9,580 | 0.00 | 0.00 |
| S2 Public launch | 5,650 | 12,500 | 37,600 | 159,750 | 82,700 | 0.00 | 0.00 |
| S3 Early traction | 73,750 | 250,000 | 595,000 | 2,606,250 | 1,340,000 | 1.17 | 1.08 |
| S4 Growth | 516,000 | 3,000,000 | 5,664,000 | 25,740,000 | 13,128,000 | 42.44 | 39.04 |
| S5 Scale | 2,844,000 | 21,000,000 | 36,576,000 | 168,660,000 | 85,752,000 | 332.60 | 305.99 |
| S6 Large scale | 10,300,000 | 80,000,000 | 137,200,000 | 634,500,000 | 322,400,000 | 1,277.34 | 1,175.15 |

Why S0-S2 are zero: the Cloud Run free tier covers 2 million requests, 180,000
vCPU-seconds, and 360,000 GiB-seconds per month; Firestore's free daily quota
covers the modelled reads/writes/deletes. The first paid cloud month appears
around 2,000-3,000 active users at these usage levels.

### 6.1 Service split at 25,000 and 100,000 users

| Service | S4 (25k) EUR/month | S5 (100k) EUR/month | Share at S5 |
|---|---:|---:|---:|
| Cloud Run/Functions CPU, memory, requests | 17.67 | 152.92 | 50% |
| Firestore reads | 7.80 | 53.83 | 18% |
| Firestore writes | 12.22 | 83.04 | 27% |
| Firestore deletes | 0.38 | 2.88 | 1% |
| Firestore storage | 0.16 | 1.99 | 1% |
| Network egress | 0.81 | 11.33 | 4% |
| Logging (assume within free tier) | 0.00 | 0.00 | 0% |
| Artifact Registry / Secret Manager / Scheduler / Build | 0.00-0.10 | 0.00-0.20 | <1% |
| **Cloud total** | **~39** | **~306** | **100%** |

If Identity Platform is enabled, add about **EUR 253/month at 100,000 MAU** and
**EUR 888/month at 250,000 MAU**. The current email/password Firebase Auth path
is assumed free.

If logging exceeds 50 GiB/month, add USD 0.50/GiB. At 100,000 users, a 100 GiB
log month adds about EUR 23. Use log exclusions rather than paying for debug
noise.

## 7. Total monthly budget by scenario

These are **cash costs**, excluding founder opportunity cost. The launch step
uses the EUR 500/month fixed-cost stack from L4 (accounting, domain/email/tools,
insurance, amortized legal, cloud buffer).

| Scenario | Users | Cloud | Fixed non-cloud | Cash total EUR/month | Cash per user |
|---|---:|---:|---:|---:|---:|
| S0 Local/dogfood | 1 | 0 | 0-15 | 0-15 | 0-15 |
| S1 Private beta | 50 | 0 | 15-30 | 15-30 | 0.30-0.60 |
| S2 Public launch | 500 | 0-1 | 500 | 500-501 | ~1.00 |
| S3 Early traction | 5,000 | 1 | 1,000 | 1,001 | ~0.20 |
| S4 Growth | 25,000 | 39 | 3,500 | 3,539 | ~0.14 |
| S5 Scale | 100,000 | 306 | 12,000 | 12,306 | ~0.12 |
| S6 Large scale | 250,000 | 1,175 | 25,000 | 26,175 | ~0.10 |

Fixed non-cloud assumptions:

| Item | S1 beta | S2 launch | S3 5k | S4 25k | S5 100k | S6 250k |
|---|---:|---:|---:|---:|---:|---:|
| Accounting/gestoría | 0 | 100 | 150 | 250 | 500 | 750 |
| Insurance | 0 | 50 | 100 | 200 | 500 | 750 |
| Legal/compliance amortized | 0 | 300 | 100 | 300 | 1,000 | 1,500 |
| Domain, email, tools | 15-30 | 30 | 100 | 150 | 1,000 | 2,000 |
| Support/helpdesk | 0 | 0 | 300 | 1,000 | 4,000 | 8,000 |
| Engineering/ops | 0 | 0 | 0 | 1,500 | 5,000 | 12,000 |
| Cloud/budget buffer | 0 | 20 | 250 | 100 | 0 | 0 |
| **Fixed total** | **15-30** | **500** | **1,000** | **3,500** | **12,000** | **25,000** |

These step costs are deliberately conservative and founder-operated. At 5,000
users, support is still part-time. At 25,000, it assumes a part-time operations
helper. At 100,000, it assumes a small team; a solo founder cannot cover that
support load.

### 7.1 Fully loaded sensitivity

Add founder opportunity cost of EUR 3,000/month through 25,000 users, EUR
5,000/month at 100,000, and EUR 8,000/month at 250,000:

| Scenario | Cash total | Founder/team opportunity | Fully loaded |
|---|---:|---:|---:|
| S1 Private beta | 15-30 | 3,000 | 3,015-3,030 |
| S2 Public launch | 500 | 3,000 | 3,500 |
| S3 Early traction | 1,001 | 3,000 | 4,001 |
| S4 Growth | 3,539 | 3,000 | 6,539 |
| S5 Scale | 12,306 | 5,000 | 17,306 |
| S6 Large scale | 26,175 | 8,000 | 34,175 |

## 8. Revenue coverage and breakeven

Using the frozen Plus price and the blended net revenue of **EUR 2.49 per
paying user per month** from L4 (VAT included, 15% Play fee, 70/30 monthly/annual
mix):

| Scenario | Users | Payers at 5% | Net revenue EUR/month | Cash cost | Cash margin |
|---|---:|---:|---:|---:|---:|
| S1 Private beta | 50 | 2.5 | 6 | 15-30 | -9 to -24 |
| S2 Public launch | 500 | 25 | 62 | 500 | -438 |
| S3 Early traction | 5,000 | 250 | 622 | 1,001 | -379 |
| S4 Growth | 25,000 | 1,250 | 3,112 | 3,539 | -427 |
| S5 Scale | 100,000 | 5,000 | 12,450 | 12,306 | +144 |
| S6 Large scale | 250,000 | 12,500 | 31,125 | 26,175 | +4,950 |

Breakeven depends on the fixed-cost step:

| Basis | Fixed cost | Paying users needed | Total users at 5% | At 3% | At 7% |
|---|---:|---:|---:|---:|---:|
| Launch cash step | 500 | 201 | 4,020 | 6,700 | 2,871 |
| Growth cash step | 3,500 | 1,406 | 28,120 | 46,867 | 20,086 |
| Fully loaded launch | 3,500 | 1,406 | 28,120 | 46,867 | 20,086 |

The earlier 20,000-30,000 user breakeven range is reproduced when founder labor
is included. On a strict cash basis, the first break-even is around 4,000 users
at the EUR 500 launch step; the next step at 5,000 users raises fixed cost faster
than revenue, so the business is loss-making again until roughly 8,000 users at
that step, and so on. This is the practical argument for keeping the fixed-cost
stack minimal until conversion and retention are proven.

## 9. Hard-cap and abuse ceiling

The L4 caps bound the worst-case cloud cost:

- Free user: 15 sends/month, no MCP. At cap: ~60 invocations, 225 reads, 120
  writes, ~EUR 0.0005/month.
- Plus user: 1,500 sends and 5,000 MCP calls/month. At cap: ~12,000 invocations,
  52,500 reads, 27,000 writes, ~EUR 0.10/month.
- 100,000 users with 7% Plus and every Plus user at cap: ~EUR 730/month cloud.
  That is the absolute ceiling before logging, Identity Platform, and egress
  anomalies; it is still below the fixed-cost stack.

The caps are therefore both a product rule and a budget control. Do not add
overage billing or remove the caps without rerunning this model.

## 10. One-time launch budget

| Item | Low EUR | High EUR | Notes |
|---|---:|---:|---|
| Play Console developer account | 23 | 23 | USD 25 once |
| S.L. incorporation (asesor, notary, registry, bank) | 1,500 | 3,000 | Deferred until launch/charging |
| Trademark (OEPM, plus attorney) | 450 | 900 | EUIPO is materially higher |
| Legal review: Privacy Policy, ToS, DPA | 500 | 2,000 | Lawyer review before publishing |
| Insurance first year | 500 | 1,500 | Cyber/PI; EUR 42-125/month amortized |
| Independent L6 security review | 1,500 | 5,000 | Focused review; full pen-test may exceed |
| Device/testing budget | 0 | 500 | Existing hardware may suffice |
| Contingency (15-20%) | 700 | 2,000 | |
| **One-time total** | **~5,200** | **~14,900** | Planning range EUR 5k-15k |

The existing business draft's EUR 5k-15k one-time range still holds.

## 11. Budget controls and recommended gates

### 11.1 Before private beta

- Keep the current zero-cost local mode.
- If deploying to Firebase, use Blaze with a **EUR 10/month budget** and alerts
  at 50%, 80%, 100%, and 150%.
- Set Cloud Run/Functions `min instances = 0`; cap `max instances` to a small
  number (for example 10) until traffic is understood.
- Keep 256 MiB memory and default concurrency; do not reserve CPU.
- Keep the cleanup job at one scheduler job (free tier covers three).
- Use Firestore TTL for relay payloads and nonces; do not retain debug data.
- Exclude health-check and debug logs from Cloud Logging if volume grows.

### 11.2 Public launch (S.L., 500-1,000 users)

- Budget **EUR 500-550/month** cash; cloud should be under EUR 5.
- Set a **EUR 50/month** GCP budget alert and a **EUR 100/month** hard review
  threshold.
- Enable billing export to a local CSV/BigQuery-free file for monthly review.
- Keep Play subscription fee at 15% in the model; if it is 30%, redo the
  breakeven table.

### 11.3 Growth

| Stage | Users | Cash budget | GCP alert | Review trigger |
|---|---:|---:|---:|---:|
| Private beta | 50 | EUR 30 | EUR 10 | EUR 25 |
| Public launch | 500 | EUR 550 | EUR 50 | EUR 100 |
| Early traction | 5,000 | EUR 1,200 | EUR 100 | EUR 250 |
| Growth | 25,000 | EUR 4,000 | EUR 250 | EUR 500 |
| Scale | 100,000 | EUR 13,000 | EUR 500 | EUR 1,000 |
| Large scale | 250,000 | EUR 27,000 | EUR 1,000 | EUR 2,000 |

### 11.4 Cost review checklist

Review monthly:

1. Cloud Run request count, vCPU-seconds, GiB-seconds, and top functions.
2. Firestore reads/writes/deletes by collection and top query patterns.
3. Firestore storage and TTL deletion volume.
4. Network egress by destination.
5. Logging volume and excluded log names.
6. Artifact Registry image count and cleanup policy.
7. Identity Platform MAU, if enabled.
8. Support tickets per 1,000 users and time per ticket.
9. Conversion rate, churn, and net revenue per payer.
10. Any change to caps, retention, or MCP allowances.

## 12. Sensitivity and risks

| Risk | Effect | Mitigation |
|---|---|---|
| MCP abuse or a runaway agent | Cloud Run/Firestore cost rises linearly with calls | 5,000-call hard cap, per-user rate limits, App Check, anomaly alert |
| Large relay payloads | Firestore storage and egress grow | Keep payloads small, enforce 128 KB cap, 7-day default TTL |
| Firestore hot counters | Retries and latency, possible extra reads | Transactional counters already implemented; shard only if needed |
| Cloud Run min instances | Idle cost every hour | Keep min instances at zero |
| Identity Platform enabled | Adds MAU charges after 50k | Confirm whether it is required; otherwise stay on Firebase Auth |
| Logging retention | USD 0.50/GiB after 50 GiB | 30-day default; exclude debug/health logs |
| Artifact Registry growth | Small but permanent | Cleanup policy for old function images |
| Backups/PITR | EUR 0-10/month at launch, more at scale | Enable only when L5 requires it; measure before/after |
| Support load | Dominates cost from 5k users | Macros, self-service, part-time support at 5k |
| Play fee or VAT change | Changes net revenue and breakeven | Recheck Play terms and asesor guidance before launch |

## 13. What this means for the plan

1. **Do not optimize cloud cost now.** At launch it is below the noise floor;
   the real constraints are legal, support, and conversion.
2. **Do optimize the fixed-cost step.** The jump from EUR 500 to EUR 1,000 at
   5,000 users is larger than the entire cloud bill at 100,000 users.
3. **Keep the caps.** They turn an open-ended abuse risk into a bounded
   ~EUR 0.10/Plus user/month ceiling.
4. **Set budget alerts before the first public deploy**, not after the first
   surprise invoice.
5. **Re-run this model** when any of these change: Play fee, VAT treatment,
   Firebase prices, retention, caps, MCP usage, or Identity Platform.
6. **Do not use the 2026-08-30 `$1,000/month at 1M users` cloud line as a
   launch budget.** It is in the right order of magnitude for cloud only, but it
   excludes the support/labor step that actually dominates.

## 14. Sources and verification

Internal:

- [[docs/backlog/works/2026-10-31/lines/L4-monetization-and-entitlements/phase-1-tier-pricing-and-economics.md]]
- [[docs/backlog/works/2026-08-30/business-and-monetization-draft.md]]
- [[docs/backlog/works/2026-10-31/deferred-actions.md]]
- [[docs/backlog/works/2026-10-31/lines/L2-privacy-and-data-governance/phase-1-data-map-and-ropa.md]]

External (accessed 2026-11-29):

- Firebase pricing: https://firebase.google.com/pricing
- Cloud Run pricing: https://cloud.google.com/run/pricing
- Firestore pricing: https://cloud.google.com/firestore/pricing
- Identity Platform pricing: https://cloud.google.com/identity-platform/pricing
- Cloud Scheduler pricing: https://cloud.google.com/scheduler/pricing
- Cloud Logging / Observability pricing: https://cloud.google.com/products/observability/pricing
- Artifact Registry pricing: https://cloud.google.com/artifact-registry/pricing
- Secret Manager pricing: https://cloud.google.com/secret-manager/pricing
- Cloud Build pricing: https://cloud.google.com/build/pricing

Verification status: this is a **planning estimate**, not a quote. Before the
first paid deployment, enter the same assumptions into the Google Cloud Pricing
Calculator for `europe-southwest1`, confirm the Firestore edition and Auth
configuration, and compare the first full invoice against this model.
