# Raw order — UI variant architecture Phase 2

- Date: 2026-12-08
- Branch: `feature/ui-variant-architecture`
- Source: direct continuation of
  [[docs/backlog/orders_draft/2026-12-07/raw-order-ui-variant-architecture.md]]

## Verbatim user order

> Adelante con la 'Phase 2 is the Fields contract + presenter + host extraction'

## Operational interpretation

Proceed with Phase 2 of
[[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md]]:

1. Add `FieldsUiState`, `FieldsAction`, and UI-only models in the neutral Fields
   contract.
2. Add `FieldsPresenter` to combine the current Field/User/Cloud/Settings/
   Clipboard flows and route actions to the ViewModel.
3. Move transient Fields state behind the presenter.
4. Extract `FieldsHost` to own dialogs, snackbar/undo, editor, clipboard,
   biometrics, and navigation.
5. Make the baseline layout consume only contract state/actions.
6. Preserve behavior and add presenter tests.
