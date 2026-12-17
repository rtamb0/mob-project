package com.example.myapplication.ui.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.repository.AuthRepository
import kotlinx.serialization.Serializable

@Serializable
object AuthRoute

@Composable
fun AuthRoute(
    authRepository: AuthRepository
) {
    val viewModel: AuthViewModel = viewModel {
        AuthViewModel(authRepository)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()

    AuthScreen(
        uiState = uiState,
        authState = authState,
        onUsernameChange = viewModel::onUsernameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onSignInClick = viewModel::signIn
    )
}
