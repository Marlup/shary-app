# L6 — Email-Verified Account Erasure

Date: 2026-11-05
Status: Implemented backend + in-app; web deletion link pending
Owner: Founder (single-owner project)
Scope: First L6 slice from the local-first focus order.

## 1. What changed

Backend (`shary-backend`):

- Added `POST /v2/identity/erase`.
- Requires a Firebase ID token with a verified email and `{"confirm":"erase"}`.
- Deletes the cloud identity, relay payloads/requests/decisions/nonces, and owner
  MCP grants/devices/operations/agent profiles/refresh tokens/codes/invitations.
- Deletes the Firebase Auth user after data cleanup.
- Adds the `erase` rate-limit group at 5 requests per 60 seconds.
- Keeps the signed-key `/v2/identity/delete` path unchanged.
- Added `BACKEND_API_CONTRACT_V1_2.md` and updated the public freeze status.

Android (`sharydemo`):

- Added `CloudService.eraseUserIdentity`.
- Added `EraseIdentityV2Payload` and the `/v2/identity/erase` endpoint constant.
- Added Settings → Delete cloud account with a destructive confirmation dialog.
- The dialog warns about cloud data, local vault retention, export, and Play
  subscription cancellation.
- On success, credentials/runtime session are cleared; local vault files remain.

## 2. Security behavior

- No old signing key is required; the verified-email Firebase token is the proof.
- Explicit `confirm=erase` prevents accidental requests.
- Idempotent: a missing identity still returns `erased`.
- Firebase Auth deletion failure is logged and reported as `auth_deleted=false`.
- Rate-limited and logged with a hashed actor key.
- The local vault is not deleted; the user must export first.

## 3. Validation

- Backend `python -m pytest -q`: **24 passed**.
- Android `:app:compileDebugKotlin`: passed.
- Android full `:app:testDebugUnitTest`: passed.
- Android `:app:lintDebug`: passed.
- Manual device check: pending.
  1. Export the vault.
  2. Settings → Delete cloud account → Cancel; verify no change.
  3. Confirm deletion with a test account; verify sign-out and that the cloud
     identity/relay/MCP records are gone.
  4. Verify the local vault files remain and the user is warned they are
     inaccessible after sign-out.
  5. Confirm a Play subscription is not silently cancelled by the app.

## 4. Remaining

- Public web deletion link for users who cannot sign in.
- Offline recovery-secret rotation.
- KDF versioning/600k migration, HKDF for ECDH, passphrase policy.
- Rate-limit/dedup atomicity and App Check.
- Privacy Policy/Data Safety wording for deletion.
- Backend deployment of the new endpoint.

## 5. Plan source

- [[docs/backlog/works/2026-10-31/lines/L6-security-and-identity/phase-1-identity-adr.md]]
- [[docs/backlog/works/2026-11-05/current-state-and-line-focus-order.md]]
