package com.app.crm.data.network.api

import com.app.crm.data.network.dto.ClientRequest
import com.app.crm.data.network.dto.ClientResponse
import com.app.crm.data.network.dto.PageResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ClientApi {
    @GET("clients")
    suspend fun getClients(@Query("search") search: String? = null): Response<PageResponse<ClientResponse>>

    @GET("clients/{id}")
    suspend fun getClient(@Path("id") id: String): Response<ClientResponse>

    @POST("clients")
    suspend fun createClient(@Body request: ClientRequest): Response<ClientResponse>

    @PUT("clients/{id}")
    suspend fun updateClient(
        @Path("id") id: String,
        @Body request: ClientRequest
    ): Response<ClientResponse>

    @DELETE("clients/{id}")
    suspend fun deleteClient(@Path("id") id: String): Response<Unit>
}