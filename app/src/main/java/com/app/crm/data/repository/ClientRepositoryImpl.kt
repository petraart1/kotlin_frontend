package com.app.crm.data.repository

import com.app.crm.data.network.api.ClientApi
import com.app.crm.data.network.dto.ClientRequest
import com.app.crm.domain.model.Client
import com.app.crm.domain.model.Result
import com.app.crm.domain.repository.ClientRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
class ClientRepositoryImpl @Inject constructor(
    private val clientApi: ClientApi
) : ClientRepository {

    private val refreshSignal = MutableSharedFlow<Unit>(replay = 1).apply { tryEmit(Unit) }

    override fun getClientsFlow(search: String?): Flow<Result<List<Client>>> {
        return refreshSignal.flatMapLatest {
            flow {
                emit(getClients(search))
            }
        }
    }

    override suspend fun refreshClients() {
        refreshSignal.emit(Unit)
    }

    override suspend fun getClients(search: String?): Result<List<Client>> = safeCall {
        val response = clientApi.getClients(search)
        if (response.isSuccessful) {
            response.body()?.let { page ->
                Result.Success(page.content.map { it.toDomain() })
            } ?: Result.Error("Ошибка парсинга данных клиентов")
        } else {
            Result.Error("Ошибка загрузки клиентов")
        }
    }

    override suspend fun getClient(id: String): Result<Client> = safeCall {
        val response = clientApi.getClient(id)
        if (response.isSuccessful) {
            response.body()?.let { client ->
                Result.Success(client.toDomain())
            } ?: Result.Error("Ошибка парсинга данных клиента")
        } else {
            Result.Error("Клиент не найден")
        }
    }

    override suspend fun createClient(name: String, phone: String): Result<Client> = safeCall {
        val response = clientApi.createClient(ClientRequest(name, phone))
        if (response.isSuccessful) {
            response.body()?.let { client ->
                val result = client.toDomain()
                refreshClients()
                Result.Success(result)
            } ?: Result.Error("Ошибка парсинга данных клиента")
        } else {
            Result.Error("Ошибка создания клиента")
        }
    }

    override suspend fun updateClient(id: String, name: String, phone: String): Result<Client> = safeCall {
        val response = clientApi.updateClient(id, ClientRequest(name, phone))
        if (response.isSuccessful) {
            response.body()?.let { client ->
                val result = client.toDomain()
                refreshClients()
                Result.Success(result)
            } ?: Result.Error("Ошибка парсинга данных клиента")
        } else {
            Result.Error("Ошибка обновления клиента")
        }
    }

    override suspend fun deleteClient(id: String): Result<Unit> = safeCall {
        val response = clientApi.deleteClient(id)
        if (response.isSuccessful) {
            refreshClients()
            Result.Success(Unit)
        } else {
            Result.Error("Ошибка удаления клиента")
        }
    }

    private fun com.app.crm.data.network.dto.ClientResponse.toDomain() = Client(
        id = id,
        name = name,
        phone = phone
    )
}