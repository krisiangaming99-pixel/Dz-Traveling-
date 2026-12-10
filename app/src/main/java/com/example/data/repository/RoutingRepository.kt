package com.example.data.repository

import com.example.data.local.GuelmaCatalog
import com.example.data.local.SavedRouteDao
import com.example.data.local.SavedRouteEntity
import com.example.data.remote.OsrmApiService
import com.example.data.remote.OsrmStepDto
import com.example.model.ActiveRoute
import com.example.model.GuelmaPlace
import com.example.model.InterWilayaCorridor
import com.example.model.InterWilayaStop
import com.example.model.LatLngPoint
import com.example.model.RoadSafetyAlert
import com.example.model.RouteStep
import com.example.model.TravelMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

class RoutingRepository(
    private val savedRouteDao: SavedRouteDao,
    private val osrmApi: OsrmApiService = OsrmApiService.create()
) {
    private val json = Json { ignoreUnknownKeys = true }

    val savedRoutes: Flow<List<ActiveRoute>> = savedRouteDao.observeAllRoutes().map { entities ->
        entities.map { it.toActiveRoute() }
    }

    suspend fun computeRouteToPlace(
        origin: LatLngPoint,
        place: GuelmaPlace,
        travelMode: TravelMode,
        offlineOnly: Boolean
    ): ActiveRoute = withContext(Dispatchers.IO) {
        if (!offlineOnly) {
            val remote = fetchOsrmRoute(
                destinationId = place.id,
                titleAr = place.nameAr,
                titleDz = place.nameDz,
                titleFr = place.nameFr,
                origin = origin,
                destination = place.point,
                travelMode = travelMode,
                roadSummary = place.roadCode,
                roadConditionAr = place.roadConditionAr,
                roadConditionDz = place.roadConditionDz,
                roadConditionFr = place.roadConditionFr,
                alerts = place.alerts,
                stops = emptyList()
            )
            if (remote != null) return@withContext remote
        }

        // Check Room offline cache next
        val cached = savedRouteDao.getRouteForDestination(place.id, travelMode.name)
        if (cached != null) {
            return@withContext cached.toActiveRoute().copy(isFromOfflineCache = true)
        }

        // Deterministic geographic fallback when offline & not yet cached
        val directKm = haversineKm(origin, place.point) * 1.28
        val speedKmh = if (travelMode == TravelMode.WALKING) 4.5 else if (place.roadCode == "CW162") 34.0 else 58.0
        val etaMin = ((directKm / speedKmh) * 60.0).roundToInt().coerceAtLeast(3)
        val midPoint = LatLngPoint(
            (origin.latitude + place.point.latitude) / 2.0,
            (origin.longitude + place.point.longitude) / 2.0
        )

        ActiveRoute(
            id = "${place.id}_${travelMode.name}",
            destinationId = place.id,
            titleAr = place.nameAr,
            titleDz = place.nameDz,
            titleFr = place.nameFr,
            origin = origin,
            destination = place.point,
            travelMode = travelMode,
            distanceKm = (directKm * 10).roundToInt() / 10.0,
            durationMinutes = etaMin,
            roadSummary = place.roadCode,
            roadConditionAr = place.roadConditionAr,
            roadConditionDz = place.roadConditionDz,
            roadConditionFr = place.roadConditionFr,
            isFromOfflineCache = true,
            polylinePoints = listOf(origin, midPoint, place.point),
            steps = listOf(
                RouteStep(
                    instructionAr = "اتجه نحو ${place.roadCode} باتجاه ${place.nameAr}",
                    instructionDz = "تبع طريق ${place.roadCode} جيهة ${place.nameDz}",
                    instructionFr = "Suivez ${place.roadCode} en direction de ${place.nameFr}",
                    distanceMeters = directKm * 1000.0,
                    durationSeconds = etaMin * 60.0,
                    location = origin
                ),
                RouteStep(
                    instructionAr = "الوصول إلى ${place.nameAr}",
                    instructionDz = "وصلت لـ ${place.nameDz}",
                    instructionFr = "Arrivée à ${place.nameFr}",
                    distanceMeters = 0.0,
                    durationSeconds = 0.0,
                    location = place.point
                )
            ),
            alerts = place.alerts
        )
    }

    suspend fun computeInterWilayaRoute(
        origin: LatLngPoint,
        corridor: InterWilayaCorridor,
        travelMode: TravelMode,
        offlineOnly: Boolean
    ): ActiveRoute = withContext(Dispatchers.IO) {
        if (!offlineOnly) {
            val remote = fetchOsrmRoute(
                destinationId = corridor.id,
                titleAr = corridor.nameAr,
                titleDz = corridor.nameDz,
                titleFr = corridor.nameFr,
                origin = origin,
                destination = corridor.destinationPoint,
                travelMode = travelMode,
                roadSummary = corridor.roadBadge,
                roadConditionAr = corridor.conditionAr,
                roadConditionDz = corridor.conditionDz,
                roadConditionFr = corridor.conditionFr,
                alerts = corridor.alerts,
                stops = corridor.stops
            )
            if (remote != null) return@withContext remote
        }

        val cached = savedRouteDao.getRouteForDestination(corridor.id, travelMode.name)
        if (cached != null) {
            return@withContext cached.toActiveRoute().copy(isFromOfflineCache = true)
        }

        val points = listOf(origin) + corridor.fallbackWaypoints.drop(1)
        val etaMin = if (travelMode == TravelMode.WALKING) {
            (corridor.distanceKm / 4.5 * 60.0).roundToInt()
        } else {
            corridor.durationMinutes
        }

        ActiveRoute(
            id = "${corridor.id}_${travelMode.name}",
            destinationId = corridor.id,
            titleAr = corridor.nameAr,
            titleDz = corridor.nameDz,
            titleFr = corridor.nameFr,
            origin = origin,
            destination = corridor.destinationPoint,
            travelMode = travelMode,
            distanceKm = corridor.distanceKm.toDouble(),
            durationMinutes = etaMin,
            roadSummary = corridor.roadBadge,
            roadConditionAr = corridor.conditionAr,
            roadConditionDz = corridor.conditionDz,
            roadConditionFr = corridor.conditionFr,
            isFromOfflineCache = true,
            polylinePoints = points,
            steps = buildCorridorFallbackSteps(corridor),
            alerts = corridor.alerts,
            stops = corridor.stops
        )
    }

    suspend fun saveRouteOffline(route: ActiveRoute) {
        withContext(Dispatchers.IO) {
            savedRouteDao.upsertRoute(route.toEntity())
        }
    }

    suspend fun deleteSavedRoute(routeId: String) {
        withContext(Dispatchers.IO) {
            savedRouteDao.deleteRouteById(routeId)
        }
    }

    private suspend fun fetchOsrmRoute(
        destinationId: String,
        titleAr: String,
        titleDz: String,
        titleFr: String,
        origin: LatLngPoint,
        destination: LatLngPoint,
        travelMode: TravelMode,
        roadSummary: String,
        roadConditionAr: String,
        roadConditionDz: String,
        roadConditionFr: String,
        alerts: List<RoadSafetyAlert>,
        stops: List<InterWilayaStop>
    ): ActiveRoute? {
        return try {
            val coords = String.format(
                Locale.US,
                "%.5f,%.5f;%.5f,%.5f",
                origin.longitude,
                origin.latitude,
                destination.longitude,
                destination.latitude
            )
            val response = osrmApi.getRoute(
                profile = travelMode.osrmProfile,
                coordinates = coords
            )
            val best = response.routes.firstOrNull() ?: return null
            val polyline = best.geometry?.coordinates?.mapNotNull { pair ->
                if (pair.size >= 2) LatLngPoint(pair[1], pair[0]) else null
            }.orEmpty().ifEmpty { listOf(origin, destination) }

            val steps = best.legs.firstOrNull()?.steps?.map { it.toRouteStep() }.orEmpty()
            val distanceKm = ((best.distance / 1000.0) * 10.0).roundToInt() / 10.0
            val durationMinutes = (best.duration / 60.0).roundToInt().coerceAtLeast(1)

            ActiveRoute(
                id = "${destinationId}_${travelMode.name}",
                destinationId = destinationId,
                titleAr = titleAr,
                titleDz = titleDz,
                titleFr = titleFr,
                origin = origin,
                destination = destination,
                travelMode = travelMode,
                distanceKm = distanceKm,
                durationMinutes = durationMinutes,
                roadSummary = roadSummary,
                roadConditionAr = roadConditionAr,
                roadConditionDz = roadConditionDz,
                roadConditionFr = roadConditionFr,
                isFromOfflineCache = false,
                polylinePoints = polyline,
                steps = steps,
                alerts = alerts,
                stops = stops
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun buildCorridorFallbackSteps(corridor: InterWilayaCorridor): List<RouteStep> {
        val list = mutableListOf<RouteStep>()
        list += RouteStep(
            instructionAr = "الانطلاق من قالمة عبر ${corridor.roadBadge}",
            instructionDz = "ديماري من قالمة على ${corridor.roadBadge}",
            instructionFr = "Départ de Guelma via ${corridor.roadBadge}",
            distanceMeters = 5000.0,
            durationSeconds = 300.0,
            location = GuelmaCatalog.GUELMA_CENTER
        )
        corridor.stops.forEach { stop ->
            list += RouteStep(
                instructionAr = "المرور بـ ${stop.nameAr} (${stop.serviceTypeAr})",
                instructionDz = "تفوت على ${stop.nameAr} (${stop.serviceTypeAr})",
                instructionFr = "Passage par ${stop.nameFr} (${stop.serviceTypeFr})",
                distanceMeters = stop.kmFromGuelma * 1000.0,
                durationSeconds = stop.kmFromGuelma * 55.0,
                location = stop.point
            )
        }
        list += RouteStep(
            instructionAr = "الوصول إلى ${corridor.nameAr}",
            instructionDz = "وصلت لـ ${corridor.nameDz}",
            instructionFr = "Arrivée : ${corridor.nameFr}",
            distanceMeters = 0.0,
            durationSeconds = 0.0,
            location = corridor.destinationPoint
        )
        return list
    }

    private fun OsrmStepDto.toRouteStep(): RouteStep {
        val type = maneuver?.type ?: "continue"
        val modifier = maneuver?.modifier ?: ""
        val roadName = name?.takeIf { it.isNotBlank() } ?: ""
        val loc = maneuver?.location?.takeIf { it.size >= 2 }?.let {
            LatLngPoint(it[1], it[0])
        } ?: GuelmaCatalog.GUELMA_CENTER

        val (dirAr, dirDz, dirFr) = when {
            type == "arrive" -> Triple("الوصول إلى الوجهة", "وصلت للبلاصة", "Arrivée à destination")
            type == "depart" -> Triple("انطلق على الطريق", "ديماري فهاد الطريق", "Départ sur l'itinéraire")
            type == "roundabout" || type == "rotary" -> Triple("ادخل الدوار ثم تابع", "ادخل فالرومبوان وكمل", "Prenez le rond-point")
            modifier.contains("left") -> Triple("انعطف يساراً", "دور على اليسار", "Tournez à gauche")
            modifier.contains("right") -> Triple("انعطف يميناً", "دور على اليمين", "Tournez à droite")
            modifier.contains("uturn") -> Triple("قم بالاستدارة", "دور دومي تور", "Faites demi-tour")
            else -> Triple("واصل السير للأمام", "كمل قبالة", "Continuez tout droit")
        }

        val roadSuffix = if (roadName.isNotEmpty()) " — $roadName" else ""
        return RouteStep(
            instructionAr = "$dirAr$roadSuffix",
            instructionDz = "$dirDz$roadSuffix",
            instructionFr = "$dirFr$roadSuffix",
            distanceMeters = distance,
            durationSeconds = duration,
            location = loc
        )
    }

    private fun ActiveRoute.toEntity(): SavedRouteEntity = SavedRouteEntity(
        id = id,
        destinationId = destinationId,
        titleAr = titleAr,
        titleDz = titleDz,
        titleFr = titleFr,
        originLat = origin.latitude,
        originLon = origin.longitude,
        destLat = destination.latitude,
        destLon = destination.longitude,
        travelMode = travelMode.name,
        distanceKm = distanceKm,
        durationMinutes = durationMinutes,
        roadSummary = roadSummary,
        roadConditionAr = roadConditionAr,
        roadConditionDz = roadConditionDz,
        roadConditionFr = roadConditionFr,
        polylineJson = json.encodeToString(polylinePoints),
        stepsJson = json.encodeToString(steps),
        alertsJson = json.encodeToString(alerts),
        stopsJson = json.encodeToString(stops),
        savedAtMillis = savedAtMillis
    )

    private fun SavedRouteEntity.toActiveRoute(): ActiveRoute {
        val points = runCatching { json.decodeFromString<List<LatLngPoint>>(polylineJson) }.getOrDefault(
            listOf(LatLngPoint(originLat, originLon), LatLngPoint(destLat, destLon))
        )
        val decodedSteps = runCatching { json.decodeFromString<List<RouteStep>>(stepsJson) }.getOrDefault(emptyList())
        val decodedAlerts = runCatching { json.decodeFromString<List<RoadSafetyAlert>>(alertsJson) }.getOrDefault(emptyList())
        val decodedStops = runCatching { json.decodeFromString<List<InterWilayaStop>>(stopsJson) }.getOrDefault(emptyList())
        val mode = TravelMode.entries.firstOrNull { it.name == travelMode } ?: TravelMode.DRIVING

        return ActiveRoute(
            id = id,
            destinationId = destinationId,
            titleAr = titleAr,
            titleDz = titleDz,
            titleFr = titleFr,
            origin = LatLngPoint(originLat, originLon),
            destination = LatLngPoint(destLat, destLon),
            travelMode = mode,
            distanceKm = distanceKm,
            durationMinutes = durationMinutes,
            roadSummary = roadSummary,
            roadConditionAr = roadConditionAr,
            roadConditionDz = roadConditionDz,
            roadConditionFr = roadConditionFr,
            isFromOfflineCache = true,
            polylinePoints = points,
            steps = decodedSteps,
            alerts = decodedAlerts,
            stops = decodedStops,
            savedAtMillis = savedAtMillis
        )
    }

    companion object {
        fun haversineKm(a: LatLngPoint, b: LatLngPoint): Double {
            val r = 6371.0
            val dLat = Math.toRadians(b.latitude - a.latitude)
            val dLon = Math.toRadians(b.longitude - a.longitude)
            val lat1 = Math.toRadians(a.latitude)
            val lat2 = Math.toRadians(b.latitude)
            val h = sin(dLat / 2) * sin(dLat / 2) +
                cos(lat1) * cos(lat2) * sin(dLon / 2) * sin(dLon / 2)
            return 2 * r * atan2(sqrt(h), sqrt(1 - h))
        }
    }
}
