package com.mimc_software.vgarageandroid.addParking.service

data class LocationCoordinates(val latitude: Double, val longitude: Double)

interface CurrentLocationProvider {
    suspend fun getCurrentLocation(): LocationCoordinates?
}
