package com.app.crm.presentation.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.crm.domain.model.Appointment
import com.app.crm.domain.model.AppointmentStatus
import com.app.crm.domain.model.Result
import com.app.crm.domain.repository.AppointmentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

sealed class ScheduleUiState {
    object Loading : ScheduleUiState()
    data class Success(val appointments: List<Appointment>) : ScheduleUiState()
    data class Error(val message: String) : ScheduleUiState()
}

enum class ScheduleFilter { TODAY, WEEK }

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ScheduleViewModel @Inject constructor(
    private val appointmentRepository: AppointmentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ScheduleUiState>(ScheduleUiState.Loading)
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    private val _filter = MutableStateFlow(ScheduleFilter.TODAY)
    val filter: StateFlow<ScheduleFilter> = _filter.asStateFlow()

    init {
        _filter.flatMapLatest { currentFilter ->
            val today = LocalDate.now()
            val (from, to) = when (currentFilter) {
                ScheduleFilter.TODAY -> today.toString() to today.toString()
                ScheduleFilter.WEEK -> today.toString() to today.plusDays(6).toString()
            }
            appointmentRepository.getScheduleFlow(from, to)
        }.onEach { result ->
            _uiState.value = when (result) {
                is Result.Success -> ScheduleUiState.Success(result.data)
                is Result.Error -> ScheduleUiState.Error(result.message)
                else -> ScheduleUiState.Loading
            }
        }.launchIn(viewModelScope)
    }

    fun setFilter(filter: ScheduleFilter) {
        _filter.value = filter
    }

    fun loadSchedule() {
        viewModelScope.launch {
            appointmentRepository.refreshSchedule()
        }
    }

    fun updateStatus(appointmentId: String, status: AppointmentStatus) {
        viewModelScope.launch {
            val result = appointmentRepository.updateStatus(appointmentId, status)
            if (result is Result.Error) {
            }
        }
    }
}