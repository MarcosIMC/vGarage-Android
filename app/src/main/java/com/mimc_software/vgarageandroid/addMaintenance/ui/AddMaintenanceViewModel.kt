package com.mimc_software.vgarageandroid.addMaintenance.ui

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mimc_software.vgarageandroid.R
import com.mimc_software.vgarageandroid.addMaintenance.domain.AddMaintenanceResult
import com.mimc_software.vgarageandroid.addMaintenance.domain.AddMaintenanceUseCase
import com.mimc_software.vgarageandroid.addMaintenance.domain.UpdateMaintenanceUseCase
import com.mimc_software.vgarageandroid.components.MaintenanceType
import com.mimc_software.vgarageandroid.vehicleDetails.domain.GetMaintenanceResult
import com.mimc_software.vgarageandroid.vehicleDetails.domain.GetMaintenanceUseCase
import com.mimc_software.vgarageandroid.vehicleDetails.ui.model.MaintenanceModel
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed interface AddMaintenanceUiState {
    data object Loading : AddMaintenanceUiState
    data class Unavailable(@StringRes val messageRes: Int) : AddMaintenanceUiState

    data class Form(
        val mode: MaintenanceMode,
        val title: String = "",
        val type: String = MaintenanceType.OTHERS.name,
        val date: LocalDate? = null,
        val price: String = "",
        val notes: String = "",
        val isSaving: Boolean = false,
        @StringRes val saveErrorRes: Int? = null,
    ) : AddMaintenanceUiState {
        val canEdit: Boolean get() = mode != MaintenanceMode.VIEW && !isSaving
        val titleHasError: Boolean get() = title.isBlank() || title.any { it in '0'..'9' }
        val validPrice: Double?
            get() = price.replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
        val canSave: Boolean get() = canEdit && !titleHasError && date != null && validPrice != null
    }
}

@HiltViewModel
class AddMaintenanceViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val addMaintenanceUseCase: AddMaintenanceUseCase,
    private val getMaintenanceUseCase: GetMaintenanceUseCase,
    private val updateMaintenanceUseCase: UpdateMaintenanceUseCase,
) : ViewModel() {
    private val vehicleId = savedStateHandle.get<String>("vehicleId").orEmpty()
    private val maintenanceId = savedStateHandle.get<String>("maintenanceId")
    private val modeArg = savedStateHandle.get<String>("mode")
    val mode = MaintenanceMode.entries.firstOrNull { it.name == modeArg }

    private val _uiState = MutableStateFlow<AddMaintenanceUiState>(AddMaintenanceUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private val _saved = Channel<Unit>(Channel.BUFFERED)
    val saved = _saved.receiveAsFlow()

    init {
        when {
            vehicleId.isBlank() || mode == null -> invalidArguments()
            mode == MaintenanceMode.CREATE -> {
                if (maintenanceId == null) {
                    _uiState.value = AddMaintenanceUiState.Form(mode)
                } else {
                    invalidArguments()
                }
            }
            maintenanceId.isNullOrBlank() -> invalidArguments()
            else -> loadMaintenance(maintenanceId, mode)
        }
    }

    private fun invalidArguments() {
        _uiState.value = AddMaintenanceUiState.Unavailable(R.string.maintenance_open_error)
    }

    private fun loadMaintenance(id: String, mode: MaintenanceMode) {
        viewModelScope.launch {
            _uiState.value = when (val result = getMaintenanceUseCase(id)) {
                is GetMaintenanceResult.Success -> {
                    val maintenance = result.maintenance
                    if (maintenance == null || maintenance.vehicleId != vehicleId) {
                        AddMaintenanceUiState.Unavailable(R.string.maintenance_not_found_for_vehicle)
                    } else {
                        AddMaintenanceUiState.Form(
                            mode = mode,
                            title = maintenance.title,
                            type = maintenance.kindMaintenance,
                            date = maintenance.date,
                            price = maintenance.price.toString(),
                            notes = maintenance.description,
                        )
                    }
                }
                is GetMaintenanceResult.Error ->
                    AddMaintenanceUiState.Unavailable(R.string.maintenance_load_error)
            }
        }
    }

    fun onMaintenanceTitleChange(value: String) = changeForm { copy(title = value) }

    fun onMaintenanceTypeChange(value: MaintenanceType) = changeForm { copy(type = value.name) }

    fun onMaintenanceDateChange(value: LocalDate?) = changeForm { copy(date = value) }

    fun onMaintenancePriceChange(value: String) = changeForm { copy(price = value) }

    fun onMaintenanceNotesChange(value: String) = changeForm { copy(notes = value) }

    private fun changeForm(update: AddMaintenanceUiState.Form.() -> AddMaintenanceUiState.Form) {
        val form = _uiState.value as? AddMaintenanceUiState.Form ?: return
        if (form.canEdit) _uiState.value = form.update().copy(saveErrorRes = null)
    }

    @OptIn(ExperimentalUuidApi::class)
    fun onSave() {
        val form = _uiState.value as? AddMaintenanceUiState.Form ?: return
        if (!form.canSave) return

        val uid = when (form.mode) {
            MaintenanceMode.CREATE -> Uuid.random().toString()
            MaintenanceMode.EDIT -> maintenanceId ?: return
            MaintenanceMode.VIEW -> return
        }

        val maintenance = MaintenanceModel(
            uid = uid,
            title = form.title,
            date = form.date ?: return,
            price = form.validPrice ?: return,
            description = form.notes,
            kindMaintenance = form.type,
            vehicleId = vehicleId,
        )

        _uiState.value = form.copy(isSaving = true, saveErrorRes = null)
        viewModelScope.launch {
            val error = when (form.mode) {
                MaintenanceMode.CREATE -> when (addMaintenanceUseCase(maintenance)) {
                    is AddMaintenanceResult.Success -> null
                    AddMaintenanceResult.Duplicate -> R.string.maintenance_already_exists
                    is AddMaintenanceResult.Error -> R.string.maintenance_save_error
                }
                MaintenanceMode.EDIT -> updateMaintenance(maintenance)
                MaintenanceMode.VIEW -> return@launch
            }

            if (error == null) {
                _saved.send(Unit)
            } else {
                _uiState.value = form.copy(saveErrorRes = error)
            }
        }
    }

    @StringRes
    private suspend fun updateMaintenance(maintenance: MaintenanceModel): Int? {
        return try {
            if (updateMaintenanceUseCase(maintenance)) null else R.string.maintenance_missing
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            R.string.maintenance_save_error
        }
    }
}
