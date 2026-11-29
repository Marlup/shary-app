package com.shary.app.application.security

import android.content.Context
import com.shary.app.core.domain.interfaces.security.AuthenticationService
import com.shary.app.core.domain.interfaces.security.CryptographyManager
import com.shary.app.core.domain.interfaces.services.CloudService
import com.shary.app.core.domain.interfaces.states.AuthState
import com.shary.app.core.domain.security.RecoverySecret
import com.shary.app.core.domain.types.valueobjects.RecoverIdentityV2Payload
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Base64

class RotateRecoverySecretUseCaseTest {

    private val email = "alice@example.com"
    private val oldSecret = ByteArray(32) { 7 }
    private val context = mockk<Context>(relaxed = true)

    @Test
    fun rotationRegistersANewVerifierAndPersistsTheNewSecret() = runBlocking {
        val crypto = mockk<CryptographyManager>(relaxed = true)
        val auth = mockk<AuthenticationService>(relaxed = true)
        val cloud = mockk<CloudService>(relaxed = true)
        val payload = slot<RecoverIdentityV2Payload>()
        val safePassword = Base64.getEncoder().encodeToString(byteArrayOf(4, 2))

        every { auth.state } returns MutableStateFlow(
            AuthState(email = email, safePassword = safePassword)
        )
        every { crypto.hashPassword("current-password", email) } returns byteArrayOf(4, 2)
        every { crypto.getRecoverySecret() } returns oldSecret
        every { crypto.getKexPublic() } returns byteArrayOf(1)
        every { crypto.getSignPublic() } returns byteArrayOf(2)
        every { crypto.signDetached(any()) } returns byteArrayOf(3)
        coEvery { cloud.requestIdentityChallenge(email) } returns "nonce"
        coEvery { cloud.recoverIdentity(capture(payload)) } returns true
        coEvery { auth.persistCurrentCredentials(context) } just runs

        val result = RotateRecoverySecretUseCase(auth, crypto, cloud)(
            context,
            "current-password",
            Base64.getEncoder().encodeToString(oldSecret)
        )

        assertTrue(result.isSuccess)
        val newSecret = Base64.getDecoder().decode(result.getOrThrow())
        assertEquals(RecoverySecret.SIZE_BYTES, newSecret.size)
        assertNotEquals(RecoverySecret.verifierB64(oldSecret), RecoverySecret.verifierB64(newSecret))
        assertTrue(payload.captured.email == email)
        assertTrue(payload.captured.new_recovery_verifier_b64.isNotBlank())
        assertEquals(
            Base64.getEncoder().encodeToString(oldSecret),
            payload.captured.recovery_secret_b64
        )
        verify { crypto.setRecoverySecret(match { it.size == 32 && !it.contentEquals(oldSecret) }) }
        coVerify(exactly = 1) { auth.persistCurrentCredentials(context) }
    }

    @Test
    fun wrongPasswordStopsBeforeCallingTheBackend() = runBlocking {
        val crypto = mockk<CryptographyManager>(relaxed = true)
        val auth = mockk<AuthenticationService>(relaxed = true)
        val cloud = mockk<CloudService>(relaxed = true)

        every { auth.state } returns MutableStateFlow(
            AuthState(
                email = email,
                safePassword = Base64.getEncoder().encodeToString(byteArrayOf(9))
            )
        )
        every { crypto.hashPassword("wrong", email) } returns byteArrayOf(4, 2)

        val result = RotateRecoverySecretUseCase(auth, crypto, cloud)(
            context,
            "wrong",
            Base64.getEncoder().encodeToString(oldSecret)
        )

        assertTrue(result.isFailure)
        coVerify(exactly = 0) { cloud.requestIdentityChallenge(any()) }
        coVerify(exactly = 0) { cloud.recoverIdentity(any()) }
        coVerify(exactly = 0) { auth.persistCurrentCredentials(any()) }
    }
}
