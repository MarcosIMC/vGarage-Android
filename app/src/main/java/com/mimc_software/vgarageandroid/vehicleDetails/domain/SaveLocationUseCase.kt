package com.mimc_software.vgarageandroid.vehicleDetails.domain

import com.mimc_software.vgarageandroid.addParking.service.CurrentLocationProvider
import com.mimc_software.vgarageandroid.addParking.service.LocationPermissionChecker
import com.mimc_software.vgarageandroid.vehicleDetails.data.LocationRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class SaveLocationUseCase @Inject constructor(
    private val locationRepository: LocationRepository,
    private val currentLocationProvider: CurrentLocationProvider,
    private val permissionChecker: LocationPermissionChecker
) {
    suspend operator fun invoke(vehicleId: String): SaveLocationResult {
        if (!permissionChecker.hasLocationPermission()) return SaveLocationResult.PermissionDenied

        val coordinates = try {
            currentLocationProvider.getCurrentLocation()
        } catch (_: SecurityException) {
            return SaveLocationResult.PermissionDenied
        } catch (_: IllegalArgumentException) {
            return SaveLocationResult.LocationUnavailable
        } ?: return SaveLocationResult.LocationUnavailable

        return try {
            locationRepository.save(LocationModel(vehicleId, coordinates.latitude, coordinates.longitude))
            SaveLocationResult.Success
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            SaveLocationResult.PersistenceError(e)
        }
    }
}
