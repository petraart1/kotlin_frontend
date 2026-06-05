package com.app.crm.data.network.api

import com.app.crm.data.network.dto.AppointmentRequest
import com.app.crm.data.network.dto.AppointmentResponse
import com.app.crm.data.network.dto.StatusRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface AppointmentApi {
    @POST("appointments")
    suspend fun createAppointment(@Body request: AppointmentRequest): Response<AppointmentResponse>

    @GET("appointments/{id}")
    suspend fun getAppointment(@Path("id") id: String): Response<AppointmentResponse>

    @GET("appointments")
    suspend fun getClientAppointments(@Query("clientId") clientId: String): Response<List<AppointmentResponse>>

    @PATCH("appointments/{id}/status")
    suspend fun updateStatus(
        @Path("id") id: String,
        @Body request: StatusRequest
    ): Response<AppointmentResponse>

    @DELETE("appointments/{id}")
    suspend fun deleteAppointment(@Path("id") id: String): Response<Unit>

    @GET("schedule")
    suspend fun getSchedule(
        @Query("from") from: String,
        @Query("to") to: String
    ): Response<List<AppointmentResponse>>
}