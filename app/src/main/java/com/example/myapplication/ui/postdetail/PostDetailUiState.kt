package com.example.myapplication.ui.postdetail

import com.example.myapplication.model.PostDetail

sealed interface PostDetailUiState {
    data object Loading : PostDetailUiState
    data class Success(val postDetail: PostDetail) : PostDetailUiState
    data object Empty : PostDetailUiState
    data class Error(val message: String) : PostDetailUiState
}
