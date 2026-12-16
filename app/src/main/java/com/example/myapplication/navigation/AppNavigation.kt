package com.example.myapplication.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.myapplication.MyApplication
import com.example.myapplication.ui.post.Post
import com.example.myapplication.ui.post.PostRoute
import com.example.myapplication.ui.postdetail.PostDetailRoute
import com.example.myapplication.ui.userdetail.UserDetailRoute

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    val context = LocalContext.current
    val app = context.applicationContext as MyApplication

    NavHost(
        navController = navController,
        startDestination = Post
    ) {
        composable<Post> {
            PostRoute(
                repository = app.postRepository,
                userRepo = app.userRepository,
                onOpenDetail = { id ->
                    navController.navigate(PostDetailRoute(id = id))
                }
            )
        }
        composable<PostDetailRoute> { entry ->
            val route = entry.toRoute<PostDetailRoute>()
            PostDetailRoute(
                postId = route.id,
                postRepository = app.postRepository,
                userRepository = app.userRepository,
                onBack = { navController.popBackStack() },
                onUserClick = { userId ->
                    navController.navigate(UserDetailRoute(id = userId))
                }
            )
        }
        composable<UserDetailRoute> { entry ->
            val route = entry.toRoute<UserDetailRoute>()
            UserDetailRoute(
                userId = route.id,
                userRepository = app.userRepository,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
