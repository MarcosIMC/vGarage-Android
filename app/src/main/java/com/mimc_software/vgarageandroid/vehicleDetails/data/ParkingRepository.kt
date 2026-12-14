package com.mimc_software.vgarageandroid.vehicleDetails.data

import com.mimc_software.vgarageandroid.vehicleDetails.ui.model.ParkingFormModel
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ParkingRepository @Inject constructor(private val parkingDao: ParkingDao){
    suspend fun add(parkingEntity: ParkingEntity): Long {
        return parkingDao.addParkingFromVehicle(parkingEntity)
    }

    suspend fun getParking(vehicleId: String): ParkingEntity? {
        return parkingDao.getParkingFrom(vehicleId)
    }

    suspend fun deleteParking(vehicleId: String): Int {
        return parkingDao.deleteParkingFrom(vehicleId)
    }

    suspend fun updateParking(parkingFormModel: ParkingFormModel): Int {
        return parkingDao.updateParking(
            uid = parkingFormModel.uid,
            vehicleId = parkingFormModel.vehicleId,
            parkingNumber = parkingFormModel.parkingNumber,
            parkingColor = parkingFormModel.parkingColor,
            parkingFloor = parkingFormModel.parkingFloor
        )
    }
}
