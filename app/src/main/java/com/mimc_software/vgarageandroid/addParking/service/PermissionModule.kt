package com.mimc_software.vgarageandroid.addParking.service

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class PermissionModule {
    @Binds
    abstract fun bindLocationPermissionChecker(
        implementation: AndroidLocationPermissionChecker
    ): LocationPermissionChecker

    @Binds
    abstract fun bindCurrentLocationProvider(
        implementation: AndroidCurrentLocationProvider
    ): CurrentLocationProvider
}
