package com.mimc_software.vgarageandroid.vehicleDetails.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.mimc_software.vgarageandroid.addVehicle.data.VehicleEntity

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = VehicleEntity::class,
            parentColumns = ["uid"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class LocationEntity(
    @PrimaryKey val vehicleId: String,
    val latitude: Double,
    val longitude: Double
)
