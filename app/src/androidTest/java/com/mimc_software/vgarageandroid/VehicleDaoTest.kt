package com.mimc_software.vgarageandroid

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.mimc_software.vgarageandroid.addGarage.data.GarageDao
import com.mimc_software.vgarageandroid.database.AppDatabase
import com.mimc_software.vgarageandroid.addVehicle.data.VehicleDao
import com.mimc_software.vgarageandroid.addVehicle.data.VehicleEntity
import com.mimc_software.vgarageandroid.addVehicle.data.VehicleRepository
import com.mimc_software.vgarageandroid.addVehicle.domain.AddVehicleResult
import com.mimc_software.vgarageandroid.addVehicle.domain.AddVehicleUseCase
import com.mimc_software.vgarageandroid.addVehicle.domain.UpdateVehicleUseCase
import com.mimc_software.vgarageandroid.addVehicle.ui.model.VehicleModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class VehicleDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var vehicleDao: VehicleDao
    private lateinit var garageDao: GarageDao
    private lateinit var  addVehicleUseCase: AddVehicleUseCase

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()

        vehicleDao = db.vehicleDao()
        addVehicleUseCase = AddVehicleUseCase(
            vehicleRepository = VehicleRepository(
                vehicleDao = vehicleDao
            )
        )
    }

    @OptIn(ExperimentalUuidApi::class)
    @Test
    fun insertNewVehicle() = runBlocking {
        val result = addVehicleUseCase(
            VehicleModel(
                uid = Uuid.Companion.random().toString(),
                brand = "Toyota",
                model = "Corolla",
                year = LocalDate.now(),
                revision = LocalDate.now(),
                image = "content://images/vehicle_1",
                others = "Some other details",
                displayName = "Toyota Corolla"
            )
        )
        assert(result is AddVehicleResult.Success)
    }

    @Test
    fun updateKeepsOriginalVehicleAndDoesNotInsertMissingVehicle() = runBlocking {
        val updateVehicle = UpdateVehicleUseCase(VehicleRepository(vehicleDao))
        val original = VehicleEntity(
            uid = "vehicle-1",
            brand = "Toyota",
            model = "Corolla",
            year = LocalDate.of(2020, 1, 1),
            revision = null,
            image = null,
            others = null,
            garageId = "garage-1"
        )
        val edited = original.copy(others = "Revisión programada")

        assertFalse(updateVehicle(edited))
        vehicleDao.addVehicle(original)
        assertTrue(updateVehicle(edited))

        assertEquals(edited, vehicleDao.getVehicleBy(original.uid))
        assertEquals(listOf(edited), vehicleDao.getVehiclesFrom(original.garageId))
    }
}
