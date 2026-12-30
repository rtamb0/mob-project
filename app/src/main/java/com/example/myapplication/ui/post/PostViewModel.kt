package com.example.myapplication.ui.post

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.PostRepository
import com.example.myapplication.data.repository.UserRepository
import com.example.myapplication.model.User
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

class PostViewModel(
    private val repository: PostRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _users = MutableStateFlow<Map<Int, User>>(emptyMap())

    private val _refreshError = MutableStateFlow<String?>(null)
    private val _initialRefreshFinished = MutableStateFlow(false)

    val uiState: StateFlow<PostUiState> = combine(
        repository.observePosts(),
        searchQuery.debounce(400).distinctUntilChanged(),
        _users,
        _refreshError,
        _initialRefreshFinished
    ) { posts, query, users, refreshError, refreshFinished ->

        val postsWithUsers = posts.map { post ->
            post.copy(user = users[post.userId])
        }

        val filteredPosts = postsWithUsers.filter { post ->
            post.title.contains(query, ignoreCase = true) ||
                    post.body.contains(query, ignoreCase = true) ||
                    query.isBlank()
        }

        when {
            posts.isEmpty() && !refreshFinished ->
                PostUiState.Loading

            posts.isEmpty() && refreshError != null ->
                PostUiState.Error(refreshError)

            filteredPosts.isEmpty() ->
                PostUiState.Empty

            else ->
                PostUiState.Success(filteredPosts)
        }

    }.catch { e ->
        emit(PostUiState.Error(e.message ?: "Failed to observe posts"))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PostUiState.Loading
    )

    init {
        loadPosts()
        loadUsers()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun loadPosts() {
        viewModelScope.launch {
            _refreshError.value = null
            try {
                repository.refreshPosts()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _refreshError.value = e.message ?: "Failed to load posts"
            } finally {
                _initialRefreshFinished.value = true
            }
        }
    }

    private fun loadUsers() {
        viewModelScope.launch {
            try {
                _users.value = userRepository.getUsers().associateBy { it.id }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _users.value = emptyMap()
            }
        }
    }
}
