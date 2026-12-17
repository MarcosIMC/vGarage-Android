package com.mimc_software.vgarageandroid.components

import androidx.annotation.StringRes
import com.mimc_software.vgarageandroid.R

data class MaintenanceOptions(
    val icon: Int,
    @StringRes val labelRes: Int,
    val maintenanceType: MaintenanceType
)

enum class MaintenanceType {
    LIGHTS,
    OIL,
    TIRES,
    LIQUIDS,
    BRAKES,
    ENGINE,
    SUSPENSION,
    OTHERS
}

fun getIcon(maintenanceName: String): Int? =
    maintenanceOptions.find { it.maintenanceType.name == maintenanceName }?.icon

val maintenanceOptions = listOf(
    MaintenanceOptions(R.drawable.headlight, R.string.maintenance_type_lights, MaintenanceType.LIGHTS),
    MaintenanceOptions(R.drawable.oil_change, R.string.maintenance_type_oil, MaintenanceType.OIL),
    MaintenanceOptions(R.drawable.wheel, R.string.maintenance_type_tires, MaintenanceType.TIRES),
    MaintenanceOptions(R.drawable.coolant_temperature, R.string.maintenance_type_liquids, MaintenanceType.LIQUIDS),
    MaintenanceOptions(R.drawable.brake_disc, R.string.maintenance_type_brakes, MaintenanceType.BRAKES),
    MaintenanceOptions(R.drawable.engine, R.string.maintenance_type_engine, MaintenanceType.ENGINE),
    MaintenanceOptions(R.drawable.suspension, R.string.maintenance_type_suspension, MaintenanceType.SUSPENSION),
    MaintenanceOptions(R.drawable.maintenance, R.string.maintenance_type_others, MaintenanceType.OTHERS)
)
