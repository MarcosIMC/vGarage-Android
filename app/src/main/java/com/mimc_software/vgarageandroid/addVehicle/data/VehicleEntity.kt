package com.mimc_software.vgarageandroid.addVehicle.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.mimc_software.vgarageandroid.addVehicle.ui.model.VehicleModel
import java.time.LocalDate

@Entity
data class VehicleEntity (
    @PrimaryKey val uid: String,
    @ColumnInfo (name = "brand") val brand: String,
    @ColumnInfo (name = "model") val model: String?,
    @ColumnInfo (name = "year") val year: LocalDate?,
    @ColumnInfo (name = "revision") val revision: LocalDate?,
    @ColumnInfo (name = "image") val image: String?, // Image stored as a URI string
    @ColumnInfo (name = "others") val others: String?,
    @ColumnInfo (name = "garageId") val garageId: String
)

fun VehicleEntity.toUiModel(): VehicleModel {
    return VehicleModel(
        uid = this.uid,
        brand = this.brand,
        model = this.model.orEmpty(),
        year = this.year,
        revision = this.revision,
        image = this.image.orEmpty(),
        others = this.others.orEmpty(),
        displayName = "${this.brand} ${this.model.orEmpty()}".trimEnd(),
        garageId = this.garageId
    )
}
