package com.example.myapplication.ui.auth

import com.example.myapplication.model.UserSession

sealed interface AuthState {
    data object Loading : AuthState
    data object SignedOut : AuthState
    data class SignedIn(val session: UserSession) : AuthState
    data class Error(val message: String) : AuthState
}
