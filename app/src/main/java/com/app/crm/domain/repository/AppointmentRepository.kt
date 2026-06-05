package com.app.crm.domain.repository

import com.app.crm.domain.model.Appointment
import com.app.crm.domain.model.AppointmentStatus
import com.app.crm.domain.model.Result
import kotlinx.coroutines.flow.Flow

interface AppointmentRepository {
    fun getScheduleFlow(from: String, to: String): Flow<Result<List<Appointment>>>
    suspend fun refreshSchedule()
    suspend fun createAppointment(clientId: String, serviceName: String, date: String): Result<Appointment>
    suspend fun updateStatus(id: String, status: AppointmentStatus): Result<Unit>
}