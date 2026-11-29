package com.mimc_software.vgarageandroid.vehicleDetails.data

import com.mimc_software.vgarageandroid.vehicleDetails.ui.model.ParkingModel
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

    suspend fun deleteParking(vehicleId: String): Long {
        return parkingDao.deleteParkingFrom(vehicleId)
    }

    suspend fun updateParking(parkingModel: ParkingModel): Long {
        return parkingDao.updateParking(parkingModel.parkingNumber, parkingModel.parkingColor, parkingModel.parkingFloor, parkingModel.vehicleId)
    }
}