package com.mimc_software.vgarageandroid.vehicleDetails.domain

sealed class SaveParkingResult {
    object Success : SaveParkingResult()
    data class Error(val exception: Exception) : SaveParkingResult()
}
