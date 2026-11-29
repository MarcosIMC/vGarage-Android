package com.mimc_software.vgarageandroid.vehicleDetails.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface ParkingDao {
    @Transaction
    @Query("SELECT * FROM ParkingEntity WHERE vehicleId = :vehicleId")
    suspend fun getParkingFrom(vehicleId: String): ParkingEntity?

    @Insert
    suspend fun addParkingFromVehicle(parking: ParkingEntity): Long

    @Transaction
    @Query("DELETE FROM ParkingEntity WHERE vehicleID = :vehicleId")
    suspend fun deleteParkingFrom(vehicleId: String): Long

    @Transaction
    @Query("UPDATE ParkingEntity SET parkingNumber = :parkingNumber, parkingColor = :parkingColor, parkingFloor = :parkingFloor WHERE vehicleId = :vehicleId")
    suspend fun updateParking(parkingNumber: String, parkingColor: String, parkingFloor: Int, vehicleId: String): Long
}