package com.mimc_software.vgarageandroid.vehicleDetails.domain

import com.mimc_software.vgarageandroid.vehicleDetails.data.MaintenanceEntity

sealed class GetMaintenanceResult {
    data class Success(val maintenance: MaintenanceEntity?): GetMaintenanceResult()
    data class Error(val exception: Throwable): GetMaintenanceResult()
}