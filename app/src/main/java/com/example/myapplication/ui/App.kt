package com.example.myapplication.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.MyApplication
import com.example.myapplication.navigation.AppNavigation
import com.example.myapplication.ui.components.AppHeader
import com.example.myapplication.ui.auth.AuthViewModel

@Composable
fun App() {
    val context = LocalContext.current
    val app = context.applicationContext as MyApplication
    val authViewModel: AuthViewModel = viewModel {
        AuthViewModel(app.authRepository)
    }
    val authState by authViewModel.authState.collectAsStateWithLifecycle()
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            AppHeader(
                authState = authState,
                sessionNotice = authUiState.noticeMessage,
                onLogout = authViewModel::signOut,
                onSimulateSessionExpired = authViewModel::simulateSessionExpired
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    innerPadding
                )
        ) {
            AppNavigation(
                authState = authState,
                authViewModel = authViewModel,
                postRepository = app.postRepository,
                userRepository = app.userRepository,
                locationRepository = app.locationRepository
            )
        }
    }
}
