# Sign-in screen boundary

Sign-in is a small, security-sensitive screen, so it uses a **host + immutable
state** boundary. Authentication, validation, and credential handling stay in
`AuthenticationViewModel` and its services; the variants only compose the form.

| Path | Responsibility |
|---|---|
| `LoginScreen.kt` | Navigation entry point; signature unchanged. Delegates to `LoginHost`. |
| `LoginHost.kt` | Resolves the Hilt ViewModels, prefills the remembered email, shows the password-changed notice, collects one-shot auth events, owns snackbars/navigation/loading, and applies variant-aware window chrome. Projects the form into `LoginUiState` and routes `LoginAction` back to the ViewModel. |
| `contract/` | Pure variant-facing `LoginUiState` and `LoginAction`. No Android, Compose, Hilt, ViewModel, or domain imports. |
| `presentation/LoginPresenter.kt` | `buildLoginUiState(input)`, the production button labels, remembered-email rule, and visibility descriptions. Pure and unit-tested. |
| `presentation/AuthWindowChrome.kt` | Host-owned status-bar colour/icon mapping for all four variants. Shared with the Create-account host; unit-tested. |
| `variants/baseline/` | The current production layout, expressed through the contract. Visually and behaviourally unchanged. |
| `variants/ledger/` | Paper register: monospaced kicker/labels, ruled white fields, one deep-green action. |
| `variants/canvas/` | Warm record: ivory surface, serif heading, card inputs, terracotta action. |
| `variants/console/` | Dark console: status row, uppercase bordered fields, lime action. |

## Rules

1. A variant imports only `contract/`, `core/designsystem`, Compose, existing
   `ui.components`, theme tokens, the shared auth visual primitives in
   `ui/screens/auth/variants/<variant>/`, and pure helpers. It must not import
   `viewmodels`, `infrastructure`, `core.domain`, or Hilt. Login and Logup share
   those primitives so one palette change does not drift between the two auth
   screens.
2. Every authentication call, validation message, error string, toast, and
   navigation decision stays host-owned. Layouts receive display-ready state and
   dispatch neutral actions.
3. `BASELINE` must remain visually and behaviourally identical; it keeps the
   original hero composition and `PasswordTextField`, not a redesign.
4. Password fields keep `PasswordVisualTransformation`, password keyboard type,
   and an explicit show/hide control with a 48 dp target. Visibility state for
   the research layouts is host-owned; the baseline keeps the original
   component-local toggle.
5. Interactive controls keep at least 48 dp targets and pair colour with text,
   not colour alone.

## What is deliberately absent

The current sign-in screen has no biometric, recovery, or forgot-password route,
so no variant invents one. There is no inline passphrase-policy hint in the
production screen either; policy messages still arrive from the ViewModel after
submit. Variant headings are composition copy only and add no security claims.

## Verification

- Contract/presenter/chrome tests:
  `.\gradlew.bat :app:testLabDebugUnitTest --tests "com.shary.app.ui.screens.login.*"`
- Full gate:
  `.\gradlew.bat :app:assembleDebug :app:testLabDebugUnitTest --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process`

Manual device checks still required: keyboard/IME behaviour, password
visibility, remembered-email prefill on a cold start, snackbar placement, the
password-changed notice, loading scrim, rotation, and live variant switching.
