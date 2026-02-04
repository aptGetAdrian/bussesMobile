package com.example.busimobile.data.repository

import com.example.busimobile.data.api.ApiClient
import com.example.busimobile.data.model.LoginRequest
import com.example.busimobile.data.model.RegisterRequest
import com.example.busimobile.util.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class AuthRepository {

    private val api = ApiClient.api

    fun login(email: String, password: String): Flow<Resource<String>> = flow {
        emit(Resource.Loading())
        try {
            val request = LoginRequest(email, password)
            val response = api.login(request)
            if (response.isSuccessful) {
                val token = response.body()?.data?.token
                if (token != null) {
                    emit(Resource.Success(token))
                } else {
                    emit(Resource.Error("No token received"))
                }
            } else {
                emit(Resource.Error("Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Network error"))
        }
    }.flowOn(Dispatchers.IO)

    fun register(username: String, email: String, password: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            val request = RegisterRequest(username, email, password)
            val response = api.register(request)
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
