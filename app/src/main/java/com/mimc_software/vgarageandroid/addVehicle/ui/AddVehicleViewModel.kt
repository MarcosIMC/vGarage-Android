package com.mimc_software.vgarageandroid.addVehicle.ui

import android.net.Uri
import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mimc_software.vgarageandroid.R
import com.mimc_software.vgarageandroid.addVehicle.data.VehicleEntity
import com.mimc_software.vgarageandroid.addVehicle.domain.AddVehicleResult
import com.mimc_software.vgarageandroid.addVehicle.domain.AddVehicleUseCase
import com.mimc_software.vgarageandroid.addVehicle.domain.UpdateVehicleUseCase
import com.mimc_software.vgarageandroid.addVehicle.ui.model.VehicleModel
import com.mimc_software.vgarageandroid.vehicleDetails.domain.GetVehicleResult
import com.mimc_software.vgarageandroid.vehicleDetails.domain.GetVehicleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

sealed class AddVehicleUiState {
    object Loading : AddVehicleUiState()
    data class Unavailable(@StringRes val messageRes: Int) : AddVehicleUiState()
    data class Ready(@StringRes val saveErrorRes: Int? = null) : AddVehicleUiState()
    object Saving : AddVehicleUiState()
    data class Saved(@StringRes val messageRes: Int) : AddVehicleUiState()
}

data class AddVehicleDataUiState(
    val vehicleName: String = "",
    val vehicleBrand: String = "",
    val vehicleYear: LocalDate? = null,
    val vehicleRevision: LocalDate? = null,
    val vehicleImage: String? = null,
    val vehicleOthers: String = "",
)

sealed class AddVehicleUiCameraEvent {
    object OpenCamera: AddVehicleUiCameraEvent()
}

@HiltViewModel
class AddVehicleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val addVehicleUseCase: AddVehicleUseCase,
    private val getVehicleUseCase: GetVehicleUseCase,
    private val updateVehicleUseCase: UpdateVehicleUseCase
) : ViewModel() {
    private val garageId = checkNotNull(savedStateHandle.get<String>("garageId"))
    private val vehicleId = savedStateHandle.get<String>("vehicleId")
    val isEditing = vehicleId != null
    private var originalVehicle: VehicleEntity? = null

    private val _formStatus = MutableStateFlow<AddVehicleUiState>(
        if (isEditing) AddVehicleUiState.Loading else AddVehicleUiState.Ready()
    )
    val formStatus: StateFlow<AddVehicleUiState> = _formStatus
    private val _uiState = MutableStateFlow(AddVehicleDataUiState())
    val uiState: StateFlow<AddVehicleDataUiState> = _uiState

    private val _uiCameraEvent = MutableSharedFlow<AddVehicleUiCameraEvent>()
    val uiCameraEvent = _uiCameraEvent.asSharedFlow()

    init {
        if (vehicleId != null) {
            viewModelScope.launch {
                when (val result = getVehicleUseCase(vehicleId)) {
                    is GetVehicleResult.Success -> {
                        val vehicle = result.vehicle
                        if (vehicle.garageId == garageId) {
                            originalVehicle = vehicle
                            _uiState.value = AddVehicleDataUiState(
                                vehicleName = vehicle.brand,
                                vehicleBrand = vehicle.model.orEmpty(),
                                vehicleYear = vehicle.year,
                                vehicleRevision = vehicle.revision,
                                vehicleImage = vehicle.image?.takeIf { it.isNotBlank() },
                                vehicleOthers = vehicle.others.orEmpty()
                            )
                            _formStatus.value = AddVehicleUiState.Ready()
                        } else {
                            _formStatus.value = AddVehicleUiState.Unavailable(
                                R.string.vehicle_wrong_garage
                            )
                        }
                    }
                    GetVehicleResult.Empty -> {
                        _formStatus.value = AddVehicleUiState.Unavailable(R.string.vehicle_missing)
                    }
                    is GetVehicleResult.Error -> {
                        _formStatus.value = AddVehicleUiState.Unavailable(
                            R.string.vehicle_load_error
                        )
                    }
                }
            }
        }
    }

    val vehicleNameHasError: Boolean
        get() = _uiState.value.vehicleName.isEmpty() || "[0-9]".toRegex()
            .containsMatchIn(_uiState.value.vehicleName)

    val vehicleModelHasError: Boolean
        get() = _uiState.value.vehicleBrand.isEmpty()

    val vehicleYearHasError: Boolean
        get() = _uiState.value.vehicleYear == null

    val vehicleRevisionHasError: Boolean
        get() = _uiState.value.vehicleRevision == null

    fun _onVehicleNameChange(newValue: String) {
        _uiState.value = _uiState.value.copy(vehicleName = newValue)
    }

    fun _onVehicleBrandChange(newValue: String) {
        _uiState.value = _uiState.value.copy(vehicleBrand = newValue)
    }

    fun _onVehicleYearChange(newValue: LocalDate?) {
        _uiState.value = _uiState.value.copy(vehicleYear = newValue)
    }

    fun _onVehicleRevisionChange(newValue: LocalDate?) {
        _uiState.value = _uiState.value.copy(vehicleRevision = newValue)
    }

    fun _onVehicleImageChange(newValue: String?) {
        _uiState.value = _uiState.value.copy(vehicleImage = newValue)
    }

    fun _onVehicleOthersChange(newValue: String) {
        _uiState.value = _uiState.value.copy(vehicleOthers = newValue)
    }

    fun validateForm(): Boolean {
        return !vehicleNameHasError && !vehicleModelHasError
    }

    fun onCameraOpen() {
        viewModelScope.launch {
            _uiCameraEvent.emit(AddVehicleUiCameraEvent.OpenCamera)
        }
    }

    fun onPhotoCaptured(uri: Uri) {
        _onVehicleImageChange(uri.toString())
    }

    fun onSave() {
        if (_formStatus.value !is AddVehicleUiState.Ready || !validateForm()) return

        val form = _uiState.value
        val original = originalVehicle
        _formStatus.value = AddVehicleUiState.Saving
        viewModelScope.launch {
            try {
                _formStatus.value = if (original == null) {
                    addVehicle(form)
                } else {
                    val updated = original.copy(
                        brand = form.vehicleName,
                        model = form.vehicleBrand,
                        year = form.vehicleYear,
                        revision = form.vehicleRevision,
                        image = form.vehicleImage,
                        others = form.vehicleOthers
                    )
                    if (updateVehicleUseCase(updated)) {
                        AddVehicleUiState.Saved(R.string.vehicle_updated)
                    } else {
                        AddVehicleUiState.Unavailable(R.string.vehicle_missing)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("AddVehicleViewModel", "Error saving vehicle", e)
                _formStatus.value = AddVehicleUiState.Ready(R.string.vehicle_save_error)
            }
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    private suspend fun addVehicle(form: AddVehicleDataUiState): AddVehicleUiState {
        val vehicle = VehicleModel(
            uid = Uuid.random().toString(),
            brand = form.vehicleName,
            model = form.vehicleBrand,
            year = form.vehicleYear,
            revision = form.vehicleRevision,
            image = form.vehicleImage.orEmpty(),
            others = form.vehicleOthers,
            displayName = "${form.vehicleName} ${form.vehicleBrand}",
            garageId = garageId
        )
        return when (val result = addVehicleUseCase(vehicle)) {
            is AddVehicleResult.Success -> {
                AddVehicleUiState.Saved(R.string.vehicle_added)
            }
            AddVehicleResult.Duplicate -> AddVehicleUiState.Ready(R.string.vehicle_already_exists)
            is AddVehicleResult.Error -> throw result.exception
        }
    }
}
