package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_routes")
data class SavedRouteEntity(
    @PrimaryKey val id: String,
    val destinationId: String,
    val titleAr: String,
    val titleDz: String,
    val titleFr: String,
    val originLat: Double,
    val originLon: Double,
    val destLat: Double,
    val destLon: Double,
    val travelMode: String,
    val distanceKm: Double,
    val durationMinutes: Int,
    val roadSummary: String,
    val roadConditionAr: String,
    val roadConditionDz: String,
    val roadConditionFr: String,
    val polylineJson: String,
    val stepsJson: String,
    val alertsJson: String,
    val stopsJson: String,
    val savedAtMillis: Long
)
