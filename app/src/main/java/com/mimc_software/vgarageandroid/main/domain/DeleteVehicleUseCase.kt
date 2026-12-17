package com.mimc_software.vgarageandroid.main.domain

import com.mimc_software.vgarageandroid.addVehicle.data.VehicleRepository
import javax.inject.Inject

class DeleteVehicleUseCase @Inject constructor(
    private val vehicleRepository: VehicleRepository
) {
    suspend operator fun invoke(garageId: String, vehicleId: String): Boolean {
        return vehicleRepository.delete(garageId, vehicleId)
    }
}
