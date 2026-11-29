package com.shary.app.core.domain.security

/**
 * Minimum passphrase rules for account passwords and vault-export passphrases.
 *
 * Deliberately avoids composition rules (mixed case/symbols) that push users
 * toward predictable substitutions. Length and a common-value block are the
 * controls that matter for an offline-guessing threat model.
 */
object PassphrasePolicy {
    const val MIN_LENGTH = 12
    const val MIN_DISTINCT_CHARACTERS = 3

    private val commonPassphrases = setOf(
        "123456789012",
        "password1234",
        "passwordpassword",
        "qwertyuiop12",
        "letmein12345",
        "iloveyou1234",
        "welcome12345",
        "admin1234567",
        "changeme1234",
        "sharypassword",
        "correcthorsebatterystaple"
    )

    fun evaluate(value: String): PassphrasePolicyResult {
        val passphrase = value.trim()
        return when {
            passphrase.length < MIN_LENGTH -> PassphrasePolicyResult(
                isValid = false,
                message = "Use a passphrase of at least $MIN_LENGTH characters."
            )
            passphrase.lowercase() in commonPassphrases -> PassphrasePolicyResult(
                isValid = false,
                message = "This passphrase is too common. Choose a less predictable one."
            )
            passphrase.toSet().size < MIN_DISTINCT_CHARACTERS -> PassphrasePolicyResult(
                isValid = false,
                message = "Use a passphrase with more variety."
            )
            else -> PassphrasePolicyResult(isValid = true, message = null)
        }
    }

    fun isValid(value: String): Boolean = evaluate(value).isValid
}

data class PassphrasePolicyResult(
    val isValid: Boolean,
    val message: String?
)
