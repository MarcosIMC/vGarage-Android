package com.mimc_software.vgarageandroid.addGarage.ui

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mimc_software.vgarageandroid.R
import com.mimc_software.vgarageandroid.addGarage.domain.AddGarageResult
import com.mimc_software.vgarageandroid.addGarage.domain.AddGarageUseCase
import com.mimc_software.vgarageandroid.addGarage.ui.model.GarageModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

sealed class AddGarageUiState {
    object Idle: AddGarageUiState()
    object Loading: AddGarageUiState()
    data class NavigateToMain(val garage: GarageModel): AddGarageUiState()
    data class Error(@StringRes val messageRes: Int): AddGarageUiState()
}
@HiltViewModel
class AddGarageScreenViewModel @Inject constructor(
    private val addGarageUseCase: AddGarageUseCase
): ViewModel() {

    private val _uiState = MutableStateFlow<AddGarageUiState>(AddGarageUiState.Idle)
    val uiState: StateFlow<AddGarageUiState> = _uiState
    @OptIn(ExperimentalUuidApi::class)
    fun onGarageCreated(garageName: String) {
        viewModelScope.launch {
            _uiState.value = AddGarageUiState.Loading

            val garage = GarageModel(
                uid = Uuid.random().toString(),
                name = garageName,
                active = true
            )
            when (val result = addGarageUseCase(garage)) {
                is AddGarageResult.Success -> {
                    _uiState.value = AddGarageUiState.NavigateToMain(garage)
                }
                is AddGarageResult.Duplicate -> {
                    _uiState.value = AddGarageUiState.Error(R.string.garage_already_exists)
                }
                is AddGarageResult.Error -> {
                    Log.e("AddGarageScreenViewModel", "Error creating garage", result.exception)
                    _uiState.value = AddGarageUiState.Error(R.string.garage_create_error)
                }
            }

        }
    }
}
