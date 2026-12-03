package com.example.myapplication.ui.post

import com.example.myapplication.model.Post

sealed interface PostUiState {
    data object Loading : PostUiState
    data class Success(val posts: List<Post>) : PostUiState
    data object Empty : PostUiState
    data class Error(val message: String) : PostUiState
}
