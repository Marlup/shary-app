# L6 local close-out: KDF migration and recovery-secret rotation

Date: 2026-11-29
Status: Implemented and locally validated; deployment and independent review
remain external
Owner: Founder (single-owner project)

## 1. Scope

Finish the locally decidable L6 work listed in the 2026-11-05 checkpoint:

1. commit the accumulated L6 slices in both repositories as isolated commits;
2. implement the existing-user vault KDF v1 → v2 migration;
3. implement recovery-secret rotation in Settings and register the rotated
   verifier through `/v2/identity/recover`;
4. re-run Android and backend validation and record the remaining external
   gates.

## 2. Change list

### 2.1 Repository commits

- Android `feature/vault-export-import`: committed the passphrase policy,
  versioned vault KDF, HKDF envelope v2, recovery secret, App Check, erasure
  retry, web deletion page, and L6 planning/docs batch.
- Backend `develop`: committed the recovery endpoint, App Check modes, erasure
  retries, transactional rate limits/dedup, Hosting rewrites, deletion page, and
  tests. Unrelated pre-existing MCP and admin changes were left untouched.
- Backend `.gitignore`: added `.env` / `.env.*` with an `.env.example` exception
  so local Firebase/MCP environment files cannot be committed accidentally.

### 2.2 Vault KDF v1 → v2 migration

- Added `VaultKdfMigrator` and `VaultKdfMigratorImpl`.
- Migration runs on successful sign-in when the stored vault version is legacy
  and the credentials decrypt successfully.
- Fields, request fields, workflow-draft fields, and workflow matched-field keys
  are decoded and re-encrypted per entry. Delivery metadata, workflow drafts, and
  request metadata are preserved.
- Every encrypted entry is decoded with the source key and falls back to the
  target key, so a process stop after a partial write is recoverable on the next
  sign-in.
- The credentials blob is re-encrypted with the target derivation and written
  last. The version preference is updated only after all writes succeed.
- `loadCredentials` now accepts the version that actually opens the blob, which
  covers a crash between the credentials write and the preference update.
- Added explicit-version overloads to `LocalVault`, `CryptographyManager`, and
  `CryptographyManagerImpl` so migration does not mutate global KDF state.
- The migration refuses to run when the credentials file is missing and rolls
  back the DataStore snapshots and credentials blob if a write fails.

### 2.3 Recovery-secret rotation

- Added `RecoverySecret` as the single domain-separated verifier helper
  (`SHA256("shary:recovery:v1:" + 32-byte secret)`).
- Added `RotateRecoverySecretUseCase`. It requires the current password and the
  existing recovery secret, requests a fresh identity challenge nonce, signs the
  canonical recovery string with the current identity key, and calls
  `/v2/identity/recover` with the new verifier while keeping the same public
  keys.
- On success the new 32-byte secret replaces the in-memory secret and the
  encrypted credentials blob is rewritten. If that local write fails, the use
  case makes a best-effort request to restore the old verifier and then restores
  the old in-memory secret.
- Added `CloudService.requestIdentityChallenge` and `recoverIdentity`, plus the
  `ChallengeIdentityV2Payload` and `RecoverIdentityV2Payload` DTOs and endpoint
  constants.
- Added a Settings card action and confirmation dialog for rotation. The dialog
  asks for the current password and existing secret; the new secret is revealed
  in the existing recovery-secret card after success.
- Added `persistCurrentCredentials` to the authentication service so the rotated
  secret is stored in the same encrypted credentials blob as the other session
  data.

### 2.4 Tests and build configuration

- Added `VaultKdfMigratorTest` covering a full v1 → v2 migration, preservation of
  delivery metadata and workflow drafts, a partially migrated snapshot, and
  rollback after a simulated write failure.
- Added `RotateRecoverySecretUseCaseTest` covering a successful rotation and a
  wrong-password rejection before any backend call.
- Enabled `unitTests.isReturnDefaultValues = true` so Android stubs used by
  logging and other production helpers do not fail pure JVM tests.

## 3. Plan source

- [[docs/backlog/works/2026-11-05/current-state-and-line-focus-order.md]] → now
  queue item 1.
- [[docs/backlog/works/2026-10-31/lines/L6-security-and-identity/phase-plan.md]] →
  Phase 2 (key lifecycle) and Phase 3 (App Check).
- [[docs/backlog/works/2026-10-31/lines/L6-security-and-identity/phase-1-identity-adr.md]]
  → sections 7.3 recovery secret and 7.4 erasure.

## 4. Viability and complexity

| Change | Viability | Complexity | Risk |
|---|---|---|---|
| Commit existing slices | High | Low | Mixed working trees; explicit path staging avoided unrelated files |
| Vault KDF migration | High | Medium | Partial writes; mitigated with per-entry fallback and rollback |
| Recovery-secret rotation | High | Medium | Two systems must agree on the verifier; mitigated with cloud-first write and verifier rollback |
| Tests and docs | High | Low | None material |

## 5. Design decisions

1. **Identity KDF stays frozen at 200k.** Migration changes only the local-vault
   derivation so existing public keys and cloud identities remain stable.
2. **Migration is resumable, not transactional across DataStores.** Each encrypted
   value is independently readable with either the old or the new key. This is
   safer than trying to make two DataStore files and a credentials file atomic.
3. **Credentials are the commit marker.** The version preference is written after
   the credentials blob, and `loadCredentials` can open either version during the
   transition.
4. **Recovery rotation requires both proofs.** The current password proves local
   possession; the old recovery secret proves recovery authorization. The current
   identity key signs the new verifier request.
5. **Public keys are unchanged during secret rotation.** Only the verifier moves;
   this avoids invalidating relay envelopes and MCP grants for a secret-only
   rotation.
6. **No destructive lost-password flow was added.** Erasing and rebuilding a local
   vault after a forgotten passphrase needs an explicit product decision and a
   destructive-confirmation design. The current change deliberately limits itself
   to rotation from an unlocked session.

## 6. Implementation plan (as executed)

1. Stage and commit the accumulated Android and backend L6 slices.
2. Add explicit-version KDF entry points and the migrator.
3. Wire migration into sign-in after local credentials validation.
4. Add recovery verifier helpers, cloud challenge/recover calls, and the rotation
   use case.
5. Add the Settings dialog and view-model state.
6. Add migration and rotation tests; run compile, full JVM tests, lint, and the
   backend suite.
7. Update the L6 status documents and indexes.

## 7. Validation plan

- `:app:compileDebugKotlin`.
- `:app:testDebugUnitTest`, including the new migration and rotation tests.
- `:app:lintDebug`.
- Backend `py -m pytest -q -W error` in `firebase/functions`.
- Link and table checks over the changed backlog documents.
- Manual device check: sign in with a v1 vault and confirm fields/requests remain
  readable and the version preference moves to v2; rotate the recovery secret
  and confirm the old secret is rejected by a fresh recovery attempt.

## 8. Result summary

Validation completed on 2026-11-29:

- Android `:app:compileDebugKotlin` — passed.
- Android full `:app:testDebugUnitTest` — passed, including
  `VaultKdfMigratorTest` and `RotateRecoverySecretUseCaseTest`.
- Android `:app:lintDebug` — passed.
- Backend `py -m pytest -q -W error` — 60 passed.
- Link and table checks over the changed backlog documents — clean.
- `git diff --check` — clean in both repositories.
- Read-only tracked-file secret scan for API keys and private keys — clean; the
  local `.env.shary-21b61` file is now ignored.

Implemented and locally validated. The local L6 code gaps listed in the
checkpoint are closed except for the product-gated destructive lost-password
flow. Remaining work is external or needs a separate design:

- Firebase Console App Check registration, Play Integrity/debug-token setup,
  monitor → enforce rollout, and a web App Check provider or reviewed exemption;
- Firebase Web app/API key replacement in `hosting/delete-account/config.js`,
  Hosting and Functions deployment, and production smoke tests;
- lawyer review, Spanish policy/terms, support mailbox, retention confirmation,
  and Play Data Safety submission;
- independent L6 review and SCR re-audit;
- lost-password/new-device destructive vault reset UX;
- password-change identity rotation and its crash-safe journal. The current
  password-change flow changes the local passphrase without rotating the cloud
  identity or updating the Firebase password, so it must not be treated as
  production-ready until this is designed and tested.
