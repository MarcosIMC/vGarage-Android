package com.mimc_software.vgarageandroid.addMaintenance.ui

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import com.mimc_software.vgarageandroid.R
import com.mimc_software.vgarageandroid.components.MaintenanceType
import com.mimc_software.vgarageandroid.components.maintenanceOptions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropDownMaintenanceMenu(
    selectedMaintenance: String,
    onMaintenanceSelected: (MaintenanceType) -> Unit,
    modifier: Modifier,
    editable: Boolean,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedOption = remember(selectedMaintenance) {
        maintenanceOptions.find { it.maintenanceType.name == selectedMaintenance }
    }
    ExposedDropdownMenuBox(
        expanded = editable && expanded,
        onExpandedChange = { if (editable) expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedOption?.let { stringResource(it.labelRes) } ?: selectedMaintenance,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.menuAnchor(
                type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                enabled = editable
            ),
            label = { Text(stringResource(R.string.maintenance_type_label)) },
            trailingIcon = {
                DropdownMenu(
                    expanded = editable && expanded,
                    onDismissRequest = { expanded = false },
                ) {
                    maintenanceOptions.forEach { option ->
                        val label = stringResource(option.labelRes)
                        DropdownMenuItem(
                            text = { Text(label) },
                            leadingIcon = {
                                Icon(
                                    imageVector = ImageVector.vectorResource(option.icon),
                                    contentDescription = label
                                )
                            },
                            onClick = {
                                onMaintenanceSelected(option.maintenanceType)
                                expanded = false
                            }
                        )
                    }
                }
            },
            leadingIcon = {
                selectedOption?.let {
                    Icon(
                        imageVector = ImageVector.vectorResource(it.icon),
                        contentDescription = stringResource(it.labelRes)
                    )
                }
            },
        )
    }
}
