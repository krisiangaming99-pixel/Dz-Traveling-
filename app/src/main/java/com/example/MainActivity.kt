package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.GuelmaCatalog
import com.example.model.stringsFor
import com.example.ui.MasarViewModel
import com.example.ui.screens.GuelmaGuideScreen
import com.example.ui.screens.InterWilayaScreen
import com.example.ui.screens.MapNavigationScreen
import com.example.ui.screens.OfflineSettingsScreen
import com.example.ui.theme.MasarGuelmaTheme
import kotlinx.serialization.Serializable

@Serializable object MapRoute
@Serializable object GuelmaGuideRoute
@Serializable object InterWilayaRoute
@Serializable object OfflineSettingsRoute

private data class NavTabItem<T : Any>(
    val route: T,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val windowSizeClass = calculateWindowSizeClass(this)
            MasarGuelmaTheme {
                MasarAppRoot(widthSizeClass = windowSizeClass.widthSizeClass)
            }
        }
    }
}

@Composable
fun MasarAppRoot(
    widthSizeClass: WindowWidthSizeClass,
    viewModel: MasarViewModel = viewModel()
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val gpsState by viewModel.gpsState.collectAsStateWithLifecycle()
    val selectedPlace by viewModel.selectedPlace.collectAsStateWithLifecycle()
    val activeRoute by viewModel.activeRoute.collectAsStateWithLifecycle()
    val travelMode by viewModel.travelMode.collectAsStateWithLifecycle()
    val isComputingRoute by viewModel.isComputingRoute.collectAsStateWithLifecycle()
    val isNavigating by viewModel.isNavigating.collectAsStateWithLifecycle()
    val currentStepIndex by viewModel.currentStepIndex.collectAsStateWithLifecycle()
    val focusPoint by viewModel.mapFocusPoint.collectAsStateWithLifecycle()
    val savedRoutes by viewModel.savedRoutes.collectAsStateWithLifecycle()
    val tileDownloadState by viewModel.tileDownloadState.collectAsStateWithLifecycle()

    val strings = remember(preferences.language) { stringsFor(preferences.language) }
    val savedRouteIds = remember(savedRoutes) { savedRoutes.map { it.id }.toSet() }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        viewModel.updateLocationPermission(granted)
    }

    LaunchedEffect(Unit) {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {
            viewModel.updateLocationPermission(true)
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navItems = remember(strings) {
        listOf(
            NavTabItem(MapRoute, strings.tabMap, Icons.Rounded.Map, Icons.Outlined.Map, "tab_map"),
            NavTabItem(GuelmaGuideRoute, strings.tabGuelma, Icons.Rounded.Explore, Icons.Outlined.Explore, "tab_guelma"),
            NavTabItem(InterWilayaRoute, strings.tabInterWilaya, Icons.Rounded.Route, Icons.Outlined.Route, "tab_inter_wilaya"),
            NavTabItem(OfflineSettingsRoute, strings.tabOffline, Icons.Rounded.Bookmark, Icons.Outlined.BookmarkBorder, "tab_offline")
        )
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val useRail = widthSizeClass != WindowWidthSizeClass.Compact

    fun navigateToTab(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val layoutDirection = if (preferences.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        navItems.forEach { item ->
                            val selected = currentDestination?.hasRoute(item.route::class) == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag(item.testTag)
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
                        navItems.forEach { item ->
                            val selected = currentDestination?.hasRoute(item.route::class) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = MapRoute
                    ) {
                        composable<MapRoute> {
                            MapNavigationScreen(
                                strings = strings,
                                language = preferences.language,
                                gpsState = gpsState,
                                activeRoute = activeRoute,
                                selectedPlace = selectedPlace,
                                focusPoint = focusPoint,
                                travelMode = travelMode,
                                offlineMode = preferences.offlineModeEnabled,
                                mountainAlertsEnabled = preferences.mountainAlertsEnabled,
                                isComputingRoute = isComputingRoute,
                                isNavigating = isNavigating,
                                currentStepIndex = currentStepIndex,
                                savedRouteIds = savedRouteIds,
                                onRequestGpsPermission = {
                                    permissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                },
                                onCenterGps = { viewModel.centerMapOnGps() },
                                onShareLocation = {
                                    val shareIntent = viewModel.buildShareLocationIntent()
                                    context.startActivity(
                                        Intent.createChooser(shareIntent, strings.shareLiveLocation)
                                    )
                                },
                                onSelectPlace = { viewModel.selectPlace(it) },
                                onRouteToPlace = { viewModel.routeToPlace(it) },
                                onRouteToCorridor = { viewModel.routeToCorridor(it) },
                                onTravelModeChange = { viewModel.setTravelMode(it) },
                                onStartNavigation = { viewModel.startTurnByTurnNavigation() },
                                onStopNavigation = { viewModel.stopTurnByTurnNavigation() },
                                onAdvanceStep = { viewModel.advanceNavigationStep() },
                                onSaveRouteOffline = { viewModel.saveActiveRouteOffline() },
                                onClearSelection = { viewModel.clearSelectionAndRoute() }
                            )
                        }

                        composable<GuelmaGuideRoute> {
                            GuelmaGuideScreen(
                                strings = strings,
                                language = preferences.language,
                                currentOrigin = gpsState.point ?: GuelmaCatalog.GUELMA_CENTER,
                                mountainAlertsEnabled = preferences.mountainAlertsEnabled,
                                onNavigateToPlace = { place ->
                                    viewModel.routeToPlace(place)
                                    navigateToTab(MapRoute)
                                }
                            )
                        }

                        composable<InterWilayaRoute> {
                            InterWilayaScreen(
                                strings = strings,
                                language = preferences.language,
                                mountainAlertsEnabled = preferences.mountainAlertsEnabled,
                                onSelectCorridor = { corridor ->
                                    viewModel.routeToCorridor(corridor)
                                    navigateToTab(MapRoute)
                                }
                            )
                        }

                        composable<OfflineSettingsRoute> {
                            OfflineSettingsScreen(
                                strings = strings,
                                preferences = preferences,
                                savedRoutes = savedRoutes,
                                tileDownloadState = tileDownloadState,
                                onLanguageSelected = { viewModel.setLanguage(it) },
                                onOfflineModeChanged = { viewModel.setOfflineMode(it) },
                                onMountainAlertsChanged = { viewModel.setMountainAlerts(it) },
                                onDownloadGuelmaTiles = { viewModel.downloadGuelmaOfflineTiles() },
                                onLoadSavedRoute = { route ->
                                    viewModel.loadSavedRoute(route)
                                    navigateToTab(MapRoute)
                                },
                                onDeleteSavedRoute = { id -> viewModel.deleteSavedRoute(id) },
                                onShareLiveLocation = {
                                    val shareIntent = viewModel.buildShareLocationIntent()
                                    context.startActivity(
                                        Intent.createChooser(shareIntent, strings.shareLiveLocation)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
