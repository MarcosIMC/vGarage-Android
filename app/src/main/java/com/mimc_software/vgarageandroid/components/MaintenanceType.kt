package com.mimc_software.vgarageandroid.components

import com.mimc_software.vgarageandroid.R

data class MaintenanceOptions(
    val icon: Int,
    val maintenance: String,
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
    MaintenanceOptions(R.drawable.headlight, "Luces", MaintenanceType.LIGHTS),
    MaintenanceOptions(R.drawable.oil_change, "Aceite", MaintenanceType.OIL),
    MaintenanceOptions(R.drawable.wheel, "Neumáticos", MaintenanceType.TIRES),
    MaintenanceOptions(R.drawable.coolant_temperature, "Líquidos", MaintenanceType.LIQUIDS),
    MaintenanceOptions(R.drawable.brake_disc, "Frenos", MaintenanceType.BRAKES),
    MaintenanceOptions(R.drawable.engine, "Motor", MaintenanceType.ENGINE),
    MaintenanceOptions(R.drawable.suspension, "Suspensión", MaintenanceType.SUSPENSION),
    MaintenanceOptions(R.drawable.maintenance, "Otros", MaintenanceType.OTHERS)
)
