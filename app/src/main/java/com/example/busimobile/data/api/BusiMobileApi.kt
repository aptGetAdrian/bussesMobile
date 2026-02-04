package com.example.busimobile.data.api

import com.example.busimobile.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface BusiMobileApi {

    // ==================== Stations ====================

    @GET("stations/list")
    suspend fun getAllStations(): Response<StationsResponse>

    @GET("stations/{stationId}")
    suspend fun getStationMetadata(@Path("stationId") stationId: Long): Response<StationMetadataResponse>

    @GET("stations/location/{stationId}")
    suspend fun getStationLocation(@Path("stationId") stationId: Long): Response<StationsResponse>

    @POST("stations/closeBy")
    suspend fun getNearbyStations(@Body location: LocationRequest): Response<StationsResponse>

    // ==================== Routes ====================

    @GET("routes/list")
    suspend fun getAllRoutes(): Response<RoutesResponse>

    @GET("routes/{lineId}")
    suspend fun getRouteByLineId(@Path("lineId") lineId: Long): Response<RouteResponse>

    @GET("routes/stations/{lineId}")
    suspend fun getStationsForRoute(@Path("lineId") lineId: Long): Response<StationsResponse>

    @GET("routes/active")
    suspend fun getActiveTripsCount(): Response<IntResponse>

    // ==================== Delays ====================

    @GET("delays/recent")
    suspend fun getRecentDelays(): Response<RecentDelaysResponse>

    @GET("delays/recent/line/{lineId}")
    suspend fun getRecentDelaysForLine(@Path("lineId") lineId: Long): Response<DelayEntriesResponse>

    @GET("delays/station/{stationId}")
    suspend fun getDelaysForStation(@Path("stationId") stationId: Long): Response<StationDelaysResponse>

    @GET("delays/average")
    suspend fun getAverageDelay(): Response<DoubleResponse>

    @GET("delays/average/{lineId}")
    suspend fun getAverageDelayForLine(@Path("lineId") lineId: Long): Response<LineAverageDelayResponse>

    @GET("delays/lines/number")
    suspend fun getDelayCountPerLine(): Response<DelayCountsResponse>

    @GET("delays/user/{userId}")
    suspend fun getDelaysForUser(@Path("userId") userId: Long): Response<UserDelaysResponse>

    @POST("delays")
    suspend fun createDelay(@Body request: CreateDelayRequest): Response<Unit>

    // ==================== Navigation ====================

    @POST("show/shortest")
    suspend fun findShortestPath(@Body pathRequest: PathRequest): Response<StationsResponse>

    // ==================== Authentication ====================

    @POST("authentication/register")
    suspend fun register(@Body request: RegisterRequest): Response<Unit>

    @POST("authentication/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginDataResponse>

}
