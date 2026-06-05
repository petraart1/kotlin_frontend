package com.app.crm.presentation.clients

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.crm.domain.model.Appointment
import com.app.crm.domain.model.Client
import com.app.crm.domain.model.Result
import com.app.crm.domain.repository.ClientRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ClientDetailUiState {
    object Loading : ClientDetailUiState()
    data class Success(val client: Client) : ClientDetailUiState()
    data class Error(val message: String) : ClientDetailUiState()
}

@HiltViewModel
class ClientDetailViewModel @Inject constructor(
    private val clientRepository: ClientRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ClientDetailUiState>(ClientDetailUiState.Loading)
    val uiState: StateFlow<ClientDetailUiState> = _uiState.asStateFlow()

    fun loadClient(id: String) {
        viewModelScope.launch {
            _uiState.value = ClientDetailUiState.Loading
            _uiState.value = when (val result = clientRepository.getClient(id)) {
                is Result.Success -> ClientDetailUiState.Success(result.data)
                is Result.Error -> ClientDetailUiState.Error(result.message)
                else -> ClientDetailUiState.Error("Неизвестная ошибка")
            }
        }
    }

    fun deleteClient(id: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            when (clientRepository.deleteClient(id)) {
                is Result.Success -> onSuccess()
                else -> {}
            }
        }
    }
}