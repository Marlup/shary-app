package com.shary.app.infrastructure.security.manager

import android.content.Context
import com.shary.app.core.domain.interfaces.security.DetachedVerifier
import com.shary.app.core.domain.interfaces.security.Ed25519Factory
import com.shary.app.infrastructure.security.box.AesGcmBox
import com.shary.app.infrastructure.security.derivation.KeyDerivation
import com.shary.app.infrastructure.security.local.LocalVault
import com.shary.app.infrastructure.security.messageCipher.AesGcmCipher
import io.mockk.mockk
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.security.MessageDigest

class RecoverySecretTest {

    @Test
    fun verifierIsDomainSeparatedSha256OfTheSecret() {
        val manager = manager()
        val secret = ByteArray(32) { 1 }
        manager.setRecoverySecret(secret)

        val expected = java.util.Base64.getEncoder().encodeToString(
            MessageDigest.getInstance("SHA-256").run {
                update("shary:recovery:v1:".toByteArray())
                update(secret)
                digest()
            }
        )

        assertEquals(expected, manager.recoveryVerifierB64())
    }

    @Test
    fun getRecoverySecretReturnsACopy() {
        val manager = manager()
        val secret = ByteArray(32) { 2 }
        manager.setRecoverySecret(secret)

        val copy = manager.getRecoverySecret()!!
        copy[0] = 9

        assertArrayEquals(secret, manager.getRecoverySecret())
    }

    @Test
    fun clearSessionIdentityClearsRecoverySecret() {
        val manager = manager()
        manager.setRecoverySecret(ByteArray(32) { 3 })

        manager.clearSessionIdentity()

        assertNull(manager.getRecoverySecret())
        assertEquals("", manager.recoveryVerifierB64())
    }

    private fun manager(): CryptographyManagerImpl = CryptographyManagerImpl(
        kd = mockk<KeyDerivation>(relaxed = true),
        box = mockk<AesGcmBox>(relaxed = true),
        cipher = mockk<AesGcmCipher>(relaxed = true),
        factory = mockk<Ed25519Factory>(relaxed = true),
        localVault = mockk<LocalVault>(relaxed = true),
        verifier = mockk<DetachedVerifier>(relaxed = true),
        context = mockk<Context>(relaxed = true)
    )
}
