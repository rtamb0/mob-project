package com.example.myapplication.ui.reminder

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.serialization.Serializable

@Serializable
object BackgroundReminderScreenRoute

@Composable
fun BackgroundReminderRoute(onBack: () -> Unit) {
    val context = LocalContext.current
    val viewModel: BackgroundReminderViewModel = viewModel { BackgroundReminderViewModel(context) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var permissionMessage by remember { mutableStateOf("") }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionMessage = ""
            viewModel.schedule()
        } else {
            permissionMessage = "Notification permission denied. The reminder was not scheduled. Change the permission in Settings."
        }
    }

    BackgroundReminderScreen(
        uiState = uiState,
        permissionMessage = permissionMessage,
        onSchedule = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.schedule()
            }
        },
        onCancel = viewModel::cancel,
        onRequireNetworkChange = viewModel::setRequireNetwork,
        onBack = onBack
    )
}
