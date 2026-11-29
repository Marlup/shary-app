package com.shary.app.infrastructure.security.derivation

import com.shary.app.core.domain.security.Kdf
import com.shary.app.core.domain.security.VaultKdfPolicy
import com.shary.app.infrastructure.security.derivation.hkdf.HkdfSha256


class KeyDerivation(private val kdf: Kdf, val hkdf: HkdfSha256) {
    companion object {
        const val IDENTITY_KDF_ITERATIONS = 200_000
        const val VAULT_KDF_V1_ITERATIONS = 200_000
        const val VAULT_KDF_V2_ITERATIONS = 600_000
    }

    fun masterSeed(email: String, password: CharArray, appId: String): ByteArray =
        kdf.derive(
            password,
            ("$appId:$email").encodeToByteArray(),
            32,
            IDENTITY_KDF_ITERATIONS
        )

    fun vaultMasterSeed(
        email: String,
        password: CharArray,
        appId: String,
        version: Int = VaultKdfPolicy.LEGACY
    ): ByteArray = when (VaultKdfPolicy.normalize(version)) {
        VaultKdfPolicy.V2_600K -> kdf.derive(
            password,
            ("shary:vault:v2:$appId:$email").encodeToByteArray(),
            32,
            VAULT_KDF_V2_ITERATIONS
        )
        else -> kdf.derive(
            password,
            ("$appId:$email").encodeToByteArray(),
            32,
            VAULT_KDF_V1_ITERATIONS
        )
    }

    fun idSignSeed(master: ByteArray): ByteArray =
        hkdf.expand(master, info = "shary:id:sign".encodeToByteArray(), len = 32)

    fun idKexSeed(master: ByteArray): ByteArray =
        hkdf.expand(master, info = "shary:id:kex".encodeToByteArray(), len = 32)

    fun localSeed(master: ByteArray, purpose: String): ByteArray =
        hkdf.expand(master, info = "shary:local:$purpose".encodeToByteArray(), len = 32)

    fun sessionSeed(master: ByteArray, nonce: ByteArray): ByteArray =
        hkdf.expand(master, info = ("shary:session:".encodeToByteArray() + nonce), len = 32)
}
