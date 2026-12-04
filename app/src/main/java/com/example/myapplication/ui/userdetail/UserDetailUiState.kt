package com.example.myapplication.ui.userdetail

import com.example.myapplication.model.User

sealed interface UserDetailUiState {
    data object Loading : UserDetailUiState
    data class Success(val user: User) : UserDetailUiState
    data object Empty : UserDetailUiState
    data class Error(val message: String) : UserDetailUiState
}
