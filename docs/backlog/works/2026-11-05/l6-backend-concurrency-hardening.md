# L6 — Backend Concurrency Hardening

Date: 2026-11-05
Status: Implemented locally; not deployed
Owner: Founder (single-owner project)
Scope: L6 Option B — transactional rate limiting, upload deduplication,
identity-rotation nonce consumption, and decision finalization.

## 1. Scope

Close the four known check-then-write races in
`shary-backend/firebase/functions/main.py` without changing the wire contract:

1. rate-limit counters,
2. upload duplicate detection,
3. identity-rotation nonce consumption,
4. request-decision finalization.

Out of scope: App Check, erasure Auth-delete retry/outbox, KDF/HKDF/recovery
secret, Android changes, deployment, and GCP mutation.

## 2. Change list

Backend code:

- `_enforce_rate_limit` now uses a Firestore transaction for read/check/write.
  Over-limit requests return the existing 429 envelope and do not increment.
- `_store_payload_like` keeps the live-document compatibility query and writes
  new documents with a deterministic ID derived from `verification` inside a
  transaction. Concurrent duplicates return 409; expired documents are replaced.
- `_v2_rotate_identity` validates and updates the identity plus the nonce `used`
  flag in one transaction. Replays return `409 nonce_already_used`.
- `_handle_request_decision` checks and writes the decision in one transaction.
  Same decisions return `already_processed`; conflicting decisions return 409.
- Added `_now_ts()` for deterministic time in the changed paths.
- `_normalize_payload_document` now uses `_now_ts()`.

Tests:

- Added `tests/fakes.py` with transactional revision tracking, buffered
  commit/rollback, conflict retry, query chaining, and a one-shot barrier hook.
- Added `tests/test_concurrency_safety.py` with sequential and two-thread tests
  for all four paths.
- Updated `tests/test_decision_contract.py` to use the transactional fake.
- Updated `tests/test_identity_erase.py` to share the fake and added a
  rate-limit integration test.

Docs:

- Added `firebase/docs/BACKEND_API_CONTRACT_V1_3.md`.
- Updated `BACKEND_API_CONTRACT_V1_1.md` to point at V1.3.
- Updated `docs/FREEZE_STATUS_PUBLIC.md`.
- Added `firebase/docs-local/codex/activity-log/codex-call-0008.md`.

## 3. Plan source

- [[docs/backlog/works/2026-10-31/lines/L6-security-and-identity/phase-1-identity-adr.md#7.6 Tests]] → “Rate-limit and concurrency tests for erase/rotate.”
- [[docs/backlog/works/2026-11-05/current-state-and-line-focus-order.md]] → L6 first.

## 4. Viability and complexity

| Change | Viability | Complexity | Risk |
|---|---|---|---|
| Rate-limit transaction | High; existing counter shape unchanged | Low | Transaction contention at burst; native retry |
| Upload dedup transaction | High; deterministic ID avoids a query in the transaction | Low-medium | Legacy random-ID documents; deploy-window race |
| Rotation nonce transaction | High; identity/nonce IDs already deterministic | Low-medium | Signature work inside the transaction; fast |
| Decision transaction | High; decision ID already deterministic | Low | Same-decision retry semantics preserved |

All four are local, testable, and need no ADR, external service, or paid
resource.

## 5. Design decisions

1. **Use Firestore transactions, not read-then-increment.** The previous
   `get` → check → `set/update` sequence allowed concurrent requests to read the
   same state.
2. **Return outcomes; raise HTTP errors outside the transaction.** This keeps
   transactions short and avoids exceptions inside the retry loop.
3. **Deterministic upload IDs.** New payload/request documents use
   `verification` as the document ID so the transaction can read one document.
   The existing live-document query remains as a compatibility check for old
   random-ID documents.
4. **Replace expired documents.** The transaction overwrites an existing
   deterministic document when `expires_at < now`, preserving the old behavior.
5. **Keep the wire contract unchanged.** Status codes, error codes, envelopes,
   `request_id`, and `schema_version` are unchanged. `doc_id` is now stable per
   verification but remains opaque; Android does not parse it.
6. **Test with optimistic conflicts.** The fake Firestore tracks revisions,
   raises a conflict when a read revision changed, and retries with a fresh
   transaction. Two-thread tests force both readers before either writer.

## 6. Implementation plan

1. Add the shared fake Firestore with transaction/conflict support.
2. Convert the rate limiter and add sequential/window/concurrency tests.
3. Convert upload dedup and add duplicate/expired/legacy/concurrency tests.
4. Convert rotation nonce consumption and add replay/concurrency tests.
5. Convert decision finalization and update the existing contract tests.
6. Add the rate-limit integration test to the erasure suite.
7. Update the API contract, freeze status, activity log, and backlog.

## 7. Validation plan

- `python -m pytest -q` in `firebase/functions`.
- Repeat `tests/test_concurrency_safety.py` to check thread-test stability.
- Review each transaction for reads-before-writes and no blocking I/O.
- Confirm no Android or GCP changes.
- Deferred: deploy `v2` and run a production smoke test with a test account.

## 8. Result summary

- Backend suite: **41 passed**.
- Concurrency suite repeated five times: **16 passed** each run.
- No Android code changes.
- No deployment, GCP mutation, external contact, or purchase.
- Residual risk: a very large same-actor burst can exhaust Firestore transaction
  retries and surface a 500; observe after deploy and add a 503/429 mapping if
  needed.
- Deterministic `doc_id` values are a wire-visible change for new documents; the
  value remains opaque and Android/MCP do not parse it.
- Remaining L6 gaps: web deletion link, Privacy Policy/Data Safety wording,
  offline recovery-secret rotation, KDF/HKDF/passphrase policy, App Check, and
  deployment.
