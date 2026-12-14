package com.mimc_software.vgarageandroid.vehicleDetails.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.mimc_software.vgarageandroid.addVehicle.data.VehicleEntity
import com.mimc_software.vgarageandroid.vehicleDetails.ui.model.ParkingFormModel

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
data class ParkingEntity(
    @PrimaryKey val uid: String,
    @ColumnInfo (name = "vehicleId") val vehicleId: String,
    @ColumnInfo (name = "parkingNumber") val parkingNumber: String,
    @ColumnInfo (name = "parkingColor") val parkingColor: String,
    @ColumnInfo (name = "parkingFloor") val parkingFloor: String
)

fun ParkingEntity.toUiModel() = ParkingFormModel(
    uid = this.uid,
    vehicleId = this.vehicleId,
    parkingNumber = this.parkingNumber,
    parkingColor = this.parkingColor,
    parkingFloor = this.parkingFloor
)
