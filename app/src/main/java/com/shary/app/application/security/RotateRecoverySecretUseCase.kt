package com.shary.app.application.security

import android.content.Context
import com.shary.app.core.domain.interfaces.security.AuthenticationService
import com.shary.app.core.domain.interfaces.security.CryptographyManager
import com.shary.app.core.domain.interfaces.services.CloudService
import com.shary.app.core.domain.security.RecoverySecret
import com.shary.app.core.domain.types.valueobjects.RecoverIdentityV2Payload
import com.shary.app.infrastructure.security.helper.SecurityUtils
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Rotates the recovery verifier while keeping the current identity keys.
 *
 * The recovery endpoint requires the existing recovery secret and a signature
 * from the current identity key. Both are available only while the user is
 * signed in, so this is a deliberate "rotate from a trusted session" flow, not
 * the lost-password path.
 */
@Singleton
class RotateRecoverySecretUseCase @Inject constructor(
    private val authenticationService: AuthenticationService,
    private val cryptographyManager: CryptographyManager,
    private val cloudService: CloudService
) {
    private val random = SecureRandom()

    suspend operator fun invoke(
        context: Context,
        currentPassword: String,
        currentSecretB64: String
    ): Result<String> = runCatching {
        val state = authenticationService.state.value
        val email = state.email.trim()
        require(email.isNotEmpty()) { "No signed-in account was found." }
        require(currentPassword.isNotBlank()) { "Current password is required." }

        val safePassword = encodeB64(
            cryptographyManager.hashPassword(currentPassword, email)
        )
        check(safePassword == state.safePassword) { "Current password is incorrect." }

        val storedSecret = cryptographyManager.getRecoverySecret()
            ?: throw IllegalStateException("No recovery secret is stored on this device.")
        val providedSecret = RecoverySecret.decodeB64(currentSecretB64)
            ?: throw IllegalArgumentException("Enter the current recovery secret.")
        check(MessageDigest.isEqual(storedSecret, providedSecret)) {
            "Current recovery secret is incorrect."
        }

        val newSecret = RecoverySecret.generate(random)
        val newVerifier = RecoverySecret.verifierB64(newSecret)
        val oldVerifier = RecoverySecret.verifierB64(providedSecret)

        rotateVerifier(email, providedSecret, newVerifier)

        cryptographyManager.setRecoverySecret(newSecret)
        try {
            authenticationService.persistCurrentCredentials(context)
        } catch (error: Throwable) {
            // Best effort: put the cloud verifier back if the local blob cannot
            // be written, so the stored secret and the server stay aligned.
            runCatching { rotateVerifier(email, newSecret, oldVerifier) }
            cryptographyManager.setRecoverySecret(storedSecret)
            throw error
        }

        encodeB64(newSecret)
    }

    private suspend fun rotateVerifier(
        email: String,
        authorizationSecret: ByteArray,
        newVerifierB64: String
    ) {
        val nonce = cloudService.requestIdentityChallenge(email)
        val clientTs = SecurityUtils.getCurrentUtcTimestamp()
        val pubKexB64 = encodeB64(cryptographyManager.getKexPublic())
        val pubSignB64 = encodeB64(cryptographyManager.getSignPublic())
        val canonical = listOf(
            "recover",
            hashB64(email),
            pubKexB64,
            pubSignB64,
            nonce,
            clientTs.toString()
        ).joinToString(".")
        val verificationB64 = hashB64(canonical)
        val signatureB64 = encodeB64(
            cryptographyManager.signDetached(Base64.getDecoder().decode(verificationB64))
        )

        cloudService.recoverIdentity(
            RecoverIdentityV2Payload(
                email = email,
                new_pub_kex_b64 = pubKexB64,
                new_pub_sign_b64 = pubSignB64,
                nonce = nonce,
                new_key_signature_b64 = signatureB64,
                client_ts = clientTs,
                recovery_secret_b64 = encodeB64(authorizationSecret),
                new_recovery_verifier_b64 = newVerifierB64
            )
        )
    }

    private fun encodeB64(bytes: ByteArray): String =
        Base64.getEncoder().encodeToString(bytes)

    private fun hashB64(value: String): String =
        encodeB64(MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8)))
}
