package com.mimc_software.vgarageandroid.vehicleDetails.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.mimc_software.vgarageandroid.Navigation
import com.mimc_software.vgarageandroid.R
import com.mimc_software.vgarageandroid.addParking.ui.GoogleMapEmbedder
import com.mimc_software.vgarageandroid.addVehicle.ui.model.VehicleModel
import com.mimc_software.vgarageandroid.components.getIcon
import com.mimc_software.vgarageandroid.main.ui.ItemActionsMenu
import com.mimc_software.vgarageandroid.vehicleDetails.ui.model.MaintenanceModel
import com.mimc_software.vgarageandroid.addMaintenance.ui.MaintenanceMode

private val locationPermissions = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun VehicleDetailsScreen(
    navigationController: NavHostController,
    vehicleDetailsScreenViewModel: VehicleDetailsScreenViewModel,
    vehicleId: String
) {
    val uiState by vehicleDetailsScreenViewModel.uiState.collectAsState()
    val uiStateMaintenance by vehicleDetailsScreenViewModel.uiStateMaintenance.collectAsState()
    val uiStateParking by vehicleDetailsScreenViewModel.uiStateParkingFlow.collectAsState()
    val saveLocationState by vehicleDetailsScreenViewModel.saveLocationState.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val cameraPositionState = rememberCameraPositionState()
    var hasCenteredParkingMap by rememberSaveable(vehicleId) { mutableStateOf(false) }
    var awaitingSavePermission by rememberSaveable(vehicleId) { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        val isGranted = vehicleDetailsScreenViewModel.checkLocationPermission()
        if (awaitingSavePermission) {
            awaitingSavePermission = false
            if (isGranted) {
                vehicleDetailsScreenViewModel.onSaveLocation(vehicleId)
            } else {
                vehicleDetailsScreenViewModel.onSaveLocationPermissionDenied()
            }
        }
    }

    LaunchedEffect(saveLocationState.message) {
        saveLocationState.message?.let { message ->
            val permissionDenied = message == R.string.parking_location_permission_denied
            val actionLabel = if (permissionDenied) {
                context.getString(R.string.parking_location_open_settings)
            } else {
                null
            }
            val result = snackbarHostState.showSnackbar(
                message = context.getString(message),
                actionLabel = actionLabel,
                duration = if (permissionDenied) SnackbarDuration.Long else SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                val intent = Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null)
                )
                try {
                    context.startActivity(intent)
                } catch (_: ActivityNotFoundException) {
                    snackbarHostState.showSnackbar(context.getString(R.string.parking_location_settings_unavailable))
                }
            }
            vehicleDetailsScreenViewModel.onLocationMessageShown()
        }
    }

    LaunchedEffect(vehicleId, selectedTab) {
        if (selectedTab == 1 && !awaitingSavePermission &&
            !vehicleDetailsScreenViewModel.checkLocationPermission()
        ) {
            permissionLauncher.launch(locationPermissions)
        }
    }

    LaunchedEffect(vehicleId) {
        vehicleDetailsScreenViewModel.onGetVehicleDetails(vehicleId)
        vehicleDetailsScreenViewModel.onGetParking(vehicleId)
    }

    val parkingState = uiStateParking as? VehicleParkingUiState.Loaded
    if (selectedTab == 1 && parkingState?.parkingData?.vehicleId == vehicleId &&
        parkingState.hasLocationPermission && !hasCenteredParkingMap
    ) {
        ObserveInitialParkingLocation { location ->
            if (!hasCenteredParkingMap) {
                cameraPositionState.position = CameraPosition.fromLatLngZoom(location, 17f)
                hasCenteredParkingMap = true
            }
        }
    }

    DisposableEffect(lifecycleOwner, vehicleId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                vehicleDetailsScreenViewModel.onGetVehicleMaintenances(vehicleId)
                vehicleDetailsScreenViewModel.checkLocationPermission()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            AppBar(
                vehicleName = when(uiState) {
                    is VehicleDetailsUiState.Loaded -> (uiState as VehicleDetailsUiState.Loaded).vehicleDetails.displayName
                    else -> ""
                },
                navigationController
            )
        },
        floatingActionButton = {
            FabAdd(
                navigationController = navigationController,
                vehicleId = vehicleId,
                selectedTab = selectedTab,
                isSavingLocation = saveLocationState.isSaving || awaitingSavePermission,
                onSaveLocation = {
                    if (vehicleDetailsScreenViewModel.checkLocationPermission()) {
                        vehicleDetailsScreenViewModel.onSaveLocation(vehicleId)
                    } else if (!awaitingSavePermission) {
                        awaitingSavePermission = true
                        permissionLauncher.launch(locationPermissions)
                    }
                }
            )
        }
    ) { paddingValues ->
        Body(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            uiState = uiState,
            uiStateMaintenance = uiStateMaintenance,
            uiStateVehicleParking = uiStateParking,
            cameraPositionState = cameraPositionState,
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it },
            viewModel = vehicleDetailsScreenViewModel,
            navigationController = navigationController
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBar(vehicleName: String, navigationController: NavHostController) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colorResource(R.color.appColor),
            titleContentColor = colorResource(R.color.textWhite)
        ),
        title = {
            Text(vehicleName)
        },
        navigationIcon = {
            IconButton(
                onClick = { navigationController.navigate("main") },
                colors = IconButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = colorResource(R.color.textWhite),
                    disabledContainerColor = Color.Transparent,
                    disabledContentColor = colorResource(R.color.textWhite)
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Default.ArrowBack,
                    contentDescription = stringResource(R.string.back_to_garage_description)
                )
            }
        }
    )
}

@Composable
fun FabAdd(
    navigationController: NavHostController,
    vehicleId: String,
    selectedTab: Int,
    isSavingLocation: Boolean,
    onSaveLocation: () -> Unit
) {
    FloatingActionButton(
        onClick = {
            when (selectedTab) {
                0 -> navigationController.navigate(Navigation.AddMaintenance.createRoute(
                    vehicleId,
                    null,
                    maintenanceMode = MaintenanceMode.CREATE
                ))
                1 -> if (!isSavingLocation) onSaveLocation()
            }
        },
        containerColor = colorResource(R.color.appColor),
        contentColor = colorResource(R.color.textWhite)
    ) {
        if (selectedTab == 1 && isSavingLocation) {
            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
        } else {
            Icon(
                imageVector = when (selectedTab) {
                    0 -> Icons.Filled.Build
                    1 -> Icons.Filled.Place
                    else -> Icons.Filled.Add
                },
                contentDescription = when (selectedTab) {
                    0 -> stringResource(R.string.maintenance_add_action)
                    1 -> stringResource(R.string.parking_location_action)
                    else -> stringResource(R.string.action_add)
                }
            )
        }
    }
}

@Composable
fun Body(
    modifier: Modifier,
    uiState: VehicleDetailsUiState,
    uiStateMaintenance: VehicleMaintenanceUiState,
    uiStateVehicleParking: VehicleParkingUiState,
    cameraPositionState: CameraPositionState,
    viewModel: VehicleDetailsScreenViewModel,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    navigationController: NavHostController
) {
    when(uiState) {
        is VehicleDetailsUiState.Idle -> {

        }
        is VehicleDetailsUiState.Loading -> {
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = modifier
            ) {
                CircularProgressIndicator()
            }
        }
        is VehicleDetailsUiState.Loaded -> {
            NavigationTab(
                modifier = modifier,
                selectedTab = selectedTab,
                onTabSelected = onTabSelected,
                vehicle = uiState.vehicleDetails,
                uiStateMaintenance = uiStateMaintenance,
                uiStateParking = uiStateVehicleParking,
                cameraPositionState = cameraPositionState,
                viewModel = viewModel,
                navigationController = navigationController,
            )
        }
        is VehicleDetailsUiState.Empty -> { }
        is VehicleDetailsUiState.Error -> {
            Text(stringResource(uiState.messageRes))
        }
    }
}

@Composable
fun NavigationTab(
    modifier: Modifier,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    vehicle: VehicleModel,
    uiStateMaintenance: VehicleMaintenanceUiState,
    uiStateParking: VehicleParkingUiState,
    cameraPositionState: CameraPositionState,
    viewModel: VehicleDetailsScreenViewModel,
    navigationController: NavHostController
) {
    val tabs = listOf(stringResource(R.string.maintenance_title), stringResource(R.string.parking_title))
    val icons = listOf(Icons.Filled.Build, Icons.Filled.Place)

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab, contentColor = colorResource(R.color.appColor)) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { onTabSelected(index) },
                    text = { Text(title) },
                    icon = {
                        Icon(
                            imageVector = icons[index],
                            contentDescription = title
                        )
                    }
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            when (selectedTab) {
                0 -> VehicleMaintenance(
                    vehicle = vehicle,
                    uiState = uiStateMaintenance,
                    navigationController = navigationController,
                )
                1 -> VehicleParking(
                    vehicle = vehicle,
                    uiState = uiStateParking,
                    cameraPositionState = cameraPositionState,
                    vehicleDetailViewModel = viewModel,
                )
            }
        }
    }
}

@Composable
fun VehicleMaintenance(vehicle: VehicleModel, uiState: VehicleMaintenanceUiState, navigationController: NavHostController) {
    Column(modifier = Modifier.fillMaxSize()) {
        LoadHeaderDataVehicle(vehicle)
        when (uiState) {
            is VehicleMaintenanceUiState.Idle -> { }
            is VehicleMaintenanceUiState.Loading -> {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator()
                }
            }
            is VehicleMaintenanceUiState.Loaded -> {
                Spacer(Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))

                LazyColumn(
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.maintenances, key = { it.uid }) { maintenance ->
                        MaintenanceItem(
                            maintenance = maintenance,
                            onClick = {
                                navigationController.navigate(
                                    Navigation.AddMaintenance.createRoute(
                                        vehicleId = vehicle.uid,
                                        maintenanceId = maintenance.uid,
                                        maintenanceMode = MaintenanceMode.VIEW
                                    )
                                )
                            },
                            onEdit = {
                                navigationController.navigate(
                                    Navigation.AddMaintenance.createRoute(
                                        vehicleId = vehicle.uid,
                                        maintenanceId = maintenance.uid,
                                        maintenanceMode = MaintenanceMode.EDIT
                                    )
                                )
                            },
                            onDelete = null
                        )
                    }
                }
            }
            is VehicleMaintenanceUiState.Empty -> {
                Row (
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.empty_maintenance_data_text))
                }
            }
        }
    }
}

@Composable
fun LoadHeaderDataVehicle(vehicle: VehicleModel) {
    var showNotes by rememberSaveable(vehicle.uid) { mutableStateOf(false) }

    Row(Modifier
        .fillMaxWidth()
        .height(100.dp),
        horizontalArrangement = Arrangement.Start) {
        if (vehicle.image.isNotBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(vehicle.image)
                    .crossfade(true)
                    .build(),
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop,
                contentDescription = stringResource(R.string.vehicle_image_description),
            )
        } else {
            Spacer(modifier = Modifier.size(60.dp))
        }

        Spacer(modifier = Modifier.padding(16.dp))
        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(R.string.vehicle_year_value, vehicle.year.toString()))
            Text(stringResource(R.string.vehicle_inspection_value, vehicle.revision.toString()))

            if (vehicle.others.isNotBlank()) {
                IconButton(onClick = { showNotes = true }) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = stringResource(R.string.field_notes),
                        tint = colorResource(R.color.appColor)
                    )
                }
            }
        }
    }

    if (showNotes) {
        VehicleNotesDialog(
            notes = vehicle.others,
            onDismiss = { showNotes = false }
        )
    }
}

@Composable
private fun VehicleNotesDialog(notes: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.title_dialog)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.description_dialog))
                HorizontalDivider()

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = notes.ifBlank { stringResource(R.string.vehicle_notes_empty) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.close_text_dialog)) }
        }
    )
}

@Composable
fun MaintenanceItem(maintenance: MaintenanceModel, onClick: () -> Unit, onEdit: () -> Unit, onDelete: (() -> Unit)?) {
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
                text = maintenance.title
            )
        },
        supportingContent = {
            Text(
                text = maintenance.date.toString()
            )
        },
        leadingContent = {
            getIcon(maintenance.kindMaintenance)?.let {
                Icon(
                    painter = painterResource(it),
                    contentDescription = null
                )
            }
        },
        trailingContent = {
            com.mimc_software.vgarageandroid.vehicleDetails.ui.ItemActionsMenu(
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

@Composable
fun VehicleParking(
    vehicle: VehicleModel,
    uiState: VehicleParkingUiState,
    cameraPositionState: CameraPositionState,
    vehicleDetailViewModel: VehicleDetailsScreenViewModel
) {
    when (uiState) {
        VehicleParkingUiState.Idle -> { }
        is VehicleParkingUiState.Loaded -> {
            if (uiState.parkingData.vehicleId != vehicle.uid) return

            val savedLocation by remember(vehicle.uid, vehicleDetailViewModel) {
                vehicleDetailViewModel.observeSavedLocation(vehicle.uid)
            }.collectAsStateWithLifecycle(initialValue = null)

            Column(Modifier
                .fillMaxSize()
                .imePadding()) {
                GoogleMapEmbedder(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    cameraPositionState = cameraPositionState,
                    hasLocationPermission = uiState.hasLocationPermission
                ) {
                    savedLocation?.let { location ->
                        val position = LatLng(location.latitude, location.longitude)
                        key(position) {
                            Marker(
                                state = remember { MarkerState(position) },
                                title = stringResource(R.string.parking_location_marker)
                            )
                        }
                    }
                }
                HorizontalDivider()
                Column(modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())) {
                    ParkingForm(uiState, vehicleDetailViewModel)
                }
            }
        }
        VehicleParkingUiState.Loading -> CircularProgressIndicator()
        is VehicleParkingUiState.Error -> Text(stringResource(R.string.parking_load_error))
    }
}

@Composable
private fun ObserveInitialParkingLocation(onLocation: (LatLng) -> Unit) {
    val context = LocalContext.current

    LifecycleStartEffect(context) {
        val locationManager = context.getSystemService(LocationManager::class.java)
        val listener = LocationListener { location ->
            if (location.latitude in -90.0..90.0 && location.longitude in -180.0..180.0) {
                onLocation(LatLng(location.latitude, location.longitude))
            }
        }

        if (locationManager != null && (
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                    PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                    PackageManager.PERMISSION_GRANTED
                )
        ) {
            val providers = if (locationManager.hasProvider(LocationManager.FUSED_PROVIDER)) {
                listOf(LocationManager.FUSED_PROVIDER)
            } else {
                listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
                    .filter(locationManager::hasProvider)
            }
            try {
                providers.forEach { provider ->
                    locationManager.requestLocationUpdates(provider, 1_000L, 0f, context.mainExecutor, listener)
                }
            } catch (exception: SecurityException) {
                locationManager.removeUpdates(listener)
                Log.w("VehicleDetailsScreen", "Location permission changed during registration", exception)
            }
        }

        onStopOrDispose { locationManager?.removeUpdates(listener) }
    }
}

@Composable
private fun ParkingForm(
    state: VehicleParkingUiState.Loaded,
    vehicleScreenViewModel: VehicleDetailsScreenViewModel,
    modifier: Modifier = Modifier
) {
    val parkingDataState = state.parkingData

    Card(
        modifier = modifier.fillMaxSize(),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.parking_data_title),
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = parkingDataState.parkingFloor,
                    onValueChange = { vehicleScreenViewModel.onParkingFloorChange(it) },
                    enabled = !state.isSaving,
                    label = { Text(stringResource(R.string.parking_floor_label)) },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                OutlinedTextField(
                    value = parkingDataState.parkingNumber,
                    onValueChange = {vehicleScreenViewModel.onParkingNumberChange(it)},
                    enabled = !state.isSaving,
                    label = { Text(stringResource(R.string.parking_space_label)) },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            OutlinedTextField(
                value = parkingDataState.parkingColor,
                onValueChange = { vehicleScreenViewModel.onParkingColorChange(it) },
                enabled = !state.isSaving,
                label = { Text(stringResource(R.string.parking_color_label)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            state.saveErrorRes?.let { messageRes ->
                Text(stringResource(messageRes), color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = { vehicleScreenViewModel.onSaveParking(parkingDataState.vehicleId) },
                enabled = parkingDataState.isValid && !state.isSaving,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonColors(
                    containerColor = colorResource(R.color.appColor),
                    contentColor = colorResource(R.color.white),
                    disabledContainerColor = Color.Transparent,
                    disabledContentColor = Color.Transparent
                )
            ) {
                Text(stringResource(if (state.isSaving) R.string.action_saving else R.string.parking_save_action))
            }
        }
    }
}
