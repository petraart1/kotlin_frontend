package com.app.crm.presentation.clients

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.crm.domain.model.Client
import com.app.crm.domain.model.Result
import com.app.crm.domain.repository.ClientRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ClientsUiState {
    object Loading : ClientsUiState()
    data class Success(val clients: List<Client>) : ClientsUiState()
    data class Error(val message: String) : ClientsUiState()
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class ClientsViewModel @Inject constructor(
    private val clientRepository: ClientRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ClientsUiState>(ClientsUiState.Loading)
    val uiState: StateFlow<ClientsUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        _searchQuery
            .debounce(300)
            .distinctUntilChanged()
            .flatMapLatest { query ->
                clientRepository.getClientsFlow(query.ifBlank { null })
                    .onStart { _uiState.value = ClientsUiState.Loading }
            }
            .onEach { result ->
                _uiState.value = when (result) {
                    is Result.Success -> ClientsUiState.Success(result.data)
                    is Result.Error -> ClientsUiState.Error(result.message)
                    is Result.Loading -> ClientsUiState.Loading
                }
            }
            .launchIn(viewModelScope)
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun loadClients() {
        viewModelScope.launch {
            clientRepository.refreshClients()
        }
    }

    fun deleteClient(id: String) {
        viewModelScope.launch {
            clientRepository.deleteClient(id)
        }
    }
}