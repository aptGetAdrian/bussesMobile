package com.example.busimobile.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * User registration payload.
 * Maps to data.RegisterUserPayload in the backend.
 */
@JsonClass(generateAdapter = true)
data class RegisterRequest(
    @Json(name = "username") val username: String,
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String
)

/**
 * User login payload.
 * Maps to data.LoginUserPayload in the backend.
 */
@JsonClass(generateAdapter = true)
data class LoginRequest(
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String
)

/**
 * Login response with JWT token.
 */
@JsonClass(generateAdapter = true)
data class LoginResponse(
    @Json(name = "token") val token: String
)
