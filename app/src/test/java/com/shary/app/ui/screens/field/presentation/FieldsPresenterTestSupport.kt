package com.shary.app.ui.screens.field.presentation

import androidx.compose.ui.graphics.Color
import com.shary.app.application.session.SessionDataState
import com.shary.app.core.domain.interfaces.events.FieldEvent
import com.shary.app.core.domain.interfaces.states.CloudState
import com.shary.app.core.domain.models.FieldDomain
import com.shary.app.core.domain.types.enums.SearchFieldBy
import com.shary.app.core.domain.types.enums.SortByParameter
import com.shary.app.core.domain.types.enums.Tag
import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.core.domain.types.valueobjects.CloudInboxItem
import com.shary.app.core.domain.types.valueobjects.FieldValueTypes
import com.shary.app.ui.screens.field.contract.FieldsEffect
import com.shary.app.viewmodels.field.FieldEditorOperationState
import java.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

internal class FakeFieldsStateSource : FieldsStateSource {
    override val fields = MutableStateFlow<List<FieldDomain>>(emptyList())
    override val selectedFields = MutableStateFlow<List<FieldDomain>>(emptyList())
    override val filteredFields = MutableStateFlow<List<FieldDomain>>(emptyList())
    override val recoverableKeys = MutableStateFlow<Set<String>>(emptySet())
    override val sortByParameter = MutableStateFlow(SortByParameter.KEY)
    override val ascendingSortByMap =
        MutableStateFlow(SortByParameter.entries.associateWith { false })
    override val isLoading = MutableStateFlow(false)
    override val editorOperationState =
        MutableStateFlow<FieldEditorOperationState>(FieldEditorOperationState.Idle)
    override val sessionDataState = MutableStateFlow(SessionDataState())
    override val cloudInboxItems = MutableStateFlow<List<CloudInboxItem>>(emptyList())
    override val isCloudInboxLoading = MutableStateFlow(false)
    override val cloudState = MutableStateFlow(
        CloudState(isOnline = true, isUserValidated = true)
    )
    override val settings = MutableStateFlow(AppSettings())
    override val events = MutableSharedFlow<FieldEvent>(extraBufferCapacity = 32)

    var cachedUser: Boolean = false

    override fun anyCachedUser(): Boolean = cachedUser
}

internal class RecordingFieldsCommands : FieldsCommandSink {
    val searches = mutableListOf<Pair<String, SearchFieldBy>>()
    val toggles = mutableListOf<FieldDomain>()
    val selectionSets = mutableListOf<List<FieldDomain>>()
    var clearSelectionCount: Int = 0
    val sorts = mutableListOf<Pair<SortByParameter, Boolean>>()
    val deletes = mutableListOf<List<FieldDomain>>()
    val restores = mutableListOf<List<FieldDomain>>()
    val mcpChanges = mutableListOf<Pair<FieldDomain, Boolean>>()
    val editorAdds = mutableListOf<FieldDomain>()
    val editorUpdates = mutableListOf<Pair<FieldDomain, FieldDomain>>()
    var resetEditorCount: Int = 0
    val recoveries = mutableListOf<FieldDomain>()
    val updates = mutableListOf<Pair<FieldDomain, FieldDomain>>()
    val cloudLoads = mutableListOf<String>()
    val cloudAccepts = mutableListOf<Pair<String, CloudInboxItem>>()
    val cloudRejects = mutableListOf<Pair<String, CloudInboxItem>>()

    override fun updateSearch(query: String, attribute: SearchFieldBy) {
        searches += query to attribute
    }

    override fun toggleFieldSelection(field: FieldDomain) {
        toggles += field
    }

    override fun setSelectedFields(fields: List<FieldDomain>) {
        selectionSets += fields
    }

    override fun clearSelectedFields() {
        clearSelectionCount += 1
    }

    override fun updateSort(parameter: SortByParameter, ascending: Boolean) {
        sorts += parameter to ascending
    }

    override fun deleteFields(fields: List<FieldDomain>) {
        deletes += fields
    }

    override fun restoreDeletedFields(fields: List<FieldDomain>) {
        restores += fields
    }

    override fun setMcpShareable(field: FieldDomain, shareable: Boolean) {
        mcpChanges += field to shareable
    }

    override fun submitEditorAddField(field: FieldDomain) {
        editorAdds += field
    }

    override fun submitEditorUpdateField(field: FieldDomain, newField: FieldDomain) {
        editorUpdates += field to newField
    }

    override fun resetEditorOperationState() {
        resetEditorCount += 1
    }

    override fun recoverPreviousValue(field: FieldDomain) {
        recoveries += field
    }

    override fun updateField(field: FieldDomain, newField: FieldDomain) {
        updates += field to newField
    }

    override fun loadCloudInbox(email: String) {
        cloudLoads += email
    }

    override fun acceptCloudInboxItem(email: String, item: CloudInboxItem) {
        cloudAccepts += email to item
    }

    override fun rejectCloudInboxItem(email: String, item: CloudInboxItem) {
        cloudRejects += email to item
    }
}

internal data class ClipboardCall(
    val text: String,
    val sensitive: Boolean,
    val clearAfterSeconds: Int
)

internal class FakeFieldsHostGateway : FieldsHostGateway {
    var ownerEmail: String = "owner@example.com"
    var onWifi: Boolean = true
    var sensitiveAuthSucceeds: Boolean = true
    var cloudAuthSucceeds: Boolean = true
    var sensitiveAuthCalls: Int = 0
    var cloudAuthCalls: Int = 0
    val copies = mutableListOf<ClipboardCall>()
    val passwordChanges = mutableListOf<Triple<String, String, String>>()

    override fun ownerEmail(): String = ownerEmail

    override fun isOnWifi(): Boolean = onWifi

    override fun authenticateSensitive(onAuthorized: () -> Unit, onError: (String) -> Unit) {
        sensitiveAuthCalls += 1
        if (sensitiveAuthSucceeds) onAuthorized() else onError("auth unavailable")
    }

    override fun authenticateCloudInbox(onAuthorized: () -> Unit, onError: (String) -> Unit) {
        cloudAuthCalls += 1
        if (cloudAuthSucceeds) onAuthorized() else onError("cloud auth unavailable")
    }

    override fun copyToClipboard(text: String, sensitive: Boolean, clearAfterSeconds: Int) {
        copies += ClipboardCall(text, sensitive, clearAfterSeconds)
    }

    override fun changePassword(
        oldPassword: String,
        newPassword: String,
        repeatNewPassword: String
    ) {
        passwordChanges += Triple(oldPassword, newPassword, repeatNewPassword)
    }
}

internal class PresenterTestEnv {
    val source = FakeFieldsStateSource()
    val commands = RecordingFieldsCommands()
    val host = FakeFieldsHostGateway()
    val scope = CoroutineScope(Dispatchers.Unconfined + SupervisorJob())
    val presenter = FieldsPresenter(source, commands, host, scope)
    val effects = mutableListOf<FieldsEffect>()

    init {
        scope.launch { presenter.effects.collect { effects += it } }
    }

    fun field(
        key: String,
        value: String = "value-$key",
        alias: String = "",
        tag: Tag = Tag.Unknown,
        sensitive: Boolean = false,
        dateAdded: Instant = DEFAULT_DATE
    ): FieldDomain = FieldDomain(
        key = key,
        value = if (sensitive) {
            FieldValueTypes.encodeForStorage(value, "sensitive").getOrThrow()
        } else {
            value
        },
        keyAlias = alias,
        tag = tag,
        dateAdded = dateAdded
    )

    fun publishFields(
        vararg fields: FieldDomain,
        selected: List<FieldDomain> = emptyList()
    ) {
        source.fields.value = fields.toList()
        source.filteredFields.value = fields.toList()
        source.selectedFields.value = selected
    }

    fun dispose() {
        scope.cancel()
    }

    companion object {
        val DEFAULT_DATE: Instant = Instant.parse("2026-01-15T10:00:00Z")
    }
}

internal fun runPresenterTest(block: (PresenterTestEnv) -> Unit) = runBlocking {
    val env = PresenterTestEnv()
    try {
        block(env)
    } finally {
        env.dispose()
    }
}

internal fun workTag(): Tag = Tag.fromString("Work", Color(0xFF3366FF))
