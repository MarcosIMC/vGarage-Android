package com.mimc_software.vgarageandroid.database

import android.content.Context
import androidx.room.Room
import com.mimc_software.vgarageandroid.addGarage.data.GarageDao
import com.mimc_software.vgarageandroid.addVehicle.data.VehicleDao
import com.mimc_software.vgarageandroid.vehicleDetails.data.LocationDao
import com.mimc_software.vgarageandroid.vehicleDetails.data.MaintenanceDao
import com.mimc_software.vgarageandroid.vehicleDetails.data.ParkingDao
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [DatabaseModule::class]
)
class TestDatabaseModule {
    @Provides
    fun provideGarageDao(appDatabase: AppDatabase): GarageDao {
        return appDatabase.garageDao()
    }

    @Provides
    fun provideVehicleDao(appDatabase: AppDatabase): VehicleDao {
        return appDatabase.vehicleDao()
    }

    @Provides
    fun provideLocationDao(appDatabase: AppDatabase): LocationDao = appDatabase.locationDao()

    @Provides
    fun provideMaintenanceDao(appDatabase: AppDatabase): MaintenanceDao = appDatabase.maintenanceDao()

    @Provides
    fun provideParkingDao(appDatabase: AppDatabase): ParkingDao = appDatabase.parkingDao()

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext appContext: Context): AppDatabase {
        return Room.inMemoryDatabaseBuilder(
            appContext,
            AppDatabase::class.java
        ).allowMainThreadQueries()
            .build()
    }
}
