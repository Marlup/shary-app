package com.shary.app.core.domain.interfaces.security

import android.content.Context

/**
 * Re-encrypts local vault data when the password-derived vault KDF changes.
 *
 * The migrator is deliberately independent from [AuthenticationService] so the
 * auth flow can invoke it without creating a dependency cycle. Implementations
 * must be safe to retry: a process can stop after any individual write, and the
 * next migration must be able to read entries produced with either version.
 */
interface VaultKdfMigrator {
    suspend fun migrate(
        context: Context,
        email: String,
        safePassword: String,
        fromVersion: Int,
        toVersion: Int
    )
}
