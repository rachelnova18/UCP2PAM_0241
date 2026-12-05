package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val registerSuccess: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel(private val repository: TernakRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Email dan password wajib diisi")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            repository.login(email, password).fold(
                onSuccess = { _uiState.value = AuthUiState(isSuccess = true) },
                onFailure = { _uiState.value = AuthUiState(errorMessage = it.message) }
            )
        }
    }

    fun register(username: String, email: String, password: String) {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Semua kolom wajib diisi")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            repository.register(username, email, password).fold(
                onSuccess = { _uiState.value = AuthUiState(registerSuccess = true) },
                onFailure = { _uiState.value = AuthUiState(errorMessage = it.message) }
            )
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState()
    }
}