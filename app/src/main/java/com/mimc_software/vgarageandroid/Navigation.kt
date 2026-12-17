package com.mimc_software.vgarageandroid

import android.net.Uri

sealed class Navigation(val route:String) {
    object Landing:Navigation("landing")
    object AddGarage:Navigation("addGarage")
    object Main: Navigation("main")
    object AddVehicle: Navigation("addVehicle/{garageId}?vehicleId={vehicleId}") {
        fun createRoute(garageId: String, vehicleId: String? = null): String {
            val baseRoute = "addVehicle/${Uri.encode(garageId)}"
            return if (vehicleId == null) baseRoute else "$baseRoute?vehicleId=${Uri.encode(vehicleId)}"
        }
    }
    object VehicleDetails: Navigation("vehicleDetails/{vehicleId}") {
        fun createRoute(vehicleId: String) = "vehicleDetails/$vehicleId"
    }
    object AddMaintenance: Navigation("addMaintenance/{vehicleId}") {
        fun createRoute(vehicleId: String) = "addMaintenance/$vehicleId"
    }
}
