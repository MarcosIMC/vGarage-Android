package com.mimc_software.vgarageandroid.vehicleDetails.domain

import com.mimc_software.vgarageandroid.vehicleDetails.data.ParkingEntity

sealed class GetParkingResult {
    data class Success(val parking: ParkingEntity?): GetParkingResult()
    data class Error(val exception: Throwable): GetParkingResult()
}