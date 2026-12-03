package com.example.myapplication.ui.post

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.PostRepository
import com.example.myapplication.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PostViewModel(
    private val repository: PostRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<PostUiState>(PostUiState.Loading)
    val uiState: StateFlow<PostUiState> = _uiState.asStateFlow()

    init {
        loadPosts()
    }

    fun loadPosts() {
        viewModelScope.launch {
            _uiState.value = PostUiState.Loading
            _uiState.value = try {
                val data = repository.getPosts()
                if (data.isEmpty()) PostUiState.Empty
                else data.forEach { post ->
                    post.userId.let { userId ->
                        val user = userRepository.getUserById(userId)
                        post.user = user
                    }
                }
                PostUiState.Success(data)
            } catch (e: Exception) {
                PostUiState.Error(e.message ?: "Gagal memuat data")
            }
        }
    }
}
