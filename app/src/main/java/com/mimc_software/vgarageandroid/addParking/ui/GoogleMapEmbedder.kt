package com.mimc_software.vgarageandroid.addParking.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.GoogleMapComposable
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun GoogleMapEmbedder(
    modifier: Modifier = Modifier,
    cameraPositionState: CameraPositionState =
        rememberCameraPositionState(),
    hasLocationPermission: Boolean = false,
    content: @Composable @GoogleMapComposable () -> Unit = {}
) {
    GoogleMap(
        modifier = modifier,
        cameraPositionState = cameraPositionState,
        properties = MapProperties(
            isMyLocationEnabled = hasLocationPermission
        ),
        uiSettings = MapUiSettings(
            myLocationButtonEnabled = hasLocationPermission
        ),
        content = content
    )
}