# Privacy Policy — DRAFT (working template, not legal advice)

> **Status:** Draft. Must be reviewed/approved by a qualified lawyer before
> publication. Per LSSI-CE 34/2002 and TRLGDCU, a **Spanish-language version is
> mandatory** for Spanish consumers; this English text is the working source.
> Replace every `[PLACEHOLDER]` before use.
>
> **Phase 1 review (2026-10-31):** Do not publish this draft as-is. The
> key-storage and "never leaves the device" claims need correction, Android
> backup is enabled, and the MCP, billing, support, and rights sections are
> incomplete. See
> [[docs/backlog/works/2026-10-31/lines/L2-privacy-and-data-governance/phase-1-data-map-and-ropa.md]]
> and
> [[docs/backlog/works/2026-10-31/lines/L3-consumer-contracts-and-store-compliance/phase-1-tos-and-store-gap-review.md]].
>
> **Phase 2 update (2026-11-05):** Android backup is now disabled; encrypted
> export/import exists; in-app and web deletion flows are implemented; new
> local vaults use the v2 600k KDF. This remains a working draft: lawyer review,
> Spanish translation, a support address, and the final Data Safety cross-check
> are still required.

**Controller:** `[Legal entity name, NIF, registered address, contact email]`
**Effective date:** `[date]`
**Supervisory authority:** Agencia Española de Protección de Datos (AEPD).

---

## 1. Summary

Shary is a local, offline-first encrypted vault for your personal fields, with
optional end-to-end encrypted sharing via email or a cloud relay, and optional
agent (MCP) access. Shary is designed so that **your vault content never leaves
your device in readable form**. This policy explains what we do and do not
process.

## 2. What we do NOT collect

- We do **not** read, store, or have access to the plaintext of your Fields or
  vault content. Data you share by email is prepared on your device and handed
  to your chosen sharing app. Data you share by cloud relay is encrypted on your
  device before upload; we only store **ciphertext**.
- We do **not** sell your data, and we do **not** use your data for advertising
  or profiling.

## 3. What we process, and why (lawful basis)

| Processing | Data | Lawful basis (GDPR Art. 6) |
|---|---|---|
| Account & identity registration | Email address (verified), public signing/encryption keys, key version, timestamps | 6(1)(b) performance of contract |
| Cloud relay (send/receive) | Encrypted ciphertext, sender/recipient hashes, timestamps, expiry | 6(1)(b) contract |
| Inbox decisions | Decision, reason code, decision ID, recipient hash | 6(1)(b) contract |
| Agent (MCP) access | Grant metadata, operation IDs, device ID, scope list | 6(1)(b) contract; 6(1)(a) consent for scopes |
| Abuse prevention | Rate-limit counters, IP-address-derived actor keys | 6(1)(f) legitimate interest (security) |
| Support | Whatever you send us | 6(1)(b) / 6(1)(a) |

## 4. Zero-knowledge disclosure (important)

Your identity keys are derived from your password and never leave your device.
**If you forget your password or lose your device, your vault data cannot be
recovered by you or by us.** Keep a secure copy of your recovery material and an
encrypted vault export. This is an intended privacy property, not a defect.

You can still erase the **cloud identity** with a verified email address even if
you lose the device or signing key. Cloud erasure does not delete the local
vault on your phone, and it does not recover vault content.

## 5. Retention

- Cloud relay ciphertext and decisions are deleted automatically after their
  expiry (default 7 days, maximum 14 days).
- Identity records are kept until you delete them or request erasure.
- Rate-limit counters and security logs are retained for short, security-related
  periods. Security-log retention: `[confirm and insert the actual period]`.
- Local vault data remains on your device until you delete it or uninstall the
  app. Android OS backup and device transfer are disabled for Shary data.

### Account deletion

You can delete your cloud account:

- in the app: **Settings → Delete cloud account**;
- on the web: `https://shary-21b61.web.app/delete-account`.

Deletion removes the cloud identity, relay payloads/requests/decisions, MCP
grants/devices/agent profiles/tokens, and the Firebase Authentication user. If
Firebase Authentication deletion temporarily fails, the request is queued and
retried by the backend until it succeeds.

Deletion does **not** delete the local vault on your phone, exported
`.sharyvault` files, or records that we must retain for legal or tax reasons
(`[list or state none]`). Export your vault before deleting the cloud account.
Deleting the Shary account does not cancel a Google Play subscription; cancel it
in Google Play.

## 6. Data subject rights (GDPR Art. 15–22)

You may request **access, rectification, erasure, restriction, portability, and
objection**. Your vault data lives on your device, so most of these are
exercisable directly in the app (export, delete). You can erase the cloud
identity from **Settings → Delete cloud account** or from the web page at
`https://shary-21b61.web.app/delete-account`. For other cloud records, contact
`[privacy email]`. You also have the right to lodge a complaint with the AEPD.

## 7. International transfers

Processing infrastructure is hosted in the EU (`europe-southwest1`). We do not
transfer personal data outside the EEA except where an adequacy decision or
appropriate safeguards (Standard Contractual Clauses) apply, via our processors.

## 8. Security (GDPR Art. 32)

End-to-end encryption (X25519 + AES-256-GCM with HKDF key separation, Ed25519
signatures), on-device key storage, hardware-backed key wrapping, verified-email
authentication, and transactional rate limiting and duplicate protection. New
local vaults use PBKDF2-HMAC-SHA256 at 600,000 iterations with a recorded KDF
version; existing vaults keep their recorded version until migrated. No security
measure is absolute; we maintain breach-notification procedures under Art.
33/34.

## 9. Children

The service is not directed at children under 14 (Spanish age of consent). We do
not knowingly process their data.

## 10. Contact

- Data protection: `[privacy email]`
- Supervisory authority: Agencia Española de Protección de Datos (aepd.es)

## 11. Changes

We will notify you of material changes via the app or email before they take
effect.
