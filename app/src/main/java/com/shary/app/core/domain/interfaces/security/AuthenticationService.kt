package com.shary.app.core.domain.interfaces.security

import android.content.Context
import com.shary.app.core.domain.interfaces.states.AuthState
import com.shary.app.core.domain.types.valueobjects.Purpose
import kotlinx.coroutines.flow.StateFlow


interface AuthenticationService {
    val state: StateFlow<AuthState>

    fun getAuthToken(): String
    fun setAuthToken(newAuthToken: String)

    fun getIsOnline(): Boolean
    fun setIsOnline(value: Boolean)

    fun getSafePassword(): String
    fun setSafePassword(value: String)

    fun getLocalKeyByPurpose(purpose: Purpose): ByteArray?
    fun addLocalKeyByPurpose(purpose: Purpose, value: ByteArray)

    fun getRecoverySecretB64(): String = ""

    fun isSignatureActive(context: Context): Boolean
    fun isCredentialsActive(context: Context): Boolean

    suspend fun signUp(
        context: Context,
        username: String,
        email: String,
        password: String
    ): Result<Unit>
    suspend fun signIn(context: Context, email: String, password: String): Result<Any>
    suspend fun persistCurrentCredentials(context: Context)
    suspend fun logoutForRelogin()
    suspend fun signOut(context: Context)
}
