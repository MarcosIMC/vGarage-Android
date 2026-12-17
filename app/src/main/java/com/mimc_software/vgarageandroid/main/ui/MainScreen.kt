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

@Composable
fun MainScreen(
    modifier: Modifier,
    navigationController: NavHostController,
    mainScreenViewModel: MainScreenViewModel,
    activeGarage: GarageModel
) {
    val snackbarHostState = remember { SnackbarHostState() }

    val uiState by mainScreenViewModel.uiState.collectAsState()
    val backStackEntry by navigationController.currentBackStackEntryAsState()

    LaunchedEffect(activeGarage.uid, backStackEntry) {
        if (backStackEntry?.destination?.route == Navigation.Main.route) {
            mainScreenViewModel.onGetVehicles(activeGarage.uid)
        }
    }

    val feedbackMessage by mainScreenViewModel.feedbackMessage.collectAsState()
    LaunchedEffect(feedbackMessage) {
        feedbackMessage?.let {
            snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Short)
            mainScreenViewModel.clearFeedbackMessage()
        }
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
            activeGarage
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
        Icon(Icons.Filled.Add, contentDescription = "Añadir vehículo")
    }
}

@Composable
fun Body(modifier: Modifier, uiState: GetVehiclesUiState, navigationController: NavHostController, activeGarage: GarageModel) {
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
                Text("No hay vehículos, añade uno para que aparezca aquí")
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
                items(uiState.vehicles) { vehicle ->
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
                        onDelete = {

                        }
                    )
                }
            }
        }
        is GetVehiclesUiState.Error -> {
            //TODO: Add an error message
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
                    contentDescription = "Settings options",
                    tint = colorResource(R.color.textWhite),
                    modifier = Modifier.testTag("btn_settings")
                )
            }
        }
    )
}

@Composable
fun VehicleItem(vehicle: VehicleModel, onClick: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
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
                    contentDescription = "Vehicle Image",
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
fun ItemActionsMenu(onEdit: () -> Unit, onDelete: () -> Unit) {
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
                text = { Text(stringResource(R.string.deleteAction)) },
                leadingIcon = {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = stringResource(R.string.deleteAction)
                    )
                },
                onClick = {
                    expended = false
                    onDelete()
                }
            )
        }
    }
}
