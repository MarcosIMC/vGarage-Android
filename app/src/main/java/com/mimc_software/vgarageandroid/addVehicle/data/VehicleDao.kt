package com.mimc_software.vgarageandroid.addVehicle.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

@Dao
interface VehicleDao {
    @Transaction
    @Query("SELECT * FROM VehicleEntity WHERE garageId = :garageId")
    suspend fun getVehiclesFrom(garageId: String): List<VehicleEntity>?

    @Insert
    suspend fun addVehicle(vehicle: VehicleEntity): Long

    @Update
    suspend fun updateVehicle(vehicle: VehicleEntity): Int

    @Transaction
    suspend fun deleteVehicle(garageId: String, vehicleId: String): Boolean {
        val deleted = deleteVehicleRow(garageId, vehicleId) > 0
        if (deleted) deleteVehicleMaintenances(vehicleId)
        return deleted
    }

    @Query("DELETE FROM VehicleEntity WHERE garageId = :garageId AND uid = :vehicleId")
    suspend fun deleteVehicleRow(garageId: String, vehicleId: String): Int

    @Query("DELETE FROM MaintenanceEntity WHERE vehicleId = :vehicleId")
    suspend fun deleteVehicleMaintenances(vehicleId: String)

    @Transaction
    @Query("SELECT * FROM VehicleEntity WHERE uid = :vehicleId")
    suspend fun getVehicleBy(vehicleId: String): VehicleEntity?
}
