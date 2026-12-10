package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.local.GuelmaCatalog
import com.example.model.ActiveRoute
import com.example.model.AppLanguage
import com.example.model.GpsState
import com.example.model.GuelmaPlace
import com.example.model.LatLngPoint
import com.example.model.PlaceCategory
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

@Composable
fun OsmMapView(
    places: List<GuelmaPlace>,
    gpsState: GpsState,
    activeRoute: ActiveRoute?,
    selectedPlace: GuelmaPlace?,
    focusPoint: LatLngPoint?,
    offlineMode: Boolean,
    language: AppLanguage,
    onPlaceSelected: (GuelmaPlace) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            isTilesScaledToDpi = true
            minZoomLevel = 6.0
            maxZoomLevel = 18.5
            controller.setZoom(12.2)
            controller.setCenter(
                GeoPoint(
                    GuelmaCatalog.GUELMA_CENTER.latitude,
                    GuelmaCatalog.GUELMA_CENTER.longitude
                )
            )
        }
    }

    var lastFocusedPoint by remember { mutableStateOf<LatLngPoint?>(null) }
    var lastRouteId by remember { mutableStateOf<String?>(null) }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { map ->
            map.setUseDataConnection(!offlineMode)
            map.overlays.clear()

            // 1. Route Polyline & Service Stops if active
            if (activeRoute != null && activeRoute.polylinePoints.size >= 2) {
                val geoPoints = activeRoute.polylinePoints.map { GeoPoint(it.latitude, it.longitude) }
                val borderLine = Polyline(map).apply {
                    setPoints(geoPoints)
                    outlinePaint.color = Color.parseColor("#062E2B")
                    outlinePaint.strokeWidth = 18f
                    outlinePaint.strokeCap = Paint.Cap.ROUND
                    outlinePaint.strokeJoin = Paint.Join.ROUND
                }
                val mainLine = Polyline(map).apply {
                    setPoints(geoPoints)
                    outlinePaint.color = if (activeRoute.isFromOfflineCache) {
                        Color.parseColor("#D97706")
                    } else {
                        Color.parseColor("#0D9488")
                    }
                    outlinePaint.strokeWidth = 11f
                    outlinePaint.strokeCap = Paint.Cap.ROUND
                    outlinePaint.strokeJoin = Paint.Join.ROUND
                }
                map.overlays.add(borderLine)
                map.overlays.add(mainLine)

                // Stops along inter-wilaya routes
                activeRoute.stops.forEach { stop ->
                    val stopMarker = Marker(map).apply {
                        position = GeoPoint(stop.point.latitude, stop.point.longitude)
                        title = if (language == AppLanguage.FR) stop.nameFr else stop.nameAr
                        snippet = if (language == AppLanguage.FR) stop.serviceTypeFr else stop.serviceTypeAr
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        icon = createCircleMarkerDrawable(
                            context = context,
                            fillColor = Color.parseColor("#1D4ED8"),
                            strokeColor = Color.WHITE,
                            radiusDp = 7f
                        )
                    }
                    map.overlays.add(stopMarker)
                }

                // Destination marker when inter-wilaya destination isn't in GuelmaCatalog
                if (selectedPlace == null) {
                    val destMarker = Marker(map).apply {
                        position = GeoPoint(activeRoute.destination.latitude, activeRoute.destination.longitude)
                        title = activeRoute.title(language)
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        icon = createCircleMarkerDrawable(
                            context = context,
                            fillColor = Color.parseColor("#DC2626"),
                            strokeColor = Color.WHITE,
                            radiusDp = 12f
                        )
                    }
                    map.overlays.add(destMarker)
                }

                if (lastRouteId != activeRoute.id) {
                    lastRouteId = activeRoute.id
                    runCatching {
                        val box = BoundingBox.fromGeoPoints(geoPoints)
                        map.post {
                            map.zoomToBoundingBox(box, true, 120)
                        }
                    }
                }
            } else {
                lastRouteId = null
            }

            // 2. Guelma Place Markers
            places.forEach { place ->
                val isSelected = selectedPlace?.id == place.id || activeRoute?.destinationId == place.id
                val pinColor = when {
                    isSelected -> Color.parseColor("#DC2626")
                    place.category == PlaceCategory.THERMAL_SPRING -> Color.parseColor("#D97706")
                    place.category == PlaceCategory.MOUNTAIN_NATURE -> Color.parseColor("#15803D")
                    place.category == PlaceCategory.TRANSPORT_HUB -> Color.parseColor("#1D4ED8")
                    place.category == PlaceCategory.SERVICES_HEALTH -> Color.parseColor("#B91C1C")
                    else -> Color.parseColor("#0D4F4B")
                }
                val marker = Marker(map).apply {
                    position = GeoPoint(place.point.latitude, place.point.longitude)
                    title = place.name(language)
                    snippet = "${place.roadCode} • ${place.subtitle(language)}"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    icon = createCircleMarkerDrawable(
                        context = context,
                        fillColor = pinColor,
                        strokeColor = Color.WHITE,
                        radiusDp = if (isSelected) 13f else 9f
                    )
                    setOnMarkerClickListener { _, _ ->
                        onPlaceSelected(place)
                        true
                    }
                }
                map.overlays.add(marker)
            }

            // 3. Live GPS Marker
            gpsState.point?.let { gpsPoint ->
                val gpsMarker = Marker(map).apply {
                    position = GeoPoint(gpsPoint.latitude, gpsPoint.longitude)
                    title = if (language == AppLanguage.FR) "Votre position GPS" else "موقعك الحالي (GPS)"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    icon = createGpsPulseDrawable(context)
                }
                map.overlays.add(gpsMarker)
            }

            // 4. Camera focus when user selects a place or centers GPS
            if (focusPoint != null && focusPoint != lastFocusedPoint && activeRoute == null) {
                lastFocusedPoint = focusPoint
                map.controller.animateTo(
                    GeoPoint(focusPoint.latitude, focusPoint.longitude),
                    13.8,
                    600L
                )
            }

            map.invalidate()
        }
    )
}

private fun createCircleMarkerDrawable(
    context: android.content.Context,
    fillColor: Int,
    strokeColor: Int,
    radiusDp: Float
): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val radiusPx = radiusDp * density
    val strokePx = 2.5f * density
    val size = ((radiusPx + strokePx) * 2).toInt().coerceAtLeast(16)
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val center = size / 2f

    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = strokeColor
        style = Paint.Style.FILL
    }
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = fillColor
        style = Paint.Style.FILL
    }
    canvas.drawCircle(center, center, radiusPx + strokePx, strokePaint)
    canvas.drawCircle(center, center, radiusPx, fillPaint)
    return BitmapDrawable(context.resources, bitmap)
}

private fun createGpsPulseDrawable(context: android.content.Context): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val size = (34f * density).toInt()
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val center = size / 2f

    val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(65, 13, 148, 136)
        style = Paint.Style.FILL
    }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }
    val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0F766E")
        style = Paint.Style.FILL
    }

    canvas.drawCircle(center, center, size * 0.46f, haloPaint)
    canvas.drawCircle(center, center, size * 0.28f, borderPaint)
    canvas.drawCircle(center, center, size * 0.21f, corePaint)
    return BitmapDrawable(context.resources, bitmap)
}
