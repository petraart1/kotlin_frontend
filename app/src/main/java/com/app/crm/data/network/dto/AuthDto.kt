package com.app.crm.data.network.dto

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val activityType: String? = null
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RefreshRequest(
    val refreshToken: String
)

data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val organizationName: String,
    val email: String
)