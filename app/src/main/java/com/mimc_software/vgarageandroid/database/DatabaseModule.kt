package com.mimc_software.vgarageandroid.database

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mimc_software.vgarageandroid.addGarage.data.GarageDao
import com.mimc_software.vgarageandroid.addVehicle.data.VehicleDao
import com.mimc_software.vgarageandroid.vehicleDetails.data.LocationDao
import com.mimc_software.vgarageandroid.vehicleDetails.data.MaintenanceDao
import com.mimc_software.vgarageandroid.vehicleDetails.data.ParkingDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val migration4To5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE ParkingEntity_new (
                uid TEXT NOT NULL PRIMARY KEY,
                vehicleId TEXT NOT NULL,
                parkingNumber TEXT NOT NULL,
                parkingColor TEXT NOT NULL,
                parkingFloor TEXT NOT NULL,
                FOREIGN KEY(vehicleId) REFERENCES VehicleEntity(uid) ON DELETE CASCADE
            )
        """.trimIndent())
        db.execSQL("""
            INSERT INTO ParkingEntity_new (uid, vehicleId, parkingNumber, parkingColor, parkingFloor)
            SELECT uid, vehicleId, parkingNumber, parkingColor, CAST(parkingFloor AS TEXT)
            FROM ParkingEntity
        """.trimIndent())
        db.execSQL("DROP TABLE ParkingEntity")
        db.execSQL("ALTER TABLE ParkingEntity_new RENAME TO ParkingEntity")
    }
}

private val migration5To6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE LocationEntity (
                vehicleId TEXT NOT NULL PRIMARY KEY,
                latitude REAL NOT NULL,
                longitude REAL NOT NULL,
                FOREIGN KEY(vehicleId) REFERENCES VehicleEntity(uid) ON DELETE CASCADE
            )
        """.trimIndent())
    }
}

@Module
@InstallIn(SingletonComponent::class)
class DatabaseModule {
    @Provides
    fun provideGarageDao(appDatabase: AppDatabase): GarageDao {
        return appDatabase.garageDao()
    }

    @Provides
    fun provideVehicleDao(appDatabase: AppDatabase): VehicleDao {
        return appDatabase.vehicleDao()
    }

    @Provides
    fun provideMaintenanceDao(appDatabase: AppDatabase): MaintenanceDao {
        return appDatabase.maintenanceDao()
    }

    @Provides
    fun provideParkingDao(appDatabase: AppDatabase): ParkingDao {
        return appDatabase.parkingDao()
    }

    @Provides
    fun provideLocationDao(appDatabase: AppDatabase): LocationDao {
        return appDatabase.locationDao()
    }

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext appContext: Context): AppDatabase {
        return Room.databaseBuilder(appContext, AppDatabase::class.java, "vGarage")
            .addMigrations(migration4To5, migration5To6)
            .build()
    }
}
