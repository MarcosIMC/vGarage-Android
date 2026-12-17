package com.mimc_software.vgarageandroid.main.ui

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mimc_software.vgarageandroid.R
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
    data class Error(@StringRes val messageRes: Int) : GetVehiclesUiState()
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

    val feedbackMessageRes: StateFlow<Int?> = savedStateHandle.getStateFlow(
        "feedbackMessageRes",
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
                    GetVehiclesUiState.Error(R.string.vehicles_load_error)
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
                    if (deleted) R.string.vehicle_deleted
                    else R.string.vehicle_no_longer_in_garage
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MainScreenViewModel", "Error deleting vehicle", e)
                showFeedbackMessage(R.string.vehicle_delete_error)
            } finally {
                _deletingVehicleId.value = null
            }
        }
    }

    fun clearFeedbackMessage() {
        savedStateHandle["feedbackMessageRes"] = null
    }

    fun showFeedbackMessage(@StringRes messageRes: Int) {
        savedStateHandle["feedbackMessageRes"] = messageRes
    }
}
