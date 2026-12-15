package com.mimc_software.vgarageandroid.vehicleDetails.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationDao {
    @Query("SELECT * FROM LocationEntity WHERE vehicleId = :vehicleId")
    fun observeLocation(vehicleId: String): Flow<LocationEntity?>

    @Upsert
    suspend fun saveCurrentLocation(location: LocationEntity)
}
