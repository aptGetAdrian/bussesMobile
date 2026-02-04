package com.example.busimobile.data.repository

import com.example.busimobile.data.api.ApiClient
import com.example.busimobile.data.model.BusRoute
import com.example.busimobile.data.model.BusStop
import com.example.busimobile.data.model.PathRequest
import com.example.busimobile.util.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class BusRouteRepository {

    private val api = ApiClient.api

    fun getAllRoutes(): Flow<Resource<List<BusRoute>>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.getAllRoutes()
            if (response.isSuccessful) {
                emit(Resource.Success(response.body()?.data ?: emptyList()))
            } else {
                emit(Resource.Error("Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Network error"))
        }
    }.flowOn(Dispatchers.IO)

    fun getRouteByLineId(lineId: Long): Flow<Resource<BusRoute>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.getRouteByLineId(lineId)
            if (response.isSuccessful) {
                response.body()?.data?.let {
                    emit(Resource.Success(it))
                } ?: emit(Resource.Error("Route not found"))
            } else {
                emit(Resource.Error("Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Network error"))
        }
    }.flowOn(Dispatchers.IO)

    fun getStationsForRoute(lineId: Long): Flow<Resource<List<BusStop>>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.getStationsForRoute(lineId)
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
