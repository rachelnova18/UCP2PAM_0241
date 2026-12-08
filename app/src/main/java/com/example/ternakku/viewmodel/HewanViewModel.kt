package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// State UI untuk mengelola daftar hewan, pencarian, loading, dan pesan status/error
data class HewanUiState(
    val isLoading: Boolean = false,
    val allHewan: List<Hewan> = emptyList(),
    val filteredHewan: List<Hewan> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val actionMessage: String? = null
)

// ViewModel untuk mengelola operasi CRUD dan pencarian data hewan ternak
class HewanViewModel(private val repository: TernakRepository) : ViewModel() {

    // StateFlow internal yang bisa diubah, dan versi read-only untuk diamati oleh UI
    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow()

    // Mengambil seluruh data hewan dari backend dan menerapkan filter pencarian aktif
    fun loadHewan() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.getAllHewan().fold(
                onSuccess = { list ->
                    val query = _uiState.value.searchQuery
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        allHewan = list,
                        filteredHewan = filterList(list, query)
                    )
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal memuat data hewan"
                    )
                }
            )
        }
    }

    // Memperbarui kata kunci pencarian dan memfilter daftar hewan secara real-time
    fun onSearchQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            filteredHewan = filterList(_uiState.value.allHewan, query)
        )
    }

    // Menyaring daftar hewan berdasarkan kecocokan nama, jenis, atau status (case-insensitive)
    private fun filterList(list: List<Hewan>, query: String): List<Hewan> {
        if (query.isBlank()) return list
        return list.filter {
            it.nama.contains(query, ignoreCase = true) ||
                    it.jenis.contains(query, ignoreCase = true) ||
                    it.status.contains(query, ignoreCase = true)
        }
    }

    // Menambahkan data hewan baru ke backend, lalu memuat ulang daftar dan kembali ke Home
    fun createHewan(request: HewanRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.createHewan(request).fold(
                onSuccess = { msg ->
                    _uiState.value = _uiState.value.copy(isLoading = false, actionMessage = msg)
                    loadHewan()
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal menambahkan data hewan"
                    )
                }
            )
        }
    }

    // Memperbarui data hewan berdasarkan ID di backend, lalu memuat ulang daftar dan kembali ke Home
    fun updateHewan(id: Int, request: HewanRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.updateHewan(id, request).fold(
                onSuccess = { msg ->
                    _uiState.value = _uiState.value.copy(isLoading = false, actionMessage = msg)
                    loadHewan()
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal memperbarui data hewan"
                    )
                }
            )
        }
    }

    // Menghapus data hewan berdasarkan ID di backend, lalu memuat ulang daftar
    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.deleteHewan(id).fold(
                onSuccess = { msg ->
                    _uiState.value = _uiState.value.copy(isLoading = false, actionMessage = msg)
                    loadHewan()
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal menghapus data hewan"
                    )
                }
            )
        }
    }
}