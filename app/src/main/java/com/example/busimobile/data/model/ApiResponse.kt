package com.example.busimobile.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * API response wrapper for list of stations.
 */
@JsonClass(generateAdapter = true)
data class StationsResponse(
    @Json(name = "data") val data: List<BusStop>
)

/**
 * API response wrapper for station metadata.
 */
@JsonClass(generateAdapter = true)
data class StationMetadataResponse(
    @Json(name = "data") val data: StopMetadata
)

/**
 * API response wrapper for list of routes.
 */
@JsonClass(generateAdapter = true)
data class RoutesResponse(
    @Json(name = "data") val data: List<BusRoute>
)

/**
 * API response wrapper for single route.
 */
@JsonClass(generateAdapter = true)
data class RouteResponse(
    @Json(name = "data") val data: BusRoute
)

/**
 * API response wrapper for list of recent delays.
 */
@JsonClass(generateAdapter = true)
data class RecentDelaysResponse(
    @Json(name = "data") val data: List<RecentDelay>
)

/**
 * API response wrapper for list of delays at station.
 */
@JsonClass(generateAdapter = true)
data class StationDelaysResponse(
    @Json(name = "data") val data: List<Delay>
)

/**
 * API response wrapper for list of delay entries.
 */
@JsonClass(generateAdapter = true)
data class DelayEntriesResponse(
    @Json(name = "data") val data: List<DelayEntry>
)

/**
 * API response wrapper for line average delay.
 */
@JsonClass(generateAdapter = true)
data class LineAverageDelayResponse(
    @Json(name = "data") val data: LineAverageDelay
)

/**
 * API response wrapper for delay counts per line.
 */
@JsonClass(generateAdapter = true)
data class DelayCountsResponse(
    @Json(name = "data") val data: List<LineDelayCount>
)

/**
 * API response wrapper for user delays.
 */
@JsonClass(generateAdapter = true)
data class UserDelaysResponse(
    @Json(name = "data") val data: List<UserDelay>
)

/**
 * API response wrapper for integer value.
 */
@JsonClass(generateAdapter = true)
data class IntResponse(
    @Json(name = "data") val data: Int
)

/**
 * API response wrapper for double value.
 */
@JsonClass(generateAdapter = true)
data class DoubleResponse(
    @Json(name = "data") val data: Double
)

/**
 * Health check response.
 */
@JsonClass(generateAdapter = true)
data class HealthResponse(
    @Json(name = "status") val status: String,
    @Json(name = "env") val env: String? = null,
    @Json(name = "version") val version: String? = null
)

/**
 * Login response data.
 */
@JsonClass(generateAdapter = true)
data class LoginData(
    @Json(name = "token") val token: String
)

/**
 * API response wrapper for login.
 */
@JsonClass(generateAdapter = true)
data class LoginDataResponse(
    @Json(name = "data") val data: LoginData
)
