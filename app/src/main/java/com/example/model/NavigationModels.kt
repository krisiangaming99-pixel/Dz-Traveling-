package com.example.model

import kotlinx.serialization.Serializable

@Serializable
data class LatLngPoint(
    val latitude: Double,
    val longitude: Double
)

enum class PlaceCategory {
    THERMAL_SPRING,
    MOUNTAIN_NATURE,
    TRANSPORT_HUB,
    MUNICIPALITY_NEIGHBORHOOD,
    SERVICES_HEALTH
}

enum class TravelMode(val osrmProfile: String) {
    DRIVING("driving"),
    WALKING("foot")
}

enum class AlertSeverity {
    INFO,
    WARNING,
    CRITICAL
}

@Serializable
data class RoadSafetyAlert(
    val severity: AlertSeverity,
    val roadCode: String,
    val titleAr: String,
    val titleDz: String,
    val titleFr: String,
    val detailAr: String,
    val detailDz: String,
    val detailFr: String
) {
    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> titleAr
        AppLanguage.DZ -> titleDz
        AppLanguage.FR -> titleFr
    }

    fun detail(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> detailAr
        AppLanguage.DZ -> detailDz
        AppLanguage.FR -> detailFr
    }
}

data class GuelmaPlace(
    val id: String,
    val nameAr: String,
    val nameDz: String,
    val nameFr: String,
    val subtitleAr: String,
    val subtitleDz: String,
    val subtitleFr: String,
    val communeAr: String,
    val communeFr: String,
    val roadCode: String,
    val category: PlaceCategory,
    val point: LatLngPoint,
    val elevationMeters: Int,
    val roadConditionAr: String,
    val roadConditionDz: String,
    val roadConditionFr: String,
    val alerts: List<RoadSafetyAlert> = emptyList(),
    val imageKey: String? = null
) {
    fun name(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> nameAr
        AppLanguage.DZ -> nameDz
        AppLanguage.FR -> nameFr
    }

    fun subtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> subtitleAr
        AppLanguage.DZ -> subtitleDz
        AppLanguage.FR -> subtitleFr
    }

    fun roadCondition(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> roadConditionAr
        AppLanguage.DZ -> roadConditionDz
        AppLanguage.FR -> roadConditionFr
    }
}

@Serializable
data class InterWilayaStop(
    val nameAr: String,
    val nameFr: String,
    val serviceTypeAr: String,
    val serviceTypeFr: String,
    val kmFromGuelma: Int,
    val point: LatLngPoint
)

data class InterWilayaCorridor(
    val id: String,
    val wilayaCode: String,
    val nameAr: String,
    val nameDz: String,
    val nameFr: String,
    val roadBadge: String,
    val isHighway: Boolean,
    val distanceKm: Int,
    val durationMinutes: Int,
    val destinationPoint: LatLngPoint,
    val conditionAr: String,
    val conditionDz: String,
    val conditionFr: String,
    val alerts: List<RoadSafetyAlert>,
    val stops: List<InterWilayaStop>,
    val fallbackWaypoints: List<LatLngPoint>
) {
    fun name(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> nameAr
        AppLanguage.DZ -> nameDz
        AppLanguage.FR -> nameFr
    }

    fun condition(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> conditionAr
        AppLanguage.DZ -> conditionDz
        AppLanguage.FR -> conditionFr
    }
}

@Serializable
data class RouteStep(
    val instructionAr: String,
    val instructionDz: String,
    val instructionFr: String,
    val distanceMeters: Double,
    val durationSeconds: Double,
    val location: LatLngPoint
) {
    fun instruction(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> instructionAr
        AppLanguage.DZ -> instructionDz
        AppLanguage.FR -> instructionFr
    }
}

data class ActiveRoute(
    val id: String,
    val destinationId: String,
    val titleAr: String,
    val titleDz: String,
    val titleFr: String,
    val origin: LatLngPoint,
    val destination: LatLngPoint,
    val travelMode: TravelMode,
    val distanceKm: Double,
    val durationMinutes: Int,
    val roadSummary: String,
    val roadConditionAr: String,
    val roadConditionDz: String,
    val roadConditionFr: String,
    val isFromOfflineCache: Boolean,
    val polylinePoints: List<LatLngPoint>,
    val steps: List<RouteStep>,
    val alerts: List<RoadSafetyAlert>,
    val stops: List<InterWilayaStop> = emptyList(),
    val savedAtMillis: Long = System.currentTimeMillis()
) {
    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> titleAr
        AppLanguage.DZ -> titleDz
        AppLanguage.FR -> titleFr
    }

    fun roadCondition(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> roadConditionAr
        AppLanguage.DZ -> roadConditionDz
        AppLanguage.FR -> roadConditionFr
    }
}

enum class GpsStatus {
    PERMISSION_REQUIRED,
    SEARCHING,
    ACTIVE,
    UNAVAILABLE
}

data class GpsState(
    val status: GpsStatus = GpsStatus.PERMISSION_REQUIRED,
    val point: LatLngPoint? = null,
    val accuracyMeters: Float? = null,
    val speedKmh: Float = 0f,
    val bearing: Float = 0f,
    val timestampMillis: Long = 0L
)
