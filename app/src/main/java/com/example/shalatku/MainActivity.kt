package com.example.shalatku

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.shalatku.data.DatabaseProvider
import com.example.shalatku.data.LocationProvider
import com.example.shalatku.data.SalatKuSettingsRepository
import com.example.shalatku.ui.theme.ShalatkuTheme

private const val EXPANDED_WIDTH_DP = 840

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShalatkuTheme {
                ShalatkuApp()
            }
        }
    }
}

fun getPrayerByName(uiState: SalatKuUiState, name: String): Prayer? =
    uiState.prayers.find { it.name == name }

@Composable
private fun salatKuViewModel(): SalatKuViewModel {
    val context = LocalContext.current.applicationContext
    return viewModel(
        factory = viewModelFactory {
            initializer {
                SalatKuViewModel(
                    dao = DatabaseProvider.getDatabase(context).prayerLogDao(),
                    settingsRepository = SalatKuSettingsRepository(context),
                    locationProvider = LocationProvider(context)
                )
            }
        }
    )
}


@Composable
private fun LoadOnStart(onReady: () -> Unit) {
    val context = LocalContext.current
    var asked by rememberSaveable {
        mutableStateOf(false)
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        onReady()
    }

    LaunchedEffect(Unit) {
        val fineGranted = context.checkSelfPermission(
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = context.checkSelfPermission(
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted && !coarseGranted && !asked) {
            asked = true
            launcher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            onReady()
        }
    }
}

@Composable
fun ShalatkuApp(viewModel: SalatKuViewModel = salatKuViewModel()) {

    LoadOnStart { viewModel.onEvent(SalatKuEvent.PrayersLoadRequested) }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val expanded = LocalConfiguration.current.screenWidthDp >= EXPANDED_WIDTH_DP

    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val destination = entry?.destination
    val showBottomBar = destination?.hasRoute<PrayerDetail>() != true

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = destination?.hasRoute<Home>() == true,
                        onClick = { navController.navigateToTopLevel(Home) },
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = destination?.hasRoute<Tracker>() == true,
                        onClick = { navController.navigateToTopLevel(Tracker) },
                        icon = { Icon(Icons.Default.CheckCircle, contentDescription = null) },
                        label = { Text("Tracker") }
                    )
                    NavigationBarItem(
                        selected = destination?.hasRoute<Tasbih>() == true,
                        onClick = { navController.navigateToTopLevel(Tasbih) },
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        label = { Text("Tasbih") }
                    )
                    NavigationBarItem(
                        selected = destination?.hasRoute<LogRoute>() == true,
                        onClick = { navController.navigateToTopLevel(LogRoute) },
                        icon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                        label = { Text("Log") }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Home,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<Home> {
                HomeScreen(
                    prayers = uiState.prayers,
                    selectedDay = uiState.selectedDay,
                    onSelectDay = { viewModel.onEvent(SalatKuEvent.DaySelected(it)) },
                    modifier = Modifier,
                    expanded = expanded,
                    isLoading = uiState.isLoading,
                    errorMessage = uiState.errorMessage,
                    reminder = uiState.reminder,
                    qiblaDirection = uiState.qiblaDirection,
                    locationLabel = uiState.locationLabel,
                    onLoad = { viewModel.onEvent(SalatKuEvent.PrayersLoadRequested) },
                    onLoadWithError = { viewModel.onEvent(SalatKuEvent.PrayersLoadRequestedWithFailure) },
                    onCancel = { viewModel.onEvent(SalatKuEvent.PrayersLoadCancelled) }
                )
            }
            composable<Tracker> {
                TrackerScreen(
                    prayers = uiState.prayers,
                    donePrayers = uiState.donePrayers,
                    doneCount = uiState.doneCount,
                    onToggle = { viewModel.onEvent(SalatKuEvent.PrayerToggled(it)) },
                    onClear = { viewModel.onEvent(SalatKuEvent.PrayersCleared) },
                    onPrayerClick = { name -> navController.navigate(PrayerDetail(name)) },
                    modifier = Modifier
                )
            }
            composable<Tasbih> {
                TasbihScreen(
                    count = uiState.tasbihCount,
                    rounds = uiState.completedRounds,
                    roundSize = uiState.roundSize,
                    onIncrement = { viewModel.onEvent(SalatKuEvent.TasbihIncremented) },
                    onReset = { viewModel.onEvent(SalatKuEvent.TasbihReset) },
                    onSelectRoundSize = { viewModel.onEvent(SalatKuEvent.RoundSizeSelected(it)) },
                    modifier = Modifier
                )
            }
            composable<LogRoute> {
                LogScreen(cells = sampleLog, modifier = Modifier)
            }
            composable<PrayerDetail> { backStackEntry ->
                val route = backStackEntry.toRoute<PrayerDetail>()
                PrayerDetailScreen(
                    prayer = getPrayerByName(uiState, route.name),
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

private fun NavController.navigateToTopLevel(route: Any) {
    navigate(route) {
        popUpTo(Home) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}