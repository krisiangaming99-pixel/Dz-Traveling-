package com.example.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.GuelmaCatalog
import com.example.data.local.MasarDatabase
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.RoutingRepository
import com.example.location.GpsLocationManager
import com.example.model.ActiveRoute
import com.example.model.AppLanguage
import com.example.model.GpsState
import com.example.model.GuelmaPlace
import com.example.model.InterWilayaCorridor
import com.example.model.LatLngPoint
import com.example.model.PlaceCategory
import com.example.model.TravelMode
import com.example.model.stringsFor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.cachemanager.CacheManager
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.views.MapView
import java.io.File
import java.util.Locale

data class TileDownloadState(
    val isDownloading: Boolean = false,
    val progressPercent: Int = 0,
    val downloadedCount: Int = 0,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class MasarViewModel(application: Application) : AndroidViewModel(application) {

    private val database = MasarDatabase.getInstance(application)
    private val routingRepository = RoutingRepository(database.savedRouteDao())
    private val prefsRepository = UserPreferencesRepository(application)
    private val gpsManager = GpsLocationManager(application)

    private val hasLocationPermission = MutableStateFlow(false)

    init {
        val osmdroidBase = File(application.filesDir, "osmdroid")
        val osmdroidCache = File(application.cacheDir, "osmdroid/tiles")
        osmdroidBase.mkdirs()
        osmdroidCache.mkdirs()
        Configuration.getInstance().apply {
            userAgentValue = application.packageName
            osmdroidBasePath = osmdroidBase
            osmdroidTileCache = osmdroidCache
        }
    }

    val preferences: StateFlow<UserPreferences> = prefsRepository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val gpsState: StateFlow<GpsState> = hasLocationPermission
        .flatMapLatest { granted -> gpsManager.observeLocationUpdates(granted) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GpsState())

    val savedRoutes: StateFlow<List<ActiveRoute>> = routingRepository.savedRoutes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<PlaceCategory?>(null)
    val selectedCategory: StateFlow<PlaceCategory?> = _selectedCategory.asStateFlow()

    private val _selectedPlace = MutableStateFlow<GuelmaPlace?>(null)
    val selectedPlace: StateFlow<GuelmaPlace?> = _selectedPlace.asStateFlow()

    private val _activeRoute = MutableStateFlow<ActiveRoute?>(null)
    val activeRoute: StateFlow<ActiveRoute?> = _activeRoute.asStateFlow()

    private val _travelMode = MutableStateFlow(TravelMode.DRIVING)
    val travelMode: StateFlow<TravelMode> = _travelMode.asStateFlow()

    private val _isComputingRoute = MutableStateFlow(false)
    val isComputingRoute: StateFlow<Boolean> = _isComputingRoute.asStateFlow()

    private val _isNavigating = MutableStateFlow(false)
    val isNavigating: StateFlow<Boolean> = _isNavigating.asStateFlow()

    private val _currentStepIndex = MutableStateFlow(0)
    val currentStepIndex: StateFlow<Int> = _currentStepIndex.asStateFlow()

    private val _mapFocusPoint = MutableStateFlow<LatLngPoint?>(GuelmaCatalog.GUELMA_CENTER)
    val mapFocusPoint: StateFlow<LatLngPoint?> = _mapFocusPoint.asStateFlow()

    private val _tileDownloadState = MutableStateFlow(TileDownloadState())
    val tileDownloadState: StateFlow<TileDownloadState> = _tileDownloadState.asStateFlow()

    private val _uiMessages = MutableSharedFlow<String>()
    val uiMessages = _uiMessages.asSharedFlow()

    fun updateLocationPermission(granted: Boolean) {
        hasLocationPermission.value = granted
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: PlaceCategory?) {
        _selectedCategory.value = category
    }

    fun selectPlace(place: GuelmaPlace) {
        _selectedPlace.value = place
        _mapFocusPoint.value = place.point
    }

    fun clearSelectionAndRoute() {
        _selectedPlace.value = null
        _activeRoute.value = null
        _isNavigating.value = false
        _currentStepIndex.value = 0
    }

    fun setTravelMode(mode: TravelMode) {
        _travelMode.value = mode
        viewModelScope.launch {
            prefsRepository.setDefaultTravelMode(mode)
        }
        val currentPlace = _selectedPlace.value
        val currentRoute = _activeRoute.value
        if (currentPlace != null && currentRoute != null) {
            routeToPlace(currentPlace)
        } else if (currentRoute != null) {
            val corridor = GuelmaCatalog.corridors.firstOrNull { it.id == currentRoute.destinationId }
            if (corridor != null) routeToCorridor(corridor)
        }
    }

    fun currentOriginPoint(): LatLngPoint {
        return gpsState.value.point ?: GuelmaCatalog.GUELMA_CENTER
    }

    fun centerMapOnGps() {
        val target = gpsState.value.point ?: GuelmaCatalog.GUELMA_CENTER
        _mapFocusPoint.value = target.copy(latitude = target.latitude + 0.000001) // trigger re-center
    }

    fun routeToPlace(place: GuelmaPlace) {
        _selectedPlace.value = place
        _isNavigating.value = false
        _currentStepIndex.value = 0
        viewModelScope.launch {
            _isComputingRoute.value = true
            val route = routingRepository.computeRouteToPlace(
                origin = currentOriginPoint(),
                place = place,
                travelMode = _travelMode.value,
                offlineOnly = preferences.value.offlineModeEnabled
            )
            _activeRoute.value = route
            _mapFocusPoint.value = place.point
            _isComputingRoute.value = false
        }
    }

    fun routeToCorridor(corridor: InterWilayaCorridor) {
        _selectedPlace.value = null
        _isNavigating.value = false
        _currentStepIndex.value = 0
        viewModelScope.launch {
            _isComputingRoute.value = true
            val route = routingRepository.computeInterWilayaRoute(
                origin = currentOriginPoint(),
                corridor = corridor,
                travelMode = _travelMode.value,
                offlineOnly = preferences.value.offlineModeEnabled
            )
            _activeRoute.value = route
            _mapFocusPoint.value = corridor.destinationPoint
            _isComputingRoute.value = false
        }
    }

    fun loadSavedRoute(route: ActiveRoute) {
        _selectedPlace.value = GuelmaCatalog.places.firstOrNull { it.id == route.destinationId }
        _activeRoute.value = route
        _travelMode.value = route.travelMode
        _isNavigating.value = false
        _currentStepIndex.value = 0
        _mapFocusPoint.value = route.destination
    }

    fun startTurnByTurnNavigation() {
        if (_activeRoute.value != null) {
            _isNavigating.value = true
            _currentStepIndex.value = 0
            _mapFocusPoint.value = currentOriginPoint()
        }
    }

    fun stopTurnByTurnNavigation() {
        _isNavigating.value = false
    }

    fun advanceNavigationStep() {
        val steps = _activeRoute.value?.steps.orEmpty()
        if (_currentStepIndex.value < steps.lastIndex) {
            _currentStepIndex.value += 1
        }
    }

    fun saveActiveRouteOffline() {
        val route = _activeRoute.value ?: return
        viewModelScope.launch {
            routingRepository.saveRouteOffline(route.copy(savedAtMillis = System.currentTimeMillis()))
            val strings = stringsFor(preferences.value.language)
            _uiMessages.emit(strings.savedOffline)
        }
    }

    fun deleteSavedRoute(routeId: String) {
        viewModelScope.launch {
            routingRepository.deleteSavedRoute(routeId)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepository.setLanguage(language) }
    }

    fun setOfflineMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setOfflineMode(enabled) }
    }

    fun setMountainAlerts(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setMountainAlerts(enabled) }
    }

    fun buildShareLocationIntent(): Intent {
        val point = currentOriginPoint()
        val lang = preferences.value.language
        val strings = stringsFor(lang)
        val nearestPlace = GuelmaCatalog.places.minByOrNull {
            RoutingRepository.haversineKm(point, it.point)
        }?.name(lang) ?: strings.originGuelmaCenter
        val latStr = String.format(Locale.US, "%.5f", point.latitude)
        val lonStr = String.format(Locale.US, "%.5f", point.longitude)
        val text = strings.shareMessageTemplate(
            latStr.toDouble(),
            lonStr.toDouble(),
            nearestPlace
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
    }

    fun downloadGuelmaOfflineTiles() {
        if (_tileDownloadState.value.isDownloading) return
        viewModelScope.launch(Dispatchers.IO) {
            _tileDownloadState.value = TileDownloadState(isDownloading = true, progressPercent = 5)
            try {
                val app = getApplication<Application>()
                val mapView = MapView(app).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                }
                val cacheManager = CacheManager(mapView)
                // Bounding box covering Guelma, Hammam Debagh, Jebel Maouna, Bouchegouf, Oued Zenati
                val guelmaBounds = BoundingBox(36.56, 7.75, 36.30, 7.12)
                val totalTiles = cacheManager.possibleTilesInArea(guelmaBounds, 10, 13)
                cacheManager.downloadAreaAsyncNoUI(
                    app,
                    guelmaBounds,
                    10,
                    13,
                    object : CacheManager.CacheManagerCallback {
                        override fun onTaskComplete() {
                            viewModelScope.launch {
                                val count = totalTiles.coerceAtLeast(1)
                                prefsRepository.setOfflineTilesCount(count)
                                _tileDownloadState.value = TileDownloadState(
                                    isDownloading = false,
                                    progressPercent = 100,
                                    downloadedCount = count
                                )
                            }
                        }

                        override fun onTaskFailed(errors: Int) {
                            viewModelScope.launch {
                                val count = (totalTiles - errors).coerceAtLeast(0)
                                if (count > 0) prefsRepository.setOfflineTilesCount(count)
                                _tileDownloadState.value = TileDownloadState(
                                    isDownloading = false,
                                    progressPercent = 100,
                                    downloadedCount = count,
                                    errorMessage = if (count == 0) "Network unavailable" else null
                                )
                            }
                        }

                        override fun updateProgress(
                            progress: Int,
                            currentZoomLevel: Int,
                            zoomMin: Int,
                            zoomMax: Int
                        ) {
                            val pct = if (totalTiles > 0) {
                                ((progress * 100f) / totalTiles).toInt().coerceIn(5, 99)
                            } else 50
                            _tileDownloadState.value = TileDownloadState(
                                isDownloading = true,
                                progressPercent = pct,
                                downloadedCount = progress
                            )
                        }

                        override fun downloadStarted() {
                            _tileDownloadState.value = TileDownloadState(
                                isDownloading = true,
                                progressPercent = 10
                            )
                        }

                        override fun setPossibleTilesInArea(total: Int) {}
                    }
                )
            } catch (e: Exception) {
                _tileDownloadState.value = TileDownloadState(
                    isDownloading = false,
                    errorMessage = e.localizedMessage
                )
            }
        }
    }
}
