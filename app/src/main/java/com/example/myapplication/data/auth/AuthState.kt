package com.example.myapplication.data.auth

/**
 * Sealed interface representing the authentication state lifecycle.
 */
sealed interface AuthState {
    data object Loading : AuthState
    data object SignedOut : AuthState
    data class SignedIn(val session: UserSession) : AuthState
    data class Error(val message: String) : AuthState
}
