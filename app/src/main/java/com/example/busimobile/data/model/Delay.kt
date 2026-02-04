package com.example.busimobile.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * SQL nullable Int64 wrapper from Go backend.
 */
@JsonClass(generateAdapter = true)
data class NullableInt64(
    @Json(name = "Int64") val value: Long = 0,
    @Json(name = "Valid") val valid: Boolean = false
)

/**
 * SQL nullable String wrapper from Go backend.
 */
@JsonClass(generateAdapter = true)
data class NullableString(
    @Json(name = "String") val value: String = "",
    @Json(name = "Valid") val valid: Boolean = false
)

/**
 * Delay at a station.
 * Maps to data.APIDelay in the backend.
 */
@JsonClass(generateAdapter = true)
data class Delay(
    @Json(name = "ID") val id: Long,
    @Json(name = "LineID") val lineId: Long,
    @Json(name = "LineCode") val lineCode: String? = null,
    @Json(name = "UserID") val userId: NullableInt64? = null,
    @Json(name = "Username") val username: NullableString? = null,
    @Json(name = "DelayMin") val delayMinutes: Int,
    @Json(name = "Date") val date: String
) {
    fun getUserIdValue(): Long? = if (userId?.valid == true) userId.value else null
    fun getUsernameValue(): String? = if (username?.valid == true) username.value else null
}

/**
 * Delay entry for a specific line.
 * Maps to data.APIDelayEntry in the backend.
 */
@JsonClass(generateAdapter = true)
data class DelayEntry(
    @Json(name = "ID") val id: Long,
    @Json(name = "StopID") val stopId: Long,
    @Json(name = "StopName") val stopName: String? = null,
    @Json(name = "UserID") val userId: NullableInt64? = null,
    @Json(name = "Username") val username: NullableString? = null,
    @Json(name = "DelayMin") val delayMinutes: Int,
    @Json(name = "Date") val date: String
) {
    fun getUserIdValue(): Long? = if (userId?.valid == true) userId.value else null
    fun getUsernameValue(): String? = if (username?.valid == true) username.value else null
}

/**
 * Most recent delay with full info.
 * Maps to data.APIMostRecentDelay in the backend.
 */
@JsonClass(generateAdapter = true)
data class RecentDelay(
    @Json(name = "ID") val id: Long,
    @Json(name = "LineID") val lineId: Long,
    @Json(name = "LineCode") val lineCode: String? = null,
    @Json(name = "StopID") val stopId: Long,
    @Json(name = "StopName") val stopName: String? = null,
    @Json(name = "UserID") val userId: NullableInt64? = null,
    @Json(name = "Username") val username: NullableString? = null,
    @Json(name = "DelayMin") val delayMinutes: Int,
    @Json(name = "Date") val date: String
) {
    fun getUserIdValue(): Long? = if (userId?.valid == true) userId.value else null
    fun getUsernameValue(): String? = if (username?.valid == true) username.value else null
}

/**
 * User's reported delay.
 * Maps to data.APIUserDelay in the backend.
 */
@JsonClass(generateAdapter = true)
data class UserDelay(
    @Json(name = "ID") val id: Long,
    @Json(name = "LineID") val lineId: Long,
    @Json(name = "LineCode") val lineCode: String? = null,
    @Json(name = "StopID") val stopId: Long,
    @Json(name = "StopName") val stopName: String? = null,
    @Json(name = "DelayMin") val delayMinutes: Int,
    @Json(name = "Date") val date: String
)

/**
 * Average delay for a line.
 * Maps to data.APILineAverageDelay in the backend.
 */
@JsonClass(generateAdapter = true)
data class LineAverageDelay(
    @Json(name = "LineID") val lineId: Long,
    @Json(name = "LineCode") val lineCode: String? = null,
    @Json(name = "AvgDelayMins") val avgDelayMinutes: Double
)

/**
 * Delay count per line.
 * Maps to data.APILineDelayCount in the backend.
 */
@JsonClass(generateAdapter = true)
data class LineDelayCount(
    @Json(name = "LineID") val lineId: Long,
    @Json(name = "LineCode") val lineCode: String? = null,
    @Json(name = "DelayCount") val delayCount: Int
)

/**
 * Request body for creating a new delay report.
 */
@JsonClass(generateAdapter = true)
data class CreateDelayRequest(
    @Json(name = "line_id") val lineId: Long,
    @Json(name = "stop_id") val stopId: Long,
    @Json(name = "delay_min") val delayMinutes: Int,
    @Json(name = "did_not_arrive") val didNotArrive: Boolean = false
)
