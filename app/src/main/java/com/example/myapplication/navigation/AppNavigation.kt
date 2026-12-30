package com.example.myapplication.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.myapplication.data.auth.AuthState
import com.example.myapplication.data.repository.PostRepository
import com.example.myapplication.data.repository.LocationRepository
import com.example.myapplication.data.repository.UserRepository
import com.example.myapplication.ui.auth.AuthRoute
import com.example.myapplication.ui.auth.AuthViewModel
import com.example.myapplication.ui.post.Post
import com.example.myapplication.ui.post.PostRoute
import com.example.myapplication.ui.location.LocationRoute
import com.example.myapplication.ui.location.LocationScreenRoute
import com.example.myapplication.ui.postdetail.PostDetailRoute
import com.example.myapplication.ui.userdetail.UserDetailRoute
import com.example.myapplication.ui.reminder.BackgroundReminderRoute
import com.example.myapplication.ui.reminder.BackgroundReminderScreenRoute

@Composable
fun AppNavigation(
    authState: AuthState,
    authViewModel: AuthViewModel,
    postRepository: PostRepository,
    userRepository: UserRepository,
    locationRepository: LocationRepository
) {
    when (authState) {
        AuthState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is AuthState.SignedIn -> MainGraph(
            postRepository = postRepository,
            userRepository = userRepository,
            locationRepository = locationRepository
        )

        else -> AuthGraph(authViewModel)
    }
}

@Composable
private fun AuthGraph(authViewModel: AuthViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AuthRoute
    ) {
        composable<AuthRoute> {
            AuthRoute(viewModel = authViewModel)
        }
    }
}

@Composable
private fun MainGraph(
    postRepository: PostRepository,
    userRepository: UserRepository,
    locationRepository: LocationRepository
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Post
    ) {
        composable<Post> {
            PostRoute(
                repository = postRepository,
                userRepo = userRepository,
                onOpenLocation = {
                    navController.navigate(LocationScreenRoute)
                },
                onOpenReminder = { navController.navigate(BackgroundReminderScreenRoute) },
                onOpenDetail = { id ->
                    navController.navigate(PostDetailRoute(id = id))
                }
            )
        }
        composable<LocationScreenRoute> {
            LocationRoute(
                repository = locationRepository,
                onBack = { navController.popBackStack() }
            )
        }
        composable<BackgroundReminderScreenRoute> {
            BackgroundReminderRoute(onBack = { navController.popBackStack() })
        }
        composable<PostDetailRoute> { entry ->
            val route = entry.toRoute<PostDetailRoute>()
            com.example.myapplication.ui.postdetail.PostDetailRoute(
                postId = route.id,
                postRepository = postRepository,
                userRepository = userRepository,
                onBack = { navController.popBackStack() },
                onUserClick = { userId ->
                    navController.navigate(UserDetailRoute(id = userId))
                }
            )
        }
        composable<UserDetailRoute> { entry ->
            val route = entry.toRoute<UserDetailRoute>()
            com.example.myapplication.ui.userdetail.UserDetailRoute(
                userId = route.id,
                userRepository = userRepository,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
