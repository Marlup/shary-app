package com.shary.app.infrastructure.security.manager

import android.content.Context
import com.shary.app.infrastructure.security.box.AesGcmBox
import com.shary.app.infrastructure.security.derivation.KeyDerivation
import com.shary.app.infrastructure.security.derivation.hkdf.HkdfSha256
import com.shary.app.infrastructure.security.derivation.kdf.Pbkdf2Kdf
import com.shary.app.infrastructure.security.digitalSignature.BcEd25519Factory
import com.shary.app.infrastructure.security.digitalSignature.Ed25519DetachedVerifier
import com.shary.app.infrastructure.security.local.LocalVault
import com.shary.app.infrastructure.security.messageCipher.AesGcmCipher
import com.shary.app.infrastructure.security.shared.keyExchange.X25519KeyPair
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EnvelopeV2Test {

    private val appId = "com.shary.app"
    private val email = "alice@example.com"
    private val safePassword = "safe-password"
    private val aad = "shary:envelope:test".encodeToByteArray()

    @Test
    fun v2EnvelopeUsesMagicAndRoundTrips() {
        val manager = manager()
        manager.initializeKeysWithUser(context(), email, safePassword)
        val peer = X25519KeyPair.fromSeed(ByteArray(32) { 9 })
        val plain = "hello envelope".encodeToByteArray()

        val sealed = manager.encryptWithPeerPublic(plain, peer.publicEncoded(), aad)

        assertTrue(sealed.size > 4)
        assertArrayEquals("SHV2".encodeToByteArray(), sealed.copyOfRange(0, 4))
        assertArrayEquals(
            plain,
            manager.decryptFromPeerPublic(sealed, peer.publicEncoded(), aad)
        )
    }

    @Test
    fun legacyEnvelopeStillDecrypts() {
        val manager = manager()
        manager.initializeKeysWithUser(context(), email, safePassword)
        val peer = X25519KeyPair.fromSeed(ByteArray(32) { 7 })
        val plain = "legacy envelope".encodeToByteArray()

        val kd = KeyDerivation(Pbkdf2Kdf(), HkdfSha256())
        val master = kd.masterSeed(email, safePassword.toCharArray(), appId)
        val kexSeed = kd.idKexSeed(master)
        val shared = X25519KeyPair.fromSeed(kexSeed).ecdh(peer.publicEncoded())
        val (iv, body, tag) = AesGcmCipher().encrypt(shared, plain, aad)
        val legacy = ByteArray(iv.size + body.size + tag.size).apply {
            System.arraycopy(iv, 0, this, 0, iv.size)
            System.arraycopy(body, 0, this, iv.size, body.size)
            System.arraycopy(tag, 0, this, iv.size + body.size, tag.size)
        }

        assertArrayEquals(
            plain,
            manager.decryptFromPeerPublic(legacy, peer.publicEncoded(), aad)
        )
    }

    private fun manager(): CryptographyManagerImpl {
        val kd = KeyDerivation(Pbkdf2Kdf(), HkdfSha256())
        val cipher = AesGcmCipher()
        val hkdf = HkdfSha256()
        return CryptographyManagerImpl(
            kd = kd,
            box = AesGcmBox(hkdf, cipher),
            cipher = cipher,
            factory = BcEd25519Factory(),
            localVault = LocalVault(kd, cipher, appId),
            verifier = Ed25519DetachedVerifier(),
            context = context()
        )
    }

    private fun context(): Context = mockk(relaxed = true) {
        every { packageName } returns appId
    }
}
