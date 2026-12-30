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
    onOpenLocation: () -> Unit = {},
    onOpenReminder: () -> Unit = {},
    onOpenDetail: (Int) -> Unit = {}
) {
    val viewModel: PostViewModel = viewModel {
        PostViewModel(repository, userRepo)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    PostScreen(
        uiState = uiState,
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onRetry = viewModel::loadPosts,
        onOpenDetail = onOpenDetail,
        onOpenLocation = onOpenLocation,
        onOpenReminder = onOpenReminder
    )
}
