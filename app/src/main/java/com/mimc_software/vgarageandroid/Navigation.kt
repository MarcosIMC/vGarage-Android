package com.mimc_software.vgarageandroid

import android.net.Uri
import com.mimc_software.vgarageandroid.addMaintenance.ui.MaintenanceMode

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
    object AddMaintenance: Navigation("addMaintenance/{vehicleId}?mode={mode}&maintenanceId={maintenanceId}") {
        fun createRoute(vehicleId: String, maintenanceId: String?, maintenanceMode: MaintenanceMode): String {
            val baseRoute = "addMaintenance/${Uri.encode(vehicleId)}?mode=${maintenanceMode.name}"
            return if (maintenanceId == null) baseRoute else "$baseRoute&maintenanceId=${Uri.encode(maintenanceId)}"
        }
    }
}
