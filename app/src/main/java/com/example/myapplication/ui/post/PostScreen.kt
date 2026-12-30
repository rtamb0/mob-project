package com.example.myapplication.ui.post

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.components.PostCard
import com.example.myapplication.ui.location.ShoppingLocationCard
import androidx.compose.material3.OutlinedButton

@Composable
fun PostScreen(
    uiState: PostUiState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onRetry: () -> Unit = {},
    onOpenDetail: (Int) -> Unit = {},
    onOpenLocation: () -> Unit = {},
    onOpenReminder: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ShoppingLocationCard(onClick = onOpenLocation)
        OutlinedButton(onClick = onOpenReminder, modifier = Modifier.fillMaxWidth()) {
            Text("Queue Summary Reminder")
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            label = { Text("Search posts") },
            placeholder = { Text("Enter post title or body...") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            when (uiState) {
                is PostUiState.Loading -> {
                    CircularProgressIndicator()
                }

                is PostUiState.Empty -> {
                    Text(
                        text = if (searchQuery.isBlank()) {
                            "No posts available."
                        } else {
                            "No posts match your search."
                        },
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                is PostUiState.Error -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = uiState.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Button(onClick = onRetry) {
                            Text("Retry")
                        }
                    }
                }

                is PostUiState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            uiState.posts,
                            key = { it.id }
                        ) { post ->
                            PostCard(
                                post = post,
                                onOpenDetail = onOpenDetail
                            )
                        }
                    }
                }
            }
        }
    }
}
