package com.app.crm.data.network.dto

data class AppointmentRequest(
    val clientId: String,
    val serviceName: String,
    val appointmentDate: String
)

data class AppointmentResponse(
    val id: String,
    val clientId: String,
    val clientName: String,
    val serviceName: String,
    val appointmentDate: String,
    val status: String
)

data class StatusRequest(
    val status: String
)

data class ErrorResponse(
    val message: String
)