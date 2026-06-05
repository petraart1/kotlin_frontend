package com.app.crm.domain.repository

import com.app.crm.domain.model.Organization
import com.app.crm.domain.model.Result

interface AuthRepository {
    suspend fun register(name: String, email: String, password: String, activityType: String?): Result<Organization>
    suspend fun login(email: String, password: String): Result<Organization>
    suspend fun logout(): Result<Unit>
    suspend fun refresh(): Result<Organization>
}