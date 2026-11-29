package com.shary.app.core.domain.security

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

/**
 * Domain-separated recovery verifier helpers.
 *
 * The backend stores only [verifierB64]; the 32-byte secret never leaves the
 * device except inside an authenticated recovery request.
 */
object RecoverySecret {
    const val SIZE_BYTES = 32
    private const val VERIFIER_PREFIX = "shary:recovery:v1:"

    fun generate(random: SecureRandom = SecureRandom()): ByteArray =
        ByteArray(SIZE_BYTES).also(random::nextBytes)

    fun verifier(secret: ByteArray): ByteArray {
        require(secret.size == SIZE_BYTES) { "Recovery secret must be 32 bytes." }
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(VERIFIER_PREFIX.toByteArray(Charsets.UTF_8))
        digest.update(secret)
        return digest.digest()
    }

    fun verifierB64(secret: ByteArray): String =
        Base64.getEncoder().encodeToString(verifier(secret))

    fun decodeB64(value: String): ByteArray? = runCatching {
        Base64.getDecoder().decode(value)
    }.getOrNull()?.takeIf { it.size == SIZE_BYTES }
}
