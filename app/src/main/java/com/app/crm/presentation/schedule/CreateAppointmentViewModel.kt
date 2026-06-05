package com.app.crm.presentation.schedule

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.crm.data.network.api.AppointmentApi
import com.app.crm.data.network.dto.AppointmentRequest
import com.app.crm.domain.model.Client
import com.app.crm.domain.model.Result
import com.app.crm.domain.repository.ClientRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class CreateAppointmentUiState {
    object Idle : CreateAppointmentUiState()
    object Loading : CreateAppointmentUiState()
    object Success : CreateAppointmentUiState()
    data class Error(val message: String) : CreateAppointmentUiState()
}

@HiltViewModel
class CreateAppointmentViewModel @Inject constructor(
    private val appointmentApi: AppointmentApi,
    private val clientRepository: ClientRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<CreateAppointmentUiState>(CreateAppointmentUiState.Idle)
    val uiState: StateFlow<CreateAppointmentUiState> = _uiState.asStateFlow()

    private val _clients = MutableStateFlow<List<Client>>(emptyList())
    val clients: StateFlow<List<Client>> = _clients.asStateFlow()

    var serviceName by mutableStateOf("")
    var selectedClient by mutableStateOf<Client?>(null)
    var selectedDate by mutableStateOf<java.time.LocalDate?>(null)
    var selectedTime by mutableStateOf<java.time.LocalTime?>(null)

    init {
        loadClients()
    }

    fun preSelectClient(clientId: String) {
        viewModelScope.launch {
            when (val result = clientRepository.getClient(clientId)) {
                is Result.Success -> selectedClient = result.data
                else -> {}
            }
        }
    }

    private fun loadClients() {
        viewModelScope.launch {
            when (val result = clientRepository.getClients()) {
                is Result.Success -> _clients.value = result.data
                else -> {}
            }
        }
    }

    fun createAppointment() {
        val client = selectedClient
        val date = selectedDate
        val time = selectedTime

        if (client == null) {
            _uiState.value = CreateAppointmentUiState.Error("Выберите клиента")
            return
        }
        if (serviceName.isBlank()) {
            _uiState.value = CreateAppointmentUiState.Error("Введите название услуги")
            return
        }
        if (date == null || time == null) {
            _uiState.value = CreateAppointmentUiState.Error("Выберите дату и время")
            return
        }

        viewModelScope.launch {
            _uiState.value = CreateAppointmentUiState.Loading
            try {
                val dateTime = java.time.LocalDateTime.of(date, time)
                val response = appointmentApi.createAppointment(
                    AppointmentRequest(
                        clientId = client.id,
                        serviceName = serviceName,
                        appointmentDate = dateTime.toString()
                    )
                )
                _uiState.value = if (response.isSuccessful) {
                    CreateAppointmentUiState.Success
                } else {
                    CreateAppointmentUiState.Error("Ошибка создания записи")
                }
            } catch (e: Exception) {
                _uiState.value = CreateAppointmentUiState.Error(e.message ?: "Неизвестная ошибка")
            }
        }
    }
}