# Raw Order Backup — L6 Local and ADR-Gated Hardening

Date: 2026-11-05

## Verbatim instruction

> if possible, start with all the items 'Can be implemented now (local code + tests, no external dependency)' and 'Needs an ADR/product decision first, then can be done locally'

## Work performed

- Passphrase policy for sign-up, password change, and export.
- Vault KDF versioning; new registrations use PBKDF2 600k; identity KDF frozen.
- HKDF envelope v2 for the relay ECDH path with legacy decrypt.
- Recovery-secret generation, encrypted local storage, verifier registration,
  backend recovery endpoint, and Settings display.
- Erasure retry/outbox for failed Firebase Auth deletion.
- App Check client/backend code behind `off`/`monitor`/`enforce`.
- Public web deletion page with Firebase Auth REST and Hosting rewrites.
- Privacy Policy and Data Safety deletion drafts.
- L6 ADR, current-state, contracts, and backlog updates.

## Durable output

- Work log: [[docs/backlog/works/2026-11-05/l6-local-and-adr-hardening.md]]
- Data Safety draft: [[docs/backlog/works/2026-11-05/data-safety-and-deletion-wording.md]]
- Backend contract: `shary-backend/firebase/docs/BACKEND_API_CONTRACT_V1_4.md`
- Web page: `shary-backend/firebase/hosting/delete-account/`

## Validation

- Backend `py -m pytest -q -W error`: 60 passed.
- Android compile, full JVM unit tests, and lint passed.
- No deployment, GCP mutation, external contact, or purchase.
