package com.example.myapplication.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.auth.AuthState

@Composable
fun AppHeader(
    authState: AuthState,
    sessionNotice: String?,
    onLogout: () -> Unit,
    onSimulateSessionExpired: (refreshSucceeds: Boolean) -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondary)
            .padding(top = 48.dp, bottom = 16.dp, start = 16.dp, end = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                "TruthMedia",
                color = MaterialTheme.colorScheme.onSecondary,
                style = MaterialTheme.typography.titleLarge
            )
            if (authState is AuthState.SignedIn) {
                val session = authState.session
                Text(
                    text = "Signed in as @${session.username}",
                    color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.bodySmall
                )
                if (sessionNotice != null) {
                    Text(
                        text = sessionNotice,
                        color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        if (authState is AuthState.SignedIn) {
            Column(horizontalAlignment = Alignment.End) {
                OutlinedButton(
                    onClick = { menuExpanded = true },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    )
                ) {
                    Text("Session", style = MaterialTheme.typography.labelMedium)
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Simulate 401 (refresh succeeds)") },
                        onClick = {
                            menuExpanded = false
                            onSimulateSessionExpired(true)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Simulate 401 (refresh rejected)") },
                        onClick = {
                            menuExpanded = false
                            onSimulateSessionExpired(false)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Logout") },
                        onClick = {
                            menuExpanded = false
                            onLogout()
                        }
                    )
                }
            }
        }
    }
}
