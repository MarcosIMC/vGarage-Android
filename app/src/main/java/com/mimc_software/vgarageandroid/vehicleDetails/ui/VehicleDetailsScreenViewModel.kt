package com.mimc_software.vgarageandroid.vehicleDetails.ui

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mimc_software.vgarageandroid.R
import com.mimc_software.vgarageandroid.addParking.service.LocationPermissionChecker
import com.mimc_software.vgarageandroid.addVehicle.data.toUiModel
import com.mimc_software.vgarageandroid.addVehicle.ui.model.VehicleModel
import com.mimc_software.vgarageandroid.vehicleDetails.data.toUiModel
import com.mimc_software.vgarageandroid.vehicleDetails.domain.GetMaintenancesResult
import com.mimc_software.vgarageandroid.vehicleDetails.domain.GetMaintenancesUseCase
import com.mimc_software.vgarageandroid.vehicleDetails.domain.GetParkingResult
import com.mimc_software.vgarageandroid.vehicleDetails.domain.GetParkingUseCase
import com.mimc_software.vgarageandroid.vehicleDetails.domain.GetVehicleResult
import com.mimc_software.vgarageandroid.vehicleDetails.domain.GetVehicleUseCase
import com.mimc_software.vgarageandroid.vehicleDetails.domain.ObserveSavedLocationUseCase
import com.mimc_software.vgarageandroid.vehicleDetails.domain.SaveLocationResult
import com.mimc_software.vgarageandroid.vehicleDetails.domain.SaveLocationUseCase
import com.mimc_software.vgarageandroid.vehicleDetails.domain.SaveParkingResult
import com.mimc_software.vgarageandroid.vehicleDetails.domain.SaveParkingUseCase
import com.mimc_software.vgarageandroid.vehicleDetails.ui.model.MaintenanceModel
import com.mimc_software.vgarageandroid.vehicleDetails.ui.model.ParkingFormModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import kotlin.uuid.Uuid

sealed class VehicleDetailsUiState {
    object Idle : VehicleDetailsUiState()
    object Loading : VehicleDetailsUiState()
    data class Loaded(
        val vehicleDetails: VehicleModel,
        val vehicleMaintenanceState: VehicleMaintenanceUiState,
        val vehicleParkingState: VehicleParkingUiState
    ) : VehicleDetailsUiState()
    object  Empty : VehicleDetailsUiState()
    data class Error(@StringRes val messageRes: Int) : VehicleDetailsUiState()
}

sealed class VehicleMaintenanceUiState {
    object Idle : VehicleMaintenanceUiState()
    object Loading : VehicleMaintenanceUiState()
    data class Loaded(val maintenances: List<MaintenanceModel>) : VehicleMaintenanceUiState()
    object Empty : VehicleMaintenanceUiState()
}

sealed class VehicleParkingUiState {
    object Idle : VehicleParkingUiState()
    object Loading : VehicleParkingUiState()
    data class Loaded(
        val hasLocationPermission: Boolean,
        val parkingData: AddParkingDataUiState,
        val isSaving: Boolean = false,
        @StringRes val saveErrorRes: Int? = null
    ) : VehicleParkingUiState()
    data class Error(val exception: Throwable): VehicleParkingUiState()
}

data class SaveLocationUiState(val isSaving: Boolean = false, val message: Int? = null)

data class AddParkingDataUiState(
    val vehicleId: String,
    val uid: String? = null,
    val parkingFloor: String = "",
    val parkingColor: String = "",
    val parkingNumber: String = ""
) {
    val isValid: Boolean
        get() = parkingFloor.isNotEmpty() &&
            parkingColor.isNotEmpty() &&
            parkingNumberPattern.matches(parkingNumber)

    private companion object {
        val parkingNumberPattern = Regex("""[\d\w]+[- ]?[\d\w]*""")
    }
}

@HiltViewModel
class VehicleDetailsScreenViewModel @Inject constructor(
    private val getVehicleByIdUseCase: GetVehicleUseCase,
    private val getMaintenancesUseCase: GetMaintenancesUseCase,
    private val getParkingUseCase: GetParkingUseCase,
    private val permissionChecker: LocationPermissionChecker,
    private val saveParkingUseCase: SaveParkingUseCase,
    private val saveLocationUseCase: SaveLocationUseCase,
    private val observeSavedLocationUseCase: ObserveSavedLocationUseCase
): ViewModel() {
    private val _uiState = MutableStateFlow<VehicleDetailsUiState>(VehicleDetailsUiState.Idle)
    val uiState: StateFlow<VehicleDetailsUiState> = _uiState
    private val _uiStateMaintenance = MutableStateFlow<VehicleMaintenanceUiState>(VehicleMaintenanceUiState.Idle)
    val uiStateMaintenance: StateFlow<VehicleMaintenanceUiState> = _uiStateMaintenance
    private val _uiStateParkingFlow = MutableStateFlow<VehicleParkingUiState>(
        VehicleParkingUiState.Idle)
    val uiStateParkingFlow: StateFlow<VehicleParkingUiState> = _uiStateParkingFlow
    private val _saveLocationState = MutableStateFlow(SaveLocationUiState())
    val saveLocationState: StateFlow<SaveLocationUiState> = _saveLocationState
    private val parkingMutex = Mutex()
    private var parkingLoadJob: Job? = null

    fun onParkingFloorChange(newValue: String) {
        updateParkingForm { it.copy(parkingFloor = newValue) }
    }

    fun onParkingColorChange(newValue: String) {
        updateParkingForm { it.copy(parkingColor = newValue) }
    }

    fun onParkingNumberChange(newValue: String) {
        updateParkingForm { it.copy(parkingNumber = newValue) }
    }

    private fun updateParkingForm(edit: (AddParkingDataUiState) -> AddParkingDataUiState) {
        _uiStateParkingFlow.update { state ->
            if (state is VehicleParkingUiState.Loaded && !state.isSaving) {
                state.copy(parkingData = edit(state.parkingData), saveErrorRes = null)
            } else {
                state
            }
        }
    }

    fun onGetVehicleDetails(vehicleId: String) {
        viewModelScope.launch {
            _uiState.value = VehicleDetailsUiState.Loading

            when(val result = getVehicleByIdUseCase(vehicleId)) {
                is GetVehicleResult.Success -> {
                    _uiState.value = VehicleDetailsUiState.Loaded(
                        result.vehicle.toUiModel(),
                        vehicleMaintenanceState = uiState.value.let {
                            when (it) {
                                is VehicleDetailsUiState.Loaded -> it.vehicleMaintenanceState
                                else -> VehicleMaintenanceUiState.Idle
                            }
                        },
                        vehicleParkingState = uiState.value.let {
                            when (it) {
                                is VehicleDetailsUiState.Loaded -> it.vehicleParkingState
                                else -> VehicleParkingUiState.Idle
                            }
                        }
                    )
                }
                else -> {
                    _uiState.value = VehicleDetailsUiState.Error(R.string.vehicle_details_load_error)
                }
            }
        }
    }

    fun onGetVehicleMaintenances(vehicleId: String) {
        viewModelScope.launch {
            when (val result = getMaintenancesUseCase(vehicleId)) {
                is GetMaintenancesResult.Success -> {
                    _uiStateMaintenance.value = if (result.maintenances.isNullOrEmpty()) {
                        VehicleMaintenanceUiState.Empty
                    } else {
                        println("Mantenimientos: ${result.maintenances}")
                        VehicleMaintenanceUiState.Loaded(result.maintenances.map { it.toUiModel() })
                    }
                }

                is GetMaintenancesResult.Error -> {
                    _uiStateMaintenance.value = VehicleMaintenanceUiState.Empty
                }
            }
        }
    }

    fun onGetParking(vehicleId: String) {
        parkingLoadJob?.cancel()
        _uiStateParkingFlow.value = VehicleParkingUiState.Loading
        parkingLoadJob = viewModelScope.launch {
            val result = parkingMutex.withLock { getParkingUseCase(vehicleId) }
            ensureActive()
            _uiStateParkingFlow.value = when (result) {
                is GetParkingResult.Success -> {
                    val parking = result.parking
                    VehicleParkingUiState.Loaded(
                        hasLocationPermission = permissionChecker.hasLocationPermission(),
                        parkingData = AddParkingDataUiState(
                            vehicleId = vehicleId,
                            uid = parking?.uid,
                            parkingFloor = parking?.parkingFloor.orEmpty(),
                            parkingColor = parking?.parkingColor.orEmpty(),
                            parkingNumber = parking?.parkingNumber.orEmpty()
                        )
                    )
                }

                is GetParkingResult.Error -> {
                    VehicleParkingUiState.Error(result.exception)
                }
            }
        }
    }

    fun checkLocationPermission(): Boolean {
        val isGranted = permissionChecker.hasLocationPermission()

        _uiStateParkingFlow.update { state ->
            when (state) {
                is VehicleParkingUiState.Loaded -> {
                    state.copy(hasLocationPermission = isGranted)
                }
                else -> state
            }
        }
        return isGranted
    }

    fun onSaveParking(vehicleId: String) {
        val state = _uiStateParkingFlow.value as? VehicleParkingUiState.Loaded ?: return
        val form = state.parkingData
        if (form.vehicleId != vehicleId || !form.isValid || state.isSaving) return

        val parking = ParkingFormModel(
            uid = form.uid ?: Uuid.random().toString(),
            vehicleId = form.vehicleId,
            parkingNumber = form.parkingNumber,
            parkingColor = form.parkingColor,
            parkingFloor = form.parkingFloor
        )
        _uiStateParkingFlow.value = state.copy(isSaving = true, saveErrorRes = null)
        viewModelScope.launch {
            val result = parkingMutex.withLock { saveParkingUseCase(parking, isNew = form.uid == null) }
            _uiStateParkingFlow.update { current ->
                if (current !is VehicleParkingUiState.Loaded || !current.isSaving || current.parkingData != form) {
                    return@update current
                }
                when (result) {
                    SaveParkingResult.Success -> current.copy(
                        parkingData = form.copy(uid = parking.uid),
                        isSaving = false
                    )
                    is SaveParkingResult.Error -> current.copy(
                        isSaving = false,
                        saveErrorRes = R.string.parking_save_error
                    )
                }
            }
        }
    }

    fun onSaveLocation(vehicleId: String) {
        if (_saveLocationState.value.isSaving) return

        _saveLocationState.value = SaveLocationUiState(isSaving = true)
        viewModelScope.launch {
            try {
                val message = when (saveLocationUseCase(vehicleId)) {
                    SaveLocationResult.Success -> R.string.parking_location_saved
                    SaveLocationResult.PermissionDenied -> R.string.parking_location_permission_denied
                    SaveLocationResult.LocationUnavailable -> R.string.parking_location_unavailable
                    is SaveLocationResult.PersistenceError -> R.string.parking_location_save_error
                }
                _saveLocationState.value = SaveLocationUiState(message = message)
            } finally {
                _saveLocationState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun onSaveLocationPermissionDenied() {
        _saveLocationState.update { it.copy(message = R.string.parking_location_permission_denied) }
    }

    fun onLocationMessageShown() {
        _saveLocationState.update { it.copy(message = null) }
    }

    fun observeSavedLocation(vehicleId: String) = observeSavedLocationUseCase(vehicleId)
}
