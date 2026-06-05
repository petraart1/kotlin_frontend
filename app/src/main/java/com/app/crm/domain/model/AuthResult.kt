package com.app.crm.domain.model

data class Organization(
    val accessToken: String,
    val refreshToken: String,
    val organizationName: String,
    val email: String
)

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
    object Loading : Result<Nothing>()
}