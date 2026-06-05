package com.app.crm.data.repository

import com.app.crm.data.network.api.AppointmentApi
import com.app.crm.data.network.dto.AppointmentRequest
import com.app.crm.data.network.dto.StatusRequest
import com.app.crm.domain.model.Appointment
import com.app.crm.domain.model.AppointmentStatus
import com.app.crm.domain.model.Result
import com.app.crm.domain.repository.AppointmentRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class AppointmentRepositoryImpl @Inject constructor(
    private val appointmentApi: AppointmentApi
) : AppointmentRepository {

    private val refreshSignal = MutableSharedFlow<Unit>(replay = 1).apply { tryEmit(Unit) }

    override fun getScheduleFlow(from: String, to: String): Flow<Result<List<Appointment>>> {
        return refreshSignal.flatMapLatest {
            flow {
                emit(getAppointments(from, to))
            }
        }
    }

    private suspend fun getAppointments(from: String, to: String): Result<List<Appointment>> {
        return try {
            val response = appointmentApi.getSchedule(from, to)
            if (response.isSuccessful) {
                response.body()?.let { appointments ->
                    Result.Success(appointments.map { it.toDomain() })
                } ?: Result.Error("Ошибка парсинга данных расписания")
            } else {
                Result.Error("Ошибка загрузки расписания")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Неизвестная ошибка")
        }
    }

    override suspend fun refreshSchedule() {
        refreshSignal.emit(Unit)
    }

    override suspend fun createAppointment(clientId: String, serviceName: String, date: String): Result<Appointment> {
        return try {
            val response = appointmentApi.createAppointment(AppointmentRequest(clientId, serviceName, date))
            if (response.isSuccessful) {
                response.body()?.let { appointment ->
                    refreshSchedule()
                    Result.Success(appointment.toDomain())
                } ?: Result.Error("Ошибка парсинга данных записи")
            } else {
                Result.Error("Ошибка создания записи")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Неизвестная ошибка")
        }
    }

    override suspend fun updateStatus(id: String, status: AppointmentStatus): Result<Unit> {
        return try {
            val response = appointmentApi.updateStatus(id, StatusRequest(status.name))
            if (response.isSuccessful) {
                refreshSchedule()
                Result.Success(Unit)
            } else {
                Result.Error("Ошибка обновления статуса")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Неизвестная ошибка")
        }
    }

    private fun com.app.crm.data.network.dto.AppointmentResponse.toDomain() = Appointment(
        id = id,
        clientId = clientId,
        clientName = clientName,
        serviceName = serviceName,
        appointmentDate = appointmentDate,
        status = try {
            AppointmentStatus.valueOf(status)
        } catch (e: Exception) {
            AppointmentStatus.ACTIVE
        }
    )
}