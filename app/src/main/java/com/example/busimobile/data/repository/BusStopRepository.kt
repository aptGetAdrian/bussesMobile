package com.example.busimobile.data.repository

import com.example.busimobile.data.api.ApiClient
import com.example.busimobile.data.model.BusStop
import com.example.busimobile.data.model.LocationRequest
import com.example.busimobile.data.model.StopMetadata
import com.example.busimobile.util.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class BusStopRepository {

    private val api = ApiClient.api

    fun getAllStops(): Flow<Resource<List<BusStop>>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.getAllStations()
            if (response.isSuccessful) {
                emit(Resource.Success(response.body()?.data ?: emptyList()))
            } else {
                emit(Resource.Error("Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Network error"))
        }
    }.flowOn(Dispatchers.IO)

    fun getStopById(stopId: Long): Flow<Resource<StopMetadata>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.getStationMetadata(stopId)
            if (response.isSuccessful) {
                response.body()?.data?.let {
                    emit(Resource.Success(it))
                } ?: emit(Resource.Error("Station not found"))
            } else {
                emit(Resource.Error("Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Network error"))
        }
    }.flowOn(Dispatchers.IO)

    fun getNearbyStops(
        latitude: Double,
        longitude: Double,
        radiusMeters: Int = 500
    ): Flow<Resource<List<BusStop>>> = flow {
        emit(Resource.Loading())
        try {
            val request = LocationRequest(latitude, longitude, radiusMeters)
            val response = api.getNearbyStations(request)
            if (response.isSuccessful) {
                emit(Resource.Success(response.body()?.data ?: emptyList()))
            } else {
                emit(Resource.Error("Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Network error"))
        }
    }.flowOn(Dispatchers.IO)
}
