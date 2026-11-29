# L6 — Local and ADR-Gated Hardening Batch

Date: 2026-11-05
Status: Implemented locally; deployment and console actions pending
Follow-up: [[docs/backlog/works/2026-11-29/l6-finish-local-gaps.md]] applied the
existing-user KDF migration and the signed-in recovery-secret rotation UI.
Owner: Founder (single-owner project)
Scope: ADR acceptance, passphrase policy, KDF v2, HKDF envelope v2, recovery
secret, App Check, erasure retry/outbox, public web deletion page, and
policy/Data Safety drafts.

## 1. Scope

Implement every L6 item that could be advanced without a paid service or an
external provider:

1. passphrase policy;
2. KDF versioning and 600k for new local vaults;
3. HKDF for the relay ECDH envelope;
4. recovery-secret registration, verifier, and rotation endpoint;
5. App Check client/backend code behind a mode flag;
6. erasure retry/outbox for failed Firebase Auth deletion;
7. public web deletion page and Hosting rewrites;
8. Privacy Policy and Data Safety deletion wording.

## 2. Change list

### Android

- Added `PassphrasePolicy` (12-character minimum, common-value block, variety
  check) and applied it to sign-up, password change, and vault-export
  passphrases.
- Added `VaultKdfPolicy` and `KeyDerivation.vaultMasterSeed`. Identity
  derivation remains frozen at the legacy 200k derivation so existing cloud
  identities do not change. New registrations use a separate v2 vault
  derivation at PBKDF2 600k with a distinct salt.
- `LocalVault` now carries the selected vault KDF version. `AuthenticationServiceImpl`
  records it per email and selects it before deriving local keys.
- Added HKDF envelope v2 for `encryptWithPeerPublic`/`decryptFromPeerPublic`
  with a `SHV2` marker, HKDF info `shary:envelope:v2`, and legacy direct-key
  decryption for old envelopes.
- Added recovery-secret generation, local storage inside the encrypted
  credentials blob, a SHA-256 verifier, and a Settings “Recovery secret” card
  with show/hide/copy.
- Added App Check initialization in `App` (debug provider / Play Integrity) and
  an `X-Firebase-AppCheck` header on cloud requests.

### Backend

- Added `identity_erase_retries_v1` and retry processing:
  - failed Firebase Auth deletion is queued;
  - the cleanup scheduler retries with exponential backoff;
  - `user-not-found` counts as success;
  - cleanup returns `erase_retries_completed`.
- Added App Check enforcement modes (`off`, `monitor`, `enforce`) with
  `X-Firebase-AppCheck` verification on identity, upload, fetch, and decision
  routes. Default remains `off`.
- Added optional `recovery_verifier_b64` to identity registration and a new
  `POST /v2/identity/recover` endpoint that verifies the recovery secret and a
  new-key signature, then rotates the identity in a transaction. The `recover`
  rate-limit group is 5 requests per 60 seconds.
- Added `firebase/hosting/delete-account/` (`index.html`, `styles.css`,
  `app.js`) using the Firebase Auth REST API and the existing erase endpoint.
- Added Hosting rewrites for `/delete-account`, `/delete-account/**`, and
  `/v2/**`; `v2` normalizes a `/v2` prefix for Hosting-originated requests.
- Added backend API contract V1.4, freeze-status updates, and activity log
  `codex-call-0009.md`.

### Policy and privacy drafts

- Updated the Privacy Policy draft with account deletion, retention exceptions,
  local-vault retention, Play subscription wording, KDF/HKDF updates, and the
  web deletion URL.
- Added `docs/backlog/works/2026-11-05/data-safety-and-deletion-wording.md` with
  the Play Data Safety draft and open verification items.

## 3. Plan source

- [[docs/backlog/works/2026-10-31/lines/L6-security-and-identity/phase-1-identity-adr.md#7. Implementation outline]] → sections 7.1–7.6.
- [[docs/backlog/works/2026-11-05/current-state-and-line-focus-order.md]] → L6 first.
- [[docs/backlog/works/2026-11-05/l6-backend-concurrency-hardening.md]] → transactional baseline.

## 4. Viability and complexity

| Change | Viability | Complexity | Notes |
|---|---|---|---|
| Passphrase policy | High | Low | Client-side only; existing users are not locked out |
| KDF v2 for new users | High | Medium | Identity keys stay stable; existing vaults remain v1 |
| HKDF v2 | High | Medium | Pre-launch compatibility cutoff accepted |
| Recovery verifier + endpoint | High | Medium-high | Rotation UI remains |
| App Check code | High | Medium | Console registration and enforce rollout remain |
| Erasure retry/outbox | High | Medium | Scheduler must be running |
| Web deletion page | High | Medium | Hosting deploy and support channel remain |
| Policy/Data Safety | High | Low | Lawyer review and Play submission remain |

## 5. Design decisions

1. **Freeze identity derivation; version the vault.** Raising the identity KDF
   would change Ed25519/X25519 public keys and break existing identities. New
   registrations use a separate 600k vault derivation; identity keys remain on
   the legacy 200k path. Existing vault migration is a follow-up.
2. **Versioned envelope magic.** New relay envelopes start with `SHV2`; legacy
   envelopes decrypt with the raw ECDH key. Old app versions cannot read new
   envelopes; acceptable pre-launch.
3. **Symmetric recovery verifier for MVP.** The recovery secret is 32 random
   bytes; the server stores only
   `SHA256("shary:recovery:v1:" + secret)`. The secret is sent only during
   recovery over TLS and is never stored server-side. A recovery keypair remains
   a post-launch hardening option.
4. **App Check is opt-in at the server.** The code supports `off`, `monitor`,
   and `enforce`; production stays `off` until Firebase Console registration and
   device testing are complete.
5. **Erasure retries are durable.** Failed Auth deletion creates a retry task
   with capped exponential backoff; the existing cleanup scheduler processes it.
6. **Web deletion uses the Auth REST API directly.** No third-party SDK or CDN;
   the page talks to Firebase Auth and the same-origin `/v2/identity/erase`
   Hosting rewrite.
7. **Policy wording matches behavior.** The policy says local vault data remains,
   Play subscriptions are separate, and a failed Auth deletion is retried.

## 6. Implementation plan

1. Add passphrase policy and tests.
2. Add vault KDF versioning and v2 derivation; wire sign-up/sign-in.
3. Add HKDF envelope v2 with legacy decryption; add tests.
4. Add recovery secret generation, storage, verifier, and Settings display.
5. Add backend recovery verifier/endpoint and tests.
6. Add erasure retry/outbox and tests.
7. Add backend App Check modes and tests.
8. Add Android App Check initialization and request header.
9. Add the web deletion page, Hosting rewrites, and static tests.
10. Update Privacy Policy, Data Safety, contracts, ADR, and backlog.

## 7. Validation

- Backend: `py -m pytest -q -W error` → **60 passed**.
- Android: `:app:compileDebugKotlin` → passed.
- Android: full `:app:testDebugUnitTest` → passed.
- Android: `:app:lintDebug` → passed.
- New Android tests: `PassphrasePolicyTest`, `KeyDerivationTest`,
  `EnvelopeV2Test`, `RecoverySecretTest`.
- New backend tests: erasure retry, App Check modes, recovery rotation/replay,
  Hosting page/rewrites, Hosting `v2` path normalization.
- Manual device checks remain for App Check, recovery-secret display/copy, and
  the web page after deploy.

## 8. Result summary

Implemented locally:

- passphrase policy;
- KDF versioning and 600k for new local vaults;
- HKDF envelope v2 with legacy decrypt;
- recovery verifier, recovery endpoint, local secret storage, Settings display;
- App Check client/backend code and tests;
- erasure retry/outbox;
- public web deletion page and Hosting rewrites;
- Privacy Policy and Data Safety drafts.

Not complete:

- existing-user KDF migration (applied 2026-11-29; on-login re-encryption);
- recovery-secret rotation for an unlocked session (applied 2026-11-29); the
  destructive “lost password/new device” reset is still pending;
- App Check Firebase Console registration, Play Integrity setup, monitor →
  enforce rollout, and device testing; the web deletion page must get a web
  App Check provider or a reviewed exemption before enforcement;
- Hosting/backend deployment and production smoke tests;
- Firebase Web app registration and a web API key in
  `hosting/delete-account/config.js` (the checked-in placeholder must be
  replaced; do not reuse an Android-restricted key);
- support mailbox for users who lost email access;
- lawyer review, Spanish translation, final retention periods, and Play Data
  Safety submission.

No deployment, GCP mutation, external contact, or purchase was made.
