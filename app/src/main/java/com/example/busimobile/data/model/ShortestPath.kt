package com.example.busimobile.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Occupancy record for a specific time.
 * Maps to data.OccupancyRecord in the backend.
 */
@JsonClass(generateAdapter = true)
data class OccupancyRecord(
    @Json(name = "date") val date: String,
    @Json(name = "time") val time: String,
    @Json(name = "occupancyLevel") val occupancyLevel: Int
)

/**
 * Average occupancy for a specific hour.
 * Maps to data.AvgOccupancyByHour in the backend.
 */
@JsonClass(generateAdapter = true)
data class AvgOccupancyByHour(
    @Json(name = "hourOfDay") val hourOfDay: Int,
    @Json(name = "avgOccupancy") val avgOccupancy: Double
)

/**
 * Average daily occupancy.
 * Maps to data.AvgDailyOccupancy in the backend.
 */
@JsonClass(generateAdapter = true)
data class AvgDailyOccupancy(
    @Json(name = "date") val date: String,
    @Json(name = "avgDailyOccupancy") val avgDailyOccupancy: Double
)
