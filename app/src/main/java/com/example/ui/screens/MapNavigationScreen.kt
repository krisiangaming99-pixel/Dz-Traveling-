package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsNotFixed
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.GuelmaCatalog
import com.example.model.ActiveRoute
import com.example.model.AlertSeverity
import com.example.model.AppLanguage
import com.example.model.GpsState
import com.example.model.GpsStatus
import com.example.model.GuelmaPlace
import com.example.model.InterWilayaCorridor
import com.example.model.LatLngPoint
import com.example.model.PlaceCategory
import com.example.model.RoadSafetyAlert
import com.example.model.TravelMode
import com.example.model.UiStrings
import com.example.ui.components.OsmMapView
import kotlin.math.roundToInt

@Composable
fun MapNavigationScreen(
    strings: UiStrings,
    language: AppLanguage,
    gpsState: GpsState,
    activeRoute: ActiveRoute?,
    selectedPlace: GuelmaPlace?,
    focusPoint: LatLngPoint?,
    travelMode: TravelMode,
    offlineMode: Boolean,
    mountainAlertsEnabled: Boolean,
    isComputingRoute: Boolean,
    isNavigating: Boolean,
    currentStepIndex: Int,
    savedRouteIds: Set<String>,
    onRequestGpsPermission: () -> Unit,
    onCenterGps: () -> Unit,
    onShareLocation: () -> Unit,
    onSelectPlace: (GuelmaPlace) -> Unit,
    onRouteToPlace: (GuelmaPlace) -> Unit,
    onRouteToCorridor: (InterWilayaCorridor) -> Unit,
    onTravelModeChange: (TravelMode) -> Unit,
    onStartNavigation: () -> Unit,
    onStopNavigation: () -> Unit,
    onAdvanceStep: () -> Unit,
    onSaveRouteOffline: () -> Unit,
    onClearSelection: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<PlaceCategory?>(null) }

    val filteredPlaces = remember(selectedCategory) {
        if (selectedCategory == null) GuelmaCatalog.places
        else GuelmaCatalog.places.filter { it.category == selectedCategory }
    }

    val searchSuggestions = remember(searchText, language) {
        if (searchText.isBlank()) emptyList()
        else {
            val q = searchText.trim().lowercase()
            GuelmaCatalog.places.filter {
                it.nameAr.lowercase().contains(q) ||
                    it.nameDz.lowercase().contains(q) ||
                    it.nameFr.lowercase().contains(q) ||
                    it.communeAr.lowercase().contains(q) ||
                    it.roadCode.lowercase().contains(q)
            }.take(5)
        }
    }

    val corridorSuggestions = remember(searchText, language) {
        if (searchText.isBlank()) emptyList()
        else {
            val q = searchText.trim().lowercase()
            GuelmaCatalog.corridors.filter {
                it.nameAr.lowercase().contains(q) ||
                    it.nameFr.lowercase().contains(q) ||
                    it.roadBadge.lowercase().contains(q) ||
                    it.wilayaCode == q
            }.take(3)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        OsmMapView(
            places = filteredPlaces,
            gpsState = gpsState,
            activeRoute = activeRoute,
            selectedPlace = selectedPlace,
            focusPoint = focusPoint,
            offlineMode = offlineMode,
            language = language,
            onPlaceSelected = onSelectPlace,
            modifier = Modifier.fillMaxSize()
        )

        // Top Floating Search + Status Overlay
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isNavigating && activeRoute != null) {
                TurnByTurnTopBanner(
                    route = activeRoute,
                    stepIndex = currentStepIndex,
                    language = language,
                    strings = strings,
                    onAdvanceStep = onAdvanceStep,
                    onStopNavigation = onStopNavigation
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 6.dp,
                    tonalElevation = 4.dp,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
                ) {
                    Column {
                        OutlinedTextField(
                            value = searchText,
                            onValueChange = { searchText = it },
                            placeholder = {
                                Text(
                                    text = strings.searchPlaceholder,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Search, contentDescription = strings.searchPlaceholder)
                            },
                            trailingIcon = {
                                if (searchText.isNotEmpty()) {
                                    IconButton(onClick = { searchText = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("map_search_input")
                        )

                        AnimatedVisibility(visible = searchSuggestions.isNotEmpty() || corridorSuggestions.isNotEmpty()) {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 220.dp),
                                contentPadding = PaddingValues(bottom = 8.dp)
                            ) {
                                items(corridorSuggestions, key = { it.id }) { corridor ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                searchText = ""
                                                onRouteToCorridor(corridor)
                                            }
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Rounded.Navigation,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.tertiary
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = corridor.name(language),
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            Text(
                                                text = "${corridor.roadBadge} • ${corridor.distanceKm} ${strings.distanceKm}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                }
                                items(searchSuggestions, key = { it.id }) { place ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                searchText = ""
                                                onSelectPlace(place)
                                            }
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            categoryIcon(place.category),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = place.name(language),
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            Text(
                                                text = "${place.roadCode} • ${place.subtitle(language)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                }
                            }
                        }
                    }
                }

                // Category filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryMapChip(
                        label = strings.allCategories,
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null }
                    )
                    CategoryMapChip(
                        label = strings.catThermal,
                        selected = selectedCategory == PlaceCategory.THERMAL_SPRING,
                        onClick = { selectedCategory = PlaceCategory.THERMAL_SPRING }
                    )
                    CategoryMapChip(
                        label = strings.catMountain,
                        selected = selectedCategory == PlaceCategory.MOUNTAIN_NATURE,
                        onClick = { selectedCategory = PlaceCategory.MOUNTAIN_NATURE }
                    )
                    CategoryMapChip(
                        label = strings.catTransport,
                        selected = selectedCategory == PlaceCategory.TRANSPORT_HUB,
                        onClick = { selectedCategory = PlaceCategory.TRANSPORT_HUB }
                    )
                    CategoryMapChip(
                        label = strings.catMunicipalities,
                        selected = selectedCategory == PlaceCategory.MUNICIPALITY_NEIGHBORHOOD,
                        onClick = { selectedCategory = PlaceCategory.MUNICIPALITY_NEIGHBORHOOD }
                    )
                    CategoryMapChip(
                        label = strings.catServices,
                        selected = selectedCategory == PlaceCategory.SERVICES_HEALTH,
                        onClick = { selectedCategory = PlaceCategory.SERVICES_HEALTH }
                    )
                }
            }

            // GPS Status & Offline Mode Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GpsStatusPill(
                    gpsState = gpsState,
                    strings = strings,
                    onRequestPermission = onRequestGpsPermission
                )
                if (offlineMode) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Rounded.WifiOff,
                                contentDescription = strings.offlineModeBadge,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = strings.offlineModeBadge,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }
        }

        // Right-side Map Controls (GPS center & Share live location)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    end = 14.dp,
                    bottom = if (activeRoute != null || selectedPlace != null) 285.dp else 20.dp
                ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.End
        ) {
            SmallFloatingActionButton(
                onClick = onShareLocation,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("share_location_button")
            ) {
                Icon(Icons.Rounded.Share, contentDescription = strings.shareLiveLocation)
            }

            FloatingActionButton(
                onClick = {
                    if (gpsState.status == GpsStatus.PERMISSION_REQUIRED) {
                        onRequestGpsPermission()
                    } else {
                        onCenterGps()
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("center_gps_button")
            ) {
                Icon(Icons.Rounded.MyLocation, contentDescription = strings.centerOnGps)
            }
        }

        // Loading indicator when fetching OSRM route
        if (isComputingRoute) {
            Surface(
                modifier = Modifier.align(Alignment.Center),
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                    Text(
                        text = strings.gpsSearching,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Bottom Sheet Card for Active Route or Selected Place
        if (activeRoute != null) {
            ActiveRouteBottomCard(
                route = activeRoute,
                strings = strings,
                language = language,
                gpsState = gpsState,
                isNavigating = isNavigating,
                mountainAlertsEnabled = mountainAlertsEnabled,
                isSavedOffline = savedRouteIds.contains(activeRoute.id),
                onTravelModeChange = onTravelModeChange,
                onStartNavigation = onStartNavigation,
                onStopNavigation = onStopNavigation,
                onSaveOffline = onSaveRouteOffline,
                onClose = onClearSelection,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .padding(12.dp)
            )
        } else if (selectedPlace != null) {
            SelectedPlaceBottomCard(
                place = selectedPlace,
                strings = strings,
                language = language,
                mountainAlertsEnabled = mountainAlertsEnabled,
                onRouteClick = { onRouteToPlace(selectedPlace) },
                onClose = onClearSelection,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .padding(12.dp)
            )
        }
    }
}

@Composable
private fun CategoryMapChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text = label, style = MaterialTheme.typography.labelMedium) },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        )
    )
}

@Composable
private fun GpsStatusPill(
    gpsState: GpsState,
    strings: UiStrings,
    onRequestPermission: () -> Unit
) {
    val isActive = gpsState.status == GpsStatus.ACTIVE
    val isPermNeeded = gpsState.status == GpsStatus.PERMISSION_REQUIRED
    val bgColor = when {
        isActive -> Color(0xFFDCFCE7)
        isPermNeeded -> Color(0xFFFEF3C7)
        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
    }
    val fgColor = when {
        isActive -> Color(0xFF166534)
        isPermNeeded -> Color(0xFF92400E)
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = bgColor,
        shadowElevation = 3.dp,
        modifier = if (isPermNeeded) Modifier.clickable(onClick = onRequestPermission) else Modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (isActive) Icons.Rounded.GpsFixed else Icons.Rounded.GpsNotFixed,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(16.dp)
            )
            val labelText = when (gpsState.status) {
                GpsStatus.ACTIVE -> {
                    val acc = gpsState.accuracyMeters?.roundToInt()
                    if (acc != null) "${strings.gpsActive} (±${acc}m)" else strings.gpsActive
                }
                GpsStatus.PERMISSION_REQUIRED -> "${strings.gpsPermissionNeeded} • ${strings.gpsEnableAction}"
                GpsStatus.SEARCHING -> strings.previewGuelmaCenter
                GpsStatus.UNAVAILABLE -> strings.previewGuelmaCenter
            }
            Text(
                text = labelText,
                style = MaterialTheme.typography.labelMedium,
                color = fgColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TurnByTurnTopBanner(
    route: ActiveRoute,
    stepIndex: Int,
    language: AppLanguage,
    strings: UiStrings,
    onAdvanceStep: () -> Unit,
    onStopNavigation: () -> Unit
) {
    val currentStep = route.steps.getOrNull(stepIndex)
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        Icons.Rounded.Navigation,
                        contentDescription = null,
                        tint = Color(0xFFFCD34D),
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = strings.nextStep,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                    )
                }
                if (route.steps.isNotEmpty()) {
                    Text(
                        text = "${stepIndex + 1} / ${route.steps.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFFCD34D)
                    )
                }
            }

            Text(
                text = currentStep?.instruction(language) ?: route.title(language),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (route.steps.size > 1 && stepIndex < route.steps.lastIndex) {
                    FilledTonalButton(
                        onClick = onAdvanceStep,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("التالي • Next", style = MaterialTheme.typography.labelMedium)
                    }
                } else {
                    Spacer(Modifier.width(4.dp))
                }
                TextButton(
                    onClick = onStopNavigation,
                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFFEE2E2))
                ) {
                    Text(strings.stopNavigation, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun SelectedPlaceBottomCard(
    place: GuelmaPlace,
    strings: UiStrings,
    language: AppLanguage,
    mountainAlertsEnabled: Boolean,
    onRouteClick: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            placeDrawableRes(place.imageKey)?.let { resId ->
                Image(
                    painter = painterResource(id = resId),
                    contentDescription = place.name(language),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = place.name(language),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = place.subtitle(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoadBadgePill(code = place.roadCode)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = strings.elevationLabel(place.elevationMeters),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "${strings.roadConditionLabel}: ${place.roadCondition(language)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (mountainAlertsEnabled && place.alerts.isNotEmpty()) {
                RoadAlertCard(alert = place.alerts.first(), language = language)
            }

            Button(
                onClick = onRouteClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("route_to_place_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Directions, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.routeToHere, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ActiveRouteBottomCard(
    route: ActiveRoute,
    strings: UiStrings,
    language: AppLanguage,
    gpsState: GpsState,
    isNavigating: Boolean,
    mountainAlertsEnabled: Boolean,
    isSavedOffline: Boolean,
    onTravelModeChange: (TravelMode) -> Unit,
    onStartNavigation: () -> Unit,
    onStopNavigation: () -> Unit,
    onSaveOffline: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hours = route.durationMinutes / 60
    val mins = route.durationMinutes % 60

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = route.title(language),
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RoadBadgePill(code = route.roadSummary)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (route.isFromOfflineCache) {
                                MaterialTheme.colorScheme.tertiaryContainer
                            } else {
                                Color(0xFFDCFCE7)
                            }
                        ) {
                            Text(
                                text = if (route.isFromOfflineCache) strings.cachedRouteBadge else strings.liveRouteBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (route.isFromOfflineCache) {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                } else {
                                    Color(0xFF166534)
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            // Metrics + Travel Mode Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(
                            text = "${route.distanceKm} ${strings.distanceKm}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strings.etaHoursMin(hours, mins),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isNavigating && gpsState.status == GpsStatus.ACTIVE) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "${gpsState.speedKmh.roundToInt()} ${strings.speedUnit}",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = route.travelMode == TravelMode.DRIVING,
                        onClick = { onTravelModeChange(TravelMode.DRIVING) },
                        label = { Text(strings.driving, style = MaterialTheme.typography.labelSmall) },
                        leadingIcon = {
                            Icon(Icons.Rounded.DirectionsCar, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier.testTag("driving_mode_chip")
                    )
                    FilterChip(
                        selected = route.travelMode == TravelMode.WALKING,
                        onClick = { onTravelModeChange(TravelMode.WALKING) },
                        label = { Text(strings.walking, style = MaterialTheme.typography.labelSmall) },
                        leadingIcon = {
                            Icon(Icons.AutoMirrored.Rounded.DirectionsWalk, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier.testTag("walking_mode_chip")
                    )
                }
            }

            Text(
                text = "${strings.roadConditionLabel}: ${route.roadCondition(language)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (mountainAlertsEnabled && route.alerts.isNotEmpty()) {
                RoadAlertCard(alert = route.alerts.first(), language = language)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { if (isNavigating) onStopNavigation() else onStartNavigation() },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("start_navigation_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = if (isNavigating) {
                        ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    } else {
                        ButtonDefaults.buttonColors()
                    }
                ) {
                    Icon(Icons.Rounded.Navigation, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isNavigating) strings.stopNavigation else strings.startNavigation,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                FilledTonalButton(
                    onClick = onSaveOffline,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("save_route_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = if (isSavedOffline) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = strings.saveOffline
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isSavedOffline) strings.savedOffline else strings.saveOffline,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
fun RoadAlertCard(
    alert: RoadSafetyAlert,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val isCritical = alert.severity == AlertSeverity.CRITICAL
    val containerColor = if (isCritical) Color(0xFFFEE2E2) else Color(0xFFFEF3C7)
    val contentColor = if (isCritical) Color(0xFF991B1B) else Color(0xFF92400E)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = containerColor
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${alert.roadCode} • ${alert.title(language)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor
                )
                Text(
                    text = alert.detail(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
fun RoadBadgePill(code: String) {
    val isHighway = code.contains("A1")
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isHighway) Color(0xFFDBEAFE) else MaterialTheme.colorScheme.primaryContainer
    ) {
        Text(
            text = code,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (isHighway) Color(0xFF1E40AF) else MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

fun categoryIcon(category: PlaceCategory) = when (category) {
    PlaceCategory.THERMAL_SPRING -> Icons.Rounded.WaterDrop
    PlaceCategory.MOUNTAIN_NATURE -> Icons.Rounded.Terrain
    PlaceCategory.TRANSPORT_HUB -> Icons.Rounded.Train
    PlaceCategory.MUNICIPALITY_NEIGHBORHOOD -> Icons.Rounded.LocationCity
    PlaceCategory.SERVICES_HEALTH -> Icons.Rounded.LocalHospital
}

@DrawableRes
fun placeDrawableRes(imageKey: String?): Int? = when (imageKey) {
    "hammam_debagh" -> R.drawable.img_hammam_debagh
    "jebel_maouna" -> R.drawable.img_jebel_maouna
    "roman_theater" -> R.drawable.img_roman_theater
    else -> null
}
