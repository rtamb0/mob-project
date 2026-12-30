package com.example.myapplication.ui.reminder

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun BackgroundReminderScreen(
    uiState: BackgroundReminderUiState,
    permissionMessage: String,
    onSchedule: () -> Unit,
    onCancel: () -> Unit,
    onRequireNetworkChange: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedButton(onClick = onBack) {
            Text("Back")
        }
        Text("Queue Summary Reminder", style = MaterialTheme.typography.headlineMedium)
        Text("Status: ${uiState.workStatus}", style = MaterialTheme.typography.bodyLarge)
        if (permissionMessage.isNotBlank()) {
            Text(permissionMessage, color = MaterialTheme.colorScheme.error)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Require internet connection")
            Switch(checked = uiState.requireNetwork, onCheckedChange = onRequireNetworkChange)
        }
        Button(onClick = onSchedule, modifier = Modifier.fillMaxWidth()) { Text("Schedule") }
        OutlinedButton(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Cancel") }
    }
}
