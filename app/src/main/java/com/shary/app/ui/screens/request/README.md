# Requests screen boundary

The Requests section is split so that layouts, screen state, and business state
can change independently.

| Path | Responsibility |
|---|---|
| `RequestScreen.kt` | Navigation entry point; delegates to `RequestsHost`. |
| `RequestsHost.kt` | Resolves Hilt ViewModels, builds the presenter, owns snackbar/undo, lifecycle, biometrics, and renders the shared dialogs. |
| `contract/` | Pure variant-facing `RequestsUiState`, `RequestsAction`, and one-shot `RequestsEffect`. No Android, Compose, Hilt, ViewModel, or domain imports. |
| `presentation/` | `RequestsPresenter` projects ViewModel flows into the contract, owns transient screen state, and routes actions back. Host-only dialog state stays in `RequestsHostUiState`. |
| `variants/baseline/` | The current production layout, consuming only `RequestsUiState` + `RequestsAction`. |
| `utils/` | Shared dialogs (add request, detail, inbox review). Dialogs stay host-side; do not fork them into variants. |

## Rules

1. A variant imports only `contract/`, shared UI components, theme/design
   tokens, and Compose. It must not import `viewmodels`, `infrastructure`,
   `core.domain.models`, or Hilt.
2. Selection is mode-dependent: received mode selects the active received
   request, sent mode selects the outgoing requested-key draft. Do not flatten
   it into a field-style key selection.
3. Search changes clear the active received workflow; keep that behaviour in the
   presenter.
4. Inbox review keeps the decision receipt protocol and auto-closes only after
   the receipt is consumed with no pending items left.
5. `prepareResponse` stays suspend/nullable; the presenter launches it in the
   host scope so navigation cancels it like before.
6. New Requests variants go under `variants/<name>/` and are wired in
   `RequestsHost` behind `LocalUiVariant`.
