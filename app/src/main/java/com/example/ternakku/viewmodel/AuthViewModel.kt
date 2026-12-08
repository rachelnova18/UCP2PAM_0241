package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// State UI untuk layar autentikasi (Login & Register)
data class AuthUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)

// ViewModel untuk mengelola logika autentikasi (Login & Register)
class AuthViewModel(private val repository: TernakRepository) : ViewModel() {

    // StateFlow internal yang bisa diubah, dan versi read-only untuk diamati oleh UI
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // Memproses login pengguna ke backend melalui repository
    fun login(email: String, password: String) {
        // Validasi dasar agar input tidak kosong
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Email dan password wajib diisi")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            repository.login(email, password).fold(
                onSuccess = {
                    _uiState.value = AuthUiState(isSuccess = true)
                },
                onFailure = {
                    _uiState.value = AuthUiState(
                        errorMessage = it.message ?: "Login gagal, silakan coba lagi"
                    )
                }
            )
        }
    }

    // Memproses pendaftaran akun baru ke backend melalui repository
    fun register(username: String, email: String, password: String) {
        // Validasi dasar agar semua kolom terisi
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Semua kolom wajib diisi")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            repository.register(username, email, password).fold(
                onSuccess = {
                    // Menggunakan isSuccess = true agar cocok dengan LaunchedEffect di RegisterScreen
                    _uiState.value = AuthUiState(isSuccess = true)
                },
                onFailure = {
                    _uiState.value = AuthUiState(
                        errorMessage = it.message ?: "Registrasi gagal, silakan coba lagi"
                    )
                }
            )
        }
    }

    // Mengembalikan state UI ke kondisi awal setelah navigasi selesai
    fun resetState() {
        _uiState.value = AuthUiState()
    }
}