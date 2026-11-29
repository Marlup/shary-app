package com.shary.app.infrastructure.security.migration

import android.content.Context
import androidx.datastore.core.DataStore
import com.shary.app.Field
import com.shary.app.FieldList
import com.shary.app.PersistedOutgoingRequestDraft
import com.shary.app.PersistedRequestWorkflow
import com.shary.app.PersistedResponseDraft
import com.shary.app.Request
import com.shary.app.RequestDeliveryOutcome
import com.shary.app.RequestList
import com.shary.app.core.domain.interfaces.persistance.CredentialsStore
import com.shary.app.core.domain.interfaces.security.CryptographyManager
import com.shary.app.core.domain.security.Kdf
import com.shary.app.core.domain.security.VaultKdfPolicy
import com.shary.app.core.domain.types.valueobjects.Purpose
import com.shary.app.infrastructure.security.derivation.KeyDerivation
import com.shary.app.infrastructure.security.derivation.hkdf.HkdfSha256
import com.shary.app.infrastructure.security.local.LocalVault
import com.shary.app.infrastructure.security.messageCipher.AesGcmCipher
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.MessageDigest
import java.util.Base64

class VaultKdfMigratorTest {

    private val email = "alice@example.com"
    private val safePassword = "safe-password"
    private val appId = "com.shary.app"
    private val kd = KeyDerivation(FastKdf(), HkdfSha256())
    private val vault = LocalVault(kd, AesGcmCipher(), appId)
    private val context = mockk<Context>(relaxed = true)

    @Test
    fun migrationRewrapsFieldsAndRequestsToTheTargetVersion() = runBlocking {
        val oldField = field("wifi", "secret", "home", "tag", VaultKdfPolicy.LEGACY)
        val oldRequest = request(oldField, VaultKdfPolicy.LEGACY)
        val draftField = field("draft", "", "home", "tag", VaultKdfPolicy.LEGACY)
        val workflow = PersistedRequestWorkflow.newBuilder()
            .setOwnerAddress("alice")
            .setMode("SENT")
            .setOutgoingDraft(
                PersistedOutgoingRequestDraft.newBuilder()
                    .setRequestId("draft-1")
                    .addRequestedFields(draftField)
                    .addRecipientAddresses("bob@example.com")
            )
            .setResponseDraft(
                PersistedResponseDraft.newBuilder()
                    .setRequestId("request-1")
                    .setRequesterId("bob")
                    .addMatchedFieldKeys(encode("wifi", Purpose.Key, VaultKdfPolicy.LEGACY))
            )
            .build()
        val fields = FakeDataStore(FieldList.newBuilder().addFields(oldField).build())
        val requests = FakeDataStore(
            RequestList.newBuilder()
                .addRequests(oldRequest)
                .addWorkflowDrafts(workflow)
                .build()
        )
        val oldBlob = byteArrayOf(1, 2, 3)
        val newBlob = byteArrayOf(4, 5, 6)
        val store = credentialsStore(oldBlob)
        val crypto = crypto(newBlob)
        val migrator = VaultKdfMigratorImpl(crypto, vault, store, fields, requests)

        migrator.migrate(
            context,
            email,
            safePassword,
            VaultKdfPolicy.LEGACY,
            VaultKdfPolicy.V2_600K
        )

        val migrated = fields.state.value.fieldsList.single()
        assertEquals("wifi", decode(migrated.key, Purpose.Key, VaultKdfPolicy.V2_600K))
        assertEquals("secret", decode(migrated.value, Purpose.Value, VaultKdfPolicy.V2_600K))
        assertEquals("home", decode(migrated.keyAlias, Purpose.Alias, VaultKdfPolicy.V2_600K))
        assertEquals("tag", decode(migrated.tag, Purpose.Tag, VaultKdfPolicy.V2_600K))
        val migratedRequest = requests.state.value.requestsList.single()
        assertEquals(
            "wifi",
            decode(
                migratedRequest.fieldsList.single().key,
                Purpose.Key,
                VaultKdfPolicy.V2_600K
            )
        )
        assertEquals("cloud", migratedRequest.deliveryChannel)
        assertEquals(1, migratedRequest.deliveryOutcomesCount)
        assertEquals(789L, migratedRequest.deliveryUpdatedAt)

        val migratedWorkflow = requests.state.value.workflowDraftsList.single()
        assertEquals(
            "draft",
            decode(
                migratedWorkflow.outgoingDraft.requestedFieldsList.single().key,
                Purpose.Key,
                VaultKdfPolicy.V2_600K
            )
        )
        assertEquals(
            "wifi",
            decode(
                migratedWorkflow.responseDraft.matchedFieldKeysList.single(),
                Purpose.Key,
                VaultKdfPolicy.V2_600K
            )
        )
        verify { store.writeCredentials(context, newBlob) }
        verify {
            crypto.encryptCredentialsByDerivation(
                email = email,
                p = safePassword,
                purpose = Purpose.Credentials.code,
                json = any(),
                aad = any(),
                vaultKdfVersion = VaultKdfPolicy.V2_600K
            )
        }
    }

    @Test
    fun failedWriteRestoresTheOriginalSnapshotsAndCredentials() = runBlocking {
        val oldField = field("wifi", "secret", "home", "tag", VaultKdfPolicy.LEGACY)
        val fields = FakeDataStore(FieldList.newBuilder().addFields(oldField).build())
        val requests = FakeDataStore(RequestList.getDefaultInstance()).apply {
            failOnUpdate = true
        }
        val oldBlob = byteArrayOf(1, 2, 3)
        val store = credentialsStore(oldBlob)
        val migrator = VaultKdfMigratorImpl(
            crypto(byteArrayOf(4, 5, 6)),
            vault,
            store,
            fields,
            requests
        )

        val result = runCatching {
            migrator.migrate(
                context,
                email,
                safePassword,
                VaultKdfPolicy.LEGACY,
                VaultKdfPolicy.V2_600K
            )
        }

        assertTrue(result.isFailure)
        assertEquals(oldField, fields.state.value.fieldsList.single())
        verify { store.writeCredentials(context, oldBlob) }
    }

    @Test
    fun migrationAcceptsAPartiallyMigratedSnapshot() = runBlocking {
        val alreadyMigrated = field("wifi", "secret", "home", "tag", VaultKdfPolicy.V2_600K)
        val stillLegacy = field("bank", "pin", "bank", "tag", VaultKdfPolicy.LEGACY)
        val fields = FakeDataStore(
            FieldList.newBuilder()
                .addFields(alreadyMigrated)
                .addFields(stillLegacy)
                .build()
        )
        val requests = FakeDataStore(RequestList.getDefaultInstance())
        val store = credentialsStore(byteArrayOf(9))
        val migrator = VaultKdfMigratorImpl(
            crypto(byteArrayOf(10)),
            vault,
            store,
            fields,
            requests
        )

        migrator.migrate(
            context,
            email,
            safePassword,
            VaultKdfPolicy.LEGACY,
            VaultKdfPolicy.V2_600K
        )

        assertEquals(2, fields.state.value.fieldsCount)
        assertEquals(
            "wifi",
            decode(fields.state.value.fieldsList[0].key, Purpose.Key, VaultKdfPolicy.V2_600K)
        )
        assertEquals(
            "bank",
            decode(fields.state.value.fieldsList[1].key, Purpose.Key, VaultKdfPolicy.V2_600K)
        )
    }

    private fun field(
        key: String,
        value: String,
        alias: String,
        tag: String,
        version: Int
    ): Field = Field.newBuilder()
        .setKey(encode(key, Purpose.Key, version))
        .setValue(encode(value, Purpose.Value, version))
        .setKeyAlias(encode(alias, Purpose.Alias, version))
        .setTag(encode(tag, Purpose.Tag, version))
        .setDateAdded(123L)
        .setIsMcpShareable(true)
        .build()

    private fun request(field: Field, version: Int): Request = Request.newBuilder()
        .setId("request-1")
        .addFields(field)
        .setUser("alice")
        .setRequesterId("bob")
        .addRecipients("bob@example.com")
        .setDateAdded(456L)
        .setOwned(true)
        .setResponded(false)
        .setDeliveryChannel("cloud")
        .addDeliveryOutcomes(
            RequestDeliveryOutcome.newBuilder()
                .setRecipient("bob@example.com")
                .setStatus("SENT")
        )
        .setDeliveryUpdatedAt(789L)
        .build()

    private fun encode(plain: String, purpose: Purpose, version: Int): String {
        val key = vault.deriveLocalKey(
            email,
            safePassword.toCharArray(),
            purpose.code,
            version
        )
        val blob = vault.encrypt(plain.encodeToByteArray(), key, null)
        return Base64.getEncoder().encodeToString(blob)
    }

    private fun decode(value: String, purpose: Purpose, version: Int): String {
        val key = vault.deriveLocalKey(
            email,
            safePassword.toCharArray(),
            purpose.code,
            version
        )
        return vault.decrypt(Base64.getDecoder().decode(value), key, null).decodeToString()
    }

    private fun credentialsStore(blob: ByteArray): CredentialsStore =
        mockk<CredentialsStore>(relaxed = true) {
            every { readCredentials(any()) } returns blob
        }

    private fun crypto(newBlob: ByteArray): CryptographyManager {
        val json = mockk<JSONObject>(relaxed = true)
        val crypto = mockk<CryptographyManager>(relaxed = true)
        every {
            crypto.deriveLocalKey(any(), any(), any(), any())
        } answers {
            val emailArg = firstArg<String>()
            val passwordArg = secondArg<CharArray>()
            val purposeArg = thirdArg<String>()
            val versionArg = arg<Int>(3)
            vault.deriveLocalKey(emailArg, passwordArg, purposeArg, versionArg)
        }
        every {
            crypto.decryptCredentialsByDerivation(
                email = any(),
                p = any(),
                purpose = any(),
                encrypted = any(),
                aad = any(),
                vaultKdfVersion = any()
            )
        } returns json
        every {
            crypto.encryptCredentialsByDerivation(
                email = any(),
                p = any(),
                purpose = any(),
                json = any(),
                aad = any(),
                vaultKdfVersion = any()
            )
        } returns newBlob
        return crypto
    }

    private class FakeDataStore<T>(initial: T) : DataStore<T> {
        val state = MutableStateFlow(initial)
        var failOnUpdate = false
        override val data: Flow<T> = state

        override suspend fun updateData(transform: suspend (T) -> T): T {
            if (failOnUpdate) {
                failOnUpdate = false
                throw IllegalStateException("simulated write failure")
            }
            val next = transform(state.value)
            state.value = next
            return next
        }
    }

    private class FastKdf : Kdf {
        override fun derive(
            password: CharArray,
            salt: ByteArray,
            lengthBytes: Int,
            iterations: Int
        ): ByteArray {
            val digest = MessageDigest.getInstance("SHA-256")
            digest.update(password.concatToString().encodeToByteArray())
            digest.update(salt)
            digest.update(iterations.toString().encodeToByteArray())
            return digest.digest().copyOf(lengthBytes)
        }
    }
}
