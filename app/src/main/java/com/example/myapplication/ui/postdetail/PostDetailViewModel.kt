package com.example.myapplication.ui.postdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.PostRepository
import com.example.myapplication.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PostDetailViewModel(
    private val postId: Int,
    private val postRepository: PostRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<PostDetailUiState>(PostDetailUiState.Loading)
    val uiState: StateFlow<PostDetailUiState> = _uiState.asStateFlow()

    init {
        loadPostDetail()
    }

    fun loadPostDetail() {
        viewModelScope.launch {
            _uiState.value = PostDetailUiState.Loading
            _uiState.value = try {
                val detail = postRepository.getPostDetail(postId)
                val user = detail.user ?: try {
                    userRepository.getUserById(detail.userId)
                } catch (e: Exception) {
                    null
                }
                val fullDetail = detail.copy(user = user)
                PostDetailUiState.Success(fullDetail)
            } catch (e: Exception) {
                PostDetailUiState.Error(e.message ?: "Failed to load post detail")
            }
        }
    }
}
