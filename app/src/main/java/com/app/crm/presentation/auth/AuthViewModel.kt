package com.app.crm.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.crm.data.local.TokenStorage
import com.app.crm.domain.model.Result
import com.app.crm.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    object Success : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val tokenStorage: TokenStorage
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun isLoggedIn() = tokenStorage.isLoggedIn()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Заполните все поля")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            _uiState.value = when (val result = authRepository.login(email, password)) {
                is Result.Success -> AuthUiState.Success
                is Result.Error -> AuthUiState.Error(result.message)
                else -> AuthUiState.Error("Неизвестная ошибка")
            }
        }
    }

    fun register(name: String, email: String, password: String, activityType: String?) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Заполните все обязательные поля")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            _uiState.value = when (val result = authRepository.register(name, email, password, activityType)) {
                is Result.Success -> AuthUiState.Success
                is Result.Error -> AuthUiState.Error(result.message)
                else -> AuthUiState.Error("Неизвестная ошибка")
            }
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}