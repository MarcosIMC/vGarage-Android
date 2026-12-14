package com.mimc_software.vgarageandroid.vehicleDetails.ui.model

import com.mimc_software.vgarageandroid.vehicleDetails.data.ParkingEntity

data class ParkingFormModel (
    val uid: String,
    val vehicleId: String,
    val parkingNumber: String,
    val parkingColor: String,
    val parkingFloor: String
)

fun ParkingFormModel.toEntity() = ParkingEntity(
    uid = this.uid,
    vehicleId = this.vehicleId,
    parkingNumber = this.parkingNumber,
    parkingColor = this.parkingColor,
    parkingFloor = this.parkingFloor
)