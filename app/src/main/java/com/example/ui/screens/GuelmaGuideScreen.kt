package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.GuelmaCatalog
import com.example.data.repository.RoutingRepository
import com.example.model.AppLanguage
import com.example.model.GuelmaPlace
import com.example.model.LatLngPoint
import com.example.model.PlaceCategory
import com.example.model.UiStrings
import kotlin.math.roundToInt

@Composable
fun GuelmaGuideScreen(
    strings: UiStrings,
    language: AppLanguage,
    currentOrigin: LatLngPoint,
    mountainAlertsEnabled: Boolean,
    onNavigateToPlace: (GuelmaPlace) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<PlaceCategory?>(null) }

    val featuredPlaces = remember {
        GuelmaCatalog.places.filter { it.imageKey != null }
    }

    val filteredPlaces = remember(query, selectedCategory, language) {
        GuelmaCatalog.places.filter { place ->
            val matchesCat = selectedCategory == null || place.category == selectedCategory
            val q = query.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                place.nameAr.lowercase().contains(q) ||
                place.nameDz.lowercase().contains(q) ||
                place.nameFr.lowercase().contains(q) ||
                place.communeAr.lowercase().contains(q) ||
                place.roadCode.lowercase().contains(q)
            matchesCat && matchesQuery
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = strings.guelmaGuideTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = strings.guelmaGuideSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Hero Featured Destinations Carousel
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(featuredPlaces, key = { "hero_${it.id}" }) { place ->
                        val resId = placeDrawableRes(place.imageKey)
                        Card(
                            onClick = { onNavigateToPlace(place) },
                            shape = RoundedCornerShape(22.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                            modifier = Modifier
                                .width(270.dp)
                                .height(165.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                if (resId != null) {
                                    Image(
                                        painter = painterResource(id = resId),
                                        contentDescription = place.name(language),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    RoadBadgePill(code = place.roadCode)
                                    Text(
                                        text = place.name(language),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(strings.searchPlaceholder) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guelma_search_input")
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text(strings.allCategories) }
                    )
                    FilterChip(
                        selected = selectedCategory == PlaceCategory.THERMAL_SPRING,
                        onClick = { selectedCategory = PlaceCategory.THERMAL_SPRING },
                        label = { Text(strings.catThermal) }
                    )
                    FilterChip(
                        selected = selectedCategory == PlaceCategory.MOUNTAIN_NATURE,
                        onClick = { selectedCategory = PlaceCategory.MOUNTAIN_NATURE },
                        label = { Text(strings.catMountain) }
                    )
                    FilterChip(
                        selected = selectedCategory == PlaceCategory.TRANSPORT_HUB,
                        onClick = { selectedCategory = PlaceCategory.TRANSPORT_HUB },
                        label = { Text(strings.catTransport) }
                    )
                    FilterChip(
                        selected = selectedCategory == PlaceCategory.MUNICIPALITY_NEIGHBORHOOD,
                        onClick = { selectedCategory = PlaceCategory.MUNICIPALITY_NEIGHBORHOOD },
                        label = { Text(strings.catMunicipalities) }
                    )
                    FilterChip(
                        selected = selectedCategory == PlaceCategory.SERVICES_HEALTH,
                        onClick = { selectedCategory = PlaceCategory.SERVICES_HEALTH },
                        label = { Text(strings.catServices) }
                    )
                }
            }

            items(filteredPlaces, key = { it.id }) { place ->
                val distKm = ((RoutingRepository.haversineKm(currentOrigin, place.point) * 1.25) * 10).roundToInt() / 10.0
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guelma_place_${place.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = categoryIcon(place.category),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = place.name(language),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = place.subtitle(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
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
                                    text = "~$distKm ${strings.distanceKm}",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = strings.elevationLabel(place.elevationMeters),
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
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
                            onClick = { onNavigateToPlace(place) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Directions, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.routeToHere, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}
