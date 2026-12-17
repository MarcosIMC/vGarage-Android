package com.mimc_software.vgarageandroid.addMaintenance.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mimc_software.vgarageandroid.R
import com.mimc_software.vgarageandroid.ui.theme.customComponents.CustomOutlinedTextField
import com.mimc_software.vgarageandroid.ui.theme.customComponents.DatePickerFieldToModal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMaintenanceScreen(
    modifier: Modifier = Modifier,
    addMaintenanceViewModel: AddMaintenanceViewModel,
    onBack: () -> Unit,
) {
    val state by addMaintenanceViewModel.uiState.collectAsState()
    val isSaving = (state as? AddMaintenanceUiState.Form)?.isSaving == true

    BackHandler(enabled = isSaving) {}
    LaunchedEffect(addMaintenanceViewModel) {
        addMaintenanceViewModel.saved.collect { onBack() }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = colorResource(R.color.appColor),
                titleContentColor = colorResource(R.color.white),
                navigationIconContentColor = colorResource(R.color.textWhite),
            ),
            title = {
                Text(
                    when (addMaintenanceViewModel.mode) {
                        MaintenanceMode.CREATE -> "Nuevo mantenimiento"
                        MaintenanceMode.EDIT -> "Editar mantenimiento"
                        MaintenanceMode.VIEW, null -> "Mantenimiento"
                    }
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack, enabled = !isSaving) {
                    Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Volver")
                }
            },
        )

        Box(
            Modifier.fillMaxSize().windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
            )
        ) {
            when (val currentState = state) {
                AddMaintenanceUiState.Loading -> {
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }
                is AddMaintenanceUiState.Unavailable -> {
                    Text(
                        text = currentState.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(24.dp),
                    )
                }
                is AddMaintenanceUiState.Form -> {
                    AddMaintenanceForm(state = currentState, viewModel = addMaintenanceViewModel)
                }
            }
        }
    }
}

@Composable
private fun AddMaintenanceForm(
    state: AddMaintenanceUiState.Form,
    viewModel: AddMaintenanceViewModel,
) {
    var titleTouched by remember { mutableStateOf(false) }
    var dateTouched by remember { mutableStateOf(false) }
    var priceTouched by remember { mutableStateOf(false) }
    val showTitleError = state.canEdit && titleTouched && state.titleHasError
    val showPriceError = state.canEdit && priceTouched && state.validPrice == null
    val fieldColors = CustomOutlinedTextField.outlinedTextFieldColorsForm()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = state.title,
            onValueChange = viewModel::onMaintenanceTitleChange,
            label = { Text("Título del mantenimiento") },
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { if (state.canEdit && it.isFocused) titleTouched = true },
            singleLine = true,
            readOnly = !state.canEdit,
            colors = fieldColors,
            isError = showTitleError,
            supportingText = if (showTitleError) {
                { Text("Introduce un título sin números.") }
            } else null,
        )

        HorizontalDivider(color = colorResource(R.color.appColor))
        Text("Datos del mantenimiento", color = colorResource(R.color.appColor))
        DropDownMaintenanceMenu(
            selectedMaintenance = state.type,
            onMaintenanceSelected = viewModel::onMaintenanceTypeChange,
            modifier = Modifier.fillMaxWidth(),
            editable = state.canEdit,
        )
        DatePickerFieldToModal(
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { if (state.canEdit && it.isFocused) dateTouched = true },
            value = state.date,
            onValueChange = viewModel::onMaintenanceDateChange,
            label = "Fecha",
            hasError = state.canEdit && dateTouched && state.date == null,
            editable = state.canEdit,
        )
        OutlinedTextField(
            value = state.price,
            onValueChange = viewModel::onMaintenancePriceChange,
            label = { Text("Precio") },
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { if (state.canEdit && it.isFocused) priceTouched = true },
            readOnly = !state.canEdit,
            singleLine = true,
            colors = fieldColors,
            trailingIcon = {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.euro_24),
                    contentDescription = "Euros",
                    tint = colorResource(R.color.appColor),
                )
            },
            isError = showPriceError,
            supportingText = if (showPriceError) {
                { Text("El valor del precio debe ser válido.") }
            } else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        )
        OutlinedTextField(
            value = state.notes,
            onValueChange = viewModel::onMaintenanceNotesChange,
            label = { Text("Notas") },
            modifier = Modifier.fillMaxWidth().heightIn(min = 112.dp),
            readOnly = !state.canEdit,
            colors = fieldColors,
        )

        state.saveError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (state.mode != MaintenanceMode.VIEW) {
            FilledTonalButton(
                onClick = viewModel::onSave,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.canSave,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = colorResource(R.color.appColor),
                    contentColor = colorResource(R.color.white),
                ),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.save_24px),
                        contentDescription = null,
                    )
                    Text(
                        when {
                            state.isSaving -> "Guardando…"
                            state.mode == MaintenanceMode.EDIT -> "Guardar cambios"
                            else -> "Añadir mantenimiento"
                        }
                    )
                }
            }
        }
    }
}
