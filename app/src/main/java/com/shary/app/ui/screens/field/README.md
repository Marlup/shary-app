# Fields screen boundary

The Fields section is split so that layouts, screen state, and business state
can change independently.

| Path | Responsibility |
|---|---|
| `FieldScreen.kt` | Navigation entry point; delegates to `FieldsHost`. |
| `FieldsHost.kt` | Resolves Hilt ViewModels, builds the presenter, owns snackbar/undo, lifecycle, biometrics, clipboard, navigation, and renders the shared dialogs/editor. |
| `contract/` | Pure variant-facing `FieldsUiState`, `FieldsAction`, and one-shot `FieldsEffect`. No Android, Compose, Hilt, ViewModel, or domain-model imports. |
| `presentation/` | `FieldsPresenter` projects ViewModel flows into the contract, owns transient screen state, and routes actions back. Host-only dialog state stays in `FieldsHostUiState`. |
| `variants/baseline/` | The current production layout, consuming only `FieldsUiState` + `FieldsAction`. |
| `variants/ledger/` | Density-first register layout (paper, mono values, green accent). |
| `variants/canvas/` | Warm serif card layout (ivory, terracotta/teal). |
| `variants/console/` | Dark action-first layout (panels, lime, command search). |
| `components/` | Shared dialogs/editor (`FieldUiManagement` etc.). Dialogs stay host-side; do not fork them into variants. |

## Rules

1. A variant imports only `contract/`, `core/designsystem`, shared UI components,
   theme/design tokens, and Compose. It must not import `viewmodels`,
   `infrastructure`, `core.domain`, or Hilt.
2. Resolve keys in the presenter; variants receive display-ready rows and
   dispatch key-based actions.
3. Keep transient state (query, filter, dialogs, undo) in the presenter, not in
   a variant.
4. Preserve progressive decryption, undo ordering, and dialog snapshot
   semantics when changing the presenter.
5. New Fields variants go under `variants/<name>/` and are wired in
   `FieldsHost` behind `LocalUiVariant`.
