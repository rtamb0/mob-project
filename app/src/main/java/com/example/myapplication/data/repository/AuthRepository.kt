package com.example.myapplication.data.repository

import com.example.myapplication.data.auth.AuthState
import com.example.myapplication.data.auth.UserSession
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class AuthRepository {

    private val _authState = MutableStateFlow<AuthState>(AuthState.SignedOut)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private var currentSession: UserSession? = null

    suspend fun signIn(username: String, password: String): Result<UserSession> {
        _authState.value = AuthState.Loading
        return try {
            delay(800)

            if (username.isBlank() || password.isBlank()) {
                val errorMsg = "Username and password cannot be empty"
                _authState.value = AuthState.Error(errorMsg)
                return Result.failure(IllegalArgumentException(errorMsg))
            }

            if (password.length < 4) {
                val errorMsg = "Password must be at least 4 characters"
                _authState.value = AuthState.Error(errorMsg)
                return Result.failure(IllegalArgumentException(errorMsg))
            }

            val session = UserSession(
                userId = UUID.randomUUID().toString(),
                username = username.trim(),
                displayName = username.trim().replaceFirstChar { it.uppercase() },
                token = "mock_access_token_${UUID.randomUUID()}",
                refreshToken = "mock_refresh_token_${UUID.randomUUID()}",
                expirationTimeMillis = System.currentTimeMillis() + (60 * 60 * 1000)
            )

            currentSession = session
            _authState.value = AuthState.SignedIn(session)
            Result.success(session)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val errorMsg = e.message ?: "An unexpected error occurred during sign in"
            _authState.value = AuthState.Error(errorMsg)
            Result.failure(e)
        }
    }

    suspend fun signOut() {
        currentSession = null
        _authState.value = AuthState.SignedOut
    }

    suspend fun simulateSessionExpired() {
        val session = currentSession
        if (session != null) {
            val expiredSession = session.copy(expirationTimeMillis = System.currentTimeMillis() - 1000)
            currentSession = expiredSession

            val recovered = refreshTokenOrRecover()
            if (!recovered) {
                signOut()
            }
        } else {
            signOut()
        }
    }

    suspend fun refreshTokenOrRecover(): Boolean {
        val session = currentSession ?: return false
        return try {
            delay(500)
            val newSession = session.copy(
                token = "mock_refreshed_token_${UUID.randomUUID()}",
                expirationTimeMillis = System.currentTimeMillis() + (60 * 60 * 1000)
            )
            currentSession = newSession
            _authState.value = AuthState.SignedIn(newSession)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            signOut()
            false
        }
    }
}
