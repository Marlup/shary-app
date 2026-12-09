# Connectors screen boundary

The Connectors section (MCP capability, active vault grants, policy, audit) is
split so layouts, screen state, and business state can change independently.

| Path | Responsibility |
|---|---|
| `ConnectorsScreen.kt` | Navigation entry point; delegates to `ConnectorsHost`. Keeps the existing `ConnectorsScreen(navController, onLogout)` signature and the `ConnectorsContent(...)` baseline shim used by the instrumented test. |
| `ConnectorsHost.kt` | Resolves the Hilt ViewModels, owns the screen chrome (top bar, section navigation, snackbar), the password dialog, the field-password event collection, and variant selection. Renders dialogs/actions only. |
| `contract/ConnectorsUiState.kt` | Pure variant-facing state: capability switch, display-ready grant rows, fixed policy rows, audit rows, counts, inline message, endpoint. No Android, Compose, Hilt, ViewModel, or domain types. |
| `contract/ConnectorsAction.kt` | `SetMcpEnabled`, `RevokeGrant`, `RevokeAll`. Intent only. |
| `presentation/ConnectorsBindings.kt` | `ConnectorsStateSource` (repository/coordinator flows, counts only) and `ConnectorsCommandSink` (ViewModel calls). |
| `presentation/ConnectorsPresenter.kt` | Projects flows into `ConnectorsUiState` and routes actions. Keeps the pre-variant selection rules: active `grant_` clients only, newest first; last five audit events, newest first. |
| `presentation/ConnectorUiFormatting.kt` | Pure projection of grant/audit display strings, including the exact legacy one-line grant summary and `yyyy-MM-dd HH:mm` timestamps. |
| `presentation/ConnectorsPolicyProjection.kt` | The read-only security-model rows (sensitive fields, write access, local authentication) in one tested place. |
| `variants/baseline/` | Current production layout; byte-for-byte copy and behaviour. |
| `variants/ledger/` | Register layout: paper, hairlines, monospaced facts, one green accent. |
| `variants/canvas/` | Warm record layout: ivory cards, serif names, terracotta action, teal trust. |
| `variants/console/` | Dark console: panels, lime switch, cyan trust values, mono audit log. |
| `variants/ConnectorsVariantSupport.kt` | Pure helpers shared by variants (tone glyph, monogram, grant breakdown). |

## Boundary decision

A neutral contract **is** used here (rather than a bare immutable holder) because
four layouts must render identical grant summaries, audit strings, counts, and
policy claims; the presenter is the only place that can guarantee that.

There is deliberately **no `ConnectorsEffect`**:

- every outcome of a connector action is reflected in `ConnectorsUiState` by the
  connector ViewModel (inline message, revoke results, capability copy);
- navigation, the password dialog, and the OAuth/approval dialogs stay in the
  host (`RemoteMcpDialogs` remains in `MainActivity`), so no one-shot event has
  to cross the contract.

The host still owns the Scaffold/top bar/bottom navigation and calls the variant
for the content body only. That is the smallest boundary that keeps baseline
pixel-identical while letting Ledger/Canvas/Console replace the list, status,
policy, and audit surfaces.

## Rules

1. A variant imports only `contract/`, `core/designsystem`, Compose, existing
   `ui/components`, theme tokens, and pure `variants/` helpers. It must not
   import `viewmodels`, `infrastructure`, `core.domain`, or Hilt
   (`UiVariantArchitectureTest` scans `ui/connector/variants`).
2. Variants never hold a `ConnectorClient`, `ConnectorAuditEvent`, pending
   operation, or renewal credential; they receive display strings, tones, and
   the `clientId` key.
3. Revocation stays available even when the MCP capability is disabled; the
   disabled capability always renders its specific consequence text. Status is
   always a label plus glyph, never colour alone; interactive targets are at
   least 48 dp.
4. Policy rows describe only the enforced model
   (`SensitiveFieldMcpPolicy`, preview/approval, biometric approval). Do not add
   encryption, anonymity, or delivery guarantees that the transport does not
   provide.
5. Do not change MCP transport, the OAuth boundary, pairing/refresh use cases,
   connector storage, or the security policy. This slice is presentation only.

## Verification

- Connector contract/presenter/formatting/variant tests:
  `.\gradlew.bat :app:testLabDebugUnitTest --tests "com.shary.app.ui.connector.*"`
- Full gate:
  `.\gradlew.bat :app:assembleDebug :app:testLabDebugUnitTest --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process`

Manual checks still required on device/emulator because no Compose screenshot
harness covers this screen yet: OAuth approval and renewal dialogs, pending
operation approve/reject biometric flow, revoke-one/revoke-all failure messages,
capability toggle reaching the backend, font-scale layout, and TalkBack reading
order for the audit list.
