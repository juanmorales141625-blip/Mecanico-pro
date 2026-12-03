package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.MecanicoViewModel
import com.example.ui.screens.AcademyAndHistoryScreen
import com.example.ui.screens.DiagnosticsScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.PartsAndCostsScreen
import com.example.ui.screens.TechnicalLibraryScreen
import com.example.ui.screens.VehicleGarageScreen
import com.example.ui.theme.MecanicoProTheme

object MecanicoRoutes {
    const val HOME = "home"
    const val DIAGNOSTICS = "diagnostics"
    const val LIBRARY = "library"
    const val PARTS_SV = "parts_sv"
    const val ACADEMY = "academy"
    const val GARAGE = "garage"
}

private data class NavDest(
    val route: String,
    val label: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MecanicoViewModel = viewModel()
            val isDarkTheme by vm.isDarkTheme.collectAsStateWithLifecycle()

            MecanicoProTheme(darkTheme = isDarkTheme) {
                MecanicoProApp(vm)
            }
        }
    }
}

@Composable
private fun MecanicoProApp(vm: MecanicoViewModel) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: MecanicoRoutes.HOME

    val experienceMode by vm.experienceMode.collectAsStateWithLifecycle()
    val isDarkTheme by vm.isDarkTheme.collectAsStateWithLifecycle()
    val currencyCode by vm.currencyCode.collectAsStateWithLifecycle()
    val savedVehicles by vm.savedVehicles.collectAsStateWithLifecycle()
    val repairHistory by vm.repairHistory.collectAsStateWithLifecycle()
    val customCatalog by vm.customCatalogVehicles.collectAsStateWithLifecycle()
    val academyProgress by vm.academyProgress.collectAsStateWithLifecycle()
    val cachedDiagnostics by vm.cachedDiagnostics.collectAsStateWithLifecycle()
    val vinState by vm.vinState.collectAsStateWithLifecycle()
    val hardwareState by vm.hardwareState.collectAsStateWithLifecycle()
    val pairedBtDevices by vm.pairedBtDevices.collectAsStateWithLifecycle()
    val usbDevices by vm.usbDevices.collectAsStateWithLifecycle()
    val aiMessages by vm.aiMessages.collectAsStateWithLifecycle()
    val aiLoading by vm.aiLoading.collectAsStateWithLifecycle()
    val importedWaveform by vm.importedWaveformPoints.collectAsStateWithLifecycle()
    val importedWaveformLabel by vm.importedWaveformLabel.collectAsStateWithLifecycle()
    val manualEvaluations by vm.manualEvaluations.collectAsStateWithLifecycle()
    val selectedLibraryTab by vm.selectedLibraryTab.collectAsStateWithLifecycle()
    val selectedDiagnosticTab by vm.selectedDiagnosticTab.collectAsStateWithLifecycle()

    var academyTab by remember { mutableIntStateOf(0) }
    val activeVehicle = savedVehicles.firstOrNull { it.isActive } ?: savedVehicles.firstOrNull()
    val activeTemplate = vm.findTemplateForVehicle(activeVehicle)

    val topDestinations = listOf(
        NavDest(MecanicoRoutes.HOME, "Inicio", Icons.Filled.Home),
        NavDest(MecanicoRoutes.DIAGNOSTICS, "Diagnóstico", Icons.Filled.Build),
        NavDest(MecanicoRoutes.LIBRARY, "Biblioteca", Icons.Filled.MenuBook),
        NavDest(MecanicoRoutes.PARTS_SV, "Repuestos", Icons.Filled.Storefront),
        NavDest(MecanicoRoutes.ACADEMY, "Academia", Icons.Filled.School)
    )

    fun navigateTop(route: String) {
        navController.navigate(route) {
            popUpTo(MecanicoRoutes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            bottomBar = {
                if (!useRail && currentRoute != MecanicoRoutes.GARAGE) {
                    NavigationBar {
                        topDestinations.forEach { dest ->
                            NavigationBarItem(
                                selected = currentRoute == dest.route,
                                onClick = { navigateTop(dest.route) },
                                icon = { Icon(dest.icon, contentDescription = dest.label) },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
                        topDestinations.forEach { dest ->
                            NavigationRailItem(
                                selected = currentRoute == dest.route,
                                onClick = { navigateTop(dest.route) },
                                icon = { Icon(dest.icon, contentDescription = dest.label) },
                                label = { Text(dest.label) }
                            )
                        }
                        NavigationRailItem(
                            selected = currentRoute == MecanicoRoutes.GARAGE,
                            onClick = { navController.navigate(MecanicoRoutes.GARAGE) },
                            icon = { Icon(Icons.Filled.DirectionsCar, contentDescription = "Garaje") },
                            label = { Text("Garaje") }
                        )
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = MecanicoRoutes.HOME,
                    modifier = Modifier.weight(1f).fillMaxSize()
                ) {
                    composable(MecanicoRoutes.HOME) {
                        HomeDashboardScreen(
                            activeVehicle = activeVehicle,
                            savedVehiclesCount = savedVehicles.size,
                            repairsCount = repairHistory.size,
                            experienceMode = experienceMode,
                            isDarkTheme = isDarkTheme,
                            onToggleTheme = vm::setDarkTheme,
                            onModeChange = vm::setExperienceMode,
                            onOpenGarage = { navController.navigate(MecanicoRoutes.GARAGE) },
                            onOpenDiagnosticTab = { tab ->
                                vm.setDiagnosticTab(tab)
                                navigateTop(MecanicoRoutes.DIAGNOSTICS)
                            },
                            onOpenLibraryTab = { tab ->
                                vm.setLibraryTab(tab)
                                navigateTop(MecanicoRoutes.LIBRARY)
                            },
                            onOpenPartsSv = { navigateTop(MecanicoRoutes.PARTS_SV) },
                            onOpenAcademyTab = { tab ->
                                academyTab = tab
                                navigateTop(MecanicoRoutes.ACADEMY)
                            }
                        )
                    }
                    composable(MecanicoRoutes.GARAGE) {
                        VehicleGarageScreen(
                            savedVehicles = savedVehicles,
                            customCatalogVehicles = customCatalog,
                            vinState = vinState,
                            onDecodeVin = vm::decodeVin,
                            onSaveVehicle = vm::saveVehicle,
                            onActivateVehicle = vm::activateVehicle,
                            onDeleteVehicle = vm::deleteVehicle,
                            onAddCustomCatalog = vm::addCustomCatalogVehicle,
                            onDoneNavigateBack = { navController.popBackStack() }
                        )
                    }
                    composable(MecanicoRoutes.DIAGNOSTICS) {
                        DiagnosticsScreen(
                            selectedTab = selectedDiagnosticTab,
                            onSelectTab = vm::setDiagnosticTab,
                            activeVehicle = activeVehicle,
                            experienceMode = experienceMode,
                            manualEvaluations = manualEvaluations,
                            aiMessages = aiMessages,
                            aiLoading = aiLoading,
                            aiOfflineNotice = vm.aiRepository.statusNotice,
                            hardwareState = hardwareState,
                            pairedBtDevices = pairedBtDevices,
                            usbDevices = usbDevices,
                            onOpenGarage = { navController.navigate(MecanicoRoutes.GARAGE) },
                            onEvaluateManual = vm::evaluateManualMeasurements,
                            onCacheObdReport = { spec ->
                                vm.cacheDiagnosticReport(
                                    cacheKey = "obd_${spec.code}",
                                    queryType = "Código OBD2",
                                    title = "${spec.code} — ${spec.title}",
                                    reportBody = spec.confirmationTests.joinToString("\n")
                                )
                            },
                            onSendAiMessage = vm::sendAiMessage,
                            onRefreshBt = vm::refreshPairedBluetooth,
                            onRefreshUsb = vm::refreshUsbDevices,
                            onConnectBt = vm::connectBluetoothObd,
                            onConnectWifi = vm::connectWifiObd
                        )
                    }
                    composable(MecanicoRoutes.LIBRARY) {
                        TechnicalLibraryScreen(
                            selectedTab = selectedLibraryTab,
                            onSelectTab = vm::setLibraryTab,
                            activeVehicle = activeVehicle,
                            activeTemplate = activeTemplate,
                            experienceMode = experienceMode,
                            importedWaveform = importedWaveform,
                            importedWaveformLabel = importedWaveformLabel,
                            onImportOscCsv = vm::importOscilloscopeCsv,
                            onClearOscCsv = vm::clearImportedWaveform
                        )
                    }
                    composable(MecanicoRoutes.PARTS_SV) {
                        PartsAndCostsScreen(
                            currencyCode = currencyCode,
                            onCurrencyChange = vm::setCurrencyCode
                        )
                    }
                    composable(MecanicoRoutes.ACADEMY) {
                        AcademyAndHistoryScreen(
                            selectedTab = academyTab,
                            onSelectTab = { academyTab = it },
                            activeVehicle = activeVehicle,
                            experienceMode = experienceMode,
                            currencyCode = currencyCode,
                            academyProgress = academyProgress,
                            repairHistory = repairHistory,
                            cachedDiagnostics = cachedDiagnostics,
                            onSaveQuizResult = vm::saveAcademyQuizResult,
                            onSaveRepair = vm::saveRepairHistory,
                            onDeleteRepair = vm::deleteRepairHistory,
                            onBuildReportText = vm::buildRepairReportText
                        )
                    }
                }
            }
        }
    }
}
