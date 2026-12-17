package com.mimc_software.vgarageandroid.ui.theme.customComponents

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.getSelectedDate
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import com.mimc_software.vgarageandroid.R
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val dateFormatter = DateTimeFormatter.ofPattern("MM/dd/uuuu")

@Composable
fun DatePickerFieldToModal(
    modifier: Modifier = Modifier.Companion,
    value: LocalDate?,
    onValueChange: (LocalDate?) -> Unit,
    label: String,
    hasError: Boolean?,
    editable: Boolean = true,
) {
    var showModal by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value?.format(dateFormatter).orEmpty(),
        onValueChange = {},
        label = { Text(label) },
        placeholder = { Text(stringResource(R.string.date_input_placeholder)) },
        trailingIcon = if (editable) {
            { Icon(Icons.Default.DateRange, contentDescription = stringResource(R.string.date_picker_description)) }
        } else null,
        modifier = if (editable) {
            modifier.pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(pass = PointerEventPass.Initial)
                    val upEvent = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                    if (upEvent != null) {
                        showModal = true
                    }
                }
            }
        } else {
            modifier
        },
        readOnly = true,
        colors = CustomOutlinedTextField.outlinedTextFieldColorsForm(),
        isError = hasError ?: false,
        supportingText = {
            if (hasError == true) {
                Text(stringResource(R.string.date_input_invalid), color = Color.Red)
            }

        }
    )

    if (editable && showModal) {
        DatePickerModal(
            initialDate = value,
            onDateSelected = { onValueChange(it) },
            onDismiss = { showModal = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerModal(
    initialDate: LocalDate?,
    onDateSelected: (LocalDate?) -> Unit,
    onDismiss: () -> Unit
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                onDateSelected(datePickerState.getSelectedDate())
                onDismiss()
            }) {
                Text(stringResource(R.string.date_picker_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.date_picker_cancel))
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}
