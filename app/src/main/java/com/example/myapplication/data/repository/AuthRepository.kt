package com.example.myapplication.data.repository

import com.example.myapplication.data.auth.AuthState
import com.example.myapplication.data.auth.UserSession
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

/** Repository boundary for the app's authentication and active-session lifecycle. */
class AuthRepository {

    private val provider = FakeAuthProvider()
    private val mutex = Mutex()
    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    // This practice session intentionally exists only in process memory.
    private var currentSession: UserSession? = null
    private var recoveryAttemptedForSession = false

    suspend fun restoreSession() {
        mutex.withLock {
            val session = currentSession
            if (session == null || session.isExpired()) {
                clearSession()
            } else {
                _authState.value = AuthState.SignedIn(session)
            }
        }
    }

    suspend fun signIn(username: String, password: String): Result<UserSession> =
        mutex.withLock {
            currentSession = null
            recoveryAttemptedForSession = false
            _authState.value = AuthState.SignedOut

            try {
                provider.signIn(username, password).fold(
                    onSuccess = { session ->
                        currentSession = session
                        _authState.value = AuthState.SignedIn(session)
                        Result.success(session)
                    },
                    onFailure = { error ->
                        _authState.value = AuthState.Error(
                            error.message ?: "Sign in failed. Please try again."
                        )
                        Result.failure(error)
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _authState.value = AuthState.Error(
                    e.message ?: "Sign in failed. Please try again."
                )
                Result.failure(e)
            }
        }

    suspend fun signOut() {
        mutex.withLock { clearSession() }
    }

    suspend fun simulateSessionExpired(refreshSucceeds: Boolean): Boolean =
        mutex.withLock {
            val session = currentSession
            if (session == null || recoveryAttemptedForSession) {
                clearSession()
                return@withLock false
            }

            recoveryAttemptedForSession = true
            val expiredSession = session.copy(
                expirationTimeMillis = System.currentTimeMillis() - 1
            )
            currentSession = expiredSession

            try {
                provider.refreshSession(expiredSession, refreshSucceeds).fold(
                    onSuccess = { refreshedSession ->
                        currentSession = refreshedSession
                        _authState.value = AuthState.SignedIn(refreshedSession)
                        true
                    },
                    onFailure = {
                        clearSession()
                        false
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                clearSession()
                false
            }
        }

    private fun clearSession() {
        currentSession = null
        recoveryAttemptedForSession = false
        _authState.value = AuthState.SignedOut
    }
}

/** Local practice provider; it does not validate identity with a backend. */
private class FakeAuthProvider {
    suspend fun signIn(username: String, password: String): Result<UserSession> {
        delay(500)

        if (username.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Username and password cannot be empty"))
        }
        if (password.length < MIN_PASSWORD_LENGTH) {
            return Result.failure(IllegalArgumentException("Password must be at least 4 characters"))
        }

        val normalizedUsername = username.trim()
        return Result.success(
            UserSession(
                userId = UUID.randomUUID().toString(),
                username = normalizedUsername,
                displayName = normalizedUsername.replaceFirstChar { it.uppercase() },
                accessToken = createOpaqueValue(),
                refreshToken = createOpaqueValue(),
                expirationTimeMillis = System.currentTimeMillis() + SESSION_DURATION_MILLIS
            )
        )
    }

    suspend fun refreshSession(
        session: UserSession,
        refreshSucceeds: Boolean
    ): Result<UserSession> {
        delay(300)
        if (!refreshSucceeds) {
            return Result.failure(IllegalStateException("Session refresh was rejected"))
        }

        return Result.success(
            session.copy(
                accessToken = createOpaqueValue(),
                expirationTimeMillis = System.currentTimeMillis() + SESSION_DURATION_MILLIS
            )
        )
    }

    private fun createOpaqueValue(): String = UUID.randomUUID().toString()

    private companion object {
        const val MIN_PASSWORD_LENGTH = 4
        const val SESSION_DURATION_MILLIS = 60 * 60 * 1000L
    }
}
