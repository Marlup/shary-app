# Raw Order Backup — Apply L6 Concurrency Option B

Date: 2026-11-05

## Verbatim instruction

> Design the implementation for the most related points to do in one action first

> - apply options;
> - Scope decision: Option B

## Interpretation

Option B: backend concurrency correctness covering:

- transactional rate-limit counters,
- atomic upload deduplication,
- atomic identity-rotation nonce consumption,
- atomic request-decision finalization.

## Work performed

- Converted all four check-then-write paths to Firestore transactions.
- Added `tests/fakes.py` with optimistic conflict/retry support.
- Added `tests/test_concurrency_safety.py` (16 tests).
- Added a rate-limit integration test to the erasure suite.
- Updated the decision contract tests to the transactional fake.
- Added `BACKEND_API_CONTRACT_V1_3.md` and updated the freeze status.
- Updated the L6 ADR, current-state registration, work log, and indexes.
- Added backend activity log `codex-call-0008.md`.

## Durable output

- Work log: [[docs/backlog/works/2026-11-05/l6-backend-concurrency-hardening.md]]
- Contract: `shary-backend/firebase/docs/BACKEND_API_CONTRACT_V1_3.md`
- Implementation: `shary-backend/firebase/functions/main.py`
- Tests: `shary-backend/firebase/functions/tests/test_concurrency_safety.py`

## Validation

- `python -m pytest -q`: 41 passed.
- Concurrency suite repeated five times: 16 passed each run.
- No deployment, GCP mutation, external contact, or purchase.
