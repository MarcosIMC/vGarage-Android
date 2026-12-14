package com.mimc_software.vgarageandroid.vehicleDetails.domain

import com.mimc_software.vgarageandroid.vehicleDetails.data.ParkingRepository
import javax.inject.Inject

class GetParkingUseCase @Inject constructor(
    private val parkingRepository: ParkingRepository
){
    suspend operator fun invoke(vehicleId: String): GetParkingResult {
        return try {
            val parking = parkingRepository.getParking(vehicleId)
            GetParkingResult.Success(parking)
        } catch (e: Exception) {
            GetParkingResult.Error(e)
        }
    }
}