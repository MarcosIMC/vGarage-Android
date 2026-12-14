package com.mimc_software.vgarageandroid.vehicleDetails.ui

import android.Manifest
import android.content.pm.PackageManager
import android.location.LocationListener
import android.location.LocationManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.rememberCameraPositionState
import com.mimc_software.vgarageandroid.Navigation
import com.mimc_software.vgarageandroid.R
import com.mimc_software.vgarageandroid.addParking.ui.GoogleMapEmbedder
import com.mimc_software.vgarageandroid.addVehicle.ui.model.VehicleModel
import com.mimc_software.vgarageandroid.vehicleDetails.ui.model.MaintenanceModel

@Composable
fun VehicleDetailsScreen(
    navigationController: NavHostController,
    vehicleDetailsScreenViewModel: VehicleDetailsScreenViewModel,
    vehicleId: String
) {
    val uiState by vehicleDetailsScreenViewModel.uiState.collectAsState()
    val uiStateMaintenance by vehicleDetailsScreenViewModel.uiStateMaintenance.collectAsState()
    val uiStateParking by vehicleDetailsScreenViewModel.uiStateParkingFlow.collectAsState()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraPositionState = rememberCameraPositionState()
    var hasCenteredParkingMap by rememberSaveable(vehicleId) { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        vehicleDetailsScreenViewModel.checkLocationPermission()
    }

    LaunchedEffect(vehicleId, selectedTab) {
        if (selectedTab == 1 && !vehicleDetailsScreenViewModel.checkLocationPermission()) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
        vehicleDetailsScreenViewModel.onGetVehicleDetails(vehicleId)
        vehicleDetailsScreenViewModel.onGetVehicleMaintenances(vehicleId)
    }

    LaunchedEffect(vehicleId) {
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
                selectedTab = selectedTab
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
            viewModel = vehicleDetailsScreenViewModel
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
                    contentDescription = "Vuelta a main"
                )
            }
        }
    )
}

@Composable
fun FabAdd(
    navigationController: NavHostController,
    vehicleId: String,
    selectedTab: Int
) {
    FloatingActionButton(
        onClick = {
            when (selectedTab) {
                0 -> navigationController.navigate(Navigation.AddMaintenance.createRoute(vehicleId))
                1 -> navigationController.navigate("addParking/$vehicleId")
            }
        },
        containerColor = colorResource(R.color.appColor),
        contentColor = colorResource(R.color.textWhite)
    ) {
        Icon(
            imageVector = when (selectedTab) {
                0 -> Icons.Filled.Build
                1 -> Icons.Filled.Place
                else -> Icons.Filled.Add
            },
            contentDescription = when (selectedTab) {
                0 -> "Añadir mantenimiento"
                1 -> "Añadir estacionamiento"
                else -> "Añadir"
            }
        )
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
    onTabSelected: (Int) -> Unit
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
                viewModel = viewModel
            )
        }
        is VehicleDetailsUiState.Empty -> {
            Log.d("MainScreen","Dentro del error empty")
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = modifier
            ) {
                Text("No se pudo cargar los datos de su vehículo, inténtelo de nuevo más tarde")
            }
        }
        is VehicleDetailsUiState.Error -> {
            Text("Error: ${uiState.message}")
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
    viewModel: VehicleDetailsScreenViewModel
) {
    val tabs = listOf("Mantenimiento", "Estacionamiento")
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
                    uiState = uiStateMaintenance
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
fun VehicleMaintenance(vehicle: VehicleModel, uiState: VehicleMaintenanceUiState) {
    when (uiState) {
        is VehicleMaintenanceUiState.Idle -> {

        }
        is VehicleMaintenanceUiState.Loading -> {
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CircularProgressIndicator()
            }
        }
        is VehicleMaintenanceUiState.Loaded -> {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(Modifier
                    .fillMaxWidth()
                    .height(100.dp)) {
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
                            contentDescription = "Vehicle Image",
                        )
                    } else {
                        Spacer(modifier = Modifier.size(60.dp))
                    }

                    Spacer(modifier = Modifier.padding(16.dp))
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Año: ${vehicle.year}")
                        Text("ITV: ${vehicle.revision}")

                        IconButton(onClick = { /* Acción para mostrar notas */ }) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = "Notas",
                                tint = colorResource(R.color.appColor)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))

                LazyColumn() {
                    items(uiState.maintenances) { maintenance ->
                        MaintenanceItem(maintenance)
                    }
                }
            }
        }
        is VehicleMaintenanceUiState.Empty -> {

        }
    }
}

@Composable
fun MaintenanceItem(maintenance: MaintenanceModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(72.dp)
            .padding(20.dp)
            .clickable { /* Acción para mostrar detalles del mantenimiento */ },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(maintenance.title)
            Text(maintenance.date.toString())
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

            Column(Modifier.fillMaxSize().imePadding()) {
                GoogleMapEmbedder(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    cameraPositionState = cameraPositionState,
                    hasLocationPermission = uiState.hasLocationPermission
                )
                HorizontalDivider()
                Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    ParkingForm(uiState, vehicleDetailViewModel)
                }
            }
        }
        VehicleParkingUiState.Loading -> CircularProgressIndicator()
        is VehicleParkingUiState.Error -> Text("No se pudo cargar el aparcamiento.")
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
                text = "Datos del aparcamiento",
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = parkingDataState.parkingFloor,
                    onValueChange = { vehicleScreenViewModel.onParkingFloorChange(it) },
                    enabled = !state.isSaving,
                    label = { Text("Planta") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                OutlinedTextField(
                    value = parkingDataState.parkingNumber,
                    onValueChange = {vehicleScreenViewModel.onParkingNumberChange(it)},
                    enabled = !state.isSaving,
                    label = { Text("Plaza") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            OutlinedTextField(
                value = parkingDataState.parkingColor,
                onValueChange = { vehicleScreenViewModel.onParkingColorChange(it) },
                enabled = !state.isSaving,
                label = { Text("Color") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            state.saveError?.let { message ->
                Text(message, color = MaterialTheme.colorScheme.error)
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
                Text(if (state.isSaving) "Guardando…" else "Guardar aparcamiento")
            }
        }
    }
}
