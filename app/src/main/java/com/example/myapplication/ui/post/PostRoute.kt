package com.example.myapplication.ui.post

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.repository.PostRepository
import com.example.myapplication.data.repository.UserRepository
import kotlinx.serialization.Serializable

@Serializable
object Post

@Composable
fun PostRoute(
    repository: PostRepository,
    userRepo: UserRepository,
    onOpenDetail: (Int) -> Unit = {},
) {
    val viewModel = viewModel {
        PostViewModel(repository, userRepo)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PostScreen(
        uiState = uiState,
        onRetry = viewModel::loadPosts,
        onOpenDetail = onOpenDetail
    )
}
