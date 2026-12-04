package com.example.myapplication.ui.postdetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.repository.PostRepository
import com.example.myapplication.data.repository.UserRepository
import kotlinx.serialization.Serializable

@Serializable
data class PostDetailRoute(val id: Int)

@Composable
fun PostDetailRoute(
    postId: Int,
    postRepository: PostRepository,
    userRepository: UserRepository,
    onBack: () -> Unit = {},
    onUserClick: (Int) -> Unit = {}
) {
    val viewModel = viewModel {
        PostDetailViewModel(postId, postRepository, userRepository)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PostDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::loadPostDetail,
        onUserClick = onUserClick
    )
}
