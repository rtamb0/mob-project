package com.example.myapplication.ui.location

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.LocationFetchResult
import com.example.myapplication.data.repository.LocationRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LocationViewModel(
    private val repository: LocationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<LocationUiState>(LocationUiState.Idle)
    val uiState: StateFlow<LocationUiState> = _uiState.asStateFlow()

    private val _storeName = MutableStateFlow("")
    val storeName: StateFlow<String> = _storeName.asStateFlow()

    private val _submittedStoreName = MutableStateFlow("")
    val submittedStoreName: StateFlow<String> = _submittedStoreName.asStateFlow()

    private var locationJob: Job? = null

    fun onStoreNameChange(value: String) {
        _storeName.value = value
    }

    fun submitStoreName() {
        _submittedStoreName.value = _storeName.value.trim()
    }

    fun loadCurrentLocation() {
        locationJob?.cancel()
        locationJob = viewModelScope.launch {
            _uiState.value = LocationUiState.Loading
            try {
                _uiState.value = when (val result = repository.getCurrentLocation()) {
                    is LocationFetchResult.Success -> LocationUiState.Success(result.coordinates)
                    LocationFetchResult.PermissionDenied -> LocationUiState.PermissionDenied
                    LocationFetchResult.Unavailable -> LocationUiState.Unavailable
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.value = LocationUiState.Unavailable
            }
        }
    }

    fun onPermissionDenied() {
        locationJob?.cancel()
        _uiState.value = LocationUiState.PermissionDenied
    }

    fun onPermissionChanged(isGranted: Boolean) {
        if (isGranted && _uiState.value == LocationUiState.PermissionDenied) {
            _uiState.value = LocationUiState.Idle
        } else if (!isGranted && _uiState.value is LocationUiState.Success) {
            locationJob?.cancel()
            _uiState.value = LocationUiState.Idle
        } else if (!isGranted && _uiState.value == LocationUiState.Loading) {
            locationJob?.cancel()
            _uiState.value = LocationUiState.Idle
        }
    }
}
