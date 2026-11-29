package com.shary.app.infrastructure.security.derivation

import com.shary.app.core.domain.security.Kdf
import com.shary.app.core.domain.security.VaultKdfPolicy
import com.shary.app.infrastructure.security.derivation.hkdf.HkdfSha256
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class KeyDerivationTest {

    private class RecordingKdf : Kdf {
        val calls = mutableListOf<Pair<ByteArray, Int>>()

        override fun derive(
            password: CharArray,
            salt: ByteArray,
            lengthBytes: Int,
            iterations: Int
        ): ByteArray {
            calls += salt.copyOf() to iterations
            return ByteArray(lengthBytes) { 7 }
        }
    }

    @Test
    fun identityMasterKeepsLegacySaltAndIterations() {
        val kdf = RecordingKdf()
        val derivation = KeyDerivation(kdf, HkdfSha256())

        derivation.masterSeed("user@example.com", "safe".toCharArray(), "com.shary.app")

        assertEquals(1, kdf.calls.size)
        assertEquals(200_000, kdf.calls.single().second)
        assertArrayEquals(
            "com.shary.app:user@example.com".encodeToByteArray(),
            kdf.calls.single().first
        )
    }

    @Test
    fun vaultV2UsesSixHundredThousandIterationsAndSeparateSalt() {
        val kdf = RecordingKdf()
        val derivation = KeyDerivation(kdf, HkdfSha256())

        derivation.vaultMasterSeed(
            "user@example.com",
            "safe".toCharArray(),
            "com.shary.app",
            VaultKdfPolicy.V2_600K
        )

        assertEquals(1, kdf.calls.size)
        assertEquals(600_000, kdf.calls.single().second)
        assertArrayEquals(
            "shary:vault:v2:com.shary.app:user@example.com".encodeToByteArray(),
            kdf.calls.single().first
        )
    }

    @Test
    fun vaultLegacyUsesTwoHundredThousandIterations() {
        val kdf = RecordingKdf()
        val derivation = KeyDerivation(kdf, HkdfSha256())

        derivation.vaultMasterSeed(
            "user@example.com",
            "safe".toCharArray(),
            "com.shary.app",
            VaultKdfPolicy.LEGACY
        )

        assertEquals(200_000, kdf.calls.single().second)
        assertArrayEquals(
            "com.shary.app:user@example.com".encodeToByteArray(),
            kdf.calls.single().first
        )
    }

    @Test
    fun localSeedIsStableForSameMasterAndPurpose() {
        val derivation = KeyDerivation(RecordingKdf(), HkdfSha256())
        val master = ByteArray(32) { 3 }

        assertArrayEquals(
            derivation.localSeed(master, "key"),
            derivation.localSeed(master, "key")
        )
        assertEquals(32, derivation.localSeed(master, "key").size)
    }
}
