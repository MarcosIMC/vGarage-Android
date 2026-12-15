package com.mimc_software.vgarageandroid.addParking.service

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.milliseconds

class AndroidCurrentLocationProvider @Inject constructor(
    @ApplicationContext private val context: Context,
    private val permissionChecker: LocationPermissionChecker
) : CurrentLocationProvider {
    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): LocationCoordinates? {
        if (!permissionChecker.hasLocationPermission()) {
            throw SecurityException("Location permission is required")
        }

        val manager = context.getSystemService(LocationManager::class.java) ?: return null
        val hasFinePermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val providers = buildList {
            add(LocationManager.FUSED_PROVIDER)
            if (hasFinePermission) add(LocationManager.GPS_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
        }
        val provider = providers.firstOrNull {
            manager.hasProvider(it) && manager.isProviderEnabled(it)
        } ?: return null

        return withTimeoutOrNull(20_000L.milliseconds) {
            suspendCancellableCoroutine { continuation ->
                val cancellationSignal = CancellationSignal()
                continuation.invokeOnCancellation { cancellationSignal.cancel() }
                manager.getCurrentLocation(provider, cancellationSignal, context.mainExecutor) { location ->
                    val coordinates = location
                        ?.takeIf { it.latitude in -90.0..90.0 && it.longitude in -180.0..180.0 }
                        ?.let { LocationCoordinates(it.latitude, it.longitude) }
                    continuation.resume(coordinates)
                }
            }
        }
    }
}
