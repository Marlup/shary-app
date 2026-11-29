# Data Safety and Deletion Wording (Draft)

Date: 2026-11-05
Status: Working draft; Play Console submission and lawyer review pending
Owner: Founder (single-owner project)
Scope: Align the Play Data Safety answers, Privacy Policy, and in-app/web
deletion behavior.

## 1. Deletion paths

| Path | Status | Wording |
|---|---|---|
| In-app | Implemented | Settings → Delete cloud account |
| Web | Page implemented at `hosting/delete-account`; deploy pending | `https://shary-21b61.web.app/delete-account` |
| Cannot sign in | Password reset on the web page; support fallback | Use the support contact on the Play listing; never send the password or recovery secret |

Deleting the account removes the cloud identity, relay payloads/requests/
decisions, MCP grants/devices/agent profiles/tokens, and the Firebase
Authentication user. The backend queues and retries a failed Firebase Auth
deletion. The local vault, exported `.sharyvault` files, and any legally
required records are outside that deletion. Play subscriptions must be cancelled
separately.

## 2. Play Data Safety draft

| Question | Draft answer | Notes |
|---|---|---|
| Does the app collect or share user data? | Yes | Required for account, relay, MCP, and abuse prevention |
| Data types: personal info | Email address | Verified account email |
| Data types: app info and performance | Verify Firebase Analytics | Dependency exists; no explicit `logEvent` calls found. Confirm whether collection is active; disable if not needed |
| Data types: messages / files and docs | Encrypted relay ciphertext and request payloads | Stored as ciphertext; do not describe as readable content |
| Data types: device or other IDs | Firebase UID; MCP device ID | MCP device IDs are owner-scoped |
| Data encrypted in transit | Yes | HTTPS; Firebase Auth and Cloud Functions |
| Data deletion request | Yes | In-app and web URL above |
| Account deletion URL | `https://shary-21b61.web.app/delete-account` | Deploy before Play submission |
| Data shared with third parties | Firebase/Google Cloud as processors; no sale | Confirm the final processor list |
| Data used for advertising | No | Confirm Firebase Analytics is not used for ads |
| Data used for analytics | Verify | See Firebase Analytics note |
| Users can request data deletion without reinstalling | Yes | Web page |

## 3. Retention wording to confirm

- Cloud relay ciphertext and decisions: default 7 days, maximum 14 days.
- Cloud identity: until deletion or verified-email erasure.
- Firebase Authentication user: deleted with the account; retried if the first
  attempt fails.
- Security logs: `[insert actual retention period]`.
- Local vault and exported backup files: remain on the user's device/files until
  the user deletes them.
- Legal/tax records: `[list or state none]`.
- Play subscriptions: handled by Google Play; deletion does not cancel them.

## 4. Open verification items

1. Confirm whether Firebase Analytics is active and whether it sends events.
2. Confirm the Cloud Logging retention period and whether any logs contain
   non-hashed identifiers.
3. Confirm there are no legal/tax records that survive account deletion.
4. Replace the support-placeholder wording with the published support channel.
5. Register a Firebase Web app/API key, replace the placeholder in
   `hosting/delete-account/config.js`, deploy the web page, and add the URL to
   the Play Console Data Safety form.
6. Lawyer review, Spanish translation, and a final read-through against the
   implemented behavior.

## 5. Consistency checklist

- Privacy Policy, Data Safety, in-app dialog, and web page use the same list of
  deleted and retained data.
- All four say Play subscriptions are cancelled separately.
- All four say the local vault is not deleted remotely.
- All four say a failed Firebase Auth deletion is retried.
- No wording claims immediate deletion of security logs or backups unless that
  is true.
