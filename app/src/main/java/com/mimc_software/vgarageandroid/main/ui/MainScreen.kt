package com.mimc_software.vgarageandroid.main.ui

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.mimc_software.vgarageandroid.Navigation
import com.mimc_software.vgarageandroid.R
import com.mimc_software.vgarageandroid.addGarage.ui.model.GarageModel
import com.mimc_software.vgarageandroid.addVehicle.ui.model.VehicleModel
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
    modifier: Modifier,
    navigationController: NavHostController,
    mainScreenViewModel: MainScreenViewModel,
    activeGarage: GarageModel
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarScope = rememberCoroutineScope()

    var pendingDeleteVehicleId by rememberSaveable(activeGarage.uid) { mutableStateOf<String?>(null) }

    val uiState by mainScreenViewModel.uiState.collectAsState()
    val deletingVehicleId by mainScreenViewModel.deletingVehicleId.collectAsState()
    val backStackEntry by navigationController.currentBackStackEntryAsState()

    LaunchedEffect(activeGarage.uid, backStackEntry) {
        if (backStackEntry?.destination?.route == Navigation.Main.route) {
            mainScreenViewModel.onGetVehicles(activeGarage.uid)
        }
    }

    val feedbackMessageRes by mainScreenViewModel.feedbackMessageRes.collectAsState()
    val context = LocalContext.current
    LaunchedEffect(feedbackMessageRes) {
        feedbackMessageRes?.let {
            mainScreenViewModel.clearFeedbackMessage()
            snackbarScope.launch {
                snackbarHostState.showSnackbar(context.getString(it), duration = SnackbarDuration.Short)
            }
        }
    }

    pendingDeleteVehicleId?.let { vehicleId ->
        val vehicle = (uiState as? GetVehiclesUiState.Loaded)?.vehicles?.find { it.uid == vehicleId }
        AlertDialog(
            onDismissRequest = { pendingDeleteVehicleId = null },
            title = {
                Text(
                    if (vehicle == null) stringResource(R.string.confirm_delete_vehicle_title)
                    else stringResource(R.string.confirm_delete_named_vehicle_title, vehicle.displayName)
                )
            },
            text = { Text(stringResource(R.string.confirm_delete_vehicle_message)) },
            confirmButton = {
                TextButton(
                    enabled = deletingVehicleId == null,
                    onClick = {
                        mainScreenViewModel.onDeleteVehicle(activeGarage.uid, vehicleId)
                        pendingDeleteVehicleId = null
                    }
                ) {
                    Text(stringResource(R.string.deleteAction), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteVehicleId = null }) {
                    Text(stringResource(R.string.cancel_delete_vehicle))
                }
            }
        )
    }

    val onDeleteRequested: ((String) -> Unit)? = if (deletingVehicleId == null) {
        { pendingDeleteVehicleId = it }
    } else {
        null
    }

    Scaffold(
        topBar = { AppBar(activeGarage) },
        floatingActionButton = { FabAdd(navigationController, activeGarage.uid) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Body(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            uiState = uiState,
            navigationController = navigationController,
            activeGarage = activeGarage,
            onDeleteRequested = onDeleteRequested
        )
    }
}
@Composable
fun FabAdd(navigationController: NavHostController, garageId: String?) {
    FloatingActionButton(
        onClick = {
            garageId?.let {
                navigationController.navigate(Navigation.AddVehicle.createRoute(it))
            }
        },
        containerColor = colorResource(R.color.appColor),
        contentColor = colorResource(R.color.textWhite)
    ) {
        Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.vehicle_add_action))
    }
}

@Composable
private fun Body(
    modifier: Modifier,
    uiState: GetVehiclesUiState,
    navigationController: NavHostController,
    activeGarage: GarageModel,
    onDeleteRequested: ((String) -> Unit)?
) {
    when(uiState) {
        is GetVehiclesUiState.Idle -> {

        }
        is GetVehiclesUiState.Loading -> {
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = modifier
            ) {
                CircularProgressIndicator()
            }
        }
        is GetVehiclesUiState.Empty -> {
            Log.d("MainScreen","Dentro del error empty")
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = modifier
            ) {
                Text(stringResource(R.string.vehicles_empty))
            }
        }
        is GetVehiclesUiState.Loaded -> {
            Log.d("MainScreen","Dentro del loaded")
            LazyColumn(
                modifier = modifier,
                contentPadding = PaddingValues(
                    horizontal = 16.dp,
                    vertical = 8.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.vehicles, key = { it.uid }) { vehicle ->
                    VehicleItem(
                        vehicle = vehicle,
                        onClick = {
                            navigationController.navigate(
                                Navigation.VehicleDetails.createRoute(
                                    vehicle.uid
                                )
                            )
                        },
                        onEdit = {
                            navigationController.navigate(
                                Navigation.AddVehicle.createRoute(
                                    activeGarage.uid,
                                    vehicle.uid
                                )
                            )
                        },
                        onDelete = onDeleteRequested?.let { requestDelete -> { requestDelete(vehicle.uid) } }
                    )
                }
            }
        }
        is GetVehiclesUiState.Error -> {
            Box(modifier.padding(16.dp), contentAlignment = Alignment.Center) {
                Text(stringResource(uiState.messageRes))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBar(activeGarage: GarageModel) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colorResource(R.color.appColor),
            titleContentColor = colorResource(R.color.textWhite)
        ),
        title = {
            Text(activeGarage.name)
        },
        actions = {
            IconButton(
                onClick = {}
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = stringResource(R.string.settings_options_description),
                    tint = colorResource(R.color.textWhite),
                    modifier = Modifier.testTag("btn_settings")
                )
            }
        }
    )
}

@Composable
fun VehicleItem(vehicle: VehicleModel, onClick: () -> Unit, onEdit: () -> Unit, onDelete: (() -> Unit)?) {
    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 80.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable { onClick() },

        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme
                .surfaceContainer
        ),
        headlineContent = {
            Text(
                text = vehicle.displayName
            )
        },
        leadingContent = {
            if (vehicle.image.isNotBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(vehicle.image)
                        .crossfade(true)
                        .build(),
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop,
                    contentDescription = stringResource(R.string.vehicle_image_description),
                )
            } else {
                Spacer(modifier = Modifier.size(60.dp))
            }
        },
        trailingContent = {
            ItemActionsMenu(
                onEdit = onEdit,
                onDelete = onDelete
            )
        }
    )
}

@Composable
fun ItemActionsMenu(onEdit: () -> Unit, onDelete: (() -> Unit)?) {
    var expended by remember { mutableStateOf(false) }
    
    Box {
        IconButton(onClick = { expended = true }) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = stringResource(R.string.moreActionsDescription)
            )
        }

        DropdownMenu (
            expanded = expended,
            onDismissRequest = {
                expended = false
            }
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.editAction)) },
                leadingIcon = {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = stringResource(R.string.editAction)
                    )
                },
                onClick = {
                    expended = false
                    onEdit()
                }
            )

            DropdownMenuItem(
                enabled = onDelete != null,
                text = { Text(stringResource(R.string.deleteAction)) },
                leadingIcon = {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = stringResource(R.string.deleteAction)
                    )
                },
                onClick = {
                    expended = false
                    onDelete?.invoke()
                }
            )
        }
    }
}
