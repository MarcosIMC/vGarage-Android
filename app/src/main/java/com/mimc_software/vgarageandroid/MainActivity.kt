package com.mimc_software.vgarageandroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.core.view.WindowCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.mimc_software.vgarageandroid.addGarage.ui.AddGarageScreen
import com.mimc_software.vgarageandroid.addGarage.ui.AddGarageScreenViewModel
import com.mimc_software.vgarageandroid.addMaintenance.ui.AddMaintenanceScreen
import com.mimc_software.vgarageandroid.addMaintenance.ui.AddMaintenanceViewModel
import com.mimc_software.vgarageandroid.addVehicle.ui.AddVehicle
import com.mimc_software.vgarageandroid.addVehicle.ui.AddVehicleViewModel
import com.mimc_software.vgarageandroid.landing.ui.LandingScreen
import com.mimc_software.vgarageandroid.main.ui.MainScreen
import com.mimc_software.vgarageandroid.main.ui.MainScreenViewModel
import com.mimc_software.vgarageandroid.vehicleDetails.ui.VehicleDetailsScreen
import com.mimc_software.vgarageandroid.vehicleDetails.ui.VehicleDetailsScreenViewModel
import com.mimc_software.vgarageandroid.ui.theme.VGarageAndroidTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val addGarageScreenViewModel: AddGarageScreenViewModel by viewModels()
    private val mainActivityViewModel: MainActivityViewModel by viewModels()
    private val mainScreenViewModel: MainScreenViewModel by viewModels()
    private val vehicleDetailsScreenViewModel: VehicleDetailsScreenViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val launchDestination = mainActivityViewModel.startDestination
            VGarageAndroidTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    if (launchDestination == null) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else {
                        val navigationController = rememberNavController()
                        val backStackEntry by navigationController.currentBackStackEntryAsState()
                        val isMaintenance = backStackEntry?.destination?.route == Navigation.AddMaintenance.route
                        if (isMaintenance) {
                            DisposableEffect(Unit) {
                                val insetsController = WindowCompat.getInsetsController(window, window.decorView)
                                val previousAppearance = insetsController.isAppearanceLightStatusBars
                                insetsController.isAppearanceLightStatusBars = false
                                onDispose {
                                    insetsController.isAppearanceLightStatusBars = previousAppearance
                                }
                            }
                        }

                        NavHost(
                            navController = navigationController,
                            startDestination = launchDestination
                        ) {
                            composable(Navigation.Landing.route) {
                                LandingScreen(
                                    modifier = Modifier
                                        .padding(
                                            innerPadding
                                        )
                                        .background(color = colorResource(id = R.color.appColor)),
                                    navigationController
                                )
                            }
                            composable(Navigation.AddGarage.route) {
                                AddGarageScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    navigationController,
                                    addGarageScreenViewModel,
                                    onNavigateToMain = { garage ->
                                        mainActivityViewModel.onGarageCreated(garage)
                                        navigationController.navigate(Navigation.Main.route) {
                                            popUpTo(Navigation.Landing.route) { inclusive = true }
                                        }
                                    }
                                )
                            }
                            composable(Navigation.Main.route) {
                                mainActivityViewModel.activeGarage?.let { garage ->
                                    MainScreen(
                                        Modifier.padding(innerPadding),
                                        navigationController,
                                        mainScreenViewModel,
                                        garage
                                    )
                                }
                            }
                            composable(
                                Navigation.AddVehicle.route,
                                arguments = listOf(
                                    navArgument("garageId") { type = NavType.StringType },
                                    navArgument("vehicleId") {
                                        type = NavType.StringType
                                        nullable = true
                                        defaultValue = null
                                    }
                                )
                            ) { backStackEntry ->
                                AddVehicle(
                                    addVehicleViewModel = hiltViewModel<AddVehicleViewModel>(backStackEntry),
                                    onBack = { navigationController.popBackStack() },
                                    onSaved = { message ->
                                        mainScreenViewModel.showFeedbackMessage(message)
                                        navigationController.popBackStack()
                                    }
                                )
                            }
                            composable(
                                Navigation.VehicleDetails.route,
                                arguments = listOf(navArgument("vehicleId") { type = NavType.StringType })
                            ) { backStackEntry ->
                                val vehicleId = backStackEntry.arguments?.getString("vehicleId") ?: ""
                                VehicleDetailsScreen(
                                    navigationController,
                                    vehicleDetailsScreenViewModel,
                                    vehicleId
                                )
                            }
                            composable(
                                Navigation.AddMaintenance.route,
                                arguments = listOf(
                                    navArgument("vehicleId") { type = NavType.StringType },
                                    navArgument("mode") { type = NavType.StringType },
                                    navArgument("maintenanceId") {
                                        type = NavType.StringType
                                        nullable = true
                                        defaultValue = null
                                    }
                                )
                            ) { backStackEntry ->
                                AddMaintenanceScreen(
                                    addMaintenanceViewModel = hiltViewModel<AddMaintenanceViewModel>(backStackEntry),
                                    onBack = { navigationController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
