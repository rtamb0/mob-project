package com.example.myapplication.ui.userdetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.repository.UserRepository
import kotlinx.serialization.Serializable

@Serializable
data class UserDetailRoute(val id: Int)

@Composable
fun UserDetailRoute(
    userId: Int,
    userRepository: UserRepository,
    onBack: () -> Unit = {}
) {
    val viewModel = viewModel {
        UserDetailViewModel(userId, userRepository)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    UserDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::loadUser
    )
}
