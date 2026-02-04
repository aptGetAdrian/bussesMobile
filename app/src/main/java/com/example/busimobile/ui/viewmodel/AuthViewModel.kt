package com.example.busimobile.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.busimobile.data.repository.AuthRepository
import com.example.busimobile.util.PreferencesManager
import com.example.busimobile.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepository = AuthRepository()
    private val preferencesManager = PreferencesManager.getInstance(application)

    private val _loginResult = MutableStateFlow<Resource<Unit>?>(null)
    val loginResult: StateFlow<Resource<Unit>?> = _loginResult.asStateFlow()

    private val _registerResult = MutableStateFlow<Resource<Unit>?>(null)
    val registerResult: StateFlow<Resource<Unit>?> = _registerResult.asStateFlow()

    fun login(email: String, password: String) {
        authRepository.login(email, password)
            .onEach { result ->
                when (result) {
                    is Resource.Success -> {
                        val token = result.data ?: ""
                        val usernameFromEmail = email.substringBefore("@")
                        preferencesManager.saveLoginData(token, email, usernameFromEmail)
                        _loginResult.value = Resource.Success(Unit)
                    }
                    is Resource.Error -> {
                        _loginResult.value = Resource.Error(result.message ?: "Login failed")
                    }
                    is Resource.Loading -> {
                        _loginResult.value = Resource.Loading()
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun register(username: String, email: String, password: String) {
        authRepository.register(username, email, password)
            .onEach { result ->
                when (result) {
                    is Resource.Success -> {
                        _registerResult.value = Resource.Success(Unit)
                    }
                    is Resource.Error -> {
                        _registerResult.value = Resource.Error(result.message ?: "Registration failed")
                    }
                    is Resource.Loading -> {
                        _registerResult.value = Resource.Loading()
                    }
                }
            }
            .launchIn(viewModelScope)
    }
}
