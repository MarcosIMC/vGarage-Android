package com.mimc_software.vgarageandroid.vehicleDetails.data

import com.mimc_software.vgarageandroid.vehicleDetails.domain.LocationModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationRepository @Inject constructor(private val locationDao: LocationDao) {
    suspend fun save(location: LocationModel) {
        locationDao.saveCurrentLocation(
            LocationEntity(location.vehicleId, location.latitude, location.longitude)
        )
    }

    fun observeLocation(vehicleId: String): Flow<LocationModel?> =
        locationDao.observeLocation(vehicleId).map { entity ->
            entity?.let { LocationModel(it.vehicleId, it.latitude, it.longitude) }
        }
}
