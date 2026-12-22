package com.example.myapplication.ui.location

import com.example.myapplication.data.repository.LocationCoordinates

sealed interface LocationUiState {
    data object Idle : LocationUiState
    data object Loading : LocationUiState
    data class Success(val coordinates: LocationCoordinates) : LocationUiState
    data object PermissionDenied : LocationUiState
    data object Unavailable : LocationUiState
}
