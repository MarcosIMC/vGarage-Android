package com.mimc_software.vgarageandroid.vehicleDetails.domain

import com.mimc_software.vgarageandroid.vehicleDetails.data.LocationRepository
import javax.inject.Inject

class ObserveSavedLocationUseCase @Inject constructor(
    private val locationRepository: LocationRepository
) {
    operator fun invoke(vehicleId: String) = locationRepository.observeLocation(vehicleId)
}
