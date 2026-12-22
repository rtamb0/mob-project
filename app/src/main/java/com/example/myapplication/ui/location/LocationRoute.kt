package com.example.myapplication.ui.location

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.core.content.ContextCompat
import com.example.myapplication.data.repository.LocationRepository
import kotlinx.serialization.Serializable

@Serializable
object LocationScreenRoute

@Composable
fun LocationRoute(
    repository: LocationRepository,
    onBack: () -> Unit = {}
) {
    val viewModel: LocationViewModel = viewModel {
        LocationViewModel(repository)
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val storeName by viewModel.storeName.collectAsStateWithLifecycle()
    val submittedStoreName by viewModel.submittedStoreName.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) viewModel.loadCurrentLocation()
            else viewModel.onPermissionDenied()
        }
    )

    DisposableEffect(lifecycleOwner, context, viewModel) {
        fun syncPermissionState() {
            val isGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            viewModel.onPermissionChanged(isGranted)
        }

        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) syncPermissionState()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        syncPermissionState()

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LocationScreen(
        uiState = uiState,
        storeName = storeName,
        submittedStoreName = submittedStoreName,
        onStoreNameChange = viewModel::onStoreNameChange,
        onRequestLocation = {
            viewModel.submitStoreName()
            val isGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            if (isGranted) viewModel.loadCurrentLocation()
            else permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        },
        onBack = onBack
    )
}
