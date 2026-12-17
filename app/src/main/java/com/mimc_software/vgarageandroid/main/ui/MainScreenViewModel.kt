package com.mimc_software.vgarageandroid.main.ui

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mimc_software.vgarageandroid.addVehicle.data.toUiModel
import com.mimc_software.vgarageandroid.addVehicle.ui.model.VehicleModel
import com.mimc_software.vgarageandroid.main.domain.DeleteVehicleUseCase
import com.mimc_software.vgarageandroid.main.domain.GetVehiclesByGarageUseCase
import com.mimc_software.vgarageandroid.main.domain.GetVehiclesResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class GetVehiclesUiState {
    object Idle : GetVehiclesUiState()
    object Loading : GetVehiclesUiState()
    data class Loaded(val vehicles: List<VehicleModel>) : GetVehiclesUiState()
    object Empty : GetVehiclesUiState()
    data class Error(val message: String) : GetVehiclesUiState()
}

@HiltViewModel
class MainScreenViewModel @Inject constructor(
    private val getVehiclesByGarageUseCase: GetVehiclesByGarageUseCase,
    private val deleteVehicleUseCase: DeleteVehicleUseCase,
    private val savedStateHandle: SavedStateHandle
): ViewModel() {
    private val _uiState = MutableStateFlow<GetVehiclesUiState>(GetVehiclesUiState.Idle)
    val uiState: StateFlow<GetVehiclesUiState> = _uiState
    private var loadVehiclesJob: Job? = null

    private val _deletingVehicleId = MutableStateFlow<String?>(null)
    val deletingVehicleId: StateFlow<String?> = _deletingVehicleId

    val feedbackMessage: StateFlow<String?> = savedStateHandle.getStateFlow(
        "feedbackMessage",
        null
    )

    fun onGetVehicles(garageId: String) {
        loadVehicles(garageId, showLoading = true)
    }

    private fun loadVehicles(garageId: String, showLoading: Boolean): Job {
        loadVehiclesJob?.cancel()
        val job = viewModelScope.launch {
            if (showLoading) _uiState.value = GetVehiclesUiState.Loading

            val result = getVehiclesByGarageUseCase(garageId)
            ensureActive()
            _uiState.value = when (result) {
                is GetVehiclesResult.Success -> if (result.vehicles.isNullOrEmpty()) {
                    GetVehiclesUiState.Empty
                } else {
                    GetVehiclesUiState.Loaded(result.vehicles.map { it.toUiModel() })
                }
                is GetVehiclesResult.Error -> {
                    GetVehiclesUiState.Error("No se pudieron obtener los vehículos.")
                }
            }
        }
        loadVehiclesJob = job
        return job
    }

    fun onDeleteVehicle(garageId: String, vehicleId: String) {
        if (!_deletingVehicleId.compareAndSet(null, vehicleId)) return

        viewModelScope.launch {
            try {
                val deleted = deleteVehicleUseCase(garageId, vehicleId)
                loadVehicles(garageId, showLoading = false).join()
                showFeedbackMessage(
                    if (deleted) "El vehículo se eliminó correctamente."
                    else "El vehículo ya no está en este garaje."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MainScreenViewModel", "Error deleting vehicle", e)
                showFeedbackMessage("No se pudo eliminar el vehículo.")
            } finally {
                _deletingVehicleId.value = null
            }
        }
    }

    fun clearFeedbackMessage() {
        savedStateHandle["feedbackMessage"] = null
    }

    fun showFeedbackMessage(message: String) {
        savedStateHandle["feedbackMessage"] = message
    }
}
