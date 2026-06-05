package com.app.crm.domain.model

data class Appointment(
    val id: String,
    val clientId: String,
    val clientName: String,
    val serviceName: String,
    val appointmentDate: String,
    val status: AppointmentStatus
)

enum class AppointmentStatus {
    ACTIVE, COMPLETED, CANCELLED
}