# Raw Order Backup — Continue L6

Date: 2026-11-05

## Verbatim instruction

> Continue with L6

## Work performed

- Added backend email-verified identity erasure (`/v2/identity/erase`).
- Added owner-scoped relay and MCP cleanup plus Firebase Auth deletion.
- Added the Android Settings deletion flow and cloud client call.
- Added backend tests; all 24 backend tests pass.
- Updated the L6 ADR, L2 rights map, L3 deletion checklist, action map, and
  technical overview.

## Durable output

- Work log: [[docs/backlog/works/2026-11-05/l6-account-erasure.md]]
- Backend contract: `shary-backend/firebase/docs/BACKEND_API_CONTRACT_V1_2.md`
- Android deletion UI: `app/src/main/java/com/shary/app/ui/screens/settings/SettingsScreen.kt`
- Cloud client: `app/src/main/java/com/shary/app/infrastructure/services/cloud/CloudServiceImpl.kt`
