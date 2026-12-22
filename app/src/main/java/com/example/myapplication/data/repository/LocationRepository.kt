package com.example.myapplication.data.repository

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class LocationCoordinates(
    val latitude: Double,
    val longitude: Double
)

sealed interface LocationFetchResult {
    data class Success(val coordinates: LocationCoordinates) : LocationFetchResult
    data object PermissionDenied : LocationFetchResult
    data object Unavailable : LocationFetchResult
}

class LocationRepository(context: Context) {
    private val appContext = context.applicationContext
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(appContext)

    suspend fun getCurrentLocation(): LocationFetchResult {
        val permissionGranted = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!permissionGranted) return LocationFetchResult.PermissionDenied

        return try {
            val location = requestSingleLocation()
            if (location == null) {
                LocationFetchResult.Unavailable
            } else {
                LocationFetchResult.Success(
                    LocationCoordinates(
                        latitude = location.latitude,
                        longitude = location.longitude
                    )
                )
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: SecurityException) {
            LocationFetchResult.PermissionDenied
        } catch (_: Exception) {
            LocationFetchResult.Unavailable
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleLocation(): Location? =
        suspendCancellableCoroutine { continuation ->
            val cancellationTokenSource = CancellationTokenSource()
            continuation.invokeOnCancellation { cancellationTokenSource.cancel() }

            try {
                fusedLocationClient.getCurrentLocation(
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                    cancellationTokenSource.token
                ).addOnSuccessListener { location ->
                    if (continuation.isActive) continuation.resume(location)
                }.addOnFailureListener { exception ->
                    if (continuation.isActive) continuation.resumeWithException(exception)
                }
            } catch (exception: Exception) {
                if (continuation.isActive) continuation.resumeWithException(exception)
            }
        }
}
