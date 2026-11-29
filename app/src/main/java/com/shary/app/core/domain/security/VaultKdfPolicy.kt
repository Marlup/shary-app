package com.shary.app.core.domain.security

/**
 * Versioning for the password-derived local-vault KDF.
 *
 * Identity keys deliberately remain on the legacy 200k derivation so existing
 * cloud identities stay stable. New registrations use the v2 vault derivation
 * at 600k. Existing vaults keep their recorded version until a migration runs.
 */
object VaultKdfPolicy {
    const val LEGACY = 1
    const val V2_600K = 2
    const val CURRENT = V2_600K

    fun normalize(version: Int): Int = when (version) {
        V2_600K -> V2_600K
        else -> LEGACY
    }
}
