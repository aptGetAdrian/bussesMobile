package com.example.busimobile.data.repository

import com.example.busimobile.data.api.ApiClient
import com.example.busimobile.data.model.*
import com.example.busimobile.util.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class DelayRepository {

    private val api = ApiClient.api

    fun getRecentDelays(): Flow<Resource<List<RecentDelay>>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.getRecentDelays()
            if (response.isSuccessful) {
                emit(Resource.Success(response.body()?.data ?: emptyList()))
            } else {
                emit(Resource.Error("Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Network error"))
        }
    }.flowOn(Dispatchers.IO)

    fun getRecentDelaysForLine(lineId: Long): Flow<Resource<List<DelayEntry>>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.getRecentDelaysForLine(lineId)
            if (response.isSuccessful) {
                emit(Resource.Success(response.body()?.data ?: emptyList()))
            } else {
                emit(Resource.Error("Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Network error"))
        }
    }.flowOn(Dispatchers.IO)

    fun createDelay(request: CreateDelayRequest): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.createDelay(request)
            if (response.isSuccessful) {
                emit(Resource.Success(Unit))
            } else {
                emit(Resource.Error("Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Network error"))
        }
    }.flowOn(Dispatchers.IO)
}
