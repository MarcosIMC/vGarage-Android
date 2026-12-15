package com.mimc_software.vgarageandroid.addParking.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.GoogleMapComposable
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.seconds

@Composable
fun GoogleMapEmbedder(
    modifier: Modifier = Modifier,
    cameraPositionState: CameraPositionState,
    hasLocationPermission: Boolean = false,
    content: @Composable @GoogleMapComposable () -> Unit = {}
) {
    var mountMap by remember { mutableStateOf(false) }
    var showPlaceholder by remember { mutableStateOf(true) }
    val mapLoaded = remember { CompletableDeferred<Unit>() }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        withFrameNanos { }
        mountMap = true

        withTimeoutOrNull(10.seconds) { mapLoaded.await() }
        showPlaceholder = false
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (mountMap) {
            GoogleMap(
                modifier = Modifier.matchParentSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(isMyLocationEnabled = hasLocationPermission),
                uiSettings = MapUiSettings(myLocationButtonEnabled = hasLocationPermission),
                onMapLoaded = { mapLoaded.complete(Unit) },
                content = content
            )
        }
        if (showPlaceholder) {
            Box(
                modifier = Modifier.matchParentSize().background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}
