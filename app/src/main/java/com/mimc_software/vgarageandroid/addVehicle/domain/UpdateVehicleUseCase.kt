package com.mimc_software.vgarageandroid.addVehicle.domain

import com.mimc_software.vgarageandroid.addVehicle.data.VehicleEntity
import com.mimc_software.vgarageandroid.addVehicle.data.VehicleRepository
import javax.inject.Inject

class UpdateVehicleUseCase @Inject constructor(
    private val vehicleRepository: VehicleRepository
) {
    suspend operator fun invoke(vehicle: VehicleEntity): Boolean {
        return vehicleRepository.update(vehicle) > 0
    }
}
