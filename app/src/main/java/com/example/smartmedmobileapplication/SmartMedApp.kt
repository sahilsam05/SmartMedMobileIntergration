package com.example.smartmedmobileapplication

import android.util.Log
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.smartmedmobileapplication.data.Datasource
import com.example.smartmedmobileapplication.live.LiveMonitorScreen
import com.example.smartmedmobileapplication.live.LiveMonitorViewModel
import com.example.smartmedmobileapplication.readings.ReadingDetailScreen
import com.example.smartmedmobileapplication.readings.ReadingsListScreen
import com.example.smartmedmobileapplication.readings.ReadingsScaffold
import com.example.smartmedmobileapplication.ui.theme.SmartMedMobileApplicationTheme

private const val TAG = "SmartMedApp"
private const val READING_ID_ARG = "readingId"
private const val READING_DETAIL_ROUTE = "reading_detail"

/**
 * The tabs in the bottom navigation bar.
 */
enum class SmartMedTab(
    val route: String,
    @StringRes val label: Int,
    val icon: ImageVector
) {
    Dashboard("dashboard", R.string.nav_dashboard, Icons.Filled.Home),
    Monitoring("monitoring", R.string.nav_monitoring, Icons.Filled.Info),
    Readings("readings", R.string.nav_readings, Icons.AutoMirrored.Filled.List),
    Live("live", R.string.nav_live, Icons.Filled.Notifications)
}

@Composable
fun SmartMedApp(
    navController: NavHostController = rememberNavController()
) {
    // Created here (not inside the Live tab) so you stay signed in when switching tabs
    val liveMonitorViewModel: LiveMonitorViewModel = viewModel(factory = LiveMonitorViewModel.Factory)
    val isFahrenheit by liveMonitorViewModel.isFahrenheit.collectAsState(initial = false)
    val datasource = remember { Datasource() }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                SmartMedTab.entries.forEach { tab ->
                    // The reading detail screen belongs to the Readings tab
                    val selected = currentRoute == tab.route ||
                        (tab == SmartMedTab.Readings && currentRoute?.startsWith(READING_DETAIL_ROUTE) == true)
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            Log.d(TAG, "Bottom nav: ${tab.name}")
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(stringResource(tab.label)) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = SmartMedTab.Dashboard.route,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            // Dashboard & Monitoring Screens
            composable(route = SmartMedTab.Dashboard.route) {
                DashboardScreen(
                    isFahrenheit = isFahrenheit,
                    onUnitToggle = liveMonitorViewModel::toggleTemperatureUnit
                )
            }
            composable(route = SmartMedTab.Monitoring.route) {
                MonitoringScreen(
                    isFahrenheit = isFahrenheit
                )
            }

            // Readings list -> detail (mock data)
            composable(route = SmartMedTab.Readings.route) {
                ReadingsScaffold(
                    title = R.string.readings_title,
                    canNavigateBack = false,
                    navigateUp = {}
                ) { contentModifier ->
                    ReadingsListScreen(
                        readings = datasource.loadReadings(),
                        sensors = datasource.loadSensors(),
                        onReadingClick = { reading ->
                            Log.d(TAG, "Reading ${reading.id} clicked, navigating to detail")
                            navController.navigate("$READING_DETAIL_ROUTE/${reading.id}")
                        },
                        isFahrenheit = isFahrenheit,
                        modifier = contentModifier
                    )
                }
            }
            composable(
                route = "$READING_DETAIL_ROUTE/{$READING_ID_ARG}",
                arguments = listOf(navArgument(READING_ID_ARG) { type = NavType.IntType })
            ) { entry ->
                val readingId = entry.arguments?.getInt(READING_ID_ARG) ?: 0
                val reading = datasource.getReading(readingId)
                Log.d(TAG, "Showing detail for reading $readingId")
                ReadingsScaffold(
                    title = R.string.reading_detail_title,
                    canNavigateBack = true,
                    navigateUp = { navController.navigateUp() }
                ) { contentModifier ->
                    ReadingDetailScreen(
                        reading = reading,
                        sensor = reading?.let { datasource.getSensor(it.sensorId) },
                        isFahrenheit = isFahrenheit,
                        modifier = contentModifier
                    )
                }
            }

            // Live data from the SmartMed server (or demo mode)
            composable(route = SmartMedTab.Live.route) {
                LiveMonitorScreen(
                    viewModel = liveMonitorViewModel,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

// ---------- Previews ----------

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SmartMedAppPreview() {
    SmartMedMobileApplicationTheme {
        SmartMedApp()
    }
}

@Preview(
    name = "App Tablet / Landscape",
    device = "spec:width=1280dp,height=800dp,dpi=240",
    showBackground = true
)
@Composable
fun SmartMedAppLandscapePreview() {
    SmartMedMobileApplicationTheme {
        SmartMedApp()
    }
}
