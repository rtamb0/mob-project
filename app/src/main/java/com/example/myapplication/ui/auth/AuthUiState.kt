package com.example.myapplication.ui.auth

/**
 * UI state representation for the authentication screen form inputs.
 */
data class AuthUiState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
