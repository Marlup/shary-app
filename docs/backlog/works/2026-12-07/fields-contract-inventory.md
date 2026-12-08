# Fields contract inventory (Phase 2 input)

- Date: 2026-12-07
- Source: read-only subagent inventory of the Fields, Contacts, and Requests screens
- Purpose: define the exact state/action surface for the `FieldsUiState` +
  `FieldsAction` + `FieldsPresenter` extraction without changing behavior.

## Fields state flows

| Flow | Owner | Type |
|---|---|---|
| `fields` | FieldViewModel | `StateFlow<List<FieldDomain>>` |
| `selectedFields` | FieldViewModel | derived from `_fields` × `_selectedKeys` |
| `filteredFields` | FieldViewModel | query/search/sort/ascending derived |
| `sortByParameter` | FieldViewModel | `StateFlow<SortByParameter>` |
| `ascendingSortByMap` | FieldViewModel | `StateFlow<Map<SortByParameter, Boolean>>` |
| `recoverableKeys` | FieldViewModel | `StateFlow<Set<String>>` |
| `isLoading` | FieldViewModel | used by ChangePasswordDialog |
| `editorOperationState` | FieldViewModel | `Idle/Saving/Saved/Failed` |
| `sessionDataState` | FieldViewModel | progressive decryption state |
| `cloudInboxItems` | FieldViewModel | `List<CloudInboxItem>` |
| `isCloudInboxLoading` | FieldViewModel | Boolean |
| `cloudState` | CloudViewModel | readiness/disabled reason |
| `settings` | SettingsViewModel | compact list, copy timing, inbox gates |
| `users` | UserViewModel | sender labels only |

## Transient UI state

Dialogs: add, add-copy, update, cloud inbox, edit tag, change password, stats.
Local: `searchQuery`, `activeFilter`, `sortExpanded`, `detailField`,
`quickActionField`, `snackbarMessage`, `autoInboxAttempted`,
`suppressNextMultiDeletedFeedback`, `hasLoggedFirstBatchRender`.

Dead or unused paths not to port: `openEditValueDialog` (never true),
`EditFieldAliasDialog`, `FieldEvent.Deleted`, `FieldViewModel.ascending`,
`SessionDataState.fieldLoadError` (not surfaced).

## Proposed contract

`FieldsUiState` (UI-only models):

- rows: `List<FieldRowUi>` (key, display value, alias, tag UI, typed label,
  sensitivity, selected)
- counts, selected keys, tag filters, active filter, query
- sort UI (parameter, ascending, options), sort menu visibility
- load state (first batch, decrypting remainder, skeleton, error)
- cloud availability, send-flow CTA UI
- detail UI (key, plain value, items, alias, tag, typed label, added label,
  MCP state)
- editor UI (`Add` / `Copy(sourceKey)` / `Update(targetKey, canRecover)` +
  saving/error)
- quick-tag target, stats dialog + stats
- cloud inbox UI (loading, items with resolved sender/sent/expiry/preview)
- change-password visibility/busy
- layout flags (compact list, copy long-press, vault nudge)

Domain values stay in the presenter; variants receive keys and UI projections.
`SendFlowCta` must be redefined in the contract because the current type is
`internal` in `ui.screens`.

### Action mapping

| Action | Mapping |
|---|---|
| `QueryChanged` | `fieldViewModel.updateSearch(q, SearchFieldBy.KEY)` |
| `TagFilterChanged` | presenter-local |
| `SortMenuToggled` | presenter-local |
| `SortOptionSelected` | `updateSort(parameter, nextAscending)`; new option starts descending |
| `SelectionToggled` | resolve key → field; `toggleFieldSelection` |
| `SelectionCleared` | `clearSelectedFields` |
| `CardTapped` | host sensitive gate → `showDetail(key)` |
| `CopyRequested` | host clipboard + feedback; presenter emits snackbar |
| `DuplicateRequested` | editor = Copy(key), detail stays open |
| `EditRequested` | detail = null; editor = Update(key, canRecover) |
| `ChangeTagRequested` | detail = null; quick-tag target |
| `DeleteRequested` | snapshot → suppression → delete → clear selection → undo snackbar → restore |
| `McpShareableChanged` | `setMcpShareable`; update detail snapshot; no feedback |
| `AddFieldRequested` | editor = Add |
| `EditorDraftSubmitted` | add or update with preserved `dateAdded` |
| `EditorDismissed` | clear editor; reset operation state |
| `RecoverPreviousValueRequested` | `recoverPreviousValue` |
| `QuickTagSubmitted` | non-editor `updateField` with new tag |
| `StatsToggled` | presenter-local |
| `CloudInboxRequested` | host gates (owner, Wi-Fi, biometric) then load |
| `CloudInboxAccepted/Rejected` | resolve pending item; accept/reject |
| `ChangePassword*` | host context; `changePasswordAndRewrapDataKey` |
| `ScreenStopped` | persist selection; reset transient UI state |

## Presenter vs host

Presenter: combines flows, owns transient state, maps actions/events, projects
UI models, resolves keys to domains, exposes one-shot effects (snackbar,
navigate-to-login, undo snapshot).

Host: Hilt ViewModels, nav controller, all dialog composables and the shared
`FieldUiManagement` editor, snackbar host/undo scope, context/biometrics/
clipboard, navigation, lifecycle.

## Behavior-preservation risks

1. Progressive decryption flags must keep banner-vs-skeleton thresholds.
2. Detail currently holds a domain snapshot; switching to key lookup can change
   values under an open dialog.
3. Undo ordering: snapshot, suppression flag, delete, clear, undo snackbar.
4. Detail delete clears selection unconditionally.
5. Duplicate-key keeps the editor open and shows inline + snackbar feedback.
6. Cloud inbox opens before load completes and stays open when empty.
7. Send CTA depends on a non-flow `anyCachedUser()` read; re-read on start/resume.
8. Sort defaults differ between Fields (first selection descends) and Contacts
   (ascends); do not normalize in a shared component.
9. `TagPicker` resolves ViewModels internally; keep it host-side until a later
   tag-editor contract.
10. `FieldsScreen` has no single-selection top actions; keep the bottom shelf
    only when nothing is selected.

## Contacts and Requests parity notes

Contacts: duplicate state/action shape; double source for selected emails
(`cacheUsers` vs `persistSelectedUsers`); tag editor lives in a second VM;
detail delete clears selection only if the deleted contact was selected;
`setOutgoingRecipients` is suspend and nullable.

Requests: selection is mode-dependent (active received request vs draft fields),
not a key set; search clears the active received workflow; inbox uses a decision
receipt protocol with auto-close; `prepareResponse` is suspend/nullable.

## Test gaps to fill in Phase 2

- `FieldsPresenterStateTest`: rows/filters/counts/detail/load/cloud/CTA.
- `FieldsPresenterActionTest`: every action maps to the intended VM call.
- `FieldsEventRoutingTest`: Saved closes the right dialog; AlreadyExists keeps
  it open; MultiDeleted suppression; password-change effect.
- `FieldsDeleteUndoTest`: ordering and restore.
- `FieldsLoadStateTest`: progressive state and first-render latch.
- Compose `BaselineFieldsScreenTest` from fake state.
- Move/duplicate `SendFlowCtaTest` if the CTA type relocates.
- Mirror for Contacts and Requests after Fields stabilizes.
