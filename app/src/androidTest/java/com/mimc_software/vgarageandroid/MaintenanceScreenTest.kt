package com.mimc_software.vgarageandroid

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.mimc_software.vgarageandroid.addMaintenance.domain.AddMaintenanceUseCase
import com.mimc_software.vgarageandroid.addMaintenance.domain.UpdateMaintenanceUseCase
import com.mimc_software.vgarageandroid.addMaintenance.ui.AddMaintenanceScreen
import com.mimc_software.vgarageandroid.addMaintenance.ui.AddMaintenanceViewModel
import com.mimc_software.vgarageandroid.addMaintenance.ui.MaintenanceMode
import com.mimc_software.vgarageandroid.database.AppDatabase
import com.mimc_software.vgarageandroid.vehicleDetails.data.MaintenanceEntity
import com.mimc_software.vgarageandroid.vehicleDetails.data.MaintenanceRepository
import com.mimc_software.vgarageandroid.vehicleDetails.domain.GetMaintenanceUseCase
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class MaintenanceScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var db: AppDatabase
    private val returned = AtomicBoolean(false)
    private val original = MaintenanceEntity(
        uid = "maintenance-1",
        title = "Cambio de aceite",
        date = LocalDate.of(2026, 12, 12),
        price = 49.95,
        description = "Aceite y filtro",
        kindMaintenance = "OIL",
        vehicleId = "vehicle-1",
    )

    @Before
    fun setUp() = runBlocking {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).build()
        db.maintenanceDao().addMaintenance(original)
        Unit
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun viewShowsSavedTypeAndValuesWithoutEditingOrSaving() {
        open(MaintenanceMode.VIEW)

        compose.onNodeWithText(getString(R.string.maintenance_type_oil)).assertExists()
        compose.onNodeWithText(original.price.toString()).assertExists()
        compose.onAllNodes(hasSetTextAction()).assertCountEquals(0)
        compose.onNodeWithText(getString(R.string.action_save_changes)).assertDoesNotExist()
        compose.onNodeWithText(getString(R.string.maintenance_add_action)).assertDoesNotExist()
    }

    @Test
    fun editUpdatesTheSameRowAndKeepsTheOtherFields() {
        open(MaintenanceMode.EDIT)

        compose.onNode(hasText(original.title) and hasSetTextAction())
            .performTextReplacement("Revisión de aceite")
        compose.onNodeWithText(getString(R.string.action_save_changes)).performScrollTo().performClick()
        compose.waitUntil(5_000) { returned.get() }

        assertEquals(
            listOf(original.copy(title = "Revisión de aceite")),
            runBlocking { db.maintenanceDao().getMaintenancesFrom(original.vehicleId) },
        )
    }

    @Test
    fun leavingEditDiscardsChanges() {
        open(MaintenanceMode.EDIT)

        compose.onNode(hasText(original.title) and hasSetTextAction()).performTextReplacement("Otro título")
        compose.onNodeWithContentDescription(getString(R.string.action_back)).performClick()
        compose.waitUntil(5_000) { returned.get() }

        assertEquals(original, runBlocking { db.maintenanceDao().getMaintenanceBy(original.uid) })
    }

    @Test
    fun createStartsEmptyAndSavesANewRow() {
        val viewModel = open(MaintenanceMode.CREATE)
        compose.onNodeWithText(original.title).assertDoesNotExist()
        compose.runOnIdle {
            viewModel.onMaintenanceTitleChange("Cambio de luces")
            viewModel.onMaintenanceDateChange(original.date)
            viewModel.onMaintenancePriceChange("24,50")
        }
        compose.onNodeWithText(getString(R.string.maintenance_add_action)).performScrollTo().performClick()
        compose.waitUntil(5_000) { returned.get() }

        val rows = runBlocking { db.maintenanceDao().getMaintenancesFrom(original.vehicleId).orEmpty() }
        assertEquals(2, rows.size)
        assertEquals(original, rows.single { it.uid == original.uid })
        val created = rows.single { it.title == "Cambio de luces" }
        assertNotEquals(original.uid, created.uid)
        assertEquals(24.50, created.price, 0.0)
    }

    private fun getString(@StringRes resId: Int): String =
        ApplicationProvider.getApplicationContext<Context>().getString(resId)

    private fun open(mode: MaintenanceMode): AddMaintenanceViewModel {
        val repository = MaintenanceRepository(db.maintenanceDao())
        val arguments = mapOf(
            "vehicleId" to original.vehicleId,
            "mode" to mode.name,
            "maintenanceId" to original.uid.takeUnless { mode == MaintenanceMode.CREATE },
        )
        val viewModel = AddMaintenanceViewModel(
            SavedStateHandle(arguments),
            AddMaintenanceUseCase(repository),
            GetMaintenanceUseCase(repository),
            UpdateMaintenanceUseCase(repository),
        )
        compose.setContent {
            AddMaintenanceScreen(Modifier, viewModel, onBack = { returned.set(true) })
        }
        if (mode != MaintenanceMode.CREATE) {
            compose.waitUntil(5_000) {
                compose.onAllNodes(hasText(original.title)).fetchSemanticsNodes().isNotEmpty()
            }
        }
        return viewModel
    }
}
