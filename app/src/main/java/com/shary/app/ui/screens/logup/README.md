# Create-account screen boundary

Create-account is a security-sensitive form, so it uses a **host + immutable
state** boundary. Sign-up validation, credential replacement, the credential
lock check, and cloud events stay in `AuthenticationViewModel` and its services;
the variants only compose the form.

| Path | Responsibility |
|---|---|
| `LogupScreen.kt` | Navigation entry point; signature unchanged. Delegates to `LogupHost`. |
| `LogupHost.kt` | Resolves the Hilt ViewModels, owns the credential store/cryptography entry points, the locked-credentials retry, toasts, snackbars, navigation, loading, and variant-aware window chrome. Projects the form into `LogupUiState` and routes `LogupAction` back to the ViewModel. |
| `contract/` | Pure variant-facing `LogupUiState` and `LogupAction`, including the exact production locked-credentials message. No Android, Compose, Hilt, ViewModel, or domain imports. |
| `presentation/LogupPresenter.kt` | `buildLogupUiState(input)`, the production button labels, and visibility descriptions. Pure and unit-tested. |
| `variants/baseline/` | The current production layout, expressed through the contract. Visually and behaviourally unchanged. |
| `variants/ledger/` | Paper register: monospaced labels, ruled white fields, green action, isolated red lock notice. |
| `variants/canvas/` | Warm record: ivory surface, serif heading, card inputs, terracotta action, soft lock notice. |
| `variants/console/` | Dark console: uppercase bordered fields, lime action, isolated red lock notice. |

## Rules

1. A variant imports only `contract/`, `core/designsystem`, Compose, existing
   `ui.components`, theme tokens, the shared auth visual primitives in
   `ui/screens/auth/variants/<variant>/`, and pure helpers. It must not import
   `viewmodels`, `infrastructure`, `core.domain`, or Hilt. Login and Logup share
   those primitives so one palette change does not drift between the two auth
   screens.
2. Every sign-up validation message, error string, toast, unlock decision, and
   navigation decision stays host-owned. Layouts receive display-ready state and
   dispatch neutral actions.
3. `BASELINE` must remain visually and behaviourally identical; it keeps the
   original hero composition and `PasswordOutlinedTextField`.
4. The production screen disables only email, username, and submit while
   creating an account. Passphrase fields stay editable, and the variants
   preserve that split rather than silently changing validation behaviour.
5. Password fields keep `PasswordVisualTransformation` and an explicit
   show/hide control with a 48 dp target. Both visibility values are host-owned
   because the production `AuthenticationViewModel` already owns them.
6. The locked-credentials notice uses the exact production copy and still calls
   the real `hasUsableCredentials` check; variants never decide unlock success.

## What is deliberately absent

The current create-account screen has no terms/consent control and no inline
passphrase-policy hint. Variants add neither. Passphrase-policy messages still
come from the existing `PassphrasePolicy` path after submit, through the same
ViewModel events and snackbar. Variant headings are composition copy only and
add no security claims.

## Verification

- Contract/presenter tests:
  `.\gradlew.bat :app:testLabDebugUnitTest --tests "com.shary.app.ui.screens.logup.*"`
- Full gate:
  `.\gradlew.bat :app:assembleDebug :app:testLabDebugUnitTest --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process`

Manual device checks still required: keyboard/IME behaviour, both password
visibility controls, locked-credentials retry success/failure, email
verification toast, anonymous-cloud toast, loading scrim, rotation, back
navigation, and live variant switching.
