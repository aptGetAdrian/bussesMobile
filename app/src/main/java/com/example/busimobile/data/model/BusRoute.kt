package com.example.busimobile.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Represents a bus route with path coordinates.
 * Maps to data.Route in the backend.
 */
@JsonClass(generateAdapter = true)
data class BusRoute(
    @Json(name = "id") val id: Long,
    @Json(name = "line_id") val lineId: Long,
    @Json(name = "name") val name: String,
    @Json(name = "path") val path: List<List<Double>> = emptyList()
)

/**
 * Request body for finding shortest path between two locations.
 * Maps to data.PathLocation in the backend.
 */
@JsonClass(generateAdapter = true)
data class PathRequest(
    @Json(name = "location_latitude") val locationLatitude: Double,
    @Json(name = "location_longitude") val locationLongitude: Double,
    @Json(name = "destination_latitude") val destinationLatitude: Double,
    @Json(name = "destination_longitude") val destinationLongitude: Double
)
