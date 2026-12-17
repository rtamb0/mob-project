package com.example.myapplication.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.auth.AuthState
import com.example.myapplication.data.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    val authState: StateFlow<AuthState> = authRepository.authState

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.restoreSession()
        }
    }

    fun onUsernameChange(username: String) {
        _uiState.update { it.copy(username = username, errorMessage = null, noticeMessage = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, errorMessage = null, noticeMessage = null) }
    }

    fun signIn() {
        if (_uiState.value.isLoading) return
        val currentUi = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, noticeMessage = null) }
            try {
                val result = authRepository.signIn(currentUi.username, currentUi.password)
                result.onSuccess {
                    _uiState.update { it.copy(isLoading = false, password = "", errorMessage = null) }
                }.onFailure {
                    _uiState.update { it.copy(isLoading = false) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Failed to sign in. Please try again."
                    )
                }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
            _uiState.value = AuthUiState()
        }
    }

    fun simulateSessionExpired(refreshSucceeds: Boolean) {
        viewModelScope.launch {
            val recovered = authRepository.simulateSessionExpired(refreshSucceeds)
            _uiState.update {
                it.copy(
                    password = "",
                    errorMessage = if (recovered) null else "Session expired. Please sign in again.",
                    noticeMessage = if (recovered) "Session renewed after a simulated 401." else null
                )
            }
        }
    }
}
