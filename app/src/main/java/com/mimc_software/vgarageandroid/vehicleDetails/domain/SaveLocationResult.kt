package com.mimc_software.vgarageandroid.vehicleDetails.domain

sealed class SaveLocationResult {
    object Success : SaveLocationResult()
    object PermissionDenied : SaveLocationResult()
    object LocationUnavailable : SaveLocationResult()
    data class PersistenceError(val exception: Exception) : SaveLocationResult()
}
