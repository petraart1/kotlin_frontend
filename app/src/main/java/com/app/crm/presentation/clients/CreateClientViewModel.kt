package com.app.crm.presentation.clients

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.crm.domain.model.Result
import com.app.crm.domain.repository.ClientRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class CreateClientUiState {
    object Idle : CreateClientUiState()
    object Loading : CreateClientUiState()
    object Success : CreateClientUiState()
    data class Error(val message: String) : CreateClientUiState()
}

@HiltViewModel
class CreateClientViewModel @Inject constructor(
    private val clientRepository: ClientRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<CreateClientUiState>(CreateClientUiState.Idle)
    val uiState: StateFlow<CreateClientUiState> = _uiState.asStateFlow()

    var name by mutableStateOf("")
    var phone by mutableStateOf("")

    fun loadClient(id: String) {
        viewModelScope.launch {
            when (val result = clientRepository.getClient(id)) {
                is Result.Success -> {
                    name = result.data.name
                    phone = result.data.phone
                }
                else -> {}
            }
        }
    }

    fun createClient() {
        if (name.isBlank() || phone.isBlank()) {
            _uiState.value = CreateClientUiState.Error("Заполните все поля")
            return
        }
        viewModelScope.launch {
            _uiState.value = CreateClientUiState.Loading
            _uiState.value = when (val result = clientRepository.createClient(name, phone)) {
                is Result.Success -> CreateClientUiState.Success
                is Result.Error -> CreateClientUiState.Error(result.message)
                else -> CreateClientUiState.Error("Неизвестная ошибка")
            }
        }
    }

    fun updateClient(id: String) {
        if (name.isBlank() || phone.isBlank()) {
            _uiState.value = CreateClientUiState.Error("Заполните все поля")
            return
        }
        viewModelScope.launch {
            _uiState.value = CreateClientUiState.Loading
            _uiState.value = when (val result = clientRepository.updateClient(id, name, phone)) {
                is Result.Success -> CreateClientUiState.Success
                is Result.Error -> CreateClientUiState.Error(result.message)
                else -> CreateClientUiState.Error("Неизвестная ошибка")
            }
        }
    }
}