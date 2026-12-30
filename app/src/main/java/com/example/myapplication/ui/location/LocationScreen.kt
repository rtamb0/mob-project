package com.example.myapplication.ui.location

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.repository.LocationCoordinates
import java.util.Locale

@Composable
fun LocationScreen(
    uiState: LocationUiState,
    storeName: String,
    submittedStoreName: String,
    onStoreNameChange: (String) -> Unit,
    onRequestLocation: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedButton(onClick = onBack) {
            Text("Back")
        }

        Text(
            text = "My Location",
            style = MaterialTheme.typography.headlineMedium
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ShoppingNoteSurface),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = storeName,
                    onValueChange = onStoreNameChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Store name") },
                    singleLine = true
                )
                Button(
                    onClick = onRequestLocation,
                    enabled = uiState != LocationUiState.Loading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (uiState == LocationUiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text("  Getting location...")
                    } else {
                        Text(
                            if (uiState == LocationUiState.PermissionDenied ||
                                uiState == LocationUiState.Unavailable
                            ) {
                                "Try again"
                            } else {
                                "Get location"
                            }
                        )
                    }
                }

                LocationResultContent(
                    uiState = uiState,
                    submittedStoreName = submittedStoreName
                )
            }
        }
    }
}

@Composable
private fun LocationResultContent(
    uiState: LocationUiState,
    submittedStoreName: String
) {
    when (uiState) {
        LocationUiState.Idle -> Unit

        LocationUiState.Loading -> Unit

        is LocationUiState.Success -> LocationNote(
            coordinates = uiState.coordinates,
            storeName = submittedStoreName
        )

        LocationUiState.PermissionDenied -> Text(
            text = "Location permission denied.",
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium
        )

        LocationUiState.Unavailable -> Text(
            text = "Location unavailable.",
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun LocationNote(
    coordinates: LocationCoordinates,
    storeName: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (storeName.isNotBlank()) {
                Text(
                    text = storeName.trim(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CoordinateValue(
                    label = "Latitude",
                    value = formatCoordinate(coordinates.latitude),
                    modifier = Modifier.weight(1f)
                )
                CoordinateValue(
                    label = "Longitude",
                    value = formatCoordinate(coordinates.longitude),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CoordinateValue(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun formatCoordinate(value: Double): String =
    String.format(Locale.getDefault(), "%.2f°", value)
