package com.app.crm.data.repository

import com.app.crm.data.local.TokenStorage
import com.app.crm.data.network.api.AuthApi
import com.app.crm.data.network.dto.LoginRequest
import com.app.crm.data.network.dto.RefreshRequest
import com.app.crm.data.network.dto.RegisterRequest
import com.app.crm.domain.model.Organization
import com.app.crm.domain.model.Result
import com.app.crm.domain.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val tokenStorage: TokenStorage
) : AuthRepository {

    override suspend fun register(
        name: String,
        email: String,
        password: String,
        activityType: String?
    ): Result<Organization> = safeCall {
        val response = authApi.register(RegisterRequest(name, email, password, activityType))
        if (response.isSuccessful) {
            response.body()?.let { body ->
                tokenStorage.accessToken = body.accessToken
                tokenStorage.refreshToken = body.refreshToken
                tokenStorage.organizationName = body.organizationName
                tokenStorage.email = body.email
                Result.Success(body.toDomain())
            } ?: Result.Error("Ошибка парсинга данных регистрации")
        } else {
            Result.Error(response.errorBody()?.string() ?: "Ошибка регистрации")
        }
    }

    override suspend fun login(email: String, password: String): Result<Organization> = safeCall {
        val response = authApi.login(LoginRequest(email, password))
        if (response.isSuccessful) {
            response.body()?.let { body ->
                tokenStorage.accessToken = body.accessToken
                tokenStorage.refreshToken = body.refreshToken
                tokenStorage.organizationName = body.organizationName
                tokenStorage.email = body.email
                Result.Success(body.toDomain())
            } ?: Result.Error("Ошибка парсинга данных логина")
        } else {
            Result.Error(response.errorBody()?.string() ?: "Неверный email или пароль")
        }
    }

    override suspend fun logout(): Result<Unit> = safeCall {
        authApi.logout()
        tokenStorage.clear()
        Result.Success(Unit)
    }

    override suspend fun refresh(): Result<Organization> = safeCall {
        val refreshToken = tokenStorage.refreshToken
            ?: return@safeCall Result.Error("Нет токена")
        val response = authApi.refresh(RefreshRequest(refreshToken))
        if (response.isSuccessful) {
            response.body()?.let { body ->
                tokenStorage.accessToken = body.accessToken
                tokenStorage.refreshToken = body.refreshToken
                Result.Success(body.toDomain())
            } ?: Result.Error("Ошибка парсинга данных обновления")
        } else {
            tokenStorage.clear()
            Result.Error("Сессия истекла")
        }
    }

    private fun com.app.crm.data.network.dto.AuthResponse.toDomain() = Organization(
        accessToken = accessToken,
        refreshToken = refreshToken,
        organizationName = organizationName,
        email = email
    )
}