# Contacts screen boundary

The Contacts section (legacy `user` naming) follows the same split as Fields so
layouts, screen state, and business state can change independently.

| Path | Responsibility |
|---|---|
| `UserScreen.kt` | Navigation entry point (`UsersScreen`); delegates to `ContactsHost`. |
| `ContactsHost.kt` | Resolves Hilt ViewModels, builds the presenter, owns snackbar/undo, lifecycle, clipboard, password change, navigation, and renders the shared dialogs/editor. |
| `contract/` | Pure `ContactsUiState`, `ContactsAction`, and `ContactsEffect`. No Android, Compose, Hilt, ViewModel, or domain-model imports. |
| `presentation/` | `ContactsPresenter` projects ViewModel flows, owns transient screen state, routes actions, and keeps the two selection handoffs separate. Host-only dialog state lives in `ContactsHostUiState`. |
| `variants/baseline/` | The current production Contacts layout, consuming only the contract. |
| `components/` | Shared contact dialogs and `ContactTagPicker`. Keep them host-side. |

## Rules

1. A variant imports only `contract/`, shared UI components, theme/design
   tokens, and Compose. It must not import `viewmodels`, `infrastructure`,
   `core.domain.models`, or Hilt.
2. Keep the legacy selection double source:
   - `cacheUsers(...)` is the send-flow handoff.
   - `persistSelectedUsers()` is the stop-time handoff.
   Do not collapse them into one.
3. The contact-tag editor ViewModel and `ContactTagPicker` stay host-side.
4. Detail delete clears selection only when the deleted contact was selected.
5. `setOutgoingRecipients` is suspend and nullable; a null result must show the
   existing "Unable to persist the request review draft" message.
6. New Contacts variants go under `variants/<name>/` and are wired in
   `ContactsHost` behind `LocalUiVariant`.
