package com.shary.app.infrastructure.security.migration

import android.content.Context
import androidx.datastore.core.DataStore
import com.shary.app.Field
import com.shary.app.FieldList
import com.shary.app.PersistedRequestWorkflow
import com.shary.app.Request
import com.shary.app.RequestList
import com.shary.app.core.domain.interfaces.persistance.CredentialsStore
import com.shary.app.core.domain.interfaces.security.CryptographyManager
import com.shary.app.core.domain.interfaces.security.VaultKdfMigrator
import com.shary.app.core.domain.models.stableLegacyRequestId
import com.shary.app.core.domain.security.VaultKdfPolicy
import com.shary.app.core.domain.types.valueobjects.Purpose
import com.shary.app.infrastructure.security.local.LocalVault
import com.shary.app.utils.log.AppLogger
import kotlinx.coroutines.flow.first
import org.json.JSONObject
import java.util.Base64

/**
 * Re-encrypts fields, requests, and the credentials blob from one vault KDF
 * version to another.
 *
 * Field values are encrypted independently, so every entry is decoded with the
 * source key and falls back to the target key. That makes the migration
 * resumable after a process stop: the next attempt can read entries already
 * written in either format. Credentials use the same fallback.
 */
class VaultKdfMigratorImpl(
    private val crypto: CryptographyManager,
    private val vault: LocalVault,
    private val credentialsStore: CredentialsStore,
    private val fieldDataStore: DataStore<FieldList>,
    private val requestDataStore: DataStore<RequestList>
) : VaultKdfMigrator {

    override suspend fun migrate(
        context: Context,
        email: String,
        safePassword: String,
        fromVersion: Int,
        toVersion: Int
    ) {
        val source = VaultKdfPolicy.normalize(fromVersion)
        val target = VaultKdfPolicy.normalize(toVersion)
        if (source == target) return

        val oldKeys = deriveKeys(email, safePassword, source)
        val newKeys = deriveKeys(email, safePassword, target)

        val oldBlob = credentialsStore.readCredentials(context)
            ?: throw IllegalStateException("Credentials file not found.")
        val credentials = decryptCredentials(
            blob = oldBlob,
            email = email,
            safePassword = safePassword,
            source = source,
            target = target
        )

        val oldFieldSnapshot = fieldDataStore.data.first()
        val oldRequestSnapshot = requestDataStore.data.first()
        val newFieldSnapshot = rewrapFields(oldFieldSnapshot, oldKeys, newKeys)
        val newRequestSnapshot = rewrapRequests(oldRequestSnapshot, oldKeys, newKeys)
        val newBlob = crypto.encryptCredentialsByDerivation(
            email = email,
            p = safePassword,
            purpose = Purpose.Credentials.code,
            json = credentials,
            aad = email.toByteArray(),
            vaultKdfVersion = target
        )

        try {
            fieldDataStore.updateData { newFieldSnapshot }
            requestDataStore.updateData { newRequestSnapshot }
            credentialsStore.writeCredentials(context, newBlob)
            AppLogger.info(
                "VaultKdfMigrator",
                "event=vault_kdf_migrated from=$source to=$target fields=${newFieldSnapshot.fieldsCount}"
            )
        } catch (error: Throwable) {
            AppLogger.error("VaultKdfMigrator", "event=vault_kdf_migration_failed", error)
            runCatching {
                fieldDataStore.updateData { oldFieldSnapshot }
                requestDataStore.updateData { oldRequestSnapshot }
                credentialsStore.writeCredentials(context, oldBlob)
            }
            throw error
        }
    }

    private fun deriveKeys(
        email: String,
        safePassword: String,
        version: Int
    ): Map<Purpose, ByteArray> = Purpose.builtIns.associateWith { purpose ->
        crypto.deriveLocalKey(
            email = email,
            password = safePassword.toCharArray(),
            purpose = purpose.code,
            vaultKdfVersion = version
        )
    }

    private fun decryptCredentials(
        blob: ByteArray,
        email: String,
        safePassword: String,
        source: Int,
        target: Int
    ): JSONObject {
        var lastError: Throwable? = null
        for (version in listOf(source, target).distinct()) {
            runCatching {
                return crypto.decryptCredentialsByDerivation(
                    email = email,
                    p = safePassword,
                    purpose = Purpose.Credentials.code,
                    encrypted = blob,
                    aad = email.toByteArray(),
                    vaultKdfVersion = version
                )
            }.onFailure { lastError = it }
        }
        throw IllegalStateException("Unable to decrypt the local credentials.", lastError)
    }

    private fun rewrapFields(
        snapshot: FieldList,
        oldKeys: Map<Purpose, ByteArray>,
        newKeys: Map<Purpose, ByteArray>
    ): FieldList = FieldList.newBuilder()
        .addAllFields(snapshot.fieldsList.map { rewrapField(it, oldKeys, newKeys) })
        .build()

    private fun rewrapRequests(
        snapshot: RequestList,
        oldKeys: Map<Purpose, ByteArray>,
        newKeys: Map<Purpose, ByteArray>
    ): RequestList = RequestList.newBuilder()
        .addAllRequests(
            snapshot.requestsList.map { rewrapRequest(it, oldKeys, newKeys) }
        )
        .addAllReceivedRequests(
            snapshot.receivedRequestsList.map { rewrapRequest(it, oldKeys, newKeys) }
        )
        .addAllSentRequests(
            snapshot.sentRequestsList.map { rewrapRequest(it, oldKeys, newKeys) }
        )
        .addAllWorkflowDrafts(
            snapshot.workflowDraftsList.map { rewrapWorkflow(it, oldKeys, newKeys) }
        )
        .build()

    private fun rewrapRequest(
        request: Request,
        oldKeys: Map<Purpose, ByteArray>,
        newKeys: Map<Purpose, ByteArray>
    ): Request = request.toBuilder()
        .apply {
            if (request.id.isBlank()) {
                id = stableLegacyRequestId(
                    user = request.user,
                    requesterId = request.requesterId,
                    dateAddedEpochMillis = request.dateAdded,
                    owned = request.owned,
                    recipients = request.recipientsList,
                    fieldIdentityParts = request.fieldsList.map { it.key }
                )
            }
        }
        .clearFields()
        .addAllFields(request.fieldsList.map { rewrapField(it, oldKeys, newKeys) })
        .build()

    private fun rewrapWorkflow(
        workflow: PersistedRequestWorkflow,
        oldKeys: Map<Purpose, ByteArray>,
        newKeys: Map<Purpose, ByteArray>
    ): PersistedRequestWorkflow = workflow.toBuilder().apply {
        if (workflow.hasOutgoingDraft()) {
            outgoingDraft = workflow.outgoingDraft.toBuilder()
                .clearRequestedFields()
                .addAllRequestedFields(
                    workflow.outgoingDraft.requestedFieldsList.map {
                        rewrapField(it, oldKeys, newKeys)
                    }
                )
                .build()
        }
        if (workflow.hasResponseDraft()) {
            responseDraft = workflow.responseDraft.toBuilder()
                .clearMatchedFieldKeys()
                .addAllMatchedFieldKeys(
                    workflow.responseDraft.matchedFieldKeysList.map {
                        rewrapValue(it, Purpose.Key, oldKeys, newKeys)
                    }
                )
                .build()
        }
    }.build()

    private fun rewrapField(
        field: Field,
        oldKeys: Map<Purpose, ByteArray>,
        newKeys: Map<Purpose, ByteArray>
    ): Field = field.toBuilder()
        .setKey(rewrapValue(field.key, Purpose.Key, oldKeys, newKeys))
        .setValue(rewrapValue(field.value, Purpose.Value, oldKeys, newKeys))
        .setKeyAlias(rewrapValue(field.keyAlias, Purpose.Alias, oldKeys, newKeys))
        .setTag(rewrapValue(field.tag, Purpose.Tag, oldKeys, newKeys))
        .build()

    private fun rewrapValue(
        encrypted: String,
        purpose: Purpose,
        oldKeys: Map<Purpose, ByteArray>,
        newKeys: Map<Purpose, ByteArray>
    ): String {
        if (encrypted.isEmpty()) return encrypted

        val oldKey = oldKeys.getValue(purpose)
        val newKey = newKeys.getValue(purpose)
        val blob = Base64.getDecoder().decode(encrypted)
        val plain = runCatching { vault.decrypt(blob, oldKey, null) }
            .recoverCatching { vault.decrypt(blob, newKey, null) }
            .getOrThrow()
        return Base64.getEncoder().encodeToString(vault.encrypt(plain, newKey, null))
    }
}
