package com.shary.app.ui.screens.user

import android.content.Context
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.shary.app.core.domain.interfaces.events.FieldEvent
import com.shary.app.core.domain.models.UserDomain
import com.shary.app.core.domain.types.enums.ContactSortByParameter
import com.shary.app.core.domain.types.enums.Tag
import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.core.variants.UiVariant
import com.shary.app.ui.components.SharyModalAction
import com.shary.app.ui.screens.field.components.ChangePasswordDialog
import com.shary.app.ui.screens.home.utils.Screen
import com.shary.app.ui.screens.user.components.AddCopyUserDialog
import com.shary.app.ui.screens.user.components.AddUserDialog
import com.shary.app.ui.screens.user.components.EditContactTagDialog
import com.shary.app.ui.screens.user.components.UserDetailDialog
import com.shary.app.ui.screens.user.components.UserEditorDialog
import com.shary.app.ui.screens.user.contract.ContactsAction
import com.shary.app.ui.screens.user.contract.ContactsEffect
import com.shary.app.ui.screens.user.contract.ContactsNavigationTarget
import com.shary.app.ui.screens.user.presentation.ContactsCommandSink
import com.shary.app.ui.screens.user.presentation.ContactsEditorTarget
import com.shary.app.ui.screens.user.presentation.ContactsHostGateway
import com.shary.app.ui.screens.user.presentation.ContactsHostUiState
import com.shary.app.ui.screens.user.presentation.ContactsPresenter
import com.shary.app.ui.screens.user.presentation.ContactsStateSource
import com.shary.app.ui.screens.user.variants.baseline.BaselineContactsScreen
import com.shary.app.ui.screens.user.variants.canvas.CanvasContactsScreen
import com.shary.app.ui.screens.user.variants.console.ConsoleContactsScreen
import com.shary.app.ui.screens.user.variants.ledger.LedgerContactsScreen
import com.shary.app.ui.utils.CopyFeedback
import com.shary.app.ui.variants.LocalUiVariant
import com.shary.app.viewmodels.clipboard.ClipboardViewModel
import com.shary.app.viewmodels.configuration.SettingsViewModel
import com.shary.app.viewmodels.field.FieldViewModel
import com.shary.app.viewmodels.request.RequestViewModel
import com.shary.app.viewmodels.tag.TagEditorOperationState
import com.shary.app.viewmodels.user.ContactEditorOperationState
import com.shary.app.viewmodels.user.ContactTagViewModel
import com.shary.app.viewmodels.user.UserEvent
import com.shary.app.viewmodels.user.UserViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Host boundary for the Contacts screen.
 *
 * Resolves the Hilt ViewModels once, builds the presenter, renders the shared
 * dialogs/editor/snackbar host, and hands only neutral state/actions to the
 * selected layout variant.
 */
@Composable
fun ContactsHost(
    navController: NavHostController,
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val userViewModel: UserViewModel = hiltViewModel()
    val contactTagViewModel: ContactTagViewModel = hiltViewModel()
    val fieldViewModel: FieldViewModel = hiltViewModel()
    val requestViewModel: RequestViewModel = hiltViewModel()
    val settingsViewModel: SettingsViewModel = hiltViewModel()
    val clipboardViewModel: ClipboardViewModel = hiltViewModel()

    val contactTags by contactTagViewModel.tags.collectAsState()
    val contactTagEditorState by contactTagViewModel.editorOperationState.collectAsState()

    val stateSource = remember(
        userViewModel,
        fieldViewModel,
        requestViewModel,
        settingsViewModel
    ) {
        ViewModelContactsStateSource(
            userViewModel = userViewModel,
            fieldViewModel = fieldViewModel,
            requestViewModel = requestViewModel,
            settingsViewModel = settingsViewModel
        )
    }
    val commands = remember(userViewModel, fieldViewModel, requestViewModel) {
        ViewModelContactsCommands(
            userViewModel = userViewModel,
            fieldViewModel = fieldViewModel,
            requestViewModel = requestViewModel
        )
    }
    val gateway = remember(context, clipboardViewModel, fieldViewModel) {
        AndroidContactsHostGateway(
            context = context,
            clipboardViewModel = clipboardViewModel,
            fieldViewModel = fieldViewModel
        )
    }
    val presenter = remember(stateSource, commands, gateway, scope) {
        ContactsPresenter(
            source = stateSource,
            commands = commands,
            host = gateway,
            scope = scope
        )
    }

    val state by presenter.state.collectAsState()
    val hostState by presenter.hostState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = rememberUpdatedState(LocalLifecycleOwner.current)

    LaunchedEffect(presenter) {
        var messageJob: Job? = null
        presenter.effects.collect { effect ->
            when (effect) {
                is ContactsEffect.ShowMessage -> {
                    messageJob?.cancel()
                    messageJob = launch {
                        snackbarHostState.showSnackbar(effect.message)
                    }
                }

                is ContactsEffect.ShowUndoMessage -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    launch {
                        val result = snackbarHostState.showSnackbar(
                            message = effect.message,
                            actionLabel = "Undo",
                            duration = SnackbarDuration.Long
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            presenter.onUndoDelete()
                        }
                    }
                }

                is ContactsEffect.Navigate -> navigate(navController, effect.target)
                is ContactsEffect.NavigateToRequestReview -> navController.navigate(
                    Screen.SummaryRequest.reviewRoute(effect.requestId)
                )

                ContactsEffect.Logout -> onLogout()
            }
        }
    }

    DisposableEffect(lifecycleOwner.value) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> presenter.onScreenStarted()
                Lifecycle.Event.ON_STOP -> presenter.onScreenStopped()
                else -> Unit
            }
        }
        val lifecycle = lifecycleOwner.value.lifecycle
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    when (LocalUiVariant.current) {
        UiVariant.BASELINE -> BaselineContactsScreen(
            state = state,
            onAction = presenter::onAction,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        )

        UiVariant.LEDGER -> LedgerContactsScreen(
            state = state,
            onAction = presenter::onAction,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        )

        UiVariant.CANVAS -> CanvasContactsScreen(
            state = state,
            onAction = presenter::onAction,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        )

        UiVariant.CONSOLE -> ConsoleContactsScreen(
            state = state,
            onAction = presenter::onAction,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        )
    }

    RenderContactsDialogs(
        hostState = hostState,
        contactTags = contactTags,
        contactTagEditorState = contactTagEditorState,
        onCreateTag = contactTagViewModel::submitAddTag,
        onResetTagEditorState = contactTagViewModel::resetEditorOperationState,
        presenter = presenter
    )
}

@Composable
private fun RenderContactsDialogs(
    hostState: ContactsHostUiState,
    contactTags: List<Tag>,
    contactTagEditorState: TagEditorOperationState,
    onCreateTag: (String, Color) -> Unit,
    onResetTagEditorState: () -> Unit,
    presenter: ContactsPresenter
) {
    hostState.detailUser?.let { user ->
        UserDetailDialog(
            user = user,
            onDismiss = presenter::dismissDetail,
            onEdit = presenter::editDetailContact,
            onCopyEmail = presenter::copyDetailEmail,
            onCreateSimilar = presenter::duplicateDetailContact,
            onDelete = presenter::deleteDetailContact,
            onChangeTag = presenter::changeDetailTag,
            flowAction = hostState.detailFlowCta?.let { cta ->
                SharyModalAction(
                    label = cta.label,
                    enabled = true,
                    onClick = presenter::detailFlowPrimaryClicked
                )
            }
        )
    }

    when (val editor = hostState.editor) {
        ContactsEditorTarget.Add -> AddUserDialog(
            onDismiss = presenter::dismissEditor,
            onAddUser = presenter::submitEditor,
            isSaving = hostState.editorSaving,
            errorMessage = hostState.editorError,
            availableTags = contactTags,
            onCreateTag = onCreateTag,
            tagEditorState = contactTagEditorState,
            onResetTagEditorState = onResetTagEditorState
        )

        is ContactsEditorTarget.Copy -> AddCopyUserDialog(
            targetUser = editor.source,
            onDismiss = presenter::dismissEditor,
            onAddUser = presenter::submitEditor,
            isSaving = hostState.editorSaving,
            errorMessage = hostState.editorError,
            availableTags = contactTags,
            onCreateTag = onCreateTag,
            tagEditorState = contactTagEditorState,
            onResetTagEditorState = onResetTagEditorState
        )

        is ContactsEditorTarget.Update -> UserEditorDialog(
            initial = editor.target,
            title = "Edit Contact",
            confirmLabel = "Save",
            onDismiss = presenter::dismissEditor,
            onConfirm = presenter::submitEditor,
            isSaving = hostState.editorSaving,
            errorMessage = hostState.editorError,
            availableTags = contactTags,
            onCreateTag = onCreateTag,
            tagEditorState = contactTagEditorState,
            onResetTagEditorState = onResetTagEditorState
        )

        null -> Unit
    }

    hostState.tagEditorUser?.let { user ->
        EditContactTagDialog(
            initialTag = user.tag,
            onDismiss = presenter::dismissTagEditor,
            onConfirm = presenter::submitTag
        )
    }

    if (hostState.changePasswordVisible) {
        ChangePasswordDialog(
            isLoading = hostState.changePasswordBusy,
            onDismiss = presenter::dismissChangePassword,
            onAccept = presenter::submitChangePassword
        )
    }
}

private fun navigate(navController: NavHostController, target: ContactsNavigationTarget) {
    when (target) {
        ContactsNavigationTarget.SETTINGS -> navController.navigate(Screen.Settings.route)

        ContactsNavigationTarget.LOGIN_AFTER_PASSWORD_CHANGE ->
            navController.navigate(Screen.Login.routeWithPasswordChanged(true)) {
                popUpTo(Screen.Fields.route) { inclusive = true }
                launchSingleTop = true
            }

        ContactsNavigationTarget.FIELDS -> navController.navigate(Screen.Fields.route)

        ContactsNavigationTarget.FIELDS_SECTION -> navController.navigate(Screen.Fields.route) {
            launchSingleTop = true
        }

        ContactsNavigationTarget.FIELD_REVIEW -> navController.navigate(Screen.SummaryField.route)

        ContactsNavigationTarget.CONNECTORS -> navController.navigate(Screen.Connectors.route) {
            launchSingleTop = true
        }

        ContactsNavigationTarget.REQUESTS_SECTION -> navController.navigate(Screen.Requests.route) {
            launchSingleTop = true
        }
    }
}

// ------------------------------------------------------------------ adapters

private class ViewModelContactsStateSource(
    private val userViewModel: UserViewModel,
    private val fieldViewModel: FieldViewModel,
    private val requestViewModel: RequestViewModel,
    private val settingsViewModel: SettingsViewModel
) : ContactsStateSource {
    override val users: StateFlow<List<UserDomain>> = userViewModel.users
    override val selectedUsers: StateFlow<List<UserDomain>> = userViewModel.selectedUsers
    override val filteredUsers: StateFlow<List<UserDomain>> = userViewModel.filteredUsers
    override val sortByParameter: StateFlow<ContactSortByParameter> = userViewModel.sortByParameter
    override val ascendingSortByMap: StateFlow<Map<ContactSortByParameter, Boolean>> =
        userViewModel.ascendingSortByMap
    override val isLoading: StateFlow<Boolean> = userViewModel.isLoading
    override val editorOperationState: StateFlow<ContactEditorOperationState> =
        userViewModel.editorOperationState
    override val settings: StateFlow<AppSettings> = settingsViewModel.settings
    override val passwordChangeLoading: StateFlow<Boolean> = fieldViewModel.isLoading
    override val userEvents: SharedFlow<UserEvent> = userViewModel.events
    override val fieldEvents: SharedFlow<FieldEvent> = fieldViewModel.events

    override fun anyFieldCached(): Boolean = fieldViewModel.anyFieldCached()

    override fun anyDraftFieldCached(): Boolean = requestViewModel.anyDraftFieldCached()
}

private class ViewModelContactsCommands(
    private val userViewModel: UserViewModel,
    private val fieldViewModel: FieldViewModel,
    private val requestViewModel: RequestViewModel
) : ContactsCommandSink {
    override fun updateSearch(query: String) = userViewModel.updateSearch(query)

    override fun toggleUser(user: UserDomain) = userViewModel.toggleUser(user)

    override fun clearSelectedUsers() = userViewModel.clearSelectedUsers()

    override fun cacheUsers(users: List<UserDomain>) = userViewModel.cacheUsers(users)

    override fun persistSelectedUsers() = userViewModel.persistSelectedUsers()

    override fun updateSort(parameter: ContactSortByParameter, ascending: Boolean) =
        userViewModel.updateSort(parameter, ascending)

    override fun refreshUsers() = userViewModel.refreshUsers()

    override fun submitEditorAddUser(user: UserDomain) =
        userViewModel.submitEditorAddUser(user)

    override fun submitEditorUpdateUser(original: UserDomain, updated: UserDomain) =
        userViewModel.submitEditorUpdateUser(original, updated)

    override fun resetEditorOperationState() = userViewModel.resetEditorOperationState()

    override fun updateTag(user: UserDomain, newTag: Tag) =
        userViewModel.updateTag(user, newTag)

    override fun deleteUsers(users: List<UserDomain>) = userViewModel.deleteUsers(users)

    override fun restoreDeletedUsers(users: List<UserDomain>) =
        userViewModel.restoreDeletedUsers(users)

    override fun clearFieldSelection() = fieldViewModel.clearSelectedFields()

    override suspend fun setOutgoingRecipients(users: List<UserDomain>): String? =
        requestViewModel.setOutgoingRecipients(users)
}

private class AndroidContactsHostGateway(
    private val context: Context,
    private val clipboardViewModel: ClipboardViewModel,
    private val fieldViewModel: FieldViewModel
) : ContactsHostGateway {
    override fun copyEmail(text: String, clearAfterSeconds: Int) {
        clipboardViewModel.copyText(
            label = "contact_email",
            text = text,
            sensitive = false,
            clearAfterSeconds = clearAfterSeconds
        )
        CopyFeedback.playSuccessTone()
    }

    override fun changePassword(
        oldPassword: String,
        newPassword: String,
        repeatNewPassword: String
    ) {
        fieldViewModel.changePasswordAndRewrapDataKey(
            context = context,
            oldPassword = oldPassword,
            newPassword = newPassword,
            repeatNewPassword = repeatNewPassword
        )
    }
}
