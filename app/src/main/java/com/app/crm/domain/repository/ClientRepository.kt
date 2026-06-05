package com.app.crm.domain.repository

import com.app.crm.domain.model.Client
import com.app.crm.domain.model.Result
import kotlinx.coroutines.flow.Flow

interface ClientRepository {
    fun getClientsFlow(search: String? = null): Flow<Result<List<Client>>>
    suspend fun refreshClients()
    suspend fun getClients(search: String? = null): Result<List<Client>>
    suspend fun getClient(id: String): Result<Client>
    suspend fun createClient(name: String, phone: String): Result<Client>
    suspend fun updateClient(id: String, name: String, phone: String): Result<Client>
    suspend fun deleteClient(id: String): Result<Unit>
}